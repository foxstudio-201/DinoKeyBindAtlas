/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 */
package com.foxstudio.dinokeybind.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class ShapeGeometry {
    private static final Map<PanelShapeKey, List<FillOp>> PANEL_SHAPES = new HashMap<PanelShapeKey, List<FillOp>>();
    private static final Map<ShadedKeyShapeKey, List<FillOp>> SHADED_KEY_SHAPES = new HashMap<ShadedKeyShapeKey, List<FillOp>>();

    private ShapeGeometry() {
    }

    static List<FillOp> shadedKeyShape(int width, int height, int corner, int scale) {
        return SHADED_KEY_SHAPES.computeIfAbsent(new ShadedKeyShapeKey(width, height, corner, scale), ShapeGeometry::buildShadedKeyShape);
    }

    static List<FillOp> panelShape(int width, int height, int corner, int scale) {
        return PANEL_SHAPES.computeIfAbsent(new PanelShapeKey(width, height, corner, scale), ShapeGeometry::buildPanelShape);
    }

    static int fillColor(FillRole role, int baseColor, int topColor, int wallColor, int borderColor, int bottomBorderColor) {
        switch (role) {
            case TOP: {
                return topColor;
            }
            case WALL: {
                return wallColor;
            }
            case BORDER: {
                return borderColor;
            }
            case BOTTOM_BORDER: {
                return bottomBorderColor;
            }
        }
        return baseColor;
    }

    private static List<FillOp> buildPanelShape(PanelShapeKey key) {
        ArrayList<FillOp> ops = new ArrayList<FillOp>();
        ShapeGeometry.appendRect(ops, 0, 0, key.width, key.height, FillRole.BORDER);
        int topThickness = Math.max(1, key.scale);
        int sideThickness = Math.max(1, key.scale - 1);
        int bottomThickness = Math.max(1, key.scale);
        int faceBottom = key.height - bottomThickness;
        RowOpMerger bodyMerger = new RowOpMerger();
        for (int row = 0; row < key.height; ++row) {
            int inset;
            ArrayList<RowSegment> rowSegments = new ArrayList<RowSegment>(3);
            int leftX = inset = Math.max(0, key.corner - Math.min(row, key.height - 1 - row));
            int rightX = key.width - inset;
            if (row >= faceBottom) {
                ShapeGeometry.appendRowSegment(rowSegments, leftX, rightX, FillRole.WALL);
            } else {
                FillRole faceRole;
                int leftWallEnd = leftX + sideThickness;
                int rightWallStart = rightX - sideThickness;
                FillRole fillRole = faceRole = row < topThickness ? FillRole.TOP : FillRole.FACE;
                if (leftWallEnd < rightWallStart) {
                    ShapeGeometry.appendRowSegment(rowSegments, leftX, leftWallEnd, FillRole.WALL);
                    ShapeGeometry.appendRowSegment(rowSegments, leftWallEnd, rightWallStart, faceRole);
                    ShapeGeometry.appendRowSegment(rowSegments, rightWallStart, rightX, FillRole.WALL);
                } else {
                    ShapeGeometry.appendRowSegment(rowSegments, leftX, rightX, faceRole);
                }
            }
            bodyMerger.addRow(ops, row, rowSegments);
        }
        bodyMerger.flush(ops);
        ShapeGeometry.applyBaseBottomCornerProgression(ops, key.width, key.height, Math.max(1, key.scale - 1));
        ShapeGeometry.appendRect(ops, key.corner, -key.scale, key.width - key.corner, 0, FillRole.BORDER);
        ShapeGeometry.appendRect(ops, key.corner, key.height, key.width - key.corner, key.height + key.scale, FillRole.BOTTOM_BORDER);
        ShapeGeometry.appendRect(ops, -key.scale, key.corner, 0, key.height - key.corner, FillRole.BORDER);
        ShapeGeometry.appendRect(ops, key.width, key.corner, key.width + key.scale, key.height - key.corner, FillRole.BORDER);
        for (int ci = 1; ci <= key.corner; ++ci) {
            int trim = ShapeGeometry.cornerTrimStep(ci, key.scale);
            ShapeGeometry.appendRect(ops, key.corner - ci, -key.scale + trim, key.corner - ci + 1, 0, FillRole.BORDER);
            ShapeGeometry.appendRect(ops, -key.scale + trim, key.corner - ci, 0, key.corner - ci + 1, FillRole.BORDER);
            ShapeGeometry.appendRect(ops, key.width - key.corner + ci - 1, -key.scale + trim, key.width - key.corner + ci, 0, FillRole.BORDER);
            ShapeGeometry.appendRect(ops, key.width, key.corner - ci, key.width + key.scale - trim, key.corner - ci + 1, FillRole.BORDER);
            ShapeGeometry.appendRect(ops, key.corner - ci, key.height, key.corner - ci + 1, key.height + key.scale - trim, FillRole.BOTTOM_BORDER);
            ShapeGeometry.appendRect(ops, -key.scale + trim, key.height - key.corner + ci - 1, 0, key.height - key.corner + ci, FillRole.BOTTOM_BORDER);
            ShapeGeometry.appendRect(ops, key.width - key.corner + ci - 1, key.height, key.width - key.corner + ci, key.height + key.scale - trim, FillRole.BOTTOM_BORDER);
            ShapeGeometry.appendRect(ops, key.width, key.height - key.corner + ci - 1, key.width + key.scale - trim, key.height - key.corner + ci, FillRole.BOTTOM_BORDER);
        }
        ShapeGeometry.applyFinalBottomCornerOverrides(ops, key.width, key.height, Math.max(1, key.scale - 1));
        return List.copyOf(ops);
    }

    private static List<FillOp> buildShadedKeyShape(ShadedKeyShapeKey key) {
        ArrayList<FillOp> ops = new ArrayList<FillOp>();
        ShapeGeometry.appendRect(ops, 0, 0, key.width, key.height, FillRole.BORDER);
        int sideThickness = Math.max(1, key.scale);
        int bottomThickness = Math.max(2, key.scale + 1);
        int faceBottom = key.height - bottomThickness;
        RowOpMerger bodyMerger = new RowOpMerger();
        for (int row = 0; row < key.height; ++row) {
            int inset;
            ArrayList<RowSegment> rowSegments = new ArrayList<RowSegment>(3);
            int leftX = inset = Math.max(0, key.corner - Math.min(row, key.height - 1 - row));
            int rightX = key.width - inset;
            if (row >= faceBottom) {
                ShapeGeometry.appendRowSegment(rowSegments, leftX, rightX, FillRole.WALL);
            } else {
                FillRole faceRole;
                int rowsUntilBottom = faceBottom - row;
                int innerCut = rowsUntilBottom <= sideThickness ? sideThickness - rowsUntilBottom + 1 : 0;
                int leftWallEnd = leftX + sideThickness + innerCut;
                int rightWallStart = rightX - sideThickness - innerCut;
                FillRole fillRole = faceRole = row < key.scale ? FillRole.TOP : FillRole.FACE;
                if (leftWallEnd < rightWallStart) {
                    ShapeGeometry.appendRowSegment(rowSegments, leftX, leftWallEnd, FillRole.WALL);
                    ShapeGeometry.appendRowSegment(rowSegments, leftWallEnd, rightWallStart, faceRole);
                    ShapeGeometry.appendRowSegment(rowSegments, rightWallStart, rightX, FillRole.WALL);
                } else {
                    ShapeGeometry.appendRowSegment(rowSegments, leftX, rightX, faceRole);
                }
            }
            bodyMerger.addRow(ops, row, rowSegments);
        }
        bodyMerger.flush(ops);
        ShapeGeometry.applyBaseBottomCornerProgression(ops, key.width, key.height, key.scale);
        ShapeGeometry.appendRect(ops, key.corner, -key.scale, key.width - key.corner, 0, FillRole.BORDER);
        ShapeGeometry.appendRect(ops, key.corner, key.height, key.width - key.corner, key.height + key.scale, FillRole.BOTTOM_BORDER);
        ShapeGeometry.appendRect(ops, -key.scale, key.corner, 0, key.height - key.corner, FillRole.BORDER);
        ShapeGeometry.appendRect(ops, key.width, key.corner, key.width + key.scale, key.height - key.corner, FillRole.BORDER);
        for (int ci = 1; ci <= key.corner; ++ci) {
            int trim = ShapeGeometry.cornerTrimStep(ci, key.scale);
            ShapeGeometry.appendRect(ops, key.corner - ci, -key.scale + trim, key.corner - ci + 1, 0, FillRole.BORDER);
            ShapeGeometry.appendRect(ops, -key.scale + trim, key.corner - ci, 0, key.corner - ci + 1, FillRole.BORDER);
            ShapeGeometry.appendRect(ops, key.width - key.corner + ci - 1, -key.scale + trim, key.width - key.corner + ci, 0, FillRole.BORDER);
            ShapeGeometry.appendRect(ops, key.width, key.corner - ci, key.width + key.scale - trim, key.corner - ci + 1, FillRole.BORDER);
            ShapeGeometry.appendRect(ops, key.corner - ci, key.height, key.corner - ci + 1, key.height + key.scale - trim, FillRole.BOTTOM_BORDER);
            ShapeGeometry.appendRect(ops, -key.scale + trim, key.height - key.corner + ci - 1, 0, key.height - key.corner + ci, FillRole.BOTTOM_BORDER);
            ShapeGeometry.appendRect(ops, key.width - key.corner + ci - 1, key.height, key.width - key.corner + ci, key.height + key.scale - trim, FillRole.BOTTOM_BORDER);
            ShapeGeometry.appendRect(ops, key.width, key.height - key.corner + ci - 1, key.width + key.scale - trim, key.height - key.corner + ci, FillRole.BOTTOM_BORDER);
        }
        ShapeGeometry.applyFinalBottomCornerOverrides(ops, key.width, key.height, key.scale);
        return List.copyOf(ops);
    }

    private static void appendRowSegment(List<RowSegment> rowSegments, int x1, int x2, FillRole role) {
        if (x1 < x2) {
            rowSegments.add(new RowSegment(x1, x2, role));
        }
    }

    private static void appendRect(List<FillOp> ops, int x1, int y1, int x2, int y2, FillRole role) {
        if (x1 < x2 && y1 < y2) {
            ops.add(new FillOp(x1, y1, x2, y2, role));
        }
    }

    private static void applyBaseBottomCornerProgression(List<FillOp> ops, int width, int height, int scale) {
        int step;
        for (step = 0; step < scale; ++step) {
            int stepWidth = step;
            if (stepWidth <= 0) continue;
            int rowY = height - scale + step;
            ShapeGeometry.appendRect(ops, 0, rowY, stepWidth, rowY + 1, FillRole.BOTTOM_BORDER);
            ShapeGeometry.appendRect(ops, width - stepWidth, rowY, width, rowY + 1, FillRole.BOTTOM_BORDER);
        }
        if (scale > 1) {
            for (step = 0; step < scale; ++step) {
                int rowY = height - scale + step;
                ShapeGeometry.appendRect(ops, step, rowY, step + 1, rowY + 1, FillRole.WALL);
                ShapeGeometry.appendRect(ops, width - step - 1, rowY, width - step, rowY + 1, FillRole.WALL);
            }
        }
    }

    private static void applyFinalBottomCornerOverrides(List<FillOp> ops, int width, int height, int scale) {
        int rowY;
        int step;
        if (scale <= 1) {
            return;
        }
        for (step = 0; step < scale; ++step) {
            rowY = height - scale + step;
            ShapeGeometry.appendRect(ops, 0, rowY, 1, rowY + 1, FillRole.BOTTOM_BORDER);
            ShapeGeometry.appendRect(ops, width - 1, rowY, width, rowY + 1, FillRole.BOTTOM_BORDER);
            if (step <= 0) continue;
            ShapeGeometry.appendRect(ops, step, rowY, step + 1, rowY + 1, FillRole.BOTTOM_BORDER);
            ShapeGeometry.appendRect(ops, width - step - 1, rowY, width - step, rowY + 1, FillRole.BOTTOM_BORDER);
        }
        for (step = 0; step < scale; ++step) {
            rowY = height - scale + 1 + step;
            ShapeGeometry.appendRect(ops, step, rowY, step + 1, rowY + 1, FillRole.BOTTOM_BORDER);
            ShapeGeometry.appendRect(ops, width - step - 1, rowY, width - step, rowY + 1, FillRole.BOTTOM_BORDER);
        }
    }

    private static int cornerTrimStep(int cornerIndex, int scale) {
        if (scale <= 1) {
            return 0;
        }
        if (scale == 2) {
            return cornerIndex - 1;
        }
        return Math.min(scale - 1, cornerIndex - 1);
    }

    private static final class ShadedKeyShapeKey {
        final int width;
        final int height;
        final int corner;
        final int scale;

        ShadedKeyShapeKey(int width, int height, int corner, int scale) {
            this.width = width;
            this.height = height;
            this.corner = corner;
            this.scale = scale;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ShadedKeyShapeKey)) {
                return false;
            }
            ShadedKeyShapeKey that = (ShadedKeyShapeKey)other;
            return this.width == that.width && this.height == that.height && this.corner == that.corner && this.scale == that.scale;
        }

        public int hashCode() {
            int result = this.width;
            result = 31 * result + this.height;
            result = 31 * result + this.corner;
            result = 31 * result + this.scale;
            return result;
        }
    }

    private static final class PanelShapeKey {
        final int width;
        final int height;
        final int corner;
        final int scale;

        PanelShapeKey(int width, int height, int corner, int scale) {
            this.width = width;
            this.height = height;
            this.corner = corner;
            this.scale = scale;
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PanelShapeKey)) {
                return false;
            }
            PanelShapeKey that = (PanelShapeKey)other;
            return this.width == that.width && this.height == that.height && this.corner == that.corner && this.scale == that.scale;
        }

        public int hashCode() {
            int result = this.width;
            result = 31 * result + this.height;
            result = 31 * result + this.corner;
            result = 31 * result + this.scale;
            return result;
        }
    }

    static enum FillRole {
        FACE,
        TOP,
        WALL,
        BORDER,
        BOTTOM_BORDER;

    }

    private static final class RowOpMerger {
        private List<MutableFillOp> active = List.of();

        private RowOpMerger() {
        }

        void addRow(List<FillOp> output, int row, List<RowSegment> rowSegments) {
            ArrayList<MutableFillOp> next = new ArrayList<MutableFillOp>(rowSegments.size());
            int max = Math.max(this.active.size(), rowSegments.size());
            for (int i = 0; i < max; ++i) {
                RowSegment current;
                MutableFillOp existing = i < this.active.size() ? this.active.get(i) : null;
                RowSegment rowSegment = current = i < rowSegments.size() ? rowSegments.get(i) : null;
                if (existing != null && current != null && existing.x1 == current.x1 && existing.x2 == current.x2 && existing.role == current.role && existing.y2 == row) {
                    existing.y2 = row + 1;
                    next.add(existing);
                    continue;
                }
                if (existing != null) {
                    output.add(existing.freeze());
                }
                if (current == null) continue;
                next.add(new MutableFillOp(current.x1, row, current.x2, row + 1, current.role));
            }
            this.active = next;
        }

        void flush(List<FillOp> output) {
            for (MutableFillOp rect : this.active) {
                output.add(rect.freeze());
            }
            this.active = List.of();
        }
    }

    private static final class RowSegment {
        final int x1;
        final int x2;
        final FillRole role;

        RowSegment(int x1, int x2, FillRole role) {
            this.x1 = x1;
            this.x2 = x2;
            this.role = role;
        }
    }

    static final class FillOp {
        final int x1;
        final int y1;
        final int x2;
        final int y2;
        final FillRole role;

        FillOp(int x1, int y1, int x2, int y2, FillRole role) {
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.role = role;
        }
    }

    private static final class MutableFillOp {
        final int x1;
        final int x2;
        final FillRole role;
        final int y1;
        int y2;

        MutableFillOp(int x1, int y1, int x2, int y2, FillRole role) {
            this.x1 = x1;
            this.x2 = x2;
            this.role = role;
            this.y1 = y1;
            this.y2 = y2;
        }

        FillOp freeze() {
            return new FillOp(this.x1, this.y1, this.x2, this.y2, this.role);
        }
    }
}

