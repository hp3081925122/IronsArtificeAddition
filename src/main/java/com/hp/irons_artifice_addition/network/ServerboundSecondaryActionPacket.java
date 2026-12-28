package com.hp.irons_artifice_addition.network;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import io.netty.buffer.ByteBuf;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// 客户端发送的备用开镜/刺刀冲锋按键数据包，用于在右键改作开火时通过独立按键触发枪械右键能力。
public record ServerboundSecondaryActionPacket(boolean active) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundSecondaryActionPacket> TYPE =
            new CustomPacketPayload.Type<>(IronsArtificeAddition.id("secondary_action"));

    public static final StreamCodec<ByteBuf, ServerboundSecondaryActionPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    ServerboundSecondaryActionPacket::active,
                    ServerboundSecondaryActionPacket::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerboundSecondaryActionPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || player.isSpectator()) {
                return;
            }
            ItemStack mainHand = player.getMainHandItem();
            if (!(mainHand.getItem() instanceof GunItem gunItem)) {
                return;
            }
            if (payload.active()) {
                if (!player.isUsingItem() && !GunItem.isReloading(mainHand)) {
                    gunItem.use(player.level(), player, InteractionHand.MAIN_HAND);
                }
            } else if (player.isUsingItem() && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
                player.releaseUsingItem();
            }
        });
    }
}
