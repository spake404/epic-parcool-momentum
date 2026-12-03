package dev.spake404.epm.mixin;

import dev.spake404.epm.EPMClientHooks;
import dev.spake404.epm.parcool.EpicFightFastRunExhaustionLock;
import dev.spake404.epm.vault.VaultStartFastRunGrace;
import dev.spake404.epm.wom.spider.WomSpiderFastRunIsolation;
import com.alrex.parcool.common.action.impl.FastRun;
import com.alrex.parcool.common.capability.IStamina;
import com.alrex.parcool.common.capability.Parkourability;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FastRun.class, remap = false)
public abstract class FastRunMixin {
	@Shadow
	private boolean toggleStatus;

	@Inject(method = "canContinue", at = @At("HEAD"), cancellable = true, require = 0)
	private void parcoolxwom$continueDuringVault(Player player, Parkourability parkourability, IStamina stamina, CallbackInfoReturnable<Boolean> cir) {
		if (WomSpiderFastRunIsolation.shouldBlock(player)) {
			this.toggleStatus = false;
			cir.setReturnValue(Boolean.FALSE);
			return;
		}

		if (EpicFightFastRunExhaustionLock.shouldBlockFastRun(player, stamina)) {
			this.toggleStatus = false;
			cir.setReturnValue(Boolean.FALSE);
			return;
		}

		if (EPMClientHooks.shouldStopFastRunForTaczShoot(player)) {
			this.toggleStatus = false;
			cir.setReturnValue(Boolean.FALSE);
			return;
		}

		if (EPMClientHooks.shouldKeepFastRunDuringVault(player)
				|| EPMClientHooks.shouldKeepFastRunAfterWallJump(player, stamina)
				|| EPMClientHooks.shouldKeepFastRunAfterNaturalSprinterStep(player, stamina)
				|| EPMClientHooks.shouldRestoreFastRunAfterTaczShoot(player, stamina)) {
			this.toggleStatus = true;
			cir.setReturnValue(Boolean.TRUE);
		}
	}

	@Inject(method = "onClientTick", at = @At("RETURN"), require = 0)
	private void parcoolxwom$keepToggleDuringVault(Player player, Parkourability parkourability, IStamina stamina, CallbackInfo callback) {
		if (WomSpiderFastRunIsolation.shouldBlock(player)) {
			this.toggleStatus = false;
			return;
		}

		if (EPMClientHooks.shouldStopFastRunForTaczShoot(player)) {
			this.toggleStatus = false;
			return;
		}

		if (EpicFightFastRunExhaustionLock.shouldForceToggleOffAfterInput(player, stamina, this.toggleStatus)) {
			this.toggleStatus = false;
			return;
		}

		if (EPMClientHooks.shouldPreserveFastRunToggleDuringVault(player)
				|| EPMClientHooks.shouldPreserveFastRunToggleAfterWallJump(player, stamina)
				|| EPMClientHooks.shouldKeepFastRunAfterNaturalSprinterStep(player, stamina)
				|| EPMClientHooks.shouldPreserveFastRunAfterTaczShoot(player, stamina)) {
			this.toggleStatus = true;
		}
	}

	@Inject(method = "onStopInLocalClient", at = @At("HEAD"), require = 0)
	private void parcoolxwom$rememberRecentFastRunForVault(Player player, CallbackInfo callback) {
		if (WomSpiderFastRunIsolation.shouldBlock(player)) {
			return;
		}
		VaultStartFastRunGrace.rememberRecentFastRun(player);
	}

	@Inject(method = "canActWithRunning", at = @At("RETURN"), cancellable = true, require = 0)
	private void parcoolxwom$allowCloseVaultChainGrace(Player player, CallbackInfoReturnable<Boolean> cir) {
		if (WomSpiderFastRunIsolation.shouldBlock(player)) {
			cir.setReturnValue(Boolean.FALSE);
			return;
		}

		if (Boolean.TRUE.equals(cir.getReturnValue())) {
			VaultStartFastRunGrace.rememberRecentFastRun(player);
			return;
		}

		if (EPMClientHooks.shouldAllowFastRunForVaultGrace(player)
				|| VaultStartFastRunGrace.shouldAllow(player)) {
			cir.setReturnValue(Boolean.TRUE);
		}
	}
}
