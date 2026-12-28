package com.hp.irons_artifice_addition.client;

import com.hp.irons_artifice_addition.compat.jei.ArtificeJeiCompat;
import com.hp.irons_artifice_addition.config.ClientConfig;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

// 客户端事件处理器：负责右键开火拦截、备用瞄准/刺刀按键同步、开镜灵敏度调节、提示音静音及 JEI 数据热刷新。
public final class AdditionClientEvents {
    private static final ResourceLocation ENCHANTED_BULLET_SOUND =
            ResourceLocation.fromNamespaceAndPath("irons_artifice", "modifier.enchanted_bullet.proc");
    private static final ResourceLocation NOTE_BLOCK_DIDGERIDOO_SOUND =
            ResourceLocation.withDefaultNamespace("block.note_block.didgeridoo");
    private static final ResourceLocation DISPENSER_FAIL_SOUND =
            ResourceLocation.withDefaultNamespace("block.dispenser.fail");
    private static final String REFUNDED_AMMO_KEY = "irons_artifice.tooltip.refunded_ammo";

    private AdditionClientEvents() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(AdditionClientEvents::onInteractionTriggered);
        forgeBus.addListener(AdditionClientEvents::onClientTickPost);
        forgeBus.addListener(EventPriority.LOW, AdditionClientEvents::onCalculatePlayerTurn);
        forgeBus.addListener(AdditionClientEvents::onPlaySound);
        forgeBus.addListener(AdditionClientEvents::onSystemChat);
        forgeBus.addListener(AdditionClientEvents::onLoggingOut);
        forgeBus.addListener(AdditionClientEvents::onRecipesUpdated);
        forgeBus.addListener(AdditionClientEvents::onTagsUpdated);
    }

    private static void onInteractionTriggered(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || !ArtificeClientInput.isUseKeyUsedForFire(Minecraft.getInstance())) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !(player.getMainHandItem().getItem() instanceof GunItem)) {
            return;
        }
        // 右键改作开火时拦截原版右键物品/方块交互，避免误开镜、误放方块或触发副手物品。
        event.setSwingHand(false);
        event.setCanceled(true);
        if (GunItem.getMagazine(player.getMainHandItem()).isEmpty()) {
            // 同步捕获单刻内快速右键点击，避免轮询漏检导致空仓不自动装填。
            ArtificeClientInput.onEmptyMagazineFireAttempt(player, "right_click_fire_event");
        }
    }

    private static void onClientTickPost(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ArtificeClientInput.tickCustomFireEmptyReload(mc);
        ArtificeClientInput.tickSecondaryAction(mc);
    }

    private static void onCalculatePlayerTurn(CalculatePlayerTurnEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.getCameraType().isFirstPerson()) {
            return;
        }
        LocalPlayer player = mc.player;
        if (player == null || !GunItem.isScoping(player)) {
            return;
        }
        double multiplier = ClientConfig.SCOPE_SENSITIVITY_MULTIPLIER.get();
        if (Math.abs(multiplier - 1.0D) > 1.0E-4D) {
            event.setMouseSensitivity(event.getMouseSensitivity() * multiplier);
        }
    }

    private static void onPlaySound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (sound == null) {
            return;
        }
        ResourceLocation location = sound.getLocation();

        if (ClientConfig.MUTE_ENCHANTED_BULLET_SOUND.get() && ENCHANTED_BULLET_SOUND.equals(location)) {
            event.setSound(null);
            return;
        }

        boolean muteFullMag = ClientConfig.MUTE_FULL_MAG_RELOAD_SOUND.get() && NOTE_BLOCK_DIDGERIDOO_SOUND.equals(location);
        boolean muteNoAmmo = ClientConfig.MUTE_NO_AMMO_SOUND.get() && DISPENSER_FAIL_SOUND.equals(location);
        if (!muteFullMag && !muteNoAmmo) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || sound.getSource() != SoundSource.PLAYERS) {
            return;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (!(mainHand.getItem() instanceof GunItem gunItem)) {
            return;
        }

        // 仅拦截发生在玩家身旁且主手持枪的提示音，避免误静音正常音符盒或发射器。
        double dx = sound.getX() - player.getX();
        double dy = sound.getY() - player.getY();
        double dz = sound.getZ() - player.getZ();
        if (dx * dx + dy * dy + dz * dz > 9.0D) {
            return;
        }

        if (muteFullMag && GunItem.getMagazine(mainHand).isFull(gunItem.magazineCapacity())) {
            event.setSound(null);
        } else if (muteNoAmmo) {
            event.setSound(null);
        }
    }

    private static void onSystemChat(ClientChatReceivedEvent.System event) {
        if (!event.isOverlay() || !ClientConfig.HIDE_ENCHANTED_REFUND_MESSAGE.get()) {
            return;
        }
        Component message = event.getMessage();
        if (message.getContents() instanceof TranslatableContents translatable
                && REFUNDED_AMMO_KEY.equals(translatable.getKey())) {
            event.setCanceled(true);
        }
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ArtificeClientInput.reset();
        ArtificeJeiCompat.invalidateData();
    }

    private static void onRecipesUpdated(RecipesUpdatedEvent event) {
        ArtificeJeiCompat.refreshRuntime();
    }

    private static void onTagsUpdated(TagsUpdatedEvent event) {
        if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED) {
            ArtificeJeiCompat.refreshRuntime();
        }
    }
}
