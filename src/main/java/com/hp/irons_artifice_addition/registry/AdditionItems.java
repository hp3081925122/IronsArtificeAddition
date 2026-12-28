package com.hp.irons_artifice_addition.registry;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import io.redspace.irons_artifice.item.BulletContainerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// 注册本附属新增的大容量弹药容器物品，直接继承原模组 BulletContainerItem 以完整兼容网格预览、滚轮切选与自动收纳。
public final class AdditionItems {
    public static final int AMMO_POUCH_CAPACITY = 1024;
    public static final int CLOCKWORK_BANDOLIER_CAPACITY = 4096;

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(IronsArtificeAddition.MOD_ID);

    public static final DeferredItem<BulletContainerItem> AMMO_POUCH = ITEMS.registerItem(
            "ammo_pouch",
            props -> new BulletContainerItem(props.rarity(Rarity.UNCOMMON), AMMO_POUCH_CAPACITY)
    );

    public static final DeferredItem<BulletContainerItem> CLOCKWORK_BANDOLIER = ITEMS.registerItem(
            "clockwork_bandolier",
            props -> new BulletContainerItem(props.rarity(Rarity.RARE), CLOCKWORK_BANDOLIER_CAPACITY)
    );

    private AdditionItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
