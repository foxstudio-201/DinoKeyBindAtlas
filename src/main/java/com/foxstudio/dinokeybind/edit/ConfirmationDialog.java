/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.util.FormattedCharSequence
 */
package com.foxstudio.dinokeybind.edit;

import com.foxstudio.dinokeybind.AtlasText;
import com.foxstudio.dinokeybind.KeyVisualStyle;
import com.foxstudio.dinokeybind.render.KeyboardRenderer;
import com.foxstudio.dinokeybind.render.OverlayRenderHelper;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

public final class ConfirmationDialog {
    private static final int DIALOG_W = 170;
    private static final int DIALOG_MIN_H = 52;
    private static final int BTN_W = 46;
    private static final int BTN_H = 12;
    private static final int BTN_GAP = 6;
    private static final int PAD = 8;
    private static final int TITLE_BOTTOM_GAP = 8;
    private final int screenWidth;
    private final int screenHeight;
    private final int pixelScale;
    private String title = "";
    private boolean visible = false;
    private long openTimeNanos = 0L;
    private boolean closing = false;
    private long closeTimeNanos = 0L;
    private int currentDialogHeight = 52;

    public ConfirmationDialog(int screenWidth, int screenHeight, int pixelScale) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.pixelScale = pixelScale;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void open(String title) {
        this.title = title;
        this.visible = true;
        this.closing = false;
        this.openTimeNanos = System.nanoTime();
        this.currentDialogHeight = 52;
    }

    public void close() {
        if (!this.visible || this.closing) {
            return;
        }
        this.closing = true;
        this.closeTimeNanos = System.nanoTime();
    }

    private int sx(int x) {
        return OverlayRenderHelper.scaleX(x, this.screenWidth / 2, this.pixelScale);
    }

    private int sy(int y) {
        return OverlayRenderHelper.scaleY(y, this.screenHeight / 2, this.pixelScale);
    }

    private int dialogX() {
        return (this.screenWidth - 170) / 2;
    }

    private int dialogY() {
        return (this.screenHeight - this.currentDialogHeight) / 2;
    }

    private List<FormattedCharSequence> wrappedTitle(Font font) {
        int maxTextWidth = Math.max(60, Math.round(154.0f / Math.max(0.1f, 0.85f)));
        return font.split((FormattedText)Component.literal((String)this.title), maxTextWidth);
    }

    private int dialogHeight(Font font) {
        if (font == null) {
            return this.currentDialogHeight;
        }
        int lineCount = Math.max(1, this.wrappedTitle(font).size());
        Objects.requireNonNull(font);
        int scaledLineHeight = Math.max(1, Math.round(9.0f * 0.85f));
        return Math.max(52, 8 + lineCount * scaledLineHeight + 8 + 12 + 8);
    }

    public void render(GuiGraphics guiGraphics, KeyboardRenderer renderer, Font font, int mouseX, int mouseY) {
        if (!this.visible) {
            return;
        }
        float elapsedMs = (float)(System.nanoTime() - this.openTimeNanos) / 1000000.0f;
        float fadeAlpha = Math.min(1.0f, elapsedMs / 200.0f);
        fadeAlpha = 1.0f - (1.0f - fadeAlpha) * (1.0f - fadeAlpha);
        if (this.closing) {
            float closeMs = (float)(System.nanoTime() - this.closeTimeNanos) / 1000000.0f;
            float closeAlpha = Math.max(0.0f, 1.0f - closeMs / 300.0f);
            if ((fadeAlpha *= (closeAlpha *= closeAlpha)) < 0.02f) {
                this.visible = false;
                this.closing = false;
                return;
            }
        }
        int centerX = this.screenWidth / 2;
        int centerY = this.screenHeight / 2;
        OverlayRenderHelper.pushScaleTransform(guiGraphics, centerX, centerY, this.pixelScale);
        int smx = this.sx(mouseX);
        int smy = this.sy(mouseY);
        int overlayLeft = this.sx(0);
        int overlayTop = this.sy(0);
        int overlayRight = this.sx(this.screenWidth);
        int overlayBottom = this.sy(this.screenHeight);
        int bgAlpha = Math.round(96.0f * fadeAlpha);
        guiGraphics.fill(overlayLeft, overlayTop, overlayRight, overlayBottom, bgAlpha << 24);
        this.currentDialogHeight = this.dialogHeight(font);
        int dw = 170 * this.pixelScale;
        int dh = this.currentDialogHeight * this.pixelScale;
        int dx = this.sx(this.dialogX());
        int dy = this.sy(this.dialogY());
        int cr = this.pixelScale;
        int boxFill = OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.12f);
        OverlayRenderHelper.blitBlurredBackground(guiGraphics, dx, dy, dw, dh, this.dialogX(), this.dialogY(), 170, this.currentDialogHeight, fadeAlpha);
        OverlayRenderHelper.fillRoundedRect(guiGraphics, dx, dy, dw, dh, cr, OverlayRenderHelper.withAlpha(boxFill, fadeAlpha * KeyVisualStyle.panelAlpha()));
        OverlayRenderHelper.drawRoundedRectOutline(guiGraphics, dx, dy, dw, dh, cr, OverlayRenderHelper.withAlpha(KeyVisualStyle.boxBorder(), fadeAlpha), this.pixelScale);
        List<FormattedCharSequence> titleLines = this.wrappedTitle(font);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((double)dx + (double)dw / 2.0, (double)(dy + 8 * this.pixelScale), 0.0);
        guiGraphics.pose().scale((float)this.pixelScale * 0.85f, (float)this.pixelScale * 0.85f, 1.0f);
        for (int index = 0; index < titleLines.size(); ++index) {
            Objects.requireNonNull(font);
            guiGraphics.drawCenteredString(font, titleLines.get(index), 0, index * 9, OverlayRenderHelper.withAlpha(KeyVisualStyle.boxText(), fadeAlpha));
        }
        guiGraphics.pose().popPose();
        int btnW = 46 * this.pixelScale;
        int btnH = 12 * this.pixelScale;
        int btnGap = 6 * this.pixelScale;
        int totalBtnW = btnW * 2 + btnGap;
        int btnStartX = dx + (dw - totalBtnW) / 2;
        int btnY = dy + dh - btnH - 8 * this.pixelScale;
        boolean allowHover = !this.closing;
        renderer.drawHudButton(guiGraphics, btnStartX, btnY, btnW, btnH, AtlasText.text("ui.button.no", new Object[0]), allowHover && OverlayRenderHelper.isMouseOver(smx, smy, btnStartX, btnY, btnW, btnH, this.pixelScale), false, fadeAlpha);
        renderer.drawHudButton(guiGraphics, btnStartX + btnW + btnGap, btnY, btnW, btnH, AtlasText.text("ui.button.yes", new Object[0]), allowHover && OverlayRenderHelper.isMouseOver(smx, smy, btnStartX + btnW + btnGap, btnY, btnW, btnH, this.pixelScale), true, fadeAlpha);
        guiGraphics.pose().popPose();
    }

    public Result hitTest(int mouseX, int mouseY) {
        int btnH;
        int dy;
        int btnY;
        int btnGap;
        int btnW;
        int totalBtnW;
        if (!this.visible || this.closing) {
            return Result.NONE;
        }
        int smx = this.sx(mouseX);
        int smy = this.sy(mouseY);
        int dw = 170 * this.pixelScale;
        int dh = this.currentDialogHeight * this.pixelScale;
        int dx = this.sx(this.dialogX());
        int btnStartX = dx + (dw - (totalBtnW = (btnW = 46 * this.pixelScale) * 2 + (btnGap = 6 * this.pixelScale))) / 2;
        if (OverlayRenderHelper.isMouseOver(smx, smy, btnStartX, btnY = (dy = this.sy(this.dialogY())) + dh - (btnH = 12 * this.pixelScale) - 8 * this.pixelScale, btnW, btnH, this.pixelScale)) {
            return Result.CANCEL;
        }
        if (OverlayRenderHelper.isMouseOver(smx, smy, btnStartX + btnW + btnGap, btnY, btnW, btnH, this.pixelScale)) {
            return Result.CONFIRM;
        }
        return Result.NONE;
    }

    public boolean isPointOverDialog(int mouseX, int mouseY) {
        if (!this.visible || this.closing) {
            return false;
        }
        int smx = this.sx(mouseX);
        int smy = this.sy(mouseY);
        int dx = this.sx(this.dialogX());
        int dy = this.sy(this.dialogY());
        int dw = 170 * this.pixelScale;
        int dh = this.currentDialogHeight * this.pixelScale;
        return smx >= dx && smx < dx + dw && smy >= dy && smy < dy + dh;
    }

    public static enum Result {
        NONE,
        CONFIRM,
        CANCEL;

    }
}

