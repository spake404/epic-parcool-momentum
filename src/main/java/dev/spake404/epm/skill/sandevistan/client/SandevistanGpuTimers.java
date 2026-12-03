package dev.spake404.epm.skill.sandevistan.client;

import dev.spake404.epm.EPM;
import dev.spake404.epm.config.EPMConfig;
import org.lwjgl.opengl.ARBTimerQuery;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;

public final class SandevistanGpuTimers {
	private static final int PENDING_SAMPLES = 4;
	private static final Stage[] STAGES = Stage.values();
	private static Boolean supported;
	private static boolean failed;
	private static long frameIndex;

	public enum Stage {
		AFTERIMAGES, MASK, POST_PROCESS;

		private final Sample[] samples = new Sample[PENDING_SAMPLES];
		private int nextSample;
		private long lastNanos = -1L;
		private long lastFrame = -1L;
	}

	private SandevistanGpuTimers() {
	}

	public static int begin(Stage stage) {
		if (!EPMConfig.debugSandevistanPerformance() || failed) {
			return -1;
		}
		try {
			if (supported == null) {
				supported = (GL.getCapabilities().OpenGL33 || GL.getCapabilities().GL_ARB_timer_query)
						&& GL15.glGetQueryi(ARBTimerQuery.GL_TIMESTAMP, GL15.GL_QUERY_COUNTER_BITS) > 0;
			}
			if (!supported) {
				return -1;
			}
			int index = stage.nextSample;
			Sample sample = stage.samples[index];
			if (sample == null) {
				sample = new Sample();
				stage.samples[index] = sample;
				sample.startQuery = GL15.glGenQueries();
				sample.endQuery = GL15.glGenQueries();
			}
			if (sample.pending) {
				return -1;
			}
			ARBTimerQuery.glQueryCounter(sample.startQuery, ARBTimerQuery.GL_TIMESTAMP);
			sample.frame = frameIndex;
			return index;
		} catch (RuntimeException | LinkageError exception) {
			disable(exception);
			return -1;
		}
	}

	public static void end(Stage stage, int index) {
		if (index < 0 || failed) {
			return;
		}
		try {
			Sample sample = stage.samples[index];
			ARBTimerQuery.glQueryCounter(sample.endQuery, ARBTimerQuery.GL_TIMESTAMP);
			sample.pending = true;
			stage.nextSample = (index + 1) % PENDING_SAMPLES;
		} catch (RuntimeException | LinkageError exception) {
			disable(exception);
		}
	}

	public static void finishFrame(boolean enabled) {
		frameIndex++;
		try {
			for (Stage stage : STAGES) {
				for (int index = 0; index < stage.samples.length; index++) {
					Sample sample = stage.samples[index];
					if (sample == null) {
						continue;
					}
					if (!enabled || failed) {
						if (sample.startQuery != 0) {
							GL15.glDeleteQueries(sample.startQuery);
						}
						if (sample.endQuery != 0) {
							GL15.glDeleteQueries(sample.endQuery);
						}
						stage.samples[index] = null;
						continue;
					}
					if (!sample.pending || sample.frame >= frameIndex - 1
							|| GL15.glGetQueryObjecti(sample.startQuery, GL15.GL_QUERY_RESULT_AVAILABLE) == 0
							|| GL15.glGetQueryObjecti(sample.endQuery, GL15.GL_QUERY_RESULT_AVAILABLE) == 0) {
						continue;
					}
					long start = ARBTimerQuery.glGetQueryObjectui64(sample.startQuery, GL15.GL_QUERY_RESULT);
					long end = ARBTimerQuery.glGetQueryObjectui64(sample.endQuery, GL15.GL_QUERY_RESULT);
					if (sample.frame > stage.lastFrame && end >= start) {
						stage.lastNanos = end - start;
						stage.lastFrame = sample.frame;
					}
					sample.pending = false;
				}
				if (!enabled || failed) {
					stage.nextSample = 0;
					stage.lastNanos = -1L;
					stage.lastFrame = -1L;
				}
			}
		} catch (RuntimeException | LinkageError exception) {
			disable(exception);
		}
	}

	public static String describe(Stage stage) {
		long sampleAge = frameIndex - 1L - stage.lastFrame;
		return stage.lastNanos < 0L || sampleAge > PENDING_SAMPLES + 1
				? "n/a"
				: Math.round(stage.lastNanos / 100_000.0D) / 10.0D + "ms@"
						+ sampleAge + "framesAgo";
	}

	private static void disable(Throwable exception) {
		if (!failed) {
			EPM.LOGGER.warn("Sandevistan GPU timing unavailable; CPU diagnostics remain enabled", exception);
		}
		failed = true;
	}

	private static final class Sample {
		private int startQuery;
		private int endQuery;
		private boolean pending;
		private long frame;
	}
}
