package com.hp.irons_artifice_addition.compat.emi;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import com.hp.irons_artifice_addition.guide.data.ArtificeGuideCache;
import com.hp.irons_artifice_addition.guide.data.FirearmGuideRecipe;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.world.item.ItemStack;

// 原生 EMI 插件入口，复用与 JEI 相同的分类 ID，使 JEMI 自动跳过重复桥接。
@EmiEntrypoint
public final class ArtificeEmiPlugin implements EmiPlugin {
    public static final EmiRecipeCategory FIREARMS = new EmiRecipeCategory(
            IronsArtificeAddition.id("firearms"),
            EmiStack.of(ArtificeGuideCache.getFirearmCategoryIcon())
    );

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(FIREARMS);

        for (ItemStack gun : ArtificeGuideCache.getAllCatalystGuns()) {
            registry.addWorkstation(FIREARMS, EmiStack.of(gun));
        }

        ArtificeGuideCache.Snapshot snapshot = ArtificeGuideCache.rebuild();
        for (FirearmGuideRecipe firearm : snapshot.firearms()) {
            registry.addRecipe(new EmiFirearmGuideRecipe(firearm));
        }
    }
}
