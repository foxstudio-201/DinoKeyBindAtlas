/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 */
package com.foxstudio.dinokeybind.box;

import com.foxstudio.dinokeybind.box.BoxDimensions;
import com.foxstudio.dinokeybind.box.BoxTextRow;
import java.util.List;

public final class BoxTextLayout {
    public final List<BoxTextRow> rows;
    public final BoxDimensions dimensions;

    public BoxTextLayout(List<BoxTextRow> rows, BoxDimensions dimensions) {
        this.rows = List.copyOf(rows);
        this.dimensions = dimensions;
    }
}

