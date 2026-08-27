/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.chat.Component
 *  net.minecraftforge.client.settings.KeyModifier
 *  net.minecraftforge.fml.ModList
 */
package com.foxstudio.dinokeybind.layout;

import com.foxstudio.dinokeybind.AtlasText;
import com.foxstudio.dinokeybind.box.BoxDimensions;
import com.foxstudio.dinokeybind.box.BoxTextLayout;
import com.foxstudio.dinokeybind.box.BoxTextLayoutFactory;
import com.foxstudio.dinokeybind.layout.KeyAssignmentInfo;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.fml.ModList;

public final class KeyboardBindingCache {
    public static final int MOUSE_BUTTON_OFFSET = -100;
    private static final KeyboardBindingCache SHARED_INSTANCE = new KeyboardBindingCache();
    private static final String VANILLA_SOURCE = "Minecraft";
    private static final Map<String, String> DISPLAY_LABEL_CACHE = new HashMap<String, String>();
    private static final Map<String, String> SOURCE_NAME_CACHE = new HashMap<String, String>();
    private static final Set<String> VANILLA_NAME_SEGMENTS = Set.of("advancements", "attack", "back", "chat", "command", "drop", "forward", "fullscreen", "hotbar", "inventory", "jump", "left", "loadToolbarActivator", "pickItem", "playerlist", "right", "saveToolbarActivator", "screenshot", "smoothCamera", "socialInteractions", "spectatorOutlines", "sprint", "swapOffhand", "sneak", "togglePerspective", "use");
    private static final Set<String> VANILLA_CATEGORY_SEGMENTS = Set.of("creative", "gameplay", "inventory", "misc", "movement", "multiplayer", "ui");
    private final Map<Integer, List<KeyAssignmentInfo>> assignmentsByKey = new HashMap<Integer, List<KeyAssignmentInfo>>();
    private final Map<LayoutCacheKey, BoxTextLayout> layoutByState = new HashMap<LayoutCacheKey, BoxTextLayout>();
    private int keymapSignature = Integer.MIN_VALUE;
    private int pendingKeymapSignature = Integer.MIN_VALUE;
    private KeyMapping[] pendingKeyMappings = new KeyMapping[0];
    private int pendingKeymapIndex = 0;
    private int pendingKeymapTotal = 0;
    private BoxTextLayout emptyLayout = new BoxTextLayout(List.of(), new BoxDimensions(0, 0));

    public static KeyboardBindingCache shared() {
        return SHARED_INSTANCE;
    }

    public void markDirty() {
        this.assignmentsByKey.clear();
        this.layoutByState.clear();
        DISPLAY_LABEL_CACHE.clear();
        SOURCE_NAME_CACHE.clear();
        this.keymapSignature = Integer.MIN_VALUE;
        this.pendingKeymapSignature = Integer.MIN_VALUE;
        this.pendingKeyMappings = new KeyMapping[0];
        this.pendingKeymapIndex = 0;
        this.pendingKeymapTotal = 0;
    }

    public void clearLayoutCache() {
        this.layoutByState.clear();
    }

    public RefreshResult refreshIfNeeded(KeyMapping[] keyMappings, int maxEntries) {
        int nextSignature = KeyboardBindingCache.computeKeymapSignature(keyMappings);
        if (nextSignature != this.keymapSignature && nextSignature != this.pendingKeymapSignature) {
            this.beginIncrementalRebuild(nextSignature, keyMappings);
        }
        if (this.pendingKeymapSignature == Integer.MIN_VALUE) {
            return new RefreshResult(false, true, 0, 0);
        }
        int totalMappings = this.pendingKeymapTotal;
        boolean changed = maxEntries > 0 && this.processIncrementalRebuild(maxEntries);
        boolean complete = this.pendingKeymapSignature == Integer.MIN_VALUE;
        int processedMappings = complete ? totalMappings : this.pendingKeymapIndex;
        return new RefreshResult(changed, complete, processedMappings, totalMappings);
    }

    public boolean hasBinding(int glfwKey) {
        return this.assignmentsByKey.containsKey(glfwKey);
    }

    public BoxTextLayout getBoxTextLayout(int glfwKey, boolean hovered, boolean editMode, int visibleBindingBoxCount, BoxTextLayoutFactory layoutFactory) {
        List<KeyAssignmentInfo> assignments = this.assignmentsByKey.get(glfwKey);
        if (assignments == null || assignments.isEmpty()) {
            return this.emptyLayout;
        }
        LayoutCacheKey cacheKey = new LayoutCacheKey(glfwKey, hovered, editMode, visibleBindingBoxCount);
        return this.layoutByState.computeIfAbsent(cacheKey, ignored -> layoutFactory.create(assignments, hovered, editMode, visibleBindingBoxCount));
    }

    public int completedSignature() {
        return this.keymapSignature;
    }

    private void beginIncrementalRebuild(int nextSignature, KeyMapping[] keyMappings) {
        this.assignmentsByKey.clear();
        this.layoutByState.clear();
        DISPLAY_LABEL_CACHE.clear();
        SOURCE_NAME_CACHE.clear();
        this.pendingKeymapSignature = nextSignature;
        this.pendingKeyMappings = keyMappings;
        this.pendingKeymapIndex = 0;
        this.pendingKeymapTotal = keyMappings.length;
    }

    private boolean processIncrementalRebuild(int maxEntries) {
        if (this.pendingKeymapSignature == Integer.MIN_VALUE) {
            return false;
        }
        if (this.pendingKeymapIndex >= this.pendingKeymapTotal) {
            this.keymapSignature = this.pendingKeymapSignature;
            this.pendingKeymapSignature = Integer.MIN_VALUE;
            this.pendingKeyMappings = new KeyMapping[0];
            this.pendingKeymapTotal = 0;
            this.pendingKeymapIndex = 0;
            return true;
        }
        int limit = Math.min(this.pendingKeymapTotal, this.pendingKeymapIndex + maxEntries);
        while (this.pendingKeymapIndex < limit) {
            this.addKeyMapping(this.pendingKeyMappings[this.pendingKeymapIndex]);
            ++this.pendingKeymapIndex;
        }
        this.layoutByState.clear();
        if (this.pendingKeymapIndex >= this.pendingKeymapTotal) {
            this.keymapSignature = this.pendingKeymapSignature;
            this.pendingKeymapSignature = Integer.MIN_VALUE;
            this.pendingKeyMappings = new KeyMapping[0];
            this.pendingKeymapTotal = 0;
            this.pendingKeymapIndex = 0;
        }
        return true;
    }

    private void addKeyMapping(KeyMapping keyMapping) {
        int glfwKey = this.resolveGlfwKey(keyMapping.getKey());
        List<KeyAssignmentInfo> assignments = this.assignmentsByKey.get(glfwKey);
        if (assignments == null) {
            assignments = new ArrayList<KeyAssignmentInfo>();
            this.assignmentsByKey.put(glfwKey, assignments);
        }
        assignments.add(new KeyAssignmentInfo(KeyboardBindingCache.resolveBindingLabel(keyMapping), KeyboardBindingCache.resolveSourceName(keyMapping), KeyboardBindingCache.extractModifierPrefix(keyMapping)));
    }

    private int resolveGlfwKey(InputConstants.Key inputKey) {
        if (inputKey.getType() == InputConstants.Type.MOUSE) {
            return -100 + inputKey.getValue();
        }
        return inputKey.getValue();
    }

    private static int computeKeymapSignature(KeyMapping[] keyMappings) {
        int hash = KeyboardBindingCache.currentLanguageToken().hashCode();
        for (KeyMapping keyMapping : keyMappings) {
            hash = 31 * hash + keyMapping.getName().hashCode();
            hash = 31 * hash + keyMapping.getCategory().hashCode();
            InputConstants.Key inputKey = keyMapping.getKey();
            hash = inputKey.getType() == InputConstants.Type.MOUSE ? 31 * hash + (-100 + inputKey.getValue()) : 31 * hash + inputKey.getValue();
            KeyModifier modifier = keyMapping.getKeyModifier();
            hash = 31 * hash + (modifier == null ? 0 : modifier.ordinal());
        }
        return hash;
    }

    private static String currentLanguageToken() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null || minecraft.options.languageCode == null) {
            return "en_us";
        }
        return minecraft.options.languageCode;
    }

    public static String resolveBindingLabel(KeyMapping keyMapping) {
        return DISPLAY_LABEL_CACHE.computeIfAbsent(keyMapping.getName(), translationKey -> Component.translatable((String)translationKey).getString());
    }

    public static String resolveSourceName(KeyMapping keyMapping) {
        String modId = KeyboardBindingCache.resolveModId(keyMapping);
        if (modId == null || "minecraft".equals(modId)) {
            return VANILLA_SOURCE;
        }
        return SOURCE_NAME_CACHE.computeIfAbsent(modId, KeyboardBindingCache::resolveSourceNameForModId);
    }

    private static String resolveModId(KeyMapping keyMapping) {
        String modId = KeyboardBindingCache.extractCategoryModId(keyMapping.getCategory());
        if (modId == null) {
            modId = KeyboardBindingCache.extractNameModId(keyMapping.getName());
        }
        return modId;
    }

    private static String resolveSourceNameForModId(String modId) {
        String resolvedModId = modId;
        return ModList.get().getModContainerById(modId).map(container -> container.getModInfo().getDisplayName()).filter(name -> !name.isBlank()).orElseGet(() -> KeyboardBindingCache.humanizeModId(resolvedModId));
    }

    private static String extractCategoryModId(String translationKey) {
        if (translationKey == null || translationKey.isBlank()) {
            return null;
        }
        String[] parts = translationKey.split("\\.");
        if (parts.length < 3 || !"key".equals(parts[0]) || !"categories".equals(parts[1])) {
            return null;
        }
        String candidate = KeyboardBindingCache.sanitizeModId(parts[2]);
        if (candidate == null || VANILLA_CATEGORY_SEGMENTS.contains(candidate)) {
            return null;
        }
        return candidate;
    }

    private static String extractNameModId(String translationKey) {
        if (translationKey == null || translationKey.isBlank()) {
            return null;
        }
        String[] parts = translationKey.split("\\.");
        if (parts.length < 3 || !"key".equals(parts[0])) {
            return null;
        }
        String candidate = KeyboardBindingCache.sanitizeModId(parts[1]);
        if (candidate == null || VANILLA_NAME_SEGMENTS.contains(candidate)) {
            return null;
        }
        return candidate;
    }

    private static String sanitizeModId(String candidate) {
        if (candidate == null || candidate.isBlank()) {
            return null;
        }
        for (int i = 0; i < candidate.length(); ++i) {
            boolean valid;
            char ch = candidate.charAt(i);
            boolean bl = valid = ch >= 'a' && ch <= 'z' || ch >= '0' && ch <= '9' || ch == '_' || ch == '-';
            if (valid) continue;
            return null;
        }
        return candidate;
    }

    private static String humanizeModId(String modId) {
        String[] parts = modId.split("[_-]");
        StringBuilder result = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() <= 1) continue;
            result.append(part.substring(1));
        }
        return result.length() > 0 ? result.toString() : modId;
    }

    private static String extractModifierPrefix(KeyMapping keyMapping) {
        KeyModifier modifier = keyMapping.getKeyModifier();
        if (modifier == null || modifier == KeyModifier.NONE) {
            return null;
        }
        return switch (modifier) {
            case SHIFT -> AtlasText.text("ui.modifier.shift", new Object[0]);
            case CONTROL -> AtlasText.text("ui.modifier.ctrl", new Object[0]);
            case ALT -> AtlasText.text("ui.modifier.alt", new Object[0]);
            default -> null;
        };
    }

    public List<String> sourcesWithAssignments() {
        LinkedHashSet<String> set = new LinkedHashSet<String>();
        for (List<KeyAssignmentInfo> list : this.assignmentsByKey.values()) {
            for (KeyAssignmentInfo info : list) {
                set.add(info.source);
            }
        }
        return new ArrayList<String>(set);
    }

    public List<KeyAssignmentInfo> assignmentsForKey(int glfwKey) {
        return this.assignmentsByKey.getOrDefault(glfwKey, List.of());
    }

    public Map<String, List<String>> bindingsBySource() {
        LinkedHashMap<String, LinkedHashSet> map = new LinkedHashMap<String, LinkedHashSet>();
        for (List<KeyAssignmentInfo> list : this.assignmentsByKey.values()) {
            for (KeyAssignmentInfo info : list) {
                map.computeIfAbsent(info.source, k -> new LinkedHashSet()).add(info.label);
            }
        }
        LinkedHashMap<String, List<String>> result = new LinkedHashMap<String, List<String>>();
        for (Map.Entry entry : map.entrySet()) {
            ArrayList sorted = new ArrayList((Collection)entry.getValue());
            Collections.sort(sorted);
            result.put((String)entry.getKey(), sorted);
        }
        return result;
    }

    public static final class RefreshResult {
        public final boolean changed;
        public final boolean complete;
        public final int processedMappings;
        public final int totalMappings;

        private RefreshResult(boolean changed, boolean complete, int processedMappings, int totalMappings) {
            this.changed = changed;
            this.complete = complete;
            this.processedMappings = processedMappings;
            this.totalMappings = totalMappings;
        }
    }

    private static final class LayoutCacheKey {
        final int glfwKey;
        final boolean hovered;
        final boolean editMode;
        final int visibleBindingBoxCount;

        private LayoutCacheKey(int glfwKey, boolean hovered, boolean editMode, int visibleBindingBoxCount) {
            this.glfwKey = glfwKey;
            this.hovered = hovered;
            this.editMode = editMode;
            this.visibleBindingBoxCount = visibleBindingBoxCount;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof LayoutCacheKey)) {
                return false;
            }
            LayoutCacheKey that = (LayoutCacheKey)other;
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

