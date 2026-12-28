package com.hp.irons_artifice_addition.guide.render;

import com.hp.irons_artifice_addition.guide.data.FirearmGuideRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.hp.hpslib.render.HpslibUiTheme;
import org.hp.hpslib.render.PanelRenderer;
import org.hp.hpslib.render.TextWrapUtil;

// 负责枪械图鉴的固定标题与可滚动性能面板的排版和绘制。
public final class FirearmGuideRenderer {
    public static final int WIDTH = 196;
    public static final int PREFERRED_HEIGHT = 166;
    public static final int MIN_HEIGHT = 122;

    public static final int HEADER_X = 4;
    public static final int HEADER_Y = 4;
    public static final int HEADER_WIDTH = 188;
    public static final int HEADER_HEIGHT = 44;
    public static final int HEADER_SLOT_X = HEADER_X + 8;
    public static final int HEADER_SLOT_Y = HEADER_Y + 13;
    public static final int HEADER_TEXT_X = HEADER_X + 32;
    public static final int HEADER_TEXT_WIDTH = HEADER_WIDTH - 38;

    public static final int CONTENT_X = 4;
    public static final int CONTENT_Y = 52;
    public static final int CONTENT_WIDTH = 188;
    public static final int CONTENT_BOTTOM_MARGIN = 4;

    private static final int SCROLLBAR_RESERVE = 16;
    public static final int VIEWPORT_INNER_WIDTH = CONTENT_WIDTH - SCROLLBAR_RESERVE;
    public static final int PAD_X = 6;
    public static final int BULLET_INDENT = 8;
    public static final int TEXT_WIDTH = VIEWPORT_INNER_WIDTH - PAD_X * 2;
    public static final int BULLET_TEXT_WIDTH = TEXT_WIDTH - BULLET_INDENT;
    public static final int LINE_HEIGHT = 10;

    private FirearmGuideRenderer() {
    }

    public static void drawHeader(FirearmGuideRecipe recipe, GuiGraphicsExtractor guiGraphics) {
        Font font = Minecraft.getInstance().font;
        HpslibUiTheme.PanelTheme theme = HpslibUiTheme.current();
        int titleColor = theme.resolveHeaderTextColor(0xFF1F1F1F);
        int subColor = theme.resolveSectionTextColor(0xFF4A4A4A);

        PanelRenderer.drawPanel(guiGraphics, HEADER_X, HEADER_Y, HEADER_WIDTH, HEADER_HEIGHT, theme);
        TextWrapUtil.drawWrappedEllipsis(guiGraphics, font, recipe.displayName(), HEADER_TEXT_X, HEADER_Y + 6, HEADER_TEXT_WIDTH, 10, titleColor, 1);
        TextWrapUtil.drawWrappedEllipsis(
                guiGraphics,
                font,
                Component.translatable("jei.irons_artifice_addition.firearm.mode_line", recipe.fireModeName()),
                HEADER_TEXT_X,
                HEADER_Y + 18,
                HEADER_TEXT_WIDTH,
                10,
                0xFF9A6700,
                1
        );
        TextWrapUtil.drawWrappedEllipsis(
                guiGraphics,
                font,
                Component.translatable("jei.irons_artifice_addition.firearm.header_summary", recipe.magazineCapacity(), recipe.modifierSlots()),
                HEADER_TEXT_X,
                HEADER_Y + 30,
                HEADER_TEXT_WIDTH,
                10,
                subColor,
                1
        );
    }

    public static LayoutMetrics measureLayout(FirearmGuideRecipe recipe) {
        Font font = Minecraft.getInstance().font;
        int cursorY = 6 + 12;
        for (Component stat : recipe.statLines()) {
            int count = TextWrapUtil.lineCount(font, stat, BULLET_TEXT_WIDTH);
            cursorY += count * LINE_HEIGHT + 2;
        }
        return new LayoutMetrics(cursorY + 4);
    }

    public static void drawScrollableContent(FirearmGuideRecipe recipe, LayoutMetrics metrics, GuiGraphicsExtractor guiGraphics) {
        Font font = Minecraft.getInstance().font;
        HpslibUiTheme.PanelTheme theme = HpslibUiTheme.current();
        int headerColor = theme.resolveHeaderTextColor(0xFF1F1F1F);
        int bodyColor = theme.resolveSectionTextColor(0xFF3A3A3A);

        int cursorY = 6;
        guiGraphics.text(font, Component.translatable("jei.irons_artifice_addition.firearm.stats_header"), PAD_X, cursorY, headerColor, false);
        cursorY += 12;

        for (Component stat : recipe.statLines()) {
            guiGraphics.text(font, "•", PAD_X, cursorY, bodyColor, false);
            int lines = TextWrapUtil.drawWrapped(guiGraphics, font, stat, PAD_X + BULLET_INDENT, cursorY, BULLET_TEXT_WIDTH, LINE_HEIGHT, bodyColor, Integer.MAX_VALUE);
            cursorY += lines * LINE_HEIGHT + 2;
        }
    }

    public record LayoutMetrics(int contentHeight) {
    }
}
