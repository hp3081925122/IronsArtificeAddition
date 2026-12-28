package com.hp.irons_artifice_addition;

import com.hp.irons_artifice_addition.client.AdditionClientEvents;
import com.hp.irons_artifice_addition.client.AdditionKeybinds;
import com.hp.irons_artifice_addition.config.ClientConfig;
import com.hp.irons_artifice_addition.config.CommonConfig;
import com.hp.irons_artifice_addition.network.AdditionNetwork;
import com.hp.irons_artifice_addition.registry.AdditionCreativeTabs;
import com.hp.irons_artifice_addition.registry.AdditionItems;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

// Iron's Artifice Addition 主入口：负责注册弹药容器、独立创造物品栏、双端配置、网络包、客户端体验增强与可选软集成桥接。
@Mod(IronsArtificeAddition.MOD_ID)
public final class IronsArtificeAddition {
    public static final String MOD_ID = "irons_artifice_addition";
    public static final Logger LOGGER = LogUtils.getLogger();

    public IronsArtificeAddition(IEventBus modEventBus, ModContainer modContainer) {
        AdditionItems.register(modEventBus);
        AdditionCreativeTabs.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);

        modEventBus.addListener(AdditionNetwork::registerPayloads);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(AdditionKeybinds::registerKeyMappings);
            AdditionClientEvents.register(NeoForge.EVENT_BUS);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
