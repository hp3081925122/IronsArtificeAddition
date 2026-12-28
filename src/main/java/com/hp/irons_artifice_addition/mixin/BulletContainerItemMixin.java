package com.hp.irons_artifice_addition.mixin;

import com.hp.irons_artifice_addition.compat.curios.CuriosCompat;
import io.redspace.irons_artifice.item.BulletContainerItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 扩展弹药盒/弹药袋的自动收纳逻辑，使拾取子弹时也能自动收入 Curios 饰品栏中的弹药容器。
@Mixin(value = BulletContainerItem.class, remap = false)
public abstract class BulletContainerItemMixin {
    @Inject(method = "storeInPouches", at = @At("RETURN"), cancellable = true)
    private static void ironsArtificeAddition$storeInCuriosPouches(
            Inventory inventory,
            ItemStack stack,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (inventory == null || inventory.player == null || stack.isEmpty()) {
            return;
        }
        int extra = CuriosCompat.storeInPouches(inventory.player, stack);
        if (extra > 0) {
            cir.setReturnValue(cir.getReturnValue() + extra);
        }
    }
}
