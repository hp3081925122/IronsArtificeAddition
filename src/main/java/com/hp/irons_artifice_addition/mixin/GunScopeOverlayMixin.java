package com.hp.irons_artifice_addition.mixin;

import com.hp.irons_artifice_addition.config.ClientConfig;
import io.redspace.irons_artifice.client.gui.GunScopeOverlay;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 在原模组完成开镜修正后叠加倍率，沿用其已有的鼠标输入重定向。
@Mixin(value = GunScopeOverlay.class, remap = false)
public abstract class GunScopeOverlayMixin {
    @Inject(method = "scopedSensitivity", at = @At("RETURN"), cancellable = true)
    private static void ironsArtificeAddition$scaleScopedSensitivity(double sensitivity, CallbackInfoReturnable<Double> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.getCameraType().isFirstPerson() || mc.player == null || !GunItem.isScoping(mc.player)) {
            return;
        }
        double multiplier = ClientConfig.SCOPE_SENSITIVITY_MULTIPLIER.get();
        if (Math.abs(multiplier - 1.0D) > 1.0E-4D) {
            cir.setReturnValue(cir.getReturnValue() * multiplier);
        }
    }
}
