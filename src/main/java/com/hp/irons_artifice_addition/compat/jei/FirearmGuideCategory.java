package com.hp.irons_artifice_addition.compat.jei;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import com.hp.irons_artifice_addition.guide.data.FirearmGuideRecipe;
import com.hp.irons_artifice_addition.guide.render.FirearmGuideRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.hp.hpslib.jei.compat.AbstractJeiCategory;
import org.hp.hpslib.jei.compat.JeiRecipeKey;
import org.hp.hpslib.jei.compat.JeiSlotCompat;
import org.hp.hpslib.jei.widget.ScrollableSlotPanelWidget;
import org.hp.hpslib.layout.JeiLayout;

import java.util.List;

// JEI 分类：枪械基础性能图鉴速查页。
public final class FirearmGuideCategory extends AbstractJeiCategory<FirearmGuideRecipe> {
    public static final JeiRecipeKey<FirearmGuideRecipe> RECIPE_KEY =
            JeiRecipeKey.create(IronsArtificeAddition.MOD_ID, "firearms", FirearmGuideRecipe.class);

    private static final String HEADER_SLOT_NAME = "firearm_item";

    public FirearmGuideCategory(IGuiHelper guiHelper, ItemStack iconStack) {
        super(
                RECIPE_KEY,
                Component.translatable("jei.irons_artifice_addition.category.firearms"),
                guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, iconStack)
        );
    }

    @Override
    public int getWidth() {
        return FirearmGuideRenderer.WIDTH;
    }

    @Override
    public int getHeight() {
        return JeiLayout.fitHeight(FirearmGuideRenderer.PREFERRED_HEIGHT, FirearmGuideRenderer.MIN_HEIGHT);
    }

    @Override
    protected ResourceLocation getRecipeId(FirearmGuideRecipe recipe) {
        return IronsArtificeAddition.id("firearms/" + recipe.itemId().getNamespace() + "/" + recipe.itemId().getPath());
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FirearmGuideRecipe recipe, IFocusGroup focuses) {
        JeiSlotCompat.addItem(
                builder.addSlot(RecipeIngredientRole.OUTPUT, FirearmGuideRenderer.HEADER_SLOT_X + 1, FirearmGuideRenderer.HEADER_SLOT_Y + 1)
                        .setStandardSlotBackground()
                        .setSlotName(HEADER_SLOT_NAME),
                recipe.gunStack()
        );

        // 同时注册隐形输入与输出，使枪械按 U 或 R 均可快速打开基础数据页。
        JeiSlotCompat.addInvisibleItems(builder, RecipeIngredientRole.INPUT, recipe.lookupIngredients());
        JeiSlotCompat.addInvisibleItems(builder, RecipeIngredientRole.OUTPUT, recipe.lookupIngredients());
    }

    @Override
    public void draw(FirearmGuideRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        FirearmGuideRenderer.drawHeader(recipe, guiGraphics);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, FirearmGuideRecipe recipe, IFocusGroup focuses) {
        FirearmGuideRenderer.LayoutMetrics metrics = FirearmGuideRenderer.measureLayout(recipe);
        int viewportHeight = getHeight() - FirearmGuideRenderer.CONTENT_Y - FirearmGuideRenderer.CONTENT_BOTTOM_MARGIN;
        ScrollableSlotPanelWidget.builder(FirearmGuideRenderer.CONTENT_X, FirearmGuideRenderer.CONTENT_Y, FirearmGuideRenderer.CONTENT_WIDTH, viewportHeight)
                .contentHeight(metrics.contentHeight())
                .slots(List.of(), List.of())
                .contentDrawer((guiGraphics, visibleTop, visibleBottom) -> {
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                    FirearmGuideRenderer.drawScrollableContent(recipe, metrics, guiGraphics);
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                })
                .build()
                .register(builder, List.of());
    }
}
