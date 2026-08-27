/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderTarget
 *  com.mojang.blaze3d.pipeline.TextureTarget
 *  com.mojang.blaze3d.platform.InputConstants
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.logging.LogUtils
 *  net.minecraft.Util
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.renderer.PostChain
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.chat.Style
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.settings.KeyModifier
 *  org.lwjgl.opengl.GL30
 *  org.slf4j.Logger
 */
package com.foxstudio.dinokeybind.render;

import com.foxstudio.dinokeybind.AtlasText;
import com.foxstudio.dinokeybind.KeyCategory;
import com.foxstudio.dinokeybind.KeyVisualStyle;
import com.foxstudio.dinokeybind.KeybindAtlasClientConfig;
import com.foxstudio.dinokeybind.box.BoxDimensions;
import com.foxstudio.dinokeybind.box.BoxPosition;
import com.foxstudio.dinokeybind.box.BoxTextLayout;
import com.foxstudio.dinokeybind.box.BoxTextLayoutFactory;
import com.foxstudio.dinokeybind.box.BoxTextRow;
import com.foxstudio.dinokeybind.box.KeyboardBoxLayoutEngine;
import com.foxstudio.dinokeybind.connector.ConnectorGeometry;
import com.foxstudio.dinokeybind.connector.ConnectorRouteBuilder;
import com.foxstudio.dinokeybind.edit.CategoryNameDialog;
import com.foxstudio.dinokeybind.edit.ConfirmationDialog;
import com.foxstudio.dinokeybind.edit.EditModeOverlay;
import com.foxstudio.dinokeybind.edit.EditModeState;
import com.foxstudio.dinokeybind.edit.KeyBindingEditDialog;
import com.foxstudio.dinokeybind.edit.KeyCategoryPanel;
import com.foxstudio.dinokeybind.edit.UnassignedBindingsPanel;
import com.foxstudio.dinokeybind.layout.KeyAssignmentInfo;
import com.foxstudio.dinokeybind.layout.KeyboardBindingCache;
import com.foxstudio.dinokeybind.layout.KeyboardKey;
import com.foxstudio.dinokeybind.layout.KeyboardLayout;
import com.foxstudio.dinokeybind.layout.KeyboardLayouts;
import com.foxstudio.dinokeybind.render.HoverTooltipState;
import com.foxstudio.dinokeybind.render.KeyboardDebugOverlay;
import com.foxstudio.dinokeybind.render.KeyboardLegendOverlay;
import com.foxstudio.dinokeybind.render.KeyboardRenderer;
import com.foxstudio.dinokeybind.render.OverlayRenderHelper;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.settings.KeyModifier;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

@OnlyIn(value=Dist.CLIENT)
public class KeyboardScreen
extends Screen {
    private static final float STATIC_BOX_SETTLE_MS = 570.0f;
    private static final float HOVER_TRANSITION_BASE_MS = 105.0f;
    private static final float HOVER_TRANSITION_PER_PIXEL_MS = 0.9f;
    private static final float HOVER_TRANSITION_MAX_MS = 220.0f;
    private static final int BINDING_REFRESH_BATCH_SIZE = 24;
    private static final int HUD_MARGIN = 6;
    private static final int DEBUG_PANEL_PAD_X = 4;
    private static final int DEBUG_PANEL_PAD_Y = 4;
    private static final int DEBUG_PANEL_ROW_GAP = 2;
    private static final float DEBUG_PANEL_LABEL_SCALE = 0.8f;
    private static final float DEBUG_PATH_LABEL_SCALE = 0.55f;
    private static final DateTimeFormatter DEBUG_LOG_TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int DEBUG_OVERLAY_TEXT_COLOR = 12436428;
    private static final Component HIDDEN_KEYS_STATUS_MESSAGE = AtlasText.translatable("ui.status.category_mode_toggle", new Object[0]);
    private static final float CATEGORY_INFO_TEXT_SCALE = 0.75f;
    private static final String UNUSED_LEGEND_CATEGORY_ID = "__unused__";
    private static final float LEGEND_FILTER_FADE_ALPHA = 0.12f;
    private static final float LEGEND_FILTER_TRANSITION_MS = 140.0f;
    private final Screen parentScreen;
    private static final float TRANSITION_BOX_FADE_MS = 150.0f;
    private static final float TRANSITION_SLIDE_MS = 350.0f;
    private static final int RENDERER_PREWARM_BATCH_SIZE = 12;
    private static final int PREPARED_GEOMETRY_CACHE_SIZE = 24;
    private static final int PREPARED_GEOMETRY_REUSE_CACHE_SIZE = 48;
    private static final ExecutorService GEOMETRY_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "KeybindAtlas-Geometry");
        thread.setDaemon(true);
        return thread;
    });
    private static KeyboardRenderer sharedRenderer = null;
    private static PostChain sharedBlurEffect = null;
    private static int sharedBlurWidth = -1;
    private static int sharedBlurHeight = -1;
    private static final Map<PreparedGeometryKey, PreparedGeometry> sharedPreparedGeometryCache = new LinkedHashMap<PreparedGeometryKey, PreparedGeometry>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<PreparedGeometryKey, PreparedGeometry> eldest) {
            return this.size() > 24;
        }
    };
    private static final Map<PreparedGeometryKey, CompletableFuture<PreparedGeometry>> sharedPreparedGeometryFutures = new LinkedHashMap<PreparedGeometryKey, CompletableFuture<PreparedGeometry>>();
    private static final Map<PreparedGeometryReuseKey, PreparedGeometrySnapshot> sharedPreparedGeometryReuseCache = new LinkedHashMap<PreparedGeometryReuseKey, PreparedGeometrySnapshot>(32, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<PreparedGeometryReuseKey, PreparedGeometrySnapshot> eldest) {
            return this.size() > 48;
        }
    };
    private static final Set<PreparedGeometryKey> sharedRendererWarmKeys = new LinkedHashSet<PreparedGeometryKey>();
    private static final AtomicInteger geometryGeneration = new AtomicInteger();
    private final KeyboardBindingCache bindingCache = KeyboardBindingCache.shared();
    private List<KeyboardKey> allKeys = List.of();
    private boolean isDebugMode = false;
    private int debugIndex = -1;
    private int scaleIndex;
    private Map<KeyboardKey, BoxPosition> cachedBoxPositions = new LinkedHashMap<KeyboardKey, BoxPosition>();
    private List<ConnectorGeometry> cachedConnectorGeometry = List.of();
    private Map<KeyboardKey, BoxPosition> cachedAuxBoxPositions = new LinkedHashMap<KeyboardKey, BoxPosition>();
    private List<ConnectorGeometry> cachedAuxConnectorGeometry = List.of();
    private boolean auxBindingLayoutCached = false;
    private int keyboardMinX;
    private int keyboardMaxX;
    private int keyboardMinY;
    private int keyboardMaxY;
    private int keyboardHousingX;
    private int keyboardHousingY;
    private int keyboardHousingWidth;
    private int keyboardHousingHeight;
    private int hoveredKeyX = -1;
    private int hoveredKeyY = -1;
    private KeyboardKey hoveredBoxKey = null;
    private DynamicBoxEntry deferredHoveredEntry = null;
    private final Map<Integer, Long> boxAnimStart = new HashMap<Integer, Long>();
    private final Map<Integer, Float> hoverProgressByKey = new HashMap<Integer, Float>();
    private final Map<String, Float> legendFilterAlphaByCategory = new HashMap<String, Float>();
    private long lastHoverAnimationNanos = -1L;
    private long lastLegendFilterAnimationNanos = -1L;
    private KeyboardRenderer renderer;
    private BoxTextLayoutFactory cachedLayoutFactory;
    private KeyboardDebugOverlay cachedDebugOverlay;
    private KeyboardLegendOverlay cachedLegendOverlay;
    private StaticLayerPlan staticLayerPlan = StaticLayerPlan.empty();
    private List<Integer> staticSettledBoxKeys = List.of();
    private boolean settingsOpen = false;
    private boolean layoutMenuOpen = false;
    private boolean restorePending = false;
    private boolean settingsDebugExpanded = false;
    private boolean modFilterOpen = false;
    private List<String> modSources = List.of();
    private Map<String, Boolean> modEnabled = new LinkedHashMap<String, Boolean>();
    private int modPanelScroll = 0;
    private Map<String, Boolean> modExpanded = new LinkedHashMap<String, Boolean>();
    private Map<String, Float> modExpandProgress = new LinkedHashMap<String, Float>();
    private Map<String, Map<String, Boolean>> bindingEnabled = new LinkedHashMap<String, Map<String, Boolean>>();
    private Map<String, List<String>> bindingsByMod = new LinkedHashMap<String, List<String>>();
    private boolean assignmentFiltersActive = false;
    private final Map<FilteredLayoutKey, BoxTextLayout> filteredLayoutCache = new HashMap<FilteredLayoutKey, BoxTextLayout>();
    private final Map<Integer, Boolean> visibleAssignmentsByKey = new HashMap<Integer, Boolean>();
    private int mainVisibleBindingBoxCount = -1;
    private int auxVisibleBindingBoxCount = -1;
    private List<ConnectorGeometry> frameVisibleGeometry = List.of();
    private Set<Integer> cachedVisibleAnimationKeys = null;
    private boolean auxKeysActive = false;
    private KeyboardLayout auxLayout = null;
    private long auxActivatedNanos = -1L;
    private StaticLayerPlan auxStaticLayerPlan = StaticLayerPlan.empty();
    private List<Integer> auxStaticSettledBoxKeys = List.of();
    private boolean transitionActive = false;
    private long transitionStartNanos = -1L;
    private boolean transitionToAux = false;
    private float settingsPanelProgress = 0.0f;
    private float modFilterPanelProgress = 0.0f;
    private float categoryModeHudProgress = 0.0f;
    private long lastPanelAnimNanos = -1L;
    private static final float PANEL_ANIM_MS_PER_PX = 1.5f;
    private static final float SETTINGS_PANEL_H_EST = 176.0f;
    private static final float MOD_FILTER_PANEL_H_EST = 100.0f;
    private static final float UNASSIGNED_PANEL_H_EST = 118.0f;
    private static final float CATEGORY_PANEL_H_EST = 154.0f;
    private static final float CATEGORY_MODE_HUD_EST = 84.0f;
    private static final float EDIT_TOOLBAR_H_EST = 100.0f;
    private static final float MOD_EXPAND_H_EST = 60.0f;
    private final HoverTooltipState auxToggleTooltipState = new HoverTooltipState();
    private Component statusMessage = null;
    private long statusMessageExpiry = 0L;
    private long statusMessageStartMs = 0L;
    private boolean hiddenKeysModeActive = false;
    private boolean categoryInfoVisible = false;
    private String selectedCategoryId = "assigned";
    private String activeLegendHoverCategoryId = "";
    private boolean bindingCacheRefreshInProgress = false;
    private int bindingCacheRefreshProcessedMappings = 0;
    private int bindingCacheRefreshTotalMappings = 0;
    private boolean geometryRefreshInProgress = false;
    private long geometryRefreshStartMs = 0L;
    private boolean rendererPrewarmInProgress = false;
    private int rendererPrewarmCompletedSteps = 0;
    private int rendererPrewarmTotalSteps = 0;
    private boolean bindingLayoutDirty = true;
    private int appliedBindingCacheSignature = Integer.MIN_VALUE;
    private PreparedGeometryKey activePreparedGeometryKey = null;
    private RendererPrewarmState rendererPrewarmState = null;
    private int prefetchFilterIndex = 0;
    private int prefetchFilterStateHash = Integer.MIN_VALUE;
    private final EditModeState editModeState = new EditModeState();
    private EditModeOverlay cachedEditModeOverlay;
    private KeyCategoryPanel categoryPanel;
    private CategoryNameDialog categoryNameDialog;
    private KeyBindingEditDialog editDialog;
    private UnassignedBindingsPanel unassignedPanel;
    private Map<String, List<EditModeState.UnassignedEntry>> unassignedByMod = new LinkedHashMap<String, List<EditModeState.UnassignedEntry>>();
    private int editPenHoveredIndex = -1;
    private String editDialogTranslationKey = null;
    private ConfirmationDialog confirmDialog;
    private PendingConfirmAction pendingConfirmAction = PendingConfirmAction.NONE;
    private String pendingDeleteCategoryId = "";
    private PostChain blurEffect;
    private TextureTarget panelBlurTarget;
    private PostChain panelBlurChain;
    private int profileFrameCount = 0;
    private long profileAccumBlur = 0L;
    private long profileAccumBase = 0L;
    private long profileAccumConnectors = 0L;
    private long profileAccumCaptureBlur = 0L;
    private long profileAccumBoxes = 0L;
    private long profileAccumDynamic = 0L;
    private long profileAccumOverlays = 0L;
    private long profileAccumTotal = 0L;
    private long profileAccumDebugOverlay = 0L;
    private long profileAccumLegend = 0L;
    private long profileAccumEditOverlay = 0L;
    private long profileAccumSuperRender = 0L;
    private long profileAccumStatusMsg = 0L;

    public KeyboardScreen() {
        this(null);
    }

    public KeyboardScreen(Screen parentScreen) {
        super((Component)AtlasText.translatable("ui.screen.title", new Object[0]));
        this.parentScreen = parentScreen;
        this.scaleIndex = this.defaultCornerStyle();
    }

    private int pixelScale() {
        return this.scaleIndex + 1;
    }

    private int defaultCornerStyle() {
        return Math.max(0, KeybindAtlasClientConfig.defaultPixelScale() - 1);
    }

    private KeyboardLayouts.MainLayoutPreset keyboardLayoutPreset() {
        return KeybindAtlasClientConfig.keyboardLayout();
    }

    private void applyKeyboardLayoutPreset(KeyboardLayouts.MainLayoutPreset preset) {
        KeyboardLayouts.MainLayoutPreset nextLayout;
        KeyboardLayouts.MainLayoutPreset mainLayoutPreset = nextLayout = preset == null ? KeyboardLayouts.MainLayoutPreset.US_QWERTY : preset.selectableEquivalent();
        if (this.keyboardLayoutPreset() == nextLayout) {
            return;
        }
        KeybindAtlasClientConfig.setKeyboardLayout(nextLayout);
        this.markBindingLayoutDirty();
        this.disposeRenderer();
        this.init();
        this.showStatusMessage((Component)AtlasText.translatable("ui.status.layout_changed", nextLayout.displayName()));
    }

    private KeyboardLayout buildMainLayout() {
        return KeyboardLayouts.buildCenteredMainLayout(this.width, this.height, this.pixelScale(), this.fKeysEnabled(), this.keyboardLayoutPreset());
    }

    private boolean animationsEnabled() {
        return KeybindAtlasClientConfig.animationsEnabled();
    }

    private boolean fKeysEnabled() {
        return KeybindAtlasClientConfig.fKeysEnabled();
    }

    private boolean hiddenBindingsEnabled() {
        return KeybindAtlasClientConfig.hiddenBindingsEnabled();
    }

    private boolean categoriesEnabled() {
        return KeybindAtlasClientConfig.categoriesEnabled();
    }

    private String normalizeSelectedCategoryId(String categoryId) {
        if (categoryId == null || categoryId.isBlank() || "assigned".equals(categoryId)) {
            return "assigned";
        }
        if ("hidden".equals(categoryId)) {
            return "hidden";
        }
        if (!this.categoriesEnabled()) {
            return "assigned";
        }
        KeyCategory customCategory = KeybindAtlasClientConfig.findCustomCategory(categoryId);
        return customCategory != null ? customCategory.id() : "assigned";
    }

    private void selectCategory(String categoryId) {
        this.selectedCategoryId = this.normalizeSelectedCategoryId(categoryId);
    }

    private KeyCategory selectedCategory() {
        this.selectedCategoryId = this.normalizeSelectedCategoryId(this.selectedCategoryId);
        if ("hidden".equals(this.selectedCategoryId)) {
            return KeyCategory.hiddenCategory();
        }
        if ("assigned".equals(this.selectedCategoryId)) {
            return KeyCategory.assignedCategory();
        }
        KeyCategory customCategory = KeybindAtlasClientConfig.findCustomCategory(this.selectedCategoryId);
        return customCategory != null ? customCategory : KeyCategory.assignedCategory();
    }

    private List<KeyCategory> categoryPanelEntries() {
        if (!this.categoriesEnabled()) {
            return List.of(KeyCategory.assignedCategory(), KeyCategory.hiddenCategory());
        }
        return KeybindAtlasClientConfig.availableCategories();
    }

    private Map<Integer, String> usedCategoryColorOwners() {
        return this.usedCategoryColorOwners("");
    }

    private Map<Integer, String> usedCategoryColorOwners(String excludedCategoryId) {
        LinkedHashMap<Integer, String> owners = new LinkedHashMap<Integer, String>();
        for (KeyCategory category : KeybindAtlasClientConfig.customCategories()) {
            if (category.id().equals(excludedCategoryId)) continue;
            owners.put(category.fillColor(), category.name());
        }
        return owners;
    }

    private Map<Integer, String> categoryDialogUsedColorOwners() {
        if (this.categoryNameDialog == null) {
            return this.usedCategoryColorOwners();
        }
        return this.usedCategoryColorOwners(this.categoryNameDialog.editingCategoryId());
    }

    private int nextAvailableCategoryColor() {
        for (KeyCategory.PresetColor presetColor : KeybindAtlasClientConfig.presetCategoryColors()) {
            if (KeybindAtlasClientConfig.findCategoryUsingFillColor(presetColor.fillColor()) != null) continue;
            return presetColor.fillColor();
        }
        List<KeyCategory.PresetColor> presetColors = KeybindAtlasClientConfig.presetCategoryColors();
        return presetColors.isEmpty() ? KeyVisualStyle.keyAssignedFill() : presetColors.get(0).fillColor();
    }

    private void closeCategoryMode() {
        this.setHiddenKeysModeActive(false);
        if (this.categoryPanel != null) {
            this.categoryPanel.setExpanded(false);
        }
    }

    private void collapseOtherMenusForCategoryMode() {
        this.settingsOpen = false;
        this.layoutMenuOpen = false;
        this.restorePending = false;
        this.modFilterOpen = false;
        if (this.unassignedPanel != null) {
            this.unassignedPanel.setExpanded(false);
        }
    }

    private void showStatusMessage(Component message) {
        this.statusMessage = message;
        this.statusMessageExpiry = Util.getMillis() + 3000L;
        this.statusMessageStartMs = Util.getMillis();
    }

    private boolean isBindingHidden(KeyboardKey key) {
        return this.bindingCache.hasBinding(key.glfwKey) && KeybindAtlasClientConfig.isHiddenBindingForKey(key.label, key.glfwKey);
    }

    private KeyCategory keyCategoryForKey(KeyboardKey key) {
        if (!this.bindingCache.hasBinding(key.glfwKey)) {
            return KeyCategory.assignedCategory();
        }
        if (this.isBindingHidden(key)) {
            return KeyCategory.hiddenCategory();
        }
        if (!this.categoriesEnabled()) {
            return KeyCategory.assignedCategory();
        }
        KeyCategory customCategory = KeybindAtlasClientConfig.findCustomCategory(KeybindAtlasClientConfig.customCategoryIdForKey(key.label, key.glfwKey));
        return customCategory != null ? customCategory : KeyCategory.assignedCategory();
    }

    private KeyboardRenderer.KeyRenderStyle keyRenderStyle(KeyboardKey key, boolean hovered) {
        boolean hasBinding = this.bindingCache.hasBinding(key.glfwKey);
        if (!hasBinding) {
            return KeyboardRenderer.KeyRenderStyle.standard(hovered ? KeyboardRenderer.KeySpriteVariant.UNUSED_HOVER : KeyboardRenderer.KeySpriteVariant.UNUSED);
        }
        KeyCategory category = this.keyCategoryForKey(key);
        if (category.isHiddenCategory()) {
            return KeyboardRenderer.KeyRenderStyle.standard(hovered ? KeyboardRenderer.KeySpriteVariant.HIDDEN_HOVER : KeyboardRenderer.KeySpriteVariant.HIDDEN);
        }
        if (category.isAssignedCategory()) {
            return KeyboardRenderer.KeyRenderStyle.standard(hovered ? KeyboardRenderer.KeySpriteVariant.ASSIGNED_HOVER : KeyboardRenderer.KeySpriteVariant.ASSIGNED);
        }
        return KeyboardRenderer.KeyRenderStyle.custom(category.fillColor(), KeyVisualStyle.keyAssignedText(), hovered);
    }

    private String legendCategoryIdForKey(KeyboardKey key) {
        if (!this.bindingCache.hasBinding(key.glfwKey)) {
            return UNUSED_LEGEND_CATEGORY_ID;
        }
        return this.keyCategoryForKey(key).id();
    }

    private float legendAlphaForKey(KeyboardKey key) {
        return this.legendAlphaForCategoryId(this.legendCategoryIdForKey(key));
    }

    private float legendAlphaForCategoryId(String categoryId) {
        return this.legendFilterAlphaByCategory.getOrDefault(categoryId, Float.valueOf(this.targetLegendAlpha(categoryId))).floatValue();
    }

    private float targetLegendAlpha(String categoryId) {
        if (this.activeLegendHoverCategoryId == null || this.activeLegendHoverCategoryId.isBlank()) {
            return 1.0f;
        }
        return this.activeLegendHoverCategoryId.equals(categoryId) ? 1.0f : 0.12f;
    }

    private void updateLegendFilterAnimations(long now, List<KeyboardLegendOverlay.LegendEntry> legendEntries) {
        if (legendEntries.isEmpty()) {
            this.legendFilterAlphaByCategory.clear();
            this.lastLegendFilterAnimationNanos = -1L;
            return;
        }
        LinkedHashSet<String> visibleCategoryIds = new LinkedHashSet<String>();
        for (KeyboardLegendOverlay.LegendEntry entry : legendEntries) {
            visibleCategoryIds.add(entry.categoryId());
        }
        this.legendFilterAlphaByCategory.keySet().removeIf(categoryId -> !visibleCategoryIds.contains(categoryId));
        if (!this.animationsEnabled()) {
            this.applyInstantLegendFilterState(visibleCategoryIds);
            this.lastLegendFilterAnimationNanos = now;
            return;
        }
        float deltaMs = this.lastLegendFilterAnimationNanos < 0L ? 140.0f : (float)(now - this.lastLegendFilterAnimationNanos) / 1000000.0f;
        this.lastLegendFilterAnimationNanos = now;
        float step = Math.min(1.0f, deltaMs / 140.0f);
        for (String categoryId2 : visibleCategoryIds) {
            float current = this.legendFilterAlphaByCategory.getOrDefault(categoryId2, Float.valueOf(1.0f)).floatValue();
            float target = this.targetLegendAlpha(categoryId2);
            this.legendFilterAlphaByCategory.put(categoryId2, Float.valueOf(this.moveTowards(current, target, step)));
        }
    }

    private void applyInstantLegendFilterState(Set<String> visibleCategoryIds) {
        this.legendFilterAlphaByCategory.clear();
        for (String categoryId : visibleCategoryIds) {
            this.legendFilterAlphaByCategory.put(categoryId, Float.valueOf(this.targetLegendAlpha(categoryId)));
        }
    }

    private int blendColor(int baseColor, int overlayColor, float amount) {
        float clamped = Math.max(0.0f, Math.min(1.0f, amount));
        int baseA = baseColor >>> 24 & 0xFF;
        int baseR = baseColor >>> 16 & 0xFF;
        int baseG = baseColor >>> 8 & 0xFF;
        int baseB = baseColor & 0xFF;
        int overlayA = overlayColor >>> 24 & 0xFF;
        int overlayR = overlayColor >>> 16 & 0xFF;
        int overlayG = overlayColor >>> 8 & 0xFF;
        int overlayB = overlayColor & 0xFF;
        int outA = Math.round((float)baseA + (float)(overlayA - baseA) * clamped);
        int outR = Math.round((float)baseR + (float)(overlayR - baseR) * clamped);
        int outG = Math.round((float)baseG + (float)(overlayG - baseG) * clamped);
        int outB = Math.round((float)baseB + (float)(overlayB - baseB) * clamped);
        return outA << 24 | outR << 16 | outG << 8 | outB;
    }

    private KeyboardRenderer.KeyRenderStyle fadedMouseStyle(KeyboardRenderer.KeyRenderStyle style, float alpha) {
        if (alpha >= 0.99f) {
            return style;
        }
        return this.renderer.keyStyle(this.blendColor(KeyVisualStyle.keyboardFill(), style.fillColor(), alpha), style.textColor(), false);
    }

    private List<KeyboardLegendOverlay.LegendEntry> buildLegendEntries() {
        LinkedHashMap<String, Integer> categoryUsage = new LinkedHashMap<String, Integer>();
        int unusedCount = 0;
        for (KeyboardKey keyboardKey : this.allKeys) {
            if (!this.bindingCache.hasBinding(keyboardKey.glfwKey)) {
                ++unusedCount;
                continue;
            }
            KeyCategory category = this.keyCategoryForKey(keyboardKey);
            categoryUsage.merge(category.id(), 1, Integer::sum);
        }
        boolean showAssignedNoCategoryLabel = false;
        for (KeyCategory category : this.categoryPanelEntries()) {
            if (category.isAssignedCategory() || category.isHiddenCategory() || categoryUsage.getOrDefault(category.id(), 0) <= 0) continue;
            showAssignedNoCategoryLabel = true;
            break;
        }
        ArrayList<KeyboardLegendOverlay.LegendEntry> arrayList = new ArrayList<KeyboardLegendOverlay.LegendEntry>();
        for (KeyCategory category : this.categoryPanelEntries()) {
            if (categoryUsage.getOrDefault(category.id(), 0) <= 0) continue;
            if (category.isAssignedCategory()) {
                arrayList.add(KeyboardLegendOverlay.LegendEntry.standard(category.id(), (String)(showAssignedNoCategoryLabel ? category.name() + " (no category)" : category.name()), KeyboardRenderer.KeySpriteVariant.ASSIGNED));
                continue;
            }
            if (category.isHiddenCategory()) {
                arrayList.add(KeyboardLegendOverlay.LegendEntry.standard(category.id(), category.name(), KeyboardRenderer.KeySpriteVariant.HIDDEN));
                continue;
            }
            arrayList.add(KeyboardLegendOverlay.LegendEntry.custom(category.id(), category.name(), category.fillColor(), KeyVisualStyle.keyAssignedText()));
        }
        if (unusedCount > 0) {
            arrayList.add(KeyboardLegendOverlay.LegendEntry.standard(UNUSED_LEGEND_CATEGORY_ID, AtlasText.text("ui.legend.unused", new Object[0]), KeyboardRenderer.KeySpriteVariant.UNUSED));
        }
        return arrayList;
    }

    private void applySelectedCategoryToKey(KeyboardKey key) {
        boolean clearSelectedCategory;
        if (key == null || !this.bindingCache.hasBinding(key.glfwKey)) {
            return;
        }
        KeyCategory previousCategory = this.keyCategoryForKey(key);
        KeyCategory category = this.selectedCategory();
        boolean bl = clearSelectedCategory = previousCategory != null && previousCategory.id().equals(category.id()) && !category.isAssignedCategory();
        if (clearSelectedCategory) {
            KeybindAtlasClientConfig.setHiddenBindingForKey(key.label, key.glfwKey, false);
            KeybindAtlasClientConfig.clearCustomCategoryForKey(key.label, key.glfwKey);
        } else if (category.isHiddenCategory()) {
            if (!this.hiddenBindingsEnabled()) {
                KeybindAtlasClientConfig.setHiddenBindingsEnabled(true);
            }
            KeybindAtlasClientConfig.setHiddenBindingForKey(key.label, key.glfwKey, true);
            KeybindAtlasClientConfig.clearCustomCategoryForKey(key.label, key.glfwKey);
        } else if (category.isAssignedCategory()) {
            KeybindAtlasClientConfig.setHiddenBindingForKey(key.label, key.glfwKey, false);
            KeybindAtlasClientConfig.clearCustomCategoryForKey(key.label, key.glfwKey);
        } else {
            KeybindAtlasClientConfig.setHiddenBindingForKey(key.label, key.glfwKey, false);
            KeybindAtlasClientConfig.setCustomCategoryForKey(category.id(), key.label, key.glfwKey);
        }
        this.refreshAfterCategoryAssignmentChange(previousCategory, this.keyCategoryForKey(key));
    }

    private void refreshAfterCategoryAssignmentChange(KeyCategory previousCategory, KeyCategory nextCategory) {
        boolean layoutChanged;
        boolean bl = layoutChanged = previousCategory != null && previousCategory.isHiddenCategory() || nextCategory != null && nextCategory.isHiddenCategory();
        if (layoutChanged) {
            this.markBindingLayoutDirty();
            return;
        }
        this.markStaticLayerDirty();
    }

    private void refreshAfterCategoryMetadataChange() {
        this.markStaticLayerDirty();
    }

    private void toggleCategoriesEnabled() {
        boolean next = !this.categoriesEnabled();
        KeybindAtlasClientConfig.setCategoriesEnabled(next);
        this.selectCategory(this.selectedCategoryId);
        this.activeLegendHoverCategoryId = "";
        this.legendFilterAlphaByCategory.clear();
        this.lastLegendFilterAnimationNanos = -1L;
        this.markStaticLayerDirty();
    }

    private void handleCategoryPanelAction(KeyCategoryPanel.PanelAction action) {
        switch (action.type) {
            case TOGGLE: {
                if (this.categoryPanel == null) break;
                if (!this.categoryPanel.isExpanded()) {
                    this.collapseOtherMenusForCategoryMode();
                }
                this.categoryPanel.toggle();
                break;
            }
            case SELECT_CATEGORY: {
                this.selectCategory(action.categoryId);
                if (this.categoryPanel == null) break;
                this.categoryPanel.setExpanded(false);
                break;
            }
            case CREATE_CATEGORY: {
                if (this.categoryNameDialog == null) break;
                this.categoryNameDialog.open(this.nextAvailableCategoryColor());
                break;
            }
            case EDIT_CATEGORY: {
                KeyCategory category;
                if (this.categoryNameDialog == null || (category = KeybindAtlasClientConfig.findCustomCategory(action.categoryId)) == null) break;
                this.categoryNameDialog.openForEdit(category);
                break;
            }
            case DELETE_CATEGORY: {
                KeyCategory category = KeybindAtlasClientConfig.findCustomCategory(action.categoryId);
                if (category == null || this.confirmDialog == null) break;
                this.pendingDeleteCategoryId = category.id();
                this.pendingConfirmAction = PendingConfirmAction.DELETE_CATEGORY;
                this.confirmDialog.open(AtlasText.text("ui.confirm.delete_category", category.name()));
                break;
            }
        }
    }

    private void handleCategoryNameDialogResult(CategoryNameDialog.Result result) {
        if (result == CategoryNameDialog.Result.CANCEL) {
            if (this.categoryNameDialog != null) {
                this.categoryNameDialog.close();
            }
            return;
        }
        if (result == CategoryNameDialog.Result.CREATE && this.categoryNameDialog != null) {
            KeyCategory category;
            boolean editingCategory = this.categoryNameDialog.isEditingCategory();
            KeyCategory keyCategory = category = editingCategory ? KeybindAtlasClientConfig.updateCustomCategory(this.categoryNameDialog.editingCategoryId(), this.categoryNameDialog.enteredName(), this.categoryNameDialog.selectedFillColor()) : KeybindAtlasClientConfig.createCustomCategory(this.categoryNameDialog.enteredName(), this.categoryNameDialog.selectedFillColor());
            if (category != null) {
                this.selectCategory(category.id());
                this.showStatusMessage((Component)AtlasText.translatable(editingCategory ? "ui.status.category_updated" : "ui.status.category_created", category.name()));
                this.refreshAfterCategoryMetadataChange();
            }
            this.categoryNameDialog.close();
        }
    }

    protected void init() {
        this.applyLayout(this.buildMainLayout());
        this.cachedLayoutFactory = new BoxTextLayoutFactory(this.font, this.pixelScale());
        this.cachedDebugOverlay = new KeyboardDebugOverlay(this.width, this.height, this.pixelScale());
        this.cachedLegendOverlay = new KeyboardLegendOverlay(this.width, this.height, this.pixelScale());
        this.cachedEditModeOverlay = new EditModeOverlay(this.width, this.height, this.pixelScale());
        this.categoryPanel = new KeyCategoryPanel(this.width, this.height, this.pixelScale());
        this.categoryNameDialog = new CategoryNameDialog(this.width, this.height, this.pixelScale());
        this.editDialog = new KeyBindingEditDialog(this.width, this.height, this.pixelScale());
        this.unassignedPanel = new UnassignedBindingsPanel(this.width, this.height, this.pixelScale());
        this.confirmDialog = new ConfirmationDialog(this.width, this.height, this.pixelScale());
        this.selectedCategoryId = this.normalizeSelectedCategoryId(this.selectedCategoryId);
        this.layoutMenuOpen = false;
        this.pendingConfirmAction = PendingConfirmAction.NONE;
        this.auxLayout = null;
        this.auxStaticLayerPlan = StaticLayerPlan.empty();
        this.auxStaticSettledBoxKeys = List.of();
        this.transitionActive = false;
        this.markBindingLayoutDirty();
        this.blurEffect = sharedBlurEffect;
    }

    private void loadBlurEffect() {
        if (!KeybindAtlasClientConfig.backgroundBlurEnabled()) {
            KeyboardScreen.disposeSharedBlurEffect();
            this.blurEffect = null;
            return;
        }
        try {
            Minecraft mc = Minecraft.getInstance();
            int fbW = mc.getWindow().getWidth();
            int fbH = mc.getWindow().getHeight();
            if (sharedBlurEffect == null) {
                sharedBlurEffect = new PostChain(mc.getTextureManager(), mc.getResourceManager(), mc.getMainRenderTarget(), new ResourceLocation("minecraft", "shaders/post/blur.json"));
            }
            if (sharedBlurWidth != fbW || sharedBlurHeight != fbH) {
                sharedBlurEffect.resize(fbW, fbH);
                sharedBlurWidth = fbW;
                sharedBlurHeight = fbH;
            }
            this.blurEffect = sharedBlurEffect;
        } catch (Exception e) {
            KeyboardScreen.disposeSharedBlurEffect();
            this.blurEffect = null;
        }
    }

    private static void disposeSharedBlurEffect() {
        if (sharedBlurEffect != null) {
            sharedBlurEffect.close();
            sharedBlurEffect = null;
        }
        sharedBlurWidth = -1;
        sharedBlurHeight = -1;
    }

    private void ensurePanelBlurResources() {
        if (this.panelBlurTarget != null && this.panelBlurChain != null) {
            return;
        }
        try {
            Minecraft mc = Minecraft.getInstance();
            int fbW = mc.getWindow().getWidth();
            int fbH = mc.getWindow().getHeight();
            this.panelBlurTarget = new TextureTarget(fbW, fbH, true, Minecraft.ON_OSX);
            this.panelBlurChain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), (RenderTarget)this.panelBlurTarget, new ResourceLocation("minecraft", "shaders/post/blur.json"));
            this.panelBlurChain.resize(fbW, fbH);
        } catch (Exception e) {
            this.disposePanelBlurResources();
        }
    }

    private void disposePanelBlurResources() {
        if (this.panelBlurChain != null) {
            this.panelBlurChain.close();
            this.panelBlurChain = null;
        }
        if (this.panelBlurTarget != null) {
            this.panelBlurTarget.destroyBuffers();
            this.panelBlurTarget = null;
        }
    }

    private boolean shouldCapturePanelBlur() {
        if (!this.isDebugMode) {
            return true;
        }
        if (this.confirmDialog != null && this.confirmDialog.isVisible() || this.categoryNameDialog != null && this.categoryNameDialog.isVisible() || this.editDialog != null && this.editDialog.isVisible() || this.statusMessage != null || this.settingsOpen || this.modFilterOpen || this.hiddenKeysModeActive) {
            return true;
        }
        if (this.cachedEditModeOverlay != null && this.cachedEditModeOverlay.toolbarProgress() > 0.01f) {
            return true;
        }
        return this.unassignedPanel != null && this.unassignedPanel.panelProgress() > 0.01f;
    }

    private void markBindingLayoutDirty() {
        this.bindingLayoutDirty = true;
        this.appliedBindingCacheSignature = Integer.MIN_VALUE;
        this.bindingCache.clearLayoutCache();
        KeyboardScreen.cancelStalePreparedGeometryFutures();
        this.clearAuxBindingLayoutCache();
        this.clearDerivedLayoutCaches();
        this.hoveredBoxKey = null;
        this.debugIndex = -1;
        this.boxAnimStart.clear();
        this.hoverProgressByKey.clear();
        this.lastHoverAnimationNanos = -1L;
        this.bindingCacheRefreshInProgress = false;
        this.bindingCacheRefreshProcessedMappings = 0;
        this.bindingCacheRefreshTotalMappings = 0;
        this.geometryRefreshInProgress = false;
        this.geometryRefreshStartMs = 0L;
        this.rendererPrewarmInProgress = false;
        this.rendererPrewarmCompletedSteps = 0;
        this.rendererPrewarmTotalSteps = 0;
        this.activePreparedGeometryKey = null;
        this.rendererPrewarmState = null;
        this.prefetchFilterStateHash = Integer.MIN_VALUE;
        this.prefetchFilterIndex = 0;
        this.markStaticLayerDirty();
    }

    private void invalidateBindingCache() {
        this.bindingCache.markDirty();
        this.markBindingLayoutDirty();
    }

    private void markStaticLayerDirty() {
        this.staticLayerPlan = StaticLayerPlan.empty();
        this.staticSettledBoxKeys = List.of();
        this.auxStaticLayerPlan = StaticLayerPlan.empty();
        this.auxStaticSettledBoxKeys = List.of();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void cancelStalePreparedGeometryFutures() {
        int newGen = geometryGeneration.incrementAndGet();
        Class<KeyboardScreen> clazz = KeyboardScreen.class;
        synchronized (KeyboardScreen.class) {
            if (!sharedPreparedGeometryFutures.isEmpty()) {
                LOGGER.warn("[GeometryDebug] cancelling {} stale futures, new gen={}", (Object)sharedPreparedGeometryFutures.size(), (Object)newGen);
                for (CompletableFuture<PreparedGeometry> future : sharedPreparedGeometryFutures.values()) {
                    future.cancel(false);
                }
                sharedPreparedGeometryFutures.clear();
            }
            // ** MonitorExit[var1_1] (shouldn't be in output)
            return;
        }
    }

    private void clearAuxBindingLayoutCache() {
        this.cachedAuxBoxPositions = new LinkedHashMap<KeyboardKey, BoxPosition>();
        this.cachedAuxConnectorGeometry = List.of();
        this.auxBindingLayoutCached = false;
        this.auxVisibleBindingBoxCount = -1;
    }

    private void clearDerivedLayoutCaches() {
        this.filteredLayoutCache.clear();
        this.visibleAssignmentsByKey.clear();
        this.mainVisibleBindingBoxCount = -1;
        this.auxVisibleBindingBoxCount = -1;
        this.cachedVisibleAnimationKeys = null;
    }

    private void updateAssignmentFilterState() {
        this.assignmentFiltersActive = this.hasDisabledAssignments(this.modEnabled, this.bindingEnabled);
    }

    private boolean hasDisabledAssignments(Map<String, Boolean> mods, Map<String, Map<String, Boolean>> bindings) {
        for (Boolean bl : mods.values()) {
            if (Boolean.TRUE.equals(bl)) continue;
            return true;
        }
        for (Map<String, Boolean> map : bindings.values()) {
            for (Boolean enabled : map.values()) {
                if (Boolean.TRUE.equals(enabled)) continue;
                return true;
            }
        }
        return false;
    }

    private boolean isAssignmentVisible(KeyAssignmentInfo assignment) {
        if (!this.assignmentFiltersActive) {
            return true;
        }
        Boolean modOn = this.modEnabled.get(assignment.source);
        if (modOn != null && !modOn.booleanValue()) {
            return false;
        }
        Map<String, Boolean> modBindings = this.bindingEnabled.get(assignment.source);
        if (modBindings == null) {
            return true;
        }
        Boolean bindingOn = modBindings.get(assignment.label);
        return bindingOn == null || bindingOn != false;
    }

    private boolean hasVisibleAssignments(int glfwKey) {
        if (!this.assignmentFiltersActive) {
            return this.bindingCache.hasBinding(glfwKey);
        }
        Boolean cached = this.visibleAssignmentsByKey.get(glfwKey);
        if (cached != null) {
            return cached;
        }
        boolean visible = false;
        for (KeyAssignmentInfo assignment : this.bindingCache.assignmentsForKey(glfwKey)) {
            if (!this.isAssignmentVisible(assignment)) continue;
            visible = true;
            break;
        }
        this.visibleAssignmentsByKey.put(glfwKey, visible);
        return visible;
    }

    private int countVisibleBindingBoxes(List<KeyboardKey> keys) {
        int count = 0;
        for (KeyboardKey key : keys) {
            if (!this.bindingCache.hasBinding(key.glfwKey) || this.isBindingHidden(key) || !this.hasVisibleAssignments(key.glfwKey)) continue;
            ++count;
        }
        return count;
    }

    private boolean isCurrentAuxLayoutActive() {
        return this.auxLayout != null && this.allKeys == this.auxLayout.keys;
    }

    private int currentVisibleBindingBoxCount() {
        if (this.isCurrentAuxLayoutActive()) {
            if (this.auxVisibleBindingBoxCount < 0 && this.auxLayout != null) {
                this.auxVisibleBindingBoxCount = this.countVisibleBindingBoxes(this.auxLayout.keys);
            }
            return Math.max(0, this.auxVisibleBindingBoxCount);
        }
        if (this.mainVisibleBindingBoxCount < 0) {
            this.mainVisibleBindingBoxCount = this.countVisibleBindingBoxes(this.allKeys);
        }
        return Math.max(0, this.mainVisibleBindingBoxCount);
    }

    private List<KeyboardKey> collectVisibleKeysWithBindings(List<KeyboardKey> keys) {
        ArrayList<KeyboardKey> result = new ArrayList<KeyboardKey>();
        for (KeyboardKey key : keys) {
            if (!this.bindingCache.hasBinding(key.glfwKey) || this.isBindingHidden(key) || !this.hasVisibleAssignments(key.glfwKey)) continue;
            result.add(key);
        }
        return result;
    }

    private List<KeyboardKey> collectKeysWithAnyBindings(List<KeyboardKey> keys) {
        ArrayList<KeyboardKey> result = new ArrayList<KeyboardKey>();
        for (KeyboardKey key : keys) {
            if (!this.bindingCache.hasBinding(key.glfwKey)) continue;
            result.add(key);
        }
        return result;
    }

    private int currentFilterStateHash() {
        return KeyboardScreen.computeFilterStateHash(this.modSources, this.bindingsByMod, this.modEnabled, this.bindingEnabled);
    }

    private static int computeFilterStateHash(List<String> modSources, Map<String, List<String>> bindingsByMod, Map<String, Boolean> modEnabled, Map<String, Map<String, Boolean>> bindingEnabled) {
        int hash = 1;
        for (String mod : modSources) {
            hash = 31 * hash + mod.hashCode();
            hash = 31 * hash + (Boolean.TRUE.equals(modEnabled.get(mod)) ? 1 : 0);
            List<String> bindings = bindingsByMod.getOrDefault(mod, List.of());
            for (String binding : bindings) {
                hash = 31 * hash + binding.hashCode();
                Map<String, Boolean> modBindings = bindingEnabled.get(mod);
                boolean enabled = modBindings == null || !Boolean.FALSE.equals(modBindings.get(binding));
                hash = 31 * hash + (enabled ? 1 : 0);
            }
        }
        return hash;
    }

    private PreparedGeometryKey buildPreparedGeometryKey(int completedSignature) {
        return new PreparedGeometryKey(completedSignature, this.width, this.height, this.pixelScale(), this.currentFilterStateHash(), KeybindAtlasClientConfig.hiddenBindingLabelsHash(), KeybindAtlasClientConfig.customCategoriesHash(), KeybindAtlasClientConfig.keyCategoryAssignmentsHash(), this.fKeysEnabled(), this.hiddenBindingsEnabled(), this.keyboardLayoutPreset());
    }

    private PreparedGeometryRequest buildPreparedGeometryRequest(PreparedGeometryKey key) {
        ArrayList<KeyboardKey> visibleKeys = new ArrayList<KeyboardKey>();
        ArrayList<KeyboardKey> boundKeys = new ArrayList<KeyboardKey>();
        for (KeyboardKey keyboardKey : this.allKeys) {
            if (!this.bindingCache.hasBinding(keyboardKey.glfwKey)) continue;
            boundKeys.add(keyboardKey);
            if (this.isBindingHidden(keyboardKey) || !this.hasVisibleAssignments(keyboardKey.glfwKey)) continue;
            visibleKeys.add(keyboardKey);
        }
        List<KeyboardKey> keysWithBindings = List.copyOf(visibleKeys);
        List<KeyboardKey> keysWithAnyBindings = List.copyOf(boundKeys);
        int visibleBindingBoxCount = keysWithBindings.size();
        HashMap<Integer, BoxTextLayout> layoutByGlfw = new HashMap<Integer, BoxTextLayout>();
        for (KeyboardKey keyboardKey : keysWithBindings) {
            layoutByGlfw.putIfAbsent(keyboardKey.glfwKey, this.getFilteredBoxTextLayout(keyboardKey.glfwKey, false, visibleBindingBoxCount));
        }
        KeyboardLayout layout = new KeyboardLayout(this.allKeys, this.keyboardMinX, this.keyboardMaxX, this.keyboardMinY, this.keyboardMaxY, this.keyboardHousingX, this.keyboardHousingY, this.keyboardHousingWidth, this.keyboardHousingHeight);
        PreparedGeometryReuseKey reuseKey = KeyboardScreen.buildPreparedGeometryReuseKey(this.width, this.height, this.pixelScale(), layout, keysWithBindings, keysWithAnyBindings, layoutByGlfw);
        return new PreparedGeometryRequest(key, this.width, this.height, this.pixelScale(), layout, keysWithBindings, keysWithAnyBindings, visibleBindingBoxCount, layoutByGlfw, this.cachedLayoutFactory.emptyLayout(), reuseKey);
    }

    private static PreparedGeometryReuseKey buildPreparedGeometryReuseKey(int screenWidth, int screenHeight, int pixelScale, KeyboardLayout layout, List<KeyboardKey> keysWithBindings, List<KeyboardKey> keysWithAnyBindings, Map<Integer, BoxTextLayout> layoutByGlfw) {
        int[] allKeyStates = new int[layout.keys.size() * 6];
        int allKeyIndex = 0;
        for (KeyboardKey key : layout.keys) {
            allKeyStates[allKeyIndex++] = key.glfwKey;
            allKeyStates[allKeyIndex++] = key.x;
            allKeyStates[allKeyIndex++] = key.y;
            allKeyStates[allKeyIndex++] = key.width;
            allKeyStates[allKeyIndex++] = key.height;
            allKeyStates[allKeyIndex++] = key.isMouseKey ? 1 : 0;
        }
        int[] visibleKeyStates = new int[keysWithBindings.size() * 3];
        int visibleKeyIndex = 0;
        for (KeyboardKey key : keysWithBindings) {
            BoxTextLayout boxLayout = layoutByGlfw.get(key.glfwKey);
            BoxDimensions dimensions = boxLayout == null ? new BoxDimensions(0, 0) : boxLayout.dimensions;
            visibleKeyStates[visibleKeyIndex++] = key.glfwKey;
            visibleKeyStates[visibleKeyIndex++] = dimensions.width;
            visibleKeyStates[visibleKeyIndex++] = dimensions.height;
        }
        int[] anyBindingKeys = new int[keysWithAnyBindings.size()];
        for (int i = 0; i < keysWithAnyBindings.size(); ++i) {
            anyBindingKeys[i] = keysWithAnyBindings.get((int)i).glfwKey;
        }
        int[] mouseDeviceBounds = layout.mouseDeviceBounds == null ? new int[]{} : Arrays.copyOf(layout.mouseDeviceBounds, layout.mouseDeviceBounds.length);
        return new PreparedGeometryReuseKey(screenWidth, screenHeight, pixelScale, layout.minX, layout.maxX, layout.minY, layout.maxY, mouseDeviceBounds, allKeyStates, visibleKeyStates, anyBindingKeys);
    }

    private static PreparedGeometry buildPreparedGeometry(PreparedGeometryRequest request, int generation) {
        long startMs = System.currentTimeMillis();
        if (request.keysWithBindings.isEmpty()) {
            return PreparedGeometry.empty(request.key, request.visibleBindingBoxCount);
        }
        if (geometryGeneration.get() != generation) {
            LOGGER.warn("[GeometryDebug] build aborted pre-layout gen={} (current={})", (Object)generation, (Object)geometryGeneration.get());
            return null;
        }
        SequentialGeometryResult geometry = KeyboardScreen.buildSequentialGeometry(request.screenWidth, request.screenHeight, request.pixelScale, request.layout, request.keysWithBindings, request.keysWithAnyBindings, glfwKey -> request.layoutByGlfw.getOrDefault(glfwKey, request.emptyLayout), false, () -> geometryGeneration.get() != generation);
        long elapsedMs = System.currentTimeMillis() - startMs;
        if (geometryGeneration.get() != generation) {
            LOGGER.warn("[GeometryDebug] build aborted post-route gen={} (current={}) elapsed={}ms", new Object[]{generation, geometryGeneration.get(), elapsedMs});
            return null;
        }
        LOGGER.warn("[GeometryDebug] build complete gen={} keys={} connectors={} elapsed={}ms", new Object[]{generation, request.keysWithBindings.size(), geometry.connectorGeometry.size(), elapsedMs});
        return new PreparedGeometry(request.key, geometry.boxPositions, geometry.connectorGeometry, request.visibleBindingBoxCount);
    }

    private static SequentialGeometryResult buildSequentialGeometry(int screenWidth, int screenHeight, int pixelScale, KeyboardLayout layout, List<KeyboardKey> keysWithBindings, List<KeyboardKey> keysWithAnyBindings, Function<Integer, BoxTextLayout> layoutByKey, boolean debugMode, BooleanSupplier cancelled) {
        if (keysWithBindings.isEmpty()) {
            return SequentialGeometryResult.empty();
        }
        KeyboardBoxLayoutEngine layoutEngine = new KeyboardBoxLayoutEngine(screenWidth, screenHeight, pixelScale);
        int keyboardCenterX = (layout.minX + layout.maxX) / 2;
        Map<KeyboardKey, BoxPosition> templatePositions = layoutEngine.calculateBoxPositions(keysWithBindings, layout.keys, keyboardCenterX, layout.minX, layout.maxX, layout.minY, layout.maxY, layoutByKey, layout.mouseDeviceBounds);
        ConnectorRouteBuilder routeBuilder = new ConnectorRouteBuilder(layout.keys, keysWithAnyBindings, layout.minX, layout.maxX, layout.minY, layout.maxY, pixelScale, debugMode, screenWidth, screenHeight, cancelled);
        List<KeyboardKey> orderedKeys = routeBuilder.orderConnectorKeysCenterOut(keysWithBindings);
        HashMap<KeyboardKey, Integer> bindingIndexByKey = new HashMap<KeyboardKey, Integer>();
        for (int index = 0; index < orderedKeys.size(); ++index) {
            bindingIndexByKey.put(orderedKeys.get(index), index);
        }
        LinkedHashMap<KeyboardKey, BoxPosition> boxPositions = new LinkedHashMap<KeyboardKey, BoxPosition>();
        LinkedHashMap<BoxPosition, int[]> committedBoxRects = new LinkedHashMap<BoxPosition, int[]>();
        ArrayList<int[]> drawnSegments = new ArrayList<int[]>();
        ArrayList<ConnectorGeometry> connectorGeometry = new ArrayList<ConnectorGeometry>();
        for (KeyboardKey key : orderedKeys) {
            if (cancelled.getAsBoolean() || Thread.currentThread().isInterrupted()) break;
            BoxPosition templatePos = templatePositions.get(key);
            if (templatePos == null) continue;
            BoxPosition adjustedPos = layoutEngine.adjustSequentialBoxPosition(key, templatePos, committedBoxRects, drawnSegments);
            boxPositions.put(key, adjustedPos);
            ConnectorGeometry geometry = routeBuilder.buildForKey(key, adjustedPos, bindingIndexByKey.getOrDefault(key, connectorGeometry.size()), drawnSegments, committedBoxRects);
            if (geometry == null) {
                boxPositions.remove(key);
                break;
            }
            connectorGeometry.add(geometry);
            routeBuilder.addRouteSegments(geometry.waypoints, drawnSegments);
        }
        return new SequentialGeometryResult(boxPositions, routeBuilder.finalizeGeometry(connectorGeometry));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void cachePreparedGeometry(PreparedGeometry preparedGeometry) {
        Class<KeyboardScreen> clazz = KeyboardScreen.class;
        synchronized (KeyboardScreen.class) {
            sharedPreparedGeometryCache.put(preparedGeometry.key, preparedGeometry);
            // ** MonitorExit[var1_1] (shouldn't be in output)
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void cachePreparedGeometryReuse(PreparedGeometryReuseKey reuseKey, PreparedGeometrySnapshot preparedGeometry) {
        Class<KeyboardScreen> clazz = KeyboardScreen.class;
        synchronized (KeyboardScreen.class) {
            sharedPreparedGeometryReuseCache.put(reuseKey, preparedGeometry);
            // ** MonitorExit[var2_2] (shouldn't be in output)
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void enqueuePreparedGeometryRequest(PreparedGeometryKey key, PreparedGeometryRequest request) {
        Class<KeyboardScreen> clazz = KeyboardScreen.class;
        synchronized (KeyboardScreen.class) {
            if (sharedPreparedGeometryCache.containsKey(key) || sharedPreparedGeometryFutures.containsKey(key)) {
                // ** MonitorExit[var2_2] (shouldn't be in output)
                return;
            }
            PreparedGeometrySnapshot reusableGeometry = sharedPreparedGeometryReuseCache.get(request.reuseKey);
            if (reusableGeometry != null) {
                sharedPreparedGeometryCache.put(key, reusableGeometry.toPreparedGeometry(key));
                // ** MonitorExit[var2_2] (shouldn't be in output)
                return;
            }
            int generation = geometryGeneration.get();
            LOGGER.warn("[GeometryDebug] enqueue key filterHash={} gen={} visibleKeys={}", new Object[]{key.filterStateHash, generation, request.keysWithBindings.size()});
            CompletionStage future = CompletableFuture.supplyAsync(() -> KeyboardScreen.buildPreparedGeometry(request, generation), GEOMETRY_EXECUTOR).whenComplete((preparedGeometry, error) -> {
                synchronized (KeyboardScreen.class) {
                    sharedPreparedGeometryFutures.remove(key);
                    if (error != null) {
                        LOGGER.error("[GeometryDebug] build FAILED gen={}", (Object)generation, error);
                    } else if (preparedGeometry == null) {
                        LOGGER.warn("[GeometryDebug] build STALE gen={} (current={})", (Object)generation, (Object)geometryGeneration.get());
                    } else {
                        KeyboardScreen.cachePreparedGeometry(preparedGeometry);
                        KeyboardScreen.cachePreparedGeometryReuse(request.reuseKey, preparedGeometry.snapshot());
                        LOGGER.warn("[GeometryDebug] build OK gen={} boxes={}", (Object)generation, (Object)preparedGeometry.boxPositions.size());
                    }
                    // ** MonitorExit[var5_5] (shouldn't be in output)
                    return;
                }
            });
            sharedPreparedGeometryFutures.put(key, (CompletableFuture<PreparedGeometry>)future);
            // ** MonitorExit[var2_2] (shouldn't be in output)
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private PreparedGeometry getSharedPreparedGeometry(PreparedGeometryKey key) {
        Class<KeyboardScreen> clazz = KeyboardScreen.class;
        synchronized (KeyboardScreen.class) {
            // ** MonitorExit[var2_2] (shouldn't be in output)
            return sharedPreparedGeometryCache.get(key);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void ensurePreparedGeometryRefreshStarted(PreparedGeometryKey key) {
        Class<KeyboardScreen> clazz = KeyboardScreen.class;
        synchronized (KeyboardScreen.class) {
            if (sharedPreparedGeometryCache.containsKey(key) || sharedPreparedGeometryFutures.containsKey(key)) {
                // ** MonitorExit[var2_2] (shouldn't be in output)
                return;
            }
            // ** MonitorExit[var2_2] (shouldn't be in output)
            PreparedGeometryRequest request = this.buildPreparedGeometryRequest(key);
            KeyboardScreen.enqueuePreparedGeometryRequest(key, request);
            return;
        }
    }

    private void applyPreparedGeometry(PreparedGeometry preparedGeometry) {
        this.cachedBoxPositions = new LinkedHashMap<KeyboardKey, BoxPosition>(preparedGeometry.boxPositions);
        this.cachedConnectorGeometry = List.copyOf(preparedGeometry.connectorGeometry);
        this.mainVisibleBindingBoxCount = preparedGeometry.visibleBindingBoxCount;
        this.hoveredBoxKey = null;
        Set<Integer> visibleAnimationKeys = this.buildVisibleAnimationKeys();
        this.boxAnimStart.keySet().retainAll(visibleAnimationKeys);
        this.markStaticLayerDirty();
        this.bindingLayoutDirty = false;
        this.appliedBindingCacheSignature = preparedGeometry.key.bindingSignature;
        this.geometryRefreshInProgress = false;
        this.geometryRefreshStartMs = 0L;
        this.activePreparedGeometryKey = preparedGeometry.key;
        this.rendererPrewarmInProgress = false;
        this.rendererPrewarmCompletedSteps = 0;
        this.rendererPrewarmTotalSteps = 0;
        this.rendererPrewarmState = null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    private boolean ensureRendererPrewarmed() {
        if (this.renderer == null || this.activePreparedGeometryKey == null) {
            this.rendererPrewarmInProgress = false;
            this.rendererPrewarmCompletedSteps = 0;
            this.rendererPrewarmTotalSteps = 0;
            this.rendererPrewarmState = null;
            return false;
        }
        if (sharedRendererWarmKeys.contains(this.activePreparedGeometryKey)) {
            this.rendererPrewarmInProgress = false;
            this.rendererPrewarmCompletedSteps = 0;
            this.rendererPrewarmTotalSteps = 0;
            this.rendererPrewarmState = null;
            return true;
        }
        if (this.rendererPrewarmState == null || !this.activePreparedGeometryKey.equals(this.rendererPrewarmState.key)) {
            this.rendererPrewarmState = this.buildRendererPrewarmState(this.activePreparedGeometryKey);
            this.rendererPrewarmTotalSteps = this.rendererPrewarmState.totalSteps();
        }
        this.rendererPrewarmState.prewarmNext(this.renderer, Math.max(1, 12));
        this.rendererPrewarmCompletedSteps = this.rendererPrewarmState.completedSteps();
        this.rendererPrewarmTotalSteps = this.rendererPrewarmState.totalSteps();
        boolean bl = this.rendererPrewarmInProgress = !this.rendererPrewarmState.isComplete();
        if (!this.rendererPrewarmInProgress) {
            Class<KeyboardScreen> clazz = KeyboardScreen.class;
            // MONITORENTER : com.foxstudio.dinokeybind.render.KeyboardScreen.class
            sharedRendererWarmKeys.add(this.activePreparedGeometryKey);
            while (sharedRendererWarmKeys.size() > 24) {
                PreparedGeometryKey oldestKey = sharedRendererWarmKeys.iterator().next();
                sharedRendererWarmKeys.remove(oldestKey);
            }
            // MONITOREXIT : clazz
            this.rendererPrewarmState = null;
        }
        if (this.rendererPrewarmInProgress) return false;
        return true;
    }

    private RendererPrewarmState buildRendererPrewarmState(PreparedGeometryKey key) {
        HashSet<RendererKeySpriteTask> keyTasks = new HashSet<RendererKeySpriteTask>();
        HashSet<RendererPanelSpriteTask> panelTasks = new HashSet<RendererPanelSpriteTask>();
        HashSet<RendererLabelTask> labelTasks = new HashSet<RendererLabelTask>();
        HashMap<Integer, KeyboardRenderer.KeyRenderStyle> keyStyles = new HashMap<Integer, KeyboardRenderer.KeyRenderStyle>();
        ArrayList<KeyboardKey> mouseKeys = new ArrayList<KeyboardKey>();
        for (KeyboardKey keyboardKey : this.allKeys) {
            boolean hasBinding = this.bindingCache.hasBinding(keyboardKey.glfwKey);
            KeyboardRenderer.KeyRenderStyle style = this.keyRenderStyle(keyboardKey, false);
            keyStyles.put(keyboardKey.glfwKey, style);
            if (keyboardKey.isMouseKey) {
                mouseKeys.add(keyboardKey);
                continue;
            }
            keyTasks.add(new RendererKeySpriteTask(keyboardKey.width, keyboardKey.height, style));
            if (!hasBinding) continue;
            labelTasks.add(new RendererLabelTask(keyboardKey.label, keyboardKey.width, keyboardKey.height));
        }
        for (ConnectorGeometry geometry : this.cachedConnectorGeometry) {
            BoxTextLayout layout = this.getFilteredBoxTextLayout(geometry.button.glfwKey, false);
            if (layout.rows.isEmpty()) continue;
            panelTasks.add(new RendererPanelSpriteTask(layout.dimensions.width, layout.dimensions.height, false));
        }
        KeyboardLayout mainLayout = this.buildMainLayout();
        int[] mouseBounds = mainLayout.mouseDeviceBounds;
        return new RendererPrewarmState(key, this.keyboardHousingWidth, this.keyboardHousingHeight, mouseBounds, mouseKeys, keyStyles, List.copyOf(keyTasks), List.copyOf(panelTasks), List.copyOf(labelTasks));
    }

    private void ensureBindingLayoutCache() {
        PreparedGeometryKey geometryKey;
        PreparedGeometry preparedGeometry;
        if (this.minecraft == null || this.minecraft.options == null || this.font == null) {
            return;
        }
        BoxTextLayoutFactory layoutFactory = this.cachedLayoutFactory;
        if (layoutFactory == null) {
            return;
        }
        KeyboardBindingCache.RefreshResult refreshResult = this.bindingCache.refreshIfNeeded(this.minecraft.options.keyMappings, 24);
        this.bindingCacheRefreshInProgress = !refreshResult.complete;
        this.bindingCacheRefreshProcessedMappings = refreshResult.processedMappings;
        this.bindingCacheRefreshTotalMappings = refreshResult.totalMappings;
        if (!refreshResult.complete) {
            this.bindingLayoutDirty = true;
            this.geometryRefreshInProgress = false;
            this.geometryRefreshStartMs = 0L;
            this.activePreparedGeometryKey = null;
            this.rendererPrewarmState = null;
            this.clearAuxBindingLayoutCache();
            this.hoveredBoxKey = null;
            this.debugIndex = -1;
            this.markStaticLayerDirty();
            return;
        }
        int completedSignature = this.bindingCache.completedSignature();
        if (!this.bindingLayoutDirty && this.appliedBindingCacheSignature == completedSignature && !this.geometryRefreshInProgress) {
            return;
        }
        List<String> sources = this.bindingCache.sourcesWithAssignments();
        LinkedHashMap<String, Boolean> newMap = new LinkedHashMap<String, Boolean>();
        Iterator<String> iterator = sources.iterator();
        while (iterator.hasNext()) {
            Object s;
            Boolean prev = this.modEnabled.get(s = iterator.next());
            newMap.put((String)s, prev == null ? Boolean.TRUE : prev);
        }
        List<String> persistedDisabled = KeybindAtlasClientConfig.disabledMods();
        if (persistedDisabled != null && !persistedDisabled.isEmpty()) {
            for (String ds : persistedDisabled) {
                if (ds == null || !newMap.containsKey(ds)) continue;
                newMap.put(ds, Boolean.FALSE);
            }
        }
        this.modSources = sources;
        this.modEnabled = newMap;
        Map<String, List<String>> newBindingsByMod = this.bindingCache.bindingsBySource();
        LinkedHashMap<String, Map<String, Boolean>> newBindingEnabled = new LinkedHashMap<String, Map<String, Boolean>>();
        for (String string : sources) {
            Map prevModBindings = this.bindingEnabled.getOrDefault(string, Map.of());
            LinkedHashMap<String, Boolean> newModBindings = new LinkedHashMap<String, Boolean>();
            List bindings = newBindingsByMod.getOrDefault(string, List.of());
            Iterator iterator2 = bindings.iterator();
            while (iterator2.hasNext()) {
                String b;
                Boolean prev = (Boolean)prevModBindings.get(b = (String)iterator2.next());
                newModBindings.put(b, prev == null ? Boolean.TRUE : prev);
            }
            newBindingEnabled.put(string, newModBindings);
        }
        List<String> persistedDisabledBindings = KeybindAtlasClientConfig.disabledBindings();
        if (persistedDisabledBindings != null) {
            for (String entry : persistedDisabledBindings) {
                int sep = entry.indexOf("::");
                if (sep <= 0) continue;
                String src = entry.substring(0, sep);
                String lbl = entry.substring(sep + 2);
                Map modBindings = (Map)newBindingEnabled.get(src);
                if (modBindings == null || !modBindings.containsKey(lbl)) continue;
                modBindings.put(lbl, Boolean.FALSE);
            }
        }
        this.bindingsByMod = newBindingsByMod;
        this.bindingEnabled = newBindingEnabled;
        this.updateAssignmentFilterState();
        this.clearDerivedLayoutCaches();
        this.clearAuxBindingLayoutCache();
        int n = KeyboardLegendOverlay.displayRowCount(this.modSources, this.modExpanded, this.bindingsByMod, this.modExpandProgress);
        int maxStart = Math.max(0, n - 8);
        if (this.modPanelScroll > maxStart) {
            this.modPanelScroll = maxStart;
        }
        if ((preparedGeometry = this.getSharedPreparedGeometry(geometryKey = this.buildPreparedGeometryKey(completedSignature))) == null) {
            this.ensurePreparedGeometryRefreshStarted(geometryKey);
            preparedGeometry = this.getSharedPreparedGeometry(geometryKey);
        }
        if (preparedGeometry == null) {
            if (!this.geometryRefreshInProgress) {
                this.geometryRefreshStartMs = Util.getMillis();
                LOGGER.warn("[GeometryDebug] waiting for geometry filterHash={} futuresPending={} cacheSize={}", new Object[]{geometryKey.filterStateHash, sharedPreparedGeometryFutures.size(), sharedPreparedGeometryCache.size()});
            }
            this.geometryRefreshInProgress = true;
            this.activePreparedGeometryKey = null;
            this.rendererPrewarmState = null;
            this.clearAuxBindingLayoutCache();
            this.hoveredBoxKey = null;
            this.debugIndex = -1;
            this.markStaticLayerDirty();
            return;
        }
        this.applyPreparedGeometry(preparedGeometry);
        this.debugIndex = Math.min(this.debugIndex, this.cachedConnectorGeometry.size() - 1);
        if (this.modFilterOpen) {
            this.prefetchFilterGeometries(completedSignature);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    private void prefetchFilterGeometries(int completedSignature) {
        if (this.modSources == null) return;
        if (this.modSources.isEmpty()) {
            return;
        }
        Class<KeyboardScreen> clazz = KeyboardScreen.class;
        // MONITORENTER : com.foxstudio.dinokeybind.render.KeyboardScreen.class
        if (!sharedPreparedGeometryFutures.isEmpty()) {
            // MONITOREXIT : clazz
            return;
        }
        // MONITOREXIT : clazz
        int currentHash = this.currentFilterStateHash();
        if (currentHash != this.prefetchFilterStateHash) {
            this.prefetchFilterStateHash = currentHash;
            this.prefetchFilterIndex = 0;
        }
        int pixScale = this.pixelScale();
        boolean fKeys = this.fKeysEnabled();
        boolean hiddenBindings = this.hiddenBindingsEnabled();
        BoxTextLayoutFactory layoutFactory = this.cachedLayoutFactory;
        if (layoutFactory == null) {
            return;
        }
        int modsCount = this.modSources.size();
        int attempt = 0;
        while (attempt < modsCount) {
            int idx = this.prefetchFilterIndex % modsCount;
            ++this.prefetchFilterIndex;
            String mod = this.modSources.get(idx);
            Boolean currentState = this.modEnabled.get(mod);
            if (currentState != null) {
                LinkedHashMap<String, Boolean> hypotheticalModEnabled = new LinkedHashMap<String, Boolean>(this.modEnabled);
                hypotheticalModEnabled.put(mod, currentState == false);
                int hypotheticalFilterHash = KeyboardScreen.computeFilterStateHash(this.modSources, this.bindingsByMod, hypotheticalModEnabled, this.bindingEnabled);
                PreparedGeometryKey hypotheticalKey = new PreparedGeometryKey(completedSignature, this.width, this.height, pixScale, hypotheticalFilterHash, KeybindAtlasClientConfig.hiddenBindingLabelsHash(), KeybindAtlasClientConfig.customCategoriesHash(), KeybindAtlasClientConfig.keyCategoryAssignmentsHash(), fKeys, hiddenBindings, this.keyboardLayoutPreset());
                Class<KeyboardScreen> clazz2 = KeyboardScreen.class;
                // MONITORENTER : com.foxstudio.dinokeybind.render.KeyboardScreen.class
                if (!sharedPreparedGeometryCache.containsKey(hypotheticalKey) && !sharedPreparedGeometryFutures.containsKey(hypotheticalKey)) {
                    // MONITOREXIT : clazz2
                    PreparedGeometryRequest request = this.buildPrefetchGeometryRequest(hypotheticalKey, hypotheticalModEnabled, layoutFactory);
                    if (request == null) return;
                    KeyboardScreen.enqueuePreparedGeometryRequest(hypotheticalKey, request);
                    return;
                }
                // MONITOREXIT : clazz2
            }
            ++attempt;
        }
    }

    private PreparedGeometryRequest buildPrefetchGeometryRequest(PreparedGeometryKey key, Map<String, Boolean> hypotheticalModEnabled, BoxTextLayoutFactory layoutFactory) {
        boolean filtersActive = this.hasDisabledAssignments(hypotheticalModEnabled, this.bindingEnabled);
        ArrayList<KeyboardKey> visibleKeys = new ArrayList<KeyboardKey>();
        ArrayList<KeyboardKey> boundKeys = new ArrayList<KeyboardKey>();
        for (KeyboardKey keyboardKey : this.allKeys) {
            if (!this.bindingCache.hasBinding(keyboardKey.glfwKey)) continue;
            boundKeys.add(keyboardKey);
            if (this.isBindingHidden(keyboardKey) || !this.hasVisibleAssignmentsForState(keyboardKey.glfwKey, filtersActive, hypotheticalModEnabled)) continue;
            visibleKeys.add(keyboardKey);
        }
        List<KeyboardKey> keysWithBindings = List.copyOf(visibleKeys);
        List<KeyboardKey> keysWithAnyBindings = List.copyOf(boundKeys);
        int visibleBindingBoxCount = keysWithBindings.size();
        HashMap<Integer, BoxTextLayout> layoutByGlfw = new HashMap<Integer, BoxTextLayout>();
        for (KeyboardKey keyboardKey : keysWithBindings) {
            layoutByGlfw.putIfAbsent(keyboardKey.glfwKey, this.buildFilteredLayout(keyboardKey.glfwKey, false, visibleBindingBoxCount, filtersActive, hypotheticalModEnabled, layoutFactory));
        }
        KeyboardLayout layout = new KeyboardLayout(this.allKeys, this.keyboardMinX, this.keyboardMaxX, this.keyboardMinY, this.keyboardMaxY, this.keyboardHousingX, this.keyboardHousingY, this.keyboardHousingWidth, this.keyboardHousingHeight);
        PreparedGeometryReuseKey reuseKey = KeyboardScreen.buildPreparedGeometryReuseKey(this.width, this.height, this.pixelScale(), layout, keysWithBindings, keysWithAnyBindings, layoutByGlfw);
        return new PreparedGeometryRequest(key, this.width, this.height, this.pixelScale(), layout, keysWithBindings, keysWithAnyBindings, visibleBindingBoxCount, layoutByGlfw, layoutFactory.emptyLayout(), reuseKey);
    }

    private boolean hasVisibleAssignmentsForState(int glfwKey, boolean filtersActive, Map<String, Boolean> hypotheticalModEnabled) {
        if (!filtersActive) {
            return this.bindingCache.hasBinding(glfwKey);
        }
        for (KeyAssignmentInfo assignment : this.bindingCache.assignmentsForKey(glfwKey)) {
            if (!this.isAssignmentVisibleForState(assignment, hypotheticalModEnabled)) continue;
            return true;
        }
        return false;
    }

    private boolean isAssignmentVisibleForState(KeyAssignmentInfo assignment, Map<String, Boolean> hypotheticalModEnabled) {
        Boolean modOn = hypotheticalModEnabled.get(assignment.source);
        if (modOn != null && !modOn.booleanValue()) {
            return false;
        }
        Map<String, Boolean> modBindings = this.bindingEnabled.get(assignment.source);
        if (modBindings == null) {
            return true;
        }
        Boolean bindingOn = modBindings.get(assignment.label);
        return bindingOn == null || bindingOn != false;
    }

    private BoxTextLayout buildFilteredLayout(int glfwKey, boolean hovered, int visibleBindingBoxCount, boolean filtersActive, Map<String, Boolean> hypotheticalModEnabled, BoxTextLayoutFactory layoutFactory) {
        List<KeyAssignmentInfo> assigns = this.bindingCache.assignmentsForKey(glfwKey);
        if (assigns == null || assigns.isEmpty() || !filtersActive) {
            return this.bindingCache.getBoxTextLayout(glfwKey, hovered, false, visibleBindingBoxCount, layoutFactory);
        }
        ArrayList<KeyAssignmentInfo> filtered = new ArrayList<KeyAssignmentInfo>();
        for (KeyAssignmentInfo assignment : assigns) {
            if (!this.isAssignmentVisibleForState(assignment, hypotheticalModEnabled)) continue;
            filtered.add(assignment);
        }
        return layoutFactory.create(filtered, hovered, false, visibleBindingBoxCount);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        float editToolbarAlpha;
        long _pEdit;
        long _pLeg;
        float transElapsed;
        boolean loadingActive;
        long _pBlur;
        boolean _profiling = KeybindAtlasClientConfig.renderProfilingEnabled();
        long _pTotal = _profiling ? System.nanoTime() : 0L;
        long l = _pBlur = _profiling ? System.nanoTime() : 0L;
        if (this.blurEffect == null && sharedBlurEffect != null) {
            this.blurEffect = sharedBlurEffect;
        }
        if (this.blurEffect != null) {
            int passes = KeybindAtlasClientConfig.backgroundBlurStrength();
            for (int i = 0; i < passes; ++i) {
                this.blurEffect.process(partialTick);
            }
            Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
            RenderSystem.clear((int)256, (boolean)Minecraft.ON_OSX);
        }
        if (_profiling) {
            this.profileAccumBlur += System.nanoTime() - _pBlur;
        }
        this.renderScreenBackground(guiGraphics);
        this.ensureBindingLayoutCache();
        this.ensureRenderer();
        if (this.renderer == null) {
            super.render(guiGraphics, mouseX, mouseY, partialTick);
            return;
        }
        boolean bl = loadingActive = this.bindingCacheRefreshInProgress || this.geometryRefreshInProgress;
        if (!loadingActive && !this.ensureRendererPrewarmed()) {
            loadingActive = true;
        }
        List<KeyboardLegendOverlay.LegendEntry> legendEntries = this.isDebugMode ? List.of() : this.buildLegendEntries();
        this.activeLegendHoverCategoryId = "";
        if (!(loadingActive || this.isDebugMode || this.hiddenKeysModeActive || this.editModeState.isActive() || this.cachedLegendOverlay == null || this.font == null)) {
            this.activeLegendHoverCategoryId = this.cachedLegendOverlay.hoveredLegendCategoryId(mouseX, mouseY, this.font, legendEntries);
        }
        int pixelScale = this.pixelScale();
        int screenCenterX = this.width / 2;
        int screenCenterY = this.height / 2;
        long now = System.nanoTime();
        this.updateLegendFilterAnimations(now, legendEntries);
        String auxToggleTooltipId = null;
        MutableComponent auxToggleTooltip = null;
        if (this.transitionActive && (transElapsed = (float)(now - this.transitionStartNanos) / 1000000.0f) >= 500.0f) {
            this.completeTransition(now);
        }
        OverlayRenderHelper.pushScaleTransform(guiGraphics, screenCenterX, screenCenterY, pixelScale);
        if (this.transitionActive) {
            this.renderTransitionKeyboards(guiGraphics, this.renderer, pixelScale, now);
            this.captureBlurBackground(guiGraphics, partialTick);
        } else if (loadingActive) {
            this.updatePanelAnimations(now);
            this.ensureStaticLayerPlan(now, false);
            try {
                StaticLayerPlan activePlan = this.staticLayerPlan;
                this.renderStaticLayerBase(guiGraphics, this.renderer, activePlan);
                this.renderConnectorLines(guiGraphics, this.renderer, now);
                this.captureBlurBackground(guiGraphics, partialTick);
                this.renderStaticLayerBoxes(guiGraphics, this.renderer, activePlan);
            } catch (Exception activePlan) {}
        } else {
            if (this.isPointOverAnyOpenPanel(mouseX, mouseY)) {
                this.hoveredKeyX = -1;
                this.hoveredKeyY = -1;
            } else {
                this.hoveredKeyX = OverlayRenderHelper.scaleX(mouseX, screenCenterX, pixelScale);
                this.hoveredKeyY = OverlayRenderHelper.scaleY(mouseY, screenCenterY, pixelScale);
            }
            if (!this.auxKeysActive) {
                this.frameVisibleGeometry = this.computeFrameVisibleGeometry(this.cachedConnectorGeometry);
                this.updateHoverAnimations(now);
                this.updateHoveredBoxKey(this.renderer, now);
            }
            this.updatePanelAnimations(now);
            this.prepareVisibleAnimations(now);
            this.ensureStaticLayerPlan(now, false);
            List<KeyboardKey> prevButtons = null;
            Map<KeyboardKey, BoxPosition> prevBoxPos = null;
            List<ConnectorGeometry> prevConn = null;
            int[] prevBounds = null;
            if (this.auxKeysActive) {
                this.ensureAuxBindingLayoutCache();
                if (this.auxLayout != null) {
                    prevButtons = this.allKeys;
                    prevBoxPos = this.cachedBoxPositions;
                    prevConn = this.cachedConnectorGeometry;
                    prevBounds = this.saveState();
                    this.applyLayout(this.auxLayout);
                    this.cachedBoxPositions = this.cachedAuxBoxPositions;
                    this.cachedConnectorGeometry = this.cachedAuxConnectorGeometry;
                    if (this.auxActivatedNanos > 0L) {
                        int visibleIndex = 0;
                        for (ConnectorGeometry geometry : this.cachedAuxConnectorGeometry) {
                            int animKey = this.animationKey(geometry.button);
                            if (this.boxAnimStart.containsKey(animKey)) continue;
                            this.boxAnimStart.put(animKey, now + (long)visibleIndex * 50000000L);
                            ++visibleIndex;
                        }
                    }
                    this.prepareVisibleAnimations(now);
                    this.frameVisibleGeometry = this.computeFrameVisibleGeometry(this.cachedConnectorGeometry);
                    this.cachedVisibleAnimationKeys = null;
                    this.updateHoverAnimations(now);
                    this.updateHoveredBoxKey(this.renderer, now);
                    this.ensureStaticLayerPlan(now, true);
                }
            }
            try {
                StaticLayerPlan activePlan = this.auxKeysActive ? this.auxStaticLayerPlan : this.staticLayerPlan;
                long _pBase = _profiling ? System.nanoTime() : 0L;
                this.renderStaticLayerBase(guiGraphics, this.renderer, activePlan);
                this.renderHoveredKeys(guiGraphics, this.renderer);
                if (_profiling) {
                    this.profileAccumBase += System.nanoTime() - _pBase;
                }
                long _pConn = _profiling ? System.nanoTime() : 0L;
                this.renderConnectorLines(guiGraphics, this.renderer, now);
                if (_profiling) {
                    this.profileAccumConnectors += System.nanoTime() - _pConn;
                }
                long _pCBlur = _profiling ? System.nanoTime() : 0L;
                this.captureBlurBackground(guiGraphics, partialTick);
                if (_profiling) {
                    this.profileAccumCaptureBlur += System.nanoTime() - _pCBlur;
                }
                long _pBoxes = _profiling ? System.nanoTime() : 0L;
                this.renderStaticLayerBoxes(guiGraphics, this.renderer, activePlan);
                if (_profiling) {
                    this.profileAccumBoxes += System.nanoTime() - _pBoxes;
                }
                long _pDyn = _profiling ? System.nanoTime() : 0L;
                this.renderDynamicBoxes(guiGraphics, this.renderer, now);
                if (_profiling) {
                    this.profileAccumDynamic += System.nanoTime() - _pDyn;
                }
                this.renderDebugGeometry(guiGraphics);
                if (prevButtons != null) {
                    this.restoreState(prevButtons, prevBoxPos, prevConn, prevBounds);
                }
            } catch (Throwable throwable) {
                if (prevButtons != null) {
                    this.restoreState(prevButtons, prevBoxPos, prevConn, prevBounds);
                }
                throw throwable;
            }
        }
        if (KeybindAtlasClientConfig.allKeysEnabled() && this.renderer != null) {
            int[] btn = this.auxToggleButtonBounds(pixelScale);
            boolean showingExtraKeys = this.transitionActive ? this.transitionToAux : this.auxKeysActive;
            String label = showingExtraKeys ? "<" : ">";
            int smx = OverlayRenderHelper.scaleX(mouseX, screenCenterX, pixelScale);
            int smy = OverlayRenderHelper.scaleY(mouseY, screenCenterY, pixelScale);
            boolean auxHovered = !this.isPointOverAnyOpenPanel(mouseX, mouseY) && OverlayRenderHelper.isMouseOver(smx, smy, btn[0], btn[1], btn[2], btn[3], 0);
            this.renderer.drawHudButton(guiGraphics, btn[0], btn[1], btn[2], btn[3], label, auxHovered, false);
            if (auxHovered) {
                auxToggleTooltipId = showingExtraKeys ? "aux-toggle-main" : "aux-toggle-extra";
                auxToggleTooltip = AtlasText.translatable(showingExtraKeys ? "ui.tooltip.button.show_main_keys" : "ui.tooltip.button.show_extra_keys", new Object[0]);
            }
        }
        guiGraphics.pose().popPose();
        int activeDebugIndex = this.debugIndex;
        int activeBindingCount = this.auxKeysActive ? this.cachedAuxConnectorGeometry.size() : this.cachedConnectorGeometry.size();
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0f, 0.0f, 200.0f);
        float categoryModeHudAlpha = this.easeInOut(this.categoryModeHudProgress);
        long _pOverlays = _profiling ? System.nanoTime() : 0L;
        KeyboardDebugOverlay overlay = this.cachedDebugOverlay;
        try {
            if (this.editDialog != null && this.editDialog.isVisible()) {
                this.hoveredBoxKey = null;
            }
            if (this.categoryNameDialog != null && this.categoryNameDialog.isVisible()) {
                this.hoveredBoxKey = null;
            }
            if (this.confirmDialog != null && this.confirmDialog.isVisible()) {
                this.hoveredBoxKey = null;
            }
            if (this.cachedEditModeOverlay != null && this.cachedEditModeOverlay.isPointOverToolbar(mouseX, mouseY, this.editModeState.isActive(), this.hiddenKeysModeActive)) {
                this.hoveredBoxKey = null;
            }
            long _pDbg = _profiling ? System.nanoTime() : 0L;
            overlay.render(guiGraphics, this.renderer, this.font, mouseX, mouseY, this.isDebugMode, this.scaleIndex, this.keyboardLayoutPreset(), this.animationsEnabled(), this.categoriesEnabled(), this.hiddenKeysModeActive, this.categoryInfoVisible, categoryModeHudAlpha, this.fKeysEnabled(), KeybindAtlasClientConfig.backgroundBlurEnabled(), activeDebugIndex, activeBindingCount, this.settingsOpen, this.restorePending, this.settingsDebugExpanded, this.layoutMenuOpen, this.easeInOut(this.settingsPanelProgress));
            if (_profiling) {
                this.profileAccumDebugOverlay += System.nanoTime() - _pDbg;
            }
        } catch (Exception e) {
            this.showStatusMessage((Component)AtlasText.translatable("ui.status.ui_render_error", e.getMessage()));
        }
        long l2 = _pLeg = _profiling ? System.nanoTime() : 0L;
        if (!this.isDebugMode) {
            KeyboardLegendOverlay legend = this.cachedLegendOverlay;
            boolean effectiveModFilterOpen = this.modFilterOpen && !loadingActive;
            float effectiveModFilterProgress = loadingActive ? 0.0f : this.easeInOut(this.modFilterPanelProgress);
            legend.render(guiGraphics, this.renderer, this.font, legendEntries, this.modSources, this.modEnabled, this.modExpanded, this.bindingsByMod, this.bindingEnabled, this.modExpandProgress, effectiveModFilterOpen, mouseX, mouseY, this.modPanelScroll, effectiveModFilterProgress, !loadingActive);
        }
        if (_profiling) {
            this.profileAccumLegend += System.nanoTime() - _pLeg;
        }
        if (this.deferredHoveredEntry != null && this.renderer != null) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0f, 0.0f, 240.0f);
            OverlayRenderHelper.pushScaleTransform(guiGraphics, screenCenterX, screenCenterY, pixelScale);
            this.renderer.drawDynamicBox(guiGraphics, this.deferredHoveredEntry.x, this.deferredHoveredEntry.y, this.deferredHoveredEntry.layout, this.deferredHoveredEntry.hovered, this.deferredHoveredEntry.boxAlpha, this.deferredHoveredEntry.textAlpha);
            if (this.editModeState.isActive() && (this.editDialog == null || !this.editDialog.isVisible())) {
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(0.0f, 0.0f, 40.0f);
                this.drawEditButtons(guiGraphics, this.renderer, this.deferredHoveredEntry.x, this.deferredHoveredEntry.y, this.deferredHoveredEntry.layout);
                guiGraphics.pose().popPose();
            }
            guiGraphics.pose().popPose();
            guiGraphics.pose().popPose();
            this.deferredHoveredEntry = null;
        }
        long l3 = _pEdit = _profiling ? System.nanoTime() : 0L;
        if (!this.isDebugMode && !loadingActive && this.cachedEditModeOverlay != null && this.renderer != null) {
            this.cachedEditModeOverlay.render(guiGraphics, this.renderer, this.font, mouseX, mouseY, this.editModeState.isActive(), this.editModeState.canUndo(), this.hiddenKeysModeActive, this.categoriesEnabled());
        }
        if (!(loadingActive || this.categoryPanel == null || this.renderer == null || !this.hiddenKeysModeActive && !(categoryModeHudAlpha > 0.01f) || this.isDebugMode || this.editModeState.isActive())) {
            this.categoryPanel.render(guiGraphics, this.renderer, this.font, mouseX, mouseY, this.categoryPanelEntries(), this.selectedCategoryId, KeybindAtlasClientConfig.presetCategoryColors(), categoryModeHudAlpha);
        }
        float f = editToolbarAlpha = this.cachedEditModeOverlay != null ? this.easeInOut(this.cachedEditModeOverlay.toolbarProgress()) : 0.0f;
        if (!loadingActive && editToolbarAlpha > 0.01f && this.unassignedPanel != null && this.renderer != null && !this.isDebugMode) {
            int totalUnassigned = this.editModeState.countUnassigned(this.minecraft.options.keyMappings);
            this.unassignedPanel.render(guiGraphics, this.renderer, this.font, mouseX, mouseY, this.unassignedByMod, totalUnassigned, editToolbarAlpha);
        }
        if (this.editDialog != null && this.editDialog.isVisible() && this.renderer != null) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0f, 0.0f, 100.0f);
            this.editDialog.render(guiGraphics, this.renderer, this.font, mouseX, mouseY);
            guiGraphics.pose().popPose();
        }
        if (this.categoryNameDialog != null && this.categoryNameDialog.isVisible() && this.renderer != null) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0f, 0.0f, 100.0f);
            this.categoryNameDialog.render(guiGraphics, this.renderer, this.font, mouseX, mouseY, KeybindAtlasClientConfig.presetCategoryColors(), this.categoryDialogUsedColorOwners());
            guiGraphics.pose().popPose();
        }
        if (this.confirmDialog != null && this.confirmDialog.isVisible() && this.renderer != null) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0f, 0.0f, 100.0f);
            this.confirmDialog.render(guiGraphics, this.renderer, this.font, mouseX, mouseY);
            guiGraphics.pose().popPose();
        }
        if (_profiling) {
            this.profileAccumEditOverlay += System.nanoTime() - _pEdit;
        }
        this.auxToggleTooltipState.update(auxToggleTooltipId, mouseX, mouseY);
        if (auxToggleTooltipId != null && auxToggleTooltip != null && this.font != null) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0f, 0.0f, 120.0f);
            OverlayRenderHelper.pushScaleTransform(guiGraphics, screenCenterX, screenCenterY, pixelScale);
            this.auxToggleTooltipState.renderIfReady(guiGraphics, this.font, this.width, this.height, pixelScale, mouseX, mouseY, auxToggleTooltipId, List.of(auxToggleTooltip));
            guiGraphics.pose().popPose();
            guiGraphics.pose().popPose();
        }
        guiGraphics.pose().popPose();
        long _pSuper = _profiling ? System.nanoTime() : 0L;
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (_profiling) {
            this.profileAccumSuperRender += System.nanoTime() - _pSuper;
        }
        long _pStatus = _profiling ? System.nanoTime() : 0L;
        this.renderBindingRefreshIndicator(guiGraphics);
        this.renderHiddenKeysInfoPanel(guiGraphics);
        if (this.statusMessage != null) {
            long nowMs = Util.getMillis();
            float elapsed = nowMs - this.statusMessageStartMs;
            float totalDuration = this.statusMessageExpiry - this.statusMessageStartMs;
            float fadeIn = Math.min(1.0f, elapsed / 200.0f);
            fadeIn = 1.0f - (1.0f - fadeIn) * (1.0f - fadeIn);
            float fadeOutStart = totalDuration - 300.0f;
            float fadeOut = 1.0f;
            if (elapsed > fadeOutStart) {
                fadeOut = Math.max(0.0f, 1.0f - (elapsed - fadeOutStart) / 300.0f);
                fadeOut *= fadeOut;
            }
            float fadeAlpha = fadeIn * fadeOut;
            if (elapsed > totalDuration) {
                this.statusMessage = null;
            } else if (fadeAlpha > 0.02f) {
                int msgW = this.font.width((FormattedText)this.statusMessage);
                int msgX = (this.width - msgW) / 2;
                int msgY = this.height - 48;
                int padX = 6;
                int padY = 4;
                int boxX = msgX - padX;
                int boxY = msgY - padY;
                int boxW = msgW + padX * 2;
                Objects.requireNonNull(this.font);
                int boxH = 9 + padY * 2;
                int cr = 1;
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(0.0f, 0.0f, 400.0f);
                OverlayRenderHelper.blitBlurredBackground(guiGraphics, boxX, boxY, boxW, boxH, boxX, boxY, boxW, boxH, fadeAlpha);
                OverlayRenderHelper.fillRoundedRect(guiGraphics, boxX, boxY, boxW, boxH, cr, OverlayRenderHelper.withAlpha(OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.12f), KeyVisualStyle.panelAlpha() * fadeAlpha));
                OverlayRenderHelper.drawRoundedRectOutline(guiGraphics, boxX, boxY, boxW, boxH, cr, OverlayRenderHelper.withAlpha(KeyVisualStyle.boxBorder(), fadeAlpha), 1);
                guiGraphics.drawString(this.font, this.statusMessage, msgX, msgY, OverlayRenderHelper.withAlpha(KeyVisualStyle.boxText(), fadeAlpha), true);
                guiGraphics.pose().popPose();
            }
        }
        OverlayRenderHelper.setPanelBlurTarget(null, 0, 0);
        if (this.blurEffect == null && !this.bindingCacheRefreshInProgress && !this.geometryRefreshInProgress && !this.rendererPrewarmInProgress && KeybindAtlasClientConfig.backgroundBlurEnabled()) {
            this.loadBlurEffect();
        }
        if (_profiling) {
            this.profileAccumStatusMsg += System.nanoTime() - _pStatus;
        }
        if (_profiling) {
            this.profileAccumOverlays += System.nanoTime() - _pOverlays;
            this.profileAccumTotal += System.nanoTime() - _pTotal;
            ++this.profileFrameCount;
            if (this.profileFrameCount >= 120) {
                double div = (double)this.profileFrameCount * 1000000.0;
                LOGGER.info("[RenderProfile] frames={} scale={} | blur={} base={} conn={} capBlur={} boxes={} dyn={} overlays={} (debug={} legend={} edit={} super={} status={}) TOTAL={}", new Object[]{this.profileFrameCount, this.pixelScale(), String.format("%.2fms", (double)this.profileAccumBlur / div), String.format("%.2fms", (double)this.profileAccumBase / div), String.format("%.2fms", (double)this.profileAccumConnectors / div), String.format("%.2fms", (double)this.profileAccumCaptureBlur / div), String.format("%.2fms", (double)this.profileAccumBoxes / div), String.format("%.2fms", (double)this.profileAccumDynamic / div), String.format("%.2fms", (double)this.profileAccumOverlays / div), String.format("%.2fms", (double)this.profileAccumDebugOverlay / div), String.format("%.2fms", (double)this.profileAccumLegend / div), String.format("%.2fms", (double)this.profileAccumEditOverlay / div), String.format("%.2fms", (double)this.profileAccumSuperRender / div), String.format("%.2fms", (double)this.profileAccumStatusMsg / div), String.format("%.2fms", (double)this.profileAccumTotal / div)});
                this.profileFrameCount = 0;
                this.profileAccumBlur = 0L;
                this.profileAccumBase = 0L;
                this.profileAccumConnectors = 0L;
                this.profileAccumCaptureBlur = 0L;
                this.profileAccumBoxes = 0L;
                this.profileAccumDynamic = 0L;
                this.profileAccumOverlays = 0L;
                this.profileAccumTotal = 0L;
                this.profileAccumDebugOverlay = 0L;
                this.profileAccumLegend = 0L;
                this.profileAccumEditOverlay = 0L;
                this.profileAccumSuperRender = 0L;
                this.profileAccumStatusMsg = 0L;
            }
        }
    }

    private void renderBindingRefreshIndicator(GuiGraphics guiGraphics) {
        if (this.font == null) {
            return;
        }
        Component message = this.loadingProgressMessage();
        if (message == null) {
            return;
        }
        int msgW = this.font.width((FormattedText)message);
        int msgX = (this.width - msgW) / 2;
        int msgY = this.height - 68;
        int padX = 6;
        int padY = 4;
        int boxX = msgX - padX;
        int boxY = msgY - padY;
        int boxW = msgW + padX * 2;
        Objects.requireNonNull(this.font);
        int boxH = 9 + padY * 2;
        int cr = 1;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0f, 0.0f, 390.0f);
        OverlayRenderHelper.blitBlurredBackground(guiGraphics, boxX, boxY, boxW, boxH, boxX, boxY, boxW, boxH);
        OverlayRenderHelper.fillRoundedRect(guiGraphics, boxX, boxY, boxW, boxH, cr, OverlayRenderHelper.withAlpha(OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.12f), KeyVisualStyle.panelAlpha()));
        OverlayRenderHelper.drawRoundedRectOutline(guiGraphics, boxX, boxY, boxW, boxH, cr, KeyVisualStyle.boxBorder(), 1);
        guiGraphics.drawString(this.font, message, msgX, msgY, KeyVisualStyle.boxText(), true);
        guiGraphics.pose().popPose();
    }

    private Component loadingProgressMessage() {
        if (this.bindingCacheRefreshInProgress && this.bindingCacheRefreshTotalMappings > 0) {
            int percent = Math.min(79, Math.round((float)this.bindingCacheRefreshProcessedMappings * 79.0f / (float)Math.max(1, this.bindingCacheRefreshTotalMappings)));
            return AtlasText.translatable("ui.status.loading_bindings", percent);
        }
        if (this.geometryRefreshInProgress) {
            long elapsedMs = Math.max(0L, Util.getMillis() - this.geometryRefreshStartMs);
            int percent = Math.min(94, 80 + (int)(elapsedMs / 90L));
            return AtlasText.translatable("ui.status.preparing_layout", percent);
        }
        if (this.rendererPrewarmInProgress && this.rendererPrewarmTotalSteps > 0) {
            int percent = 95 + Math.min(4, Math.round((float)this.rendererPrewarmCompletedSteps * 4.0f / (float)Math.max(1, this.rendererPrewarmTotalSteps)));
            return AtlasText.translatable("ui.status.preparing_graphics", percent);
        }
        return null;
    }

    private void captureBlurBackground(GuiGraphics guiGraphics, float partialTick) {
        if (!this.shouldCapturePanelBlur()) {
            return;
        }
        this.ensurePanelBlurResources();
        if (this.panelBlurTarget == null || this.panelBlurChain == null) {
            return;
        }
        guiGraphics.flush();
        Minecraft mc = Minecraft.getInstance();
        int fbW = mc.getWindow().getWidth();
        int fbH = mc.getWindow().getHeight();
        GL30.glBindFramebuffer((int)36008, (int)mc.getMainRenderTarget().frameBufferId);
        GL30.glBindFramebuffer((int)36009, (int)this.panelBlurTarget.frameBufferId);
        GL30.glBlitFramebuffer((int)0, (int)0, (int)fbW, (int)fbH, (int)0, (int)0, (int)fbW, (int)fbH, (int)16384, (int)9728);
        mc.getMainRenderTarget().bindWrite(true);
        int passes = KeybindAtlasClientConfig.backgroundBlurStrength();
        for (int i = 0; i < passes; ++i) {
            this.panelBlurChain.process(partialTick);
        }
        mc.getMainRenderTarget().bindWrite(true);
        OverlayRenderHelper.setPanelBlurTarget((RenderTarget)this.panelBlurTarget, this.width, this.height);
    }

    private void renderScreenBackground(GuiGraphics guiGraphics) {
        if (this.isDebugMode) {
            guiGraphics.fill(0, 0, this.width, this.height, OverlayRenderHelper.opaque(OverlayRenderHelper.darken(KeyVisualStyle.keyboardFill(), 0.12f)));
            return;
        }
        if (this.blurEffect != null) {
            guiGraphics.fill(0, 0, this.width, this.height, -1073741824);
        } else {
            this.renderBackground(guiGraphics);
            guiGraphics.fill(0, 0, this.width, this.height, -1073741824);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void renderTransitionKeyboards(GuiGraphics guiGraphics, KeyboardRenderer renderer, int pixelScale, long now) {
        KeyboardLayout incoming;
        float transElapsed = (float)(now - this.transitionStartNanos) / 1000000.0f;
        boolean boxFadePhase = transElapsed < 150.0f;
        KeyboardLayout mainLayout = new KeyboardLayout(this.allKeys, this.keyboardMinX, this.keyboardMaxX, this.keyboardMinY, this.keyboardMaxY, this.keyboardHousingX, this.keyboardHousingY, this.keyboardHousingWidth, this.keyboardHousingHeight);
        KeyboardLayout outgoing = this.transitionToAux ? mainLayout : this.auxLayout;
        KeyboardLayout keyboardLayout = incoming = this.transitionToAux ? this.auxLayout : mainLayout;
        if (boxFadePhase) {
            float fadeProgress = this.easeOut(transElapsed / 150.0f);
            float boxAlpha = 1.0f - fadeProgress;
            if (this.transitionToAux) {
                this.renderKeyboardBase(guiGraphics, renderer, outgoing);
                this.renderConnectorLinesFaded(guiGraphics, renderer, now, boxAlpha);
                this.renderBoxesFaded(guiGraphics, renderer, now, boxAlpha);
            } else {
                List<KeyboardKey> prevButtons = this.allKeys;
                Map<KeyboardKey, BoxPosition> prevBoxPos = this.cachedBoxPositions;
                List<ConnectorGeometry> prevConn = this.cachedConnectorGeometry;
                int[] prevBounds = this.saveState();
                try {
                    this.ensureAuxBindingLayoutCache();
                    this.applyLayout(this.auxLayout);
                    this.cachedBoxPositions = this.cachedAuxBoxPositions;
                    this.cachedConnectorGeometry = this.cachedAuxConnectorGeometry;
                    this.renderKeyboardBase(guiGraphics, renderer, outgoing);
                    this.renderConnectorLinesFaded(guiGraphics, renderer, now, boxAlpha);
                    this.renderBoxesFaded(guiGraphics, renderer, now, boxAlpha);
                } finally {
                    this.restoreState(prevButtons, prevBoxPos, prevConn, prevBounds);
                }
            }
        } else {
            float slideProgress = this.easeInOut(Math.min(1.0f, (transElapsed - 150.0f) / 350.0f));
            int fullWidth = this.width * pixelScale;
            int slideAmount = Math.round((float)fullWidth * slideProgress);
            int dir = this.transitionToAux ? 1 : -1;
            int outgoingOffset = -dir * slideAmount;
            int incomingOffset = dir * (fullWidth - slideAmount);
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate((float)outgoingOffset, 0.0f, 0.0f);
            this.renderKeyboardBase(guiGraphics, renderer, outgoing);
            guiGraphics.pose().popPose();
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate((float)incomingOffset, 0.0f, 0.0f);
            this.renderKeyboardBase(guiGraphics, renderer, incoming);
            guiGraphics.pose().popPose();
        }
    }

    private void renderKeyboardBase(GuiGraphics guiGraphics, KeyboardRenderer renderer, KeyboardLayout layout) {
        if (layout == null) {
            return;
        }
        if (layout.housingWidth > 0 && layout.housingHeight > 0) {
            renderer.drawKeyboardHousing(guiGraphics, layout.housingX, layout.housingY, layout.housingWidth, layout.housingHeight);
        }
        if (layout.mouseDeviceBounds != null) {
            ArrayList<KeyboardKey> mouseKeys = new ArrayList<KeyboardKey>();
            for (KeyboardKey k2 : layout.keys) {
                if (!k2.isMouseKey) continue;
                mouseKeys.add(k2);
            }
            int[] mb = layout.mouseDeviceBounds;
            renderer.drawMouseDevice(guiGraphics, mb[0], mb[1], mb[2], mb[3], mouseKeys, k -> this.keyRenderStyle((KeyboardKey)k, false));
        }
        for (KeyboardKey button : layout.keys) {
            if (button.isMouseKey) continue;
            boolean hasBinding = this.bindingCache.hasBinding(button.glfwKey);
            renderer.drawKey(guiGraphics, button, this.keyRenderStyle(button, false), hasBinding);
        }
    }

    private void renderConnectorLinesFaded(GuiGraphics guiGraphics, KeyboardRenderer renderer, long now, float alpha) {
        if (alpha <= 0.01f) {
            return;
        }
        boolean alternatingLineColors = KeybindAtlasClientConfig.alternatingLineColorsEnabled();
        renderer.beginPolyLineBatch(guiGraphics);
        for (ConnectorGeometry geometry : this.cachedConnectorGeometry) {
            if (!this.isBindingVisible(geometry) || this.getFilteredBoxTextLayout((int)geometry.button.glfwKey, (boolean)false).rows.isEmpty()) continue;
            float elapsedMs = this.getBoxElapsedMs(geometry.button, now);
            float lineProgress = this.easeOut(Math.min(1.0f, Math.max(0.0f, (elapsedMs - 350.0f) / 220.0f)));
            int baseColor = alternatingLineColors && geometry.useDarkColor ? KeyVisualStyle.lineDefaultAlt() : KeyVisualStyle.lineDefault();
            int fadedColor = OverlayRenderHelper.withAlpha(baseColor, alpha);
            renderer.drawPolyLineProgress(guiGraphics, geometry.waypoints, fadedColor, lineProgress, geometry.totalLineLength);
        }
        renderer.endPolyLineBatch();
    }

    private void renderBoxesFaded(GuiGraphics guiGraphics, KeyboardRenderer renderer, long now, float alpha) {
        if (alpha <= 0.01f) {
            return;
        }
        for (ConnectorGeometry geometry : this.cachedConnectorGeometry) {
            if (!this.isBindingVisible(geometry)) continue;
            BoxTextLayout layout = this.getFilteredBoxTextLayout(geometry.button.glfwKey, false);
            if (layout.rows.isEmpty()) continue;
            StaticBoxEntry placement = this.resolveBoxPlacement(geometry, layout);
            renderer.drawDynamicBox(guiGraphics, placement.x, placement.y, layout, false, alpha, alpha);
        }
    }

    private void completeTransition(long now) {
        this.transitionActive = false;
        this.auxKeysActive = this.transitionToAux;
        this.debugIndex = -1;
        this.hoverProgressByKey.clear();
        this.hoveredBoxKey = null;
        this.boxAnimStart.clear();
        this.cachedVisibleAnimationKeys = null;
        if (this.auxKeysActive) {
            this.auxActivatedNanos = now;
            this.ensureAuxBindingLayoutCache();
            if (this.auxLayout != null) {
                int idx = 0;
                for (ConnectorGeometry geometry : this.cachedAuxConnectorGeometry) {
                    this.boxAnimStart.put(this.animationKey(geometry.button), now + (long)idx * 50000000L);
                    ++idx;
                }
            }
        } else {
            this.auxActivatedNanos = -1L;
            int idx = 0;
            for (ConnectorGeometry geometry : this.cachedConnectorGeometry) {
                this.boxAnimStart.put(this.animationKey(geometry.button), now + (long)idx * 50000000L);
                ++idx;
            }
        }
        this.markStaticLayerDirty();
        this.lastHoverAnimationNanos = -1L;
    }

    private void updateHoveredBoxKey(KeyboardRenderer renderer, long now) {
        int i;
        int previousHoveredGlfw = this.hoveredBoxKey != null ? this.hoveredBoxKey.glfwKey : -1;
        this.hoveredBoxKey = null;
        List<ConnectorGeometry> visible = this.frameVisibleGeometry;
        if (previousHoveredGlfw >= 0) {
            boolean previousKeyHovered;
            ConnectorGeometry previousGeometry = this.findVisibleGeometryByGlfw(visible, previousHoveredGlfw);
            boolean bl = previousKeyHovered = previousGeometry != null && previousGeometry.button.isHovered(this.hoveredKeyX, this.hoveredKeyY, this.pixelScale());
            if (previousGeometry != null && (previousKeyHovered || this.isMouseOverGeometryBox(renderer, previousGeometry, now, previousKeyHovered))) {
                this.hoveredBoxKey = previousGeometry.button;
                return;
            }
        }
        for (i = visible.size() - 1; i >= 0; --i) {
            ConnectorGeometry geometry = visible.get(i);
            if (!geometry.button.isHovered(this.hoveredKeyX, this.hoveredKeyY, this.pixelScale())) continue;
            this.hoveredBoxKey = geometry.button;
            return;
        }
        for (i = visible.size() - 1; i >= 0; --i) {
            boolean keyHovered;
            ConnectorGeometry geometry = visible.get(i);
            if (!this.isMouseOverGeometryBox(renderer, geometry, now, keyHovered = geometry.button.isHovered(this.hoveredKeyX, this.hoveredKeyY, this.pixelScale()))) continue;
            this.hoveredBoxKey = geometry.button;
            return;
        }
    }

    private ConnectorGeometry findVisibleGeometryByGlfw(List<ConnectorGeometry> visible, int glfwKey) {
        for (ConnectorGeometry geometry : visible) {
            if (geometry.button.glfwKey != glfwKey) continue;
            return geometry;
        }
        return null;
    }

    private boolean isMouseOverGeometryBox(KeyboardRenderer renderer, ConnectorGeometry geometry, long now, boolean hovered) {
        boolean preserveExpandedHover;
        BoxPosition dynamicBounds = this.currentDynamicBoxBounds(geometry, now, hovered);
        if (dynamicBounds != null && renderer.isMouseInBox(this.hoveredKeyX, this.hoveredKeyY, dynamicBounds)) {
            return true;
        }
        BoxTextLayout compactLayout = this.getFilteredBoxTextLayout(geometry.button.glfwKey, false);
        StaticBoxEntry compactPlacement = this.resolveBoxPlacement(geometry, compactLayout);
        if (this.isMouseOverPlacement(renderer, compactPlacement)) {
            return true;
        }
        BoxTextLayout expandedLayout = this.getFilteredBoxTextLayout(geometry.button.glfwKey, true);
        float currentHoverProgress = this.hoverProgress(geometry.button);
        boolean bl = preserveExpandedHover = hovered || currentHoverProgress > 0.01f;
        if (preserveExpandedHover) {
            BoxTextLayout transitionLayout;
            float visualProgress;
            StaticBoxEntry expandedPlacement = this.resolveBoxPlacement(geometry, expandedLayout);
            float f = visualProgress = hovered ? Math.max(currentHoverProgress, 0.01f) : this.hoverVisualProgress(geometry.button, currentHoverProgress, false);
            if (visualProgress >= 0.99f) {
                transitionLayout = expandedLayout;
            } else if (visualProgress <= 0.01f) {
                transitionLayout = compactLayout;
            } else {
                transitionLayout = this.interpolateHoverLayout(compactLayout, expandedLayout, visualProgress);
            }
            if (transitionLayout != compactLayout && this.isMouseOverPlacement(renderer, this.resolveBoxPlacement(geometry, transitionLayout))) {
                return true;
            }
            if (this.isMouseOverPlacement(renderer, expandedPlacement)) {
                return true;
            }
        }
        return false;
    }

    private boolean isMouseOverPlacement(KeyboardRenderer renderer, StaticBoxEntry placement) {
        return renderer.isMouseInBox(this.hoveredKeyX, this.hoveredKeyY, new BoxPosition(placement.x, placement.y, 0, 0, placement.layout.dimensions.width, placement.layout.dimensions.height));
    }

    private BoxPosition currentDynamicBoxBounds(ConnectorGeometry geometry, long now, boolean hovered) {
        int slideX;
        int slideY;
        boolean settled;
        BoxTextLayout compactLayout = this.getFilteredBoxTextLayout(geometry.button.glfwKey, false);
        float currentHoverProgress = this.hoverProgress(geometry.button);
        float elapsedMs = this.getBoxElapsedMs(geometry.button, now);
        boolean bl = settled = elapsedMs >= 570.0f;
        if (settled && currentHoverProgress <= 0.01f) {
            return null;
        }
        float boxAlpha = this.easeOut(Math.min(1.0f, elapsedMs / 350.0f));
        int slidePixels = 8 * this.pixelScale();
        if (geometry.boxLeft) {
            slideX = Math.round((1.0f - boxAlpha) * (float)slidePixels);
        } else if (geometry.boxRight) {
            slideX = -Math.round((1.0f - boxAlpha) * (float)slidePixels);
        } else {
            slideX = 0;
        }
        if (geometry.boxAbove) {
            slideY = Math.round((1.0f - boxAlpha) * (float)slidePixels);
        } else if (geometry.boxBelow) {
            slideY = -Math.round((1.0f - boxAlpha) * (float)slidePixels);
        } else {
            slideY = 0;
        }
        BoxTextLayout expandedLayout = this.getFilteredBoxTextLayout(geometry.button.glfwKey, true);
        float visualProgress = this.hoverVisualProgress(geometry.button, currentHoverProgress, hovered);
        BoxTextLayout layout = visualProgress <= 0.01f ? compactLayout : (visualProgress >= 0.99f ? expandedLayout : this.interpolateHoverLayout(compactLayout, expandedLayout, visualProgress));
        StaticBoxEntry placement = this.resolveBoxPlacement(geometry, layout);
        return new BoxPosition(placement.x + slideX, placement.y + slideY, 0, 0, layout.dimensions.width, layout.dimensions.height);
    }

    private void ensureRenderer() {
        if (this.minecraft == null || this.font == null) {
            this.renderer = null;
            return;
        }
        if (sharedRenderer == null || !sharedRenderer.matches(this.minecraft, this.font, this.pixelScale())) {
            this.disposeRenderer();
            sharedRenderer = new KeyboardRenderer(this.minecraft, this.font, this.pixelScale());
            this.markStaticLayerDirty();
        }
        this.renderer = sharedRenderer;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void disposeRenderer() {
        if (sharedRenderer != null) {
            sharedRenderer.close();
            sharedRenderer = null;
        }
        Class<KeyboardScreen> clazz = KeyboardScreen.class;
        synchronized (KeyboardScreen.class) {
            sharedRendererWarmKeys.clear();
            // ** MonitorExit[var1_1] (shouldn't be in output)
            this.renderer = null;
            return;
        }
    }

    private void detachRenderer() {
        this.renderer = null;
    }

    private void ensureAuxLayout() {
        if (this.auxLayout == null || this.auxLayout.keys.isEmpty()) {
            this.auxLayout = KeyboardLayouts.buildAuxiliaryKeysLayout(this.width, this.height, this.pixelScale());
            this.clearAuxBindingLayoutCache();
            this.auxStaticLayerPlan = StaticLayerPlan.empty();
            this.auxStaticSettledBoxKeys = List.of();
        }
    }

    private List<KeyboardKey> collectKeysWithBindings(List<KeyboardKey> keys) {
        return this.collectVisibleKeysWithBindings(keys);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void ensureAuxBindingLayoutCache() {
        this.ensureAuxLayout();
        if (this.bindingCacheRefreshInProgress || this.geometryRefreshInProgress || this.auxBindingLayoutCached || this.auxLayout == null) {
            return;
        }
        List<KeyboardKey> prevButtons = this.allKeys;
        Map<KeyboardKey, BoxPosition> prevBoxPos = this.cachedBoxPositions;
        List<ConnectorGeometry> prevConn = this.cachedConnectorGeometry;
        int[] prevBounds = this.saveState();
        try {
            this.applyLayout(this.auxLayout);
            this.auxVisibleBindingBoxCount = this.countVisibleBindingBoxes(this.auxLayout.keys);
            List<KeyboardKey> auxKeysWithBindings = this.collectKeysWithBindings(this.auxLayout.keys);
            if (auxKeysWithBindings.isEmpty()) {
                this.cachedBoxPositions = new LinkedHashMap<KeyboardKey, BoxPosition>();
                this.cachedConnectorGeometry = List.of();
            } else {
                this.buildLayoutGeometry(auxKeysWithBindings);
            }
            this.cachedAuxBoxPositions = this.cachedBoxPositions;
            this.cachedAuxConnectorGeometry = this.cachedConnectorGeometry;
            this.auxBindingLayoutCached = true;
        } finally {
            this.restoreState(prevButtons, prevBoxPos, prevConn, prevBounds);
        }
    }

    private int[] saveState() {
        return new int[]{this.keyboardMinX, this.keyboardMaxX, this.keyboardMinY, this.keyboardMaxY, this.keyboardHousingX, this.keyboardHousingY, this.keyboardHousingWidth, this.keyboardHousingHeight};
    }

    private void applyLayout(KeyboardLayout layout) {
        this.allKeys = layout.keys;
        this.keyboardMinX = layout.minX;
        this.keyboardMaxX = layout.maxX;
        this.keyboardMinY = layout.minY;
        this.keyboardMaxY = layout.maxY;
        this.keyboardHousingX = layout.housingX;
        this.keyboardHousingY = layout.housingY;
        this.keyboardHousingWidth = layout.housingWidth;
        this.keyboardHousingHeight = layout.housingHeight;
    }

    private void restoreState(List<KeyboardKey> prevButtons, Map<KeyboardKey, BoxPosition> prevBoxPos, List<ConnectorGeometry> prevConn, int[] prevBounds) {
        this.allKeys = prevButtons;
        this.cachedBoxPositions = prevBoxPos;
        this.cachedConnectorGeometry = prevConn;
        this.keyboardMinX = prevBounds[0];
        this.keyboardMaxX = prevBounds[1];
        this.keyboardMinY = prevBounds[2];
        this.keyboardMaxY = prevBounds[3];
        this.keyboardHousingX = prevBounds[4];
        this.keyboardHousingY = prevBounds[5];
        this.keyboardHousingWidth = prevBounds[6];
        this.keyboardHousingHeight = prevBounds[7];
    }

    private void buildLayoutGeometry(List<KeyboardKey> keysWithBindings) {
        SequentialGeometryResult geometry = KeyboardScreen.buildSequentialGeometry(this.width, this.height, this.pixelScale(), this.currentGeometryLayout(), keysWithBindings, this.collectKeysWithAnyBindings(this.allKeys), glfw -> this.getFilteredBoxTextLayout((int)glfw, false), this.isDebugMode, () -> false);
        this.cachedBoxPositions = new LinkedHashMap<KeyboardKey, BoxPosition>(geometry.boxPositions);
        this.cachedConnectorGeometry = geometry.connectorGeometry;
    }

    private KeyboardLayout currentGeometryLayout() {
        return new KeyboardLayout(this.allKeys, this.keyboardMinX, this.keyboardMaxX, this.keyboardMinY, this.keyboardMaxY, this.keyboardHousingX, this.keyboardHousingY, this.keyboardHousingWidth, this.keyboardHousingHeight, this.isCurrentAuxLayoutActive() && this.auxLayout != null ? this.auxLayout.mouseDeviceBounds : null);
    }

    private int[] auxToggleButtonBounds(int pixelScale) {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int btnW = 12;
        int btnH = Math.max(40, Math.max(1, this.keyboardHousingHeight / Math.max(1, this.pixelScale())));
        int btnXUn = this.auxKeysActive ? 6 : this.width - btnW - 6;
        int btnYUn = centerY - btnH / 2;
        return new int[]{OverlayRenderHelper.scaleX(btnXUn, centerX, pixelScale), OverlayRenderHelper.scaleY(btnYUn, centerY, pixelScale), btnW * pixelScale, btnH * pixelScale};
    }

    private void prepareVisibleAnimations(long now) {
        if (!this.animationsEnabled()) {
            this.boxAnimStart.clear();
            return;
        }
        List<ConnectorGeometry> visible = this.frameVisibleGeometry;
        if (visible.isEmpty()) {
            return;
        }
        boolean firstBatch = true;
        int newCount = 0;
        int n = visible.size();
        for (int i = 0; i < n; ++i) {
            int animKey = this.animationKey(visible.get((int)i).button);
            if (this.boxAnimStart.containsKey(animKey)) {
                firstBatch = false;
                continue;
            }
            ++newCount;
        }
        if (newCount == 0) {
            return;
        }
        int visibleIndex = 0;
        int n2 = visible.size();
        for (int i = 0; i < n2; ++i) {
            ConnectorGeometry geometry = visible.get(i);
            int animKey = this.animationKey(geometry.button);
            if (!this.boxAnimStart.containsKey(animKey)) {
                this.boxAnimStart.put(animKey, now + (firstBatch ? (long)visibleIndex * 50000000L : 0L));
            }
            ++visibleIndex;
        }
    }

    private void ensureStaticLayerPlan(long now, boolean isAux) {
        ConnectorGeometry geometry;
        int i;
        int n;
        StaticLayerPlan prevPlan;
        List<ConnectorGeometry> visible = this.frameVisibleGeometry;
        int settledCount = 0;
        int n2 = visible.size();
        for (int i2 = 0; i2 < n2; ++i2) {
            ConnectorGeometry geometry2 = visible.get(i2);
            if (!this.isBoxSettled(geometry2.button, now) || !(this.hoverProgress(geometry2.button) <= 0.01f)) continue;
            ++settledCount;
        }
        List<Integer> prevSettledKeys = isAux ? this.auxStaticSettledBoxKeys : this.staticSettledBoxKeys;
        StaticLayerPlan staticLayerPlan = prevPlan = isAux ? this.auxStaticLayerPlan : this.staticLayerPlan;
        if (settledCount == prevSettledKeys.size() && !prevPlan.isEmpty()) {
            boolean match = true;
            int idx = 0;
            n = visible.size();
            for (i = 0; i < n && match; ++i) {
                geometry = visible.get(i);
                if (!this.isBoxSettled(geometry.button, now) || !(this.hoverProgress(geometry.button) <= 0.01f)) continue;
                if (idx >= prevSettledKeys.size() || prevSettledKeys.get(idx).intValue() != this.animationKey(geometry.button)) {
                    match = false;
                }
                ++idx;
            }
            if (match) {
                return;
            }
        }
        ArrayList<Integer> settledKeys = new ArrayList<Integer>(settledCount);
        ArrayList<StaticBoxEntry> settledBoxes = new ArrayList<StaticBoxEntry>(settledCount);
        n = visible.size();
        for (i = 0; i < n; ++i) {
            geometry = visible.get(i);
            if (!this.isBoxSettled(geometry.button, now) || this.hoverProgress(geometry.button) > 0.01f) continue;
            BoxTextLayout layout = this.getFilteredBoxTextLayout(geometry.button.glfwKey, false);
            settledKeys.add(this.animationKey(geometry.button));
            settledBoxes.add(new StaticBoxEntry(geometry.boxPos.boxX + geometry.nudgeX, geometry.boxPos.boxY + geometry.nudgeY, layout, this.legendCategoryIdForKey(geometry.button)));
        }
        ArrayList<StaticKeyEntry> keyEntries = new ArrayList<StaticKeyEntry>(this.allKeys.size());
        for (KeyboardKey button : this.allKeys) {
            boolean hasBinding = this.bindingCache.hasBinding(button.glfwKey);
            keyEntries.add(new StaticKeyEntry(button, hasBinding, this.keyRenderStyle(button, false)));
        }
        int[] mouseDeviceBounds = isAux && this.auxLayout != null ? this.auxLayout.mouseDeviceBounds : null;
        StaticLayerPlan newPlan = new StaticLayerPlan(this.keyboardHousingX, this.keyboardHousingY, this.keyboardHousingWidth, this.keyboardHousingHeight, mouseDeviceBounds, keyEntries, settledBoxes);
        if (isAux) {
            this.auxStaticLayerPlan = newPlan;
            this.auxStaticSettledBoxKeys = List.copyOf(settledKeys);
        } else {
            this.staticLayerPlan = newPlan;
            this.staticSettledBoxKeys = List.copyOf(settledKeys);
        }
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int visible;
        int totalRows;
        int maxStart;
        if (this.hiddenKeysModeActive && this.categoryPanel != null && this.categoryPanel.isPointOverPanel((int)mouseX, (int)mouseY, this.categoryPanelEntries())) {
            int dir = delta > 0.0 ? -1 : 1;
            this.categoryPanel.scroll(dir, this.categoryPanelEntries());
            return true;
        }
        if (this.editModeState.isActive() && this.unassignedPanel != null && this.unassignedPanel.panelProgress() > 0.0f && this.unassignedPanel.isPointOverPanel((int)mouseX, (int)mouseY, this.unassignedByMod)) {
            int dir = (int)Math.signum(delta);
            this.unassignedPanel.scroll(dir);
            return true;
        }
        if (this.modFilterOpen && this.cachedLegendOverlay != null && this.cachedLegendOverlay.isPointOverModFilter((int)mouseX, (int)mouseY, this.font, this.modFilterOpen, this.easeInOut(this.modFilterPanelProgress)) && this.modSources != null && !this.modSources.isEmpty() && (maxStart = Math.max(0, (totalRows = KeyboardLegendOverlay.displayRowCount(this.modSources, this.modExpanded, this.bindingsByMod, this.modExpandProgress)) - (visible = 8))) > 0) {
            int dir = (int)Math.signum(delta);
            this.modPanelScroll = Math.max(0, Math.min(maxStart, this.modPanelScroll - dir));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0) {
            if (this.editModeState.isActive() && this.unassignedPanel != null && this.unassignedPanel.dragScrollbarTo((int)mouseY, this.unassignedByMod)) {
                return true;
            }
            if (!this.isDebugMode && this.cachedLegendOverlay != null && this.font != null) {
                int updatedScroll = this.cachedLegendOverlay.dragScrollbarTo((int)mouseY, this.font, this.modSources, this.modExpanded, this.bindingsByMod, this.modExpandProgress, this.modPanelScroll, this.easeInOut(this.modFilterPanelProgress));
                if (this.cachedLegendOverlay.isDraggingScrollbar()) {
                    this.modPanelScroll = updatedScroll;
                    return true;
                }
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean handled = false;
        if (button == 0) {
            if (this.unassignedPanel != null && this.unassignedPanel.isDraggingScrollbar()) {
                this.unassignedPanel.endScrollbarDrag();
                handled = true;
            }
            if (this.cachedLegendOverlay != null && this.cachedLegendOverlay.isDraggingScrollbar()) {
                this.cachedLegendOverlay.endScrollbarDrag();
                handled = true;
            }
        }
        return handled || super.mouseReleased(mouseX, mouseY, button);
    }

    private void renderStaticLayerBase(GuiGraphics guiGraphics, KeyboardRenderer renderer, StaticLayerPlan plan) {
        if (plan == null || plan.isEmpty()) {
            return;
        }
        renderer.drawKeyboardHousing(guiGraphics, plan.housingX, plan.housingY, plan.housingWidth, plan.housingHeight);
        ArrayList<KeyboardKey> mouseKeys = new ArrayList<KeyboardKey>();
        HashMap<Integer, KeyboardRenderer.KeyRenderStyle> mouseStyles = new HashMap<Integer, KeyboardRenderer.KeyRenderStyle>();
        for (StaticKeyEntry key2 : plan.keys) {
            float alpha = this.legendAlphaForKey(key2.button);
            if (key2.button.isMouseKey) {
                mouseKeys.add(key2.button);
                mouseStyles.put(key2.button.glfwKey, this.fadedMouseStyle(key2.style, alpha));
                continue;
            }
            renderer.drawKey(guiGraphics, key2.button, key2.style, key2.hasBinding, alpha);
        }
        if (plan.mouseDeviceBounds != null && !mouseKeys.isEmpty()) {
            int[] bounds = plan.mouseDeviceBounds;
            renderer.drawMouseDevice(guiGraphics, bounds[0], bounds[1], bounds[2], bounds[3], mouseKeys, key -> mouseStyles.getOrDefault(key.glfwKey, this.keyRenderStyle((KeyboardKey)key, false)));
        }
    }

    private void renderStaticLayerBoxes(GuiGraphics guiGraphics, KeyboardRenderer renderer, StaticLayerPlan plan) {
        if (plan == null || plan.boxes.isEmpty()) {
            return;
        }
        for (StaticBoxEntry box : plan.boxes) {
            float alpha = this.legendAlphaForCategoryId(box.legendCategoryId);
            renderer.drawDynamicBox(guiGraphics, box.x, box.y, box.layout, false, alpha, alpha);
        }
    }

    private void renderHoveredKeys(GuiGraphics guiGraphics, KeyboardRenderer renderer) {
        boolean anyMouseHovered = false;
        for (KeyboardKey button : this.allKeys) {
            boolean hasBinding = this.bindingCache.hasBinding(button.glfwKey);
            if (!hasBinding || this.isBindingHidden(button) || !this.isButtonHovered(button)) continue;
            if (button.isMouseKey) {
                anyMouseHovered = true;
                continue;
            }
            renderer.drawKey(guiGraphics, button, this.keyRenderStyle(button, true), true, this.legendAlphaForKey(button));
        }
        if (anyMouseHovered) {
            KeyboardLayout activeLayout;
            KeyboardLayout keyboardLayout = activeLayout = this.auxKeysActive ? this.auxLayout : null;
            if (activeLayout != null && activeLayout.mouseDeviceBounds != null) {
                ArrayList<KeyboardKey> mouseKeys = new ArrayList<KeyboardKey>();
                for (KeyboardKey k2 : this.allKeys) {
                    if (!k2.isMouseKey) continue;
                    mouseKeys.add(k2);
                }
                int[] mb = activeLayout.mouseDeviceBounds;
                renderer.drawMouseDevice(guiGraphics, mb[0], mb[1], mb[2], mb[3], mouseKeys, k -> this.fadedMouseStyle(this.keyRenderStyle((KeyboardKey)k, this.isButtonHovered((KeyboardKey)k)), this.legendAlphaForKey((KeyboardKey)k)));
            }
        }
    }

    private void renderConnectorLines(GuiGraphics guiGraphics, KeyboardRenderer renderer, long now) {
        List<ConnectorGeometry> visible = this.frameVisibleGeometry;
        if (visible.isEmpty()) {
            return;
        }
        boolean alternatingLineColors = KeybindAtlasClientConfig.alternatingLineColorsEnabled();
        renderer.beginPolyLineBatch(guiGraphics);
        int n = visible.size();
        for (int i = 0; i < n; ++i) {
            ConnectorGeometry geometry = visible.get(i);
            boolean hovered = this.isButtonHovered(geometry.button);
            float elapsedMs = this.getBoxElapsedMs(geometry.button, now);
            float lineProgress = this.easeOut(Math.min(1.0f, Math.max(0.0f, (elapsedMs - 350.0f) / 220.0f)));
            float alpha = this.legendAlphaForKey(geometry.button);
            int lineColor = hovered ? KeyVisualStyle.lineHover() : (alternatingLineColors && geometry.useDarkColor ? KeyVisualStyle.lineDefaultAlt() : KeyVisualStyle.lineDefault());
            renderer.drawPolyLineProgress(guiGraphics, geometry.waypoints, OverlayRenderHelper.withAlpha(lineColor, alpha), lineProgress, geometry.totalLineLength);
        }
        renderer.endPolyLineBatch();
    }

    private void renderDynamicBoxes(GuiGraphics guiGraphics, KeyboardRenderer renderer, long now) {
        int slidePixels = 8 * this.pixelScale();
        this.deferredHoveredEntry = null;
        DynamicBoxEntry hoveredEntry = null;
        List<ConnectorGeometry> visible = this.frameVisibleGeometry;
        int n = visible.size();
        for (int i = 0; i < n; ++i) {
            float textHoverAlpha;
            int slideX;
            int slideY;
            boolean settled;
            ConnectorGeometry geometry = visible.get(i);
            BoxTextLayout compactLayout = this.getFilteredBoxTextLayout(geometry.button.glfwKey, false);
            float legendAlpha = this.legendAlphaForKey(geometry.button);
            boolean hovered = this.isButtonHovered(geometry.button);
            float hoverProgress = this.hoverProgress(geometry.button);
            float hoverVisualProgress = this.hoverVisualProgress(geometry.button, hoverProgress, hovered);
            float elapsedMs = this.getBoxElapsedMs(geometry.button, now);
            boolean bl = settled = elapsedMs >= 570.0f;
            if (settled && hoverProgress <= 0.01f) continue;
            float boxAlpha = this.easeOut(Math.min(1.0f, elapsedMs / 350.0f));
            float baseTextAlpha = this.easeOut(Math.min(1.0f, Math.max(0.0f, (elapsedMs - 350.0f) / 200.0f)));
            if (geometry.boxLeft) {
                slideX = Math.round((1.0f - boxAlpha) * (float)slidePixels);
            } else if (geometry.boxRight) {
                slideX = -Math.round((1.0f - boxAlpha) * (float)slidePixels);
            } else {
                slideX = 0;
            }
            if (geometry.boxAbove) {
                slideY = Math.round((1.0f - boxAlpha) * (float)slidePixels);
            } else if (geometry.boxBelow) {
                slideY = -Math.round((1.0f - boxAlpha) * (float)slidePixels);
            } else {
                slideY = 0;
            }
            BoxTextLayout expandedLayout = this.getFilteredBoxTextLayout(geometry.button.glfwKey, true);
            BoxTextLayout layout = hoverVisualProgress <= 0.01f ? compactLayout : (hoverVisualProgress >= 0.99f ? expandedLayout : this.interpolateHoverLayout(compactLayout, expandedLayout, hoverVisualProgress));
            StaticBoxEntry placement = this.resolveBoxPlacement(geometry, layout);
            int drawX = placement.x + slideX;
            int drawY = placement.y + slideY;
            if (hoverVisualProgress <= 0.01f) {
                textHoverAlpha = 1.0f;
            } else if (!hovered) {
                textHoverAlpha = Math.max(0.0f, hoverVisualProgress * 2.5f - 1.5f);
                textHoverAlpha *= textHoverAlpha;
            } else if (hoverVisualProgress >= 0.99f) {
                textHoverAlpha = 1.0f;
            } else {
                textHoverAlpha = Math.max(0.0f, hoverVisualProgress * 2.5f - 1.5f);
                textHoverAlpha *= textHoverAlpha;
            }
            float textAlpha = baseTextAlpha * textHoverAlpha * legendAlpha;
            float effectiveBoxAlpha = boxAlpha * legendAlpha;
            if (hovered) {
                hoveredEntry = new DynamicBoxEntry(drawX, drawY, layout, true, effectiveBoxAlpha, textAlpha);
                continue;
            }
            if (hoverProgress > 0.01f) {
                renderer.drawDynamicBox(guiGraphics, drawX, drawY, layout, false, effectiveBoxAlpha, textAlpha);
                continue;
            }
            renderer.drawDynamicBox(guiGraphics, drawX, drawY, layout, false, effectiveBoxAlpha, textAlpha);
        }
        this.deferredHoveredEntry = hoveredEntry;
    }

    private void drawEditButtons(GuiGraphics guiGraphics, KeyboardRenderer renderer, int boxX, int boxY, BoxTextLayout layout) {
        int scale = this.pixelScale();
        int boxTextColor = KeyVisualStyle.boxText();
        this.editPenHoveredIndex = -1;
        int assignIndex = 0;
        int btnPad = 2 * scale;
        for (BoxTextRow row : layout.rows) {
            int btnY;
            if (row.kind != BoxTextRow.Kind.TEXT || row.color != boxTextColor) continue;
            int btnH = Math.min(row.height, row.height);
            int btnW = btnH;
            int btnX = boxX + layout.dimensions.width - btnW - btnPad;
            boolean btnHovered = OverlayRenderHelper.isMouseOver(this.hoveredKeyX, this.hoveredKeyY, btnX, btnY = boxY + row.yOffset, btnW, btnH, scale);
            if (btnHovered) {
                this.editPenHoveredIndex = assignIndex;
            }
            int borderColor = OverlayRenderHelper.withAlpha(KeyVisualStyle.boxBorder(), btnHovered ? 1.0f : 0.5f);
            int bgColor = OverlayRenderHelper.withAlpha(btnHovered ? KeyVisualStyle.boxHoverFill() : KeyVisualStyle.boxFill(), 0.9f);
            guiGraphics.fill(btnX, btnY, btnX + btnW, btnY + btnH, bgColor);
            OverlayRenderHelper.drawRectOutline(guiGraphics, btnX, btnY, btnW, btnH, borderColor, scale);
            ++assignIndex;
        }
    }

    private String getAssignmentLabelAtPenIndex(int glfwKey, int penIndex) {
        BoxTextLayout layout = this.getFilteredBoxTextLayout(glfwKey, true);
        int boxTextColor = KeyVisualStyle.boxText();
        int idx = 0;
        for (BoxTextRow row : layout.rows) {
            if (row.kind != BoxTextRow.Kind.TEXT || row.color != boxTextColor) continue;
            if (idx == penIndex) {
                return row.text;
            }
            ++idx;
        }
        return null;
    }

    private void renderDebugGeometry(GuiGraphics guiGraphics) {
        if (!this.isDebugMode) {
            return;
        }
        ConnectorGeometry focused = this.focusedDebugGeometry();
        if (focused == null) {
            return;
        }
        int scale = this.pixelScale();
        for (ConnectorGeometry geometry : this.cachedConnectorGeometry) {
            if (!this.isBindingVisible(geometry)) continue;
            int color = geometry == focused ? -797349 : 1726179946;
            OverlayRenderHelper.drawRectOutline(guiGraphics, geometry.boxPos.boxX + geometry.nudgeX, geometry.boxPos.boxY + geometry.nudgeY, geometry.boxPos.boxWidth, geometry.boxPos.boxHeight, color, scale);
        }
        OverlayRenderHelper.drawRectOutline(guiGraphics, focused.button.x, focused.button.y, focused.button.width, focused.button.height, -10759181, scale);
        int i = 0;
        while (i + 1 < focused.waypoints.length) {
            int x = focused.waypoints[i];
            int y = focused.waypoints[i + 1];
            int size = Math.max(3 * scale, 4);
            guiGraphics.fill(x - size / 2, y - size / 2, x + (size + 1) / 2, y + (size + 1) / 2, -2893);
            this.drawDebugLabel(guiGraphics, Integer.toString(i / 2), x + 2 * scale, y - 4 * scale, -2893, 0.55f);
            i += 2;
        }
        BoxTextLayout compactLayout = this.getFilteredBoxTextLayout(focused.button.glfwKey, false);
        int boxX = focused.boxPos.boxX + focused.nudgeX;
        int boxY = focused.boxPos.boxY + focused.nudgeY;
        ArrayList<String> lines = new ArrayList<String>();
        lines.add("DBG " + (focused.bindingIndex + 1) + " " + focused.button.label);
        lines.add("screen " + this.screenResolutionString());
        lines.add("key  " + this.rectString(focused.button.x, focused.button.y, focused.button.width, focused.button.height));
        lines.add("box  " + this.rectString(boxX, boxY, focused.boxPos.boxWidth, focused.boxPos.boxHeight));
        lines.add("end  (" + focused.boxPos.lineEndX + "," + focused.boxPos.lineEndY + ") nudge(" + focused.nudgeX + "," + focused.nudgeY + ")");
        lines.add("text " + compactLayout.dimensions.width + "x" + compactLayout.dimensions.height);
        lines.add("path " + this.waypointString(focused.waypoints));
        this.drawDebugPanel(guiGraphics, lines);
    }

    private ConnectorGeometry focusedDebugGeometry() {
        List<ConnectorGeometry> activeGeometry = this.activeConnectorGeometryList();
        if (activeGeometry.isEmpty()) {
            return null;
        }
        if (this.debugIndex >= 0) {
            for (ConnectorGeometry geometry : activeGeometry) {
                if (geometry.bindingIndex != this.debugIndex) continue;
                return geometry;
            }
        }
        if (this.hoveredBoxKey != null) {
            for (ConnectorGeometry geometry : activeGeometry) {
                if (geometry.button != this.hoveredBoxKey) continue;
                return geometry;
            }
        }
        for (ConnectorGeometry geometry : activeGeometry) {
            if (!this.isBindingVisible(geometry)) continue;
            return geometry;
        }
        return null;
    }

    private void drawDebugPanel(GuiGraphics guiGraphics, List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        int scale = this.pixelScale();
        int maxWidth = 0;
        for (String line : lines) {
            maxWidth = Math.max(maxWidth, Math.round((float)this.font.width(line) * 0.8f));
        }
        Objects.requireNonNull(this.font);
        int textHeight = Math.max(1, Math.round(9.0f * 0.8f));
        int width = (8 + maxWidth) * scale;
        int height = (8 + lines.size() * textHeight + Math.max(0, lines.size() - 1) * 2) * scale;
        int x = this.sx(6);
        int y = this.sy(this.height - (8 + lines.size() * textHeight + Math.max(0, lines.size() - 1) * 2) - 6);
        guiGraphics.fill(x, y, x + width, y + height, OverlayRenderHelper.withAlpha(OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.12f), 0.8f));
        OverlayRenderHelper.drawRectOutline(guiGraphics, x, y, width, height, KeyVisualStyle.boxBorder(), scale);
        for (int i = 0; i < lines.size(); ++i) {
            int lineY = y + (4 + i * (textHeight + 2)) * scale;
            this.drawDebugLabel(guiGraphics, lines.get(i), x + 4 * scale, lineY, KeyVisualStyle.boxText(), 0.8f);
        }
    }

    private void drawDebugLabel(GuiGraphics guiGraphics, String text, int x, int y, int color, float scaleMultiplier) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((float)x, (float)y, 0.0f);
        float labelScale = (float)this.pixelScale() * scaleMultiplier;
        guiGraphics.pose().scale(labelScale, labelScale, 1.0f);
        guiGraphics.drawString(this.font, text, 0, 0, color, false);
        guiGraphics.pose().popPose();
    }

    private int sx(int x) {
        return OverlayRenderHelper.scaleX(x, this.width / 2, this.pixelScale());
    }

    private int sy(int y) {
        return OverlayRenderHelper.scaleY(y, this.height / 2, this.pixelScale());
    }

    private String screenResolutionString() {
        if (this.minecraft == null) {
            return this.width + "x" + this.height + " gui @" + this.pixelScale() + "x";
        }
        int windowWidth = this.minecraft.getWindow().getWidth();
        int windowHeight = this.minecraft.getWindow().getHeight();
        return windowWidth + "x" + windowHeight + " win, " + this.width + "x" + this.height + " gui @" + this.pixelScale() + "x";
    }

    private Path debugLogDirectory() {
        if (this.minecraft == null) {
            return Path.of("dinokeybind-debug", new String[0]);
        }
        return this.minecraft.gameDirectory.toPath().resolve("dinokeybind-debug");
    }

    private void dumpDebugLog() {
        this.ensureBindingLayoutCache();
        Path directory = this.debugLogDirectory();
        try {
            Files.createDirectories(directory, new FileAttribute[0]);
            String fileName = "dinokeybind-debug-" + LocalDateTime.now().format(DEBUG_LOG_TIMESTAMP) + ".txt";
            Path file = directory.resolve(fileName);
            Files.writeString(file, (CharSequence)this.buildDebugLog(), StandardCharsets.UTF_8, new OpenOption[0]);
            this.pruneOldDebugLogs(directory, 5);
            this.showStatusMessage(this.debugOverlayMessage("ui.status.debug_log_saved", file.getFileName().toString()));
        } catch (IOException exception) {
            this.showStatusMessage(this.debugOverlayMessage("ui.status.debug_log_failed", new Object[0]));
        }
    }

    private void pruneOldDebugLogs(Path directory, int maxLogs) {
        if (maxLogs <= 0) {
            return;
        }
        try (Stream<Path> files = Files.list(directory);){
            List<Path> logFiles = files.filter(path -> {
                String name = path.getFileName().toString();
                return name.startsWith("dinokeybind-debug-") && name.endsWith(".txt");
            }).sorted((a, b) -> b.getFileName().toString().compareTo(a.getFileName().toString())).toList();
            for (int index = maxLogs; index < logFiles.size(); ++index) {
                Files.deleteIfExists(logFiles.get(index));
            }
        } catch (IOException iOException) {
            // empty catch block
        }
    }

    private void openDebugLogFolder() {
        Path directory = this.debugLogDirectory();
        try {
            Files.createDirectories(directory, new FileAttribute[0]);
            Util.getPlatform().openFile(directory.toFile());
            this.showStatusMessage(this.debugOverlayMessage("ui.status.debug_folder_opened", new Object[0]));
        } catch (IOException exception) {
            this.showStatusMessage(this.debugOverlayMessage("ui.status.debug_folder_failed", new Object[0]));
        }
    }

    private Component debugOverlayMessage(String path, Object ... args) {
        return AtlasText.translatable(path, args).withStyle(Style.EMPTY.withColor(12436428));
    }

    private String buildDebugLog() {
        String lineSep = System.lineSeparator();
        StringBuilder out = new StringBuilder();
        ArrayList<ConnectorGeometry> debugLogGeometry = new ArrayList<ConnectorGeometry>(this.buildDebugLogGeometry());
        debugLogGeometry.sort((a, b) -> Integer.compare(a.bindingIndex, b.bindingIndex));
        out.append("Keybind Atlas Debug Log").append(lineSep);
        out.append("screen=").append(this.screenResolutionString()).append(lineSep);
        out.append("debugMode=").append(this.isDebugMode).append(lineSep);
        out.append("animationsEnabled=").append(this.animationsEnabled()).append(lineSep);
        out.append("hiddenBindingsEnabled=").append(this.hiddenBindingsEnabled()).append(lineSep);
        out.append("activeKeyboard=").append(this.auxKeysActive ? "extra" : "main").append(lineSep);
        out.append("visibleBindingBoxes=").append(this.currentVisibleBindingBoxCount()).append(lineSep);
        out.append("keyboardBounds=").append(this.rectString(this.keyboardHousingX, this.keyboardHousingY, this.keyboardHousingWidth, this.keyboardHousingHeight)).append(lineSep);
        out.append("configuredHiddenLabels=").append(KeybindAtlasClientConfig.configuredHiddenBindingLabels()).append(lineSep);
        out.append("routingAlgorithm=orthogonal-a-star").append(lineSep);
        out.append("routingGridStep=").append(this.pixelScale()).append(lineSep);
        out.append("routingFallback=line-cross-only").append(lineSep);
        out.append("routeTraceSource=").append(debugLogGeometry == this.cachedConnectorGeometry ? "cached" : "rebuilt-debug").append(lineSep);
        out.append(lineSep);
        for (int i = 0; i < debugLogGeometry.size(); ++i) {
            ConnectorGeometry geometry = (ConnectorGeometry)debugLogGeometry.get(i);
            BoxTextLayout compactLayout = this.getFilteredBoxTextLayout(geometry.button.glfwKey, false);
            int boxX = geometry.boxPos.boxX + geometry.nudgeX;
            int boxY = geometry.boxPos.boxY + geometry.nudgeY;
            out.append("[").append(i + 1).append("] ").append(geometry.button.label).append(lineSep);
            out.append("glfw=").append(geometry.button.glfwKey).append(lineSep);
            out.append("bindingIndex=").append(geometry.bindingIndex).append(lineSep);
            out.append("hiddenBinding=").append(KeybindAtlasClientConfig.isHiddenBindingForKey(geometry.button.label, geometry.button.glfwKey)).append(lineSep);
            out.append("key=").append(this.rectString(geometry.button.x, geometry.button.y, geometry.button.width, geometry.button.height)).append(lineSep);
            out.append("box=").append(this.rectString(boxX, boxY, geometry.boxPos.boxWidth, geometry.boxPos.boxHeight)).append(lineSep);
            out.append("boxSide=").append(this.debugBoxSideString(geometry)).append(lineSep);
            out.append("lineEnd=(").append(geometry.boxPos.lineEndX).append(",").append(geometry.boxPos.lineEndY).append(")").append(lineSep);
            out.append("nudge=(").append(geometry.nudgeX).append(",").append(geometry.nudgeY).append(")").append(lineSep);
            out.append("text=").append(compactLayout.dimensions.width).append("x").append(compactLayout.dimensions.height).append(lineSep);
            out.append("routeMode=").append(geometry.routeMode).append(lineSep);
            out.append("routeStart=").append(this.routeStartString(geometry.waypoints)).append(lineSep);
            out.append("routeEnd=").append(this.routeEndString(geometry.waypoints)).append(lineSep);
            out.append("routeLength=").append(geometry.totalLineLength).append(lineSep);
            out.append("routeTurns=").append(this.routeTurnCount(geometry.waypoints)).append(lineSep);
            out.append("path=").append(this.waypointString(geometry.waypoints)).append(lineSep);
            if (!geometry.routeDebug.isEmpty()) {
                out.append("routeDebug=").append(geometry.routeDebug).append(lineSep);
            }
            out.append(lineSep);
        }
        return out.toString();
    }

    private List<ConnectorGeometry> buildDebugLogGeometry() {
        if (this.cachedConnectorGeometry.isEmpty() || this.cachedBoxPositions.isEmpty()) {
            return this.cachedConnectorGeometry;
        }
        List<KeyboardKey> visibleKeys = this.collectKeysWithBindings(this.allKeys);
        if (visibleKeys.isEmpty()) {
            return this.cachedConnectorGeometry;
        }
        SequentialGeometryResult geometry = KeyboardScreen.buildSequentialGeometry(this.width, this.height, this.pixelScale(), this.currentGeometryLayout(), visibleKeys, this.collectKeysWithAnyBindings(this.allKeys), glfw -> this.getFilteredBoxTextLayout((int)glfw, false), true, () -> false);
        List<ConnectorGeometry> debugGeometry = geometry.connectorGeometry;
        if (debugGeometry.size() != this.cachedConnectorGeometry.size()) {
            return this.cachedConnectorGeometry;
        }
        return debugGeometry;
    }

    private String debugBoxSideString(ConnectorGeometry geometry) {
        if (geometry.boxAbove) {
            return "top";
        }
        if (geometry.boxBelow) {
            return "bottom";
        }
        if (geometry.boxLeft) {
            return "left";
        }
        if (geometry.boxRight) {
            return "right";
        }
        return "overlap";
    }

    private String routeStartString(int[] waypoints) {
        if (waypoints.length < 2) {
            return "()";
        }
        return this.pointString(waypoints[0], waypoints[1]);
    }

    private String routeEndString(int[] waypoints) {
        if (waypoints.length < 2) {
            return "()";
        }
        return this.pointString(waypoints[waypoints.length - 2], waypoints[waypoints.length - 1]);
    }

    private int routeTurnCount(int[] waypoints) {
        return Math.max(0, waypoints.length / 2 - 2);
    }

    private String pointString(int x, int y) {
        return "(" + x + "," + y + ")";
    }

    private String rectString(int x, int y, int width, int height) {
        return x + "," + y + " " + width + "x" + height;
    }

    private String waypointString(int[] waypoints) {
        StringBuilder builder = new StringBuilder();
        int i = 0;
        while (i + 1 < waypoints.length) {
            if (i > 0) {
                builder.append(" -> ");
            }
            builder.append('(').append(waypoints[i]).append(',').append(waypoints[i + 1]).append(')');
            i += 2;
        }
        return builder.toString();
    }

    private boolean isBoxSettled(KeyboardKey button, long now) {
        return this.getBoxElapsedMs(button, now) >= 570.0f;
    }

    private boolean isBindingVisible(ConnectorGeometry geometry) {
        boolean debugVisible = !this.isDebugMode || this.debugIndex >= 0 && geometry.bindingIndex <= this.debugIndex;
        return debugVisible && this.hasVisibleAssignments(geometry.button.glfwKey);
    }

    private List<ConnectorGeometry> computeFrameVisibleGeometry(List<ConnectorGeometry> geometries) {
        ArrayList<ConnectorGeometry> result = new ArrayList<ConnectorGeometry>();
        for (ConnectorGeometry geometry : geometries) {
            if (!this.isBindingVisible(geometry) || this.getFilteredBoxTextLayout((int)geometry.button.glfwKey, (boolean)false).rows.isEmpty()) continue;
            result.add(geometry);
        }
        return result;
    }

    private boolean isButtonHovered(KeyboardKey button) {
        return button.isHovered(this.hoveredKeyX, this.hoveredKeyY, this.pixelScale()) || this.hoveredBoxKey != null && button.glfwKey == this.hoveredBoxKey.glfwKey;
    }

    private BoxTextLayout getFilteredBoxTextLayout(int glfwKey, boolean hovered) {
        return this.getFilteredBoxTextLayout(glfwKey, hovered, this.currentVisibleBindingBoxCount());
    }

    private BoxTextLayout getFilteredBoxTextLayout(int glfwKey, boolean hovered, int visibleBindingBoxCount) {
        boolean editModeHovered;
        List<KeyAssignmentInfo> assigns = this.bindingCache.assignmentsForKey(glfwKey);
        boolean bl = editModeHovered = this.editModeState.isActive() && hovered;
        if (assigns == null || assigns.isEmpty()) {
            return this.bindingCache.getBoxTextLayout(glfwKey, hovered, editModeHovered, visibleBindingBoxCount, this.cachedLayoutFactory);
        }
        if (!this.assignmentFiltersActive) {
            return this.bindingCache.getBoxTextLayout(glfwKey, hovered, editModeHovered, visibleBindingBoxCount, this.cachedLayoutFactory);
        }
        FilteredLayoutKey cacheKey = new FilteredLayoutKey(glfwKey, hovered, editModeHovered, visibleBindingBoxCount);
        return this.filteredLayoutCache.computeIfAbsent(cacheKey, ignored -> {
            ArrayList<KeyAssignmentInfo> filtered = new ArrayList<KeyAssignmentInfo>();
            for (KeyAssignmentInfo assignment : assigns) {
                if (!this.isAssignmentVisible(assignment)) continue;
                filtered.add(assignment);
            }
            return this.cachedLayoutFactory.create(filtered, hovered, editModeHovered, visibleBindingBoxCount);
        });
    }

    private void persistDisabledBindings() {
        ArrayList<String> disabled = new ArrayList<String>();
        for (Map.Entry<String, Map<String, Boolean>> modEntry : this.bindingEnabled.entrySet()) {
            String src = modEntry.getKey();
            for (Map.Entry<String, Boolean> bindEntry : modEntry.getValue().entrySet()) {
                if (Boolean.TRUE.equals(bindEntry.getValue())) continue;
                disabled.add(src + "::" + bindEntry.getKey());
            }
        }
        KeybindAtlasClientConfig.setDisabledBindings(disabled);
    }

    private int animationKey(KeyboardKey button) {
        return button.glfwKey;
    }

    private float getBoxElapsedMs(KeyboardKey button, long now) {
        if (!this.animationsEnabled()) {
            return 570.0f;
        }
        Long start = this.boxAnimStart.get(this.animationKey(button));
        if (start == null) {
            return 0.0f;
        }
        long deltaNanos = Math.max(0L, now - start);
        return (float)deltaNanos / 1000000.0f;
    }

    private float easeOut(float t) {
        return 1.0f - (1.0f - t) * (1.0f - t);
    }

    private float easeInOut(float t) {
        return t < 0.5f ? 2.0f * t * t : 1.0f - (-2.0f * t + 2.0f) * (-2.0f * t + 2.0f) / 2.0f;
    }

    private Set<Integer> buildVisibleAnimationKeys() {
        Set<Integer> cached = this.cachedVisibleAnimationKeys;
        if (cached != null) {
            return cached;
        }
        HashSet<Integer> keys = new HashSet<Integer>();
        for (KeyboardKey b : this.allKeys) {
            if (!this.bindingCache.hasBinding(b.glfwKey) || this.isBindingHidden(b) || !this.hasVisibleAssignments(b.glfwKey)) continue;
            keys.add(b.glfwKey);
        }
        this.cachedVisibleAnimationKeys = keys;
        return keys;
    }

    private void updatePanelAnimations(long now) {
        float deltaMs = this.lastPanelAnimNanos < 0L ? 16.0f : (float)(now - this.lastPanelAnimNanos) / 1000000.0f;
        this.lastPanelAnimNanos = now;
        float settingsStep = deltaMs / 264.0f;
        float modFilterStep = deltaMs / 150.0f;
        float categoryModeHudStep = deltaMs / 126.0f;
        float editToolbarStep = deltaMs / 150.0f;
        float modExpandStep = deltaMs / 90.0f;
        float unassignedStep = deltaMs / 177.0f;
        float categoryStep = deltaMs / 231.0f;
        float settingsTarget = this.settingsOpen ? 1.0f : 0.0f;
        this.settingsPanelProgress = this.moveTowards(this.settingsPanelProgress, settingsTarget, settingsStep);
        float modTarget = this.modFilterOpen ? 1.0f : 0.0f;
        this.modFilterPanelProgress = this.moveTowards(this.modFilterPanelProgress, modTarget, modFilterStep);
        float categoryModeHudTarget = this.hiddenKeysModeActive ? 1.0f : 0.0f;
        this.categoryModeHudProgress = this.moveTowards(this.categoryModeHudProgress, categoryModeHudTarget, categoryModeHudStep);
        if (this.cachedEditModeOverlay != null) {
            this.cachedEditModeOverlay.updateAnimations(editToolbarStep, this.editModeState.isActive());
        }
        int n = this.modSources.size();
        for (int i = 0; i < n; ++i) {
            String mod = this.modSources.get(i);
            float target = Boolean.TRUE.equals(this.modExpanded.get(mod)) ? 1.0f : 0.0f;
            float current = this.modExpandProgress.getOrDefault(mod, Float.valueOf(0.0f)).floatValue();
            if (current == target) continue;
            float next = this.moveTowards(current, target, modExpandStep);
            this.modExpandProgress.put(mod, Float.valueOf(next));
        }
        if (this.unassignedPanel != null) {
            this.unassignedPanel.updateAnimations(unassignedStep, this.unassignedByMod);
        }
        if (this.categoryPanel != null) {
            this.categoryPanel.updateAnimations(categoryStep);
        }
    }

    private void updateHoverAnimations(long now) {
        if (!this.animationsEnabled()) {
            this.applyInstantHoverState();
            this.lastHoverAnimationNanos = now;
            return;
        }
        float deltaMs = this.lastHoverAnimationNanos < 0L ? 105.0f : (float)(now - this.lastHoverAnimationNanos) / 1000000.0f;
        this.lastHoverAnimationNanos = now;
        Set<Integer> visibleKeys = this.buildVisibleAnimationKeys();
        this.hoverProgressByKey.keySet().removeIf(key -> !visibleKeys.contains(key));
        for (KeyboardKey button : this.allKeys) {
            float durationMs;
            float step;
            float target;
            if (!this.bindingCache.hasBinding(button.glfwKey)) continue;
            float current = this.hoverProgressByKey.getOrDefault(button.glfwKey, Float.valueOf(0.0f)).floatValue();
            float next = this.moveTowards(current, target = this.isButtonHovered(button) ? 1.0f : 0.0f, step = Math.min(1.0f, deltaMs / (durationMs = this.hoverTransitionDurationMs(button))));
            if (next <= 0.001f && target <= 0.0f) {
                this.hoverProgressByKey.remove(button.glfwKey);
                continue;
            }
            this.hoverProgressByKey.put(button.glfwKey, Float.valueOf(next));
        }
    }

    private float hoverProgress(KeyboardKey button) {
        return this.hoverProgressByKey.getOrDefault(button.glfwKey, Float.valueOf(0.0f)).floatValue();
    }

    private void applyInstantHoverState() {
        Set<Integer> visibleKeys = this.buildVisibleAnimationKeys();
        this.hoverProgressByKey.keySet().removeIf(key -> !visibleKeys.contains(key));
        for (KeyboardKey button : this.allKeys) {
            if (!this.bindingCache.hasBinding(button.glfwKey)) continue;
            if (this.isButtonHovered(button)) {
                this.hoverProgressByKey.put(button.glfwKey, Float.valueOf(1.0f));
                continue;
            }
            this.hoverProgressByKey.remove(button.glfwKey);
        }
    }

    private void resetAnimationState() {
        this.boxAnimStart.clear();
        this.hoverProgressByKey.clear();
        this.legendFilterAlphaByCategory.clear();
        this.lastHoverAnimationNanos = -1L;
        this.lastLegendFilterAnimationNanos = -1L;
        this.markStaticLayerDirty();
    }

    private float moveTowards(float current, float target, float amount) {
        if (current < target) {
            return Math.min(target, current + amount);
        }
        return Math.max(target, current - amount);
    }

    private float hoverVisualProgress(KeyboardKey button, float progress, boolean hovered) {
        if (hovered) {
            return this.easeOut(progress);
        }
        float inverse = 1.0f - progress;
        return 1.0f - this.easeOut(inverse);
    }

    private float hoverTransitionDurationMs(KeyboardKey button) {
        BoxTextLayout compactLayout = this.getFilteredBoxTextLayout(button.glfwKey, false);
        BoxTextLayout expandedLayout = this.getFilteredBoxTextLayout(button.glfwKey, true);
        int growth = Math.max(0, expandedLayout.dimensions.width - compactLayout.dimensions.width) + Math.max(0, expandedLayout.dimensions.height - compactLayout.dimensions.height);
        return Math.min(220.0f, 105.0f + (float)growth * 0.9f);
    }

    private BoxTextLayout interpolateHoverLayout(BoxTextLayout compactLayout, BoxTextLayout expandedLayout, float progress) {
        int width = this.lerpInt(compactLayout.dimensions.width, expandedLayout.dimensions.width, progress);
        int height = this.lerpInt(compactLayout.dimensions.height, expandedLayout.dimensions.height, progress);
        return new BoxTextLayout(expandedLayout.rows, new BoxDimensions(width, height));
    }

    private int lerpInt(int start, int end, float progress) {
        return Math.round((float)start + (float)(end - start) * progress);
    }

    private List<ConnectorGeometry> activeConnectorGeometryList() {
        return this.auxKeysActive ? this.cachedAuxConnectorGeometry : this.cachedConnectorGeometry;
    }

    private void setHiddenKeysModeActive(boolean active) {
        this.hiddenKeysModeActive = active;
        if (this.categoryPanel != null && !active) {
            this.categoryPanel.setExpanded(false);
        }
        if (!active) {
            this.categoryInfoVisible = false;
        }
        if (!active && this.categoryNameDialog != null && this.categoryNameDialog.isVisible()) {
            this.categoryNameDialog.close();
        }
    }

    private void toggleCategoryInfoVisible() {
        if (this.hiddenKeysModeActive) {
            this.categoryInfoVisible = !this.categoryInfoVisible;
        }
    }

    private void toggleHiddenKeysMode() {
        boolean next;
        boolean bl = next = !this.hiddenKeysModeActive;
        if (next) {
            this.collapseOtherMenusForCategoryMode();
            this.setHiddenKeysModeActive(true);
            this.categoryInfoVisible = true;
            if (this.categoryPanel != null) {
                this.categoryPanel.setExpanded(true);
            }
            this.selectCategory(this.selectedCategoryId);
        } else {
            this.closeCategoryMode();
        }
        this.showStatusMessage(HIDDEN_KEYS_STATUS_MESSAGE);
    }

    private List<KeyboardKey> activeKeyboardKeysForInput() {
        if (this.auxKeysActive) {
            this.ensureAuxLayout();
            if (this.auxLayout != null) {
                return this.auxLayout.keys;
            }
        }
        return this.allKeys;
    }

    private KeyboardKey hiddenBindingKeyAtMouse(int mouseX, int mouseY) {
        if (this.isPointOverAnyOpenPanel(mouseX, mouseY)) {
            return null;
        }
        int scaledMouseX = OverlayRenderHelper.scaleX(mouseX, this.width / 2, this.pixelScale());
        int scaledMouseY = OverlayRenderHelper.scaleY(mouseY, this.height / 2, this.pixelScale());
        List<KeyboardKey> activeKeys = this.activeKeyboardKeysForInput();
        for (int index = activeKeys.size() - 1; index >= 0; --index) {
            KeyboardKey key = activeKeys.get(index);
            if (!this.bindingCache.hasBinding(key.glfwKey) || !key.isHovered(scaledMouseX, scaledMouseY, this.pixelScale())) continue;
            return key;
        }
        return null;
    }

    private void toggleHiddenBindingForKey(KeyboardKey key) {
        if (key == null) {
            return;
        }
        if (!KeybindAtlasClientConfig.hiddenBindingsEnabled()) {
            KeybindAtlasClientConfig.setHiddenBindingsEnabled(true);
        }
        KeybindAtlasClientConfig.toggleHiddenBindingLabel(key.label, key.glfwKey);
        this.markBindingLayoutDirty();
    }

    private KeyboardKey debugKeyAtIndex(int index) {
        if (index < 0) {
            return null;
        }
        for (ConnectorGeometry geometry : this.activeConnectorGeometryList()) {
            if (geometry.bindingIndex != index) continue;
            return geometry.button;
        }
        return null;
    }

    private int activeBindingCount() {
        return this.activeConnectorGeometryList().size();
    }

    private ConnectorGeometry debugGeometryAtMouse(int mouseX, int mouseY) {
        if (this.isPointOverAnyOpenPanel(mouseX, mouseY)) {
            return null;
        }
        int scaledMouseX = OverlayRenderHelper.scaleX(mouseX, this.width / 2, this.pixelScale());
        int scaledMouseY = OverlayRenderHelper.scaleY(mouseY, this.height / 2, this.pixelScale());
        for (ConnectorGeometry geometry : this.activeConnectorGeometryList()) {
            if (!this.hasVisibleAssignments(geometry.button.glfwKey) || !geometry.button.isHovered(scaledMouseX, scaledMouseY, this.pixelScale())) continue;
            return geometry;
        }
        return null;
    }

    private void renderHiddenKeysInfoPanel(GuiGraphics guiGraphics) {
        if (!this.hiddenKeysModeActive || !this.categoryInfoVisible || this.isDebugMode || this.editModeState.isActive() || this.font == null) {
            return;
        }
        String message = AtlasText.text("ui.categories.assign_help", new Object[0]);
        int msgW = Math.round((float)this.font.width(message) * 0.75f);
        int msgX = (this.width - msgW) / 2;
        int msgY = 26;
        int padX = 6;
        int padY = 4;
        int boxX = msgX - padX;
        int boxY = msgY - padY;
        int boxW = msgW + padX * 2;
        Objects.requireNonNull(this.font);
        int boxH = Math.max(1, Math.round(9.0f * 0.75f)) + padY * 2;
        int cr = 1;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0f, 0.0f, 390.0f);
        OverlayRenderHelper.blitBlurredBackground(guiGraphics, boxX, boxY, boxW, boxH, boxX, boxY, boxW, boxH, 1.0f);
        OverlayRenderHelper.fillRoundedRect(guiGraphics, boxX, boxY, boxW, boxH, cr, OverlayRenderHelper.withAlpha(OverlayRenderHelper.darken(KeyVisualStyle.boxFill(), 0.12f), KeyVisualStyle.panelAlpha()));
        OverlayRenderHelper.drawRoundedRectOutline(guiGraphics, boxX, boxY, boxW, boxH, cr, KeyVisualStyle.boxBorder(), 1);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((float)msgX, (float)msgY, 0.0f);
        guiGraphics.pose().scale(0.75f, 0.75f, 1.0f);
        guiGraphics.drawString(this.font, message, 0, 0, KeyVisualStyle.boxText(), false);
        guiGraphics.pose().popPose();
        guiGraphics.pose().popPose();
    }

    private void jumpDebugIndex(int targetIndex) {
        int clampedIndex;
        int maxIndex = this.activeBindingCount() - 1;
        int n = clampedIndex = maxIndex < 0 ? -1 : Math.max(-1, Math.min(maxIndex, targetIndex));
        if (clampedIndex == this.debugIndex) {
            return;
        }
        if (clampedIndex > this.debugIndex) {
            for (int index = Math.max(0, this.debugIndex + 1); index <= clampedIndex; ++index) {
                KeyboardKey key = this.debugKeyAtIndex(index);
                if (key == null) continue;
                this.boxAnimStart.remove(this.animationKey(key));
            }
        }
        this.debugIndex = clampedIndex;
        this.markStaticLayerDirty();
    }

    private StaticBoxEntry resolveBoxPlacement(ConnectorGeometry geometry, BoxTextLayout layout) {
        int x = geometry.boxLeft ? geometry.boxPos.boxX + geometry.nudgeX + geometry.boxPos.boxWidth - layout.dimensions.width : (geometry.boxRight ? geometry.boxPos.boxX + geometry.nudgeX : geometry.boxPos.boxX + geometry.nudgeX + (geometry.boxPos.boxWidth - layout.dimensions.width) / 2);
        int y = geometry.boxAbove ? geometry.boxPos.boxY + geometry.nudgeY + geometry.boxPos.boxHeight - layout.dimensions.height : (geometry.boxBelow ? geometry.boxPos.boxY + geometry.nudgeY : geometry.boxPos.boxY + geometry.nudgeY + (geometry.boxPos.boxHeight - layout.dimensions.height) / 2);
        int screenCenterX = this.width / 2;
        int screenCenterY = this.height / 2;
        int scaledMinX = OverlayRenderHelper.scaleX(0, screenCenterX, this.pixelScale());
        int scaledMaxX = OverlayRenderHelper.scaleX(this.width, screenCenterX, this.pixelScale());
        int scaledMinY = OverlayRenderHelper.scaleY(0, screenCenterY, this.pixelScale());
        int scaledMaxY = OverlayRenderHelper.scaleY(this.height, screenCenterY, this.pixelScale());
        int maxX = scaledMaxX - layout.dimensions.width;
        int maxY = scaledMaxY - layout.dimensions.height;
        x = maxX < scaledMinX ? scaledMinX : Math.max(scaledMinX, Math.min(x, maxX));
        y = maxY < scaledMinY ? scaledMinY : Math.max(scaledMinY, Math.min(y, maxY));
        return new StaticBoxEntry(x, y, layout);
    }

    public boolean isPauseScreen() {
        return false;
    }

    private boolean isPointOverAnyOpenPanel(int mouseX, int mouseY) {
        if (this.confirmDialog != null && this.confirmDialog.isVisible()) {
            return true;
        }
        if (this.categoryNameDialog != null && this.categoryNameDialog.isVisible()) {
            return true;
        }
        if (this.editDialog != null && this.editDialog.isVisible()) {
            return true;
        }
        if (this.cachedEditModeOverlay != null && this.cachedEditModeOverlay.isPointOverToolbar(mouseX, mouseY, this.editModeState.isActive(), this.hiddenKeysModeActive)) {
            return true;
        }
        KeyboardDebugOverlay overlay = this.cachedDebugOverlay;
        if (overlay != null && overlay.hitTest((int)mouseX, (int)mouseY, (boolean)this.isDebugMode, (boolean)(this.activeBindingCount() > 0 ? true : false), (boolean)this.settingsOpen, (boolean)this.restorePending, (boolean)this.settingsDebugExpanded, (boolean)this.layoutMenuOpen, (float)this.settingsPanelProgress, (boolean)this.hiddenKeysModeActive).action != KeyboardDebugOverlay.Action.NONE) {
            return true;
        }
        if (overlay != null && overlay.isPointOverPanel(mouseX, mouseY, this.settingsOpen, this.settingsDebugExpanded, this.restorePending, this.layoutMenuOpen)) {
            return true;
        }
        KeyboardLegendOverlay legend = this.cachedLegendOverlay;
        if (legend != null && legend.isPointOverLegendPanel(mouseX, mouseY, this.font, this.buildLegendEntries())) {
            return true;
        }
        if (legend != null && legend.isPointOverModFilter(mouseX, mouseY, this.font, this.modFilterOpen, this.easeInOut(this.modFilterPanelProgress))) {
            return true;
        }
        if (this.hiddenKeysModeActive && this.categoryPanel != null && this.categoryPanel.isPointOverPanel(mouseX, mouseY, this.categoryPanelEntries())) {
            return true;
        }
        return this.editModeState.isActive() && this.unassignedPanel != null && this.unassignedPanel.panelProgress() > 0.0f && this.unassignedPanel.isPointOverPanel(mouseX, mouseY, this.unassignedByMod);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        KeyboardKey clickedKey;
        int[] btn;
        KeyMapping km;
        String assignLabel;
        Object panelAction;
        EditModeOverlay.Action editAction;
        if (this.categoryNameDialog != null && this.categoryNameDialog.isVisible()) {
            CategoryNameDialog.Result dialogResult = this.categoryNameDialog.hitTest((int)mouseX, (int)mouseY, KeybindAtlasClientConfig.presetCategoryColors(), this.categoryDialogUsedColorOwners());
            if (dialogResult != CategoryNameDialog.Result.NONE) {
                this.handleCategoryNameDialogResult(dialogResult);
                return true;
            }
            if (!this.categoryNameDialog.isPointOverDialog((int)mouseX, (int)mouseY)) {
                this.categoryNameDialog.close();
                return true;
            }
            return true;
        }
        if (this.confirmDialog != null && this.confirmDialog.isVisible()) {
            ConfirmationDialog.Result confirmResult = this.confirmDialog.hitTest((int)mouseX, (int)mouseY);
            if (confirmResult == ConfirmationDialog.Result.CONFIRM) {
                this.handleConfirmAction(this.pendingConfirmAction);
                this.confirmDialog.close();
                this.pendingConfirmAction = PendingConfirmAction.NONE;
                this.pendingDeleteCategoryId = "";
                return true;
            }
            if (confirmResult == ConfirmationDialog.Result.CANCEL) {
                this.confirmDialog.close();
                this.pendingConfirmAction = PendingConfirmAction.NONE;
                this.pendingDeleteCategoryId = "";
                return true;
            }
            if (!this.confirmDialog.isPointOverDialog((int)mouseX, (int)mouseY)) {
                this.confirmDialog.close();
                this.pendingConfirmAction = PendingConfirmAction.NONE;
                this.pendingDeleteCategoryId = "";
                return true;
            }
            return true;
        }
        if (this.editDialog != null && this.editDialog.isVisible()) {
            if (this.editDialog.isCapturing()) {
                InputConstants.Key mouseKey = InputConstants.Type.MOUSE.getOrCreate(button);
                this.editDialog.setCapturedKey(mouseKey, KeyModifier.NONE);
                return true;
            }
            KeyBindingEditDialog.Result dialogResult = this.editDialog.hitTest((int)mouseX, (int)mouseY);
            if (dialogResult != KeyBindingEditDialog.Result.NONE) {
                this.handleEditDialogResult(dialogResult);
                return true;
            }
            if (!this.editDialog.isPointOverDialog((int)mouseX, (int)mouseY)) {
                this.editDialog.close();
                return true;
            }
            return true;
        }
        if (!(this.isDebugMode || this.cachedEditModeOverlay == null || this.bindingCacheRefreshInProgress || this.geometryRefreshInProgress || this.rendererPrewarmInProgress || (editAction = this.cachedEditModeOverlay.hitTest((int)mouseX, (int)mouseY, this.editModeState.isActive(), this.editModeState.canUndo(), this.hiddenKeysModeActive)) == EditModeOverlay.Action.NONE)) {
            this.handleEditModeAction(editAction);
            return true;
        }
        if (this.hiddenKeysModeActive && this.categoryPanel != null && !this.isDebugMode && !this.editModeState.isActive()) {
            panelAction = this.categoryPanel.hitTest((int)mouseX, (int)mouseY, this.categoryPanelEntries());
            if (((KeyCategoryPanel.PanelAction)panelAction).type != KeyCategoryPanel.PanelAction.Type.NONE) {
                this.handleCategoryPanelAction((KeyCategoryPanel.PanelAction)panelAction);
                return true;
            }
        }
        if (this.editModeState.isActive() && this.unassignedPanel != null && !this.isDebugMode) {
            if (button == 0 && this.unassignedPanel.beginScrollbarDrag((int)mouseX, (int)mouseY, this.unassignedByMod)) {
                this.unassignedPanel.dragScrollbarTo((int)mouseY, this.unassignedByMod);
                return true;
            }
            panelAction = this.unassignedPanel.hitTest((int)mouseX, (int)mouseY, this.unassignedByMod);
            if (((UnassignedBindingsPanel.PanelAction)panelAction).type != UnassignedBindingsPanel.PanelAction.Type.NONE) {
                this.handleUnassignedPanelAction((UnassignedBindingsPanel.PanelAction)panelAction);
                return true;
            }
        }
        if (this.editModeState.isActive() && this.hoveredBoxKey != null && this.editPenHoveredIndex >= 0 && (assignLabel = this.getAssignmentLabelAtPenIndex(this.hoveredBoxKey.glfwKey, this.editPenHoveredIndex)) != null && this.minecraft != null && (km = this.editModeState.findKeyMapping(this.minecraft.options.keyMappings, assignLabel, this.hoveredBoxKey.glfwKey)) != null) {
            Object currentKeyName = km.getKey().getDisplayName().getString();
            if (km.getKeyModifier() != null && km.getKeyModifier() != KeyModifier.NONE) {
                currentKeyName = km.getKeyModifier().toString() + " + " + (String)currentKeyName;
            }
            this.editDialogTranslationKey = km.getName();
            this.editDialog.openForEdit(assignLabel, (String)currentKeyName, this.hoveredBoxKey.glfwKey);
            return true;
        }
        if (!this.isPointOverAnyOpenPanel((int)mouseX, (int)mouseY) && KeybindAtlasClientConfig.allKeysEnabled() && !this.transitionActive && OverlayRenderHelper.isMouseOver((int)mouseX, (int)mouseY, (btn = this.auxToggleButtonBounds(1))[0], btn[1], btn[2], btn[3], 0)) {
            if (this.animationsEnabled()) {
                this.transitionActive = true;
                this.transitionStartNanos = System.nanoTime();
                boolean bl = this.transitionToAux = !this.auxKeysActive;
                if (this.transitionToAux) {
                    this.ensureAuxBindingLayoutCache();
                }
                this.debugIndex = -1;
            } else {
                if (!this.auxKeysActive) {
                    this.ensureAuxBindingLayoutCache();
                    this.auxKeysActive = true;
                    this.auxActivatedNanos = System.nanoTime();
                    this.debugIndex = -1;
                } else {
                    this.auxKeysActive = false;
                    this.auxActivatedNanos = -1L;
                    this.debugIndex = -1;
                }
                this.boxAnimStart.clear();
                this.hoverProgressByKey.clear();
                this.markStaticLayerDirty();
            }
            return true;
        }
        if (!(!this.hiddenKeysModeActive || this.isDebugMode || this.editModeState.isActive() || this.bindingCacheRefreshInProgress || this.geometryRefreshInProgress || this.rendererPrewarmInProgress || this.transitionActive || button != 0 || (clickedKey = this.hiddenBindingKeyAtMouse((int)mouseX, (int)mouseY)) == null)) {
            this.applySelectedCategoryToKey(clickedKey);
            return true;
        }
        KeyboardDebugOverlay overlay = this.cachedDebugOverlay;
        boolean hasBindings = false;
        try {
            ConnectorGeometry clickedGeometry;
            KeyboardDebugOverlay.Interaction interaction;
            if (this.auxKeysActive && this.auxLayout != null) {
                this.ensureAuxBindingLayoutCache();
                boolean bl = hasBindings = !this.cachedAuxConnectorGeometry.isEmpty();
                if (hasBindings) {
                    List<KeyboardKey> prevButtons = this.allKeys;
                    Map<KeyboardKey, BoxPosition> prevBoxPos = this.cachedBoxPositions;
                    List<ConnectorGeometry> prevConn = this.cachedConnectorGeometry;
                    int[] prevBounds = this.saveState();
                    try {
                        this.applyLayout(this.auxLayout);
                        this.cachedBoxPositions = this.cachedAuxBoxPositions;
                        this.cachedConnectorGeometry = this.cachedAuxConnectorGeometry;
                        interaction = overlay.hitTest((int)mouseX, (int)mouseY, this.isDebugMode, true, this.settingsOpen, this.restorePending, this.settingsDebugExpanded, this.layoutMenuOpen, this.settingsPanelProgress, this.hiddenKeysModeActive);
                    } finally {
                        this.restoreState(prevButtons, prevBoxPos, prevConn, prevBounds);
                    }
                } else {
                    interaction = overlay.hitTest((int)mouseX, (int)mouseY, this.isDebugMode, false, this.settingsOpen, this.restorePending, this.settingsDebugExpanded, this.layoutMenuOpen, this.settingsPanelProgress, this.hiddenKeysModeActive);
                }
            } else {
                hasBindings = !this.cachedConnectorGeometry.isEmpty();
                interaction = overlay.hitTest((int)mouseX, (int)mouseY, this.isDebugMode, hasBindings, this.settingsOpen, this.restorePending, this.settingsDebugExpanded, this.layoutMenuOpen, this.settingsPanelProgress, this.hiddenKeysModeActive);
            }
            if (this.layoutMenuOpen && interaction.action == KeyboardDebugOverlay.Action.NONE && !overlay.isPointOverPanel((int)mouseX, (int)mouseY, this.settingsOpen, this.settingsDebugExpanded, this.restorePending, this.layoutMenuOpen)) {
                this.layoutMenuOpen = false;
            }
            if (interaction.action != KeyboardDebugOverlay.Action.NONE && interaction.action != KeyboardDebugOverlay.Action.TOGGLE_KEYBOARD_LAYOUT_MENU && interaction.action != KeyboardDebugOverlay.Action.SELECT_KEYBOARD_LAYOUT) {
                this.layoutMenuOpen = false;
            }
            switch (interaction.action) {
                case CLOSE: {
                    this.onClose();
                    return true;
                }
                case TOGGLE_CATEGORY_INFO: {
                    this.toggleCategoryInfoVisible();
                    return true;
                }
                case TOGGLE_DEBUG: {
                    if (this.editModeState.isActive()) {
                        if (this.confirmDialog != null) {
                            this.pendingConfirmAction = PendingConfirmAction.DISCARD_FOR_DEBUG;
                            this.confirmDialog.open(AtlasText.text("ui.confirm.discard_for_debug", new Object[0]));
                        }
                    } else {
                        this.setHiddenKeysModeActive(false);
                        this.settingsDebugExpanded = this.isDebugMode = !this.isDebugMode;
                        this.resetAnimationState();
                        if (this.isDebugMode) {
                            this.dumpDebugLog();
                        }
                    }
                    return true;
                }
                case TOGGLE_SETTINGS: {
                    this.settingsOpen = !this.settingsOpen;
                    this.layoutMenuOpen = false;
                    if (!this.settingsOpen) {
                        this.restorePending = false;
                    }
                    if (this.settingsOpen) {
                        this.settingsDebugExpanded = this.isDebugMode;
                        this.closeCategoryMode();
                        this.modFilterOpen = false;
                        if (this.unassignedPanel != null) {
                            this.unassignedPanel.setExpanded(false);
                        }
                    }
                    return true;
                }
                case TOGGLE_CATEGORIES: {
                    this.toggleCategoriesEnabled();
                    return true;
                }
                case TOGGLE_DEBUG_PANEL: {
                    this.settingsDebugExpanded = !this.settingsDebugExpanded;
                    return true;
                }
                case CYCLE_CORNERS: {
                    this.scaleIndex = (this.scaleIndex + 1) % 2;
                    KeybindAtlasClientConfig.setDefaultPixelScale(this.pixelScale());
                    this.resetAnimationState();
                    this.disposeRenderer();
                    this.init();
                    return true;
                }
                case TOGGLE_KEYBOARD_LAYOUT_MENU: {
                    boolean bl = this.layoutMenuOpen = !this.layoutMenuOpen;
                    if (this.layoutMenuOpen) {
                        this.closeCategoryMode();
                    }
                    return true;
                }
                case SELECT_KEYBOARD_LAYOUT: {
                    this.layoutMenuOpen = false;
                    this.applyKeyboardLayoutPreset(interaction.layoutPreset);
                    return true;
                }
                case TOGGLE_ANIMATIONS: {
                    KeybindAtlasClientConfig.setAnimationsEnabled(!this.animationsEnabled());
                    this.resetAnimationState();
                    return true;
                }
                case TOGGLE_F_KEYS: {
                    KeybindAtlasClientConfig.setFKeysEnabled(!this.fKeysEnabled());
                    this.markBindingLayoutDirty();
                    this.disposeRenderer();
                    this.init();
                    return true;
                }
                case TOGGLE_ALL_KEYS: {
                    KeybindAtlasClientConfig.setAllKeysEnabled(!KeybindAtlasClientConfig.allKeysEnabled());
                    this.markBindingLayoutDirty();
                    this.disposeRenderer();
                    this.init();
                    return true;
                }
                case TOGGLE_BACKGROUND_BLUR: {
                    KeybindAtlasClientConfig.setBackgroundBlurEnabled(!KeybindAtlasClientConfig.backgroundBlurEnabled());
                    this.loadBlurEffect();
                    return true;
                }
                case CYCLE_BLUR_STRENGTH: {
                    int cur = KeybindAtlasClientConfig.backgroundBlurStrength();
                    int next = cur >= 5 ? 1 : cur + 1;
                    KeybindAtlasClientConfig.setBackgroundBlurStrength(next);
                    return true;
                }
                case TOGGLE_ALTERNATING_LINE_COLORS: {
                    KeybindAtlasClientConfig.setAlternatingLineColorsEnabled(!KeybindAtlasClientConfig.alternatingLineColorsEnabled());
                    return true;
                }
                case CYCLE_PANEL_OPACITY: {
                    float curOp = KeybindAtlasClientConfig.panelOpacity();
                    float nextOp = curOp >= 0.95f ? 0.0f : curOp + 0.1f;
                    KeybindAtlasClientConfig.setPanelOpacity(nextOp);
                    this.disposeRenderer();
                    return true;
                }
                case DUMP_DEBUG_LOG: {
                    this.dumpDebugLog();
                    return true;
                }
                case OPEN_DEBUG_FOLDER: {
                    this.openDebugLogFolder();
                    return true;
                }
                case RESTORE_DEFAULTS: {
                    if (this.confirmDialog != null) {
                        this.pendingConfirmAction = PendingConfirmAction.RESTORE_DEFAULTS;
                        this.confirmDialog.open(AtlasText.text("ui.confirm.restore_defaults", new Object[0]));
                    }
                    return true;
                }
                case DEBUG_PREV: {
                    this.jumpDebugIndex(this.debugIndex - 1);
                    return true;
                }
                case DEBUG_NEXT: {
                    this.jumpDebugIndex(this.debugIndex + 1);
                    return true;
                }
            }
            if (!(this.isDebugMode || this.bindingCacheRefreshInProgress || this.geometryRefreshInProgress || this.rendererPrewarmInProgress)) {
                KeyboardLegendOverlay legend = this.cachedLegendOverlay;
                if (legend != null && button == 0 && legend.beginScrollbarDrag((int)mouseX, (int)mouseY, this.font, this.modSources, this.modExpanded, this.bindingsByMod, this.modExpandProgress, this.modPanelScroll, this.easeInOut(this.modFilterPanelProgress))) {
                    this.modPanelScroll = legend.dragScrollbarTo((int)mouseY, this.font, this.modSources, this.modExpanded, this.bindingsByMod, this.modExpandProgress, this.modPanelScroll, this.easeInOut(this.modFilterPanelProgress));
                    return true;
                }
                KeyboardLegendOverlay.ModAction ma = legend.hitTest((int)mouseX, (int)mouseY, this.font, this.modSources, this.modExpanded, this.bindingsByMod, this.modFilterOpen, this.modPanelScroll, this.easeInOut(this.modFilterPanelProgress));
                switch (ma.type) {
                    case TOGGLE_BUTTON: {
                        boolean bl = this.modFilterOpen = !this.modFilterOpen;
                        if (this.modFilterOpen) {
                            this.closeCategoryMode();
                            this.settingsOpen = false;
                            this.layoutMenuOpen = false;
                            this.restorePending = false;
                            if (this.unassignedPanel != null) {
                                this.unassignedPanel.setExpanded(false);
                            }
                        }
                        return true;
                    }
                    case TOGGLE_MOD: {
                        if (ma.modIndex >= 0 && ma.modIndex < this.modSources.size()) {
                            String mod = this.modSources.get(ma.modIndex);
                            Boolean prev = this.modEnabled.get(mod);
                            boolean newVal = (prev == null ? Boolean.TRUE : prev) == false;
                            this.modEnabled.put(mod, newVal);
                            ArrayList<String> disabled = new ArrayList<String>();
                            for (Map.Entry<String, Boolean> e : this.modEnabled.entrySet()) {
                                if (Boolean.TRUE.equals(e.getValue())) continue;
                                disabled.add(e.getKey());
                            }
                            KeybindAtlasClientConfig.setDisabledMods(disabled);
                            this.markBindingLayoutDirty();
                            return true;
                        }
                        return true;
                    }
                    case ENABLE_ALL: {
                        for (String mod : this.modSources) {
                            this.modEnabled.put(mod, Boolean.TRUE);
                        }
                        KeybindAtlasClientConfig.setDisabledMods(Collections.emptyList());
                        this.markBindingLayoutDirty();
                        return true;
                    }
                    case DISABLE_ALL: {
                        for (String mod : this.modSources) {
                            this.modEnabled.put(mod, Boolean.FALSE);
                        }
                        KeybindAtlasClientConfig.setDisabledMods(new ArrayList<String>(this.modSources));
                        this.markBindingLayoutDirty();
                        return true;
                    }
                    case EXPAND_MOD: {
                        if (ma.modIndex >= 0 && ma.modIndex < this.modSources.size()) {
                            String mod = this.modSources.get(ma.modIndex);
                            Boolean prev = this.modExpanded.get(mod);
                            boolean wasExpanded = prev != null && prev != false;
                            this.modExpanded.put(mod, !wasExpanded);
                            if (!this.modExpandProgress.containsKey(mod)) {
                                this.modExpandProgress.put(mod, Float.valueOf(wasExpanded ? 1.0f : 0.0f));
                            }
                        }
                        return true;
                    }
                    case TOGGLE_BINDING: {
                        if (ma.modIndex >= 0 && ma.modIndex < this.modSources.size() && ma.bindingLabel != null) {
                            String mod = this.modSources.get(ma.modIndex);
                            Map modBindings = this.bindingEnabled.computeIfAbsent(mod, k -> new LinkedHashMap());
                            Boolean prev = (Boolean)modBindings.get(ma.bindingLabel);
                            modBindings.put(ma.bindingLabel, prev != null && prev == false);
                            this.persistDisabledBindings();
                            this.markBindingLayoutDirty();
                        }
                        return true;
                    }
                    case SELECT_ALL_BINDINGS: {
                        if (ma.modIndex >= 0 && ma.modIndex < this.modSources.size()) {
                            String mod = this.modSources.get(ma.modIndex);
                            List<String> bindings = this.bindingsByMod.getOrDefault(mod, List.of());
                            Map<String, Boolean> modBindings = this.bindingEnabled.computeIfAbsent(mod, k -> new LinkedHashMap());
                            boolean allOn = bindings.stream().allMatch(b -> {
                                Boolean v = (Boolean)modBindings.get(b);
                                return v == null || v != false;
                            });
                            boolean newVal = !allOn;
                            for (String b2 : bindings) {
                                modBindings.put(b2, newVal);
                            }
                            this.persistDisabledBindings();
                            this.markBindingLayoutDirty();
                        }
                        return true;
                    }
                }
                return super.mouseClicked(mouseX, mouseY, button);
            }
            if (this.isDebugMode && button == 0 && (clickedGeometry = this.debugGeometryAtMouse((int)mouseX, (int)mouseY)) != null) {
                this.jumpDebugIndex(clickedGeometry.bindingIndex);
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        } catch (Exception e) {
            this.showStatusMessage((Component)AtlasText.translatable("ui.status.ui_error", e.getMessage()));
            return true;
        }
    }

    public void onClose() {
        if (this.editModeState.isActive() && this.editModeState.canUndo() && this.confirmDialog != null && !this.confirmDialog.isVisible()) {
            this.pendingConfirmAction = PendingConfirmAction.CLOSE;
            this.confirmDialog.open(AtlasText.text("ui.confirm.discard_and_close", new Object[0]));
            return;
        }
        this.forceClose();
    }

    private void forceClose() {
        if (this.editModeState.isActive() && this.minecraft != null) {
            boolean hadPendingChanges = this.editModeState.canUndo();
            this.editModeState.discard(this.minecraft.options.keyMappings);
            if (hadPendingChanges) {
                this.invalidateBindingCache();
            }
        }
        this.cancelPendingPreparation();
        this.blurEffect = null;
        this.disposePanelBlurResources();
        this.detachRenderer();
        this.minecraft.setScreen(this.parentScreen);
    }

    private void cancelPendingPreparation() {
        KeyboardScreen.cancelStalePreparedGeometryFutures();
        this.geometryRefreshInProgress = false;
        this.geometryRefreshStartMs = 0L;
        this.rendererPrewarmInProgress = false;
        this.rendererPrewarmCompletedSteps = 0;
        this.rendererPrewarmTotalSteps = 0;
        this.activePreparedGeometryKey = null;
        this.rendererPrewarmState = null;
    }

    public void resize(Minecraft mc, int width, int height) {
        super.resize(mc, width, height);
        int fbW = mc.getWindow().getWidth();
        int fbH = mc.getWindow().getHeight();
        if (sharedBlurEffect != null) {
            sharedBlurEffect.resize(fbW, fbH);
            sharedBlurWidth = fbW;
            sharedBlurHeight = fbH;
            this.blurEffect = sharedBlurEffect;
        }
        if (this.panelBlurTarget != null) {
            this.panelBlurTarget.resize(fbW, fbH, Minecraft.ON_OSX);
        }
        if (this.panelBlurChain != null) {
            this.panelBlurChain.resize(fbW, fbH);
        }
    }

    public void removed() {
        super.removed();
        this.cancelPendingPreparation();
        this.blurEffect = null;
        this.detachRenderer();
        this.disposePanelBlurResources();
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.categoryNameDialog != null && this.categoryNameDialog.isVisible()) {
            CategoryNameDialog.Result dialogResult = this.categoryNameDialog.keyPressed(keyCode, scanCode, modifiers, KeybindAtlasClientConfig.presetCategoryColors(), this.categoryDialogUsedColorOwners());
            if (dialogResult != CategoryNameDialog.Result.NONE) {
                this.handleCategoryNameDialogResult(dialogResult);
            }
            return true;
        }
        if (this.confirmDialog != null && this.confirmDialog.isVisible()) {
            if (keyCode == 256) {
                this.confirmDialog.close();
                this.pendingConfirmAction = PendingConfirmAction.NONE;
                return true;
            }
            return true;
        }
        if (this.editDialog != null && this.editDialog.isCapturing()) {
            if (keyCode == 256) {
                if (this.editDialog.isForNewAssignment()) {
                    this.editDialog.close();
                } else {
                    this.editDialog.close();
                }
                return true;
            }
            if (keyCode == 340 || keyCode == 344 || keyCode == 341 || keyCode == 345 || keyCode == 342 || keyCode == 346) {
                return true;
            }
            InputConstants.Key key = InputConstants.getKey((int)keyCode, (int)scanCode);
            KeyModifier mod = KeyModifier.NONE;
            if ((modifiers & 1) != 0) {
                mod = KeyModifier.SHIFT;
            } else if ((modifiers & 2) != 0) {
                mod = KeyModifier.CONTROL;
            } else if ((modifiers & 4) != 0) {
                mod = KeyModifier.ALT;
            }
            this.editDialog.setCapturedKey(key, mod);
            return true;
        }
        if (this.editDialog != null && this.editDialog.isVisible()) {
            if (keyCode == 256) {
                this.editDialog.close();
                return true;
            }
            return true;
        }
        if (this.isDebugMode) {
            if (keyCode == 263) {
                this.jumpDebugIndex(this.debugIndex - 1);
                return true;
            }
            if (keyCode == 262) {
                this.jumpDebugIndex(this.debugIndex + 1);
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean charTyped(char codePoint, int modifiers) {
        if (this.categoryNameDialog != null && this.categoryNameDialog.isVisible()) {
            return this.categoryNameDialog.charTyped(codePoint, modifiers);
        }
        return super.charTyped(codePoint, modifiers);
    }

    private void handleEditModeAction(EditModeOverlay.Action action) {
        switch (action) {
            case TOGGLE_EDIT: {
                if (this.editModeState.isActive()) {
                    if (this.minecraft == null) break;
                    if (this.editModeState.canUndo()) {
                        this.editModeState.discard(this.minecraft.options.keyMappings);
                        this.invalidateBindingCache();
                    } else {
                        this.editModeState.exitEditMode();
                        this.hoveredBoxKey = null;
                        this.editPenHoveredIndex = -1;
                    }
                    this.showStatusMessage((Component)AtlasText.translatable("ui.status.edit_mode_cancelled", new Object[0]));
                    break;
                }
                if (this.minecraft == null) break;
                this.setHiddenKeysModeActive(false);
                this.editModeState.enterEditMode(this.minecraft.options.keyMappings);
                this.refreshUnassignedBindings();
                this.showStatusMessage((Component)AtlasText.translatable("ui.status.edit_mode_enabled", new Object[0]));
                break;
            }
            case TOGGLE_HIDDEN_KEYS: {
                this.toggleHiddenKeysMode();
                break;
            }
            case TOGGLE_CATEGORIES: {
                this.toggleCategoriesEnabled();
                break;
            }
            case UNDO: {
                if (!this.editModeState.canUndo() || this.minecraft == null) break;
                this.editModeState.undo(this.minecraft.options.keyMappings);
                this.invalidateBindingCache();
                this.refreshUnassignedBindings();
                break;
            }
            case DISCARD: {
                if (this.confirmDialog == null) break;
                this.pendingConfirmAction = PendingConfirmAction.DISCARD;
                this.confirmDialog.open(AtlasText.text("ui.confirm.discard_all_changes", new Object[0]));
                break;
            }
            case APPLY: {
                if (this.confirmDialog == null) break;
                this.pendingConfirmAction = PendingConfirmAction.APPLY;
                this.confirmDialog.open(AtlasText.text("ui.confirm.apply_all_changes", new Object[0]));
                break;
            }
            case RESET: {
                if (this.confirmDialog == null) break;
                this.pendingConfirmAction = PendingConfirmAction.RESET_BINDINGS;
                this.confirmDialog.open(AtlasText.text("ui.confirm.reset_all_bindings", new Object[0]));
                break;
            }
        }
    }

    private void handleConfirmAction(PendingConfirmAction action) {
        switch (action) {
            case APPLY: {
                if (this.minecraft == null) break;
                this.editModeState.confirm(this.minecraft.options);
                this.invalidateBindingCache();
                this.showStatusMessage((Component)AtlasText.translatable("ui.status.changes_applied", new Object[0]));
                break;
            }
            case DISCARD: {
                if (this.minecraft == null) break;
                this.editModeState.discard(this.minecraft.options.keyMappings);
                this.invalidateBindingCache();
                this.refreshUnassignedBindings();
                this.showStatusMessage((Component)AtlasText.translatable("ui.status.changes_discarded", new Object[0]));
                break;
            }
            case RESTORE_DEFAULTS: {
                KeybindAtlasClientConfig.restoreDefaults();
                this.markBindingLayoutDirty();
                this.disposeRenderer();
                this.init();
                this.restorePending = false;
                this.settingsOpen = false;
                this.layoutMenuOpen = false;
                this.isDebugMode = false;
                this.settingsDebugExpanded = false;
                this.showStatusMessage((Component)AtlasText.translatable("ui.status.defaults_restored", new Object[0]));
                break;
            }
            case RESET_BINDINGS: {
                if (this.minecraft == null) break;
                this.editModeState.resetAllToDefaults(this.minecraft.options.keyMappings);
                this.invalidateBindingCache();
                this.refreshUnassignedBindings();
                this.showStatusMessage((Component)AtlasText.translatable("ui.status.bindings_reset", new Object[0]));
                break;
            }
            case DELETE_CATEGORY: {
                if (!this.pendingDeleteCategoryId.isBlank() && KeybindAtlasClientConfig.deleteCustomCategory(this.pendingDeleteCategoryId)) {
                    if (this.pendingDeleteCategoryId.equals(this.selectedCategoryId)) {
                        this.selectCategory("assigned");
                    }
                    this.showStatusMessage((Component)AtlasText.translatable("ui.status.category_deleted", new Object[0]));
                    this.refreshAfterCategoryMetadataChange();
                }
                this.pendingDeleteCategoryId = "";
                break;
            }
            case CLOSE: {
                this.forceClose();
                break;
            }
            case DISCARD_FOR_DEBUG: {
                if (this.minecraft != null) {
                    this.editModeState.discard(this.minecraft.options.keyMappings);
                    this.invalidateBindingCache();
                    this.refreshUnassignedBindings();
                }
                this.setHiddenKeysModeActive(false);
                this.isDebugMode = true;
                this.settingsDebugExpanded = true;
                this.resetAnimationState();
                this.dumpDebugLog();
                this.showStatusMessage((Component)AtlasText.translatable("ui.status.debug_mode_discarded", new Object[0]));
                break;
            }
        }
    }

    private void handleEditDialogResult(KeyBindingEditDialog.Result result) {
        if (this.minecraft == null) {
            return;
        }
        KeyMapping[] keyMappings = this.minecraft.options.keyMappings;
        switch (result) {
            case REMOVE: {
                KeyMapping km = this.findEditDialogKeyMapping(keyMappings);
                if (km != null) {
                    this.editModeState.removeBinding(km);
                    this.invalidateBindingCache();
                    this.refreshUnassignedBindings();
                }
                this.editDialog.close();
                break;
            }
            case START_CAPTURE: {
                this.editDialog.startCapture();
                break;
            }
            case CONFIRM_UPDATE: {
                InputConstants.Key capturedKey = this.editDialog.getCapturedKey();
                KeyModifier capturedMod = this.editDialog.getCapturedModifier();
                if (capturedKey != null) {
                    if (this.editDialog.isForNewAssignment() && this.editDialogTranslationKey != null) {
                        KeyMapping km = this.editModeState.findKeyMappingByName(keyMappings, this.editDialogTranslationKey);
                        if (km != null) {
                            this.editModeState.updateBinding(km, capturedKey, capturedMod);
                        }
                    } else {
                        KeyMapping km = this.findEditDialogKeyMapping(keyMappings);
                        if (km != null) {
                            this.editModeState.updateBinding(km, capturedKey, capturedMod);
                        }
                    }
                    this.invalidateBindingCache();
                    this.refreshUnassignedBindings();
                }
                this.editDialog.close();
                break;
            }
            case CANCEL: {
                this.editDialog.close();
                break;
            }
        }
    }

    private KeyMapping findEditDialogKeyMapping(KeyMapping[] keyMappings) {
        if (this.editDialogTranslationKey != null) {
            return this.editModeState.findKeyMappingByName(keyMappings, this.editDialogTranslationKey);
        }
        String label = this.editDialog.getBindingLabel();
        int glfwKey = this.editDialog.getSourceGlfwKey();
        return this.editModeState.findKeyMapping(keyMappings, label, glfwKey);
    }

    private void handleUnassignedPanelAction(UnassignedBindingsPanel.PanelAction action) {
        switch (action.type) {
            case TOGGLE: {
                this.unassignedPanel.toggle();
                if (!this.unassignedPanel.isExpanded()) break;
                this.closeCategoryMode();
                this.refreshUnassignedBindings();
                this.settingsOpen = false;
                this.layoutMenuOpen = false;
                this.restorePending = false;
                this.modFilterOpen = false;
                break;
            }
            case EXPAND_MOD: {
                ArrayList<String> modNames = new ArrayList<String>(this.unassignedByMod.keySet());
                this.unassignedPanel.setModExpanded(action.modIndex, modNames);
                break;
            }
            case ASSIGN: {
                KeyMapping km;
                if (action.translationKey == null || this.minecraft == null || (km = this.editModeState.findKeyMappingByName(this.minecraft.options.keyMappings, action.translationKey)) == null) break;
                String label = KeyboardBindingCache.resolveBindingLabel(km);
                this.editDialogTranslationKey = km.getName();
                this.editDialog.openForNewAssignment(label, km.getName());
                break;
            }
        }
    }

    private void refreshUnassignedBindings() {
        if (this.minecraft != null) {
            this.unassignedByMod = this.editModeState.buildUnassignedBindings(this.minecraft.options.keyMappings);
        }
    }

    private static final class DynamicBoxEntry {
        final int x;
        final int y;
        final BoxTextLayout layout;
        final boolean hovered;
        final float boxAlpha;
        final float textAlpha;

        DynamicBoxEntry(int x, int y, BoxTextLayout layout, boolean hovered, float boxAlpha, float textAlpha) {
            this.x = x;
            this.y = y;
            this.layout = layout;
            this.hovered = hovered;
            this.boxAlpha = boxAlpha;
            this.textAlpha = textAlpha;
        }
    }

    private static final class StaticLayerPlan {
        final int housingX;
        final int housingY;
        final int housingWidth;
        final int housingHeight;
        final int[] mouseDeviceBounds;
        final List<StaticKeyEntry> keys;
        final List<StaticBoxEntry> boxes;

        StaticLayerPlan(int housingX, int housingY, int housingWidth, int housingHeight, int[] mouseDeviceBounds, List<StaticKeyEntry> keys, List<StaticBoxEntry> boxes) {
            this.housingX = housingX;
            this.housingY = housingY;
            this.housingWidth = housingWidth;
            this.housingHeight = housingHeight;
            this.mouseDeviceBounds = mouseDeviceBounds;
            this.keys = List.copyOf(keys);
            this.boxes = List.copyOf(boxes);
        }

        static StaticLayerPlan empty() {
            return new StaticLayerPlan(0, 0, 0, 0, null, List.of(), List.of());
        }

        boolean isEmpty() {
            return this.housingWidth <= 0 || this.housingHeight <= 0;
        }

        void renderBase(GuiGraphics guiGraphics, KeyboardRenderer renderer) {
            if (this.housingWidth > 0 && this.housingHeight > 0) {
                renderer.drawKeyboardHousing(guiGraphics, this.housingX, this.housingY, this.housingWidth, this.housingHeight);
            }
            if (this.mouseDeviceBounds != null) {
                ArrayList<KeyboardKey> mouseKeys = new ArrayList<KeyboardKey>();
                for (StaticKeyEntry entry : this.keys) {
                    if (!entry.button.isMouseKey) continue;
                    mouseKeys.add(entry.button);
                }
                renderer.drawMouseDevice(guiGraphics, this.mouseDeviceBounds[0], this.mouseDeviceBounds[1], this.mouseDeviceBounds[2], this.mouseDeviceBounds[3], mouseKeys, k -> {
                    for (StaticKeyEntry e : this.keys) {
                        if (e.button != k) continue;
                        return e.style;
                    }
                    return KeyboardRenderer.KeyRenderStyle.standard(KeyboardRenderer.KeySpriteVariant.UNUSED);
                });
            }
            for (StaticKeyEntry key : this.keys) {
                if (key.button.isMouseKey) continue;
                renderer.drawKey(guiGraphics, key.button, key.style, key.hasBinding);
            }
        }

        void renderBoxes(GuiGraphics guiGraphics, KeyboardRenderer renderer) {
            for (StaticBoxEntry box : this.boxes) {
                renderer.drawDynamicBox(guiGraphics, box.x, box.y, box.layout, false, 1.0f, 1.0f);
            }
        }
    }

    private static final class PreparedGeometryKey {
        final int bindingSignature;
        final int screenWidth;
        final int screenHeight;
        final int pixelScale;
        final int filterStateHash;
        final int hiddenBindingLabelsHash;
        final int customCategoriesHash;
        final int keyCategoryAssignmentsHash;
        final boolean fKeysEnabled;
        final boolean hiddenBindingsEnabled;
        final KeyboardLayouts.MainLayoutPreset keyboardLayout;

        private PreparedGeometryKey(int bindingSignature, int screenWidth, int screenHeight, int pixelScale, int filterStateHash, int hiddenBindingLabelsHash, int customCategoriesHash, int keyCategoryAssignmentsHash, boolean fKeysEnabled, boolean hiddenBindingsEnabled, KeyboardLayouts.MainLayoutPreset keyboardLayout) {
            this.bindingSignature = bindingSignature;
            this.screenWidth = screenWidth;
            this.screenHeight = screenHeight;
            this.pixelScale = pixelScale;
            this.filterStateHash = filterStateHash;
            this.hiddenBindingLabelsHash = hiddenBindingLabelsHash;
            this.customCategoriesHash = customCategoriesHash;
            this.keyCategoryAssignmentsHash = keyCategoryAssignmentsHash;
            this.fKeysEnabled = fKeysEnabled;
            this.hiddenBindingsEnabled = hiddenBindingsEnabled;
            this.keyboardLayout = keyboardLayout;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PreparedGeometryKey)) {
                return false;
            }
            PreparedGeometryKey that = (PreparedGeometryKey)other;
            return this.bindingSignature == that.bindingSignature && this.screenWidth == that.screenWidth && this.screenHeight == that.screenHeight && this.pixelScale == that.pixelScale && this.filterStateHash == that.filterStateHash && this.hiddenBindingLabelsHash == that.hiddenBindingLabelsHash && this.customCategoriesHash == that.customCategoriesHash && this.keyCategoryAssignmentsHash == that.keyCategoryAssignmentsHash && this.fKeysEnabled == that.fKeysEnabled && this.hiddenBindingsEnabled == that.hiddenBindingsEnabled && this.keyboardLayout == that.keyboardLayout;
        }

        public int hashCode() {
            int result = this.bindingSignature;
            result = 31 * result + this.screenWidth;
            result = 31 * result + this.screenHeight;
            result = 31 * result + this.pixelScale;
            result = 31 * result + this.filterStateHash;
            result = 31 * result + this.hiddenBindingLabelsHash;
            result = 31 * result + this.customCategoriesHash;
            result = 31 * result + this.keyCategoryAssignmentsHash;
            result = 31 * result + (this.fKeysEnabled ? 1 : 0);
            result = 31 * result + (this.hiddenBindingsEnabled ? 1 : 0);
            result = 31 * result + this.keyboardLayout.hashCode();
            return result;
        }
    }

    private static final class RendererPrewarmState {
        final PreparedGeometryKey key;
        final int housingWidth;
        final int housingHeight;
        final int[] mouseBounds;
        final List<KeyboardKey> mouseKeys;
        final Map<Integer, KeyboardRenderer.KeyRenderStyle> keyStyles;
        final List<RendererKeySpriteTask> keyTasks;
        final List<RendererPanelSpriteTask> panelTasks;
        final List<RendererLabelTask> labelTasks;
        boolean housingDone = false;
        boolean mouseDone = false;
        int keyIndex = 0;
        int panelIndex = 0;
        int labelIndex = 0;

        private RendererPrewarmState(PreparedGeometryKey key, int housingWidth, int housingHeight, int[] mouseBounds, List<KeyboardKey> mouseKeys, Map<Integer, KeyboardRenderer.KeyRenderStyle> keyStyles, List<RendererKeySpriteTask> keyTasks, List<RendererPanelSpriteTask> panelTasks, List<RendererLabelTask> labelTasks) {
            this.key = key;
            this.housingWidth = housingWidth;
            this.housingHeight = housingHeight;
            this.mouseBounds = mouseBounds;
            this.mouseKeys = mouseKeys;
            this.keyStyles = keyStyles;
            this.keyTasks = keyTasks;
            this.panelTasks = panelTasks;
            this.labelTasks = labelTasks;
        }

        private void prewarmNext(KeyboardRenderer renderer, int budget) {
            int remaining = Math.max(1, budget);
            while (remaining > 0 && !this.isComplete()) {
                Object task;
                if (!this.housingDone) {
                    renderer.prewarmHousingSprite(this.housingWidth, this.housingHeight);
                    this.housingDone = true;
                    --remaining;
                    continue;
                }
                if (!this.mouseDone && this.mouseBounds != null && !this.mouseKeys.isEmpty()) {
                    renderer.prewarmMouseDevice(this.mouseBounds[2], this.mouseBounds[3], this.mouseKeys, key -> this.keyStyles.getOrDefault(key.glfwKey, KeyboardRenderer.KeyRenderStyle.standard(KeyboardRenderer.KeySpriteVariant.UNUSED)));
                    this.mouseDone = true;
                    --remaining;
                    continue;
                }
                if (this.keyIndex < this.keyTasks.size()) {
                    task = this.keyTasks.get(this.keyIndex++);
                    renderer.prewarmKeySprite(((RendererKeySpriteTask)task).width, ((RendererKeySpriteTask)task).height, ((RendererKeySpriteTask)task).style);
                    --remaining;
                    continue;
                }
                if (this.panelIndex < this.panelTasks.size()) {
                    task = this.panelTasks.get(this.panelIndex++);
                    renderer.prewarmPanelSprite(((RendererPanelSpriteTask)task).width, ((RendererPanelSpriteTask)task).height, ((RendererPanelSpriteTask)task).hovered);
                    --remaining;
                    continue;
                }
                if (this.labelIndex >= this.labelTasks.size()) continue;
                task = this.labelTasks.get(this.labelIndex++);
                renderer.prewarmCenteredLabel(((RendererLabelTask)task).label, ((RendererLabelTask)task).width, ((RendererLabelTask)task).height);
                --remaining;
            }
        }

        private int totalSteps() {
            int total = this.keyTasks.size() + this.panelTasks.size() + this.labelTasks.size();
            if (this.housingWidth > 0 && this.housingHeight > 0) {
                ++total;
            }
            if (this.mouseBounds != null && !this.mouseKeys.isEmpty()) {
                ++total;
            }
            return Math.max(1, total);
        }

        private int completedSteps() {
            int total = this.keyIndex + this.panelIndex + this.labelIndex;
            if (this.housingDone && this.housingWidth > 0 && this.housingHeight > 0) {
                ++total;
            }
            if (this.mouseDone && this.mouseBounds != null && !this.mouseKeys.isEmpty()) {
                ++total;
            }
            return total;
        }

        private boolean isComplete() {
            boolean housingComplete = this.housingWidth <= 0 || this.housingHeight <= 0 || this.housingDone;
            boolean mouseComplete = this.mouseBounds == null || this.mouseKeys.isEmpty() || this.mouseDone;
            return housingComplete && mouseComplete && this.keyIndex >= this.keyTasks.size() && this.panelIndex >= this.panelTasks.size() && this.labelIndex >= this.labelTasks.size();
        }
    }

    private static enum PendingConfirmAction {
        NONE,
        APPLY,
        DISCARD,
        RESTORE_DEFAULTS,
        CLOSE,
        DISCARD_FOR_DEBUG,
        RESET_BINDINGS,
        DELETE_CATEGORY;

    }

    private static final class PreparedGeometryReuseKey {
        final int screenWidth;
        final int screenHeight;
        final int pixelScale;
        final int keyboardMinX;
        final int keyboardMaxX;
        final int keyboardMinY;
        final int keyboardMaxY;
        final int[] mouseDeviceBounds;
        final int[] allKeyStates;
        final int[] visibleKeyStates;
        final int[] anyBindingKeys;

        private PreparedGeometryReuseKey(int screenWidth, int screenHeight, int pixelScale, int keyboardMinX, int keyboardMaxX, int keyboardMinY, int keyboardMaxY, int[] mouseDeviceBounds, int[] allKeyStates, int[] visibleKeyStates, int[] anyBindingKeys) {
            this.screenWidth = screenWidth;
            this.screenHeight = screenHeight;
            this.pixelScale = pixelScale;
            this.keyboardMinX = keyboardMinX;
            this.keyboardMaxX = keyboardMaxX;
            this.keyboardMinY = keyboardMinY;
            this.keyboardMaxY = keyboardMaxY;
            this.mouseDeviceBounds = mouseDeviceBounds;
            this.allKeyStates = allKeyStates;
            this.visibleKeyStates = visibleKeyStates;
            this.anyBindingKeys = anyBindingKeys;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PreparedGeometryReuseKey)) {
                return false;
            }
            PreparedGeometryReuseKey that = (PreparedGeometryReuseKey)other;
            return this.screenWidth == that.screenWidth && this.screenHeight == that.screenHeight && this.pixelScale == that.pixelScale && this.keyboardMinX == that.keyboardMinX && this.keyboardMaxX == that.keyboardMaxX && this.keyboardMinY == that.keyboardMinY && this.keyboardMaxY == that.keyboardMaxY && Arrays.equals(this.mouseDeviceBounds, that.mouseDeviceBounds) && Arrays.equals(this.allKeyStates, that.allKeyStates) && Arrays.equals(this.visibleKeyStates, that.visibleKeyStates) && Arrays.equals(this.anyBindingKeys, that.anyBindingKeys);
        }

        public int hashCode() {
            int result = this.screenWidth;
            result = 31 * result + this.screenHeight;
            result = 31 * result + this.pixelScale;
            result = 31 * result + this.keyboardMinX;
            result = 31 * result + this.keyboardMaxX;
            result = 31 * result + this.keyboardMinY;
            result = 31 * result + this.keyboardMaxY;
            result = 31 * result + Arrays.hashCode(this.mouseDeviceBounds);
            result = 31 * result + Arrays.hashCode(this.allKeyStates);
            result = 31 * result + Arrays.hashCode(this.visibleKeyStates);
            result = 31 * result + Arrays.hashCode(this.anyBindingKeys);
            return result;
        }
    }

    private static final class PreparedGeometryRequest {
        final PreparedGeometryKey key;
        final int screenWidth;
        final int screenHeight;
        final int pixelScale;
        final KeyboardLayout layout;
        final List<KeyboardKey> keysWithBindings;
        final List<KeyboardKey> keysWithAnyBindings;
        final int visibleBindingBoxCount;
        final Map<Integer, BoxTextLayout> layoutByGlfw;
        final BoxTextLayout emptyLayout;
        final PreparedGeometryReuseKey reuseKey;

        private PreparedGeometryRequest(PreparedGeometryKey key, int screenWidth, int screenHeight, int pixelScale, KeyboardLayout layout, List<KeyboardKey> keysWithBindings, List<KeyboardKey> keysWithAnyBindings, int visibleBindingBoxCount, Map<Integer, BoxTextLayout> layoutByGlfw, BoxTextLayout emptyLayout, PreparedGeometryReuseKey reuseKey) {
            this.key = key;
            this.screenWidth = screenWidth;
            this.screenHeight = screenHeight;
            this.pixelScale = pixelScale;
            this.layout = layout;
            this.keysWithBindings = keysWithBindings;
            this.keysWithAnyBindings = keysWithAnyBindings;
            this.visibleBindingBoxCount = visibleBindingBoxCount;
            this.layoutByGlfw = Map.copyOf(layoutByGlfw);
            this.emptyLayout = emptyLayout;
            this.reuseKey = reuseKey;
        }
    }

    private static final class PreparedGeometry {
        final PreparedGeometryKey key;
        final Map<KeyboardKey, BoxPosition> boxPositions;
        final List<ConnectorGeometry> connectorGeometry;
        final int visibleBindingBoxCount;

        private PreparedGeometry(PreparedGeometryKey key, Map<KeyboardKey, BoxPosition> boxPositions, List<ConnectorGeometry> connectorGeometry, int visibleBindingBoxCount) {
            this.key = key;
            this.boxPositions = Map.copyOf(boxPositions);
            this.connectorGeometry = List.copyOf(connectorGeometry);
            this.visibleBindingBoxCount = visibleBindingBoxCount;
        }

        private static PreparedGeometry empty(PreparedGeometryKey key, int visibleBindingBoxCount) {
            return new PreparedGeometry(key, Map.of(), List.of(), visibleBindingBoxCount);
        }

        private PreparedGeometrySnapshot snapshot() {
            return new PreparedGeometrySnapshot(this.boxPositions, this.connectorGeometry, this.visibleBindingBoxCount);
        }
    }

    private static final class SequentialGeometryResult {
        final Map<KeyboardKey, BoxPosition> boxPositions;
        final List<ConnectorGeometry> connectorGeometry;

        private SequentialGeometryResult(Map<KeyboardKey, BoxPosition> boxPositions, List<ConnectorGeometry> connectorGeometry) {
            this.boxPositions = new LinkedHashMap<KeyboardKey, BoxPosition>(boxPositions);
            this.connectorGeometry = List.copyOf(connectorGeometry);
        }

        private static SequentialGeometryResult empty() {
            return new SequentialGeometryResult(Map.of(), List.of());
        }
    }

    private static final class PreparedGeometrySnapshot {
        final Map<KeyboardKey, BoxPosition> boxPositions;
        final List<ConnectorGeometry> connectorGeometry;
        final int visibleBindingBoxCount;

        private PreparedGeometrySnapshot(Map<KeyboardKey, BoxPosition> boxPositions, List<ConnectorGeometry> connectorGeometry, int visibleBindingBoxCount) {
            this.boxPositions = Map.copyOf(boxPositions);
            this.connectorGeometry = List.copyOf(connectorGeometry);
            this.visibleBindingBoxCount = visibleBindingBoxCount;
        }

        private PreparedGeometry toPreparedGeometry(PreparedGeometryKey key) {
            return new PreparedGeometry(key, this.boxPositions, this.connectorGeometry, this.visibleBindingBoxCount);
        }
    }

    private static final class RendererKeySpriteTask {
        final int width;
        final int height;
        final KeyboardRenderer.KeyRenderStyle style;

        private RendererKeySpriteTask(int width, int height, KeyboardRenderer.KeyRenderStyle style) {
            this.width = width;
            this.height = height;
            this.style = style;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof RendererKeySpriteTask)) {
                return false;
            }
            RendererKeySpriteTask that = (RendererKeySpriteTask)other;
            return this.width == that.width && this.height == that.height && this.style.equals(that.style);
        }

        public int hashCode() {
            int result = this.width;
            result = 31 * result + this.height;
            result = 31 * result + this.style.hashCode();
            return result;
        }
    }

    private static final class RendererLabelTask {
        final String label;
        final int width;
        final int height;

        private RendererLabelTask(String label, int width, int height) {
            this.label = label;
            this.width = width;
            this.height = height;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof RendererLabelTask)) {
                return false;
            }
            RendererLabelTask that = (RendererLabelTask)other;
            return this.width == that.width && this.height == that.height && this.label.equals(that.label);
        }

        public int hashCode() {
            int result = this.label.hashCode();
            result = 31 * result + this.width;
            result = 31 * result + this.height;
            return result;
        }
    }

    private static final class RendererPanelSpriteTask {
        final int width;
        final int height;
        final boolean hovered;

        private RendererPanelSpriteTask(int width, int height, boolean hovered) {
            this.width = width;
            this.height = height;
            this.hovered = hovered;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof RendererPanelSpriteTask)) {
                return false;
            }
            RendererPanelSpriteTask that = (RendererPanelSpriteTask)other;
            return this.width == that.width && this.height == that.height && this.hovered == that.hovered;
        }

        public int hashCode() {
            int result = this.width;
            result = 31 * result + this.height;
            result = 31 * result + (this.hovered ? 1 : 0);
            return result;
        }
    }

    private static final class StaticBoxEntry {
        final int x;
        final int y;
        final BoxTextLayout layout;
        final String legendCategoryId;

        StaticBoxEntry(int x, int y, BoxTextLayout layout) {
            this(x, y, layout, "");
        }

        StaticBoxEntry(int x, int y, BoxTextLayout layout, String legendCategoryId) {
            this.x = x;
            this.y = y;
            this.layout = layout;
            this.legendCategoryId = legendCategoryId;
        }
    }

    private static final class StaticKeyEntry {
        final KeyboardKey button;
        final boolean hasBinding;
        final KeyboardRenderer.KeyRenderStyle style;

        StaticKeyEntry(KeyboardKey button, boolean hasBinding, KeyboardRenderer.KeyRenderStyle style) {
            this.button = button;
            this.hasBinding = hasBinding;
            this.style = style;
        }
    }

    private static final class FilteredLayoutKey {
        final int glfwKey;
        final boolean hovered;
        final boolean editMode;
        final int visibleBindingBoxCount;

        private FilteredLayoutKey(int glfwKey, boolean hovered, boolean editMode, int visibleBindingBoxCount) {
            this.glfwKey = glfwKey;
            this.hovered = hovered;
            this.editMode = editMode;
            this.visibleBindingBoxCount = visibleBindingBoxCount;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof FilteredLayoutKey)) {
                return false;
            }
            FilteredLayoutKey that = (FilteredLayoutKey)other;
            return this.glfwKey == that.glfwKey && this.hovered == that.hovered && this.editMode == that.editMode && this.visibleBindingBoxCount == that.visibleBindingBoxCount;
        }

        public int hashCode() {
            int result = this.glfwKey;
            result = 31 * result + (this.hovered ? 1 : 0);
            result = 31 * result + (this.editMode ? 1 : 0);
            result = 31 * result + this.visibleBindingBoxCount;
            return result;
        }
    }
}

