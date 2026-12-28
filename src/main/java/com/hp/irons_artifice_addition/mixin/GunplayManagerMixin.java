package com.hp.irons_artifice_addition.mixin;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import com.hp.irons_artifice_addition.compat.curios.CuriosCompat;
import io.redspace.irons_artifice.data.ReloadResult;
import io.redspace.irons_artifice.item.BulletContainerItem;
import io.redspace.irons_artifice.item.GunItem;
import io.redspace.irons_artifice.item.GunplayManager;
import io.redspace.irons_artifice.utils.IronsArtificeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 扩展原模组的备弹统计与装填消耗逻辑，使 Curios 饰品栏中的子弹与弹药袋/弹药盒可直接参与装填与 HUD 显示。
@Mixin(value = GunplayManager.class, remap = false)
public abstract class GunplayManagerMixin {
    @Inject(method = "countBullets", at = @At("RETURN"), cancellable = true)
    private static void ironsArtificeAddition$includeCuriosBullets(Player player, CallbackInfoReturnable<Integer> cir) {
        int extra = CuriosCompat.countAmmo(player);
        if (extra > 0) {
            cir.setReturnValue(cir.getReturnValue() + extra);
        }
    }

    @Inject(method = "consumeBullets", at = @At("HEAD"))
    private static void ironsArtificeAddition$consumeCuriosOverflow(Player player, int amount, CallbackInfo ci) {
        if (amount <= 0 || !CuriosCompat.isAmmoEnabled()) {
            return;
        }
        // 原版方法随后会精确消耗背包中的全部可用弹药，此处仅提前从 Curios 扣除背包不足的差额，避免取消原版逻辑。
        int vanillaInventoryBullets = ironsArtificeAddition$countVanillaInventoryBullets(player);
        int curioNeeded = amount - vanillaInventoryBullets;
        if (curioNeeded > 0) {
            CuriosCompat.consumeAmmo(player, curioNeeded);
        }
    }

    @Inject(method = "attemptStartReload", at = @At("RETURN"))
    private static void ironsArtificeAddition$logAttemptStartReload(
            LivingEntity shooter,
            ItemStack stack,
            CallbackInfoReturnable<ReloadResult> cir
    ) {
        if (shooter instanceof Player player && !player.level().isClientSide()) {
            IronsArtificeAddition.LOGGER.debug(
                    "[AutoReload][AttemptStartReload] side=SERVER, item={}, result={}, mag={}, reloading={}, creative={}, totalBullets={}",
                    stack.getItem(),
                    cir.getReturnValue(),
                    stack.getItem() instanceof GunItem ? GunItem.getMagazine(stack).count() : -1,
                    stack.getItem() instanceof GunItem && GunItem.isReloading(stack),
                    player.getAbilities().instabuild,
                    GunplayManager.countBullets(player)
            );
        }
    }

    @Unique
    private static int ironsArtificeAddition$countVanillaInventoryBullets(Player player) {
        Inventory inventory = player.getInventory();
        int total = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(IronsArtificeTags.AMMO)) {
                total += stack.getCount();
            } else if (stack.getItem() instanceof BulletContainerItem) {
                total += BulletContainerItem.count(stack);
            }
        }
        return total;
    }
}
