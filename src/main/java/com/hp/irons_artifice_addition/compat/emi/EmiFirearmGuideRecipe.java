package com.hp.irons_artifice_addition.compat.emi;

import com.hp.irons_artifice_addition.IronsArtificeAddition;
import com.hp.irons_artifice_addition.guide.data.FirearmGuideRecipe;
import com.hp.irons_artifice_addition.guide.render.FirearmGuideRenderer;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import org.hp.hpslib.layout.EmiLayout;

import java.util.List;

// 枪械基础性能的原生 EMI 信息页，与 JEI 共享数据与布局。
public final class EmiFirearmGuideRecipe implements EmiRecipe {
    private final FirearmGuideRecipe recipe;
    private final List<EmiIngredient> inputs;
    private final List<EmiStack> outputs;

    public EmiFirearmGuideRecipe(FirearmGuideRecipe recipe) {
        this.recipe = recipe;
        EmiStack gunStack = EmiStack.of(recipe.gunStack());
        this.inputs = List.of(gunStack);
        this.outputs = List.of(gunStack);
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return ArtificeEmiPlugin.FIREARMS;
    }

    @Override
    public ResourceLocation getId() {
        return IronsArtificeAddition.id("/firearms/" + recipe.itemId().getNamespace() + "/" + recipe.itemId().getPath());
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return outputs;
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public int getDisplayWidth() {
        return FirearmGuideRenderer.WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        return EmiLayout.fitHeight(FirearmGuideRenderer.PREFERRED_HEIGHT, FirearmGuideRenderer.MIN_HEIGHT);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addDrawable(
                0,
                0,
                FirearmGuideRenderer.WIDTH,
                FirearmGuideRenderer.HEADER_Y + FirearmGuideRenderer.HEADER_HEIGHT,
                (guiGraphics, mouseX, mouseY, delta) -> FirearmGuideRenderer.drawHeader(recipe, guiGraphics)
        );

        widgets.addSlot(EmiStack.of(recipe.gunStack()), FirearmGuideRenderer.HEADER_SLOT_X, FirearmGuideRenderer.HEADER_SLOT_Y)
                .drawBack(true)
                .recipeContext(this);

        FirearmGuideRenderer.LayoutMetrics metrics = FirearmGuideRenderer.measureLayout(recipe);
        int viewportHeight = Math.max(40, widgets.getHeight() - FirearmGuideRenderer.CONTENT_Y - FirearmGuideRenderer.CONTENT_BOTTOM_MARGIN);
        widgets.add(new EmiArtificeScrollWidget(
                this,
                List.of(),
                FirearmGuideRenderer.CONTENT_X,
                FirearmGuideRenderer.CONTENT_Y,
                FirearmGuideRenderer.CONTENT_WIDTH,
                viewportHeight,
                metrics.contentHeight(),
                guiGraphics -> FirearmGuideRenderer.drawScrollableContent(recipe, metrics, guiGraphics)
        ));
    }
}
