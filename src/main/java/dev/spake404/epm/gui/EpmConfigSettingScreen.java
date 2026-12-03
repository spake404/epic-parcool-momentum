package dev.spake404.epm.gui;

import dev.spake404.epm.config.EPMConfig;
import dev.spake404.epm.EPM;
import com.alrex.parcool.client.gui.ColorTheme;
import com.alrex.parcool.client.gui.ParCoolSettingScreen;
import com.alrex.parcool.common.info.ActionInfo;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class EpmConfigSettingScreen extends ParCoolSettingScreen {

	private static final String FAST_RUN_CAMERA_GROUP = "fastRunCameraDetails";
	private static final String SANDEVISTAN_AFTERIMAGE_GROUP = "sandevistanAfterimageDetails";
	private static final String SANDEVISTAN_FILTER_GROUP = "sandevistanFilterDetails";
	private static final String SANDEVISTAN_EDGE_BLUR_GROUP = "sandevistanEdgeBlurDetails";
	private static final String SANDEVISTAN_EDGE_WARP_GROUP = "sandevistanEdgeWarpDetails";
	private static final int RESET_BUTTON_HEIGHT = 20;
	private static final int RESET_BUTTON_MARGIN = 3;
	private static final List<Row> ROWS = new ArrayList<>();
	private static String activeGroupId;

	static {
		// FastRun
		addHeader("FastRun");
		addBool("customFastRunAnimations", "CUSTOM_FAST_RUN_ANIMATIONS");
		addBool("autoGenerateFastRunFromCurrentWeapon", "AUTO_GENERATE_FAST_RUN_FROM_CURRENT_WEAPON");
		addBool("naturalSprinterManualStep", "NATURAL_SPRINTER_MANUAL_STEP");
		addEnum("naturalSprinterStepDodgeConflictMode", "NATURAL_SPRINTER_STEP_DODGE_CONFLICT_MODE",
				new String[]{"DISABLED", "SHORT_DODGE_LONG_STEP", "SHORT_STEP_HOLD_DODGE", "SINGLE_STEP_DOUBLE_DODGE"});
		addInt("naturalSprinterStepDodgeLongPressTicks", "NATURAL_SPRINTER_STEP_DODGE_LONG_PRESS_TICKS", 1, 40, 1);
		addInt("naturalSprinterStepDodgeDoubleTapGapTicks", "NATURAL_SPRINTER_STEP_DODGE_DOUBLE_TAP_GAP_TICKS", 1, 20, 1);
		addInt("naturalSprinterStepDodgeFirstTapMaxTicks", "NATURAL_SPRINTER_STEP_DODGE_FIRST_TAP_MAX_TICKS", 1, 40, 1);
		addBool("fastRunStartStepAnimation", "FAST_RUN_START_STEP_ANIMATION");
		addBool("autoFastRunDash", "AUTO_FAST_RUN_DASH");
		addCollapsibleBool("fastRunCameraEffectEnabled", "FAST_RUN_CAMERA_EFFECT_ENABLED", FAST_RUN_CAMERA_GROUP);
		beginGroup(FAST_RUN_CAMERA_GROUP);
		addDouble("fastRunCameraFovBoostDegrees", "FAST_RUN_CAMERA_FOV_BOOST_DEGREES", 0.0, 30.0, 0.5, 1);
		addDouble("fastRunCameraRadialStretchStrength", "FAST_RUN_CAMERA_RADIAL_STRETCH_STRENGTH", 0.0, 0.25, 0.005, 3);
		addBool("fastRunSpeedLinesEnabled", "FAST_RUN_SPEED_LINES_ENABLED");
		addDouble("fastRunSpeedLineIntensity", "FAST_RUN_SPEED_LINE_INTENSITY", 0.0, 1.0, 0.05, 2);
		addDouble("fastRunSpeedLineDensity", "FAST_RUN_SPEED_LINE_DENSITY", 0.05, 1.0, 0.05, 2);
		addDouble("fastRunSpeedLineSpeed", "FAST_RUN_SPEED_LINE_SPEED", 0.0, 8.0, 0.05, 2);
		addDouble("fastRunSpeedLineLength", "FAST_RUN_SPEED_LINE_LENGTH", 0.05, 0.8, 0.01, 2);
		addDouble("fastRunSpeedLineCenterClearRadius", "FAST_RUN_SPEED_LINE_CENTER_CLEAR_RADIUS", 0.0, 0.8, 0.01, 2);
		addDouble("fastRunSpeedLineOuterFadeStart", "FAST_RUN_SPEED_LINE_OUTER_FADE_START", 0.5, 1.0, 0.01, 2);
		addDouble("fastRunDynamicEffectFullSpeedMultiplier", "FAST_RUN_DYNAMIC_EFFECT_FULL_SPEED_MULTIPLIER", 1.1, 4.0, 0.05, 2);
		addDouble("fastRunDynamicBlurStrengthMultiplier", "FAST_RUN_DYNAMIC_BLUR_STRENGTH_MULTIPLIER", 1.0, 5.0, 0.05, 2);
		addDouble("fastRunDynamicBlurInwardShift", "FAST_RUN_DYNAMIC_BLUR_INWARD_SHIFT", 0.0, 0.4, 0.01, 2);
		addDouble("fastRunDynamicSpeedLineSpeedMultiplier", "FAST_RUN_DYNAMIC_SPEED_LINE_SPEED_MULTIPLIER", 1.0, 4.0, 0.05, 2);
		addDouble("fastRunCameraBlurStrength", "FAST_RUN_CAMERA_BLUR_STRENGTH", 0.0, 0.15, 0.005, 3);
		addInt("fastRunCameraBlurSamples", "FAST_RUN_CAMERA_BLUR_SAMPLES", 1, 8, 1);
		addDouble("fastRunCameraEdgeStart", "FAST_RUN_CAMERA_EDGE_START", 0.0, 0.99, 0.01);
		addDouble("fastRunCameraEdgeFull", "FAST_RUN_CAMERA_EDGE_FULL", 0.01, 1.0, 0.01);
		addDouble("fastRunCameraWarpStrength", "FAST_RUN_CAMERA_WARP_STRENGTH", 0.0, 0.20, 0.005, 3);
		addInt("fastRunCameraFadeInTicks", "FAST_RUN_CAMERA_FADE_IN_TICKS", 1, 40, 1);
		addInt("fastRunCameraFadeOutTicks", "FAST_RUN_CAMERA_FADE_OUT_TICKS", 1, 40, 1);
		endGroup();
		addBool("useEpicParCoolDefaultCatLeapAnimation", "USE_EPIC_PARCOOL_DEFAULT_CAT_LEAP_ANIMATION");
		addDouble("movementAnimationSpeedCapMultiplier", "MOVEMENT_ANIMATION_SPEED_CAP_MULTIPLIER", 1.0, 3.0, 0.1);
		addDouble("movementAnimationMaxPlaySpeed", "MOVEMENT_ANIMATION_MAX_PLAY_SPEED", 1.16, 4.0, 0.05);

		// Phantom Ascent
		addHeader("Phantom Ascent");
		addBool("catLeapPrimesPhantomAscent", "CAT_LEAP_PRIMES_PHANTOM_ASCENT");
		addBool("wallJumpPrimesPhantomAscent", "WALL_JUMP_PRIMES_PHANTOM_ASCENT");
		addBool("climbUpPrimesPhantomAscent", "CLIMB_UP_PRIMES_PHANTOM_ASCENT");
		addBool("spiderWallJumpPrimesPhantomAscent", "SPIDER_WALL_JUMP_PRIMES_PHANTOM_ASCENT");
		addBool("replacePhantomAscentDoubleJumpAnimations", "REPLACE_PHANTOM_ASCENT_DOUBLE_JUMP_ANIMATIONS");
		addBool("disablePhantomAscentUnderwaterSwimming", "DISABLE_PHANTOM_ASCENT_UNDERWATER_SWIMMING");
		addDouble("phantomAscentFallProtectionDamageThreshold", "PHANTOM_ASCENT_FALL_PROTECTION_DAMAGE_THRESHOLD", 0.0, 100.0, 0.5);

		// Demolition Leap
		addHeader("Demolition Leap");
		addBool("demolitionLeapShiftSpaceReplacement", "DEMOLITION_LEAP_SHIFT_SPACE_REPLACEMENT");
		addBool("demolitionLeapAirDoubleJump", "DEMOLITION_LEAP_AIR_DOUBLE_JUMP");
		addBool("demolitionLeapChargeJumpAnimation", "DEMOLITION_LEAP_CHARGE_JUMP_ANIMATION");

		// WallJump
		addHeader("WallJump");
		addBool("autoSprintAfterWallJump", "AUTO_SPRINT_AFTER_WALL_JUMP");
		addBool("wallJumpPrimesAirAttack", "WALL_JUMP_PRIMES_AIR_ATTACK");
		addBool("taczShootDuringWallJump", "TACZ_SHOOT_DURING_WALL_JUMP");
		addDouble("wallJumpAirAttackFallProtectionDamageThreshold", "WALL_JUMP_AIR_ATTACK_FALL_PROTECTION_DAMAGE_THRESHOLD", 0.0, 100.0, 0.5);

		// Spider Techniques
		addHeader("Spider Techniques");
		addBool("disableVerticalWallRunWithSpiderTechniques", "DISABLE_VERTICAL_WALL_RUN_WITH_SPIDER_TECHNIQUES");
		addEnum("spiderTechniquesWallRunMode", "SPIDER_TECHNIQUES_WALL_RUN_MODE",
				new String[]{"DEFAULT", "PARCOOL", "WOM"});
		addDouble("parCoolWallRunAnimationTransition", "PARCOOL_WALL_RUN_ANIMATION_TRANSITION", 0.0, 0.5, 0.02);
		addDouble("spiderWallJumpWomFrontAngle", "SPIDER_WALL_JUMP_WOM_FRONT_ANGLE", 0.0, 90.0, 5.0);

		// Aqua Maneuvre
		addHeader("Aqua Maneuvre");
		addBool("aquaManeuvreFastSwimAnimation", "AQUA_MANEUVRE_FAST_SWIM_ANIMATION");

		// EpicFightX
		addHeader("EpicFightX");
		addBool("epicFightXCombatMasteryFastRunControlCompatibility", "EPICFIGHTX_COMBAT_MASTERY_FAST_RUN_CONTROL_COMPATIBILITY");
		addEnum("epicFightXCombatMasterySprintTriggerMode", "EPICFIGHTX_COMBAT_MASTERY_SPRINT_TRIGGER_MODE",
				new String[]{"Toggle", "Auto", "PressKey"});

		// Vault
		addHeader("Vault");
		addBool("fastRunVaultChainFix", "FAST_RUN_VAULT_CHAIN_FIX");
		addBool("vaultStartFastRunGrace", "VAULT_START_FAST_RUN_GRACE");
		addDouble("vaultHeightScale", "VAULT_HEIGHT_SCALE", 0.86, 2.0, 0.1);

		// Climb
		addHeader("Climb");
		addDouble("epicParCoolClimbUpVerticalVelocity", "EPIC_PARCOOL_CLIMB_UP_VERTICAL_VELOCITY", 0.6, 0.8, 0.05);
		addDouble("epicParCoolClimbUpLateralAirControlVelocity", "EPIC_PARCOOL_CLIMB_UP_LATERAL_AIR_CONTROL_VELOCITY", 0.0, 0.05, 0.01);
		addInt("epicParCoolClimbUpLateralAirControlTicks", "EPIC_PARCOOL_CLIMB_UP_LATERAL_AIR_CONTROL_TICKS", 0, 20, 1);

		// Sandevistan
		addHeader("Sandevistan");
		addCollapsibleBool("sandevistanEnabled", "SANDEVISTAN_ENABLED", SANDEVISTAN_AFTERIMAGE_GROUP);
		beginGroup(SANDEVISTAN_AFTERIMAGE_GROUP);
		addInt("sandevistanAfterimageMaxCount", "SANDEVISTAN_AFTERIMAGE_MAX_COUNT", 1, 64, 1);
		addInt("sandevistanRemoteAfterimageMaxCount", "SANDEVISTAN_REMOTE_AFTERIMAGE_MAX_COUNT", 1, 64, 1);
		addInt("sandevistanAfterimageLifetimeTicks", "SANDEVISTAN_AFTERIMAGE_LIFETIME_TICKS", 1, 100, 1);
		addDouble("sandevistanAfterimageMinDistance", "SANDEVISTAN_AFTERIMAGE_MIN_DISTANCE", 0.0, 2.0, 0.05);
		addInt("sandevistanStationaryActionAfterimageIntervalTicks", "SANDEVISTAN_STATIONARY_ACTION_AFTERIMAGE_INTERVAL_TICKS", 1, 40, 1);
		addInt("sandevistanStationaryActionAfterimageDisplayDelayTicks", "SANDEVISTAN_STATIONARY_ACTION_AFTERIMAGE_DISPLAY_DELAY_TICKS", 0, 40, 1);
		addInt("sandevistanStationaryActionAfterimageLifetimeTicks", "SANDEVISTAN_STATIONARY_ACTION_AFTERIMAGE_LIFETIME_TICKS", 1, 100, 1);
		addDouble("sandevistanStationaryActionAfterimageAlpha", "SANDEVISTAN_STATIONARY_ACTION_AFTERIMAGE_ALPHA", 0.05, 1.0, 0.05);
		addDouble("sandevistanStationaryActionAfterimageEndAlpha", "SANDEVISTAN_STATIONARY_ACTION_AFTERIMAGE_END_ALPHA", 0.0, 1.0, 0.05);
		addDouble("sandevistanAfterimageAlpha", "SANDEVISTAN_AFTERIMAGE_ALPHA", 0.05, 1.0, 0.05);
		endGroup();
		addCollapsibleBool("sandevistanFilterEnabled", "SANDEVISTAN_FILTER_ENABLED", SANDEVISTAN_FILTER_GROUP);
		beginGroup(SANDEVISTAN_FILTER_GROUP);
		addDouble("sandevistanFilterIntensity", "SANDEVISTAN_FILTER_INTENSITY", 0.0, 1.0, 0.05);
		addInt("sandevistanFilterFadeInTicks", "SANDEVISTAN_FILTER_FADE_IN_TICKS", 1, 40, 1);
		addInt("sandevistanFilterFadeOutTicks", "SANDEVISTAN_FILTER_FADE_OUT_TICKS", 1, 40, 1);
		endGroup();
		addCollapsibleBool("sandevistanEdgeBlurEnabled", "SANDEVISTAN_EDGE_BLUR_ENABLED", SANDEVISTAN_EDGE_BLUR_GROUP);
		beginGroup(SANDEVISTAN_EDGE_BLUR_GROUP);
		addDouble("sandevistanEdgeBlurIntensity", "SANDEVISTAN_EDGE_BLUR_INTENSITY", 0.0, 1.0, 0.05);
		addDouble("sandevistanEdgeBlurStrength", "SANDEVISTAN_EDGE_BLUR_STRENGTH", 0.0, 0.6, 0.01, 3);
		addInt("sandevistanEdgeBlurSamples", "SANDEVISTAN_EDGE_BLUR_SAMPLES", 1, 12, 1);
		addDouble("sandevistanEdgeBlurStart", "SANDEVISTAN_EDGE_BLUR_START", 0.0, 0.99, 0.01);
		addDouble("sandevistanEdgeBlurFull", "SANDEVISTAN_EDGE_BLUR_FULL", 0.01, 1.0, 0.01);
		endGroup();
		addCollapsibleBool("sandevistanEdgeWarpEnabled", "SANDEVISTAN_EDGE_WARP_ENABLED", SANDEVISTAN_EDGE_WARP_GROUP);
		beginGroup(SANDEVISTAN_EDGE_WARP_GROUP);
		addDouble("sandevistanEdgeWarpStrength", "SANDEVISTAN_EDGE_WARP_STRENGTH", 0.0, 0.35, 0.01, 3);
		addInt("sandevistanEdgeWarpDurationTicks", "SANDEVISTAN_EDGE_WARP_DURATION_TICKS", 1, 40, 1);
		addInt("sandevistanEdgeWarpRiseTicks", "SANDEVISTAN_EDGE_WARP_RISE_TICKS", 0, 10, 1);
		addDouble("sandevistanEdgeWarpStart", "SANDEVISTAN_EDGE_WARP_START", 0.0, 0.99, 0.01);
		addDouble("sandevistanEdgeWarpFull", "SANDEVISTAN_EDGE_WARP_FULL", 0.01, 1.0, 0.01);
		endGroup();
		addBool("sandevistanChromaticAberrationEnabled", "SANDEVISTAN_CHROMATIC_ABERRATION_ENABLED");
		addDouble("sandevistanChromaticAberrationStrength", "SANDEVISTAN_CHROMATIC_ABERRATION_STRENGTH", 0.0, 0.04, 0.001, 3);
		addBool("sandevistanActivationFlashEnabled", "SANDEVISTAN_ACTIVATION_FLASH_ENABLED");
		addDouble("sandevistanActivationFlashStrength", "SANDEVISTAN_ACTIVATION_FLASH_STRENGTH", 0.0, 1.0, 0.05);

		// Debug
		addHeader("Debug");
		addBool("debugSpiderTechniquesAttackState", "DEBUG_SPIDER_TECHNIQUES_ATTACK_STATE");
		addBool("debugSpiderWallRunState", "DEBUG_SPIDER_WALL_RUN_STATE");
		addBool("debugDemolitionLeapState", "DEBUG_DEMOLITION_LEAP_STATE");
		addBool("debugActionArbitrationState", "DEBUG_ACTION_ARBITRATION_STATE");
		addBool("debugClingToCliffState", "DEBUG_CLING_TO_CLIFF_STATE");
		addBool("debugAquaManeuvreFastSwimState", "DEBUG_AQUA_MANEUVRE_FAST_SWIM_STATE");
		addBool("debugEpicFightXCombatMasterySprintState", "DEBUG_EPICFIGHTX_COMBAT_MASTERY_SPRINT_STATE");
		addBool("debugVaultState", "DEBUG_VAULT_STATE");
		addBool("debugGliderState", "DEBUG_GLIDER_STATE");
		addBool("debugNaturalSprinterFastRunStepState", "DEBUG_NATURAL_SPRINTER_FAST_RUN_STEP_STATE");
		addBool("debugExhaustionPoseState", "DEBUG_EXHAUSTION_POSE_STATE");
		addBool("debugEpicFightAnimationHud", "DEBUG_EPIC_FIGHT_ANIMATION_HUD");
		addBool("debugCameraEventState", "DEBUG_CAMERA_EVENT_STATE");
		addBool("debugSandevistanPerformance", "DEBUG_SANDEVISTAN_PERFORMANCE");
		addInt("debugSandevistanPerformanceThresholdMs", "DEBUG_SANDEVISTAN_PERFORMANCE_THRESHOLD_MS", 16, 250, 1);
	}

	private static void addHeader(String title) {
		addRow(new Row(title));
	}

	private static void addBool(String key, String fieldName) {
		addRow(new Row(key, fieldName));
	}

	private static void addCollapsibleBool(String key, String fieldName, String groupId) {
		Row row = new Row(key, fieldName);
		row.collapsibleGroupId = groupId;
		addRow(row);
	}

	private static void addDouble(String key, String fieldName, double min, double max, double step) {
		addDouble(key, fieldName, min, max, step, 2);
	}

	private static void addDouble(String key, String fieldName, double min, double max, double step, int precision) {
		addRow(new Row(key, fieldName, min, max, step, precision));
	}

	private static void addInt(String key, String fieldName, int min, int max, int step) {
		addRow(new Row(key, fieldName, min, max, step));
	}

	private static void addEnum(String key, String fieldName, String[] values) {
		addRow(new Row(key, fieldName, values));
	}

	private static void addRow(Row row) {
		row.groupId = activeGroupId;
		ROWS.add(row);
	}

	private static void beginGroup(String groupId) {
		activeGroupId = groupId;
	}

	private static void endGroup() {
		activeGroupId = null;
	}

	private final Checkbox[] boolCheckboxes;
	private final Button resetDefaultsButton;
	private final List<Row> visibleRows = new ArrayList<>();
	private final Set<String> expandedGroups = new HashSet<>();
	private int lastContentTop;

	public EpmConfigSettingScreen(Component title, ActionInfo info, ColorTheme theme) {
		super(title, info, theme);
		this.currentScreen = 4;
		this.resetDefaultsButton = Button.builder(
				Component.translatable("epic_parcool_momentum.configuration.resetDefaults"),
				button -> resetDisplayedValuesToDefaults())
				.bounds(0, 0, 200, RESET_BUTTON_HEIGHT)
				.build();

		// Count bool rows for checkbox array
		int boolCount = 0;
		for (Row row : ROWS) {
			if (row.kind == Kind.BOOL) boolCount++;
		}
		boolCheckboxes = new Checkbox[boolCount];

		int cbIdx = 0;
		for (int i = 0; i < ROWS.size(); i++) {
			Row row = ROWS.get(i);
			if (row.kind == Kind.BOOL) {
				row.widgetIndex = cbIdx;
				String name = Component.translatable("epic_parcool_momentum.configuration." + row.key).getString();
				boolCheckboxes[cbIdx] = new Checkbox(0, 0, 0, 21, Component.literal(name), readBoolField(row.fieldName));
				cbIdx++;
			} else if (row.kind == Kind.DOUBLE || row.kind == Kind.INT || row.kind == Kind.ENUM) {
				row.leftBtn = net.minecraft.client.gui.components.Button
						.builder(Component.literal("<"), btn -> row.decrement(EpmConfigSettingScreen.this))
						.pos(0, 0).size(15, 20).build();
				row.valueBtn = net.minecraft.client.gui.components.Button
						.builder(Component.literal(""), btn -> {})
						.pos(0, 0).size(60, 20).build();
				row.rightBtn = net.minecraft.client.gui.components.Button
						.builder(Component.literal(">"), btn -> row.increment(EpmConfigSettingScreen.this))
						.pos(0, 0).size(15, 20).build();
			}
			if (row.collapsibleGroupId != null) {
				row.groupBtn = net.minecraft.client.gui.components.Button
						.builder(Component.literal("▶"), btn -> toggleGroup(row.collapsibleGroupId))
						.pos(0, 0).size(20, 20).build();
			}
		}
		rebuildVisibleRows();
	}

	private void toggleGroup(String groupId) {
		if (!expandedGroups.add(groupId)) {
			expandedGroups.remove(groupId);
		}
		rebuildVisibleRows();
	}

	private boolean isGroupExpanded(String groupId) {
		return groupId != null && expandedGroups.contains(groupId);
	}

	private void rebuildVisibleRows() {
		visibleRows.clear();
		for (Row row : ROWS) {
			if (row.groupId == null || isGroupExpanded(row.groupId)) {
				visibleRows.add(row);
			}
		}
		int maxTopIndex = Math.max(0, visibleRows.size() - Math.max(1, viewableItemCount));
		topIndex = Math.max(0, Math.min(topIndex, maxTopIndex));
	}

	// ---- Reflection helpers ----

	private boolean readBoolField(String fieldName) {
		try {
			Field f = EPMConfig.class.getDeclaredField(fieldName);
			f.setAccessible(true);
			Object v = f.get(null);
			if (v instanceof net.minecraftforge.common.ForgeConfigSpec.BooleanValue bv) return bv.get();
		} catch (Exception ignored) {}
		return false;
	}

	private double readDoubleField(String fieldName) {
		try {
			Field f = EPMConfig.class.getDeclaredField(fieldName);
			f.setAccessible(true);
			Object v = f.get(null);
			if (v instanceof net.minecraftforge.common.ForgeConfigSpec.DoubleValue dv) return dv.get();
		} catch (Exception ignored) {}
		return 0.0;
	}

	private int readIntField(String fieldName) {
		try {
			Field f = EPMConfig.class.getDeclaredField(fieldName);
			f.setAccessible(true);
			Object v = f.get(null);
			if (v instanceof net.minecraftforge.common.ForgeConfigSpec.IntValue iv) return iv.get();
		} catch (Exception ignored) {}
		return 0;
	}

	private String readEnumField(String fieldName) {
		try {
			Field f = EPMConfig.class.getDeclaredField(fieldName);
			f.setAccessible(true);
			Object v = f.get(null);
			if (v instanceof net.minecraftforge.common.ForgeConfigSpec.EnumValue<?> ev) return String.valueOf(ev.get());
		} catch (Exception ignored) {}
		return "";
	}

	private void writeDoubleField(String fieldName, double value) {
		try {
			Field f = EPMConfig.class.getDeclaredField(fieldName);
			f.setAccessible(true);
			Object obj = f.get(null);
			if (obj instanceof net.minecraftforge.common.ForgeConfigSpec.DoubleValue dv) dv.set(value);
		} catch (Exception e) {
			EPM.LOGGER.error("[EPM] Failed to write double field: {}", fieldName, e);
		}
	}

	private void writeIntField(String fieldName, int value) {
		try {
			Field f = EPMConfig.class.getDeclaredField(fieldName);
			f.setAccessible(true);
			Object obj = f.get(null);
			if (obj instanceof net.minecraftforge.common.ForgeConfigSpec.IntValue iv) iv.set(value);
		} catch (Exception e) {
			EPM.LOGGER.error("[EPM] Failed to write int field: {}", fieldName, e);
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private void writeEnumField(String fieldName, String value) {
		try {
			Field f = EPMConfig.class.getDeclaredField(fieldName);
			f.setAccessible(true);
			Object obj = f.get(null);
			if (obj instanceof net.minecraftforge.common.ForgeConfigSpec.EnumValue ev) {
				for (Enum<?> e : ((Class<Enum>) ev.get().getClass()).getEnumConstants()) {
					if (e.name().equals(value)) {
						ev.set(e);
						return;
					}
				}
			}
		} catch (Exception e) {
			EPM.LOGGER.error("[EPM] Failed to write enum field: {}", fieldName, e);
		}
	}

	// ---- Scroll ----

	@Override
	protected boolean isDownScrollable() {
		int rowCount = visibleRows == null ? ROWS.size() : visibleRows.size();
		return topIndex + viewableItemCount < rowCount;
	}

	// ---- Render ----

	@Override
	protected void renderContents(GuiGraphics graphics, int mouseX, int mouseY,
			float partialTick, int topOffset, int bottomOffset) {
		lastContentTop = topOffset;
		int contentWidth = width - 80;
		int resetButtonY = height - bottomOffset - RESET_BUTTON_HEIGHT - RESET_BUTTON_MARGIN;
		int contentHeight = Math.max(21, resetButtonY - topOffset - RESET_BUTTON_MARGIN);
		viewableItemCount = contentHeight / 21;
		int maxTopIndex = Math.max(0, visibleRows.size() - Math.max(1, viewableItemCount));
		topIndex = Math.max(0, Math.min(topIndex, maxTopIndex));

		for (Checkbox cb : boolCheckboxes) {
			cb.setWidth(0);
		}

		int visibleEnd = Math.min(topIndex + viewableItemCount, visibleRows.size());
		for (int i = topIndex; i < visibleEnd; i++) {
			Row row = visibleRows.get(i);
			int y = topOffset + 21 * (i - topIndex);

			if (row.kind == Kind.HEADER) {
				graphics.drawString(font, Component.literal(row.title), 43, y + 6, color.getStrongText());
				graphics.fill(40, y + 20, width - 40, y + 21, color.getStrongText());
				continue;
			}

			if (row.kind == Kind.BOOL) {
				// Checkbox renders its own label
				Checkbox cb = boolCheckboxes[row.widgetIndex];
				int checkboxX = row.groupId != null ? 55 : 41;
				if (row.collapsibleGroupId != null) {
					boolean expanded = isGroupExpanded(row.collapsibleGroupId);
					row.groupBtn.setMessage(Component.literal(expanded ? "▼" : "▶"));
					row.groupBtn.setX(41);
					row.groupBtn.setY(y);
					row.groupBtn.setWidth(20);
					row.groupBtn.setHeight(20);
					row.groupBtn.render(graphics, mouseX, mouseY, partialTick);
					checkboxX = 63;
				}
				cb.setX(checkboxX);
				cb.setY(y);
				cb.setWidth(contentWidth - (checkboxX - 41));
				cb.setHeight(20);
				cb.render(graphics, mouseX, mouseY, partialTick);
			} else {
				// Label for numeric/enum (not auto-rendered by a widget)
				String label = Component.translatable("epic_parcool_momentum.configuration." + row.key).getString();
				graphics.drawString(font, label, row.groupId != null ? 57 : 43, y + 6, color.getText());
				// Numeric/enum: value display + arrow buttons
				String valStr = row.getValueString(this);
				int arrowW = 15;
				int valW = font.width(valStr) + 16;
				int totalW = arrowW + valW + arrowW;
				int startX = width - 45 - totalW;

				// Left arrow
				row.leftBtn.setX(startX);
				row.leftBtn.setY(y);
				row.leftBtn.setWidth(arrowW);
				row.leftBtn.setHeight(20);
				row.leftBtn.render(graphics, mouseX, mouseY, partialTick);

				// Value
				row.valueBtn.setMessage(Component.literal(valStr));
				row.valueBtn.setX(startX + arrowW);
				row.valueBtn.setY(y);
				row.valueBtn.setWidth(valW);
				row.valueBtn.setHeight(20);
				row.valueBtn.active = true;
				row.valueBtn.render(graphics, mouseX, mouseY, partialTick);

				// Right arrow
				row.rightBtn.setX(startX + arrowW + valW);
				row.rightBtn.setY(y);
				row.rightBtn.setWidth(arrowW);
				row.rightBtn.setHeight(20);
				row.rightBtn.render(graphics, mouseX, mouseY, partialTick);
			}

			graphics.fill(40, y + 20, width - 40, y + 21, color.getSubSeparator());
		}

		graphics.fill(width - 40, topOffset, width - 40 + 1, topOffset + contentHeight, color.getSeparator());
		graphics.fill(40, topOffset, 41, topOffset + contentHeight, color.getSeparator());

		int resetButtonWidth = Math.max(80, Math.min(240, width - 80));
		resetDefaultsButton.setX((width - resetButtonWidth) / 2);
		resetDefaultsButton.setY(resetButtonY);
		resetDefaultsButton.setWidth(resetButtonWidth);
		resetDefaultsButton.setHeight(RESET_BUTTON_HEIGHT);
		resetDefaultsButton.render(graphics, mouseX, mouseY, partialTick);

		if (mouseX >= 41 && mouseX < width - 40 && mouseY >= topOffset && mouseY < topOffset + contentHeight) {
			int hoveredIndex = topIndex + (mouseY - topOffset) / 21;
			if (hoveredIndex >= topIndex && hoveredIndex < visibleEnd) {
				Row hoveredRow = visibleRows.get(hoveredIndex);
				if (hoveredRow.kind != Kind.HEADER) {
					String tooltipKey;
					if (hoveredRow.collapsibleGroupId != null && mouseX < 61) {
						String action = isGroupExpanded(hoveredRow.collapsibleGroupId) ? "collapse" : "expand";
						tooltipKey = "epic_parcool_momentum.configuration." + hoveredRow.collapsibleGroupId
								+ "." + action + ".tooltip";
					} else {
						tooltipKey = "epic_parcool_momentum.configuration." + hoveredRow.key + ".tooltip";
					}
					Component tooltip = Component.translatable(tooltipKey);
					if (!tooltipKey.equals(tooltip.getString())) {
						graphics.renderTooltip(font, font.split(tooltip, Math.min(360, width - 100)), mouseX, mouseY);
					}
				}
			}
		}
	}

	// ---- Input ----

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int type) {
		if (resetDefaultsButton.mouseClicked(mouseX, mouseY, type)) {
			return true;
		}

		int contentWidth = width - 80;
		int visibleEnd = Math.min(topIndex + viewableItemCount, visibleRows.size());
		for (int i = topIndex; i < visibleEnd; i++) {
			Row row = visibleRows.get(i);
			if (row.kind == Kind.HEADER) continue;

			if (row.kind == Kind.BOOL) {
				int y = lastContentTop + (i - topIndex) * 21;
				if (row.collapsibleGroupId != null) {
					row.groupBtn.setX(41);
					row.groupBtn.setY(y);
					row.groupBtn.setWidth(20);
					row.groupBtn.setHeight(20);
					if (row.groupBtn.mouseClicked(mouseX, mouseY, type)) return true;
				}
				Checkbox cb = boolCheckboxes[row.widgetIndex];
				int checkboxX = row.groupId != null ? 55 : row.collapsibleGroupId != null ? 63 : 41;
				cb.setX(checkboxX);
				cb.setY(y);
				cb.setWidth(contentWidth - (checkboxX - 41));
				cb.setHeight(20);
				if (cb.mouseClicked(mouseX, mouseY, type)) return true;
			} else {
				// Numeric/enum: check arrow button clicks
				if (row.leftBtn != null && row.leftBtn.mouseClicked(mouseX, mouseY, type)) return true;
				if (row.rightBtn != null && row.rightBtn.mouseClicked(mouseX, mouseY, type)) return true;
			}
		}
		return super.mouseClicked(mouseX, mouseY, type);
	}

	private void resetDisplayedValuesToDefaults() {
		for (Row row : ROWS) {
			if (row.fieldName != null) {
				resetFieldToDefault(row.fieldName);
			}
		}

		for (Row row : ROWS) {
			if (row.kind == Kind.BOOL) {
				String name = Component.translatable("epic_parcool_momentum.configuration." + row.key).getString();
				boolCheckboxes[row.widgetIndex] = new Checkbox(
						0,
						0,
						0,
						21,
						Component.literal(name),
						readBoolField(row.fieldName));
			}
		}

		topIndex = 0;
		EPMConfig.SPEC.save();
		EPM.LOGGER.info("[EPM] Config values reset to defaults from GUI");
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private void resetFieldToDefault(String fieldName) {
		try {
			Field field = EPMConfig.class.getDeclaredField(fieldName);
			field.setAccessible(true);
			Object value = field.get(null);
			if (value instanceof net.minecraftforge.common.ForgeConfigSpec.ConfigValue configValue) {
				configValue.set(configValue.getDefault());
			}
		} catch (Exception exception) {
			EPM.LOGGER.error("[EPM] Failed to reset config field: {}", fieldName, exception);
		}
	}

	// ---- Save ----

	@Override
	protected void save() {
		for (Row row : ROWS) {
			if (row.kind == Kind.BOOL) {
				writeBoolField(row.fieldName, boolCheckboxes[row.widgetIndex].selected());
			}
		}
		EPMConfig.SPEC.save();
		EPM.LOGGER.info("[EPM] Config saved from GUI");
	}

	private void writeBoolField(String fieldName, boolean value) {
		try {
			Field f = EPMConfig.class.getDeclaredField(fieldName);
			f.setAccessible(true);
			Object obj = f.get(null);
			if (obj instanceof net.minecraftforge.common.ForgeConfigSpec.BooleanValue bv) {
				bv.set(value);
			}
		} catch (Exception e) {
			EPM.LOGGER.error("[EPM] Failed to write bool field: {}", fieldName, e);
		}
	}

	// ---- Row model ----

	private enum Kind {HEADER, BOOL, DOUBLE, INT, ENUM}

	private static class Row {
		final Kind kind;
		final String title;          // HEADER
		final String key;            // FIELD
		final String fieldName;      // FIELD
		final double dMin, dMax, dStep; // DOUBLE
		final int dPrecision;             // DOUBLE
		final int iMin, iMax, iStep;    // INT
		final String[] enumValues;       // ENUM
		String groupId;
		String collapsibleGroupId;
		int widgetIndex = -1;            // index into boolCheckboxes or -1
		net.minecraft.client.gui.components.Button groupBtn, leftBtn, valueBtn, rightBtn;

		// Header
		Row(String title) {
			this.kind = Kind.HEADER;
			this.title = title;
			this.key = null; this.fieldName = null;
			this.dMin = 0; this.dMax = 0; this.dStep = 0;
			this.dPrecision = 0;
			this.iMin = 0; this.iMax = 0; this.iStep = 0;
			this.enumValues = null;
		}

		// Bool
		Row(String key, String fieldName) {
			this.kind = Kind.BOOL;
			this.title = null;
			this.key = key; this.fieldName = fieldName;
			this.dMin = 0; this.dMax = 0; this.dStep = 0;
			this.dPrecision = 0;
			this.iMin = 0; this.iMax = 0; this.iStep = 0;
			this.enumValues = null;
		}

		// Double
		Row(String key, String fieldName, double min, double max, double step, int precision) {
			this.kind = Kind.DOUBLE;
			this.title = null;
			this.key = key; this.fieldName = fieldName;
			this.dMin = min; this.dMax = max; this.dStep = step;
			this.dPrecision = precision;
			this.iMin = 0; this.iMax = 0; this.iStep = 0;
			this.enumValues = null;
		}

		// Int
		Row(String key, String fieldName, int min, int max, int step) {
			this.kind = Kind.INT;
			this.title = null;
			this.key = key; this.fieldName = fieldName;
			this.dMin = 0; this.dMax = 0; this.dStep = 0;
			this.dPrecision = 0;
			this.iMin = min; this.iMax = max; this.iStep = step;
			this.enumValues = null;
		}

		// Enum
		Row(String key, String fieldName, String[] values) {
			this.kind = Kind.ENUM;
			this.title = null;
			this.key = key; this.fieldName = fieldName;
			this.dMin = 0; this.dMax = 0; this.dStep = 0;
			this.dPrecision = 0;
			this.iMin = 0; this.iMax = 0; this.iStep = 0;
			this.enumValues = values;
		}

		String getValueString(EpmConfigSettingScreen s) {
			return switch (kind) {
				case DOUBLE -> String.format(Locale.ROOT, "%." + dPrecision + "f", s.readDoubleField(fieldName));
				case INT -> String.valueOf(s.readIntField(fieldName));
				case ENUM -> translatedEnumValue(s.readEnumField(fieldName));
				default -> "";
			};
		}

		private String translatedEnumValue(String value) {
			String translationKey = "epic_parcool_momentum.configuration." + key + "." + value.toLowerCase(Locale.ROOT);
			String translated = Component.translatable(translationKey).getString();
			return translationKey.equals(translated) ? value : translated;
		}

		void increment(EpmConfigSettingScreen s) {
			switch (kind) {
				case DOUBLE -> {
					double v = s.readDoubleField(fieldName) + dStep;
					if (v > dMax) v = dMax;
					s.writeDoubleField(fieldName, v);
				}
				case INT -> {
					int v = s.readIntField(fieldName) + iStep;
					if (v > iMax) v = iMax;
					s.writeIntField(fieldName, v);
				}
				case ENUM -> {
					String cur = s.readEnumField(fieldName);
					for (int idx = 0; idx < enumValues.length; idx++) {
						if (enumValues[idx].equals(cur)) {
							s.writeEnumField(fieldName, enumValues[(idx + 1) % enumValues.length]);
							return;
						}
					}
				}
			}
			EPMConfig.SPEC.save();
		}

		void decrement(EpmConfigSettingScreen s) {
			switch (kind) {
				case DOUBLE -> {
					double v = s.readDoubleField(fieldName) - dStep;
					if (v < dMin) v = dMin;
					s.writeDoubleField(fieldName, v);
				}
				case INT -> {
					int v = s.readIntField(fieldName) - iStep;
					if (v < iMin) v = iMin;
					s.writeIntField(fieldName, v);
				}
				case ENUM -> {
					String cur = s.readEnumField(fieldName);
					for (int idx = 0; idx < enumValues.length; idx++) {
						if (enumValues[idx].equals(cur)) {
							int prev = (idx - 1 + enumValues.length) % enumValues.length;
							s.writeEnumField(fieldName, enumValues[prev]);
							return;
						}
					}
				}
			}
			EPMConfig.SPEC.save();
		}
	}
}
