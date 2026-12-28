package com.hp.irons_artifice_addition.client;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

// 将自定义开火和备用开镜、刺刀冲锋按键放在本附属的独立分组中。
public final class AdditionKeybinds {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(IronsArtificeAddition.id("main"));

    public static final KeyMapping FIRE_GUN = new KeyMapping(
            "key.irons_artifice_addition.fire_gun",
            KeyConflictContext.IN_GAME,
            InputConstants.UNKNOWN,
            CATEGORY
    );

    public static final KeyMapping SECONDARY_ACTION = new KeyMapping(
            "key.irons_artifice_addition.secondary_action",
            KeyConflictContext.IN_GAME,
            InputConstants.UNKNOWN,
            CATEGORY
    );

    private AdditionKeybinds() {
    }

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(FIRE_GUN);
        event.register(SECONDARY_ACTION);
    }
}
