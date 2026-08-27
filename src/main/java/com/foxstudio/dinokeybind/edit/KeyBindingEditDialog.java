/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraftforge.client.settings.KeyModifier
 */
package com.foxstudio.dinokeybind.edit;

import com.foxstudio.dinokeybind.AtlasText;
import com.foxstudio.dinokeybind.KeyVisualStyle;
import com.foxstudio.dinokeybind.render.KeyboardRenderer;
import com.foxstudio.dinokeybind.render.OverlayRenderHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.settings.KeyModifier;

public final class KeyBindingEditDialog {
    private static final int DIALOG_W = 170;
    private static final int DIALOG_H_CHOOSE = 72;
    private static final int DIALOG_H_CAPTURE = 52;
    private static final int DIALOG_H_CAPTURED = 72;
    private static final int BTN_W = 46;
    private static final int BTN_H = 12;
    private static final int BTN_GAP = 6;
    private static final int PAD = 8;
    private static final float LABEL_SCALE = 0.7f;
    private final int screenWidth;
    private final int screenHeight;
    private final int pixelScale;
    private String bindingLabel;
    private String currentKeyName;
    private State state = State.CHOOSE;
    private InputConstants.Key capturedKey = null;
    private KeyModifier capturedModifier = KeyModifier.NONE;
    private boolean visible = false;
    private boolean forNewAssignment = false;
    private long openTimeNanos = 0L;
    private boolean closing = false;
    private long closeTimeNanos = 0L;
    private int sourceGlfwKey = -1;

    public KeyBindingEditDialog(int screenWidth, int screenHeight, int pixelScale) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.pixelScale = pixelScale;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public boolean isCapturing() {
        return this.visible && !this.closing && this.state == State.CAPTURE;
    }

    public State getState() {
        return this.state;
    }

    public String getBindingLabel() {
        return this.bindingLabel;
    }

    public int getSourceGlfwKey() {
        return this.sourceGlfwKey;
    }

    public boolean isForNewAssignment() {
        return this.forNewAssignment;
    }

    public InputConstants.Key getCapturedKey() {
        return this.capturedKey;
    }

    public KeyModifier getCapturedModifier() {
        return this.capturedModifier;
    }

    public void openForEdit(String bindingLabel, String currentKeyName, int sourceGlfwKey) {
        this.bindingLabel = bindingLabel;
        this.currentKeyName = currentKeyName;
        this.state = State.CHOOSE;
        this.capturedKey = null;
        this.capturedModifier = KeyModifier.NONE;
        this.visible = true;
        this.forNewAssignment = false;
        this.sourceGlfwKey = sourceGlfwKey;
        this.openTimeNanos = System.nanoTime();
    }

    public void openForNewAssignment(String bindingLabel, String translationKey) {
        this.bindingLabel = bindingLabel;
        this.currentKeyName = AtlasText.text("ui.key.none", new Object[0]);
        this.state = State.CAPTURE;
        this.capturedKey = null;
        this.capturedModifier = KeyModifier.NONE;
        this.visible = true;
        this.forNewAssignment = true;
        this.sourceGlfwKey = -1;
        this.openTimeNanos = System.nanoTime();
    }

    public void close() {
        if (!this.visible || this.closing) {
            return;
        }
        this.closing = true;
        this.closeTimeNanos = System.nanoTime();
    }

    public void startCapture() {
        this.state = State.CAPTURE;
        this.capturedKey = null;
        this.capturedModifier = KeyModifier.NONE;
    }

    public void setCapturedKey(InputConstants.Key key, KeyModifier modifier) {
        this.capturedKey = key;
        this.capturedModifier = modifier;
        this.state = State.CAPTURED;
    }

    private int sx(int x) {
        return OverlayRenderHelper.scaleX(x, this.screenWidth / 2, this.pixelScale);
    }

    private int sy(int y) {
        return OverlayRenderHelper.scaleY(y, this.screenHeight / 2, this.pixelScale);
    }

    private int dialogH() {
        return switch (this.state) {
            default -> throw new IncompatibleClassChangeError();
            case CHOOSE -> 72;
            case CAPTURE -> 52;
            case CAPTURED -> 72;
        };
    }

    private int dialogX() {
        return (this.screenWidth - 170) / 2;
    }

    private int dialogY() {
        return (this.screenHeight - this.dialogH()) / 2;
    }

    public void render(GuiGraphics guiGraphics, KeyboardRenderer renderer, Font font, int mouseX, int mouseY) {
        Object title;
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
                this.state = State.CHOOSE;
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
        int dw = 170 * this.pixelScale;
        int dh = this.dialogH() * this.pixelScale;
        int dx = this.sx(this.dialogX());
        int dy = this.sy(this.dialogY());
        int cr = this.pixelScale;
        int boxFill = OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.12f);
        OverlayRenderHelper.blitBlurredBackground(guiGraphics, dx, dy, dw, dh, this.dialogX(), this.dialogY(), 170, this.dialogH(), fadeAlpha);
        OverlayRenderHelper.fillRoundedRect(guiGraphics, dx, dy, dw, dh, cr, OverlayRenderHelper.withAlpha(boxFill, fadeAlpha * KeyVisualStyle.panelAlpha()));
        OverlayRenderHelper.drawRoundedRectOutline(guiGraphics, dx, dy, dw, dh, cr, OverlayRenderHelper.withAlpha(KeyVisualStyle.boxBorder(), fadeAlpha), this.pixelScale);
        if (this.state == State.CAPTURE) {
            title = AtlasText.text("ui.dialog.press_key", new Object[0]);
        } else {
            title = AtlasText.text("ui.dialog.edit_title", this.bindingLabel);
            if (((String)title).length() > 30) {
                title = ((String)title).substring(0, 27) + "...";
            }
        }
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((double)dx + (double)dw / 2.0, (double)(dy + 8 * this.pixelScale), 0.0);
        guiGraphics.pose().scale((float)this.pixelScale * 0.85f, (float)this.pixelScale * 0.85f, 1.0f);
        guiGraphics.drawCenteredString(font, (String)title, 0, 0, OverlayRenderHelper.withAlpha(KeyVisualStyle.boxText(), fadeAlpha));
        guiGraphics.pose().popPose();
        switch (this.state) {
            case CHOOSE: {
                this.renderChooseState(guiGraphics, renderer, font, dx, dy, dw, dh, smx, smy, fadeAlpha);
                break;
            }
            case CAPTURE: {
                this.renderCaptureState(guiGraphics, font, dx, dy, dw, dh, fadeAlpha);
                break;
            }
            case CAPTURED: {
                this.renderCapturedState(guiGraphics, renderer, font, dx, dy, dw, dh, smx, smy, fadeAlpha);
            }
        }
        guiGraphics.pose().popPose();
    }

    private void renderChooseState(GuiGraphics guiGraphics, KeyboardRenderer renderer, Font font, int dx, int dy, int dw, int dh, int smx, int smy, float fadeAlpha) {
        String info = AtlasText.text("ui.dialog.current_binding", this.currentKeyName);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((double)dx + (double)dw / 2.0, (double)(dy + 22 * this.pixelScale), 0.0);
        guiGraphics.pose().scale((float)this.pixelScale * 0.7f, (float)this.pixelScale * 0.7f, 1.0f);
        guiGraphics.drawCenteredString(font, info, 0, 0, OverlayRenderHelper.withAlpha(KeyVisualStyle.boxSourceText(), fadeAlpha));
        guiGraphics.pose().popPose();
        int btnW = 46 * this.pixelScale;
        int btnH = 12 * this.pixelScale;
        int btnGap = 6 * this.pixelScale;
        int totalBtnW = btnW * 3 + btnGap * 2;
        int btnStartX = dx + (dw - totalBtnW) / 2;
        int btnY = dy + dh - btnH - 8 * this.pixelScale;
        boolean allowHover = !this.closing;
        renderer.drawHudButton(guiGraphics, btnStartX, btnY, btnW, btnH, AtlasText.text("ui.button.remove", new Object[0]), allowHover && OverlayRenderHelper.isMouseOver(smx, smy, btnStartX, btnY, btnW, btnH, this.pixelScale), false, fadeAlpha);
        renderer.drawHudButton(guiGraphics, btnStartX + btnW + btnGap, btnY, btnW, btnH, AtlasText.text("ui.button.update", new Object[0]), allowHover && OverlayRenderHelper.isMouseOver(smx, smy, btnStartX + btnW + btnGap, btnY, btnW, btnH, this.pixelScale), true, fadeAlpha);
        renderer.drawHudButton(guiGraphics, btnStartX + 2 * (btnW + btnGap), btnY, btnW, btnH, AtlasText.text("ui.button.cancel", new Object[0]), allowHover && OverlayRenderHelper.isMouseOver(smx, smy, btnStartX + 2 * (btnW + btnGap), btnY, btnW, btnH, this.pixelScale), false, fadeAlpha);
    }

    private void renderCaptureState(GuiGraphics guiGraphics, Font font, int dx, int dy, int dw, int dh, float fadeAlpha) {
        String hint = AtlasText.text("ui.dialog.escape_to_cancel", new Object[0]);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((double)dx + (double)dw / 2.0, (double)(dy + dh - 16 * this.pixelScale), 0.0);
        guiGraphics.pose().scale((float)this.pixelScale * 0.7f, (float)this.pixelScale * 0.7f, 1.0f);
        guiGraphics.drawCenteredString(font, hint, 0, 0, OverlayRenderHelper.withAlpha(KeyVisualStyle.boxSourceText(), fadeAlpha));
        guiGraphics.pose().popPose();
    }

    private void renderCapturedState(GuiGraphics guiGraphics, KeyboardRenderer renderer, Font font, int dx, int dy, int dw, int dh, int smx, int smy, float fadeAlpha) {
        String keyName = this.formatCapturedKey();
        String info = AtlasText.text("ui.dialog.new_binding", keyName);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((double)dx + (double)dw / 2.0, (double)(dy + 22 * this.pixelScale), 0.0);
        guiGraphics.pose().scale((float)this.pixelScale * 0.7f, (float)this.pixelScale * 0.7f, 1.0f);
        guiGraphics.drawCenteredString(font, info, 0, 0, OverlayRenderHelper.withAlpha(KeyVisualStyle.boxText(), fadeAlpha));
        guiGraphics.pose().popPose();
        int btnW = 46 * this.pixelScale;
        int btnH = 12 * this.pixelScale;
        int btnGap = 6 * this.pixelScale;
        int totalBtnW = btnW * 2 + btnGap;
        int btnStartX = dx + (dw - totalBtnW) / 2;
        int btnY = dy + dh - btnH - 8 * this.pixelScale;
        boolean allowHover = !this.closing;
        renderer.drawHudButton(guiGraphics, btnStartX, btnY, btnW, btnH, AtlasText.text("ui.button.confirm", new Object[0]), allowHover && OverlayRenderHelper.isMouseOver(smx, smy, btnStartX, btnY, btnW, btnH, this.pixelScale), true, fadeAlpha);
        renderer.drawHudButton(guiGraphics, btnStartX + btnW + btnGap, btnY, btnW, btnH, AtlasText.text("ui.button.cancel", new Object[0]), allowHover && OverlayRenderHelper.isMouseOver(smx, smy, btnStartX + btnW + btnGap, btnY, btnW, btnH, this.pixelScale), false, fadeAlpha);
    }

    public String formatCapturedKey() {
        if (this.capturedKey == null) {
            return AtlasText.text("ui.key.none", new Object[0]);
        }
        String keyName = this.capturedKey.getDisplayName().getString();
        if (this.capturedModifier != null && this.capturedModifier != KeyModifier.NONE) {
            String modName;
            switch (this.capturedModifier) {
                case SHIFT: {
                    modName = AtlasText.text("ui.modifier.shift", new Object[0]);
                    break;
                }
                case CONTROL: {
                    modName = AtlasText.text("ui.modifier.ctrl", new Object[0]);
                    break;
                }
                case ALT: {
                    modName = AtlasText.text("ui.modifier.alt", new Object[0]);
                    break;
                }
                default: {
                    modName = "";
                }
            }
            if (!modName.isEmpty()) {
                return modName + " + " + keyName;
            }
        }
        return keyName;
    }

    public Result hitTest(int mouseX, int mouseY) {
        if (!this.visible || this.closing) {
            return Result.NONE;
        }
        int smx = this.sx(mouseX);
        int smy = this.sy(mouseY);
        int dw = 170 * this.pixelScale;
        int dh = this.dialogH() * this.pixelScale;
        int dx = this.sx(this.dialogX());
        int dy = this.sy(this.dialogY());
        switch (this.state) {
            case CHOOSE: {
                int btnW = 46 * this.pixelScale;
                int btnH = 12 * this.pixelScale;
                int btnGap = 6 * this.pixelScale;
                int totalBtnW = btnW * 3 + btnGap * 2;
                int btnStartX = dx + (dw - totalBtnW) / 2;
                int btnY = dy + dh - btnH - 8 * this.pixelScale;
                if (OverlayRenderHelper.isMouseOver(smx, smy, btnStartX, btnY, btnW, btnH, this.pixelScale)) {
                    return Result.REMOVE;
                }
                if (OverlayRenderHelper.isMouseOver(smx, smy, btnStartX + btnW + btnGap, btnY, btnW, btnH, this.pixelScale)) {
                    return Result.START_CAPTURE;
                }
                if (OverlayRenderHelper.isMouseOver(smx, smy, btnStartX + 2 * (btnW + btnGap), btnY, btnW, btnH, this.pixelScale)) {
                    return Result.CANCEL;
                }
                return Result.NONE;
            }
            case CAPTURE: {
                return Result.NONE;
            }
            case CAPTURED: {
                int btnW = 46 * this.pixelScale;
                int btnH = 12 * this.pixelScale;
                int btnGap = 6 * this.pixelScale;
                int totalBtnW = btnW * 2 + btnGap;
                int btnStartX = dx + (dw - totalBtnW) / 2;
                int btnY = dy + dh - btnH - 8 * this.pixelScale;
                if (OverlayRenderHelper.isMouseOver(smx, smy, btnStartX, btnY, btnW, btnH, this.pixelScale)) {
                    return Result.CONFIRM_UPDATE;
                }
                if (OverlayRenderHelper.isMouseOver(smx, smy, btnStartX + btnW + btnGap, btnY, btnW, btnH, this.pixelScale)) {
                    return Result.CANCEL;
                }
                return Result.NONE;
            }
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
        return OverlayRenderHelper.isMouseOver(smx, smy, dx, dy, 170 * this.pixelScale, this.dialogH() * this.pixelScale, 0);
    }

    static enum State {
        CHOOSE,
        CAPTURE,
        CAPTURED;

    }

    public static enum Result {
        NONE,
        REMOVE,
        CONFIRM_UPDATE,
        CANCEL,
        START_CAPTURE;

    }
}

