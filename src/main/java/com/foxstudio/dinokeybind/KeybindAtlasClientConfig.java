/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$ConfigValue
 *  net.minecraftforge.common.ForgeConfigSpec$DoubleValue
 *  net.minecraftforge.common.ForgeConfigSpec$EnumValue
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 */
package com.foxstudio.dinokeybind;

import com.foxstudio.dinokeybind.AtlasText;
import com.foxstudio.dinokeybind.KeyCategory;
import com.foxstudio.dinokeybind.KeyVisualStyle;
import com.foxstudio.dinokeybind.layout.KeyboardLayouts;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraftforge.common.ForgeConfigSpec;

public final class KeybindAtlasClientConfig {
    public static final ForgeConfigSpec SPEC;
    private static final ClientValues CLIENT;

    private KeybindAtlasClientConfig() {
    }

    private static String configKey(String path) {
        return AtlasText.key("config." + path);
    }

    public static int defaultPixelScale() {
        return ((PixelScale)((Object)KeybindAtlasClientConfig.CLIENT.defaultPixelScale.get())).scale;
    }

    public static KeyboardLayouts.MainLayoutPreset keyboardLayout() {
        return (KeyboardLayouts.MainLayoutPreset)((Object)KeybindAtlasClientConfig.CLIENT.keyboardLayout.get());
    }

    public static boolean animationsEnabled() {
        return (Boolean)KeybindAtlasClientConfig.CLIENT.animationsEnabled.get();
    }

    public static boolean fKeysEnabled() {
        return (Boolean)KeybindAtlasClientConfig.CLIENT.fKeysEnabled.get();
    }

    public static boolean allKeysEnabled() {
        return (Boolean)KeybindAtlasClientConfig.CLIENT.allKeysEnabled.get();
    }

    public static boolean backgroundBlurEnabled() {
        return (Boolean)KeybindAtlasClientConfig.CLIENT.backgroundBlurEnabled.get();
    }

    public static void setBackgroundBlurEnabled(boolean enabled) {
        KeybindAtlasClientConfig.CLIENT.backgroundBlurEnabled.set(enabled);
        KeybindAtlasClientConfig.CLIENT.backgroundBlurEnabled.save();
    }

    public static int backgroundBlurStrength() {
        return (Integer)KeybindAtlasClientConfig.CLIENT.backgroundBlurStrength.get();
    }

    public static void setBackgroundBlurStrength(int strength) {
        KeybindAtlasClientConfig.CLIENT.backgroundBlurStrength.set(strength);
        KeybindAtlasClientConfig.CLIENT.backgroundBlurStrength.save();
    }

    public static boolean alternatingLineColorsEnabled() {
        return (Boolean)KeybindAtlasClientConfig.CLIENT.alternatingLineColorsEnabled.get();
    }

    public static void setAlternatingLineColorsEnabled(boolean enabled) {
        KeybindAtlasClientConfig.CLIENT.alternatingLineColorsEnabled.set(enabled);
        KeybindAtlasClientConfig.CLIENT.alternatingLineColorsEnabled.save();
    }

    public static float panelOpacity() {
        return ((Double)KeybindAtlasClientConfig.CLIENT.panelOpacity.get()).floatValue();
    }

    public static void setPanelOpacity(float opacity) {
        double clamped = (double)Math.round((double)opacity * 10.0) / 10.0;
        KeybindAtlasClientConfig.CLIENT.panelOpacity.set(Math.max(0.0, Math.min(1.0, clamped)));
        KeybindAtlasClientConfig.CLIENT.panelOpacity.save();
    }

    public static boolean hiddenBindingsEnabled() {
        return (Boolean)KeybindAtlasClientConfig.CLIENT.hiddenBindingsEnabled.get();
    }

    public static boolean categoriesEnabled() {
        return (Boolean)KeybindAtlasClientConfig.CLIENT.categoriesEnabled.get();
    }

    public static boolean isHiddenBindingLabel(String label) {
        return KeybindAtlasClientConfig.hiddenBindingsEnabled() && KeybindAtlasClientConfig.hiddenBindingLabels().contains(KeybindAtlasClientConfig.normalizeHiddenBindingLabel(label));
    }

    public static List<KeyCategory> customCategories() {
        ArrayList<KeyCategory> categories = new ArrayList<KeyCategory>();
        LinkedHashSet<String> seenIds = new LinkedHashSet<String>();
        for (String entry : KeybindAtlasClientConfig.CLIENT.customCategories.get()) {
            KeyCategory category = KeybindAtlasClientConfig.parseCustomCategory(entry);
            if (category == null || !category.isCustomCategory() || !seenIds.add(category.id())) continue;
            categories.add(category);
        }
        return categories;
    }

    public static List<KeyCategory> availableCategories() {
        ArrayList<KeyCategory> categories = new ArrayList<KeyCategory>();
        categories.add(KeyCategory.assignedCategory());
        categories.add(KeyCategory.hiddenCategory());
        categories.addAll(KeybindAtlasClientConfig.customCategories());
        return categories;
    }

    public static List<KeyCategory.PresetColor> presetCategoryColors() {
        ArrayList<KeyCategory.PresetColor> presetColors = new ArrayList<KeyCategory.PresetColor>();
        LinkedHashSet<String> seenIds = new LinkedHashSet<String>();
        LinkedHashSet<Integer> seenFillColors = new LinkedHashSet<Integer>();
        for (String entry : KeybindAtlasClientConfig.CLIENT.presetCategoryColors.get()) {
            KeyCategory.PresetColor presetColor = KeybindAtlasClientConfig.parsePresetCategoryColor(entry);
            if (presetColor == null || !seenIds.add(presetColor.id()) || !seenFillColors.add(presetColor.fillColor())) continue;
            presetColors.add(presetColor);
        }
        return presetColors.isEmpty() ? KeyCategory.presetColors() : presetColors;
    }

    public static KeyCategory.PresetColor findPresetCategoryColor(int fillColor) {
        return KeyCategory.presetColor(KeybindAtlasClientConfig.presetCategoryColors(), fillColor);
    }

    public static String presetCategoryColorName(int fillColor) {
        return KeyCategory.presetColorName(KeybindAtlasClientConfig.presetCategoryColors(), fillColor);
    }

    public static KeyCategory findCustomCategory(String categoryId) {
        if (categoryId == null || categoryId.isBlank()) {
            return null;
        }
        String normalizedId = KeyCategory.normalizeId(categoryId);
        for (KeyCategory category : KeybindAtlasClientConfig.customCategories()) {
            if (!category.id().equals(normalizedId)) continue;
            return category;
        }
        return null;
    }

    public static KeyCategory findCategoryUsingFillColor(int fillColor) {
        for (KeyCategory category : KeybindAtlasClientConfig.customCategories()) {
            if (category.fillColor() != fillColor) continue;
            return category;
        }
        return null;
    }

    public static int customCategoriesHash() {
        return KeybindAtlasClientConfig.customCategories().hashCode();
    }

    public static int keyCategoryAssignmentsHash() {
        return KeybindAtlasClientConfig.keyCategoryAssignments().hashCode();
    }

    public static String customCategoryIdForKey(String label, int glfwKey) {
        return KeybindAtlasClientConfig.keyCategoryAssignments().getOrDefault(KeybindAtlasClientConfig.keyCategoryTarget(label, glfwKey), "");
    }

    public static void clearCustomCategoryForKey(String label, int glfwKey) {
        KeybindAtlasClientConfig.setCustomCategoryForKey("", label, glfwKey);
    }

    public static void setCustomCategoryForKey(String categoryId, String label, int glfwKey) {
        String target = KeybindAtlasClientConfig.keyCategoryTarget(label, glfwKey);
        if (target.isEmpty()) {
            return;
        }
        LinkedHashMap<String, String> assignments = KeybindAtlasClientConfig.keyCategoryAssignments();
        KeyCategory category = KeybindAtlasClientConfig.findCustomCategory(categoryId);
        if (category == null) {
            assignments.remove(target);
        } else {
            assignments.put(target, category.id());
        }
        KeybindAtlasClientConfig.setKeyCategoryAssignments(assignments);
    }

    public static KeyCategory createCustomCategory(String requestedName) {
        return KeybindAtlasClientConfig.createCustomCategory(requestedName, KeybindAtlasClientConfig.nextCategoryFillColor(KeybindAtlasClientConfig.customCategories(), KeybindAtlasClientConfig.presetCategoryColors()));
    }

    public static KeyCategory createCustomCategory(String requestedName, int fillColor) {
        String baseName = KeyCategory.sanitizeName(requestedName);
        if (baseName.isEmpty()) {
            return null;
        }
        List<KeyCategory> existing = KeybindAtlasClientConfig.customCategories();
        KeyCategory.PresetColor presetColor = KeybindAtlasClientConfig.findPresetCategoryColor(fillColor);
        if (presetColor == null || KeybindAtlasClientConfig.findCategoryUsingFillColor(presetColor.fillColor()) != null) {
            return null;
        }
        LinkedHashSet<String> usedNames = new LinkedHashSet<String>();
        LinkedHashSet<String> usedIds = new LinkedHashSet<String>();
        for (KeyCategory category : existing) {
            usedNames.add(category.name().toLowerCase(Locale.ROOT));
            usedIds.add(category.id());
        }
        Object uniqueName = baseName;
        int nameIndex = 2;
        while (usedNames.contains(((String)uniqueName).toLowerCase(Locale.ROOT))) {
            uniqueName = baseName + " " + nameIndex++;
        }
        String baseId = KeyCategory.normalizeId((String)uniqueName);
        Object uniqueId = baseId;
        int idIndex = 2;
        while (usedIds.contains(uniqueId) || "assigned".equals(uniqueId) || "hidden".equals(uniqueId)) {
            uniqueId = baseId + "-" + idIndex++;
        }
        KeyCategory category = KeyCategory.custom((String)uniqueId, (String)uniqueName, presetColor.fillColor(), KeyVisualStyle.keyAssignedText(), true);
        ArrayList<KeyCategory> updated = new ArrayList<KeyCategory>(existing);
        updated.add(category);
        KeybindAtlasClientConfig.setCustomCategories(updated);
        return category;
    }

    public static KeyCategory updateCustomCategory(String categoryId, String requestedName, int fillColor) {
        if (categoryId == null || categoryId.isBlank()) {
            return null;
        }
        String normalizedId = KeyCategory.normalizeId(categoryId);
        String baseName = KeyCategory.sanitizeName(requestedName);
        if (baseName.isEmpty()) {
            return null;
        }
        List<KeyCategory> existing = KeybindAtlasClientConfig.customCategories();
        KeyCategory currentCategory = null;
        for (KeyCategory category : existing) {
            if (!category.id().equals(normalizedId)) continue;
            currentCategory = category;
            break;
        }
        if (currentCategory == null) {
            return null;
        }
        KeyCategory.PresetColor presetColor = KeybindAtlasClientConfig.findPresetCategoryColor(fillColor);
        if (presetColor == null) {
            return null;
        }
        KeyCategory colorOwner = KeybindAtlasClientConfig.findCategoryUsingFillColor(fillColor);
        if (colorOwner != null && !colorOwner.id().equals(normalizedId)) {
            return null;
        }
        LinkedHashSet<String> usedNames = new LinkedHashSet<String>();
        for (KeyCategory category : existing) {
            if (category.id().equals(normalizedId)) continue;
            usedNames.add(category.name().toLowerCase(Locale.ROOT));
        }
        Object uniqueName = baseName;
        int nameIndex = 2;
        while (usedNames.contains(((String)uniqueName).toLowerCase(Locale.ROOT))) {
            uniqueName = baseName + " " + nameIndex++;
        }
        KeyCategory updatedCategory = KeyCategory.custom(currentCategory.id(), (String)uniqueName, presetColor.fillColor(), KeyVisualStyle.keyAssignedText(), true);
        ArrayList<KeyCategory> updated = new ArrayList<KeyCategory>(existing.size());
        for (KeyCategory category : existing) {
            updated.add(category.id().equals(normalizedId) ? updatedCategory : category);
        }
        KeybindAtlasClientConfig.setCustomCategories(updated);
        return updatedCategory;
    }

    public static boolean deleteCustomCategory(String categoryId) {
        if (categoryId == null || categoryId.isBlank()) {
            return false;
        }
        String normalizedId = KeyCategory.normalizeId(categoryId);
        List<KeyCategory> existing = KeybindAtlasClientConfig.customCategories();
        ArrayList<KeyCategory> updated = new ArrayList<KeyCategory>();
        boolean removed = false;
        for (KeyCategory category : existing) {
            if (category.id().equals(normalizedId)) {
                removed = true;
                continue;
            }
            updated.add(category);
        }
        if (!removed) {
            return false;
        }
        KeybindAtlasClientConfig.setCustomCategories(updated);
        LinkedHashMap<String, String> assignments = KeybindAtlasClientConfig.keyCategoryAssignments();
        assignments.entrySet().removeIf(entry -> normalizedId.equals(entry.getValue()));
        KeybindAtlasClientConfig.setKeyCategoryAssignments(assignments);
        return true;
    }

    public static int keyAssignedFill() {
        return KeybindAtlasClientConfig.CLIENT.keyAssignedFill.color();
    }

    public static int keyUnusedFill() {
        return KeybindAtlasClientConfig.CLIENT.keyUnusedFill.color();
    }

    public static int keyHiddenFill() {
        return KeybindAtlasClientConfig.CLIENT.keyHiddenFill.color();
    }

    public static int keyHoverFill() {
        return KeybindAtlasClientConfig.CLIENT.keyHoverFill.color();
    }

    public static int keyAssignedText() {
        return KeybindAtlasClientConfig.CLIENT.keyAssignedText.color();
    }

    public static int keyUnusedText() {
        return KeybindAtlasClientConfig.CLIENT.keyUnusedText.color();
    }

    public static int keyHiddenText() {
        return KeybindAtlasClientConfig.CLIENT.keyHiddenText.color();
    }

    public static int keyHoverText() {
        return KeybindAtlasClientConfig.CLIENT.keyHoverText.color();
    }

    public static int boxFill() {
        int c = KeybindAtlasClientConfig.CLIENT.boxFill.color();
        return c & 0xFFFFFF | 0xFF000000;
    }

    public static int boxHoverFill() {
        int c = KeybindAtlasClientConfig.CLIENT.boxHoverFill.color();
        return c & 0xFFFFFF | 0xFF000000;
    }

    public static int boxBorder() {
        return KeybindAtlasClientConfig.CLIENT.boxBorder.color();
    }

    public static int boxHoverBorder() {
        return KeybindAtlasClientConfig.CLIENT.boxHoverBorder.color();
    }

    public static int boxText() {
        return KeybindAtlasClientConfig.CLIENT.boxText.color();
    }

    public static int boxSourceText() {
        return KeybindAtlasClientConfig.CLIENT.boxSourceText.color();
    }

    public static int keyboardFill() {
        return KeybindAtlasClientConfig.CLIENT.keyboardFill.color();
    }

    public static int keyboardBorder() {
        return KeybindAtlasClientConfig.CLIENT.keyboardBorder.color();
    }

    public static int lineDefault() {
        return KeybindAtlasClientConfig.CLIENT.lineDefault.color();
    }

    public static int lineDefaultAlt() {
        return KeybindAtlasClientConfig.CLIENT.lineDefaultAlt.color();
    }

    public static int lineHover() {
        return KeybindAtlasClientConfig.CLIENT.lineHover.color();
    }

    public static void setDefaultPixelScale(int scale) {
        KeybindAtlasClientConfig.CLIENT.defaultPixelScale.set(PixelScale.fromScale(scale));
        KeybindAtlasClientConfig.CLIENT.defaultPixelScale.save();
    }

    public static void setKeyboardLayout(KeyboardLayouts.MainLayoutPreset layout) {
        KeyboardLayouts.MainLayoutPreset nextLayout = layout == null ? KeyboardLayouts.MainLayoutPreset.US_QWERTY : layout;
        KeybindAtlasClientConfig.CLIENT.keyboardLayout.set(nextLayout);
        KeybindAtlasClientConfig.CLIENT.keyboardLayout.save();
    }

    public static void setFKeysEnabled(boolean enabled) {
        KeybindAtlasClientConfig.CLIENT.fKeysEnabled.set(enabled);
        KeybindAtlasClientConfig.CLIENT.fKeysEnabled.save();
    }

    public static void setAllKeysEnabled(boolean enabled) {
        KeybindAtlasClientConfig.CLIENT.allKeysEnabled.set(enabled);
        KeybindAtlasClientConfig.CLIENT.allKeysEnabled.save();
    }

    public static void setAnimationsEnabled(boolean enabled) {
        KeybindAtlasClientConfig.CLIENT.animationsEnabled.set(enabled);
        KeybindAtlasClientConfig.CLIENT.animationsEnabled.save();
    }

    public static void setHiddenBindingsEnabled(boolean enabled) {
        KeybindAtlasClientConfig.CLIENT.hiddenBindingsEnabled.set(enabled);
        KeybindAtlasClientConfig.CLIENT.hiddenBindingsEnabled.save();
    }

    public static void setCategoriesEnabled(boolean enabled) {
        KeybindAtlasClientConfig.CLIENT.categoriesEnabled.set(enabled);
        KeybindAtlasClientConfig.CLIENT.categoriesEnabled.save();
    }

    public static boolean renderProfilingEnabled() {
        return (Boolean)KeybindAtlasClientConfig.CLIENT.renderProfilingEnabled.get();
    }

    public static int maxUnhoveredAssignments() {
        return (Integer)KeybindAtlasClientConfig.CLIENT.maxUnhoveredAssignments.get();
    }

    public static void setMaxUnhoveredAssignments(int max) {
        KeybindAtlasClientConfig.CLIENT.maxUnhoveredAssignments.set(max);
        KeybindAtlasClientConfig.CLIENT.maxUnhoveredAssignments.save();
    }

    public static List<String> disabledMods() {
        List raw = (List)KeybindAtlasClientConfig.CLIENT.disabledMods.get();
        return raw == null ? List.of() : List.copyOf(raw);
    }

    public static void setDisabledMods(List<String> mods) {
        KeybindAtlasClientConfig.CLIENT.disabledMods.set(mods == null ? List.of() : mods);
        KeybindAtlasClientConfig.CLIENT.disabledMods.save();
    }

    public static List<String> disabledBindings() {
        List raw = (List)KeybindAtlasClientConfig.CLIENT.disabledBindings.get();
        return raw == null ? List.of() : List.copyOf(raw);
    }

    public static void setDisabledBindings(List<String> bindings) {
        KeybindAtlasClientConfig.CLIENT.disabledBindings.set(bindings == null ? List.of() : bindings);
        KeybindAtlasClientConfig.CLIENT.disabledBindings.save();
    }

    public static void restoreDefaults() {
        KeybindAtlasClientConfig.CLIENT.defaultPixelScale.set(PixelScale.X1);
        KeybindAtlasClientConfig.CLIENT.defaultPixelScale.save();
        KeybindAtlasClientConfig.CLIENT.keyboardLayout.set(KeyboardLayouts.MainLayoutPreset.US_QWERTY);
        KeybindAtlasClientConfig.CLIENT.keyboardLayout.save();
        KeybindAtlasClientConfig.CLIENT.animationsEnabled.set(true);
        KeybindAtlasClientConfig.CLIENT.animationsEnabled.save();
        KeybindAtlasClientConfig.CLIENT.hiddenBindingsEnabled.set(true);
        KeybindAtlasClientConfig.CLIENT.hiddenBindingsEnabled.save();
        KeybindAtlasClientConfig.CLIENT.categoriesEnabled.set(true);
        KeybindAtlasClientConfig.CLIENT.categoriesEnabled.save();
        KeybindAtlasClientConfig.CLIENT.fKeysEnabled.set(false);
        KeybindAtlasClientConfig.CLIENT.fKeysEnabled.save();
        KeybindAtlasClientConfig.CLIENT.allKeysEnabled.set(true);
        KeybindAtlasClientConfig.CLIENT.allKeysEnabled.save();
        KeybindAtlasClientConfig.CLIENT.backgroundBlurEnabled.set(false);
        KeybindAtlasClientConfig.CLIENT.backgroundBlurEnabled.save();
        KeybindAtlasClientConfig.CLIENT.backgroundBlurStrength.set(1);
        KeybindAtlasClientConfig.CLIENT.backgroundBlurStrength.save();
        KeybindAtlasClientConfig.CLIENT.alternatingLineColorsEnabled.set(true);
        KeybindAtlasClientConfig.CLIENT.alternatingLineColorsEnabled.save();
        KeybindAtlasClientConfig.CLIENT.panelOpacity.set(0.4);
        KeybindAtlasClientConfig.CLIENT.panelOpacity.save();
        KeybindAtlasClientConfig.CLIENT.maxUnhoveredAssignments.set(3);
        KeybindAtlasClientConfig.CLIENT.maxUnhoveredAssignments.save();
        KeybindAtlasClientConfig.CLIENT.hiddenBindingLabels.set(KeyboardLayouts.defaultHiddenBindingLabels());
        KeybindAtlasClientConfig.CLIENT.hiddenBindingLabels.save();
        KeybindAtlasClientConfig.CLIENT.presetCategoryColors.set(KeybindAtlasClientConfig.defaultPresetCategoryEntries());
        KeybindAtlasClientConfig.CLIENT.presetCategoryColors.save();
        KeybindAtlasClientConfig.CLIENT.customCategories.set(KeybindAtlasClientConfig.defaultCustomCategoryEntries());
        KeybindAtlasClientConfig.CLIENT.customCategories.save();
        KeybindAtlasClientConfig.CLIENT.keyCategoryAssignments.set(List.of());
        KeybindAtlasClientConfig.CLIENT.keyCategoryAssignments.save();
        KeybindAtlasClientConfig.CLIENT.disabledMods.set(List.of());
        KeybindAtlasClientConfig.CLIENT.disabledMods.save();
        KeybindAtlasClientConfig.CLIENT.disabledBindings.set(List.of());
        KeybindAtlasClientConfig.CLIENT.disabledBindings.save();
        KeybindAtlasClientConfig.CLIENT.keyAssignedFill.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.keyAssignedText.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.keyUnusedFill.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.keyUnusedText.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.keyHiddenFill.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.keyHiddenText.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.keyHoverFill.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.keyHoverText.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.boxFill.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.boxHoverFill.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.boxBorder.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.boxHoverBorder.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.boxText.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.boxSourceText.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.keyboardFill.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.keyboardBorder.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.lineDefault.restoreDefault();
        KeybindAtlasClientConfig.CLIENT.lineHover.restoreDefault();
    }

    private static boolean isValidColor(Object raw) {
        String text;
        return raw instanceof String && KeybindAtlasClientConfig.tryParseColor(text = (String)raw) != null;
    }

    private static Set<String> hiddenBindingLabels() {
        LinkedHashSet<String> labels = new LinkedHashSet<String>();
        for (String label : KeybindAtlasClientConfig.CLIENT.hiddenBindingLabels.get()) {
            String normalized = KeybindAtlasClientConfig.normalizeHiddenBindingLabel(label);
            if (normalized.isEmpty()) continue;
            labels.add(normalized);
        }
        return labels;
    }

    public static List<String> configuredHiddenBindingLabels() {
        return new ArrayList<String>(KeybindAtlasClientConfig.hiddenBindingLabels());
    }

    public static int hiddenBindingLabelsHash() {
        return KeybindAtlasClientConfig.hiddenBindingLabels().hashCode();
    }

    public static void setHiddenBindingLabels(List<String> labels) {
        LinkedHashSet<String> normalizedLabels = new LinkedHashSet<String>();
        if (labels != null) {
            for (String label : labels) {
                String normalized = KeybindAtlasClientConfig.normalizeHiddenBindingLabel(label);
                if (normalized.isEmpty()) continue;
                normalizedLabels.add(normalized);
            }
        }
        KeybindAtlasClientConfig.CLIENT.hiddenBindingLabels.set(new ArrayList(normalizedLabels));
        KeybindAtlasClientConfig.CLIENT.hiddenBindingLabels.save();
    }

    public static String hiddenBindingConfigLabel(String label, int glfwKey) {
        String canonical = KeyboardLayouts.canonicalHiddenBindingLabel(glfwKey);
        if (!canonical.isEmpty()) {
            return KeybindAtlasClientConfig.hiddenBindingTarget(canonical, glfwKey);
        }
        return KeybindAtlasClientConfig.hiddenBindingTarget(label, glfwKey);
    }

    public static boolean toggleHiddenBindingLabel(String label, int glfwKey) {
        boolean hiddenNow;
        String target = KeybindAtlasClientConfig.hiddenBindingConfigLabel(label, glfwKey);
        if (target.isEmpty()) {
            return false;
        }
        LinkedHashSet<String> labels = new LinkedHashSet<String>(KeybindAtlasClientConfig.hiddenBindingLabels());
        if (labels.contains(target)) {
            labels.remove(target);
            hiddenNow = false;
        } else {
            labels.add(target);
            hiddenNow = true;
        }
        KeybindAtlasClientConfig.setHiddenBindingLabels(new ArrayList<String>(labels));
        return hiddenNow;
    }

    public static boolean setHiddenBindingForKey(String label, int glfwKey, boolean hidden) {
        boolean changed;
        String target = KeybindAtlasClientConfig.hiddenBindingConfigLabel(label, glfwKey);
        if (target.isEmpty()) {
            return false;
        }
        LinkedHashSet<String> labels = new LinkedHashSet<String>(KeybindAtlasClientConfig.hiddenBindingLabels());
        boolean bl = changed = hidden ? labels.add(target) : labels.remove(target);
        if (changed) {
            KeybindAtlasClientConfig.setHiddenBindingLabels(new ArrayList<String>(labels));
        }
        return changed;
    }

    private static String normalizeHiddenBindingLabel(String label) {
        return label == null ? "" : label.trim().toUpperCase(Locale.ROOT);
    }

    public static boolean isHiddenBindingForKey(String label, int glfwKey) {
        if (!KeybindAtlasClientConfig.hiddenBindingsEnabled()) {
            return false;
        }
        Set<String> configured = KeybindAtlasClientConfig.hiddenBindingLabels();
        String target = KeybindAtlasClientConfig.hiddenBindingConfigLabel(label, glfwKey);
        return !target.isEmpty() && configured.contains(target);
    }

    private static String hiddenBindingTarget(String label, int glfwKey) {
        String normalized = KeybindAtlasClientConfig.normalizeHiddenBindingLabel(label);
        if (normalized.isEmpty()) {
            return "";
        }
        return KeybindAtlasClientConfig.isNumpadKey(glfwKey) ? "NUM-" + normalized : normalized;
    }

    private static boolean isNumpadKey(int glfwKey) {
        return glfwKey >= 320 && glfwKey <= 329 || glfwKey == 330 || glfwKey == 331 || glfwKey == 332 || glfwKey == 333 || glfwKey == 334 || glfwKey == 335;
    }

    private static List<String> defaultCustomCategoryEntries() {
        ArrayList<String> entries = new ArrayList<String>();
        for (KeyCategory category : KeyCategory.defaultCustomCategories()) {
            entries.add(KeybindAtlasClientConfig.encodeCustomCategory(category));
        }
        return entries;
    }

    private static List<String> defaultPresetCategoryEntries() {
        ArrayList<String> entries = new ArrayList<String>();
        for (KeyCategory.PresetColor presetColor : KeyCategory.presetColors()) {
            entries.add(KeybindAtlasClientConfig.encodePresetCategoryColor(presetColor));
        }
        return entries;
    }

    private static LinkedHashMap<String, String> keyCategoryAssignments() {
        LinkedHashSet<String> validCategoryIds = new LinkedHashSet<String>();
        for (KeyCategory category : KeybindAtlasClientConfig.customCategories()) {
            validCategoryIds.add(category.id());
        }
        LinkedHashMap<String, String> assignments = new LinkedHashMap<String, String>();
        for (String entry : KeybindAtlasClientConfig.CLIENT.keyCategoryAssignments.get()) {
            CategoryAssignment assignment = KeybindAtlasClientConfig.parseCategoryAssignment(entry);
            if (assignment == null || !validCategoryIds.contains(assignment.categoryId)) continue;
            assignments.put(assignment.target, assignment.categoryId);
        }
        return assignments;
    }

    private static void setCustomCategories(List<KeyCategory> categories) {
        ArrayList<String> encoded = new ArrayList<String>();
        if (categories != null) {
            LinkedHashSet<String> seenIds = new LinkedHashSet<String>();
            for (KeyCategory category : categories) {
                if (category == null || !category.isCustomCategory() || !seenIds.add(category.id())) continue;
                encoded.add(KeybindAtlasClientConfig.encodeCustomCategory(category));
            }
        }
        KeybindAtlasClientConfig.CLIENT.customCategories.set(encoded);
        KeybindAtlasClientConfig.CLIENT.customCategories.save();
    }

    private static void setKeyCategoryAssignments(Map<String, String> assignments) {
        ArrayList<String> encoded = new ArrayList<String>();
        if (assignments != null) {
            for (Map.Entry<String, String> entry : assignments.entrySet()) {
                String target = entry.getKey();
                String categoryId = entry.getValue();
                if (target == null || target.isBlank() || categoryId == null || categoryId.isBlank()) continue;
                encoded.add(target + "::" + KeyCategory.normalizeId(categoryId));
            }
        }
        KeybindAtlasClientConfig.CLIENT.keyCategoryAssignments.set(encoded);
        KeybindAtlasClientConfig.CLIENT.keyCategoryAssignments.save();
    }

    private static String keyCategoryTarget(String label, int glfwKey) {
        return KeybindAtlasClientConfig.hiddenBindingConfigLabel(label, glfwKey);
    }

    private static KeyCategory parseCustomCategory(String raw) {
        if (raw == null) {
            return null;
        }
        String[] parts = raw.split("\\|", 4);
        if (parts.length != 4) {
            return null;
        }
        String id = KeyCategory.normalizeId(parts[0]);
        String name = KeyCategory.sanitizeName(parts[1]);
        ParsedColor fill = KeybindAtlasClientConfig.tryParseColor(parts[2]);
        ParsedColor text = KeybindAtlasClientConfig.tryParseColor(parts[3]);
        if (name.isEmpty() || fill == null || text == null) {
            return null;
        }
        return KeyCategory.custom(id, name, fill.color, text.color, true);
    }

    private static KeyCategory.PresetColor parsePresetCategoryColor(String raw) {
        if (raw == null) {
            return null;
        }
        String[] parts = raw.split("\\|", 3);
        if (parts.length != 3) {
            return null;
        }
        String id = KeyCategory.normalizeId(parts[0]);
        String name = KeyCategory.sanitizeName(parts[1]);
        ParsedColor fill = KeybindAtlasClientConfig.tryParseColor(parts[2]);
        if (id.isEmpty() || name.isEmpty() || fill == null) {
            return null;
        }
        return KeyCategory.preset(id, name, fill.color);
    }

    private static String encodeCustomCategory(KeyCategory category) {
        return category.id() + "|" + KeyCategory.sanitizeName(category.name()) + "|" + KeybindAtlasClientConfig.formatColor(category.fillColor()) + "|" + KeybindAtlasClientConfig.formatColor(category.textColor());
    }

    private static String encodePresetCategoryColor(KeyCategory.PresetColor presetColor) {
        return presetColor.id() + "|" + KeyCategory.sanitizeName(presetColor.name()) + "|" + KeybindAtlasClientConfig.formatColor(presetColor.fillColor());
    }

    private static CategoryAssignment parseCategoryAssignment(String raw) {
        if (raw == null) {
            return null;
        }
        int separatorIndex = raw.indexOf("::");
        if (separatorIndex <= 0 || separatorIndex >= raw.length() - 2) {
            return null;
        }
        String target = raw.substring(0, separatorIndex).trim();
        String categoryId = KeyCategory.normalizeId(raw.substring(separatorIndex + 2));
        if (target.isEmpty() || categoryId.isEmpty()) {
            return null;
        }
        return new CategoryAssignment(target, categoryId);
    }

    private static int nextCategoryFillColor(List<KeyCategory> existingCategories, List<KeyCategory.PresetColor> presetColors) {
        LinkedHashSet<Integer> usedColors = new LinkedHashSet<Integer>();
        for (KeyCategory category : existingCategories) {
            usedColors.add(category.fillColor());
        }
        for (KeyCategory.PresetColor presetColor : presetColors) {
            if (usedColors.contains(presetColor.fillColor())) continue;
            return presetColor.fillColor();
        }
        if (!presetColors.isEmpty()) {
            return presetColors.get(existingCategories.size() % presetColors.size()).fillColor();
        }
        return KeyVisualStyle.keyAssignedFill();
    }

    private static ParsedColor tryParseColor(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim();
        if (normalized.isEmpty()) {
            return null;
        }
        String original = normalized;
        if (normalized.startsWith("#")) {
            normalized = normalized.substring(1);
        } else if (normalized.startsWith("0x") || normalized.startsWith("0X")) {
            normalized = normalized.substring(2);
        }
        if (normalized.length() == 6 || normalized.length() == 8) {
            try {
                int color;
                long parsed = Long.parseLong(normalized, 16);
                if (normalized.length() == 6) {
                    color = (int)(0xFF000000L | parsed);
                } else {
                    int rgba = (int)parsed;
                    int r = rgba >>> 24 & 0xFF;
                    int g = rgba >>> 16 & 0xFF;
                    int b = rgba >>> 8 & 0xFF;
                    int a = rgba & 0xFF;
                    color = a << 24 | r << 16 | g << 8 | b;
                }
                String canonical = KeybindAtlasClientConfig.formatColor(color);
                return new ParsedColor(color, !canonical.equals(original));
            } catch (NumberFormatException parsed) {
                // empty catch block
            }
        }
        try {
            long parsed = Long.parseLong(original);
            int color = (int)parsed;
            return new ParsedColor(color, true);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static String formatColor(int argbColor) {
        int a = argbColor >>> 24 & 0xFF;
        int r = argbColor >>> 16 & 0xFF;
        int g = argbColor >>> 8 & 0xFF;
        int b = argbColor & 0xFF;
        return String.format("#%02X%02X%02X%02X", r, g, b, a);
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        CLIENT = new ClientValues(builder);
        SPEC = builder.build();
    }

    private static final class ClientValues {
        final ForgeConfigSpec.IntValue maxUnhoveredAssignments;
        final ForgeConfigSpec.BooleanValue renderProfilingEnabled;
        final ForgeConfigSpec.EnumValue<PixelScale> defaultPixelScale;
        final ForgeConfigSpec.EnumValue<KeyboardLayouts.MainLayoutPreset> keyboardLayout;
        final ForgeConfigSpec.BooleanValue animationsEnabled;
        final ForgeConfigSpec.BooleanValue hiddenBindingsEnabled;
        final ForgeConfigSpec.BooleanValue categoriesEnabled;
        final ForgeConfigSpec.BooleanValue fKeysEnabled;
        final ForgeConfigSpec.BooleanValue allKeysEnabled;
        final ForgeConfigSpec.BooleanValue backgroundBlurEnabled;
        final ForgeConfigSpec.IntValue backgroundBlurStrength;
        final ForgeConfigSpec.BooleanValue alternatingLineColorsEnabled;
        final ForgeConfigSpec.DoubleValue panelOpacity;
        final ForgeConfigSpec.ConfigValue<List<? extends String>> hiddenBindingLabels;
        final ForgeConfigSpec.ConfigValue<List<? extends String>> presetCategoryColors;
        final ForgeConfigSpec.ConfigValue<List<? extends String>> customCategories;
        final ForgeConfigSpec.ConfigValue<List<? extends String>> keyCategoryAssignments;
        final ForgeConfigSpec.ConfigValue<List<? extends String>> disabledMods;
        final ForgeConfigSpec.ConfigValue<List<? extends String>> disabledBindings;
        final ColorValue keyAssignedFill;
        final ColorValue keyUnusedFill;
        final ColorValue keyHiddenFill;
        final ColorValue keyHoverFill;
        final ColorValue keyAssignedText;
        final ColorValue keyUnusedText;
        final ColorValue keyHiddenText;
        final ColorValue keyHoverText;
        final ColorValue boxFill;
        final ColorValue boxHoverFill;
        final ColorValue boxBorder;
        final ColorValue boxHoverBorder;
        final ColorValue boxText;
        final ColorValue boxSourceText;
        final ColorValue keyboardFill;
        final ColorValue keyboardBorder;
        final ColorValue lineDefault;
        final ColorValue lineDefaultAlt;
        final ColorValue lineHover;

        ClientValues(ForgeConfigSpec.Builder builder) {
            builder.translation(KeybindAtlasClientConfig.configKey("display")).push("display");
            this.renderProfilingEnabled = builder.comment("When enabled, per-frame render timing is logged every 120 frames for performance diagnosis.").translation(KeybindAtlasClientConfig.configKey("display.render_profiling_enabled")).define("renderProfilingEnabled", false);
            this.defaultPixelScale = builder.comment("Default screen scale for Keybind Atlas. Valid values: X1, X2.").translation(KeybindAtlasClientConfig.configKey("display.default_pixel_scale")).defineEnum("defaultPixelScale", (Enum)PixelScale.X1);
            this.keyboardLayout = builder.comment("Keyboard layout shown by Keybind Atlas. Valid values: US_QWERTY, UK_QWERTY, ABNT2, FRENCH_AZERTY, BELGIAN_AZERTY, GERMAN_QWERTZ, SWISS_QWERTZ, SPANISH, ITALIAN, NORDIC_ISO. Legacy values AZERTY and QWERTZ are still accepted.").translation(KeybindAtlasClientConfig.configKey("display.keyboard_layout")).defineEnum("keyboardLayout", (Enum)KeyboardLayouts.MainLayoutPreset.US_QWERTY);
            this.animationsEnabled = builder.comment("Enables box entrance, connector draw-in, and hover transition animations.").translation(KeybindAtlasClientConfig.configKey("display.animations_enabled")).define("animationsEnabled", true);
            this.hiddenBindingsEnabled = builder.comment("When enabled, bindings listed in hiddenBindingLabels stay hidden to reduce clutter.").translation(KeybindAtlasClientConfig.configKey("display.hidden_bindings_enabled")).define("hiddenBindingsEnabled", true);
            this.categoriesEnabled = builder.comment("When enabled, custom category assignments and colors are applied. Hidden keybinds remain available.").translation(KeybindAtlasClientConfig.configKey("display.categories_enabled")).define("categoriesEnabled", true);
            this.hiddenBindingLabels = builder.comment(new String[]{"Key labels whose bindings should stay hidden in the atlas.", "Entries for main keyboard keys match physical slots using US QWERTY labels.", "That keeps defaults like W, A, S, D and 1-9 hidden on AZERTY and QWERTZ layouts too.", "Keys outside the main keyboard map, such as numpad and function keys, still match their visible labels.", "To target numpad keys, prefix the label with NUM-, for example \"NUM-1\" hides the numpad 1 while \"1\" hides the top-row 1 (case-insensitive).", "Examples: [\"SHIFT\", \"SPACE\", \"CTRL\"] or [\"-\", \"=\"] for the physical minus and equals slots.", "If the same label appears on multiple keys, all matching keys are affected."}).translation(KeybindAtlasClientConfig.configKey("display.hidden_binding_labels")).defineListAllowEmpty("hiddenBindingLabels", KeyboardLayouts.defaultHiddenBindingLabels(), entry -> {
                String text;
                return entry instanceof String && !KeybindAtlasClientConfig.normalizeHiddenBindingLabel(text = (String)entry).isEmpty();
            });
            this.presetCategoryColors = builder.comment(new String[]{"Preset colors shown when creating categories. Format: 'id|Name|#RRGGBBAA'.", "Each entry must use a unique id and color. Defaults include the built-in palette used by the category picker."}).translation(KeybindAtlasClientConfig.configKey("display.preset_category_colors")).defineListAllowEmpty("presetCategoryColors", KeybindAtlasClientConfig.defaultPresetCategoryEntries(), entry -> {
                String text;
                return entry instanceof String && KeybindAtlasClientConfig.parsePresetCategoryColor(text = (String)entry) != null;
            });
            this.customCategories = builder.comment(new String[]{"User-defined key categories. Format: 'id|Name|#RRGGBBAA|#RRGGBBAA'.", "Defaults include Combat, Magic, Movement, Building, Utility, and Technology."}).translation(KeybindAtlasClientConfig.configKey("display.custom_categories")).defineListAllowEmpty("customCategories", KeybindAtlasClientConfig.defaultCustomCategoryEntries(), entry -> {
                String text;
                return entry instanceof String && KeybindAtlasClientConfig.parseCustomCategory(text = (String)entry) != null;
            });
            this.keyCategoryAssignments = builder.comment(new String[]{"Per-key custom category assignments. Format: 'KeyTarget::category-id'.", "Targets follow the same key-label rules as hiddenBindingLabels, including the NUM- prefix for numpad keys."}).translation(KeybindAtlasClientConfig.configKey("display.key_category_assignments")).defineListAllowEmpty("keyCategoryAssignments", List.of(), entry -> {
                String text;
                return entry instanceof String && KeybindAtlasClientConfig.parseCategoryAssignment(text = (String)entry) != null;
            });
            this.fKeysEnabled = builder.comment("When enabled, F1-F12 keys are shown on the keyboard layout.").translation(KeybindAtlasClientConfig.configKey("display.function_keys_enabled")).define("fKeysEnabled", false);
            this.allKeysEnabled = builder.comment("When enabled, auxiliary keys (insert, delete, arrows, numpad) feature is available.").translation(KeybindAtlasClientConfig.configKey("display.all_keys_enabled")).define("allKeysEnabled", true);
            this.backgroundBlurEnabled = builder.comment("When enabled, a dark overlay is drawn behind the atlas for better readability.").translation(KeybindAtlasClientConfig.configKey("display.background_blur_enabled")).define("backgroundBlurEnabled", false);
            this.backgroundBlurStrength = builder.comment("Blur strength when background blur is enabled. Each level adds an extra blur pass. Range: 1-5, default: 1.").translation(KeybindAtlasClientConfig.configKey("display.background_blur_strength")).defineInRange("backgroundBlurStrength", 1, 1, 5);
            this.alternatingLineColorsEnabled = builder.comment("When enabled, nearby connector lines alternate between the default and alternate line colors.").translation(KeybindAtlasClientConfig.configKey("display.alternating_line_colors_enabled")).define("alternatingLineColorsEnabled", true);
            this.panelOpacity = builder.comment("Opacity of panel/info-box backgrounds. Range: 0.0 (transparent) to 1.0 (opaque), default: 0.4.").translation(KeybindAtlasClientConfig.configKey("display.panel_opacity")).defineInRange("panelOpacity", 0.4, 0.0, 1.0);
            this.maxUnhoveredAssignments = builder.comment("Maximum number of assignments shown in compact (unhovered) binding boxes. Default: 3.").translation(KeybindAtlasClientConfig.configKey("display.max_unhovered_assignments")).defineInRange("maxUnhoveredAssignments", 3, 1, 20);
            this.disabledMods = builder.comment("Mods that are disabled in the mod filter list. These mod ids/names will be hidden from the atlas when present.").translation(KeybindAtlasClientConfig.configKey("display.disabled_mods")).defineListAllowEmpty("disabledMods", List.of(), entry -> entry instanceof String && !((String)entry).isEmpty());
            this.disabledBindings = builder.comment("Individual bindings disabled in the mod filter list. Format: 'ModName::BindingLabel'.").translation(KeybindAtlasClientConfig.configKey("display.disabled_bindings")).defineListAllowEmpty("disabledBindings", List.of(), entry -> entry instanceof String && ((String)entry).contains("::"));
            builder.pop();
            builder.comment("Color values use RGBA hex format, for example #0161CCFF.");
            builder.translation(KeybindAtlasClientConfig.configKey("colors")).push("colors");
            builder.comment("Colors for keys that currently have a visible binding box.").translation(KeybindAtlasClientConfig.configKey("colors.assigned_key")).push("assignedKey");
            this.keyAssignedFill = ClientValues.color(builder, "fill", KeybindAtlasClientConfig.configKey("colors.assigned_key.fill"), -16686644);
            this.keyAssignedText = ClientValues.color(builder, "text", KeybindAtlasClientConfig.configKey("colors.assigned_key.text"), -1);
            builder.pop();
            builder.comment("Colors for keys without any binding.").translation(KeybindAtlasClientConfig.configKey("colors.unused_key")).push("unusedKey");
            this.keyUnusedFill = ClientValues.color(builder, "fill", KeybindAtlasClientConfig.configKey("colors.unused_key.fill"), -13684426);
            this.keyUnusedText = ClientValues.color(builder, "text", KeybindAtlasClientConfig.configKey("colors.unused_key.text"), -6380888);
            builder.pop();
            builder.comment("Colors for keys whose bindings are intentionally hidden to reduce clutter.").translation(KeybindAtlasClientConfig.configKey("colors.hidden_binding_key")).push("hiddenBindingKey");
            this.keyHiddenFill = ClientValues.color(builder, "fill", KeybindAtlasClientConfig.configKey("colors.hidden_binding_key.fill"), -14737115);
            this.keyHiddenText = ClientValues.color(builder, "text", KeybindAtlasClientConfig.configKey("colors.hidden_binding_key.text"), -4868683);
            builder.pop();
            builder.comment("Colors for keys in the hover-highlighted state.").translation(KeybindAtlasClientConfig.configKey("colors.hovered_key")).push("hoveredKey");
            this.keyHoverFill = ClientValues.color(builder, "fill", KeybindAtlasClientConfig.configKey("colors.hovered_key.fill"), -10570753);
            this.keyHoverText = ClientValues.color(builder, "text", KeybindAtlasClientConfig.configKey("colors.hovered_key.text"), -3090208);
            builder.pop();
            builder.comment("Colors for the binding info boxes.").translation(KeybindAtlasClientConfig.configKey("colors.binding_box")).push("bindingBox");
            this.boxFill = ClientValues.color(builder, "fill", KeybindAtlasClientConfig.configKey("colors.binding_box.fill"), -12960446);
            this.boxHoverFill = ClientValues.color(builder, "hoverFill", KeybindAtlasClientConfig.configKey("colors.binding_box.hover_fill"), -12104878);
            this.boxBorder = ClientValues.color(builder, "border", KeybindAtlasClientConfig.configKey("colors.binding_box.border"), -15000544);
            this.boxHoverBorder = ClientValues.color(builder, "hoverBorder", KeybindAtlasClientConfig.configKey("colors.binding_box.hover_border"), -9262869);
            this.boxText = ClientValues.color(builder, "text", KeybindAtlasClientConfig.configKey("colors.binding_box.text"), -1710619);
            this.boxSourceText = ClientValues.color(builder, "sourceText", KeybindAtlasClientConfig.configKey("colors.binding_box.source_text"), -6314578);
            builder.pop();
            builder.comment("Colors for the keyboard body behind the keys.").translation(KeybindAtlasClientConfig.configKey("colors.keyboard_housing")).push("keyboardHousing");
            this.keyboardFill = ClientValues.color(builder, "fill", KeybindAtlasClientConfig.configKey("colors.keyboard_housing.fill"), -15066080);
            this.keyboardBorder = ClientValues.color(builder, "border", KeybindAtlasClientConfig.configKey("colors.keyboard_housing.border"), -15921648);
            builder.pop();
            builder.comment("Colors for the connector lines between keys and binding boxes.").translation(KeybindAtlasClientConfig.configKey("colors.connector_line")).push("connectorLine");
            this.lineDefault = ClientValues.color(builder, "default", KeybindAtlasClientConfig.configKey("colors.connector_line.default"), -7696490);
            this.lineDefaultAlt = ClientValues.color(builder, "defaultAlt", KeybindAtlasClientConfig.configKey("colors.connector_line.default_alt"), -10723224);
            this.lineHover = ClientValues.color(builder, "hover", KeybindAtlasClientConfig.configKey("colors.connector_line.hover"), -7947009);
            builder.pop();
            builder.pop();
        }

        private static ColorValue color(ForgeConfigSpec.Builder builder, String name, String translationKey, int defaultColor) {
            return new ColorValue(builder, name, translationKey, defaultColor);
        }
    }

    private static enum PixelScale {
        X1(1),
        X2(2);

        final int scale;

        private PixelScale(int scale) {
            this.scale = scale;
        }

        static PixelScale fromScale(int scale) {
            return scale <= 1 ? X1 : X2;
        }
    }

    private static final class ColorValue {
        private final ForgeConfigSpec.ConfigValue<String> value;
        private final int defaultColor;

        ColorValue(ForgeConfigSpec.Builder builder, String name, String translationKey, int defaultColor) {
            this.defaultColor = defaultColor;
            this.value = builder.translation(translationKey).define(name, KeybindAtlasClientConfig.formatColor(defaultColor), KeybindAtlasClientConfig::isValidColor);
        }

        int color() {
            ParsedColor parsed = KeybindAtlasClientConfig.tryParseColor((String)this.value.get());
            if (parsed == null) {
                return this.defaultColor;
            }
            if (parsed.needsNormalization) {
                String normalized = KeybindAtlasClientConfig.formatColor(parsed.color);
                this.value.set(normalized);
                this.value.save();
            }
            return parsed.color;
        }

        void restoreDefault() {
            String normalized = KeybindAtlasClientConfig.formatColor(this.defaultColor);
            this.value.set(normalized);
            this.value.save();
        }
    }

    private static final class ParsedColor {
        final int color;
        final boolean needsNormalization;

        ParsedColor(int color, boolean needsNormalization) {
            this.color = color;
            this.needsNormalization = needsNormalization;
        }
    }

    private static final class CategoryAssignment {
        final String target;
        final String categoryId;

        private CategoryAssignment(String target, String categoryId) {
            this.target = target;
            this.categoryId = categoryId;
        }
    }
}

