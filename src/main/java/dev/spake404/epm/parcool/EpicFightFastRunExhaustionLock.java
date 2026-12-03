package dev.spake404.epm.parcool;

import com.alrex.parcool.client.input.KeyBindings;
import com.alrex.parcool.client.input.KeyRecorder;
import com.alrex.parcool.common.action.impl.FastRun;
import com.alrex.parcool.common.capability.IStamina;
import com.alrex.parcool.config.ParCoolConfig;
import com.alrex.parcool.extern.epicfight.EpicFightStamina;
import java.util.WeakHashMap;
import net.minecraft.world.entity.player.Player;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public final class EpicFightFastRunExhaustionLock {
	private static final float AUTOMATIC_RESUME_FRACTION = 0.5F;
	private static final WeakHashMap<Player, LockState> STATES = new WeakHashMap<>();

	private EpicFightFastRunExhaustionLock() {
	}

	public static boolean shouldBlockFastRun(Player player, IStamina stamina) {
		FastRun.ControlType controlType = currentControlType();
		if (!usesActiveEpicFightStamina(player, stamina) || controlType == null) {
			clear(player);
			return false;
		}

		LockState state = STATES.computeIfAbsent(player, ignored -> new LockState(controlType));
		state.syncControlType(controlType);
		boolean exhausted = stamina.isExhausted();
		state.lockIfExhausted(exhausted);

		if (!state.locked) {
			return false;
		}

		boolean controlInputActive = isControlInputActive(player, controlType);
		if (controlType != FastRun.ControlType.Toggle) {
			if (!controlInputActive) {
				state.manualRestartArmed = true;
			} else if (state.manualRestartArmed) {
				state.manualRestartArmed = false;
				if (!exhausted) {
					clear(player);
					return false;
				}
			}
		}

		if (exhausted || controlType == FastRun.ControlType.Toggle) {
			return true;
		}

		if (controlInputActive && hasRecoveredHalfStamina(player)) {
			clear(player);
			return false;
		}

		return true;
	}

	public static boolean shouldForceToggleOffAfterInput(Player player, IStamina stamina, boolean toggleStatus) {
		FastRun.ControlType controlType = currentControlType();
		if (!usesActiveEpicFightStamina(player, stamina) || controlType == null) {
			clear(player);
			return false;
		}

		LockState state = STATES.computeIfAbsent(player, ignored -> new LockState(controlType));
		state.syncControlType(controlType);
		boolean exhausted = stamina.isExhausted();
		state.lockIfExhausted(exhausted);

		if (!state.locked || controlType != FastRun.ControlType.Toggle) {
			return false;
		}

		if (!exhausted && toggleStatus && fastRunKeyPressed()) {
			clear(player);
			return false;
		}

		return true;
	}

	private static boolean usesActiveEpicFightStamina(Player player, IStamina stamina) {
		if (player == null || !player.isLocalPlayer() || !(stamina instanceof EpicFightStamina)) {
			return false;
		}

		try {
			PlayerPatch<?> playerPatch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
			return playerPatch != null && playerPatch.isEpicFightMode();
		} catch (RuntimeException | LinkageError ignored) {
			return false;
		}
	}

	private static boolean hasRecoveredHalfStamina(Player player) {
		try {
			PlayerPatch<?> playerPatch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
			if (playerPatch == null) {
				return false;
			}

			float maxStamina = playerPatch.getMaxStamina();
			return maxStamina > 0.0F && playerPatch.getStamina() >= maxStamina * AUTOMATIC_RESUME_FRACTION;
		} catch (RuntimeException | LinkageError ignored) {
			return false;
		}
	}

	private static boolean isControlInputActive(Player player, FastRun.ControlType controlType) {
		if (controlType == FastRun.ControlType.PressKey) {
			return fastRunKeyDown();
		}

		if (controlType == FastRun.ControlType.Auto) {
			return player != null && player.isSprinting();
		}

		return false;
	}

	private static boolean fastRunKeyDown() {
		try {
			return KeyBindings.getKeyFastRunning() != null && KeyBindings.getKeyFastRunning().isDown();
		} catch (RuntimeException | LinkageError ignored) {
			return false;
		}
	}

	private static boolean fastRunKeyPressed() {
		try {
			return KeyRecorder.keyFastRunning != null && KeyRecorder.keyFastRunning.isPressed();
		} catch (RuntimeException | LinkageError ignored) {
			return false;
		}
	}

	private static FastRun.ControlType currentControlType() {
		try {
			return ParCoolConfig.Client.FastRunControl.get();
		} catch (RuntimeException | LinkageError ignored) {
			return null;
		}
	}

	private static void clear(Player player) {
		if (player != null) {
			STATES.remove(player);
		}
	}

	private static final class LockState {
		private FastRun.ControlType controlType;
		private boolean locked;
		private boolean manualRestartArmed;

		private LockState(FastRun.ControlType controlType) {
			this.controlType = controlType;
		}

		private void syncControlType(FastRun.ControlType controlType) {
			if (this.controlType != controlType) {
				this.controlType = controlType;
				this.manualRestartArmed = false;
			}
		}

		private void lockIfExhausted(boolean exhausted) {
			if (exhausted && !this.locked) {
				this.locked = true;
				this.manualRestartArmed = false;
			}
		}
	}
}
