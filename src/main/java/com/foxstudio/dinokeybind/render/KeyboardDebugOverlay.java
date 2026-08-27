/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.network.chat.Component
 */
package com.foxstudio.dinokeybind.render;

import com.foxstudio.dinokeybind.AtlasText;
import com.foxstudio.dinokeybind.KeyVisualStyle;
import com.foxstudio.dinokeybind.KeybindAtlasClientConfig;
import com.foxstudio.dinokeybind.layout.KeyboardLayouts;
import com.foxstudio.dinokeybind.render.HoverTooltipState;
import com.foxstudio.dinokeybind.render.KeyboardRenderer;
import com.foxstudio.dinokeybind.render.OverlayRenderHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

final class KeyboardDebugOverlay {
    private static final int DBG_H = 14;
    private static final int DBG_NAV_W = 14;
    private static final int DBG_Y = 6;
    private static final int COG_W = 18;
    private static final int COG_H = 18;
    private static final int SETTINGS_PANEL_W = 148;
    private static final int SETTINGS_PANEL_PAD = 4;
    private static final int SETTINGS_ROW_H = 12;
    private static final int SETTINGS_BTN_W = 38;
    private static final int SETTINGS_SEPARATOR_H = 7;
    private static final float SETTINGS_LABEL_SCALE = 0.8f;
    private static final int LAYOUT_MENU_W = 156;
    private static final int LAYOUT_MENU_PAD = 4;
    private static final int LAYOUT_MENU_ROW_GAP = 2;
    private static final int LOG_W = 42;
    private static final int LOG_H = 14;
    private static final int FOLDER_W = 42;
    private static final int FOLDER_H = 14;
    private static final int RESET_W = 46;
    private static final int RESET_H = 14;
    private static final int CLOSE_W = 18;
    private static final int CLOSE_H = 18;
    private static final int CLOSE_X = 6;
    private static final int CLOSE_Y = 6;
    private static final int INFO_W = 18;
    private static final int INFO_H = 18;
    private static final int INFO_X = 28;
    private static final int HUD_MARGIN = 6;
    private static final int HUD_GAP = 4;
    private static final int RESTORE_CW = 100;
    private static final int RESTORE_CH = 40;
    private final int screenWidth;
    private final int screenHeight;
    private final int pixelScale;
    private final HoverTooltipState tooltipState = new HoverTooltipState();

    public KeyboardDebugOverlay(int screenWidth, int screenHeight, int pixelScale) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.pixelScale = pixelScale;
    }

    private static List<SettingsRow> settingsRows(boolean debugExpanded) {
        ArrayList<SettingsRow> rows = new ArrayList<SettingsRow>();
        rows.add(SettingsRow.RESOLUTION);
        rows.add(SettingsRow.ANIMATIONS);
        rows.add(SettingsRow.BACKGROUND_BLUR);
        rows.add(SettingsRow.BLUR_STRENGTH);
        rows.add(SettingsRow.ALT_LINE_COLORS);
        rows.add(SettingsRow.CATEGORIES);
        rows.add(SettingsRow.PANEL_OPACITY);
        rows.add(SettingsRow.SEPARATOR);
        rows.add(SettingsRow.KEYBOARD_LAYOUT);
        rows.add(SettingsRow.FUNCTION_KEYS);
        rows.add(SettingsRow.FULL_KEYBOARD);
        rows.add(SettingsRow.SEPARATOR);
        rows.add(SettingsRow.DEBUG);
        return rows;
    }

    private int panelHeight(boolean debugExpanded) {
        List<SettingsRow> rows = KeyboardDebugOverlay.settingsRows(debugExpanded);
        int separators = 0;
        int items = 0;
        for (SettingsRow row : rows) {
            if (row.separator()) {
                ++separators;
                continue;
            }
            ++items;
        }
        return 8 + items * 12 + (items - 1) * 2 + separators * 7;
    }

    private int keyboardLayoutRowY(boolean debugExpanded) {
        int rowY = this.panelY() + 4;
        for (SettingsRow row : KeyboardDebugOverlay.settingsRows(debugExpanded)) {
            if (row.separator()) {
                rowY += 7;
                continue;
            }
            if (row == SettingsRow.KEYBOARD_LAYOUT) {
                return rowY;
            }
            rowY += 14;
        }
        return this.panelY() + 4;
    }

    private int layoutMenuHeight() {
        int count = KeyboardLayouts.MainLayoutPreset.selectableValues().size();
        return 8 + count * 12 + Math.max(0, count - 1) * 2;
    }

    private int[] layoutMenuBounds(boolean debugExpanded) {
        int menuH = this.layoutMenuHeight();
        int minY = 28;
        int maxY = Math.max(minY, this.screenHeight - menuH - 6);
        int menuY = Math.max(minY, Math.min(this.keyboardLayoutRowY(debugExpanded), maxY));
        int menuX = Math.max(6, this.panelX() - 156 - 4);
        return new int[]{menuX, menuY, 156, menuH};
    }

    private void drawSettingsSeparator(GuiGraphics guiGraphics, int panelX, int y, int panelWidth, int height) {
        int inset = 5 * this.pixelScale;
        int availableWidth = Math.max(10 * this.pixelScale, panelWidth - 2 * inset);
        int centerX = panelX + panelWidth / 2;
        int lineY = y + Math.max(0, height - this.pixelScale) / 2;
        int halfWidth = availableWidth / 2;
        int centerColor = OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.2f);
        int edgeColor = OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.1f);
        float sepAlpha = 0.9f;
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

    private int panelX() {
        return this.screenWidth - 148 - 6;
    }

    private int panelY() {
        return 28;
    }

    private int cogBtnX() {
        return this.screenWidth - 18 - 6;
    }

    private int sx(int x) {
        return OverlayRenderHelper.scaleX(x, this.screenWidth / 2, this.pixelScale);
    }

    private int sy(int y) {
        return OverlayRenderHelper.scaleY(y, this.screenHeight / 2, this.pixelScale);
    }

    private static String toggleLabel(boolean active) {
        return AtlasText.text(active ? "ui.common.on" : "ui.common.off", new Object[0]);
    }

    private static String actionTooltipId(Action action) {
        return "debug.action." + action.name();
    }

    private static Component actionTooltip(Action action) {
        return switch (action) {
            case CLOSE -> AtlasText.translatable("ui.tooltip.button.close", new Object[0]);
            case TOGGLE_CATEGORY_INFO -> AtlasText.translatable("ui.tooltip.button.category_info", new Object[0]);
            case TOGGLE_CATEGORIES -> AtlasText.translatable("ui.tooltip.setting.categories", new Object[0]);
            case TOGGLE_SETTINGS -> AtlasText.translatable("ui.tooltip.button.settings", new Object[0]);
            case RESTORE_DEFAULTS -> AtlasText.translatable("ui.tooltip.setting.reset_settings", new Object[0]);
            case DEBUG_PREV -> AtlasText.translatable("ui.tooltip.button.debug_prev", new Object[0]);
            case DEBUG_NEXT -> AtlasText.translatable("ui.tooltip.button.debug_next", new Object[0]);
            case DUMP_DEBUG_LOG -> AtlasText.translatable("ui.tooltip.button.dump_log", new Object[0]);
            case OPEN_DEBUG_FOLDER -> AtlasText.translatable("ui.tooltip.button.open_folder", new Object[0]);
            default -> Component.empty();
        };
    }

    private static String settingButtonLabel(SettingsRow row, int cornerStyle, KeyboardLayouts.MainLayoutPreset keyboardLayout, boolean animationsEnabled, boolean fKeysEnabled, boolean backgroundBlurEnabled, boolean categoriesEnabled, boolean layoutMenuOpen, boolean debugMode) {
        return switch (row) {
            case RESOLUTION -> {
                if (cornerStyle <= 0) {
                    yield "1x";
                }
                yield "2x";
            }
            case KEYBOARD_LAYOUT -> keyboardLayout.buttonLabel();
            case ANIMATIONS -> KeyboardDebugOverlay.toggleLabel(animationsEnabled);
            case FUNCTION_KEYS -> KeyboardDebugOverlay.toggleLabel(fKeysEnabled);
            case FULL_KEYBOARD -> KeyboardDebugOverlay.toggleLabel(KeybindAtlasClientConfig.allKeysEnabled());
            case BACKGROUND_BLUR -> KeyboardDebugOverlay.toggleLabel(backgroundBlurEnabled);
            case BLUR_STRENGTH -> String.valueOf(KeybindAtlasClientConfig.backgroundBlurStrength());
            case ALT_LINE_COLORS -> KeyboardDebugOverlay.toggleLabel(KeybindAtlasClientConfig.alternatingLineColorsEnabled());
            case CATEGORIES -> KeyboardDebugOverlay.toggleLabel(categoriesEnabled);
            case PANEL_OPACITY -> String.format(Locale.ROOT, "%.1f", Float.valueOf(KeybindAtlasClientConfig.panelOpacity()));
            case DEBUG -> KeyboardDebugOverlay.toggleLabel(debugMode);
            case LOG -> AtlasText.text("ui.button.log_short", new Object[0]);
            case DIR -> AtlasText.text("ui.button.dir_short", new Object[0]);
            case RESET_SETTINGS -> AtlasText.text("ui.button.reset_short", new Object[0]);
            default -> "";
        };
    }

    private static boolean settingButtonActive(SettingsRow row, int cornerStyle, boolean animationsEnabled, boolean fKeysEnabled, boolean backgroundBlurEnabled, boolean categoriesEnabled, boolean layoutMenuOpen, boolean debugMode) {
        return switch (row) {
            case RESOLUTION -> {
                if (cornerStyle > 0) {
                    yield true;
                }
                yield false;
            }
            case KEYBOARD_LAYOUT -> layoutMenuOpen;
            case ANIMATIONS -> animationsEnabled;
            case FUNCTION_KEYS -> fKeysEnabled;
            case FULL_KEYBOARD -> KeybindAtlasClientConfig.allKeysEnabled();
            case BACKGROUND_BLUR -> backgroundBlurEnabled;
            case ALT_LINE_COLORS -> KeybindAtlasClientConfig.alternatingLineColorsEnabled();
            case CATEGORIES -> categoriesEnabled;
            case DEBUG -> debugMode;
            default -> false;
        };
    }

    private static Action actionForRow(SettingsRow row) {
        return switch (row) {
            default -> throw new IncompatibleClassChangeError();
            case RESOLUTION -> Action.CYCLE_CORNERS;
            case KEYBOARD_LAYOUT -> Action.TOGGLE_KEYBOARD_LAYOUT_MENU;
            case ANIMATIONS -> Action.TOGGLE_ANIMATIONS;
            case FUNCTION_KEYS -> Action.TOGGLE_F_KEYS;
            case FULL_KEYBOARD -> Action.TOGGLE_ALL_KEYS;
            case BACKGROUND_BLUR -> Action.TOGGLE_BACKGROUND_BLUR;
            case BLUR_STRENGTH -> Action.CYCLE_BLUR_STRENGTH;
            case ALT_LINE_COLORS -> Action.TOGGLE_ALTERNATING_LINE_COLORS;
            case CATEGORIES -> Action.TOGGLE_CATEGORIES;
            case PANEL_OPACITY -> Action.CYCLE_PANEL_OPACITY;
            case DEBUG -> Action.TOGGLE_DEBUG;
            case LOG -> Action.DUMP_DEBUG_LOG;
            case DIR -> Action.OPEN_DEBUG_FOLDER;
            case RESET_SETTINGS -> Action.RESTORE_DEFAULTS;
            case SEPARATOR -> Action.NONE;
        };
    }

    private void drawLayoutMenu(GuiGraphics guiGraphics, KeyboardRenderer renderer, int mouseX, int mouseY, KeyboardLayouts.MainLayoutPreset keyboardLayout, boolean debugExpanded) {
        int[] bounds = this.layoutMenuBounds(debugExpanded);
        int menuX = bounds[0];
        int menuY = bounds[1];
        int menuW = bounds[2];
        int menuH = bounds[3];
        int scaledMenuX = this.sx(menuX);
        int scaledMenuY = this.sy(menuY);
        int scaledMenuW = menuW * this.pixelScale;
        int scaledMenuH = menuH * this.pixelScale;
        int smx = this.sx(mouseX);
        int smy = this.sy(mouseY);
        OverlayRenderHelper.blitBlurredBackground(guiGraphics, scaledMenuX, scaledMenuY, scaledMenuW, scaledMenuH, menuX, menuY, menuW, menuH);
        float panelAlpha = KeyVisualStyle.panelAlpha();
        OverlayRenderHelper.fillRoundedRect(guiGraphics, scaledMenuX, scaledMenuY, scaledMenuW, scaledMenuH, this.pixelScale, OverlayRenderHelper.withAlpha(OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.12f), panelAlpha));
        OverlayRenderHelper.drawRoundedRectOutline(guiGraphics, scaledMenuX, scaledMenuY, scaledMenuW, scaledMenuH, this.pixelScale, KeyVisualStyle.boxBorder(), this.pixelScale);
        int buttonX = menuX + 4;
        int buttonW = menuW - 8;
        int rowY = menuY + 4;
        KeyboardLayouts.MainLayoutPreset selectedLayout = keyboardLayout.selectableEquivalent();
        for (KeyboardLayouts.MainLayoutPreset preset : KeyboardLayouts.MainLayoutPreset.selectableValues()) {
            int scaledBtnX = this.sx(buttonX);
            int scaledBtnY = this.sy(rowY);
            int scaledBtnW = buttonW * this.pixelScale;
            int scaledBtnH = 12 * this.pixelScale;
            renderer.drawHudButton(guiGraphics, scaledBtnX, scaledBtnY, scaledBtnW, scaledBtnH, preset.displayName(), OverlayRenderHelper.isMouseOver(smx, smy, scaledBtnX, scaledBtnY, scaledBtnW, scaledBtnH, this.pixelScale), preset == selectedLayout);
            rowY += 14;
        }
    }

    public void render(GuiGraphics guiGraphics, KeyboardRenderer renderer, Font font, int mouseX, int mouseY, boolean debugMode, int cornerStyle, KeyboardLayouts.MainLayoutPreset keyboardLayout, boolean animationsEnabled, boolean categoriesEnabled, boolean showCategoryInfoButton, boolean categoryInfoVisible, float categoryModeButtonAlpha, boolean fKeysEnabled, boolean backgroundBlurEnabled, int debugIndex, int totalBoxes, boolean settingsOpen, boolean restorePending, boolean debugExpanded, boolean layoutMenuOpen, float panelProgress) {
        int groupLeft;
        int centerX = this.screenWidth / 2;
        int centerY = this.screenHeight / 2;
        boolean showNavigation = debugMode && totalBoxes > 0;
        OverlayRenderHelper.pushScaleTransform(guiGraphics, centerX, centerY, this.pixelScale);
        int smx = this.sx(mouseX);
        int smy = this.sy(mouseY);
        int scaledCloseX = this.sx(6);
        int scaledCloseY = this.sy(6);
        int scaledCloseW = 18 * this.pixelScale;
        int scaledCloseH = 18 * this.pixelScale;
        int groupRight = this.cogBtnX() - 4;
        int totalW = 174;
        int prevX = groupLeft = groupRight - totalW;
        int nextX = prevX + 14 + 4;
        int logX = nextX + 14 + 4;
        int folderX = logX + 42 + 4;
        int resetX = folderX + 42 + 4;
        int scaledPrevX = this.sx(prevX);
        int scaledNextX = this.sx(nextX);
        int scaledLogX = this.sx(logX);
        int scaledFolderX = this.sx(folderX);
        int scaledResetX = this.sx(resetX);
        int scaledNavY = this.sy(6);
        int scaledDbgH = 14 * this.pixelScale;
        int scaledNavW = 14 * this.pixelScale;
        String hoveredTooltipId = null;
        Component hoveredTooltip = null;
        boolean closeHovered = OverlayRenderHelper.isMouseOver(smx, smy, scaledCloseX, scaledCloseY, scaledCloseW, scaledCloseH, this.pixelScale);
        renderer.drawHudButton(guiGraphics, scaledCloseX, scaledCloseY, scaledCloseW, scaledCloseH, "X", closeHovered, false);
        if (closeHovered) {
            hoveredTooltipId = KeyboardDebugOverlay.actionTooltipId(Action.CLOSE);
            hoveredTooltip = KeyboardDebugOverlay.actionTooltip(Action.CLOSE);
        }
        if (showCategoryInfoButton || categoryModeButtonAlpha > 0.01f) {
            int scaledInfoX = this.sx(28);
            int scaledInfoY = this.sy(6);
            boolean infoHovered = OverlayRenderHelper.isMouseOver(smx, smy, scaledInfoX, scaledInfoY, 18 * this.pixelScale, 18 * this.pixelScale, this.pixelScale);
            renderer.drawHudButton(guiGraphics, scaledInfoX, scaledInfoY, 18 * this.pixelScale, 18 * this.pixelScale, "i", infoHovered, categoryInfoVisible, categoryModeButtonAlpha);
            if (showCategoryInfoButton && infoHovered) {
                hoveredTooltipId = KeyboardDebugOverlay.actionTooltipId(Action.TOGGLE_CATEGORY_INFO);
                hoveredTooltip = KeyboardDebugOverlay.actionTooltip(Action.TOGGLE_CATEGORY_INFO);
            }
        }
        int cogX = this.sx(this.cogBtnX());
        int cogY = this.sy(6);
        boolean cogHovered = OverlayRenderHelper.isMouseOver(smx, smy, cogX, cogY, 18 * this.pixelScale, 18 * this.pixelScale, this.pixelScale);
        renderer.drawHudButton(guiGraphics, cogX, cogY, 18 * this.pixelScale, 18 * this.pixelScale, "\u2699", cogHovered, false);
        if (cogHovered) {
            hoveredTooltipId = KeyboardDebugOverlay.actionTooltipId(Action.TOGGLE_SETTINGS);
            hoveredTooltip = KeyboardDebugOverlay.actionTooltip(Action.TOGGLE_SETTINGS);
        }
        if (panelProgress > 0.0f) {
            List<SettingsRow> rowsList = KeyboardDebugOverlay.settingsRows(debugExpanded);
            int panelW = 148;
            int fullPanelH = this.panelHeight(debugExpanded);
            int panelX = this.panelX();
            int panelY = this.panelY();
            int scaledPanelX = this.sx(panelX);
            int scaledPanelY = this.sy(panelY);
            int scaledPanelW = panelW * this.pixelScale;
            int scaledFullPanelH = fullPanelH * this.pixelScale;
            int unscaledClippedH = Math.round((float)fullPanelH * panelProgress);
            guiGraphics.enableScissor(panelX, panelY, panelX + panelW, panelY + unscaledClippedH);
            int cr = this.pixelScale;
            OverlayRenderHelper.blitBlurredBackground(guiGraphics, scaledPanelX, scaledPanelY, scaledPanelW, scaledFullPanelH, panelX, panelY, panelW, fullPanelH);
            float panelAlpha = KeyVisualStyle.panelAlpha();
            OverlayRenderHelper.fillRoundedRect(guiGraphics, scaledPanelX, scaledPanelY, scaledPanelW, scaledFullPanelH, cr, OverlayRenderHelper.withAlpha(OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.12f), panelAlpha));
            OverlayRenderHelper.drawRoundedRectOutline(guiGraphics, scaledPanelX, scaledPanelY, scaledPanelW, scaledFullPanelH, cr, KeyVisualStyle.boxBorder(), this.pixelScale);
            int textColor = KeyVisualStyle.boxText();
            int labelX = panelX + 4;
            int controlX = panelX + panelW - 38 - 4 - 4;
            int rowY = panelY + 4;
            int rowHitX = panelX + 4;
            int rowHitW = panelW - 8;
            for (SettingsRow row : rowsList) {
                if (row.separator()) {
                    this.drawSettingsSeparator(guiGraphics, scaledPanelX, this.sy(rowY), scaledPanelW, 7 * this.pixelScale);
                    rowY += 7;
                    continue;
                }
                boolean rowHovered = OverlayRenderHelper.isMouseOver(smx, smy, this.sx(rowHitX), this.sy(rowY), rowHitW * this.pixelScale, 12 * this.pixelScale, this.pixelScale);
                if (rowHovered) {
                    hoveredTooltipId = row.tooltipId();
                    hoveredTooltip = row.tooltip();
                }
                guiGraphics.pose().pushPose();
                int scaledLabelX = this.sx(labelX);
                int scaledRowY = this.sy(rowY);
                guiGraphics.pose().translate((float)scaledLabelX, (float)scaledRowY, 0.0f);
                guiGraphics.pose().scale((float)this.pixelScale * 0.8f, (float)this.pixelScale * 0.8f, 1.0f);
                guiGraphics.drawString(font, row.label(), 0, 0, textColor, false);
                guiGraphics.pose().popPose();
                String btnLabel = KeyboardDebugOverlay.settingButtonLabel(row, cornerStyle, keyboardLayout, animationsEnabled, fKeysEnabled, backgroundBlurEnabled, categoriesEnabled, layoutMenuOpen, debugMode);
                boolean active = KeyboardDebugOverlay.settingButtonActive(row, cornerStyle, animationsEnabled, fKeysEnabled, backgroundBlurEnabled, categoriesEnabled, layoutMenuOpen, debugMode);
                int scaledBtnX = this.sx(controlX);
                int scaledBtnY = this.sy(rowY);
                renderer.drawHudButton(guiGraphics, scaledBtnX, scaledBtnY, 38 * this.pixelScale, 12 * this.pixelScale, btnLabel, OverlayRenderHelper.isMouseOver(smx, smy, scaledBtnX, scaledBtnY, 38 * this.pixelScale, 12 * this.pixelScale, this.pixelScale), active);
                rowY += 14;
            }
            if (restorePending) {
                // empty if block
            }
            guiGraphics.disableScissor();
            if (layoutMenuOpen) {
                this.drawLayoutMenu(guiGraphics, renderer, mouseX, mouseY, keyboardLayout, debugExpanded);
            }
        }
        if (showNavigation) {
            boolean prevHovered = OverlayRenderHelper.isMouseOver(smx, smy, scaledPrevX, scaledNavY, scaledNavW, scaledDbgH, this.pixelScale);
            boolean nextHovered = OverlayRenderHelper.isMouseOver(smx, smy, scaledNextX, scaledNavY, scaledNavW, scaledDbgH, this.pixelScale);
            renderer.drawHudButton(guiGraphics, scaledPrevX, scaledNavY, scaledNavW, scaledDbgH, "<", prevHovered, false);
            renderer.drawHudButton(guiGraphics, scaledNextX, scaledNavY, scaledNavW, scaledDbgH, ">", nextHovered, false);
            if (prevHovered) {
                hoveredTooltipId = KeyboardDebugOverlay.actionTooltipId(Action.DEBUG_PREV);
                hoveredTooltip = KeyboardDebugOverlay.actionTooltip(Action.DEBUG_PREV);
            } else if (nextHovered) {
                hoveredTooltipId = KeyboardDebugOverlay.actionTooltipId(Action.DEBUG_NEXT);
                hoveredTooltip = KeyboardDebugOverlay.actionTooltip(Action.DEBUG_NEXT);
            }
            int shownCount = debugIndex >= 0 ? debugIndex + 1 : 0;
            String indexText = String.format("[%d/%d]", shownCount, totalBoxes);
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate((double)scaledPrevX - 30.0 * (double)this.pixelScale, (double)scaledNavY + 3.0 * (double)this.pixelScale, 0.0);
            guiGraphics.pose().scale((float)this.pixelScale, (float)this.pixelScale, 1.0f);
            guiGraphics.drawCenteredString(font, indexText, 0, 0, KeyVisualStyle.boxText());
            guiGraphics.pose().popPose();
        }
        if (debugMode) {
            boolean logHovered = OverlayRenderHelper.isMouseOver(smx, smy, scaledLogX, scaledNavY, 42 * this.pixelScale, 14 * this.pixelScale, this.pixelScale);
            boolean dirHovered = OverlayRenderHelper.isMouseOver(smx, smy, scaledFolderX, scaledNavY, 42 * this.pixelScale, 14 * this.pixelScale, this.pixelScale);
            boolean resetHovered = OverlayRenderHelper.isMouseOver(smx, smy, scaledResetX, scaledNavY, 46 * this.pixelScale, 14 * this.pixelScale, this.pixelScale);
            renderer.drawHudButton(guiGraphics, scaledLogX, scaledNavY, 42 * this.pixelScale, 14 * this.pixelScale, AtlasText.text("ui.button.log_short", new Object[0]), logHovered, false);
            renderer.drawHudButton(guiGraphics, scaledFolderX, scaledNavY, 42 * this.pixelScale, 14 * this.pixelScale, AtlasText.text("ui.button.dir_short", new Object[0]), dirHovered, false);
            renderer.drawHudButton(guiGraphics, scaledResetX, scaledNavY, 46 * this.pixelScale, 14 * this.pixelScale, AtlasText.text("ui.button.reset_short", new Object[0]), resetHovered, false);
            if (logHovered) {
                hoveredTooltipId = KeyboardDebugOverlay.actionTooltipId(Action.DUMP_DEBUG_LOG);
                hoveredTooltip = KeyboardDebugOverlay.actionTooltip(Action.DUMP_DEBUG_LOG);
            } else if (dirHovered) {
                hoveredTooltipId = KeyboardDebugOverlay.actionTooltipId(Action.OPEN_DEBUG_FOLDER);
                hoveredTooltip = KeyboardDebugOverlay.actionTooltip(Action.OPEN_DEBUG_FOLDER);
            } else if (resetHovered) {
                hoveredTooltipId = KeyboardDebugOverlay.actionTooltipId(Action.RESTORE_DEFAULTS);
                hoveredTooltip = KeyboardDebugOverlay.actionTooltip(Action.RESTORE_DEFAULTS);
            }
        }
        this.tooltipState.update(hoveredTooltipId, mouseX, mouseY);
        if (hoveredTooltipId != null && hoveredTooltip != null) {
            this.tooltipState.renderIfReady(guiGraphics, font, this.screenWidth, this.screenHeight, this.pixelScale, mouseX, mouseY, hoveredTooltipId, List.of(hoveredTooltip));
        }
        guiGraphics.pose().popPose();
    }

    public Interaction hitTest(int mouseX, int mouseY, boolean debugMode, boolean hasBoxes, boolean settingsOpen, boolean restorePending, boolean debugExpanded, boolean layoutMenuOpen, float panelProgress, boolean showCategoryInfoButton) {
        int smy;
        int smx = this.sx(mouseX);
        if (OverlayRenderHelper.isMouseOver(smx, smy = this.sy(mouseY), this.sx(6), this.sy(6), 18 * this.pixelScale, 18 * this.pixelScale, this.pixelScale)) {
            return Interaction.of(Action.CLOSE);
        }
        if (showCategoryInfoButton && OverlayRenderHelper.isMouseOver(smx, smy, this.sx(28), this.sy(6), 18 * this.pixelScale, 18 * this.pixelScale, this.pixelScale)) {
            return Interaction.of(Action.TOGGLE_CATEGORY_INFO);
        }
        if (OverlayRenderHelper.isMouseOver(smx, smy, this.sx(this.cogBtnX()), this.sy(6), 18 * this.pixelScale, 18 * this.pixelScale, this.pixelScale)) {
            return Interaction.of(Action.TOGGLE_SETTINGS);
        }
        if (settingsOpen && panelProgress >= 1.0f) {
            if (layoutMenuOpen) {
                int[] menuBounds = this.layoutMenuBounds(debugExpanded);
                int buttonX = menuBounds[0] + 4;
                int buttonW = menuBounds[2] - 8;
                int rowY = menuBounds[1] + 4;
                for (KeyboardLayouts.MainLayoutPreset mainLayoutPreset : KeyboardLayouts.MainLayoutPreset.selectableValues()) {
                    int scaledBtnH;
                    int scaledBtnW;
                    int scaledBtnY;
                    int scaledBtnX = this.sx(buttonX);
                    if (OverlayRenderHelper.isMouseOver(smx, smy, scaledBtnX, scaledBtnY = this.sy(rowY), scaledBtnW = buttonW * this.pixelScale, scaledBtnH = 12 * this.pixelScale, this.pixelScale)) {
                        return Interaction.selectLayout(mainLayoutPreset);
                    }
                    rowY += 14;
                }
            }
            List<SettingsRow> rowsList = KeyboardDebugOverlay.settingsRows(debugExpanded);
            int panelX = this.panelX();
            int panelY = this.panelY();
            int controlX = panelX + 148 - 38 - 4 - 4;
            int ry = panelY + 4;
            for (SettingsRow row : rowsList) {
                int scaledBtnH;
                int scaledBtnW;
                int scaledBtnY;
                if (row.separator()) {
                    ry += 7;
                    continue;
                }
                int scaledBtnX = this.sx(controlX);
                if (OverlayRenderHelper.isMouseOver(smx, smy, scaledBtnX, scaledBtnY = this.sy(ry), scaledBtnW = 38 * this.pixelScale, scaledBtnH = 12 * this.pixelScale, this.pixelScale)) {
                    return Interaction.of(KeyboardDebugOverlay.actionForRow(row));
                }
                ry += 14;
            }
            if (restorePending) {
                // empty if block
            }
        }
        if (debugMode) {
            int groupLeft;
            int groupRight = this.cogBtnX() - 4;
            int totalW = 174;
            int prevX = groupLeft = groupRight - totalW;
            int nextX = prevX + 14 + 4;
            int n = nextX + 14 + 4;
            int folderX = n + 42 + 4;
            int resetX = folderX + 42 + 4;
            int scaledNavY = this.sy(6);
            if (hasBoxes) {
                if (OverlayRenderHelper.isMouseOver(smx, smy, this.sx(prevX), scaledNavY, 14 * this.pixelScale, 14 * this.pixelScale, this.pixelScale)) {
                    return Interaction.of(Action.DEBUG_PREV);
                }
                if (OverlayRenderHelper.isMouseOver(smx, smy, this.sx(nextX), scaledNavY, 14 * this.pixelScale, 14 * this.pixelScale, this.pixelScale)) {
                    return Interaction.of(Action.DEBUG_NEXT);
                }
            }
            if (OverlayRenderHelper.isMouseOver(smx, smy, this.sx(n), scaledNavY, 42 * this.pixelScale, 14 * this.pixelScale, this.pixelScale)) {
                return Interaction.of(Action.DUMP_DEBUG_LOG);
            }
            if (OverlayRenderHelper.isMouseOver(smx, smy, this.sx(folderX), scaledNavY, 42 * this.pixelScale, 14 * this.pixelScale, this.pixelScale)) {
                return Interaction.of(Action.OPEN_DEBUG_FOLDER);
            }
            if (OverlayRenderHelper.isMouseOver(smx, smy, this.sx(resetX), scaledNavY, 46 * this.pixelScale, 14 * this.pixelScale, this.pixelScale)) {
                return Interaction.of(Action.RESTORE_DEFAULTS);
            }
        }
        return Interaction.NONE;
    }

    public boolean isPointOverPanel(int mouseX, int mouseY, boolean settingsOpen, boolean debugExpanded, boolean restorePending, boolean layoutMenuOpen) {
        int scaledMenuH;
        int scaledMenuW;
        int scaledMenuY;
        int[] menuBounds;
        int scaledMenuX;
        int scaledPanelH;
        int scaledPanelW;
        int scaledPanelY;
        if (!settingsOpen) {
            return false;
        }
        int smx = this.sx(mouseX);
        int smy = this.sy(mouseY);
        int panelW = 148;
        int fullPanelH = this.panelHeight(debugExpanded);
        int scaledPanelX = this.sx(this.panelX());
        if (OverlayRenderHelper.isMouseOver(smx, smy, scaledPanelX, scaledPanelY = this.sy(this.panelY()), scaledPanelW = panelW * this.pixelScale, scaledPanelH = fullPanelH * this.pixelScale, 0)) {
            return true;
        }
        if (layoutMenuOpen && OverlayRenderHelper.isMouseOver(smx, smy, scaledMenuX = this.sx((menuBounds = this.layoutMenuBounds(debugExpanded))[0]), scaledMenuY = this.sy(menuBounds[1]), scaledMenuW = menuBounds[2] * this.pixelScale, scaledMenuH = menuBounds[3] * this.pixelScale, 0)) {
            return true;
        }
        if (restorePending) {
            int scaledCy;
            int cx = this.panelX() + (panelW - 100) / 2;
            int cy = this.panelY() + (fullPanelH - 40) / 2;
            int scaledCx = this.sx(cx);
            if (OverlayRenderHelper.isMouseOver(smx, smy, scaledCx, scaledCy = this.sy(cy), 100 * this.pixelScale, 40 * this.pixelScale, 0)) {
                return true;
            }
        }
        return false;
    }

    public int[] panelScaledBounds(boolean settingsOpen, boolean debugExpanded) {
        if (!settingsOpen) {
            return null;
        }
        int fullPanelH = this.panelHeight(debugExpanded);
        return new int[]{this.sx(this.panelX()), this.sy(this.panelY()), 148 * this.pixelScale, fullPanelH * this.pixelScale};
    }

    private static enum SettingsRow {
        RESOLUTION("ui.debug.setting.resolution", "ui.tooltip.setting.resolution"),
        ANIMATIONS("ui.debug.setting.animations", "ui.tooltip.setting.animations"),
        BACKGROUND_BLUR("ui.debug.setting.background_blur", "ui.tooltip.setting.background_blur"),
        BLUR_STRENGTH("ui.debug.setting.blur_strength", "ui.tooltip.setting.blur_strength"),
        ALT_LINE_COLORS("ui.debug.setting.alt_line_colors", "ui.tooltip.setting.alt_line_colors"),
        CATEGORIES("ui.debug.setting.categories", "ui.tooltip.setting.categories"),
        PANEL_OPACITY("ui.debug.setting.panel_opacity", "ui.tooltip.setting.panel_opacity"),
        SEPARATOR(null, null),
        KEYBOARD_LAYOUT("ui.debug.setting.keyboard_layout", "ui.tooltip.setting.keyboard_layout"),
        FUNCTION_KEYS("ui.debug.setting.function_keys", "ui.tooltip.setting.function_keys"),
        FULL_KEYBOARD("ui.debug.setting.full_keyboard", "ui.tooltip.setting.full_keyboard"),
        DEBUG("ui.debug.setting.debug", "ui.tooltip.setting.debug"),
        LOG("ui.debug.setting.log", "ui.tooltip.setting.log"),
        DIR("ui.debug.setting.dir", "ui.tooltip.setting.dir"),
        RESET_SETTINGS("ui.debug.setting.reset_settings", "ui.tooltip.setting.reset_settings");

        private final String labelKey;
        private final String tooltipKey;

        private SettingsRow(String labelKey, String tooltipKey) {
            this.labelKey = labelKey;
            this.tooltipKey = tooltipKey;
        }

        boolean separator() {
            return this == SEPARATOR;
        }

        String label() {
            return this.labelKey == null ? "" : AtlasText.text(this.labelKey, new Object[0]);
        }

        Component tooltip() {
            return this.tooltipKey == null ? Component.empty() : AtlasText.translatable(this.tooltipKey, new Object[0]);
        }

        String tooltipId() {
            return "debug.setting." + this.name();
        }
    }

    static enum Action {
        NONE,
        CLOSE,
        TOGGLE_CATEGORY_INFO,
        TOGGLE_CATEGORIES,
        TOGGLE_DEBUG,
        TOGGLE_SETTINGS,
        TOGGLE_DEBUG_PANEL,
        RESTORE_DEFAULTS,
        CYCLE_CORNERS,
        TOGGLE_KEYBOARD_LAYOUT_MENU,
        SELECT_KEYBOARD_LAYOUT,
        TOGGLE_ANIMATIONS,
        TOGGLE_F_KEYS,
        TOGGLE_ALL_KEYS,
        TOGGLE_BACKGROUND_BLUR,
        TOGGLE_ALTERNATING_LINE_COLORS,
        CYCLE_BLUR_STRENGTH,
        CYCLE_PANEL_OPACITY,
        DUMP_DEBUG_LOG,
        OPEN_DEBUG_FOLDER,
        DEBUG_PREV,
        DEBUG_NEXT;

    }

    static final class Interaction {
        static final Interaction NONE = new Interaction(Action.NONE, null);
        final Action action;
        final KeyboardLayouts.MainLayoutPreset layoutPreset;

        private Interaction(Action action, KeyboardLayouts.MainLayoutPreset layoutPreset) {
            this.action = action;
            this.layoutPreset = layoutPreset;
        }

        static Interaction of(Action action) {
            return action == Action.NONE ? NONE : new Interaction(action, null);
        }

        static Interaction selectLayout(KeyboardLayouts.MainLayoutPreset layoutPreset) {
            return new Interaction(Action.SELECT_KEYBOARD_LAYOUT, layoutPreset);
        }
    }
}

