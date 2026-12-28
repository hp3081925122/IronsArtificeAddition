package com.hp.irons_artifice_addition.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

// 注册自定义枪械开火键与备用开镜/刺刀冲锋按键，归类于原模组同一按键分组。
public final class AdditionKeybinds {
    public static final String CATEGORY = "itemGroup.irons_artifice";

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
        event.register(FIRE_GUN);
        event.register(SECONDARY_ACTION);
    }
}
