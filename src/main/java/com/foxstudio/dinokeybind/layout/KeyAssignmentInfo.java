/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 */
package com.foxstudio.dinokeybind.layout;

public final class KeyAssignmentInfo {
    public final String label;
    public final String source;
    public final String modifierPrefix;

    public KeyAssignmentInfo(String label, String source) {
        this(label, source, null);
    }

    public KeyAssignmentInfo(String label, String source, String modifierPrefix) {
        this.label = label;
        this.source = source;
        this.modifierPrefix = modifierPrefix;
    }
}

