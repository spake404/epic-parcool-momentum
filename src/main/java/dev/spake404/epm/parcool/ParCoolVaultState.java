package dev.spake404.epm.parcool;

import dev.spake404.epm.animation.AnimationQuery;
import com.alrex.parcool.common.action.impl.Vault;
import com.alrex.parcool.common.capability.Parkourability;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public final class ParCoolVaultState {
	private ParCoolVaultState() {
	}

	public static boolean isActiveOrAnimating(Player player, PlayerPatch<?> playerPatch) {
		return isActive(player) || isVaultAnimation(AnimationQuery.currentAnimation(playerPatch));
	}

	public static boolean isActive(Player player) {
		try {
			Parkourability parkourability = Parkourability.get(player);
			Vault vault = parkourability == null ? null : parkourability.get(Vault.class);
			return vault != null && vault.isDoing();
		} catch (RuntimeException | LinkageError ignored) {
			return false;
		}
	}

	public static boolean isVaultAnimation(AssetAccessor<?> animation) {
		if (animation == null) {
			return false;
		}

		ResourceLocation registryName = AnimationQuery.safeRegistryName(animation);
		return registryName != null
				&& "epicparcool".equals(registryName.getNamespace())
				&& registryName.getPath().startsWith("biped/vault_");
	}
}
