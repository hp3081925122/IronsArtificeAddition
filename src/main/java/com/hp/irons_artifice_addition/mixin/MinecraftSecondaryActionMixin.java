package com.hp.irons_artifice_addition.mixin;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import com.hp.irons_artifice_addition.client.ArtificeClientInput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 在发出停止使用包前判断，保留 Simply Swords 等模组对原版按键调用点的重定向。
@Mixin(MultiPlayerGameMode.class)
public abstract class MinecraftSecondaryActionMixin {
    @Unique
    private boolean ironsArtificeAddition$releaseSuppressed;

    @Inject(method = "releaseUsingItem", at = @At("HEAD"), cancellable = true)
    private void ironsArtificeAddition$keepSecondaryActionActive(Player player, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (player != mc.player || mc.options.keyUse.isDown()
                || !ArtificeClientInput.shouldKeepSecondaryActionActive(player)) {
            ironsArtificeAddition$releaseSuppressed = false;
            return;
        }
        ci.cancel();
        if (!ironsArtificeAddition$releaseSuppressed) {
            ironsArtificeAddition$releaseSuppressed = true;
            IronsArtificeAddition.LOGGER.debug("[SecondaryAction] Suppressed release while the firearm action key is held");
        }
    }
}
