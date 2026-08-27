/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Font
 */
package com.foxstudio.dinokeybind.box;

import com.foxstudio.dinokeybind.KeyVisualStyle;
import com.foxstudio.dinokeybind.KeybindAtlasClientConfig;
import com.foxstudio.dinokeybind.box.BoxDimensions;
import com.foxstudio.dinokeybind.box.BoxTextLayout;
import com.foxstudio.dinokeybind.box.BoxTextRow;
import com.foxstudio.dinokeybind.layout.KeyAssignmentInfo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.gui.Font;

public final class BoxTextLayoutFactory {
    public static final float ASSIGNMENT_TEXT_SCALE = 0.58f;
    public static final float ASSIGNMENT_TEXT_MIN_SCALE = 0.38f;
    public static final float SOURCE_TEXT_SCALE = 0.42f;
    public static final float SOURCE_TEXT_MIN_SCALE = 0.3f;
    public static final int SOURCE_SEPARATOR_HEIGHT = 4;
    public static final int TEXT_X_PADDING = 3;
    public static final int TEXT_Y_PADDING = 2;
    public static final int ROW_GAP = 1;
    public static final int MAX_BOX_WIDTH = 97;
    public static final int MAX_HOVER_BOX_WIDTH = 119;
    public static final int EDIT_PEN_EXTRA = 14;
    public static final int EMPTY_BOX_WIDTH = 22;
    public static final int EMPTY_BOX_HEIGHT = 12;
    public static final int MODIFIER_TEXT_COLOR = -8880504;
    private static final int DENSE_VISIBLE_BOX_THRESHOLD = 20;
    private static final int FULL_DENSE_VISIBLE_BOX_THRESHOLD = 30;
    private static final float DENSE_ASSIGNMENT_TEXT_SCALE = 0.52f;
    private static final float DENSE_ASSIGNMENT_TEXT_MIN_SCALE = 0.34f;
    private static final float DENSE_SOURCE_TEXT_SCALE = 0.38f;
    private static final float DENSE_SOURCE_TEXT_MIN_SCALE = 0.28f;
    private static final int DENSE_TEXT_Y_PADDING = 1;
    private static final int DENSE_MAX_BOX_WIDTH = 88;
    private final Font font;
    private final int pixelScale;
    private final BoxTextLayout emptyLayout;
    private final Map<String, Integer> fontWidthCache = new HashMap<String, Integer>();

    public BoxTextLayoutFactory(Font font, int pixelScale) {
        this.font = font;
        this.pixelScale = pixelScale;
        this.emptyLayout = this.createEmptyLayout();
    }

    private int cachedFontWidth(String text) {
        Integer cached = this.fontWidthCache.get(text);
        if (cached != null) {
            return cached;
        }
        int width = this.font.width(text);
        this.fontWidthCache.put(text, width);
        return width;
    }

    public BoxTextLayout create(List<KeyAssignmentInfo> assignments, boolean hovered) {
        return this.create(assignments, hovered, false, 0);
    }

    public BoxTextLayout create(List<KeyAssignmentInfo> assignments, boolean hovered, boolean editMode) {
        return this.create(assignments, hovered, editMode, 0);
    }

    public BoxTextLayout create(List<KeyAssignmentInfo> assignments, boolean hovered, boolean editMode, int visibleBindingBoxCount) {
        List<RowSpec> specs;
        if (assignments == null || assignments.isEmpty()) {
            return this.emptyLayout;
        }
        LayoutTuning tuning = this.resolveLayoutTuning(hovered, visibleBindingBoxCount);
        List<RowSpec> list = specs = hovered ? this.buildHoveredSpecs(assignments, tuning) : this.buildCompactSpecs(assignments, tuning);
        if (specs.isEmpty()) {
            return this.emptyLayout;
        }
        int horizontalPadding = 6 * this.pixelScale;
        int verticalPadding = tuning.verticalPadding * this.pixelScale;
        int rowGap = tuning.rowGap * this.pixelScale;
        int extraWidth = editMode && hovered ? 14 * this.pixelScale : 0;
        int maxBoxWidth = tuning.maxBoxWidth * this.pixelScale + extraWidth;
        int measuredWidth = 2 * this.pixelScale;
        ArrayList<Float> rowScales = new ArrayList<Float>(specs.size());
        ArrayList<Integer> rowHeights = new ArrayList<Integer>(specs.size());
        for (RowSpec spec : specs) {
            if (spec.kind == BoxTextRow.Kind.SEPARATOR) {
                rowScales.add(Float.valueOf(1.0f));
                rowHeights.add(spec.fixedHeight * this.pixelScale);
                continue;
            }
            int rowWidth = this.cachedFontWidth(spec.text);
            float rowScale = this.scaleForWidth(rowWidth, spec.baseScale, spec.minScale, maxBoxWidth - horizontalPadding);
            rowScales.add(Float.valueOf(rowScale));
            Objects.requireNonNull(this.font);
            rowHeights.add(Math.max(1, Math.round(9.0f * rowScale)));
            measuredWidth = Math.max(measuredWidth, Math.round((float)rowWidth * rowScale) + horizontalPadding);
        }
        int boxWidth = Math.min(measuredWidth + extraWidth, maxBoxWidth);
        int totalTextHeight = 0;
        for (int i = 0; i < rowHeights.size(); ++i) {
            totalTextHeight += ((Integer)rowHeights.get(i)).intValue();
            if (i + 1 >= rowHeights.size()) continue;
            totalTextHeight += rowGap;
        }
        int boxHeight = totalTextHeight + verticalPadding * 2;
        ArrayList<BoxTextRow> rows = new ArrayList<BoxTextRow>(specs.size());
        int yOffset = verticalPadding;
        for (int i = 0; i < specs.size(); ++i) {
            RowSpec spec = specs.get(i);
            if (spec.kind == BoxTextRow.Kind.SEPARATOR) {
                rows.add(BoxTextRow.separator(spec.color, yOffset, (Integer)rowHeights.get(i)));
            } else if (spec.kind == BoxTextRow.Kind.RIGHT_TEXT) {
                rows.add(BoxTextRow.rightText(spec.text, ((Float)rowScales.get(i)).floatValue(), spec.color, yOffset, (Integer)rowHeights.get(i)));
            } else {
                rows.add(BoxTextRow.text(spec.text, ((Float)rowScales.get(i)).floatValue(), spec.color, yOffset, (Integer)rowHeights.get(i)));
            }
            yOffset += ((Integer)rowHeights.get(i)).intValue();
            if (i + 1 >= specs.size()) continue;
            yOffset += rowGap;
        }
        return new BoxTextLayout(rows, new BoxDimensions(boxWidth, boxHeight));
    }

    public BoxTextLayout emptyLayout() {
        return this.emptyLayout;
    }

    private BoxTextLayout createEmptyLayout() {
        return new BoxTextLayout(List.of(), new BoxDimensions(22 * this.pixelScale, 12 * this.pixelScale));
    }

    private LayoutTuning resolveLayoutTuning(boolean hovered, int visibleBindingBoxCount) {
        if (hovered) {
            return new LayoutTuning(0.58f, 0.38f, 0.42f, 0.3f, 2, 1, 119);
        }
        float denseProgress = this.denseProgress(visibleBindingBoxCount);
        return new LayoutTuning(BoxTextLayoutFactory.lerp(0.58f, 0.52f, denseProgress), BoxTextLayoutFactory.lerp(0.38f, 0.34f, denseProgress), BoxTextLayoutFactory.lerp(0.42f, 0.38f, denseProgress), BoxTextLayoutFactory.lerp(0.3f, 0.28f, denseProgress), BoxTextLayoutFactory.lerpInt(2, 1, denseProgress), 1, BoxTextLayoutFactory.lerpInt(97, 88, denseProgress));
    }

    private float denseProgress(int visibleBindingBoxCount) {
        if (visibleBindingBoxCount <= 20) {
            return 0.0f;
        }
        float range = 10.0f;
        if (range <= 0.0f) {
            return 1.0f;
        }
        return BoxTextLayoutFactory.clamp01((float)(visibleBindingBoxCount - 20) / range);
    }

    private float scaleForWidth(int textWidth, float baseScale, float minScale, int availableWidth) {
        float scaledBase = baseScale * (float)this.pixelScale;
        float scaledMin = minScale * (float)this.pixelScale;
        if (textWidth <= 0 || availableWidth <= 0) {
            return scaledBase;
        }
        return Math.max(scaledMin, Math.min(scaledBase, (float)availableWidth / (float)textWidth));
    }

    private List<RowSpec> buildCompactSpecs(List<KeyAssignmentInfo> assignments, LayoutTuning tuning) {
        ArrayList<RowSpec> specs = new ArrayList<RowSpec>(assignments.size());
        int maxShown = Math.max(1, KeybindAtlasClientConfig.maxUnhoveredAssignments());
        int totalValid = 0;
        for (KeyAssignmentInfo a : assignments) {
            if (a.label == null || a.label.isEmpty()) continue;
            ++totalValid;
        }
        int added = 0;
        for (KeyAssignmentInfo assignment : assignments) {
            if (assignment.label == null || assignment.label.isEmpty()) continue;
            if (added < maxShown) {
                specs.add(RowSpec.text(assignment.label, tuning.assignmentScale, tuning.assignmentMinScale, KeyVisualStyle.boxText()));
                ++added;
                continue;
            }
            int remaining = totalValid - maxShown;
            specs.add(RowSpec.rightText("+" + remaining, tuning.sourceScale, tuning.sourceMinScale, KeyVisualStyle.boxSourceText()));
            break;
        }
        return specs;
    }

    private List<RowSpec> buildHoveredSpecs(List<KeyAssignmentInfo> assignments, LayoutTuning tuning) {
        LinkedHashMap<String, List<KeyAssignmentInfo>> groups = new LinkedHashMap<String, List<KeyAssignmentInfo>>();
        for (KeyAssignmentInfo assignment : assignments) {
            if (assignment.label == null || assignment.label.isEmpty()) continue;
            String source = assignment.source == null ? "" : assignment.source;
            groups.computeIfAbsent(source, ignored -> new ArrayList()).add(assignment);
        }
        ArrayList<RowSpec> specs = new ArrayList<RowSpec>(assignments.size() * 2);
        boolean addSeparatorBeforeGroup = false;
        for (Map.Entry<String, List<KeyAssignmentInfo>> entry : groups.entrySet()) {
            String source;
            if (addSeparatorBeforeGroup) {
                specs.add(RowSpec.separator(KeyVisualStyle.boxSourceText(), 4));
            }
            if (!(source = entry.getKey()).isEmpty()) {
                specs.add(RowSpec.text(source, tuning.sourceScale, tuning.sourceMinScale, KeyVisualStyle.boxSourceText()));
            }
            for (KeyAssignmentInfo assignment : entry.getValue()) {
                if (assignment.modifierPrefix != null && !assignment.modifierPrefix.isEmpty()) {
                    specs.add(RowSpec.text("[" + assignment.modifierPrefix + "]", tuning.sourceScale, tuning.sourceMinScale, -8880504));
                }
                specs.add(RowSpec.text(assignment.label, tuning.assignmentScale, tuning.assignmentMinScale, KeyVisualStyle.boxText()));
            }
            addSeparatorBeforeGroup = true;
        }
        return specs;
    }

    private static float lerp(float start, float end, float t) {
        return start + (end - start) * BoxTextLayoutFactory.clamp01(t);
    }

    private static int lerpInt(int start, int end, float t) {
        return Math.round(BoxTextLayoutFactory.lerp(start, end, t));
    }

    private static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    private static final class LayoutTuning {
        final float assignmentScale;
        final float assignmentMinScale;
        final float sourceScale;
        final float sourceMinScale;
        final int verticalPadding;
        final int rowGap;
        final int maxBoxWidth;

        private LayoutTuning(float assignmentScale, float assignmentMinScale, float sourceScale, float sourceMinScale, int verticalPadding, int rowGap, int maxBoxWidth) {
            this.assignmentScale = assignmentScale;
            this.assignmentMinScale = assignmentMinScale;
            this.sourceScale = sourceScale;
            this.sourceMinScale = sourceMinScale;
            this.verticalPadding = verticalPadding;
            this.rowGap = rowGap;
            this.maxBoxWidth = maxBoxWidth;
        }
    }

    private static final class RowSpec {
        final BoxTextRow.Kind kind;
        final String text;
        final float baseScale;
        final float minScale;
        final int color;
        final int fixedHeight;

        private RowSpec(BoxTextRow.Kind kind, String text, float baseScale, float minScale, int color, int fixedHeight) {
            this.kind = kind;
            this.text = text;
            this.baseScale = baseScale;
            this.minScale = minScale;
            this.color = color;
            this.fixedHeight = fixedHeight;
        }

        static RowSpec text(String text, float baseScale, float minScale, int color) {
            return new RowSpec(BoxTextRow.Kind.TEXT, text, baseScale, minScale, color, 0);
        }

        static RowSpec rightText(String text, float baseScale, float minScale, int color) {
            return new RowSpec(BoxTextRow.Kind.RIGHT_TEXT, text, baseScale, minScale, color, 0);
        }

        static RowSpec separator(int color, int fixedHeight) {
            return new RowSpec(BoxTextRow.Kind.SEPARATOR, "", 1.0f, 1.0f, color, fixedHeight);
        }
    }
}

