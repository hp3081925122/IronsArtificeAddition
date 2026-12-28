package com.hp.irons_artifice_addition.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

// 注册本模组的网络数据包；设为可选通道以保持仅客户端装模组时的纯净服兼容。
public final class AdditionNetwork {
    private static final String PROTOCOL_VERSION = "1";

    private AdditionNetwork() {
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION).optional();
        registrar.playToServer(
                ServerboundSecondaryActionPacket.TYPE,
                ServerboundSecondaryActionPacket.STREAM_CODEC,
                ServerboundSecondaryActionPacket::handle
        );
    }
}
