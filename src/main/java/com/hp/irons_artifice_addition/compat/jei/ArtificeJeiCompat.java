package com.hp.irons_artifice_addition.compat.jei;

import com.hp.irons_artifice_addition.guide.data.ArtificeGuideCache;
import net.minecraftforge.fml.ModList;

// JEI 软集成隔离桥接层：未安装 JEI 时仅清理共享数据缓存，不触发任何 JEI 类型加载。
public final class ArtificeJeiCompat {
    private static final String JEI_MOD_ID = "jei";

    private ArtificeJeiCompat() {
    }

    public static void invalidateData() {
        ArtificeGuideCache.invalidate();
    }

    public static void refreshRuntime() {
        ArtificeGuideCache.invalidate();
        if (ModList.get().isLoaded(JEI_MOD_ID)) {
            ArtificeJeiPlugin.refreshRuntimeRecipes();
        }
    }
}
