package com.hp.irons_artifice_addition.mixin;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import com.hp.irons_artifice_addition.client.ArtificeClientInput;
import io.redspace.irons_artifice.client.InputHandler;
import io.redspace.irons_artifice.gun.ShotProfile;
import io.redspace.irons_artifice.item.FireDelayState;
import io.redspace.irons_artifice.item.FireOutcome;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.InputEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 拦截原模组客户端开火输入：支持自定义开火键（含右键开火以释放左键兼容 Epic Fight）与空仓点击自动装填。
@Mixin(value = InputHandler.class, remap = false)
public abstract class InputHandlerMixin {
    @Inject(method = "onAttackInput", at = @At("HEAD"), cancellable = true)
    private static void ironsArtificeAddition$handleAttackInput(
            InputEvent.InteractionKeyMappingTriggered event,
            CallbackInfo ci
    ) {
        if (!ArtificeClientInput.isAttackKeyUsedForFire(Minecraft.getInstance())) {
            ci.cancel();
            return;
        }
        if (!event.isAttack()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.getItem() instanceof GunItem) {
            int mag = GunItem.getMagazine(mainHand).count();
            if (mag <= 0) {
                IronsArtificeAddition.LOGGER.debug(
                        "[AutoReload][AttackEvent] item={}, mag={}, reloading={}, fireDelay={}",
                        mainHand.getItem(),
                        mag,
                        GunItem.isReloading(mainHand),
                        FireDelayState.isActive(player, mainHand)
                );
                // 捕获单刻内快速短按左键，避免 客户端刻末轮询按键状态 漏检导致空仓不装填。
                ArtificeClientInput.onEmptyMagazineFireAttempt(player, "attack_input_event");
            }
        }
    }

    @Redirect(
            method = "handleFireInput",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/KeyMapping;isDown()Z",
                    remap = true
            )
    )
    private static boolean ironsArtificeAddition$redirectFireKey(KeyMapping instance, Minecraft mc, LocalPlayer player) {
        return ArtificeClientInput.isFireInputDown(mc);
    }

    @Redirect(
            method = "tryFire",
            at = @At(
                    value = "INVOKE",
                    target = "Lio/redspace/irons_artifice/item/FireOutcome;fired()Z"
            )
    )
    private static boolean ironsArtificeAddition$autoReloadOnEmpty(
            FireOutcome outcome,
            ShotProfile profile,
            LocalPlayer player
    ) {
        ItemStack mainHand = player.getMainHandItem();
        int mag = mainHand.getItem() instanceof GunItem ? GunItem.getMagazine(mainHand).count() : -1;
        // 除直接命中 EMPTY_MAGAZINE 外，最后一发刚打完仍处于射速冷却期且弹匣已空时也允许立即自动装填。
        if (outcome == FireOutcome.EMPTY_MAGAZINE
                || (outcome == FireOutcome.FIRE_DELAY_ACTIVE
                && mainHand.getItem() instanceof GunItem
                && mag <= 0)) {
            IronsArtificeAddition.LOGGER.debug(
                    "[AutoReload][TryFire] outcome={}, item={}, mag={}, reloading={}, fireDelay={}",
                    outcome,
                    mainHand.getItem(),
                    mag,
                    GunItem.isReloading(mainHand),
                    FireDelayState.isActive(player, mainHand)
            );
            ArtificeClientInput.onEmptyMagazineFireAttempt(player, "try_fire_" + outcome.name());
        }
        return outcome.fired();
    }
}
