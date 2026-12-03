package dev.spake404.epm.wom.spider;

import dev.spake404.epm.animation.AnimationQuery;
import dev.spake404.epm.animation.WomAnimationRefs;
import dev.spake404.epm.compat.WomCompatBridge;
import dev.spake404.epm.config.EPMConfig;
import dev.spake404.epm.EPM;
import dev.spake404.epm.parcool.ParCoolVaultState;
import java.util.WeakHashMap;

import com.alrex.parcool.common.capability.Parkourability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import reascer.wom.skill.WOMSkillDataKeys;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.entity.eventlistener.MovementInputEvent;

public final class WomOriginalSpiderWallRunDirectionFix {
	private static final WeakHashMap<Player, Direction> ACTIVE_SIDE_WALLS = new WeakHashMap<>();

	private WomOriginalSpiderWallRunDirectionFix() {
	}

	public static boolean beforeOriginalInput(SkillContainer container, MovementInputEvent event) {
		if (container == null || event == null) {
			return false;
		}

		PlayerPatch<?> playerPatch = event.getPlayerPatch();
		Player player = playerPatch == null ? null : playerPatch.getOriginal();
		if (!WomSpiderWallRunModeGate.canStabilizeOriginalWomWallRun(player, playerPatch)) {
			clearPlayer(player);
			return false;
		}
		if (ParCoolVaultState.isActiveOrAnimating(player, playerPatch)) {
			releaseForParCoolVault(player, playerPatch);
			return true;
		}

		int wallRunning = wallRunningState(container);
		if (isParCoolWallJumpActive(player, playerPatch)) {
			releaseSideWallForParCoolWallJump(player, playerPatch);
			return false;
		}
		if (isWomWallBackflipState(wallRunning, playerPatch)) {
			clearPlayer(player);
			return false;
		}

		Input input = event.getMovementInput();
		int sideInput = sideInput(input);
		if (!isSideWallRunState(sideInput)) {
			Direction activeWall = ACTIVE_SIDE_WALLS.get(player);
			clearPlayer(player);
			if (isSideWallRunState(wallRunning) || activeWall != null) {
				WomOriginalSpiderWallRunDiagnostics.logSideWallStateRelease(
						container,
						event,
						"head",
						input != null && input.up ? "side_to_vertical_input" : "side_input_released",
						activeWall);
			}
			return false;
		}

		updateWallProbeState(player, playerPatch, sideInput, "head");
		return false;
	}

	public static void stabilizeSideWallRun(SkillContainer container, MovementInputEvent event) {
		if (container == null || event == null) {
			return;
		}

		PlayerPatch<?> playerPatch = event.getPlayerPatch();
		Player player = playerPatch == null ? null : playerPatch.getOriginal();
		if (!WomSpiderWallRunModeGate.canStabilizeOriginalWomWallRun(player, playerPatch)) {
			clearPlayer(player);
			return;
		}
		if (ParCoolVaultState.isActiveOrAnimating(player, playerPatch)) {
			releaseForParCoolVault(player, playerPatch);
			return;
		}

		int wallRunning = wallRunningState(container);
		if (isParCoolWallJumpActive(player, playerPatch)) {
			releaseSideWallForParCoolWallJump(player, playerPatch);
			return;
		}
		if (isWomWallBackflipState(wallRunning, playerPatch)) {
			clearPlayer(player);
			return;
		}
		if (!isSideWallRunState(wallRunning)) {
			Direction activeWall = ACTIVE_SIDE_WALLS.get(player);
			clearPlayer(player);
			if (activeWall != null) {
				WomOriginalSpiderWallRunDiagnostics.logSideWallStateRelease(
						container,
						event,
						"tail",
						wallGlideState(container) ? "final_wall_glide_state" : "final_non_side_wallrun_state",
						activeWall);
			}
			return;
		}

		Input input = event.getMovementInput();
		int sideInput = sideInput(input);
		if (!isSideWallRunState(sideInput)) {
			Direction activeWall = ACTIVE_SIDE_WALLS.get(player);
			clearPlayer(player);
			WomOriginalSpiderWallRunDiagnostics.logSideWallStateRelease(
					container,
					event,
					"tail",
					input != null && input.up ? "side_to_vertical_input" : "side_input_released",
					activeWall);
			return;
		}
		updateWallProbeState(player, playerPatch, sideInput, "tail");
	}

	public static float wallProbeYaw(Player player) {
		if (player == null) {
			return 0.0F;
		}

		PlayerPatch<?> playerPatch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
		if (!WomSpiderWallRunModeGate.canStabilizeOriginalWomWallRun(player, playerPatch)) {
			clearPlayer(player);
			return player.yHeadRot;
		}
		if (ParCoolVaultState.isActiveOrAnimating(player, playerPatch)) {
			clearPlayer(player);
			return player.yHeadRot;
		}

		return activeSideWallYaw(player, player.yHeadRot, "wall_probe");
	}

	public static float wallRunMovementYaw(Player player, float partialTick, float fallbackYaw) {
		if (player == null) {
			return fallbackYaw;
		}

		PlayerPatch<?> playerPatch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
		if (!WomSpiderWallRunModeGate.canStabilizeOriginalWomWallRun(player, playerPatch)) {
			clearPlayer(player);
			return fallbackYaw;
		}
		if (ParCoolVaultState.isActiveOrAnimating(player, playerPatch)) {
			clearPlayer(player);
			return fallbackYaw;
		}

		return activeSideWallYaw(player, fallbackYaw, "wall_run_movement");
	}

	public static Direction activeWallDirection(Player player) {
		return player == null ? null : ACTIVE_SIDE_WALLS.get(player);
	}

	static boolean isCrouchControlDown(Player player) {
		if (player != null && player.isCrouching()) {
			return true;
		}

		Minecraft minecraft = Minecraft.getInstance();
		return minecraft != null && minecraft.options != null && minecraft.options.keyShift.isDown();
	}

	static boolean isRestartReleaseRequired(Player player) {
		return false;
	}

	static boolean isSideJumpReleased(Player player) {
		return true;
	}
	public static void releaseSideWallForParCoolWallJump(Player player, PlayerPatch<?> playerPatch) {
		clearPlayer(player);
		WomCompatBridge.instance().clearSpiderWallRunState(playerPatch);
		if (playerPatch instanceof LocalPlayerPatch localPlayerPatch) {
			stopWallRunAnimationsOnly(localPlayerPatch);
		}
	}

	public static void releaseForParCoolVault(Player player, PlayerPatch<?> playerPatch) {
		clearPlayer(player);
		WomCompatBridge.instance().clearSpiderWallRunState(playerPatch);
		if (playerPatch instanceof LocalPlayerPatch localPlayerPatch) {
			stopWallRunAnimationsOnly(localPlayerPatch);
		}
	}

	private static Direction updateWallProbeState(Player player, PlayerPatch<?> playerPatch, int sideInput, String phase) {
		if (player == null || !isSideWallRunState(sideInput)) {
			return null;
		}

		Direction activeWall = ACTIVE_SIDE_WALLS.get(player);
		if (activeWall != null) {
			Direction cornerWall = WomSpiderWallCornerTransfer.findAdjacentCornerWall(player, activeWall, sideInput);
			if (cornerWall != null) {
				transferToCornerWall(player, playerPatch, activeWall, cornerWall, phase);
				return cornerWall;
			}
			if (WomSpiderWallContactResolver.hasAdjacentWallDirection(player, activeWall)) {
				return activeWall;
			}
			ACTIVE_SIDE_WALLS.remove(player);
		}

		Direction detectedWall = detectFacingWallDirection(player, playerPatch);
		if (detectedWall != null) {
			ACTIVE_SIDE_WALLS.put(player, detectedWall);
		}
		return detectedWall;
	}

	private static float activeSideWallYaw(Player player, float actualYaw, String source) {
		Direction activeWall = ACTIVE_SIDE_WALLS.get(player);
		if (activeWall == null) {
			return actualYaw;
		}

		Input input = player instanceof LocalPlayer localPlayer ? localPlayer.input : null;
		if (!isSideWallRunState(sideInput(input))) {
			ACTIVE_SIDE_WALLS.remove(player);
			WomOriginalSpiderWallRunDiagnostics.logYawDecision(
					player,
					source,
					"no_current_side_input",
					activeWall,
					actualYaw,
					actualYaw);
			return actualYaw;
		}
		if (!WomSpiderWallContactResolver.hasAdjacentWallDirection(player, activeWall)) {
			ACTIVE_SIDE_WALLS.remove(player);
			WomOriginalSpiderWallRunDiagnostics.logYawDecision(
					player,
					source,
					"active_side_wall_contact_lost",
					activeWall,
					actualYaw,
					actualYaw);
			return actualYaw;
		}

		float wallYaw = WomSpiderWallContactResolver.wallFacingYaw(player, activeWall);
		WomOriginalSpiderWallRunDiagnostics.logYawDecision(
				player,
				source,
				"active_side_wall",
				activeWall,
				actualYaw,
				wallYaw);
		return wallYaw;
	}

	private static void transferToCornerWall(Player player, PlayerPatch<?> playerPatch, Direction fromWall, Direction toWall, String phase) {
		ACTIVE_SIDE_WALLS.put(player, toWall);
		float yaw = WomSpiderWallYawLock.lockToWall(player, playerPatch, toWall, "corner_" + phase);
		if (!EPMConfig.debugSpiderWallRunState() || !EPM.LOGGER.isDebugEnabled()) {
			return;
		}

		Vec3 delta = player.getDeltaMovement();
		EPM.LOGGER.debug("[WomOriginalWallRun] cornerProbe phase={} fromWall={} toWall={} yaw={} pos=({}, {}, {}) delta=({}, {}, {})",
				phase,
				fromWall,
				toWall,
				Float.valueOf(yaw),
				Double.valueOf(player.getX()),
				Double.valueOf(player.getY()),
				Double.valueOf(player.getZ()),
				Double.valueOf(delta.x()),
				Double.valueOf(delta.y()),
				Double.valueOf(delta.z()));
	}

	private static Direction detectFacingWallDirection(Player player, PlayerPatch<?> playerPatch) {
		return WomSpiderWallContactResolver.detectAdjacentWallDirection(player, modelYaw(player, playerPatch));
	}

	private static float modelYaw(Player player, PlayerPatch<?> playerPatch) {
		if (WomSpiderWallRunControlAdapter.shouldUseOriginalWomWallRunControls(player, playerPatch)) {
			return player == null ? 0.0F : player.getViewYRot(1.0F);
		}
		if (playerPatch instanceof LocalPlayerPatch localPlayerPatch) {
			return localPlayerPatch.getModelYRot();
		}
		return player == null ? 0.0F : player.yBodyRot;
	}

	private static boolean isWomWallBackflipState(int wallRunning, PlayerPatch<?> playerPatch) {
		return wallRunning == -3 || WomAnimationRefs.isAny(currentBaseAnimation(playerPatch), WomAnimationRefs.wallBackflip());
	}

	private static AssetAccessor<?> currentBaseAnimation(PlayerPatch<?> playerPatch) {
		return AnimationQuery.currentAnimation(playerPatch);
	}

	private static boolean isParCoolWallJumpActive(Player player, PlayerPatch<?> playerPatch) {
		return isParCoolWallJumpActionActive(player) || isParCoolWallJumpAnimation(playerPatch);
	}

	private static boolean isParCoolWallJumpActionActive(Player player) {
		try {
			Parkourability parkourability = Parkourability.get(player);
			Class<?> wallJumpClass = parCoolActionClass("com.alrex.parcool.common.action.impl.WallJump");
			Object wallJump = parkourability == null || wallJumpClass == null ? null : parCoolAction(parkourability, wallJumpClass);
			return isParCoolActionDoing(wallJump);
		} catch (RuntimeException | LinkageError ignored) {
			return false;
		}
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static Object parCoolAction(Parkourability parkourability, Class<?> actionClass) {
		return parkourability.get((Class) actionClass);
	}

	private static Class<?> parCoolActionClass(String className) {
		try {
			return Class.forName(className, false, WomOriginalSpiderWallRunDirectionFix.class.getClassLoader());
		} catch (ClassNotFoundException | LinkageError | RuntimeException ignored) {
			return null;
		}
	}

	private static boolean isParCoolActionDoing(Object action) {
		if (action == null) {
			return false;
		}

		try {
			Object value = action.getClass().getMethod("isDoing").invoke(action);
			return value instanceof Boolean doing && doing.booleanValue();
		} catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
			return false;
		}
	}

	private static boolean isParCoolWallJumpAnimation(PlayerPatch<?> playerPatch) {
		return WomAnimationRefs.isAny(
				currentBaseAnimation(playerPatch),
				WomAnimationRefs.epicParCoolWallJumpLeftStart(),
				WomAnimationRefs.epicParCoolWallJumpRightStart(),
				WomAnimationRefs.epicParCoolWallJumpLeft(),
				WomAnimationRefs.epicParCoolWallJumpRight());
	}

	private static void stopWallRunAnimationsOnly(LocalPlayerPatch localPlayerPatch) {
		stopPlaying(localPlayerPatch, WomAnimationRefs.wallRunning());
		stopPlaying(localPlayerPatch, WomAnimationRefs.wallRunLeftSide());
		stopPlaying(localPlayerPatch, WomAnimationRefs.wallRunRightSide());
		stopPlaying(localPlayerPatch, WomAnimationRefs.wallGlide());
	}

	private static void stopPlaying(LocalPlayerPatch playerPatch, AssetAccessor<? extends StaticAnimation> animation) {
		if (animation == null) {
			return;
		}

		try {
			playerPatch.stopPlaying(animation);
		} catch (RuntimeException | LinkageError ignored) {
		}
	}

	private static void clearPlayer(Player player) {
		if (player != null) {
			ACTIVE_SIDE_WALLS.remove(player);
		}
	}

	private static int sideInput(Input input) {
		if (input == null) {
			return 0;
		}
		if (input.left == input.right) {
			return 0;
		}
		return input.left ? 1 : -1;
	}

	private static boolean isSideWallRunState(int wallRunning) {
		return wallRunning == -1 || wallRunning == 1;
	}

	private static int wallRunningState(SkillContainer container) {
		try {
			Object value = container.getDataManager().getDataValue(WOMSkillDataKeys.WALL_RUNNING.get());
			return value instanceof Integer wallRunning ? wallRunning.intValue() : 0;
		} catch (RuntimeException | LinkageError ignored) {
			return 0;
		}
	}

	private static boolean wallGlideState(SkillContainer container) {
		try {
			Object value = container.getDataManager().getDataValue(WOMSkillDataKeys.WALL_GLIDE.get());
			return value instanceof Boolean wallGlide && wallGlide.booleanValue();
		} catch (RuntimeException | LinkageError ignored) {
			return false;
		}
	}
}
