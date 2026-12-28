package com.hp.irons_artifice_addition.mixin;

import com.hp.irons_artifice_addition.client.ArtificeClientInput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// 防止按住备用开镜/刺刀冲锋按键时，因右键未按下而被原版 handleKeybinds 在下一刻强制中断使用状态。
@Mixin(Minecraft.class)
public abstract class MinecraftSecondaryActionMixin {
    @Redirect(
            method = "handleKeybinds",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;releaseUsingItem(Lnet/minecraft/world/entity/player/Player;)V"
            )
    )
    private void ironsArtificeAddition$keepSecondaryActionActive(MultiPlayerGameMode gameMode, Player player) {
        if (ArtificeClientInput.shouldKeepSecondaryActionActive(player)) {
            return;
        }
        gameMode.releaseUsingItem(player);
    }
}
