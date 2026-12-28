package com.hp.irons_artifice_addition.network;

import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

// 客户端发送的备用开镜/刺刀冲锋按键数据包，用于在右键改作开火时通过独立按键触发枪械右键能力。
public record ServerboundSecondaryActionPacket(boolean active) {
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(active);
    }

    public static ServerboundSecondaryActionPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundSecondaryActionPacket(buffer.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.isSpectator()) {
                return;
            }
            ItemStack mainHand = player.getMainHandItem();
            if (!(mainHand.getItem() instanceof GunItem gunItem)) {
                return;
            }
            if (active) {
                if (!player.isUsingItem() && !GunItem.isReloading(mainHand)) {
                    gunItem.use(player.level(), player, InteractionHand.MAIN_HAND);
                }
            } else if (player.isUsingItem() && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
                player.releaseUsingItem();
            }
        });
        context.setPacketHandled(true);
    }
}
