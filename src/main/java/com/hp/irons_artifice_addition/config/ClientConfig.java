package com.hp.irons_artifice_addition.config;

import net.minecraftforge.common.ForgeConfigSpec;

// 客户端体验配置：自定义开火键、空仓自动装填、开镜灵敏度与提示音静音。
public final class ClientConfig {
    public enum FireInputMode {
        VANILLA_LEFT_CLICK,
        RIGHT_CLICK,
        CUSTOM_KEYBIND
    }

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.EnumValue<FireInputMode> FIRE_INPUT_MODE;
    public static final ForgeConfigSpec.BooleanValue AUTO_RELOAD_ON_EMPTY;
    public static final ForgeConfigSpec.DoubleValue SCOPE_SENSITIVITY_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue MUTE_FULL_MAG_RELOAD_SOUND;
    public static final ForgeConfigSpec.BooleanValue MUTE_ENCHANTED_BULLET_SOUND;
    public static final ForgeConfigSpec.BooleanValue MUTE_NO_AMMO_SOUND;
    public static final ForgeConfigSpec.BooleanValue HIDE_ENCHANTED_REFUND_MESSAGE;

    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("controls");

        FIRE_INPUT_MODE = BUILDER
                .comment("枪械开火输入模式：VANILLA_LEFT_CLICK=默认左键开火（若在游戏按键设置中为“枪械开火（自定义）”绑定了按键则自动优先使用该按键，绑为右键时自动放行左键并拦截右键交互）；RIGHT_CLICK=强制右键开火；CUSTOM_KEYBIND=仅使用独立“枪械开火（自定义）”按键。")
                .defineEnum("fireInputMode", FireInputMode.VANILLA_LEFT_CLICK);

        AUTO_RELOAD_ON_EMPTY = BUILDER
                .comment("弹匣为空时点击开火键是否自动触发装填（有备弹或处于创造模式时生效，无需单独按 R 键）。")
                .define("autoReloadOnEmpty", true);

        SCOPE_SENSITIVITY_MULTIPLIER = BUILDER
                .comment("使用瞄准镜开镜时的鼠标灵敏度倍率（1.0 为原版默认，越大转向越快）。")
                .defineInRange("scopeSensitivityMultiplier", 1.0D, 0.1D, 5.0D);

        BUILDER.pop();
        BUILDER.push("audio_and_feedback");

        MUTE_FULL_MAG_RELOAD_SOUND = BUILDER
                .comment("静音弹匣已满时按装填键播放的提示音（迪吉里杜管音符盒提示声）。")
                .define("muteFullMagReloadSound", false);

        MUTE_ENCHANTED_BULLET_SOUND = BUILDER
                .comment("静音附魔子弹改装件触发不消耗弹药时的提示音效。")
                .define("muteEnchantedBulletSound", false);

        MUTE_NO_AMMO_SOUND = BUILDER
                .comment("静音备弹不足尝试装填时播放的发射器卡壳提示音。")
                .define("muteNoAmmoSound", false);

        HIDE_ENCHANTED_REFUND_MESSAGE = BUILDER
                .comment("隐藏附魔子弹改装件触发省弹时在快捷栏上方显示的“已返还子弹”提示。")
                .define("hideEnchantedRefundMessage", false);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private ClientConfig() {
    }
}
