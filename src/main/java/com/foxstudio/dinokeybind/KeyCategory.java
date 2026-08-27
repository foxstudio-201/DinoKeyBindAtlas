/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 */
package com.foxstudio.dinokeybind;

import com.foxstudio.dinokeybind.KeyVisualStyle;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class KeyCategory {
    public static final String DEFAULT_ID = "assigned";
    public static final String HIDDEN_ID = "hidden";
    private static final List<PresetColor> PRESET_COLORS = List.of(KeyCategory.preset("crimson", "Crimson", -4834233), KeyCategory.preset("purple", "Purple", -7256618), KeyCategory.preset("emerald", "Emerald", -14704819), KeyCategory.preset("tangerine", "Tangerine", -429290), KeyCategory.preset("amber", "Amber", -680437), KeyCategory.preset("cyan", "Cyan", -16337196), KeyCategory.preset("rose", "Rose", -1292135), KeyCategory.preset("lime", "Lime", -8074218), KeyCategory.preset("teal", "Teal", -15419226), KeyCategory.preset("copper", "Copper", -4959479));
    private static final List<KeyCategory> DEFAULT_CUSTOM_CATEGORIES = List.of(KeyCategory.custom("combat", "Combat", PRESET_COLORS.get(0).fillColor()), KeyCategory.custom("magic", "Magic", PRESET_COLORS.get(1).fillColor()), KeyCategory.custom("movement", "Movement", PRESET_COLORS.get(2).fillColor()), KeyCategory.custom("building", "Building", PRESET_COLORS.get(4).fillColor()), KeyCategory.custom("utility", "Utility", PRESET_COLORS.get(3).fillColor()), KeyCategory.custom("technology", "Technology", PRESET_COLORS.get(5).fillColor()));
    private final String id;
    private final String name;
    private final int fillColor;
    private final int textColor;
    private final boolean deletable;
    private final boolean hiddenCategory;

    private KeyCategory(String id, String name, int fillColor, int textColor, boolean deletable, boolean hiddenCategory) {
        this.id = id;
        this.name = name;
        this.fillColor = fillColor;
        this.textColor = textColor;
        this.deletable = deletable;
        this.hiddenCategory = hiddenCategory;
    }

    public static KeyCategory assignedCategory() {
        return new KeyCategory(DEFAULT_ID, "Assigned", KeyVisualStyle.keyAssignedFill(), KeyVisualStyle.keyAssignedText(), false, false);
    }

    public static KeyCategory hiddenCategory() {
        return new KeyCategory(HIDDEN_ID, "Hidden keybind", KeyVisualStyle.keyHiddenFill(), KeyVisualStyle.keyHiddenText(), false, true);
    }

    public static KeyCategory custom(String id, String name, int fillColor) {
        return KeyCategory.custom(id, name, fillColor, KeyCategory.autoTextColor(fillColor), true);
    }

    public static PresetColor preset(String id, String name, int fillColor) {
        return new PresetColor(KeyCategory.normalizeId(id), KeyCategory.sanitizeName(name), fillColor);
    }

    public static KeyCategory custom(String id, String name, int fillColor, int textColor, boolean deletable) {
        return new KeyCategory(KeyCategory.normalizeId(id), KeyCategory.sanitizeName(name), fillColor, textColor, deletable, false);
    }

    public static List<KeyCategory> defaultCustomCategories() {
        return DEFAULT_CUSTOM_CATEGORIES;
    }

    public static List<PresetColor> presetColors() {
        return PRESET_COLORS;
    }

    public static PresetColor presetColor(int fillColor) {
        return KeyCategory.presetColor(PRESET_COLORS, fillColor);
    }

    public static PresetColor presetColor(List<PresetColor> presetColors, int fillColor) {
        if (presetColors == null) {
            return null;
        }
        for (PresetColor presetColor : presetColors) {
            if (presetColor.fillColor() != fillColor) continue;
            return presetColor;
        }
        return null;
    }

    public static String presetColorName(int fillColor) {
        return KeyCategory.presetColorName(PRESET_COLORS, fillColor);
    }

    public static String presetColorName(List<PresetColor> presetColors, int fillColor) {
        PresetColor presetColor = KeyCategory.presetColor(presetColors, fillColor);
        if (presetColor != null) {
            return presetColor.name();
        }
        return String.format(Locale.ROOT, "#%06X", fillColor & 0xFFFFFF);
    }

    public static String normalizeId(String raw) {
        String normalized;
        if (raw == null) {
            return "category";
        }
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder(lower.length());
        boolean lastDash = false;
        for (int index = 0; index < lower.length(); ++index) {
            char current = lower.charAt(index);
            if (current >= 'a' && current <= 'z' || current >= '0' && current <= '9') {
                builder.append(current);
                lastDash = false;
                continue;
            }
            if (lastDash || builder.length() <= 0) continue;
            builder.append('-');
            lastDash = true;
        }
        int length = builder.length();
        if (length > 0 && builder.charAt(length - 1) == '-') {
            builder.deleteCharAt(length - 1);
        }
        if ((normalized = builder.toString()).isEmpty()) {
            return "category";
        }
        if (DEFAULT_ID.equals(normalized) || HIDDEN_ID.equals(normalized)) {
            return normalized + "-category";
        }
        return normalized;
    }

    public static String sanitizeName(String raw) {
        if (raw == null) {
            return "";
        }
        String sanitized = raw.replace('|', '/').trim().replaceAll("\\s+", " ");
        if (sanitized.length() > 24) {
            sanitized = sanitized.substring(0, 24).trim();
        }
        return sanitized;
    }

    public static int autoTextColor(int fillColor) {
        int red = fillColor >>> 16 & 0xFF;
        int green = fillColor >>> 8 & 0xFF;
        int blue = fillColor & 0xFF;
        double luminance = (0.2126 * (double)red + 0.7152 * (double)green + 0.0722 * (double)blue) / 255.0;
        return luminance >= 0.58 ? -15658216 : -1;
    }

    public String id() {
        return this.id;
    }

    public String name() {
        return this.name;
    }

    public int fillColor() {
        return this.fillColor;
    }

    public int textColor() {
        return this.textColor;
    }

    public boolean deletable() {
        return this.deletable;
    }

    public boolean isHiddenCategory() {
        return this.hiddenCategory;
    }

    public boolean isAssignedCategory() {
        return DEFAULT_ID.equals(this.id);
    }

    public boolean isCustomCategory() {
        return !this.isAssignedCategory() && !this.hiddenCategory;
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof KeyCategory)) {
            return false;
        }
        KeyCategory that = (KeyCategory)other;
        return this.fillColor == that.fillColor && this.textColor == that.textColor && this.deletable == that.deletable && this.hiddenCategory == that.hiddenCategory && this.id.equals(that.id) && this.name.equals(that.name);
    }

    public int hashCode() {
        return Objects.hash(this.id, this.name, this.fillColor, this.textColor, this.deletable, this.hiddenCategory);
    }

    public static final class PresetColor {
        private final String id;
        private final String name;
        private final int fillColor;

        private PresetColor(String id, String name, int fillColor) {
            this.id = id;
            this.name = name;
            this.fillColor = fillColor;
        }

        public String id() {
            return this.id;
        }

        public String name() {
            return this.name;
        }

        public int fillColor() {
            return this.fillColor;
        }
    }
}

