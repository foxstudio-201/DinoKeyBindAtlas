/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.network.chat.MutableComponent
 */
package com.foxstudio.dinokeybind.edit;

import com.foxstudio.dinokeybind.AtlasText;
import com.foxstudio.dinokeybind.render.HoverTooltipState;
import com.foxstudio.dinokeybind.render.KeyboardRenderer;
import com.foxstudio.dinokeybind.render.OverlayRenderHelper;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.MutableComponent;

public final class EditModeOverlay {
    private static final int EDIT_BTN_W = 18;
    private static final int EDIT_BTN_H = 18;
    private static final int TOOLBAR_BTN_W = 44;
    private static final int TOOLBAR_BTN_H = 14;
    private static final int HUD_MARGIN = 6;
    private static final int HUD_GAP = 4;
    private static final int COG_W = 18;
    private static final int BTN_Y = 6;
    private static final String HIDDEN_KEYS_ICON = "eye";
    private static final String CATEGORIES_ICON = "C";
    private final int screenWidth;
    private final int screenHeight;
    private final int pixelScale;
    private float toolbarProgress = 0.0f;
    private final HoverTooltipState tooltipState = new HoverTooltipState();

    public EditModeOverlay(int screenWidth, int screenHeight, int pixelScale) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.pixelScale = pixelScale;
    }

    public void updateAnimations(float step, boolean editActive) {
        float target;
        float f = target = editActive ? 1.0f : 0.0f;
        if (this.toolbarProgress < target) {
            this.toolbarProgress = Math.min(target, this.toolbarProgress + step);
        } else if (this.toolbarProgress > target) {
            this.toolbarProgress = Math.max(target, this.toolbarProgress - step);
        }
    }

    public float toolbarProgress() {
        return this.toolbarProgress;
    }

    private static float easeInOut(float t) {
        return t < 0.5f ? 2.0f * t * t : 1.0f - (-2.0f * t + 2.0f) * (-2.0f * t + 2.0f) / 2.0f;
    }

    private int editBtnX() {
        return this.screenWidth - 18 - 6 - 4 - 18;
    }

    private int hiddenKeysBtnX() {
        return this.editBtnX() - 4 - 18;
    }

    private int categoriesBtnX() {
        return this.hiddenKeysBtnX() - 4 - 18;
    }

    private int sx(int x) {
        return OverlayRenderHelper.scaleX(x, this.screenWidth / 2, this.pixelScale);
    }

    private int sy(int y) {
        return OverlayRenderHelper.scaleY(y, this.screenHeight / 2, this.pixelScale);
    }

    public void render(GuiGraphics guiGraphics, KeyboardRenderer renderer, Font font, int mouseX, int mouseY, boolean editActive, boolean canUndo, boolean hiddenKeysModeActive, boolean categoriesEnabled) {
        float easedProgress;
        int centerX = this.screenWidth / 2;
        int centerY = this.screenHeight / 2;
        OverlayRenderHelper.pushScaleTransform(guiGraphics, centerX, centerY, this.pixelScale);
        int smx = this.sx(mouseX);
        int smy = this.sy(mouseY);
        String hoveredTooltipId = null;
        MutableComponent hoveredTooltip = null;
        if (!editActive) {
            if (hiddenKeysModeActive) {
                int categoriesX = this.sx(this.categoriesBtnX());
                int categoriesY = this.sy(6);
                int categoriesW = 18 * this.pixelScale;
                int categoriesH = 18 * this.pixelScale;
                boolean categoriesHovered = OverlayRenderHelper.isMouseOver(smx, smy, categoriesX, categoriesY, categoriesW, categoriesH, this.pixelScale);
                renderer.drawHudButton(guiGraphics, categoriesX, categoriesY, categoriesW, categoriesH, CATEGORIES_ICON, categoriesHovered, categoriesEnabled);
                if (categoriesHovered) {
                    hoveredTooltipId = "edit.categories";
                    hoveredTooltip = AtlasText.translatable("ui.tooltip.setting.categories", new Object[0]);
                }
            }
            int hiddenX = this.sx(this.hiddenKeysBtnX());
            int hiddenY = this.sy(6);
            int hiddenW = 18 * this.pixelScale;
            int hiddenH = 18 * this.pixelScale;
            boolean hiddenHovered = OverlayRenderHelper.isMouseOver(smx, smy, hiddenX, hiddenY, hiddenW, hiddenH, this.pixelScale);
            renderer.drawHudButton(guiGraphics, hiddenX, hiddenY, hiddenW, hiddenH, HIDDEN_KEYS_ICON, hiddenHovered, hiddenKeysModeActive);
            if (hiddenHovered) {
                hoveredTooltipId = "edit.hidden_keys";
                hoveredTooltip = AtlasText.translatable("ui.tooltip.button.hidden_keys", new Object[0]);
            }
        }
        int editX = this.sx(this.editBtnX());
        int editY = this.sy(6);
        int editW = 18 * this.pixelScale;
        int editH = 18 * this.pixelScale;
        boolean editHovered = OverlayRenderHelper.isMouseOver(smx, smy, editX, editY, editW, editH, this.pixelScale);
        renderer.drawHudButton(guiGraphics, editX, editY, editW, editH, "\u270e", editHovered, editActive);
        if (editHovered) {
            hoveredTooltipId = "edit.mode";
            hoveredTooltip = AtlasText.translatable("ui.tooltip.button.edit_mode", new Object[0]);
        }
        if ((easedProgress = EditModeOverlay.easeInOut(this.toolbarProgress)) > 0.01f) {
            int resetX;
            int undoX;
            int discardX;
            float alpha = easedProgress;
            int baseX = this.editBtnX() - 4;
            int btnY = this.sy(8);
            int btnW = 44 * this.pixelScale;
            int btnH = 14 * this.pixelScale;
            int applyX = this.sx(baseX - 44);
            boolean applyHovered = OverlayRenderHelper.isMouseOver(smx, smy, applyX, btnY, btnW, btnH, this.pixelScale) && editActive;
            renderer.drawHudButton(guiGraphics, applyX, btnY, btnW, btnH, AtlasText.text("ui.button.apply", new Object[0]), applyHovered, true, alpha);
            if (applyHovered) {
                hoveredTooltipId = "edit.apply";
                hoveredTooltip = AtlasText.translatable("ui.tooltip.button.apply_changes", new Object[0]);
            }
            boolean discardHovered = OverlayRenderHelper.isMouseOver(smx, smy, discardX = this.sx(baseX - 88 - 4), btnY, btnW, btnH, this.pixelScale) && editActive;
            renderer.drawHudButton(guiGraphics, discardX, btnY, btnW, btnH, AtlasText.text("ui.button.discard", new Object[0]), discardHovered, false, alpha);
            if (discardHovered) {
                hoveredTooltipId = "edit.discard";
                hoveredTooltip = AtlasText.translatable("ui.tooltip.button.discard_changes", new Object[0]);
            }
            boolean undoHovered = OverlayRenderHelper.isMouseOver(smx, smy, undoX = this.sx(baseX - 132 - 8), btnY, btnW, btnH, this.pixelScale) && editActive;
            renderer.drawHudButton(guiGraphics, undoX, btnY, btnW, btnH, AtlasText.text("ui.button.undo", new Object[0]), undoHovered && canUndo, false, alpha);
            if (undoHovered) {
                hoveredTooltipId = "edit.undo";
                hoveredTooltip = AtlasText.translatable("ui.tooltip.button.undo", new Object[0]);
            }
            if (!canUndo && editActive) {
                guiGraphics.fill(undoX, btnY, undoX + btnW, btnY + btnH, OverlayRenderHelper.withAlpha(-16777216, 0.5f * alpha));
            }
            boolean resetHovered = OverlayRenderHelper.isMouseOver(smx, smy, resetX = this.sx(baseX - 176 - 12), btnY, btnW, btnH, this.pixelScale) && editActive;
            renderer.drawHudButton(guiGraphics, resetX, btnY, btnW, btnH, AtlasText.text("ui.button.reset", new Object[0]), resetHovered, false, alpha);
            if (resetHovered) {
                hoveredTooltipId = "edit.reset";
                hoveredTooltip = AtlasText.translatable("ui.tooltip.button.reset_bindings", new Object[0]);
            }
        }
        this.tooltipState.update(hoveredTooltipId, mouseX, mouseY);
        if (hoveredTooltipId != null && hoveredTooltip != null) {
            this.tooltipState.renderIfReady(guiGraphics, font, this.screenWidth, this.screenHeight, this.pixelScale, mouseX, mouseY, hoveredTooltipId, List.of(hoveredTooltip));
        }
        guiGraphics.pose().popPose();
    }

    public Action hitTest(int mouseX, int mouseY, boolean editActive, boolean canUndo, boolean hiddenKeysModeActive) {
        int editY;
        int editX;
        int smx = this.sx(mouseX);
        int smy = this.sy(mouseY);
        if (!editActive) {
            int hiddenY;
            int categoriesY;
            int categoriesX;
            if (hiddenKeysModeActive && OverlayRenderHelper.isMouseOver(smx, smy, categoriesX = this.sx(this.categoriesBtnX()), categoriesY = this.sy(6), 18 * this.pixelScale, 18 * this.pixelScale, this.pixelScale)) {
                return Action.TOGGLE_CATEGORIES;
            }
            int hiddenX = this.sx(this.hiddenKeysBtnX());
            if (OverlayRenderHelper.isMouseOver(smx, smy, hiddenX, hiddenY = this.sy(6), 18 * this.pixelScale, 18 * this.pixelScale, this.pixelScale)) {
                return Action.TOGGLE_HIDDEN_KEYS;
            }
        }
        if (OverlayRenderHelper.isMouseOver(smx, smy, editX = this.sx(this.editBtnX()), editY = this.sy(6), 18 * this.pixelScale, 18 * this.pixelScale, this.pixelScale)) {
            return Action.TOGGLE_EDIT;
        }
        if (editActive && this.toolbarProgress >= 1.0f) {
            int baseX = this.editBtnX() - 4;
            int btnY = this.sy(8);
            int btnW = 44 * this.pixelScale;
            int btnH = 14 * this.pixelScale;
            int applyX = this.sx(baseX - 44);
            if (OverlayRenderHelper.isMouseOver(smx, smy, applyX, btnY, btnW, btnH, this.pixelScale)) {
                return Action.APPLY;
            }
            int discardX = this.sx(baseX - 88 - 4);
            if (OverlayRenderHelper.isMouseOver(smx, smy, discardX, btnY, btnW, btnH, this.pixelScale)) {
                return Action.DISCARD;
            }
            int undoX = this.sx(baseX - 132 - 8);
            if (canUndo && OverlayRenderHelper.isMouseOver(smx, smy, undoX, btnY, btnW, btnH, this.pixelScale)) {
                return Action.UNDO;
            }
            int resetX = this.sx(baseX - 176 - 12);
            if (OverlayRenderHelper.isMouseOver(smx, smy, resetX, btnY, btnW, btnH, this.pixelScale)) {
                return Action.RESET;
            }
        }
        return Action.NONE;
    }

    public boolean isPointOverToolbar(int mouseX, int mouseY, boolean editActive, boolean hiddenKeysModeActive) {
        int editY;
        int editX;
        int smx = this.sx(mouseX);
        int smy = this.sy(mouseY);
        if (!editActive) {
            int hiddenY;
            int categoriesY;
            int categoriesX;
            if (hiddenKeysModeActive && OverlayRenderHelper.isMouseOver(smx, smy, categoriesX = this.sx(this.categoriesBtnX()), categoriesY = this.sy(6), 18 * this.pixelScale, 18 * this.pixelScale, 0)) {
                return true;
            }
            int hiddenX = this.sx(this.hiddenKeysBtnX());
            if (OverlayRenderHelper.isMouseOver(smx, smy, hiddenX, hiddenY = this.sy(6), 18 * this.pixelScale, 18 * this.pixelScale, 0)) {
                return true;
            }
        }
        if (OverlayRenderHelper.isMouseOver(smx, smy, editX = this.sx(this.editBtnX()), editY = this.sy(6), 18 * this.pixelScale, 18 * this.pixelScale, 0)) {
            return true;
        }
        if (editActive && this.toolbarProgress >= 1.0f) {
            int applyEndX;
            int totalW;
            int baseX = this.editBtnX() - 4;
            int btnY = this.sy(8);
            int btnH = 14 * this.pixelScale;
            int resetX = this.sx(baseX - 176 - 12);
            if (OverlayRenderHelper.isMouseOver(smx, smy, resetX, btnY, totalW = (applyEndX = this.sx(baseX)) - resetX, btnH, 0)) {
                return true;
            }
        }
        return false;
    }

    public static enum Action {
        NONE,
        TOGGLE_EDIT,
        TOGGLE_HIDDEN_KEYS,
        TOGGLE_CATEGORIES,
        UNDO,
        DISCARD,
        APPLY,
        RESET;

    }
}

