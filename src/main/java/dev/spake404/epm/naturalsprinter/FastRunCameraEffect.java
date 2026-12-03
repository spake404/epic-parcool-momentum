package dev.spake404.epm.naturalsprinter;

import com.alrex.parcool.common.action.impl.FastRun;
import com.alrex.parcool.common.capability.Parkourability;
import dev.spake404.epm.EPMParCoolGate;
import dev.spake404.epm.config.EPMConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.client.event.ViewportEvent;

public final class FastRunCameraEffect {
	private static final double MINIMUM_HORIZONTAL_SPEED = 0.02D;
	private static final double FULL_HORIZONTAL_SPEED = 0.18D;
	private static final double FOV_SPEED_FILTER_WEIGHT = 0.25D;
	private static final double DYNAMIC_SPEED_FILTER_WEIGHT = 0.18D;
	private static final double SPRINT_MOVEMENT_SPEED_MULTIPLIER = 1.3D;
	private static final float DYNAMIC_SPEED_DEAD_ZONE = 0.10F;
	private static final float MINIMUM_MOVING_INTENSITY = 0.55F;

	private static float previousIntensity;
	private static float intensity;
	private static float previousFovIntensity;
	private static float fovIntensity;
	private static double filteredFovHorizontalSpeed;
	private static float previousSpeedBoost;
	private static float speedBoost;
	private static double filteredDynamicSpeedExcess;

	private FastRunCameraEffect() {
	}

	public static void tick() {
		previousIntensity = intensity;
		previousFovIntensity = fovIntensity;
		previousSpeedBoost = speedBoost;

		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		boolean fastRunActive = EPMConfig.fastRunCameraEffectEnabled()
				&& player != null
				&& minecraft.level != null
				&& isFastRunActive(player);
		float targetIntensity = fastRunActive ? movementIntensity(player) : 0.0F;
		int transitionTicks = targetIntensity > intensity
				? EPMConfig.fastRunCameraEffectFadeInTicks()
				: EPMConfig.fastRunCameraEffectFadeOutTicks();
		intensity = Mth.clamp(
				Mth.approach(intensity, targetIntensity, 1.0F / Math.max(1, transitionTicks)),
				0.0F,
				1.0F);

		if (player == null || minecraft.level == null) {
			filteredFovHorizontalSpeed = 0.0D;
			filteredDynamicSpeedExcess = 0.0D;
		} else {
			double horizontalSpeed = player.getDeltaMovement().horizontalDistance();
			double limitedHorizontalSpeed = Math.min(
					horizontalSpeed,
					FULL_HORIZONTAL_SPEED);
			filteredFovHorizontalSpeed = Mth.lerp(
					FOV_SPEED_FILTER_WEIGHT,
					filteredFovHorizontalSpeed,
					limitedHorizontalSpeed);

			double maximumSpeedExcess = Math.max(
					0.0D,
					EPMConfig.fastRunDynamicEffectFullSpeedMultiplier() - 1.0D);
			double targetSpeedExcess = fastRunActive
					? Mth.clamp(dynamicAttributeSpeedExcess(player), 0.0D, maximumSpeedExcess)
					: 0.0D;
			filteredDynamicSpeedExcess = Mth.lerp(
					DYNAMIC_SPEED_FILTER_WEIGHT,
					filteredDynamicSpeedExcess,
					targetSpeedExcess);
		}
		float targetFovIntensity = fastRunActive ? movementIntensity(filteredFovHorizontalSpeed) : 0.0F;
		int fovTransitionTicks = targetFovIntensity > fovIntensity
				? EPMConfig.fastRunCameraEffectFadeInTicks()
				: EPMConfig.fastRunCameraEffectFadeOutTicks();
		fovIntensity = Mth.clamp(
				Mth.approach(fovIntensity, targetFovIntensity, 1.0F / Math.max(1, fovTransitionTicks)),
				0.0F,
				1.0F);

		float targetSpeedBoost = fastRunActive ? dynamicSpeedBoost(filteredDynamicSpeedExcess) : 0.0F;
		int speedBoostTransitionTicks = targetSpeedBoost > speedBoost
				? EPMConfig.fastRunCameraEffectFadeInTicks()
				: EPMConfig.fastRunCameraEffectFadeOutTicks();
		speedBoost = Mth.clamp(
				Mth.approach(speedBoost, targetSpeedBoost, 1.0F / Math.max(1, speedBoostTransitionTicks)),
				0.0F,
				1.0F);
	}

	public static float intensity(float partialTick) {
		return Mth.clamp(Mth.lerp(partialTick, previousIntensity, intensity), 0.0F, 1.0F);
	}

	public static float fovIntensity(float partialTick) {
		return Mth.clamp(Mth.lerp(partialTick, previousFovIntensity, fovIntensity), 0.0F, 1.0F);
	}

	public static float speedBoost(float partialTick) {
		return Mth.clamp(Mth.lerp(partialTick, previousSpeedBoost, speedBoost), 0.0F, 1.0F);
	}

	public static void applyFov(ViewportEvent.ComputeFov event) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null
				|| event.getCamera().getEntity() != player
				|| !event.usedConfiguredFov()
				|| player.isScoping()) {
			return;
		}

		float partialTick = (float)event.getPartialTick();
		float renderedFovIntensity = fovIntensity(partialTick);
		if (renderedFovIntensity <= 1.0E-3F) {
			return;
		}

		double extraFov = EPMConfig.fastRunCameraFovBoostDegrees() * 1.4F * renderedFovIntensity;
		event.setFOV(Mth.clamp(event.getFOV() + extraFov, 1.0D, 150.0D));
	}

	private static boolean isFastRunActive(LocalPlayer player) {
		if (!EPMParCoolGate.allowCrossModSkillCompat()) {
			return false;
		}

		try {
			Parkourability parkourability = Parkourability.get(player);
			FastRun fastRun = parkourability == null ? null : parkourability.get(FastRun.class);
			return fastRun != null && fastRun.isDoing();
		} catch (RuntimeException | LinkageError ignored) {
			return false;
		}
	}

	private static float movementIntensity(LocalPlayer player) {
		return movementIntensity(player.getDeltaMovement().horizontalDistance());
	}

	private static float movementIntensity(double horizontalSpeed) {
		if (horizontalSpeed <= MINIMUM_HORIZONTAL_SPEED) {
			return 0.0F;
		}

		float normalized = (float)((horizontalSpeed - MINIMUM_HORIZONTAL_SPEED)
				/ (FULL_HORIZONTAL_SPEED - MINIMUM_HORIZONTAL_SPEED));
		normalized = Mth.clamp(normalized, 0.0F, 1.0F);
		float smoothed = normalized * normalized * (3.0F - 2.0F * normalized);
		return MINIMUM_MOVING_INTENSITY + (1.0F - MINIMUM_MOVING_INTENSITY) * smoothed;
	}

	private static float dynamicSpeedBoost(double filteredSpeedExcess) {
		double maximumSpeedExcess = Math.max(
				0.0D,
				EPMConfig.fastRunDynamicEffectFullSpeedMultiplier() - 1.0D);
		if (maximumSpeedExcess <= 1.0E-6D) {
			return 0.0F;
		}

		float normalized = Mth.clamp((float)(filteredSpeedExcess / maximumSpeedExcess), 0.0F, 1.0F);
		if (normalized <= DYNAMIC_SPEED_DEAD_ZONE) {
			return 0.0F;
		}

		normalized = (normalized - DYNAMIC_SPEED_DEAD_ZONE) / (1.0F - DYNAMIC_SPEED_DEAD_ZONE);
		return normalized * normalized * (3.0F - 2.0F * normalized);
	}

	private static double dynamicAttributeSpeedExcess(LocalPlayer player) {
		if (!EPMParCoolGate.allowCrossModSkillCompat()) {
			return 0.0D;
		}

		try {
			Parkourability parkourability = Parkourability.get(player);
			FastRun fastRun = parkourability == null ? null : parkourability.get(FastRun.class);
			if (fastRun == null || !fastRun.isDoing()) {
				return 0.0D;
			}

			double baseMovementSpeed = player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
			double fastRunAddition = fastRun.getSpeedModifier(parkourability.getActionInfo()) / 100.0D;
			double normalFastRunSpeed = (baseMovementSpeed + fastRunAddition) * SPRINT_MOVEMENT_SPEED_MULTIPLIER;
			if (normalFastRunSpeed <= 1.0E-6D) {
				return 0.0D;
			}

			double currentMovementSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
			return Math.max(0.0D, currentMovementSpeed / normalFastRunSpeed - 1.0D);
		} catch (RuntimeException | LinkageError ignored) {
			return 0.0D;
		}
	}

}
