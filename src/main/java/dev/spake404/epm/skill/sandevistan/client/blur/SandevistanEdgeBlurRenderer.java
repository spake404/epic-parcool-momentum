package dev.spake404.epm.skill.sandevistan.client.blur;

import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.spake404.epm.EPM;
import dev.spake404.epm.config.EPMConfig;
import dev.spake404.epm.naturalsprinter.FastRunCameraEffect;
import dev.spake404.epm.skill.sandevistan.SandevistanStateView;
import dev.spake404.epm.skill.sandevistan.client.SandevistanPerformanceDiagnostics;
import dev.spake404.epm.skill.sandevistan.client.SandevistanGpuTimers;
import dev.spake404.epm.skill.sandevistan.client.filter.SandevistanFilterRenderer;
import dev.spake404.epm.skill.sandevistan.client.filter.SandevistanMaskRenderer;
import dev.spake404.epm.skill.sandevistan.mixin.SandevistanPostChainAccessor;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderLevelStageEvent;

public final class SandevistanEdgeBlurRenderer {
	private static final ResourceLocation POST_CHAIN = ResourceLocation.fromNamespaceAndPath(
			EPM.MODID,
			"shaders/post/sandevistan_edge_blur.json");
	private static final ResourceManagerReloadListener RELOAD_LISTENER = resourceManager -> reloadRequested = true;
	private static PostChain chain;
	private static boolean initializationFailed;
	private static boolean postChainAccessorUnavailable;
	private static volatile boolean reloadRequested;
	private static int renderWidth = -1;
	private static int renderHeight = -1;
	private static long mainTargetGeneration = -1L;
	private static int mainFramebuffer = -1;
	private static int mainColorTexture = -1;
	private static int mainDepthTexture = -1;
	private static float previousIntensity;
	private static float intensity;
	private static boolean wasSandevistanActive;
	private static int warpElapsedTicks;
	private static float previousWarpPulse;
	private static float warpPulse;
	private static double previousSpeedLineTravel;
	private static double speedLineTravel;

	private SandevistanEdgeBlurRenderer() {
	}

	public static ResourceManagerReloadListener reloadListener() {
		return RELOAD_LISTENER;
	}

	public static void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		previousIntensity = intensity;
		previousWarpPulse = warpPulse;
		boolean sandevistanActive = minecraft.level != null
				&& minecraft.player != null
				&& SandevistanStateView.isActive(minecraft.player);
		boolean blurActive = EPMConfig.sandevistanEdgeBlurEnabled() && sandevistanActive;
		int transitionTicks = blurActive
				? EPMConfig.sandevistanFilterFadeInTicks()
				: EPMConfig.sandevistanFilterFadeOutTicks();
		float step = 1.0F / Math.max(1, transitionTicks);
		intensity = Mth.clamp(intensity + (blurActive ? step : -step), 0.0F, 1.0F);

		if (!sandevistanActive) {
			warpElapsedTicks = 0;
			warpPulse = 0.0F;
		} else if (!wasSandevistanActive) {
			warpElapsedTicks = 0;
			warpPulse = EPMConfig.sandevistanEdgeWarpEnabled() ? calculateWarpPulse(0) : 0.0F;
		} else if (EPMConfig.sandevistanEdgeWarpEnabled()) {
			warpElapsedTicks++;
			warpPulse = calculateWarpPulse(warpElapsedTicks);
		} else {
			warpPulse = 0.0F;
		}
		wasSandevistanActive = sandevistanActive;
		updateSpeedLineTravel(minecraft);
	}

	public static void render(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
			return;
		}

		float activation = Mth.lerp(event.getPartialTick(), previousIntensity, intensity)
				* EPMConfig.sandevistanEdgeBlurIntensity();
		float warpActivation = Mth.lerp(event.getPartialTick(), previousWarpPulse, warpPulse);
		float fastRunIntensity = FastRunCameraEffect.intensity(event.getPartialTick());
		float fastRunSpeedBoost = FastRunCameraEffect.speedBoost(event.getPartialTick());
		float fastRunSpeedLineIntensity = EPMConfig.fastRunSpeedLinesEnabled()
				? FastRunCameraEffect.fovIntensity(event.getPartialTick()) * EPMConfig.fastRunSpeedLineIntensity()
				: 0.0F;
		float filterStrength = SandevistanFilterRenderer.colorGradeStrength(event.getPartialTick());
		if (activation <= 1.0E-3F
				&& warpActivation <= 1.0E-3F
				&& fastRunIntensity <= 1.0E-3F
				&& fastRunSpeedLineIntensity <= 1.0E-3F
				&& filterStrength <= 1.0E-3F) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null || minecraft.player == null || !ensureChain(minecraft)) {
			return;
		}

		resizeIfNeeded(minecraft);
		EffectInstance effect = firstEffect();
		if (effect == null) {
			return;
		}

		float blurStart = EPMConfig.sandevistanEdgeBlurStart();
		float blurFull = Math.max(blurStart + 1.0E-3F, EPMConfig.sandevistanEdgeBlurFull());
		float warpStart = EPMConfig.sandevistanEdgeWarpStart();
		float warpFull = Math.max(warpStart + 1.0E-3F, EPMConfig.sandevistanEdgeWarpFull());
		float fastRunBlurMultiplier = Mth.lerp(
				fastRunSpeedBoost,
				1.0F,
				EPMConfig.fastRunDynamicBlurStrengthMultiplier());
		float fastRunBlurInwardShift = EPMConfig.fastRunDynamicBlurInwardShift() * fastRunSpeedBoost;
		float fastRunEdgeStart = Mth.clamp(
				EPMConfig.fastRunCameraEdgeStart() - fastRunBlurInwardShift,
				0.0F,
				0.99F);
		float fastRunEdgeFull = Math.max(
				fastRunEdgeStart + 1.0E-3F,
				EPMConfig.fastRunCameraEdgeFull() - fastRunBlurInwardShift);
		effect.safeGetUniform("center").set(0.5F, 0.5F);
		effect.safeGetUniform("intensity").set(activation);
		effect.safeGetUniform("strength").set(EPMConfig.sandevistanEdgeBlurStrength());
		effect.safeGetUniform("blurStart").set(blurStart);
		effect.safeGetUniform("blurFull").set(Mth.clamp(blurFull, 0.0F, 1.0F));
		effect.safeGetUniform("fastRunIntensity").set(fastRunIntensity);
		effect.safeGetUniform("fastRunBlurStrength").set(
				EPMConfig.fastRunCameraBlurStrength() * fastRunBlurMultiplier);
		effect.safeGetUniform("fastRunEdgeStart").set(fastRunEdgeStart);
		effect.safeGetUniform("fastRunEdgeFull").set(Mth.clamp(fastRunEdgeFull, 0.0F, 1.0F));
		effect.safeGetUniform("fastRunWarpAmount").set(Mth.clamp(
				fastRunIntensity * EPMConfig.fastRunCameraWarpStrength(),
				0.0F,
				0.95F));
		effect.safeGetUniform("fastRunRadialStretch").set(Mth.clamp(
				EPMConfig.fastRunCameraRadialStretchStrength() * fastRunIntensity,
				0.0F,
				0.95F));
		effect.safeGetUniform("fastRunSpeedLineIntensity").set(Mth.clamp(fastRunSpeedLineIntensity, 0.0F, 1.0F));
		effect.safeGetUniform("fastRunSpeedLineDensity").set(EPMConfig.fastRunSpeedLineDensity());
		effect.safeGetUniform("fastRunSpeedLineLength").set(EPMConfig.fastRunSpeedLineLength());
		effect.safeGetUniform("fastRunSpeedLineCenterClearRadius").set(
				EPMConfig.fastRunSpeedLineCenterClearRadius());
		effect.safeGetUniform("fastRunSpeedLineOuterFadeStart").set(
				EPMConfig.fastRunSpeedLineOuterFadeStart());
		float renderedSpeedLineTravel = (float)Mth.lerp(
				event.getPartialTick(),
				previousSpeedLineTravel,
				speedLineTravel);
		effect.safeGetUniform("fastRunSpeedLineTravel").set(renderedSpeedLineTravel);
		int blurSamples = activation > 1.0E-3F ? EPMConfig.sandevistanEdgeBlurSamples() : 0;
		if (fastRunIntensity > 1.0E-3F) {
			blurSamples = Math.max(blurSamples, EPMConfig.fastRunCameraBlurSamples());
		}
		effect.safeGetUniform("samples").set(blurSamples);
		effect.safeGetUniform("warpPulse").set(warpActivation);
		effect.safeGetUniform("warpStrength").set(EPMConfig.sandevistanEdgeWarpStrength());
		effect.safeGetUniform("warpStart").set(warpStart);
		effect.safeGetUniform("warpFull").set(Mth.clamp(warpFull, 0.0F, 1.0F));
		effect.safeGetUniform("chromaticStrength").set(EPMConfig.sandevistanChromaticAberrationEnabled()
				? EPMConfig.sandevistanChromaticAberrationStrength()
				: 0.0F);
		RenderTarget mainTarget = minecraft.getMainRenderTarget();
		int maskTexture = SandevistanMaskRenderer.colorTextureId();
		effect.setSampler("MaskSampler", () -> maskTexture >= 0
				? maskTexture
				: mainTarget.getColorTextureId());
		effect.safeGetUniform("maskEnabled").set(maskTexture >= 0 ? 1.0F : 0.0F);
		effect.safeGetUniform("filterStrength").set(filterStrength);
		int filterColor = SandevistanFilterRenderer.colorGradeColor();
		effect.safeGetUniform("filterColor").set(
				(filterColor >> 16 & 0xFF) / 255.0F,
				(filterColor >> 8 & 0xFF) / 255.0F,
				(filterColor & 0xFF) / 255.0F);
		effect.safeGetUniform("filterDarkness").set(SandevistanFilterRenderer.maximumDarkness());
		effect.safeGetUniform("filterDebug").set(SandevistanFilterRenderer.debugGreenScreen() ? 1.0F : 0.0F);
		long startedNanos = SandevistanPerformanceDiagnostics.startTimer();
		int gpuSample = SandevistanGpuTimers.begin(SandevistanGpuTimers.Stage.POST_PROCESS);
		try {
			chain.process(event.getPartialTick());
		} finally {
			SandevistanGpuTimers.end(SandevistanGpuTimers.Stage.POST_PROCESS, gpuSample);
			SandevistanPerformanceDiagnostics.recordPostProcess(SandevistanPerformanceDiagnostics.elapsed(startedNanos));
			mainTarget.bindWrite(true);
		}
	}

	private static void updateSpeedLineTravel(Minecraft minecraft) {
		if (minecraft.level == null || minecraft.player == null || !EPMConfig.fastRunSpeedLinesEnabled()) {
			previousSpeedLineTravel = 0.0D;
			speedLineTravel = 0.0D;
			return;
		}

		float previousVisibility = FastRunCameraEffect.fovIntensity(0.0F);
		float currentVisibility = FastRunCameraEffect.fovIntensity(1.0F);
		if (previousVisibility <= 1.0E-3F && currentVisibility <= 1.0E-3F) {
			previousSpeedLineTravel = 0.0D;
			speedLineTravel = 0.0D;
			return;
		}

		previousSpeedLineTravel = speedLineTravel;
		if (currentVisibility <= 1.0E-3F) {
			return;
		}

		float speedMultiplier = Mth.lerp(
				FastRunCameraEffect.speedBoost(1.0F),
				1.0F,
				EPMConfig.fastRunDynamicSpeedLineSpeedMultiplier());
		speedLineTravel += EPMConfig.fastRunSpeedLineSpeed() * speedMultiplier / 20.0D;
	}

	public static float activationFlashStrength(float partialTick) {
		if (!EPMConfig.sandevistanActivationFlashEnabled()) {
			return 0.0F;
		}

		float pulse = Mth.clamp(Mth.lerp(partialTick, previousWarpPulse, warpPulse), 0.0F, 1.0F);
		return EPMConfig.sandevistanActivationFlashStrength() * pulse * pulse * pulse;
	}

	private static float calculateWarpPulse(int elapsedTicks) {
		int durationTicks = Math.max(1, EPMConfig.sandevistanEdgeWarpDurationTicks());
		if (elapsedTicks >= durationTicks) {
			return 0.0F;
		}

		int riseTicks = Mth.clamp(EPMConfig.sandevistanEdgeWarpRiseTicks(), 0, durationTicks);
		if (riseTicks > 0 && elapsedTicks < riseTicks) {
			return smoothStep((elapsedTicks + 1.0F) / riseTicks);
		}

		int fadeTicks = Math.max(1, durationTicks - riseTicks);
		float fade = (durationTicks - elapsedTicks) / (float) fadeTicks;
		return smoothStep(Mth.clamp(fade, 0.0F, 1.0F));
	}

	private static float smoothStep(float value) {
		float clamped = Mth.clamp(value, 0.0F, 1.0F);
		return clamped * clamped * (3.0F - 2.0F * clamped);
	}

	private static boolean ensureChain(Minecraft minecraft) {
		if (postChainAccessorUnavailable) {
			return false;
		}
		if (reloadRequested) {
			releaseChain();
			reloadRequested = false;
			initializationFailed = false;
		}
		RenderTarget mainTarget = minecraft.getMainRenderTarget();
		long generation = SandevistanMaskRenderer.mainTargetGeneration();
		if (chain != null && (mainTargetGeneration != generation
				|| mainFramebuffer != mainTarget.frameBufferId
				|| mainColorTexture != mainTarget.getColorTextureId()
				|| mainDepthTexture != mainTarget.getDepthTextureId())) {
			releaseChain();
			initializationFailed = false;
		}
		if (chain != null) {
			return true;
		}
		if (initializationFailed) {
			return false;
		}

		try {
			chain = new PostChain(
					minecraft.getTextureManager(),
					minecraft.getResourceManager(),
					mainTarget,
					POST_CHAIN);
			mainTargetGeneration = generation;
			mainFramebuffer = mainTarget.frameBufferId;
			mainColorTexture = mainTarget.getColorTextureId();
			mainDepthTexture = mainTarget.getDepthTextureId();
			renderWidth = -1;
			renderHeight = -1;
			return true;
		} catch (IOException | JsonSyntaxException exception) {
			initializationFailed = true;
			EPM.LOGGER.error("Unable to initialize the Sandevistan edge blur shader", exception);
			return false;
		}
	}

	private static void resizeIfNeeded(Minecraft minecraft) {
		int width = minecraft.getMainRenderTarget().width;
		int height = minecraft.getMainRenderTarget().height;
		if (width == renderWidth && height == renderHeight) {
			return;
		}

		chain.resize(width, height);
		renderWidth = width;
		renderHeight = height;
	}

	private static EffectInstance firstEffect() {
		try {
			List<PostPass> passes = ((SandevistanPostChainAccessor) (Object) chain).epm$getPasses();
			return passes == null || passes.isEmpty() ? null : passes.get(0).getEffect();
		} catch (ClassCastException | LinkageError exception) {
			postChainAccessorUnavailable = true;
			initializationFailed = true;
			releaseChain();
			EPM.LOGGER.error(
					"Disabling Sandevistan and FastRun post-processing because the PostChain Mixin accessor is unavailable. "
							+ "Rebuild and install the complete reobfuscated EPM JAR with its refmap.",
					exception);
			return null;
		}
	}

	private static void releaseChain() {
		if (chain != null) {
			chain.close();
			chain = null;
		}
		renderWidth = -1;
		renderHeight = -1;
		mainTargetGeneration = -1L;
		mainFramebuffer = -1;
		mainColorTexture = -1;
		mainDepthTexture = -1;
	}
}
