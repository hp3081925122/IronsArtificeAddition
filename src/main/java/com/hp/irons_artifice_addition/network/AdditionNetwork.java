package com.hp.irons_artifice_addition.network;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import net.minecraft.network.Connection;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

// 注册本模组的网络数据包；设为可选通道以保持仅客户端装模组时的纯净服兼容。
public final class AdditionNetwork {
    private static final String PROTOCOL_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            IronsArtificeAddition.id("secondary_action"),
            () -> PROTOCOL_VERSION,
            NetworkRegistry.acceptMissingOr(PROTOCOL_VERSION),
            NetworkRegistry.acceptMissingOr(PROTOCOL_VERSION)
    );

    private AdditionNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(
                0, ServerboundSecondaryActionPacket.class,
                ServerboundSecondaryActionPacket::encode,
                ServerboundSecondaryActionPacket::decode,
                ServerboundSecondaryActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
    }

    public static boolean isRemotePresent(Connection connection) {
        return connection != null && CHANNEL.isRemotePresent(connection);
    }

    public static void sendToServer(ServerboundSecondaryActionPacket packet) {
        CHANNEL.sendToServer(packet);
    }
}
