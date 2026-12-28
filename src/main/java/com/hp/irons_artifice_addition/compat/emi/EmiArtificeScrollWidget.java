package com.hp.irons_artifice_addition.compat.emi;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.emi.emi.api.recipe.EmiRecipe;
import net.minecraft.client.gui.GuiGraphics;
import org.hp.hpslib.emi.EmiScrollEntry;
import org.hp.hpslib.emi.EmiScrollPanelWidget;

import java.util.List;
import java.util.function.Consumer;

// 复用 HPSlib 的 EmiScrollPanelWidget，在裁剪视口内绘制共享的排版文本与网格标题。
public final class EmiArtificeScrollWidget extends EmiScrollPanelWidget {
    private static final int SCROLL_STEP = 18;
    private final Consumer<GuiGraphics> contentDrawer;

    public EmiArtificeScrollWidget(
            EmiRecipe recipe,
            List<EmiScrollEntry> entries,
            int x,
            int y,
            int width,
            int height,
            int contentHeight,
            Consumer<GuiGraphics> contentDrawer
    ) {
        super(recipe, entries, x, y, width, height, contentHeight, SCROLL_STEP, true);
        this.contentDrawer = contentDrawer;
    }

    @Override
    protected void renderExtraViewport(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, int currentScrollOffset) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(x, y - currentScrollOffset, 0.0D);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        contentDrawer.accept(guiGraphics);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.pose().popPose();
    }
}
