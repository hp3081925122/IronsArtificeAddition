package com.hp.irons_artifice_addition.client;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import com.hp.irons_artifice_addition.compat.curios.CuriosCompat;
import com.hp.irons_artifice_addition.config.ClientConfig;
import com.hp.irons_artifice_addition.network.AdditionNetwork;
import com.hp.irons_artifice_addition.network.ServerboundSecondaryActionPacket;
import io.redspace.irons_artifice.item.FireDelayState;
import io.redspace.irons_artifice.item.GunItem;
import io.redspace.irons_artifice.item.GunplayManager;
import io.redspace.irons_artifice.network.PayloadRegistry;
import io.redspace.irons_artifice.network.packets.ServerboundReloadGunPacket;
import io.redspace.ironslib.kinetic_weapon.KineticWeapon;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// 客户端输入协调器：负责自定义开火输入判定、空仓自动装填防抖与备用开镜/刺刀按键状态同步。
public final class ArtificeClientInput {
    private static final long AUTO_RELOAD_COOLDOWN_TICKS = 6L;
    private static final long NO_AUTO_RELOAD_YET = -1L;
    private static long lastAutoReloadGameTime = NO_AUTO_RELOAD_YET;
    private static boolean secondaryActionHeld = false;

    private ArtificeClientInput() {
    }

    // 玩家在默认模式下只要给“枪械开火（自定义）”绑定了按键，即自动优先启用自定义开火键，无需再手动改配置。
    public static boolean isUsingCustomFireKeybind() {
        ClientConfig.FireInputMode mode = ClientConfig.FIRE_INPUT_MODE.get();
        if (mode == ClientConfig.FireInputMode.CUSTOM_KEYBIND) {
            return true;
        }
        return mode == ClientConfig.FireInputMode.VANILLA_LEFT_CLICK && !AdditionKeybinds.FIRE_GUN.isUnbound();
    }

    // 判断当前生效的开火输入是否占用原版攻击键（左键），用于决定是否拦截主手持枪时的左键挥手/挖方块。
    public static boolean isAttackKeyUsedForFire(Minecraft mc) {
        ClientConfig.FireInputMode mode = ClientConfig.FIRE_INPUT_MODE.get();
        if (mode == ClientConfig.FireInputMode.RIGHT_CLICK) {
            return false;
        }
        if (isUsingCustomFireKeybind()) {
            return hasSameBinding(AdditionKeybinds.FIRE_GUN, mc.options.keyAttack);
        }
        return true;
    }

    // 判断当前生效的开火输入是否占用原版使用键（右键），用于拦截右键开镜/放方块/副手交互以避免冲突。
    public static boolean isUseKeyUsedForFire(Minecraft mc) {
        if (ClientConfig.FIRE_INPUT_MODE.get() == ClientConfig.FireInputMode.RIGHT_CLICK) {
            return true;
        }
        if (isUsingCustomFireKeybind()) {
            return hasSameBinding(AdditionKeybinds.FIRE_GUN, mc.options.keyUse);
        }
        return false;
    }

    // 保留旧语义辅助方法，兼容调用处判断。
    public static boolean isVanillaLeftClickFire() {
        return isAttackKeyUsedForFire(Minecraft.getInstance());
    }

    public static boolean isRightClickFire() {
        return isUseKeyUsedForFire(Minecraft.getInstance());
    }

    public static boolean isCustomKeybindFire() {
        return isUsingCustomFireKeybind();
    }

    // 统一查询当前生效开火输入是否处于按下状态。
    public static boolean isFireInputDown(Minecraft mc) {
        if (ClientConfig.FIRE_INPUT_MODE.get() == ClientConfig.FireInputMode.RIGHT_CLICK) {
            return mc.options.keyUse.isDown();
        }
        if (isUsingCustomFireKeybind()) {
            return AdditionKeybinds.FIRE_GUN.isDown();
        }
        return mc.options.keyAttack.isDown();
    }

    private static boolean hasSameBinding(KeyMapping a, KeyMapping b) {
        return !a.isUnbound()
                && a.getKey().equals(b.getKey())
                && a.getKeyModifier() == b.getKeyModifier();
    }

    // 当空仓尝试开火时，按配置自动发送装填请求并做防抖保护。
    public static void onEmptyMagazineFireAttempt(LocalPlayer player) {
        onEmptyMagazineFireAttempt(player, "unknown");
    }

    // 带触发来源标识的空仓自动装填入口，并输出英文调试日志便于排查输入与弹药状态。
    public static void onEmptyMagazineFireAttempt(LocalPlayer player, String triggerSource) {
        if (!ClientConfig.AUTO_RELOAD_ON_EMPTY.get()) {
            IronsArtificeAddition.LOGGER.debug("[AutoReload] Ignored ({}): config autoReloadOnEmpty is false", triggerSource);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || player.isSpectator()) {
            IronsArtificeAddition.LOGGER.debug(
                    "[AutoReload] Ignored ({}): screenOpen={}, spectator={}",
                    triggerSource,
                    mc.screen != null,
                    player.isSpectator()
            );
            return;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (!(mainHand.getItem() instanceof GunItem)) {
            return;
        }
        boolean reloading = GunItem.isReloading(mainHand);
        int magCount = GunItem.getMagazine(mainHand).count();
        boolean fireDelayActive = FireDelayState.isActive(player, mainHand);
        if (reloading) {
            IronsArtificeAddition.LOGGER.debug(
                    "[AutoReload] Ignored ({}): already reloading (mag={}, fireDelayActive={})",
                    triggerSource,
                    magCount,
                    fireDelayActive
            );
            return;
        }
        long now = player.level().getGameTime();
        if (lastAutoReloadGameTime != NO_AUTO_RELOAD_YET
                && now >= lastAutoReloadGameTime
                && now - lastAutoReloadGameTime < AUTO_RELOAD_COOLDOWN_TICKS) {
            IronsArtificeAddition.LOGGER.debug(
                    "[AutoReload] Ignored ({}): cooldown active (delta={} ticks, mag={}, fireDelayActive={})",
                    triggerSource,
                    now - lastAutoReloadGameTime,
                    magCount,
                    fireDelayActive
            );
            return;
        }
        boolean infiniteAmmo = player.getAbilities().instabuild;
        int totalReserveBullets = GunplayManager.countBullets(player);
        int curiosReserveBullets = CuriosCompat.countAmmo(player);
        if (!infiniteAmmo && totalReserveBullets <= 0) {
            IronsArtificeAddition.LOGGER.debug(
                    "[AutoReload] Ignored ({}): no reserve ammo on client (mag={}, fireDelayActive={}, creative={}, totalBullets={}, curiosBullets={})",
                    triggerSource,
                    magCount,
                    fireDelayActive,
                    infiniteAmmo,
                    totalReserveBullets,
                    curiosReserveBullets
            );
            return;
        }
        lastAutoReloadGameTime = now;
        IronsArtificeAddition.LOGGER.debug(
                "[AutoReload] Sending ServerboundReloadGunPacket ({}): item={}, mag={}, fireDelayActive={}, creative={}, totalBullets={}, curiosBullets={}",
                triggerSource,
                mainHand.getItem(),
                magCount,
                fireDelayActive,
                infiniteAmmo,
                totalReserveBullets,
                curiosReserveBullets
        );
        PayloadRegistry.sendToServer(ServerboundReloadGunPacket.INSTANCE);
    }

    // 处理自定义开火键短按（单刻内按下并松开导致 isDown 漏检）时的空仓自动装填。
    public static void tickCustomFireEmptyReload(Minecraft mc) {
        if (!isUsingCustomFireKeybind()) {
            return;
        }
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null || !mc.mouseHandler.isMouseGrabbed() || player.isSpectator()) {
            return;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (!(mainHand.getItem() instanceof GunItem) || !GunItem.getMagazine(mainHand).isEmpty()) {
            return;
        }
        boolean clicked = false;
        while (AdditionKeybinds.FIRE_GUN.consumeClick()) {
            clicked = true;
        }
        if (clicked) {
            onEmptyMagazineFireAttempt(player, "custom_keybind_click");
        }
    }

    // 判断是否应由备用按键维持主手枪械的持续使用状态，避免被原版 handleKeybinds 误判松开右键而中断。
    public static boolean shouldKeepSecondaryActionActive(Player player) {
        if (!secondaryActionHeld || player == null || !player.isUsingItem()
                || player.getUsedItemHand() != InteractionHand.MAIN_HAND) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || !mc.mouseHandler.isMouseGrabbed() || player.isSpectator()) {
            return false;
        }
        ItemStack mainHand = player.getMainHandItem();
        return mainHand.getItem() instanceof GunItem
                && !GunItem.isReloading(mainHand)
                && (GunItem.hasGunSpyglass(mainHand) || KineticWeapon.has(mainHand))
                && AdditionKeybinds.SECONDARY_ACTION.isDown();
    }

    // 每客户端刻同步备用开镜/刺刀冲锋按键的按下与松开状态。
    public static void tickSecondaryAction(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            secondaryActionHeld = false;
            return;
        }
        boolean canInteract = mc.screen == null && mc.mouseHandler.isMouseGrabbed() && !player.isSpectator();
        ItemStack mainHand = player.getMainHandItem();
        boolean hasSecondaryCapability = mainHand.getItem() instanceof GunItem
                && !GunItem.isReloading(mainHand)
                && (GunItem.hasGunSpyglass(mainHand) || KineticWeapon.has(mainHand));
        boolean wantActive = canInteract && hasSecondaryCapability && AdditionKeybinds.SECONDARY_ACTION.isDown();

        if (wantActive && !secondaryActionHeld) {
            secondaryActionHeld = true;
            if (!player.isUsingItem()) {
                ((GunItem) mainHand.getItem()).use(player.level(), player, InteractionHand.MAIN_HAND);
                IronsArtificeAddition.LOGGER.debug(
                        "[SecondaryAction] Started on client: item={}, scoping={}, using={}",
                        mainHand.getItem(),
                        GunItem.isScoping(player),
                        player.isUsingItem()
                );
                if (mc.getConnection() != null && AdditionNetwork.isRemotePresent(mc.getConnection().getConnection())) {
                    AdditionNetwork.sendToServer(new ServerboundSecondaryActionPacket(true));
                }
            }
        } else if (wantActive && secondaryActionHeld && !player.isUsingItem()) {
            // 若外部状态意外结束了使用，清理持有标志以便下刻可重新响应。
            secondaryActionHeld = false;
        } else if (!wantActive && secondaryActionHeld) {
            secondaryActionHeld = false;
            if (player.isUsingItem() && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
                player.releaseUsingItem();
            }
            IronsArtificeAddition.LOGGER.debug("[SecondaryAction] Released on client");
            if (mc.getConnection() != null && AdditionNetwork.isRemotePresent(mc.getConnection().getConnection())) {
                AdditionNetwork.sendToServer(new ServerboundSecondaryActionPacket(false));
            }
        }
    }

    public static void reset() {
        lastAutoReloadGameTime = NO_AUTO_RELOAD_YET;
        secondaryActionHeld = false;
    }
}
