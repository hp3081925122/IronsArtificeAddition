package com.hp.irons_artifice_addition.compat.curios;

import com.hp.irons_artifice_addition.config.CommonConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

// Curios 软集成入口：不直接引用 Curios API 类，确保未安装 Curios 时零类加载依赖。
public final class CuriosCompat {
    private static final String CURIOS_MOD_ID = "curios";

    private CuriosCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(CURIOS_MOD_ID);
    }

    public static boolean isAmmoEnabled() {
        return isLoaded() && CommonConfig.CURIOS_AMMO_ENABLED.get();
    }

    public static boolean isAutoPickupEnabled() {
        return isLoaded() && CommonConfig.CURIOS_AUTO_PICKUP_ENABLED.get();
    }

    public static int countAmmo(Player player) {
        if (player == null || !isAmmoEnabled()) {
            return 0;
        }
        return CuriosAmmoHandler.countAmmo(player);
    }

    public static int consumeAmmo(Player player, int amount) {
        if (player == null || amount <= 0 || !isAmmoEnabled()) {
            return 0;
        }
        return CuriosAmmoHandler.consumeAmmo(player, amount);
    }

    public static int storeInPouches(Player player, ItemStack incoming) {
        if (player == null || incoming.isEmpty() || !isAutoPickupEnabled()) {
            return 0;
        }
        return CuriosAmmoHandler.storeInPouches(player, incoming);
    }
}
