/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderTarget
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.BufferBuilder$RenderedBuffer
 *  com.mojang.blaze3d.vertex.BufferUploader
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.renderer.GameRenderer
 *  org.joml.Matrix4f
 */
package com.foxstudio.dinokeybind.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

public final class OverlayRenderHelper {
    private static RenderTarget activePanelBlur;
    private static int panelBlurScreenW;
    private static int panelBlurScreenH;

    private OverlayRenderHelper() {
    }

    public static void setPanelBlurTarget(RenderTarget target, int screenW, int screenH) {
        activePanelBlur = target;
        panelBlurScreenW = screenW;
        panelBlurScreenH = screenH;
    }

    public static void blitBlurredBackground(GuiGraphics guiGraphics, int x, int y, int w, int h) {
        OverlayRenderHelper.blitBlurredBackground(guiGraphics, x, y, w, h, x, y, w, h);
    }

    public static void blitBlurredBackground(GuiGraphics guiGraphics, int vx, int vy, int vw, int vh, int uvX, int uvY, int uvW, int uvH) {
        OverlayRenderHelper.blitBlurredBackground(guiGraphics, vx, vy, vw, vh, uvX, uvY, uvW, uvH, 1.0f);
    }

    public static void blitBlurredBackground(GuiGraphics guiGraphics, int vx, int vy, int vw, int vh, int uvX, int uvY, int uvW, int uvH, float alpha) {
        if (activePanelBlur == null || panelBlurScreenW <= 0 || panelBlurScreenH <= 0) {
            return;
        }
        float u0 = (float)uvX / (float)panelBlurScreenW;
        float u1 = (float)(uvX + uvW) / (float)panelBlurScreenW;
        float vTop = 1.0f - (float)uvY / (float)panelBlurScreenH;
        float vBot = 1.0f - (float)(uvY + uvH) / (float)panelBlurScreenH;
        guiGraphics.flush();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)alpha);
        RenderSystem.setShaderTexture((int)0, (int)activePanelBlur.getColorTextureId());
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        Matrix4f matrix = guiGraphics.pose().last().pose();
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bb.vertex(matrix, (float)vx, (float)vy, 0.0f).uv(u0, vTop).endVertex();
        bb.vertex(matrix, (float)vx, (float)(vy + vh), 0.0f).uv(u0, vBot).endVertex();
        bb.vertex(matrix, (float)(vx + vw), (float)(vy + vh), 0.0f).uv(u1, vBot).endVertex();
        bb.vertex(matrix, (float)(vx + vw), (float)vy, 0.0f).uv(u1, vTop).endVertex();
        BufferUploader.drawWithShader((BufferBuilder.RenderedBuffer)bb.end());
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        RenderSystem.enableDepthTest();
    }

    public static boolean isMouseOver(int mouseX, int mouseY, int x, int y, int width, int height, int pad) {
        return mouseX >= x - pad && mouseX < x + width + pad && mouseY >= y - pad && mouseY < y + height + pad;
    }

    public static void drawRectOutline(GuiGraphics guiGraphics, int x, int y, int width, int height, int color, int thickness) {
        int t = Math.max(1, thickness);
        guiGraphics.fill(x, y, x + width, y + t, color);
        guiGraphics.fill(x, y + height - t, x + width, y + height, color);
        guiGraphics.fill(x, y + t, x + t, y + height - t, color);
        guiGraphics.fill(x + width - t, y + t, x + width, y + height - t, color);
    }

    public static void fillRoundedRect(GuiGraphics guiGraphics, int x, int y, int w, int h, int r, int color) {
        if (r <= 0) {
            guiGraphics.fill(x, y, x + w, y + h, color);
            return;
        }
        int cr = Math.min(r, Math.min(w / 2, h / 2));
        guiGraphics.fill(x + cr, y, x + w - cr, y + h, color);
        guiGraphics.fill(x, y + cr, x + cr, y + h - cr, color);
        guiGraphics.fill(x + w - cr, y + cr, x + w, y + h - cr, color);
        for (int yi = 0; yi < cr; ++yi) {
            double dy = (double)(cr - yi) - 0.5;
            int xi = Math.max(0, (int)Math.ceil((double)cr - Math.sqrt(Math.max(0.0, (double)cr * (double)cr - dy * dy)) - 0.5));
            guiGraphics.fill(x + xi, y + yi, x + cr, y + yi + 1, color);
            guiGraphics.fill(x + w - cr, y + yi, x + w - xi, y + yi + 1, color);
            guiGraphics.fill(x + xi, y + h - 1 - yi, x + cr, y + h - yi, color);
            guiGraphics.fill(x + w - cr, y + h - 1 - yi, x + w - xi, y + h - yi, color);
        }
    }

    public static void drawRoundedRectOutline(GuiGraphics guiGraphics, int x, int y, int w, int h, int r, int color, int thickness) {
        int t = Math.max(1, thickness);
        int cr = Math.min(r, Math.min(w / 2, h / 2));
        if (cr <= 0) {
            OverlayRenderHelper.drawRectOutline(guiGraphics, x, y, w, h, color, t);
            return;
        }
        guiGraphics.fill(x + cr, y, x + w - cr, y + t, color);
        guiGraphics.fill(x + cr, y + h - t, x + w - cr, y + h, color);
        guiGraphics.fill(x, y + cr, x + t, y + h - cr, color);
        guiGraphics.fill(x + w - t, y + cr, x + w, y + h - cr, color);
        int prevXi = cr;
        for (int yi = 0; yi < cr; ++yi) {
            double dy = (double)(cr - yi) - 0.5;
            int xi = Math.max(0, (int)Math.ceil((double)cr - Math.sqrt(Math.max(0.0, (double)cr * (double)cr - dy * dy)) - 0.5));
            int spanEnd = Math.max(xi + t, prevXi);
            guiGraphics.fill(x + xi, y + yi, x + spanEnd, y + yi + 1, color);
            guiGraphics.fill(x + w - spanEnd, y + yi, x + w - xi, y + yi + 1, color);
            guiGraphics.fill(x + xi, y + h - 1 - yi, x + spanEnd, y + h - yi, color);
            guiGraphics.fill(x + w - spanEnd, y + h - 1 - yi, x + w - xi, y + h - yi, color);
            prevXi = xi;
        }
    }

    public static int withAlpha(int color, float alpha) {
        int a = Math.round((float)(color >>> 24 & 0xFF) * alpha);
        return color & 0xFFFFFF | a << 24;
    }

    public static int darken(int color, float amount) {
        int a = color >>> 24 & 0xFF;
        int r = color >>> 16 & 0xFF;
        int g = color >>> 8 & 0xFF;
        int b = color & 0xFF;
        r = Math.max(0, Math.round((float)r * (1.0f - amount)));
        g = Math.max(0, Math.round((float)g * (1.0f - amount)));
        b = Math.max(0, Math.round((float)b * (1.0f - amount)));
        return a << 24 | r << 16 | g << 8 | b;
    }

    public static int scaleX(int x, int centerX, int pixelScale) {
        return centerX + (x - centerX) * pixelScale;
    }

    public static int scaleY(int y, int centerY, int pixelScale) {
        return centerY + (y - centerY) * pixelScale;
    }

    public static void pushScaleTransform(GuiGraphics guiGraphics, int centerX, int centerY, int pixelScale) {
        guiGraphics.pose().pushPose();
        if (pixelScale > 1) {
            float inv = 1.0f / (float)pixelScale;
            guiGraphics.pose().translate((float)centerX, (float)centerY, 0.0f);
            guiGraphics.pose().scale(inv, inv, 1.0f);
            guiGraphics.pose().translate((float)(-centerX), (float)(-centerY), 0.0f);
        }
    }

    public static void drawPixelArtPattern(GuiGraphics guiGraphics, int x, int y, int width, int height, int color, String[] pattern) {
        int GRID = pattern.length;
        int cell = Math.max(1, Math.min(width, height) / GRID);
        int iconW = cell * GRID;
        int iconH = cell * GRID;
        int startX = x + (width - iconW) / 2;
        int startY = y + (height - iconH) / 2;
        for (int ry = 0; ry < GRID; ++ry) {
            String row = pattern[ry];
            for (int rx = 0; rx < GRID && rx < row.length(); ++rx) {
                if (row.charAt(rx) != '1') continue;
                int px = startX + rx * cell;
                int py = startY + ry * cell;
                guiGraphics.fill(px, py, px + cell, py + cell, color);
            }
        }
    }

    public static int polylineLength(int[] points) {
        int total = 0;
        int i = 0;
        while (i + 3 < points.length) {
            total += Math.abs(points[i + 2] - points[i]) + Math.abs(points[i + 3] - points[i + 1]);
            i += 2;
        }
        return total;
    }

    public static Map<Integer, Integer> buildCenterOutRowPriority(Collection<Integer> rowYs) {
        ArrayList<Integer> rows = new ArrayList<Integer>(rowYs);
        rows.sort(Integer::compareTo);
        LinkedHashMap<Integer, Integer> priority = new LinkedHashMap<Integer, Integer>();
        if (rows.isEmpty()) {
            return priority;
        }
        int centerIndex = rows.size() / 2;
        int rank = 0;
        priority.put((Integer)rows.get(centerIndex), rank++);
        for (int offset = 1; offset < rows.size(); ++offset) {
            int lower;
            int upper = centerIndex - offset;
            if (upper >= 0) {
                priority.put((Integer)rows.get(upper), rank++);
            }
            if ((lower = centerIndex + offset) >= rows.size()) continue;
            priority.put((Integer)rows.get(lower), rank++);
        }
        return priority;
    }

    public static int lighten(int color, float amount) {
        int a = color >>> 24 & 0xFF;
        int r = color >>> 16 & 0xFF;
        int g = color >>> 8 & 0xFF;
        int b = color & 0xFF;
        r = Math.min(255, Math.round((float)r + (float)(255 - r) * amount));
        g = Math.min(255, Math.round((float)g + (float)(255 - g) * amount));
        b = Math.min(255, Math.round((float)b + (float)(255 - b) * amount));
        return a << 24 | r << 16 | g << 8 | b;
    }

    public static int mixColor(int startColor, int endColor, float amount) {
        float clamped = Math.max(0.0f, Math.min(1.0f, amount));
        int sa = startColor >>> 24 & 0xFF;
        int sr = startColor >>> 16 & 0xFF;
        int sg = startColor >>> 8 & 0xFF;
        int sb = startColor & 0xFF;
        int ea = endColor >>> 24 & 0xFF;
        int er = endColor >>> 16 & 0xFF;
        int eg = endColor >>> 8 & 0xFF;
        int eb = endColor & 0xFF;
        int a = Math.round((float)sa + (float)(ea - sa) * clamped);
        int r = Math.round((float)sr + (float)(er - sr) * clamped);
        int g = Math.round((float)sg + (float)(eg - sg) * clamped);
        int b = Math.round((float)sb + (float)(eb - sb) * clamped);
        return a << 24 | r << 16 | g << 8 | b;
    }

    public static int opaque(int color) {
        return color & 0xFFFFFF | 0xFF000000;
    }
}

