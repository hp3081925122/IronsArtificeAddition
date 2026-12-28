package com.hp.irons_artifice_addition.config;

import net.minecraftforge.common.ForgeConfigSpec;

// 通用服务端与双端配置，控制 Curios 弹药读取与自动收纳等玩法行为。
public final class CommonConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue CURIOS_AMMO_ENABLED;
    public static final ForgeConfigSpec.BooleanValue CURIOS_AUTO_PICKUP_ENABLED;

    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("curios");

        CURIOS_AMMO_ENABLED = BUILDER
                .comment("是否允许枪械装填与备弹 HUD 直接读取并消耗 Curios 饰品栏中的子弹与弹药盒/弹药袋。")
                .define("curiosAmmoEnabled", true);

        CURIOS_AUTO_PICKUP_ENABLED = BUILDER
                .comment("是否允许拾取地上的子弹时自动收纳进装备在 Curios 饰品栏中的弹药盒/弹药袋。")
                .define("curiosAutoPickupEnabled", true);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private CommonConfig() {
    }
}
