package dev.spake404.epm.skill.sandevistan.client;

import dev.spake404.epm.EPM;
import dev.spake404.epm.config.EPMConfig;
import net.minecraft.client.Minecraft;

public final class SandevistanPerformanceDiagnostics {
	private static final long LOG_COOLDOWN_NANOS = 500_000_000L;
	private static long previousFrameNanos;
	private static long lastLogNanos;
	private static long afterimageNanos;
	private static long longestAfterimageBatchNanos;
	private static long postProcessNanos;
	private static long filterNanos;
	private static long maskNanos;
	private static long maskPrepareNanos;
	private static long maskPlayersNanos;
	private static long maskAfterimagesNanos;
	private static int maskedPlayers;
	private static int afterimageCount;
	private static int culledAfterimageCount;

	private SandevistanPerformanceDiagnostics() {
	}

	public static long startTimer() {
		return EPMConfig.debugSandevistanPerformance() ? System.nanoTime() : 0L;
	}

	public static long elapsed(long startedNanos) {
		return startedNanos == 0L ? 0L : System.nanoTime() - startedNanos;
	}

	public static void recordMask(long total, long prepare, long players, long afterimages, int playerCount) {
		if (EPMConfig.debugSandevistanPerformance()) {
			maskNanos += total;
			maskPrepareNanos += prepare;
			maskPlayersNanos += players;
			maskAfterimagesNanos += afterimages;
			maskedPlayers += playerCount;
		}
	}

	public static void recordPostProcess(long elapsedNanos) {
		if (EPMConfig.debugSandevistanPerformance()) {
			postProcessNanos += elapsedNanos;
		}
	}

	public static void recordAfterimageBatch(long elapsedNanos, int visibleCount, int culledCount) {
		if (!EPMConfig.debugSandevistanPerformance()) {
			return;
		}
		afterimageNanos += elapsedNanos;
		longestAfterimageBatchNanos = Math.max(longestAfterimageBatchNanos, elapsedNanos);
		afterimageCount += visibleCount;
		culledAfterimageCount += culledCount;
	}

	public static void recordFilter(long elapsedNanos) {
		if (EPMConfig.debugSandevistanPerformance()) {
			filterNanos += elapsedNanos;
		}
	}

	public static void finishFrame() {
		long now = System.nanoTime();
		boolean enabled = EPMConfig.debugSandevistanPerformance() && Minecraft.getInstance().level != null;
		SandevistanGpuTimers.finishFrame(enabled);
		if (!enabled) {
			previousFrameNanos = now;
			resetFrameCounters();
			return;
		}

		if (previousFrameNanos != 0L) {
			long frameNanos = now - previousFrameNanos;
			long thresholdNanos = EPMConfig.debugSandevistanPerformanceThresholdMs() * 1_000_000L;
			if (frameNanos >= thresholdNanos && now - lastLogNanos >= LOG_COOLDOWN_NANOS) {
				EPM.LOGGER.warn(
						"[EPM/SandevistanPerf] hitch={}ms afterimages={} culledAfterimages={} afterimageCpu={}ms longestAfterimageBatch={}ms postProcessCpu={}ms filterCpu={}ms maskCpu={}ms maskPrepareCpu={}ms maskPlayersCpu={}ms maskAfterimagesCpu={}ms maskedPlayers={} gpuAfterimages={} gpuMask={} gpuPostProcess={} blurSamples={} chromatic={} lifetimeTicks={} maxCount={}",
						millis(frameNanos),
						afterimageCount,
						culledAfterimageCount,
						millis(afterimageNanos),
						millis(longestAfterimageBatchNanos),
						millis(postProcessNanos),
						millis(filterNanos),
						millis(maskNanos),
						millis(maskPrepareNanos),
						millis(maskPlayersNanos),
						millis(maskAfterimagesNanos),
						maskedPlayers,
						SandevistanGpuTimers.describe(SandevistanGpuTimers.Stage.AFTERIMAGES),
						SandevistanGpuTimers.describe(SandevistanGpuTimers.Stage.MASK),
						SandevistanGpuTimers.describe(SandevistanGpuTimers.Stage.POST_PROCESS),
						EPMConfig.sandevistanEdgeBlurSamples(),
						EPMConfig.sandevistanChromaticAberrationEnabled(),
						EPMConfig.sandevistanAfterimageLifetimeTicks(),
						EPMConfig.sandevistanAfterimageMaxCount());
				lastLogNanos = now;
			}
		}

		previousFrameNanos = now;
		resetFrameCounters();
	}

	private static double millis(long nanos) {
		return Math.round(nanos / 100_000.0D) / 10.0D;
	}

	private static void resetFrameCounters() {
		afterimageNanos = 0L;
		longestAfterimageBatchNanos = 0L;
		postProcessNanos = 0L;
		filterNanos = 0L;
		maskNanos = 0L;
		maskPrepareNanos = 0L;
		maskPlayersNanos = 0L;
		maskAfterimagesNanos = 0L;
		maskedPlayers = 0;
		afterimageCount = 0;
		culledAfterimageCount = 0;
	}
}
