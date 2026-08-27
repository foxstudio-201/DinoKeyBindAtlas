/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants
 *  com.mojang.blaze3d.platform.InputConstants$Key
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Options
 *  net.minecraftforge.client.settings.KeyModifier
 */
package com.foxstudio.dinokeybind.edit;

import com.foxstudio.dinokeybind.layout.KeyboardBindingCache;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraftforge.client.settings.KeyModifier;

public final class EditModeState {
    private final Map<String, OriginalBinding> originalBindings = new LinkedHashMap<String, OriginalBinding>();
    private final List<EditAction> undoHistory = new ArrayList<EditAction>();
    private boolean active = false;

    public boolean isActive() {
        return this.active;
    }

    public boolean canUndo() {
        return !this.undoHistory.isEmpty();
    }

    public void enterEditMode(KeyMapping[] keyMappings) {
        this.active = true;
        this.originalBindings.clear();
        this.undoHistory.clear();
        for (KeyMapping km : keyMappings) {
            this.originalBindings.put(km.getName(), new OriginalBinding(km.getKey(), km.getKeyModifier()));
        }
    }

    public void removeBinding(KeyMapping keyMapping) {
        this.undoHistory.add(new EditAction(keyMapping.getName(), keyMapping.getKey(), keyMapping.getKeyModifier()));
        keyMapping.setKeyModifierAndCode(KeyModifier.NONE, InputConstants.UNKNOWN);
        KeyMapping.resetMapping();
    }

    public void updateBinding(KeyMapping keyMapping, InputConstants.Key newKey, KeyModifier modifier) {
        this.undoHistory.add(new EditAction(keyMapping.getName(), keyMapping.getKey(), keyMapping.getKeyModifier()));
        keyMapping.setKeyModifierAndCode(modifier, newKey);
        KeyMapping.resetMapping();
    }

    public void undo(KeyMapping[] keyMappings) {
        if (this.undoHistory.isEmpty()) {
            return;
        }
        EditAction last = this.undoHistory.remove(this.undoHistory.size() - 1);
        for (KeyMapping km : keyMappings) {
            if (!km.getName().equals(last.keyMappingName)) continue;
            km.setKeyModifierAndCode(last.previousModifier, last.previousKey);
            break;
        }
        KeyMapping.resetMapping();
    }

    public void confirm(Options options) {
        this.active = false;
        this.originalBindings.clear();
        this.undoHistory.clear();
        options.save();
    }

    public void exitEditMode() {
        this.active = false;
        this.originalBindings.clear();
        this.undoHistory.clear();
    }

    public void discard(KeyMapping[] keyMappings) {
        for (KeyMapping km : keyMappings) {
            OriginalBinding orig = this.originalBindings.get(km.getName());
            if (orig == null) continue;
            km.setKeyModifierAndCode(orig.modifier, orig.key);
        }
        KeyMapping.resetMapping();
        this.active = false;
        this.originalBindings.clear();
        this.undoHistory.clear();
    }

    public void resetAllToDefaults(KeyMapping[] keyMappings) {
        for (KeyMapping km : keyMappings) {
            if (km.getKey().equals((Object)km.getDefaultKey()) && km.getKeyModifier() == KeyModifier.NONE) continue;
            this.undoHistory.add(new EditAction(km.getName(), km.getKey(), km.getKeyModifier()));
        }
        for (KeyMapping km : keyMappings) {
            km.setKeyModifierAndCode(KeyModifier.NONE, km.getDefaultKey());
        }
        KeyMapping.resetMapping();
    }

    public KeyMapping findKeyMapping(KeyMapping[] keyMappings, String displayLabel, int glfwKey) {
        for (KeyMapping km : keyMappings) {
            String label = KeyboardBindingCache.resolveBindingLabel(km);
            InputConstants.Key inputKey = km.getKey();
            int key = inputKey.getType() == InputConstants.Type.MOUSE ? -100 + inputKey.getValue() : inputKey.getValue();
            if (!label.equals(displayLabel) || key != glfwKey) continue;
            return km;
        }
        return null;
    }

    public KeyMapping findKeyMappingByName(KeyMapping[] keyMappings, String translationKey) {
        for (KeyMapping km : keyMappings) {
            if (!km.getName().equals(translationKey)) continue;
            return km;
        }
        return null;
    }

    public Map<String, List<UnassignedEntry>> buildUnassignedBindings(KeyMapping[] keyMappings) {
        LinkedHashMap<String, List<UnassignedEntry>> result = new LinkedHashMap<String, List<UnassignedEntry>>();
        for (KeyMapping km : keyMappings) {
            if (!km.getKey().equals((Object)InputConstants.UNKNOWN)) continue;
            String source = KeyboardBindingCache.resolveSourceName(km);
            String label = KeyboardBindingCache.resolveBindingLabel(km);
            result.computeIfAbsent(source, k -> new ArrayList()).add(new UnassignedEntry(label, km.getName()));
        }
        for (List<UnassignedEntry> list : result.values()) {
            list.sort((a, b) -> a.label.compareToIgnoreCase(b.label));
        }
        return result;
    }

    public int countUnassigned(KeyMapping[] keyMappings) {
        int count = 0;
        for (KeyMapping km : keyMappings) {
            if (!km.getKey().equals((Object)InputConstants.UNKNOWN)) continue;
            ++count;
        }
        return count;
    }

    private static final class OriginalBinding {
        final InputConstants.Key key;
        final KeyModifier modifier;

        OriginalBinding(InputConstants.Key key, KeyModifier modifier) {
            this.key = key;
            this.modifier = modifier;
        }
    }

    private static final class EditAction {
        final String keyMappingName;
        final InputConstants.Key previousKey;
        final KeyModifier previousModifier;

        EditAction(String name, InputConstants.Key key, KeyModifier modifier) {
            this.keyMappingName = name;
            this.previousKey = key;
            this.previousModifier = modifier;
        }
    }

    public static final class UnassignedEntry {
        final String label;
        final String translationKey;

        UnassignedEntry(String label, String translationKey) {
            this.label = label;
            this.translationKey = translationKey;
        }
    }
}

