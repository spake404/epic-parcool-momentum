package dev.spake404.epm.wom.spider;

import dev.spake404.epm.compat.WomCompatBridge;
import dev.spake404.epm.vault.VaultStartFastRunGrace;
import net.minecraft.world.entity.player.Player;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public final class WomSpiderFastRunIsolation {
	private WomSpiderFastRunIsolation() {
	}

	public static boolean shouldBlock(Player player) {
		if (player == null) {
			return false;
		}

		PlayerPatch<?> playerPatch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
		boolean spiderControl = WomCompatBridge.instance().isSpiderWallMovementActive(playerPatch)
				|| WomCompatBridge.instance().isSpiderWallBackflipActive(playerPatch);
		if (spiderControl) {
			VaultStartFastRunGrace.clear(player);
		}
		return spiderControl;
	}
}
