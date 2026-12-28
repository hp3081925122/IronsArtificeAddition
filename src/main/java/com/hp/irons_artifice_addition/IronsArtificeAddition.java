package com.hp.irons_artifice_addition;

import com.hp.irons_artifice_addition.client.AdditionClientEvents;
import com.hp.irons_artifice_addition.config.ClientConfig;
import com.hp.irons_artifice_addition.config.CommonConfig;
import com.hp.irons_artifice_addition.network.AdditionNetwork;
import com.hp.irons_artifice_addition.registry.AdditionCreativeTabs;
import com.hp.irons_artifice_addition.registry.AdditionItems;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

// Iron's Artifice Addition 主入口：负责注册弹药容器、独立创造物品栏、双端配置、网络包、客户端体验增强与可选软集成桥接。
@Mod(IronsArtificeAddition.MOD_ID)
public final class IronsArtificeAddition {
    public static final String MOD_ID = "irons_artifice_addition";
    public static final Logger LOGGER = LogUtils.getLogger();

    public IronsArtificeAddition() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        AdditionItems.register(modEventBus);
        AdditionCreativeTabs.register(modEventBus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);

        AdditionNetwork.register();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            AdditionClientEvents.register(modEventBus);
        }
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
