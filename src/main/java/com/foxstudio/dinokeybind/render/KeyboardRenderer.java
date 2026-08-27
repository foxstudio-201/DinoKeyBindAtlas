/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.BufferBuilder$RenderedBuffer
 *  com.mojang.blaze3d.vertex.BufferUploader
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.renderer.GameRenderer
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.texture.TextureManager
 *  net.minecraft.resources.ResourceLocation
 *  org.joml.Matrix4f
 */
package com.foxstudio.dinokeybind.render;

import com.foxstudio.dinokeybind.KeyVisualStyle;
import com.foxstudio.dinokeybind.box.BoxPosition;
import com.foxstudio.dinokeybind.box.BoxTextLayout;
import com.foxstudio.dinokeybind.box.BoxTextRow;
import com.foxstudio.dinokeybind.layout.KeyboardKey;
import com.foxstudio.dinokeybind.layout.KeyboardKeyShape;
import com.foxstudio.dinokeybind.render.OverlayRenderHelper;
import com.foxstudio.dinokeybind.render.PixelArtIcons;
import com.foxstudio.dinokeybind.render.ShapeGeometry;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public final class KeyboardRenderer
implements AutoCloseable {
    private final Minecraft minecraft;
    private final TextureManager textureManager;
    private final Font font;
    private final int pixelScale;
    private final String texturePrefix;
    private final Map<KeySpriteKey, SpriteTexture> keySprites = new HashMap<KeySpriteKey, SpriteTexture>();
    private final Map<PanelSpriteKey, SpriteTexture> panelSprites = new HashMap<PanelSpriteKey, SpriteTexture>();
    private final Map<HousingSpriteKey, SpriteTexture> housingSprites = new HashMap<HousingSpriteKey, SpriteTexture>();
    private final Map<MouseSpriteKey, SpriteTexture> mouseSprites = new HashMap<MouseSpriteKey, SpriteTexture>();
    private final Map<IconSpriteKey, SpriteTexture> iconSprites = new HashMap<IconSpriteKey, SpriteTexture>();
    private final Map<CenteredLabelKey, CenteredLabelLayout> centeredLabelLayouts = new HashMap<CenteredLabelKey, CenteredLabelLayout>();
    private int nextTextureId = 0;
    private BufferBuilder polyBatchBuilder;
    private Matrix4f polyBatchMatrix;

    public KeyboardRenderer(Minecraft minecraft, Font font, int pixelScale) {
        this.minecraft = minecraft;
        this.textureManager = minecraft.getTextureManager();
        this.font = font;
        this.pixelScale = pixelScale;
        this.texturePrefix = "dinokeybind/keyboard_" + Integer.toUnsignedString(System.identityHashCode(this), 16);
    }

    public boolean matches(Minecraft minecraft, Font font, int pixelScale) {
        return this.minecraft == minecraft && this.font == font && this.pixelScale == pixelScale;
    }

    public void drawKeyboardHousing(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        this.housingSprite(width, height).blit(guiGraphics, x, y);
    }

    void prewarmHousingSprite(int width, int height) {
        this.housingSprite(width, height);
    }

    public void drawMouseDevice(GuiGraphics guiGraphics, int x, int y, int width, int height, List<KeyboardKey> mouseKeys, Function<KeyboardKey, KeyRenderStyle> styleFn) {
        this.drawMouseDevice(guiGraphics, x, y, width, height, mouseKeys, styleFn, 1.0f);
    }

    public void drawMouseDevice(GuiGraphics guiGraphics, int x, int y, int width, int height, List<KeyboardKey> mouseKeys, Function<KeyboardKey, KeyRenderStyle> styleFn, float alpha) {
        SpriteTexture sprite = this.resolveMouseSprite(width, height, mouseKeys, styleFn);
        sprite.blit(guiGraphics, x, y, alpha);
    }

    void prewarmMouseDevice(int width, int height, List<KeyboardKey> mouseKeys, Function<KeyboardKey, KeyRenderStyle> styleFn) {
        this.resolveMouseSprite(width, height, mouseKeys, styleFn);
    }

    private SpriteTexture resolveMouseSprite(int xWidth, int yHeight, List<KeyboardKey> mouseKeys, Function<KeyboardKey, KeyRenderStyle> styleFn) {
        int bodyFill;
        int borderColor = KeyVisualStyle.keyboardBorder();
        int lmbFill = bodyFill = KeyVisualStyle.keyboardFill();
        int rmbFill = bodyFill;
        int mmbFill = bodyFill;
        int mb4Fill = bodyFill;
        int mb5Fill = bodyFill;
        int mbo = -100;
        for (KeyboardKey mk : mouseKeys) {
            KeyRenderStyle style = styleFn.apply(mk);
            int fill = style.fillColor();
            if (mk.glfwKey == mbo + 0) {
                lmbFill = fill;
                continue;
            }
            if (mk.glfwKey == mbo + 1) {
                rmbFill = fill;
                continue;
            }
            if (mk.glfwKey == mbo + 2) {
                mmbFill = fill;
                continue;
            }
            if (mk.glfwKey == mbo + 3) {
                mb4Fill = fill;
                continue;
            }
            if (mk.glfwKey != mbo + 4) continue;
            mb5Fill = fill;
        }
        MouseSpriteKey key = new MouseSpriteKey(xWidth, yHeight, borderColor, bodyFill, lmbFill, rmbFill, mmbFill, mb4Fill, mb5Fill);
        return this.mouseSprites.computeIfAbsent(key, this::buildMouseSprite);
    }

    private SpriteTexture buildMouseSprite(MouseSpriteKey key) {
        int w = key.width;
        int h = key.height;
        NativeImage image = new NativeImage(w, h, true);
        float scX = (float)w / 62.0f;
        float scY = (float)h / 82.0f;
        int divColor = OverlayRenderHelper.darken(key.bodyFill, 0.3f);
        float[] offsets = new float[]{0.25f, 0.75f};
        for (int py = 0; py < h; ++py) {
            for (int px = 0; px < w; ++px) {
                int aSum = 0;
                int rSum = 0;
                int gSum = 0;
                int bSum = 0;
                for (float oy : offsets) {
                    for (float ox : offsets) {
                        float ny = ((float)py + oy) / scY;
                        float nx = ((float)px + ox) / scX;
                        int c = this.mousePixelColor(nx, ny, key.borderColor, key.bodyFill, divColor, key.lmbFill, key.rmbFill, key.mmbFill, key.mb4Fill, key.mb5Fill);
                        aSum += c >> 24 & 0xFF;
                        rSum += c >> 16 & 0xFF;
                        gSum += c >> 8 & 0xFF;
                        bSum += c & 0xFF;
                    }
                }
                int a = aSum >> 2;
                int r = rSum >> 2;
                int g = gSum >> 2;
                int b = bSum >> 2;
                if (a <= 0) continue;
                int c = a << 24 | r << 16 | g << 8 | b;
                image.setPixelRGBA(px, py, this.argbToAbgr(c));
            }
        }
        return this.registerSprite("mouse", image, 0, 0);
    }

    private float[] mouseBodyBounds(float ny) {
        float cx = 30.5f;
        float fullHW = 20.0f;
        if (ny < 0.0f) {
            return null;
        }
        if (ny < 7.0f) {
            float t = ny / 7.0f;
            float smooth = (float)Math.sin((double)t * Math.PI / 2.0);
            float hw = 10.0f + (fullHW - 10.0f) * smooth;
            return new float[]{cx - hw, cx + hw};
        }
        if (ny < 62.0f) {
            return new float[]{cx - fullHW, cx + fullHW};
        }
        if (ny < 82.0f) {
            float t = (ny - 62.0f) / 20.0f;
            float hw = fullHW * (float)Math.sqrt(1.0 - (double)(t * t));
            if (hw < 0.5f) {
                return null;
            }
            return new float[]{cx - hw, cx + hw};
        }
        return null;
    }

    private int mousePixelColor(float nx, float ny, int borderColor, int bodyFill, int divColor, int lmbFill, int rmbFill, int mmbFill, int mb4Fill, int mb5Fill) {
        if (ny >= 32.0f && ny < 42.0f && nx >= 6.5f && nx < 10.5f) {
            if (ny < 33.0f) {
                if (nx < 8.0f) {
                    return 0;
                }
                if (nx < 8.5f) {
                    return borderColor;
                }
                return mb5Fill;
            }
            if (nx < 7.5f) {
                return borderColor;
            }
            return mb5Fill;
        }
        if (ny >= 43.0f && ny < 53.0f && nx >= 6.5f && nx < 10.5f) {
            if (ny > 52.0f) {
                if (nx < 8.0f) {
                    return 0;
                }
                if (nx < 8.5f) {
                    return borderColor;
                }
                return mb4Fill;
            }
            if (nx < 7.5f) {
                return borderColor;
            }
            return mb4Fill;
        }
        float[] bounds = this.mouseBodyBounds(ny);
        if (bounds == null) {
            return 0;
        }
        float bL = bounds[0];
        float bR = bounds[1];
        if (nx < bL - 0.5f || nx > bR + 0.5f) {
            return 0;
        }
        if (nx < bL + 0.5f || nx > bR - 0.5f) {
            return borderColor;
        }
        if (ny >= 0.5f && ny < 44.5f) {
            if (nx >= 28.0f && nx < 34.0f) {
                if (ny >= 17.0f && ny < 32.0f) {
                    float wL = 29.0f;
                    float wR = 33.0f;
                    if (ny < 18.0f || ny >= 31.0f) {
                        wL = 30.0f;
                        wR = 32.0f;
                    }
                    if (nx >= wL && nx < wR) {
                        return mmbFill;
                    }
                }
                return divColor;
            }
            if (nx < 28.0f) {
                return lmbFill;
            }
            return rmbFill;
        }
        float innerL = bL + 1.5f;
        float innerR = bR - 1.5f;
        if (nx < innerL || nx > innerR) {
            return OverlayRenderHelper.darken(bodyFill, 0.25f);
        }
        if (ny >= 58.0f) {
            float t = Math.min(1.0f, (ny - 58.0f) / 22.0f);
            float shade = 0.05f + 0.4f * t * t;
            return OverlayRenderHelper.darken(bodyFill, shade);
        }
        return bodyFill;
    }

    public void drawKey(GuiGraphics guiGraphics, KeyboardKey key, boolean hasBinding, boolean hiddenBinding, boolean hovered) {
        this.drawKey(guiGraphics, key, this.keyStyle(hasBinding, hiddenBinding, hovered), hiddenBinding || hasBinding);
    }

    public void drawKey(GuiGraphics guiGraphics, KeyboardKey key, KeyRenderStyle style, boolean showLabel) {
        this.drawKey(guiGraphics, key, style, showLabel, 1.0f);
    }

    public void drawKey(GuiGraphics guiGraphics, KeyboardKey key, KeyRenderStyle style, boolean showLabel, float alpha) {
        this.keySprite(key.width, key.height, key.shape, style).blit(guiGraphics, key.x, key.y, alpha);
        if (showLabel) {
            this.drawScaledCenteredLabel(guiGraphics, key.label, key.x, key.y, key.width, key.height, OverlayRenderHelper.withAlpha(style.textColor(), alpha));
        }
    }

    public void drawDynamicBox(GuiGraphics guiGraphics, int x, int y, BoxTextLayout layout, boolean hovered, float alpha, float textAlpha) {
        if (alpha <= 0.01f) {
            return;
        }
        int width = layout.dimensions.width;
        int height = layout.dimensions.height;
        int fillColor = hovered ? KeyVisualStyle.boxHoverFill() : KeyVisualStyle.boxFill();
        guiGraphics.pose().pushPose();
        if (hovered) {
            guiGraphics.pose().translate(0.0f, 0.0f, 40.0f);
        }
        guiGraphics.fill(x, y, x + width, y + height, OverlayRenderHelper.withAlpha(fillColor, alpha));
        this.panelSprite(width, height, hovered).blit(guiGraphics, x, y, alpha);
        if (!layout.rows.isEmpty() && textAlpha > 0.01f) {
            int textPad = 3 * this.pixelScale;
            for (BoxTextRow row : layout.rows) {
                if (row.kind == BoxTextRow.Kind.SEPARATOR) {
                    this.drawBoxSeparator(guiGraphics, x, y, width, row, textAlpha);
                    continue;
                }
                if (row.kind == BoxTextRow.Kind.RIGHT_TEXT) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate((float)(x + width - textPad), (float)(y + row.yOffset), 0.0f);
                    guiGraphics.pose().scale(row.scale, row.scale, 1.0f);
                    guiGraphics.drawString(this.font, row.text, -this.font.width(row.text), 0, OverlayRenderHelper.withAlpha(row.color, textAlpha), false);
                    guiGraphics.pose().popPose();
                    continue;
                }
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate((double)x + (double)width / 2.0, (double)(y + row.yOffset), 0.0);
                guiGraphics.pose().scale(row.scale, row.scale, 1.0f);
                guiGraphics.drawCenteredString(this.font, row.text, 0, 0, OverlayRenderHelper.withAlpha(row.color, textAlpha));
                guiGraphics.pose().popPose();
            }
        }
        guiGraphics.pose().popPose();
    }

    private void drawBoxSeparator(GuiGraphics guiGraphics, int x, int y, int width, BoxTextRow row, float alpha) {
        int availableWidth = Math.max(10 * this.pixelScale, width - 10 * this.pixelScale);
        int centerX = x + width / 2;
        int lineY = y + row.yOffset + Math.max(0, row.height - this.pixelScale) / 2;
        int halfWidth = availableWidth / 2;
        int centerColor = OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.2f);
        int edgeColor = OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.1f);
        float sepAlpha = alpha * 0.9f;
        int bands = Math.max(2, Math.min(8, halfWidth / (2 * this.pixelScale)));
        int leftEdge = centerX - halfWidth;
        for (int b = 0; b < bands; ++b) {
            int bandLeft = leftEdge + b * availableWidth / bands;
            int bandRight = leftEdge + (b + 1) * availableWidth / bands;
            if (bandLeft >= bandRight) continue;
            int bandMid = (bandLeft + bandRight) / 2;
            float distance = halfWidth <= 0 ? 1.0f : (float)Math.abs(bandMid - centerX) / (float)halfWidth;
            int blended = OverlayRenderHelper.mixColor(centerColor, edgeColor, distance);
            guiGraphics.fill(bandLeft, lineY, bandRight, lineY + this.pixelScale, OverlayRenderHelper.withAlpha(blended, sepAlpha));
        }
    }

    public void drawHudButton(GuiGraphics guiGraphics, int x, int y, int width, int height, String label, boolean hovered, boolean active) {
        this.drawHudButton(guiGraphics, x, y, width, height, label, hovered, active, 1.0f);
    }

    public void drawHudButton(GuiGraphics guiGraphics, int x, int y, int width, int height, String label, boolean hovered, boolean active, float alpha) {
        this.drawHudButton(guiGraphics, x, y, width, height, label, hovered, active, alpha, 0);
    }

    public void drawHudButton(GuiGraphics guiGraphics, int x, int y, int width, int height, String label, boolean hovered, boolean active, float alpha, int iconInset) {
        if (alpha <= 0.01f) {
            return;
        }
        KeySpriteVariant variant = hovered ? (active ? KeySpriteVariant.ASSIGNED_HOVER : KeySpriteVariant.UNUSED_HOVER) : (active ? KeySpriteVariant.ASSIGNED : KeySpriteVariant.UNUSED);
        this.keySprite(width, height, KeyboardKeyShape.rectangle(), this.keyStyle(variant)).blit(guiGraphics, x, y, alpha);
        String[] pattern = PixelArtIcons.patternFor(label, Math.min(width, height));
        if (pattern != null) {
            int inset = Math.max(0, iconInset);
            int innerWidth = Math.max(1, width - inset * 2);
            int innerHeight = Math.max(1, height - inset * 2);
            this.iconSprite(innerWidth, innerHeight, pattern, variant.textColor()).blit(guiGraphics, x + inset, y + inset, alpha);
        } else {
            int textColor = OverlayRenderHelper.withAlpha(variant.textColor(), alpha);
            this.drawScaledCenteredLabel(guiGraphics, label, x, y, width, height, textColor);
        }
    }

    public void drawLegendKey(GuiGraphics guiGraphics, int x, int y, int width, int height, String label, LegendKeyType type) {
        KeySpriteVariant variant = switch (type) {
            default -> throw new IncompatibleClassChangeError();
            case ASSIGNED -> KeySpriteVariant.ASSIGNED;
            case UNUSED -> KeySpriteVariant.UNUSED;
            case HIDDEN_BINDING -> KeySpriteVariant.HIDDEN;
        };
        this.drawLegendKey(guiGraphics, x, y, width, height, label, this.keyStyle(variant));
    }

    public void drawLegendKey(GuiGraphics guiGraphics, int x, int y, int width, int height, String label, KeyRenderStyle style) {
        this.drawLegendKey(guiGraphics, x, y, width, height, label, style, 1.0f);
    }

    public void drawLegendKey(GuiGraphics guiGraphics, int x, int y, int width, int height, String label, KeyRenderStyle style, float alpha) {
        if (alpha <= 0.01f) {
            return;
        }
        this.keySprite(width, height, KeyboardKeyShape.rectangle(), style).blit(guiGraphics, x, y, alpha);
        this.drawScaledCenteredLabel(guiGraphics, label, x, y, width, height, OverlayRenderHelper.withAlpha(style.textColor(), alpha));
    }

    public void drawIcon(GuiGraphics guiGraphics, int x, int y, int width, int height, String label, int color, float alpha) {
        this.drawIcon(guiGraphics, x, y, width, height, label, color, alpha, 0);
    }

    public void drawIcon(GuiGraphics guiGraphics, int x, int y, int width, int height, String label, int color, float alpha, int inset) {
        if (alpha <= 0.01f) {
            return;
        }
        String[] pattern = PixelArtIcons.patternFor(label, Math.min(width, height));
        if (pattern == null) {
            return;
        }
        int innerInset = Math.max(0, inset);
        int innerWidth = Math.max(1, width - innerInset * 2);
        int innerHeight = Math.max(1, height - innerInset * 2);
        this.iconSprite(innerWidth, innerHeight, pattern, color).blit(guiGraphics, x + innerInset, y + innerInset, alpha);
    }

    void prewarmKeySprite(int width, int height, KeySpriteVariant variant) {
        this.prewarmKeySprite(width, height, this.keyStyle(variant));
    }

    void prewarmKeySprite(int width, int height, KeyRenderStyle style) {
        this.keySprite(width, height, KeyboardKeyShape.rectangle(), style);
    }

    void prewarmPanelSprite(int width, int height, boolean hovered) {
        this.panelSprite(width, height, hovered);
    }

    void prewarmCenteredLabel(String label, int width, int height) {
        this.centeredLabelLayouts.computeIfAbsent(new CenteredLabelKey(label, width, height), this::buildCenteredLabelLayout);
    }

    public void beginPolyLineBatch(GuiGraphics guiGraphics) {
        guiGraphics.flush();
        this.polyBatchMatrix = guiGraphics.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        this.polyBatchBuilder = Tesselator.getInstance().getBuilder();
        this.polyBatchBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    }

    public void endPolyLineBatch() {
        if (this.polyBatchBuilder != null) {
            BufferUploader.drawWithShader((BufferBuilder.RenderedBuffer)this.polyBatchBuilder.end());
            RenderSystem.disableBlend();
            this.polyBatchBuilder = null;
            this.polyBatchMatrix = null;
        }
    }

    public void drawPolyLineProgress(GuiGraphics guiGraphics, int[] points, int color, float progress, int totalLength) {
        if (points.length < 4 || progress <= 0.0f) {
            return;
        }
        if (progress >= 1.0f) {
            this.drawPolyLine(guiGraphics, points, points.length, color);
            return;
        }
        if (totalLength <= 0) {
            return;
        }
        int target = Math.max(1, Math.round((float)totalLength * progress));
        int[] clipped = new int[points.length];
        int clippedLength = 2;
        clipped[0] = points[0];
        clipped[1] = points[1];
        int remaining = target;
        int i = 0;
        while (i + 3 < points.length) {
            int ax = points[i];
            int ay = points[i + 1];
            int bx = points[i + 2];
            int by = points[i + 3];
            int segment = Math.abs(bx - ax) + Math.abs(by - ay);
            if (segment > 0) {
                if (remaining >= segment) {
                    clipped[clippedLength++] = bx;
                    clipped[clippedLength++] = by;
                    if ((remaining -= segment) == 0) {
                        break;
                    }
                } else {
                    int px = ax;
                    int py = ay;
                    if (ax != bx) {
                        px = ax + (bx > ax ? remaining : -remaining);
                    } else {
                        py = ay + (by > ay ? remaining : -remaining);
                    }
                    clipped[clippedLength++] = px;
                    clipped[clippedLength++] = py;
                    break;
                }
            }
            i += 2;
        }
        if (clippedLength >= 4) {
            this.drawPolyLine(guiGraphics, clipped, clippedLength, color);
        }
    }

    public boolean isMouseInBox(int mouseX, int mouseY, BoxPosition boxPos) {
        return mouseX >= boxPos.boxX - this.pixelScale && mouseX < boxPos.boxX + boxPos.boxWidth + this.pixelScale && mouseY >= boxPos.boxY - this.pixelScale && mouseY < boxPos.boxY + boxPos.boxHeight + this.pixelScale;
    }

    @Override
    public void close() {
        this.releaseSprites(this.keySprites);
        this.releaseSprites(this.panelSprites);
        this.releaseSprites(this.housingSprites);
        this.releaseSprites(this.mouseSprites);
        this.releaseSprites(this.iconSprites);
        this.centeredLabelLayouts.clear();
    }

    private void releaseSprites(Map<?, SpriteTexture> cache) {
        for (SpriteTexture sprite : cache.values()) {
            this.textureManager.release(sprite.location);
        }
        cache.clear();
    }

    private void drawScaledCenteredLabel(GuiGraphics guiGraphics, String label, int x, int y, int width, int height, int textColor) {
        CenteredLabelLayout layout = this.centeredLabelLayouts.computeIfAbsent(new CenteredLabelKey(label, width, height), this::buildCenteredLabelLayout);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((double)x + (double)width / 2.0, (double)((float)y + layout.yOffset), 0.0);
        guiGraphics.pose().scale(layout.scale, layout.scale, 1.0f);
        guiGraphics.drawCenteredString(this.font, label, 0, 0, textColor);
        guiGraphics.pose().popPose();
    }

    private CenteredLabelLayout buildCenteredLabelLayout(CenteredLabelKey key) {
        int textWidth = this.font.width(key.label);
        int maxWidth = key.width - 4 * this.pixelScale;
        float scale = this.pixelScale;
        if (textWidth > 0 && (float)textWidth * scale > (float)maxWidth && maxWidth > 0) {
            scale = (float)maxWidth / (float)textWidth;
        }
        return new CenteredLabelLayout(scale, (float)key.height / 2.0f - 4.0f * (float)this.pixelScale);
    }

    public KeySpriteVariant keyVariant(boolean hasBinding, boolean hiddenBinding, boolean hovered) {
        if (hiddenBinding) {
            return hovered ? KeySpriteVariant.HIDDEN_HOVER : KeySpriteVariant.HIDDEN;
        }
        if (hasBinding) {
            return hovered ? KeySpriteVariant.ASSIGNED_HOVER : KeySpriteVariant.ASSIGNED;
        }
        return hovered ? KeySpriteVariant.UNUSED_HOVER : KeySpriteVariant.UNUSED;
    }

    public KeyRenderStyle keyStyle(boolean hasBinding, boolean hiddenBinding, boolean hovered) {
        return this.keyStyle(this.keyVariant(hasBinding, hiddenBinding, hovered));
    }

    public KeyRenderStyle keyStyle(KeySpriteVariant variant) {
        return KeyRenderStyle.standard(variant);
    }

    public KeyRenderStyle keyStyle(int fillColor, int textColor, boolean hovered) {
        return KeyRenderStyle.custom(fillColor, textColor, hovered);
    }

    private SpriteTexture keySprite(int width, int height, KeyboardKeyShape shape, KeyRenderStyle style) {
        return this.keySprites.computeIfAbsent(new KeySpriteKey(width, height, shape, style.fillColor(), style.topLight(), style.borderDark()), this::buildKeySprite);
    }

    private SpriteTexture panelSprite(int width, int height, boolean hovered) {
        return this.panelSprites.computeIfAbsent(new PanelSpriteKey(width, height, hovered), this::buildPanelSprite);
    }

    private SpriteTexture housingSprite(int width, int height) {
        return this.housingSprites.computeIfAbsent(new HousingSpriteKey(width, height), this::buildHousingSprite);
    }

    private SpriteTexture iconSprite(int width, int height, String[] pattern, int color) {
        return this.iconSprites.computeIfAbsent(new IconSpriteKey(width, height, pattern, color), this::buildIconSprite);
    }

    private SpriteTexture buildKeySprite(KeySpriteKey key) {
        int padding = this.pixelScale;
        int spriteWidth = key.width + padding * 2;
        int spriteHeight = key.height + padding * 2;
        NativeImage image = new NativeImage(spriteWidth, spriteHeight, true);
        int fillColor = key.fillColor;
        int borderColor = OverlayRenderHelper.darken(fillColor, key.borderDark);
        int bottomBorderColor = OverlayRenderHelper.darken(borderColor, 0.15f);
        int topColor = OverlayRenderHelper.lighten(fillColor, key.topLight * 0.5f);
        int wallColor = OverlayRenderHelper.darken(fillColor, 0.25f);
        if (key.shape.isRectangle()) {
            for (ShapeGeometry.FillOp op : ShapeGeometry.shadedKeyShape(key.width, key.height, this.pixelScale, this.pixelScale)) {
                this.fillImageRect(image, padding + op.x1, padding + op.y1, padding + op.x2, padding + op.y2, ShapeGeometry.fillColor(op.role, fillColor, topColor, wallColor, borderColor, bottomBorderColor));
            }
        } else {
            this.drawSectionedKeySprite(image, key, fillColor, topColor, wallColor, borderColor, bottomBorderColor);
        }
        return this.registerSprite("key", image, padding, padding);
    }

    private void drawSectionedKeySprite(NativeImage image, KeySpriteKey key, int fillColor, int topColor, int wallColor, int borderColor, int bottomBorderColor) {
        int padding = this.pixelScale;
        int borderReach = Math.max(1, this.pixelScale);
        int fillAbgr = this.argbToAbgr(fillColor);
        int topAbgr = this.argbToAbgr(topColor);
        int wallAbgr = this.argbToAbgr(wallColor);
        int borderAbgr = this.argbToAbgr(borderColor);
        int bottomBorderAbgr = this.argbToAbgr(bottomBorderColor);
        for (int py = 0; py < image.getHeight(); ++py) {
            int localY = py - padding;
            for (int px = 0; px < image.getWidth(); ++px) {
                int color;
                int localX = px - padding;
                if (this.containsSectionedKeyPixel(key, localX, localY)) {
                    color = this.sectionedInteriorAbgr(key, localX, localY, fillAbgr, topAbgr, wallAbgr);
                } else {
                    if (!this.isNearSectionedKey(key, localX, localY, borderReach)) continue;
                    color = this.isSectionedBottomBorderPixel(key, localX, localY, borderReach) ? bottomBorderAbgr : borderAbgr;
                }
                image.setPixelRGBA(px, py, color);
            }
        }
    }

    private int sectionedInteriorAbgr(KeySpriteKey key, int localX, int localY, int fillAbgr, int topAbgr, int wallAbgr) {
        int left = this.sectionedLeftAt(key, localY);
        int right = this.sectionedRightAt(key, localY);
        int sideThickness = Math.max(1, this.pixelScale);
        int bottomThickness = Math.max(2, this.pixelScale + 1);
        if (localX < left + sideThickness || localX >= right - sideThickness || localY >= key.height - bottomThickness) {
            return wallAbgr;
        }
        if (localY < this.pixelScale) {
            return topAbgr;
        }
        return fillAbgr;
    }

    private boolean isNearSectionedKey(KeySpriteKey key, int localX, int localY, int reach) {
        for (int dy = -reach; dy <= reach; ++dy) {
            for (int dx = -reach; dx <= reach; ++dx) {
                if (Math.max(Math.abs(dx), Math.abs(dy)) > reach || !this.containsSectionedKeyPixel(key, localX + dx, localY + dy)) continue;
                return true;
            }
        }
        return false;
    }

    private boolean isSectionedBottomBorderPixel(KeySpriteKey key, int localX, int localY, int reach) {
        if (localY >= key.height) {
            return true;
        }
        if (localY < key.height - reach) {
            return false;
        }
        for (int dy = 1; dy <= reach; ++dy) {
            if (!this.containsSectionedKeyPixel(key, localX, localY - dy)) continue;
            return true;
        }
        return false;
    }

    private boolean containsSectionedKeyPixel(KeySpriteKey key, int localX, int localY) {
        if (localY < 0 || localY >= key.height) {
            return false;
        }
        int left = this.sectionedLeftAt(key, localY);
        int right = this.sectionedRightAt(key, localY);
        return localX >= left && localX < right;
    }

    private int sectionedLeftAt(KeySpriteKey key, int localY) {
        KeyboardKeyShape shape = key.shape;
        int splitY = shape.effectiveSplitY(key.height);
        int left = localY < splitY ? shape.topInsetLeft : shape.bottomInsetLeft;
        int cornerTrim = Math.max(this.topCornerTrim(localY), this.bottomCornerTrim(key.height, localY));
        return left + cornerTrim;
    }

    private int sectionedRightAt(KeySpriteKey key, int localY) {
        KeyboardKeyShape shape = key.shape;
        int splitY = shape.effectiveSplitY(key.height);
        int right = key.width - (localY < splitY ? shape.topInsetRight : shape.bottomInsetRight);
        int cornerTrim = Math.max(this.topCornerTrim(localY), this.bottomCornerTrim(key.height, localY));
        return right - cornerTrim;
    }

    private int topCornerTrim(int localY) {
        return Math.max(0, this.pixelScale - localY);
    }

    private int bottomCornerTrim(int height, int localY) {
        return Math.max(0, this.pixelScale - (height - 1 - localY));
    }

    private SpriteTexture buildPanelSprite(PanelSpriteKey key) {
        int padding = this.pixelScale;
        int spriteWidth = key.width + padding * 2;
        int spriteHeight = key.height + padding * 2;
        NativeImage image = new NativeImage(spriteWidth, spriteHeight, true);
        int fillColor = key.hovered ? KeyVisualStyle.boxHoverFill() : KeyVisualStyle.boxFill();
        int borderColor = key.hovered ? KeyVisualStyle.boxHoverBorder() : KeyVisualStyle.boxBorder();
        int bottomBorderColor = OverlayRenderHelper.darken(borderColor, 0.1f);
        int topColor = OverlayRenderHelper.lighten(fillColor, 0.09f);
        int wallColor = OverlayRenderHelper.darken(fillColor, 0.14f);
        for (ShapeGeometry.FillOp op : ShapeGeometry.panelShape(key.width, key.height, this.pixelScale, this.pixelScale)) {
            int color = ShapeGeometry.fillColor(op.role, fillColor, topColor, wallColor, borderColor, bottomBorderColor);
            this.fillImageRect(image, padding + op.x1, padding + op.y1, padding + op.x2, padding + op.y2, color);
        }
        return this.registerSprite("box", image, padding, padding);
    }

    private SpriteTexture buildHousingSprite(HousingSpriteKey key) {
        NativeImage image = new NativeImage(key.width, key.height, true);
        int borderInset = Math.max(1, this.pixelScale);
        this.fillRoundedRect(image, 0, 0, key.width, key.height, this.pixelScale, KeyVisualStyle.keyboardBorder());
        this.fillRoundedRect(image, borderInset, borderInset, key.width - borderInset * 2, key.height - borderInset * 2, Math.max(0, this.pixelScale - borderInset), KeyVisualStyle.keyboardFill());
        return this.registerSprite("housing", image, 0, 0);
    }

    private SpriteTexture buildIconSprite(IconSpriteKey key) {
        NativeImage image = new NativeImage(key.width, key.height, true);
        String[] pattern = key.pattern;
        int GRID = pattern.length;
        int cell = Math.max(1, Math.min(key.width, key.height) / GRID);
        int iconW = cell * GRID;
        int iconH = cell * GRID;
        int startX = (key.width - iconW) / 2;
        int startY = (key.height - iconH) / 2;
        int abgr = this.argbToAbgr(key.color);
        for (int ry = 0; ry < GRID; ++ry) {
            String row = pattern[ry];
            for (int rx = 0; rx < GRID && rx < row.length(); ++rx) {
                if (row.charAt(rx) != '1') continue;
                int px = startX + rx * cell;
                int py = startY + ry * cell;
                for (int dy = 0; dy < cell; ++dy) {
                    for (int dx = 0; dx < cell; ++dx) {
                        int ix = px + dx;
                        int iy = py + dy;
                        if (ix < 0 || ix >= key.width || iy < 0 || iy >= key.height) continue;
                        image.setPixelRGBA(ix, iy, abgr);
                    }
                }
            }
        }
        return this.registerSprite("icon", image, 0, 0);
    }

    private SpriteTexture registerSprite(String kind, NativeImage image, int originX, int originY) {
        DynamicTexture texture = new DynamicTexture(image);
        texture.setFilter(false, false);
        texture.upload();
        ResourceLocation location = this.textureManager.register(this.texturePrefix + "/" + kind + "_" + this.nextTextureId++, texture);
        return new SpriteTexture(location, image.getWidth(), image.getHeight(), originX, originY);
    }

    private void fillImageRect(NativeImage image, int x1, int y1, int x2, int y2, int argb) {
        int clampedX1 = Math.max(0, x1);
        int clampedY1 = Math.max(0, y1);
        int clampedX2 = Math.min(image.getWidth(), x2);
        int clampedY2 = Math.min(image.getHeight(), y2);
        if (clampedX1 >= clampedX2 || clampedY1 >= clampedY2) {
            return;
        }
        int abgr = this.argbToAbgr(argb);
        for (int row = clampedY1; row < clampedY2; ++row) {
            for (int col = clampedX1; col < clampedX2; ++col) {
                image.setPixelRGBA(col, row, abgr);
            }
        }
    }

    private int argbToAbgr(int color) {
        int a = color >>> 24 & 0xFF;
        int r = color >>> 16 & 0xFF;
        int g = color >>> 8 & 0xFF;
        int b = color & 0xFF;
        return a << 24 | b << 16 | g << 8 | r;
    }

    private void drawPolyLine(GuiGraphics guiGraphics, int[] points, int pointCount, int color) {
        Matrix4f matrix;
        BufferBuilder bb;
        boolean batched;
        float a = (float)(color >> 24 & 0xFF) / 255.0f;
        float r = (float)(color >> 16 & 0xFF) / 255.0f;
        float g = (float)(color >> 8 & 0xFF) / 255.0f;
        float b = (float)(color & 0xFF) / 255.0f;
        boolean bl = batched = this.polyBatchBuilder != null;
        if (batched) {
            bb = this.polyBatchBuilder;
            matrix = this.polyBatchMatrix;
        } else {
            guiGraphics.flush();
            matrix = guiGraphics.pose().last().pose();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            bb = Tesselator.getInstance().getBuilder();
            bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        }
        int i = 0;
        while (i + 3 < pointCount) {
            boolean skipEnd;
            int ax = points[i];
            int ay = points[i + 1];
            int bx = points[i + 2];
            int by = points[i + 3];
            boolean skipStart = i > 0;
            boolean bl2 = skipEnd = i + 4 < pointCount;
            if (skipStart) {
                int prevX = points[i - 2];
                int prevY = points[i - 1];
                if (prevY == ay && prevY == points[i - 1] || prevX == ax && prevX == points[i - 2]) {
                    skipStart = false;
                }
            }
            if (skipEnd) {
                int nextX = points[i + 4];
                int nextY = points[i + 5];
                if (nextY == by && nextY == points[i + 3] || nextX == bx && nextX == points[i + 2]) {
                    skipEnd = false;
                }
            }
            int lo;
            int hi;
            if (ay == by) {
                lo = Math.min(ax, bx);
                hi = Math.max(ax, bx);
                if (skipStart) {
                    if (ax < bx) {
                        lo += this.pixelScale;
                    } else {
                        hi -= this.pixelScale;
                    }
                }
                if (skipEnd) {
                    if (ax < bx) {
                        hi -= this.pixelScale;
                    } else {
                        lo += this.pixelScale;
                    }
                }
                if (lo <= hi) {
                    KeyboardRenderer.emitQuad(bb, matrix, lo, ay, hi + this.pixelScale, ay + this.pixelScale, r, g, b, a);
                }
            } else if (ax == bx) {
                lo = Math.min(ay, by);
                hi = Math.max(ay, by);
                if (skipStart) {
                    if (ay < by) {
                        lo += this.pixelScale;
                    } else {
                        hi -= this.pixelScale;
                    }
                }
                if (skipEnd) {
                    if (ay < by) {
                        hi -= this.pixelScale;
                    } else {
                        lo += this.pixelScale;
                    }
                }
                if (lo <= hi) {
                    KeyboardRenderer.emitQuad(bb, matrix, ax, lo, ax + this.pixelScale, hi + this.pixelScale, r, g, b, a);
                }
            }
            i += 2;
        }
        i = 2;
        while (i + 2 < pointCount) {
            int dyOut;
            int dxOut;
            int dyIn;
            int px = points[i - 2];
            int py = points[i - 1];
            int cx = points[i];
            int cy = points[i + 1];
            int nx = points[i + 2];
            int ny = points[i + 3];
            int dxIn = Integer.signum(cx - px);
            int curveType = this.bendCurveType(dxIn, dyIn = Integer.signum(cy - py), dxOut = Integer.signum(nx - cx), dyOut = Integer.signum(ny - cy));
            if (curveType >= 0 && this.pixelScale > 1) {
                KeyboardRenderer.emitCornerCurve(bb, matrix, cx, cy, this.pixelScale, curveType, r, g, b, a);
            }
            i += 2;
        }
        if (!batched) {
            BufferUploader.drawWithShader((BufferBuilder.RenderedBuffer)bb.end());
            RenderSystem.disableBlend();
        }
    }

    private static void emitQuad(BufferBuilder bb, Matrix4f matrix, int x1, int y1, int x2, int y2, float r, float g, float b, float a) {
        bb.vertex(matrix, (float)x1, (float)y1, 0.0f).color(r, g, b, a).endVertex();
        bb.vertex(matrix, (float)x1, (float)y2, 0.0f).color(r, g, b, a).endVertex();
        bb.vertex(matrix, (float)x2, (float)y2, 0.0f).color(r, g, b, a).endVertex();
        bb.vertex(matrix, (float)x2, (float)y1, 0.0f).color(r, g, b, a).endVertex();
    }

    private static void emitCornerCurve(BufferBuilder bb, Matrix4f matrix, int gapX, int gapY, int scale, int type, float r, float g, float b, float a) {
        switch (type) {
            case 0: {
                for (int j = 1; j < scale; ++j) {
                    KeyboardRenderer.emitQuad(bb, matrix, gapX + scale - j, gapY + j, gapX + scale, gapY + j + 1, r, g, b, a);
                }
                break;
            }
            case 1: {
                for (int j = 1; j < scale; ++j) {
                    KeyboardRenderer.emitQuad(bb, matrix, gapX, gapY + j, gapX + j, gapY + j + 1, r, g, b, a);
                }
                break;
            }
            case 2: {
                for (int j = 1; j < scale; ++j) {
                    KeyboardRenderer.emitQuad(bb, matrix, gapX + scale - j, gapY + scale - 1 - j, gapX + scale, gapY + scale - j, r, g, b, a);
                }
                break;
            }
            case 3: {
                for (int j = 1; j < scale; ++j) {
                    KeyboardRenderer.emitQuad(bb, matrix, gapX, gapY + scale - 1 - j, gapX + j, gapY + scale - j, r, g, b, a);
                }
                break;
            }
        }
    }

    private void fillRoundedRect(NativeImage image, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int cappedRadius = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (cappedRadius <= 0) {
            this.fillImageRect(image, x, y, x + width, y + height, color);
            return;
        }
        this.fillImageRect(image, x + cappedRadius, y, x + width - cappedRadius, y + height, color);
        this.fillImageRect(image, x, y + cappedRadius, x + cappedRadius, y + height - cappedRadius, color);
        this.fillImageRect(image, x + width - cappedRadius, y + cappedRadius, x + width, y + height - cappedRadius, color);
        for (int row = 0; row < cappedRadius; ++row) {
            int inset = cappedRadius - row;
            this.fillImageRect(image, x + inset, y + row, x + width - inset, y + row + 1, color);
            this.fillImageRect(image, x + inset, y + height - row - 1, x + width - inset, y + height - row, color);
        }
    }

    private int bendCurveType(int dxIn, int dyIn, int dxOut, int dyOut) {
        if (dxIn > 0 && dyOut > 0 || dyIn < 0 && dxOut < 0) {
            return 1;
        }
        if (dxIn > 0 && dyOut < 0 || dyIn > 0 && dxOut < 0) {
            return 3;
        }
        if (dxIn < 0 && dyOut > 0 || dyIn < 0 && dxOut > 0) {
            return 0;
        }
        if (dxIn < 0 && dyOut < 0 || dyIn > 0 && dxOut > 0) {
            return 2;
        }
        return -1;
    }

    private static final class SpriteTexture {
        final ResourceLocation location;
        final int width;
        final int height;
        final int originX;
        final int originY;

        SpriteTexture(ResourceLocation location, int width, int height, int originX, int originY) {
            this.location = location;
            this.width = width;
            this.height = height;
            this.originX = originX;
            this.originY = originY;
        }

        void blit(GuiGraphics guiGraphics, int x, int y) {
            this.blit(guiGraphics, x, y, 1.0f);
        }

        void blit(GuiGraphics guiGraphics, int x, int y, float alpha) {
            if (alpha <= 0.01f) {
                return;
            }
            if (alpha < 0.999f) {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                guiGraphics.setColor(1.0f, 1.0f, 1.0f, alpha);
            }
            guiGraphics.blit(this.location, x - this.originX, y - this.originY, 0, 0.0f, 0.0f, this.width, this.height, this.width, this.height);
            if (alpha < 0.999f) {
                guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            }
        }
    }

    public static final class KeyRenderStyle {
        private final int fillColor;
        private final int textColor;
        private final float topLight;
        private final float borderDark;

        private KeyRenderStyle(int fillColor, int textColor, float topLight, float borderDark) {
            this.fillColor = fillColor;
            this.textColor = textColor;
            this.topLight = topLight;
            this.borderDark = borderDark;
        }

        static KeyRenderStyle standard(KeySpriteVariant variant) {
            return new KeyRenderStyle(variant.fillColor(), variant.textColor(), variant.topLight, variant.borderDark);
        }

        static KeyRenderStyle custom(int fillColor, int textColor, boolean hovered) {
            if (hovered) {
                return new KeyRenderStyle(OverlayRenderHelper.lighten(fillColor, 0.22f), textColor, KeySpriteVariant.ASSIGNED_HOVER.topLight, KeySpriteVariant.ASSIGNED_HOVER.borderDark);
            }
            return new KeyRenderStyle(fillColor, textColor, KeySpriteVariant.ASSIGNED.topLight, KeySpriteVariant.ASSIGNED.borderDark);
        }

        public int fillColor() {
            return this.fillColor;
        }

        public int textColor() {
            return this.textColor;
        }

        float topLight() {
            return this.topLight;
        }

        float borderDark() {
            return this.borderDark;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof KeyRenderStyle)) {
                return false;
            }
            KeyRenderStyle that = (KeyRenderStyle)other;
            return this.fillColor == that.fillColor && this.textColor == that.textColor && Float.floatToIntBits(this.topLight) == Float.floatToIntBits(that.topLight) && Float.floatToIntBits(this.borderDark) == Float.floatToIntBits(that.borderDark);
        }

        public int hashCode() {
            int result = this.fillColor;
            result = 31 * result + this.textColor;
            result = 31 * result + Float.floatToIntBits(this.topLight);
            result = 31 * result + Float.floatToIntBits(this.borderDark);
            return result;
        }
    }

    private static final class MouseSpriteKey {
        final int width;
        final int height;
        final int borderColor;
        final int bodyFill;
        final int lmbFill;
        final int rmbFill;
        final int mmbFill;
        final int mb4Fill;
        final int mb5Fill;

        MouseSpriteKey(int width, int height, int borderColor, int bodyFill, int lmbFill, int rmbFill, int mmbFill, int mb4Fill, int mb5Fill) {
            this.width = width;
            this.height = height;
            this.borderColor = borderColor;
            this.bodyFill = bodyFill;
            this.lmbFill = lmbFill;
            this.rmbFill = rmbFill;
            this.mmbFill = mmbFill;
            this.mb4Fill = mb4Fill;
            this.mb5Fill = mb5Fill;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MouseSpriteKey)) {
                return false;
            }
            MouseSpriteKey that = (MouseSpriteKey)other;
            return this.width == that.width && this.height == that.height && this.borderColor == that.borderColor && this.bodyFill == that.bodyFill && this.lmbFill == that.lmbFill && this.rmbFill == that.rmbFill && this.mmbFill == that.mmbFill && this.mb4Fill == that.mb4Fill && this.mb5Fill == that.mb5Fill;
        }

        public int hashCode() {
            int h = this.width;
            h = 31 * h + this.height;
            h = 31 * h + this.borderColor;
            h = 31 * h + this.bodyFill;
            h = 31 * h + this.lmbFill;
            h = 31 * h + this.rmbFill;
            h = 31 * h + this.mmbFill;
            h = 31 * h + this.mb4Fill;
            h = 31 * h + this.mb5Fill;
            return h;
        }
    }

    static enum KeySpriteVariant {
        ASSIGNED(0.15f, 0.56f),
        UNUSED(0.13f, 0.5f),
        HIDDEN(0.09f, 0.46f),
        ASSIGNED_HOVER(0.2f, 0.52f),
        UNUSED_HOVER(0.18f, 0.46f),
        HIDDEN_HOVER(0.14f, 0.42f);

        final float topLight;
        final float borderDark;

        private KeySpriteVariant(float topLight, float borderDark) {
            this.topLight = topLight;
            this.borderDark = borderDark;
        }

        int fillColor() {
            return switch (this) {
                default -> throw new IncompatibleClassChangeError();
                case ASSIGNED -> KeyVisualStyle.keyAssignedFill();
                case UNUSED -> KeyVisualStyle.keyUnusedFill();
                case HIDDEN -> KeyVisualStyle.keyHiddenFill();
                case ASSIGNED_HOVER -> OverlayRenderHelper.lighten(KeyVisualStyle.keyAssignedFill(), 0.22f);
                case UNUSED_HOVER -> OverlayRenderHelper.lighten(KeyVisualStyle.keyUnusedFill(), 0.22f);
                case HIDDEN_HOVER -> OverlayRenderHelper.lighten(KeyVisualStyle.keyHiddenFill(), 0.22f);
            };
        }

        int textColor() {
            return switch (this) {
                default -> throw new IncompatibleClassChangeError();
                case ASSIGNED, ASSIGNED_HOVER -> KeyVisualStyle.keyAssignedText();
                case UNUSED, UNUSED_HOVER -> KeyVisualStyle.keyUnusedText();
                case HIDDEN, HIDDEN_HOVER -> KeyVisualStyle.keyHiddenText();
            };
        }
    }

    static enum LegendKeyType {
        ASSIGNED,
        UNUSED,
        HIDDEN_BINDING;

    }

    private static final class CenteredLabelKey {
        final String label;
        final int width;
        final int height;

        CenteredLabelKey(String label, int width, int height) {
            this.label = label;
            this.width = width;
            this.height = height;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof CenteredLabelKey)) {
                return false;
            }
            CenteredLabelKey that = (CenteredLabelKey)other;
            return this.width == that.width && this.height == that.height && this.label.equals(that.label);
        }

        public int hashCode() {
            int result = this.label.hashCode();
            result = 31 * result + this.width;
            result = 31 * result + this.height;
            return result;
        }
    }

    private static final class CenteredLabelLayout {
        final float scale;
        final float yOffset;

        CenteredLabelLayout(float scale, float yOffset) {
            this.scale = scale;
            this.yOffset = yOffset;
        }
    }

    private static final class KeySpriteKey {
        final int width;
        final int height;
        final KeyboardKeyShape shape;
        final int fillColor;
        final float topLight;
        final float borderDark;

        KeySpriteKey(int width, int height, KeyboardKeyShape shape, int fillColor, float topLight, float borderDark) {
            this.width = width;
            this.height = height;
            this.shape = shape == null ? KeyboardKeyShape.rectangle() : shape;
            this.fillColor = fillColor;
            this.topLight = topLight;
            this.borderDark = borderDark;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof KeySpriteKey)) {
                return false;
            }
            KeySpriteKey that = (KeySpriteKey)other;
            return this.width == that.width && this.height == that.height && this.shape.equals(that.shape) && this.fillColor == that.fillColor && Float.floatToIntBits(this.topLight) == Float.floatToIntBits(that.topLight) && Float.floatToIntBits(this.borderDark) == Float.floatToIntBits(that.borderDark);
        }

        public int hashCode() {
            int result = this.width;
            result = 31 * result + this.height;
            result = 31 * result + this.shape.hashCode();
            result = 31 * result + this.fillColor;
            result = 31 * result + Float.floatToIntBits(this.topLight);
            result = 31 * result + Float.floatToIntBits(this.borderDark);
            return result;
        }
    }

    private static final class PanelSpriteKey {
        final int width;
        final int height;
        final boolean hovered;

        PanelSpriteKey(int width, int height, boolean hovered) {
            this.width = width;
            this.height = height;
            this.hovered = hovered;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PanelSpriteKey)) {
                return false;
            }
            PanelSpriteKey that = (PanelSpriteKey)other;
            return this.width == that.width && this.height == that.height && this.hovered == that.hovered;
        }

        public int hashCode() {
            int result = this.width;
            result = 31 * result + this.height;
            result = 31 * result + (this.hovered ? 1 : 0);
            return result;
        }
    }

    private static final class HousingSpriteKey {
        final int width;
        final int height;

        HousingSpriteKey(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof HousingSpriteKey)) {
                return false;
            }
            HousingSpriteKey that = (HousingSpriteKey)other;
            return this.width == that.width && this.height == that.height;
        }

        public int hashCode() {
            int result = this.width;
            result = 31 * result + this.height;
            return result;
        }
    }

    private static final class IconSpriteKey {
        final int width;
        final int height;
        final String[] pattern;
        final int color;

        IconSpriteKey(int width, int height, String[] pattern, int color) {
            this.width = width;
            this.height = height;
            this.pattern = pattern;
            this.color = color;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof IconSpriteKey)) {
                return false;
            }
            IconSpriteKey that = (IconSpriteKey)other;
            return this.width == that.width && this.height == that.height && this.pattern == that.pattern && this.color == that.color;
        }

        public int hashCode() {
            int result = this.width;
            result = 31 * result + this.height;
            result = 31 * result + System.identityHashCode(this.pattern);
            result = 31 * result + this.color;
            return result;
        }
    }
}

