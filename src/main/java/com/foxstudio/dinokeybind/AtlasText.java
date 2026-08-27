/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 */
package com.foxstudio.dinokeybind;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class AtlasText {
    private static final String PREFIX = "dinokeybind.";

    private AtlasText() {
    }

    public static String key(String path) {
        return PREFIX + path;
    }

    public static MutableComponent translatable(String path, Object ... args) {
        return Component.translatable((String)AtlasText.key(path), (Object[])args);
    }

    public static String text(String path, Object ... args) {
        return AtlasText.translatable(path, args).getString();
    }
}

