/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 */
package com.foxstudio.dinokeybind.box;

public final class BoxTextRow {
    public final Kind kind;
    public final String text;
    public final float scale;
    public final int color;
    public final int yOffset;
    public final int height;

    private BoxTextRow(Kind kind, String text, float scale, int color, int yOffset, int height) {
        this.kind = kind;
        this.text = text;
        this.scale = scale;
        this.color = color;
        this.yOffset = yOffset;
        this.height = height;
    }

    public static BoxTextRow text(String text, float scale, int color, int yOffset, int height) {
        return new BoxTextRow(Kind.TEXT, text, scale, color, yOffset, height);
    }

    public static BoxTextRow rightText(String text, float scale, int color, int yOffset, int height) {
        return new BoxTextRow(Kind.RIGHT_TEXT, text, scale, color, yOffset, height);
    }

    public static BoxTextRow separator(int color, int yOffset, int height) {
        return new BoxTextRow(Kind.SEPARATOR, "", 1.0f, color, yOffset, height);
    }

    public static enum Kind {
        TEXT,
        RIGHT_TEXT,
        SEPARATOR;

    }
}

