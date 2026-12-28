package com.hp.irons_artifice_addition.registry;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import io.redspace.irons_artifice.IronsArtifice;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// 注册本附属独立的创造模式物品栏，紧随原模组创造栏之后展示本模组物品。
public final class AdditionCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, IronsArtificeAddition.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CREATIVE_MODE_TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + IronsArtificeAddition.MOD_ID))
                    .withTabsBefore(IronsArtifice.CREATIVE_TAB.getKey())
                    .icon(() -> AdditionItems.AMMO_POUCH.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(AdditionItems.AMMO_POUCH.get());
                        output.accept(AdditionItems.CLOCKWORK_BANDOLIER.get());
                    })
                    .build()
    );

    private AdditionCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
