package com.hp.irons_artifice_addition.compat.jei;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import com.hp.irons_artifice_addition.guide.data.ArtificeGuideCache;
import com.hp.irons_artifice_addition.guide.data.FirearmGuideRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.hp.hpslib.jei.runtime.IndexedLookupPlugin;
import org.hp.hpslib.jei.runtime.RuntimeRecipeSync;

// JEI 插件入口：注册枪械图鉴分类，并通过 HPSlib 托管倒排查询与热同步。
@JeiPlugin
public final class ArtificeJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = IronsArtificeAddition.id("jei_plugin");

    private static final RuntimeRecipeSync<FirearmGuideRecipe> FIREARM_SYNC =
            new RuntimeRecipeSync<>(FirearmGuideCategory.RECIPE_KEY);

    private static final IndexedLookupPlugin<FirearmGuideRecipe> FIREARM_LOOKUP =
            new IndexedLookupPlugin<>(ArtificeGuideCache::getFirearmRecipes, FirearmGuideRecipe::lookupIngredients);

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new FirearmGuideCategory(guiHelper, ArtificeGuideCache.getFirearmCategoryIcon())
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ArtificeGuideCache.Snapshot snapshot = ArtificeGuideCache.getOrBuild();
        FirearmGuideCategory.RECIPE_KEY.registerRecipes(registration, snapshot.firearms());

        FIREARM_SYNC.markRegistered(snapshot.firearms());
        FIREARM_LOOKUP.invalidateCache();
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (ItemStack gun : ArtificeGuideCache.getAllCatalystGuns()) {
            FirearmGuideCategory.RECIPE_KEY.registerCatalyst(registration, gun);
        }
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        FirearmGuideCategory.RECIPE_KEY.registerLookupPlugin(registration, FIREARM_LOOKUP);
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        FIREARM_SYNC.onRuntimeAvailable(jeiRuntime);
        if (FIREARM_SYNC.getRegisteredCount() == 0) {
            refreshRuntimeRecipes();
        }
    }

    @Override
    public void onRuntimeUnavailable() {
        FIREARM_SYNC.onRuntimeUnavailable();
        FIREARM_LOOKUP.invalidateCache();
    }

    public static void refreshRuntimeRecipes() {
        if (FIREARM_SYNC.getRuntime().isEmpty()) {
            return;
        }
        ArtificeGuideCache.Snapshot snapshot = ArtificeGuideCache.rebuild();
        FIREARM_SYNC.replaceRecipes(snapshot.firearms());
        FIREARM_LOOKUP.invalidateCache();
    }
}
