/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 */
package com.foxstudio.dinokeybind.box;

import com.foxstudio.dinokeybind.box.BoxDimensions;
import com.foxstudio.dinokeybind.box.BoxPosition;
import com.foxstudio.dinokeybind.box.BoxTextLayout;
import com.foxstudio.dinokeybind.layout.KeyPlacementOrder;
import com.foxstudio.dinokeybind.layout.KeyboardKey;
import com.foxstudio.dinokeybind.render.OverlayRenderHelper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public final class KeyboardBoxLayoutEngine {
    private static final int SCREEN_MARGIN = 5;
    private static final int LEFT_EDGE_THRESHOLD = 32;
    private static final int RIGHT_EDGE_THRESHOLD = 32;
    private static final int TOP_GAP = 17;
    private static final int TOP_LANE_STEP = 18;
    private static final int TOP_CENTER_KEEP_RANGE = 32;
    private static final int OVERFLOW_X = 42;
    private static final int BOTTOM_GAP = 15;
    private static final int SIDE_GAP = 10;
    private static final int CONFLICT_PAD = 8;
    private static final int MAX_BIAS_WIDTH = 72;
    private static final int MOUSE_GAP = 10;
    private static final int BOX_COLLISION_GAP = 5;
    private static final int DENSE_THRESHOLD = 20;
    private static final int DENSE_BOX_COLLISION_GAP = 5;
    private static final int BOTTOM_SPREAD_MAX_BIAS = 200;
    private static final int SPACE_RIGHT_BIAS_NUMERATOR = 1;
    private static final int SPACE_RIGHT_BIAS_DENOMINATOR = 2;
    private static final int SPACE_REGION_BOTTOM_DROP = 8;
    private static final int LOWER_ROW_SWAY_DROP_THRESHOLD = 48;
    private static final int LOWER_ROW_SWAY_DROP = 12;
    private static final int SEQUENTIAL_LINE_OVERLAP_COST = 1600;
    private static final int SEQUENTIAL_LINE_NEAR_COST = 120;
    private static final int SEQUENTIAL_LINE_NEAR_DISTANCE = 6;
    private final int screenWidth;
    private final int screenHeight;
    private final int pixelScale;

    public KeyboardBoxLayoutEngine(int screenWidth, int screenHeight, int pixelScale) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.pixelScale = pixelScale;
    }

    /*
     * Could not resolve type clashes
     */
    public Map<KeyboardKey, BoxPosition> calculateBoxPositions(List<KeyboardKey> keysWithBindings, List<KeyboardKey> allKeys, int keyboardCenterX, int kbMinX, int kbMaxX, int kbMinY, int kbMaxY, Function<Integer, BoxTextLayout> layoutByKey, int[] mouseDeviceBounds) {
        int topRowY;
        Object topRow;
        ArrayList<KeyboardKey> kbKeys = new ArrayList<KeyboardKey>();
        ArrayList<KeyboardKey> mouseKeysAll = new ArrayList<KeyboardKey>();
        for (KeyboardKey key2 : keysWithBindings) {
            if (key2.isMouseKey) {
                mouseKeysAll.add(key2);
                continue;
            }
            kbKeys.add(key2);
        }
        ArrayList<KeyboardKey> physicalKeyboardKeys = new ArrayList<KeyboardKey>();
        for (KeyboardKey key3 : allKeys) {
            if (key3.isMouseKey) continue;
            physicalKeyboardKeys.add(key3);
        }
        LinkedHashMap<KeyboardKey, BoxPosition> positions = new LinkedHashMap<KeyboardKey, BoxPosition>();
        LinkedHashMap<Integer, int[]> globalPlacedBoxes = new LinkedHashMap<Integer, int[]>();
        boolean dense = keysWithBindings.size() > 20;
        int screenCenterX = this.screenWidth / 2;
        int screenCenterY = this.screenHeight / 2;
        int iScreenMinX = OverlayRenderHelper.scaleX(0, screenCenterX, this.pixelScale);
        int iScreenMaxX = OverlayRenderHelper.scaleX(this.screenWidth, screenCenterX, this.pixelScale);
        int iScreenMinY = OverlayRenderHelper.scaleY(0, screenCenterY, this.pixelScale);
        int iScreenMaxY = OverlayRenderHelper.scaleY(this.screenHeight, screenCenterY, this.pixelScale);
        int iMargin = 5 * this.pixelScale;
        int clampMinX = iScreenMinX + iMargin;
        int clampMaxX = iScreenMaxX - iMargin;
        int clampMinY = iScreenMinY + iMargin;
        int clampMaxY = iScreenMaxY - iMargin;
        LinkedHashMap<Integer, List<KeyboardKey>> keysByRow = new LinkedHashMap<Integer, List<KeyboardKey>>();
        for (KeyboardKey key4 : kbKeys) {
            keysByRow.computeIfAbsent(key4.y, ignored -> new ArrayList()).add(key4);
        }
        KeyboardKey spaceKey = null;
        for (KeyboardKey key5 : physicalKeyboardKeys) {
            if (key5.glfwKey != 32) continue;
            spaceKey = key5;
            break;
        }
        BoxDimensions spaceDims = spaceKey == null ? null : layoutByKey.apply((Integer)Integer.valueOf((int)32)).dimensions;
        Map<KeyboardKey, Integer> placementPriority = KeyPlacementOrder.buildCenterColumnSweepPriority(physicalKeyboardKeys, kbKeys);
        int leftEdgeThreshold = 32 * this.pixelScale;
        int rightEdgeThreshold = 32 * this.pixelScale;
        HashSet<KeyboardKey> forceLeftKeys = new HashSet<KeyboardKey>();
        HashSet<KeyboardKey> forceRightKeys = new HashSet<KeyboardKey>();
        LinkedHashMap<KeyboardKey, Integer> spillRightPreferredY = new LinkedHashMap<KeyboardKey, Integer>();
        LinkedHashMap<Integer, List<KeyboardKey>> physicalRows = new LinkedHashMap<Integer, List<KeyboardKey>>();
        for (KeyboardKey key6 : physicalKeyboardKeys) {
            physicalRows.computeIfAbsent(key6.y, ignored -> new ArrayList()).add(key6);
        }
        int mainKeyboardMinY = kbMinY;
        ArrayList<Integer> physicalRowYs = new ArrayList<Integer>(physicalRows.keySet());
        physicalRowYs.sort(Integer::compareTo);
        if (physicalRowYs.size() > 1 && this.isFunctionRow((List<KeyboardKey>)(topRow = (List)physicalRows.get(topRowY = ((Integer)physicalRowYs.get(0)).intValue())))) {
            mainKeyboardMinY = (Integer)physicalRowYs.get(1);
        }
        LinkedHashMap<Integer, List<KeyboardKey>> physicalRowEndPair = new LinkedHashMap<Integer, List<KeyboardKey>>();
        for (Map.Entry<Integer, List<KeyboardKey>> entry2 : physicalRows.entrySet()) {
            ArrayList<KeyboardKey> pair;
            List<KeyboardKey> row = entry2.getValue();
            if (row.size() >= 2) {
                row.sort((a, b) -> Integer.compare(a.x, b.x));
                pair = new ArrayList<KeyboardKey>();
                pair.add(row.get(row.size() - 2));
                pair.add(row.get(row.size() - 1));
                physicalRowEndPair.put(entry2.getKey(), pair);
                continue;
            }
            if (row.size() != 1) continue;
            pair = new ArrayList<KeyboardKey>();
            pair.add(row.get(0));
            physicalRowEndPair.put(entry2.getKey(), pair);
        }
        HashSet<KeyboardKey> assignedKeySet = new HashSet<KeyboardKey>(kbKeys);
        for (List<KeyboardKey> rowKeys : keysByRow.values()) {
            if (rowKeys.isEmpty()) continue;
            KeyboardKey leftmost = rowKeys.stream().min((a, b) -> Integer.compare(a.x, b.x)).orElse(null);
            KeyboardKey rightmost = rowKeys.stream().max((a, b) -> Integer.compare(a.x + a.width, b.x + b.width)).orElse(null);
            if (leftmost != null && leftmost.x - kbMinX < leftEdgeThreshold) {
                forceLeftKeys.add(leftmost);
            }
            if (rightmost == null || kbMaxX - (rightmost.x + rightmost.width) >= rightEdgeThreshold) continue;
            forceRightKeys.add(rightmost);
        }
        for (List<KeyboardKey> pair : physicalRowEndPair.values()) {
            KeyboardKey candidate = null;
            for (int i = pair.size() - 1; i >= 0; --i) {
                if (!assignedKeySet.contains(pair.get(i))) continue;
                candidate = pair.get(i);
                break;
            }
            if (candidate == null) continue;
            forceRightKeys.add(candidate);
        }
        Iterator<Integer> entry2 = physicalRowYs.iterator();
        while (entry2.hasNext()) {
            KeyboardKey secondaryRight;
            int rowY = entry2.next();
            KeyboardKey primaryRight = this.findRightEdgeAssignedKey((List)physicalRowEndPair.get(rowY), assignedKeySet);
            if (primaryRight == null || this.hasAssignedRightEdgeBelow(rowY, physicalRowYs, physicalRowEndPair, assignedKeySet) || (secondaryRight = this.findNearestAssignedLeftNeighbor((List)physicalRows.get(rowY), primaryRight, assignedKeySet)) == null) continue;
            forceRightKeys.add(secondaryRight);
            int lowerRowY = this.findNextPhysicalRowY(rowY, physicalRowYs);
            if (lowerRowY < 0) continue;
            spillRightPreferredY.put(secondaryRight, lowerRowY);
        }
        ArrayList<KeyboardKey> topKeys = new ArrayList<KeyboardKey>();
        ArrayList<KeyboardKey> bottomKeys = new ArrayList<KeyboardKey>();
        ArrayList<KeyboardKey> leftKeys = new ArrayList<KeyboardKey>();
        ArrayList<KeyboardKey> rightKeys = new ArrayList<KeyboardKey>();
        for (KeyboardKey key7 : kbKeys) {
            int mainKeyboardDistToTop;
            BoxSide mainKeyboardSide;
            if (key7.glfwKey == 32) {
                bottomKeys.add(key7);
                continue;
            }
            if (forceLeftKeys.contains(key7)) {
                leftKeys.add(key7);
                continue;
            }
            if (forceRightKeys.contains(key7)) {
                rightKeys.add(key7);
                continue;
            }
            int keyCenterX = key7.x + key7.width / 2;
            int keyCenterY = key7.y + key7.height / 2;
            int distToTop = keyCenterY - kbMinY;
            int distToBottom = kbMaxY - keyCenterY;
            int distToLeft = keyCenterX - kbMinX;
            int distToRight = kbMaxX - keyCenterX;
            if (keyCenterX > keyboardCenterX) {
                int rightBias = (keyCenterX - keyboardCenterX) / 4;
                distToBottom = Math.max(0, distToBottom - rightBias);
            }
            BoxSide side = this.classifySide(distToTop, distToBottom, distToLeft, distToRight);
            if (mainKeyboardMinY > kbMinY && !this.isFunctionKey(key7) && side == BoxSide.BOTTOM && (mainKeyboardSide = this.classifySide(mainKeyboardDistToTop = keyCenterY - mainKeyboardMinY, distToBottom, distToLeft, distToRight)) != BoxSide.BOTTOM) {
                side = mainKeyboardSide;
            }
            if (side == BoxSide.TOP) {
                topKeys.add(key7);
                continue;
            }
            if (side == BoxSide.BOTTOM) {
                bottomKeys.add(key7);
                continue;
            }
            if (side == BoxSide.LEFT) {
                leftKeys.add(key7);
                continue;
            }
            rightKeys.add(key7);
        }
        int topGap = 17 * this.pixelScale;
        int topLaneStep = 18 * this.pixelScale;
        if (dense) {
            topLaneStep = topLaneStep * 3 / 2;
        }
        int keyboardWidth = kbMaxX - kbMinX;
        int overflowX = 42 * this.pixelScale;
        int firstKeyRowY = kbKeys.stream().mapToInt(key -> key.y).min().orElse(Integer.MAX_VALUE);
        KeyboardKey firstTopRowLeftmostKey = topKeys.stream().filter(key -> key.y == firstKeyRowY).min((a, b) -> Integer.compare(a.x, b.x)).orElse(null);
        LinkedHashMap<Integer, int[]> topBoxPositions = new LinkedHashMap<Integer, int[]>();
        int bottomBoxY = kbMaxY + 15 * this.pixelScale;
        LinkedHashMap<Integer, int[]> bottomBoxPositions = new LinkedHashMap<Integer, int[]>();
        int sideGap = 10 * this.pixelScale;
        LinkedHashMap<Integer, int[]> leftBoxPositions = new LinkedHashMap<Integer, int[]>();
        LinkedHashMap<Integer, int[]> rightBoxPositions = new LinkedHashMap<Integer, int[]>();
        HashSet topKeySet = new HashSet(topKeys);
        HashSet bottomKeySet = new HashSet(bottomKeys);
        HashSet leftKeySet = new HashSet(leftKeys);
        ArrayList<KeyboardKey> orderedKeyboardKeys = new ArrayList<KeyboardKey>(kbKeys);
        orderedKeyboardKeys.sort((a, b) -> KeyPlacementOrder.compareKeyboardKeys(a, b, placementPriority));
        for (KeyboardKey key8 : orderedKeyboardKeys) {
            int preferredY;
            boolean centerAligned;
            BoxTextLayout layout;
            BoxDimensions dims;
            if (topKeySet.contains(key8)) {
                boolean preferLeftLimit;
                dims = layoutByKey.apply((Integer)Integer.valueOf((int)key8.glfwKey)).dimensions;
                int topBoxY = kbMinY - dims.height - topGap;
                boolean firstKeyboardRow = key8.y == firstKeyRowY;
                boolean bl = preferLeftLimit = key8 == firstTopRowLeftmostKey;
                if (firstKeyboardRow) {
                    topBoxY -= topLaneStep;
                }
                int proportionalX = this.computeProportionalX(key8, kbMinX, keyboardWidth, dims.width, overflowX, kbMaxX);
                if (preferLeftLimit) {
                    proportionalX -= 10 * this.pixelScale;
                }
                proportionalX = Math.max(kbMinX - overflowX, Math.min(proportionalX, kbMaxX - dims.width));
                int halfWidth = keyboardWidth / 2;
                int keyCenterX = key8.x + key8.width / 2;
                int keyXOnKeyboard = key8.x + key8.width / 2 - kbMinX;
                boolean preferRaisedLane = keyXOnKeyboard < halfWidth && this.hasConflictingTopBoxOnSameLane(topBoxPositions, proportionalX, topBoxY, dims.width, 8 * this.pixelScale);
                boolean preferCenteredLane = Math.abs(keyCenterX - keyboardCenterX) <= 32 * this.pixelScale;
                int[] bestPos = this.findBestPositionTopBorder(proportionalX, topBoxY, dims.width, dims.height, topBoxPositions, preferRaisedLane, preferLeftLimit, preferCenteredLane, clampMinX, clampMaxX, clampMinY, clampMaxY);
                bestPos = this.resolveGlobalCollision(bestPos, dims.width, dims.height, globalPlacedBoxes, dense, clampMinX, clampMaxX, clampMinY, clampMaxY);
                bestPos = this.lowerTopBoxIntoOpenSpace(bestPos, topBoxY, dims.width, dims.height, globalPlacedBoxes, clampMinY, clampMaxY);
                topBoxPositions.put(key8.hashCode(), new int[]{bestPos[0], bestPos[1], dims.width, dims.height});
                globalPlacedBoxes.put(System.identityHashCode(key8), new int[]{bestPos[0], bestPos[1], dims.width, dims.height});
                positions.put(key8, new BoxPosition(bestPos[0], bestPos[1], bestPos[0] + dims.width / 2, bestPos[1] + dims.height, dims.width, dims.height));
                continue;
            }
            if (bottomKeySet.contains(key8)) {
                int[] bestPos;
                dims = layoutByKey.apply((Integer)Integer.valueOf((int)key8.glfwKey)).dimensions;
                int proportionalX = this.computeProportionalX(key8, kbMinX, keyboardWidth, dims.width, overflowX, kbMaxX);
                proportionalX = this.applyBottomRightBias(key8, proportionalX, kbMinX, keyboardWidth);
                proportionalX = Math.max(clampMinX, Math.min(proportionalX, clampMaxX - dims.width));
                int preferredBottomY = bottomBoxY + this.bottomBoxVerticalBias(key8, proportionalX, dims, spaceKey, spaceDims, physicalRowYs);
                if (key8.glfwKey == 32) {
                    bestPos = null;
                    int bestCost = Integer.MAX_VALUE;
                    int spaceLeft = key8.x;
                    int spaceRight = key8.x + key8.width - dims.width;
                    int preferredSpaceX = spaceLeft + (spaceRight - spaceLeft) * 1 / 2;
                    for (int tryX : this.buildCenteredSearchXs(preferredSpaceX, spaceLeft, spaceRight, 6)) {
                        int[] candidate = this.findBestPositionBottomBorder(tryX, bottomBoxY, dims.width, dims.height, bottomBoxPositions, clampMinX, clampMaxX, clampMinY, clampMaxY);
                        int cost = Math.abs(candidate[0] - preferredSpaceX) + 2 * Math.abs(candidate[1] - bottomBoxY);
                        if (cost >= bestCost) continue;
                        bestCost = cost;
                        bestPos = candidate;
                    }
                    if (bestPos == null) {
                        bestPos = new int[]{proportionalX, bottomBoxY};
                    }
                } else {
                    bestPos = this.findBestPositionBottomBorder(proportionalX, preferredBottomY, dims.width, dims.height, bottomBoxPositions, clampMinX, clampMaxX, clampMinY, clampMaxY);
                }
                bestPos = this.resolveGlobalCollision(bestPos, dims.width, dims.height, globalPlacedBoxes, dense, clampMinX, clampMaxX, clampMinY, clampMaxY);
                bottomBoxPositions.put(key8.hashCode(), new int[]{bestPos[0], bestPos[1], dims.width, dims.height});
                globalPlacedBoxes.put(System.identityHashCode(key8), new int[]{bestPos[0], bestPos[1], dims.width, dims.height});
                positions.put(key8, new BoxPosition(bestPos[0], bestPos[1], bestPos[0] + dims.width / 2, bestPos[1] - 1, dims.width, dims.height));
                continue;
            }
            if (leftKeySet.contains(key8)) {
                layout = layoutByKey.apply(key8.glfwKey);
                BoxDimensions dims2 = layout.dimensions;
                centerAligned = this.isCenteredSideBox(layout);
                preferredY = this.preferredSideBoxY(key8, dims2, centerAligned);
                int[] bestPos = this.findBestPositionSideBorder(kbMinX - dims2.width - sideGap, preferredY, dims2.width, dims2.height, leftBoxPositions, true, clampMinX, clampMaxX, clampMinY, clampMaxY);
                bestPos = this.resolveGlobalCollision(bestPos, dims2.width, dims2.height, globalPlacedBoxes, dense, clampMinX, clampMaxX, clampMinY, clampMaxY);
                leftBoxPositions.put(key8.hashCode(), new int[]{bestPos[0], bestPos[1], dims2.width, dims2.height});
                globalPlacedBoxes.put(System.identityHashCode(key8), new int[]{bestPos[0], bestPos[1], dims2.width, dims2.height});
                int lineEndY = this.sideLineEndY(key8, bestPos[1], dims2.height, centerAligned);
                positions.put(key8, new BoxPosition(bestPos[0], bestPos[1], bestPos[0] + dims2.width, lineEndY, dims2.width, dims2.height));
                continue;
            }
            layout = layoutByKey.apply(key8.glfwKey);
            BoxDimensions dims3 = layout.dimensions;
            centerAligned = this.isCenteredSideBox(layout);
            preferredY = this.preferredSideBoxY(key8, dims3, centerAligned);
            Integer spillPreferredRowY = (Integer)spillRightPreferredY.get(key8);
            if (spillPreferredRowY != null) {
                preferredY = centerAligned ? spillPreferredRowY + (key8.height - dims3.height) / 2 : spillPreferredRowY;
            }
            int[] bestPos = this.findBestPositionSideBorder(kbMaxX + sideGap, preferredY, dims3.width, dims3.height, rightBoxPositions, false, clampMinX, clampMaxX, clampMinY, clampMaxY);
            bestPos = this.resolveGlobalCollision(bestPos, dims3.width, dims3.height, globalPlacedBoxes, dense, clampMinX, clampMaxX, clampMinY, clampMaxY);
            rightBoxPositions.put(key8.hashCode(), new int[]{bestPos[0], bestPos[1], dims3.width, dims3.height});
            globalPlacedBoxes.put(System.identityHashCode(key8), new int[]{bestPos[0], bestPos[1], dims3.width, dims3.height});
            int lineEndY = this.sideLineEndY(key8, bestPos[1], dims3.height, centerAligned);
            positions.put(key8, new BoxPosition(bestPos[0], bestPos[1], bestPos[0], lineEndY, dims3.width, dims3.height));
        }
        if (!mouseKeysAll.isEmpty()) {
            int mbo = -100;
            int mMinX = Integer.MAX_VALUE;
            int mMaxX = Integer.MIN_VALUE;
            int mMinY = Integer.MAX_VALUE;
            int mMaxY = Integer.MIN_VALUE;
            if (mouseDeviceBounds != null) {
                mMinX = mouseDeviceBounds[0];
                mMinY = mouseDeviceBounds[1];
                mMaxX = mouseDeviceBounds[0] + mouseDeviceBounds[2];
                mMaxY = mouseDeviceBounds[1] + mouseDeviceBounds[3];
            } else {
                for (KeyboardKey mk : mouseKeysAll) {
                    mMinX = Math.min(mMinX, mk.x);
                    mMaxX = Math.max(mMaxX, mk.x + mk.width);
                    mMinY = Math.min(mMinY, mk.y);
                    mMaxY = Math.max(mMaxY, mk.y + mk.height);
                }
            }
            int mouseGap = 10 * this.pixelScale;
            LinkedHashMap<Integer, int[]> mouseTopBoxes = new LinkedHashMap<Integer, int[]>();
            LinkedHashMap<Integer, int[]> mouseBottomBoxes = new LinkedHashMap<Integer, int[]>();
            LinkedHashMap<Integer, int[]> mouseLeftBoxes = new LinkedHashMap<Integer, int[]>();
            ArrayList<KeyboardKey> sortedMouseKeys = new ArrayList<KeyboardKey>(mouseKeysAll);
            sortedMouseKeys.sort((a, b) -> {
                int order = KeyPlacementOrder.mouseKeySortOrder(a.glfwKey) - KeyPlacementOrder.mouseKeySortOrder(b.glfwKey);
                return order != 0 ? order : Integer.compare(a.glfwKey, b.glfwKey);
            });
            for (KeyboardKey mk : sortedMouseKeys) {
                int preferredX;
                BoxDimensions dims = layoutByKey.apply((Integer)Integer.valueOf((int)mk.glfwKey)).dimensions;
                int gk = mk.glfwKey;
                if (gk == mbo + 0 || gk == mbo + 1) {
                    int topY = mMinY - dims.height - mouseGap;
                    if (gk == mbo + 1) {
                        preferredX = mMaxX - dims.width + 6 * this.pixelScale;
                    } else {
                        int collisionGap = 5 * this.pixelScale;
                        if (!mouseTopBoxes.isEmpty()) {
                            int[] rmbBox = (int[])mouseTopBoxes.values().iterator().next();
                            preferredX = rmbBox[0] - dims.width - collisionGap;
                        } else {
                            preferredX = mMinX;
                        }
                    }
                    int[] bestPos = this.findBestPositionTopBorder(preferredX, topY, dims.width, dims.height, mouseTopBoxes, false, gk == mbo + 0, false, clampMinX, clampMaxX, clampMinY, clampMaxY);
                    mouseTopBoxes.put(mk.hashCode(), new int[]{bestPos[0], bestPos[1], dims.width, dims.height});
                    positions.put(mk, new BoxPosition(bestPos[0], bestPos[1], bestPos[0] + dims.width / 2, bestPos[1] + dims.height, dims.width, dims.height));
                    continue;
                }
                if (gk == mbo + 3 || gk == mbo + 4) {
                    BoxTextLayout boxLayout = layoutByKey.apply(mk.glfwKey);
                    boolean centerAligned = this.isCenteredSideBox(boxLayout);
                    int preferredY = this.preferredSideBoxY(mk, dims, centerAligned);
                    int nudge = 4 * this.pixelScale;
                    preferredY = gk == mbo + 4 ? (preferredY -= nudge) : (preferredY += nudge);
                    int[] bestPos = this.findBestPositionSideBorder(mMinX - dims.width - mouseGap, preferredY, dims.width, dims.height, mouseLeftBoxes, true, clampMinX, clampMaxX, clampMinY, clampMaxY);
                    mouseLeftBoxes.put(mk.hashCode(), new int[]{bestPos[0], bestPos[1], dims.width, dims.height});
                    int keyCenterY = mk.y + mk.height / 2;
                    positions.put(mk, new BoxPosition(bestPos[0], bestPos[1], bestPos[0] + dims.width, keyCenterY, dims.width, dims.height));
                    continue;
                }
                int keyCX = mk.x + mk.width / 2;
                preferredX = keyCX - dims.width / 2;
                preferredX = Math.max(mMinX, Math.min(preferredX, mMaxX - dims.width));
                int botY = mMaxY + mouseGap;
                int[] bestPos = this.findBestPositionBottomBorder(preferredX, botY, dims.width, dims.height, mouseBottomBoxes, clampMinX, clampMaxX, clampMinY, clampMaxY);
                mouseBottomBoxes.put(mk.hashCode(), new int[]{bestPos[0], bestPos[1], dims.width, dims.height});
                positions.put(mk, new BoxPosition(bestPos[0], bestPos[1], bestPos[0] + dims.width / 2, bestPos[1] - 1, dims.width, dims.height));
            }
        }
        return positions;
    }

    public BoxPosition adjustSequentialBoxPosition(KeyboardKey key, BoxPosition template, Map<BoxPosition, int[]> committedBoxRects, List<int[]> drawnSegments) {
        if (template == null) {
            return template;
        }
        int screenCenterX = this.screenWidth / 2;
        int screenCenterY = this.screenHeight / 2;
        int iScreenMinX = OverlayRenderHelper.scaleX(0, screenCenterX, this.pixelScale);
        int iScreenMaxX = OverlayRenderHelper.scaleX(this.screenWidth, screenCenterX, this.pixelScale);
        int iScreenMinY = OverlayRenderHelper.scaleY(0, screenCenterY, this.pixelScale);
        int iScreenMaxY = OverlayRenderHelper.scaleY(this.screenHeight, screenCenterY, this.pixelScale);
        int iMargin = 5 * this.pixelScale;
        int clampMinX = iScreenMinX + iMargin;
        int clampMaxX = iScreenMaxX - iMargin;
        int clampMinY = iScreenMinY + iMargin;
        int clampMaxY = iScreenMaxY - iMargin;
        LinkedHashMap<Integer, int[]> placedBoxes = new LinkedHashMap<Integer, int[]>();
        int placedIndex = 0;
        for (int[] rect : committedBoxRects.values()) {
            placedBoxes.put(placedIndex++, rect);
        }
        SequentialBoxOrientation orientation = this.inferSequentialOrientation(template);
        int[] preferredPos = this.findSequentialPreferredPosition(key, template, orientation, placedBoxes, clampMinX, clampMaxX, clampMinY, clampMaxY);
        LinkedHashSet<Long> candidates = new LinkedHashSet<Long>();
        this.addSequentialCandidate(candidates, template.boxX, template.boxY);
        this.addSequentialCandidate(candidates, preferredPos[0], preferredPos[1]);
        this.collectSequentialCandidates(candidates, template, preferredPos, orientation, placedBoxes);
        int[] bestPos = null;
        int bestScore = Integer.MAX_VALUE;
        Iterator iterator = candidates.iterator();
        while (iterator.hasNext()) {
            long packedCandidate = (Long)iterator.next();
            int candidateX = this.unpackSequentialX(packedCandidate);
            int candidateY = this.unpackSequentialY(packedCandidate);
            if (candidateX < clampMinX || candidateX + template.boxWidth > clampMaxX || candidateY < clampMinY || candidateY + template.boxHeight > clampMaxY || this.hasBoxCollision(candidateX, candidateY, template.boxWidth, template.boxHeight, placedBoxes) || !this.isSequentialOrientationValid(key, candidateX, candidateY, template, orientation)) continue;
            int score = this.scoreSequentialCandidate(candidateX, candidateY, template, drawnSegments);
            if (bestPos != null && score >= bestScore) continue;
            bestPos = new int[]{candidateX, candidateY};
            bestScore = score;
        }
        if (bestPos == null && !this.isSequentialOrientationValid(key, (bestPos = this.resolveGlobalCollision(preferredPos, template.boxWidth, template.boxHeight, placedBoxes, committedBoxRects.size() > 20, clampMinX, clampMaxX, clampMinY, clampMaxY))[0], bestPos[1], template, orientation)) {
            bestPos = this.fallbackSequentialPosition(key, template, orientation, clampMinX, clampMaxX, clampMinY, clampMaxY);
        }
        return this.shiftBoxPosition(template, (int)bestPos[0], (int)bestPos[1]);
    }

    private int preferredSideBoxY(KeyboardKey key, BoxDimensions dims, boolean centerAligned) {
        if (centerAligned) {
            return key.y + (key.height - dims.height) / 2;
        }
        return key.y;
    }

    private int applyBottomRightBias(KeyboardKey key, int preferredX, int kbMinX, int keyboardWidth) {
        int bias;
        boolean rightHalf;
        int keyCenterX = key.x + key.width / 2;
        int halfWidth = Math.max(1, keyboardWidth / 2);
        int keyXOnKeyboard = keyCenterX - kbMinX;
        int distFromCenter = Math.abs(keyXOnKeyboard - halfWidth);
        boolean bl = rightHalf = keyXOnKeyboard >= halfWidth;
        if (rightHalf) {
            int maxBias = 200 * this.pixelScale;
            double t = (double)distFromCenter / (double)halfWidth;
            bias = (int)(Math.pow(t, 1.5) * (double)maxBias);
        } else {
            int maxBias = 40 * this.pixelScale;
            double t = (double)distFromCenter / (double)halfWidth;
            bias = (int)(Math.pow(t, 1.5) * (double)maxBias);
        }
        if (rightHalf) {
            return preferredX + bias;
        }
        return preferredX - bias;
    }

    private int bottomBoxVerticalBias(KeyboardKey key, int preferredX, BoxDimensions dims, KeyboardKey spaceKey, BoxDimensions spaceDims, List<Integer> physicalRowYs) {
        boolean overlapsPreferredSpaceRegion;
        int spaceCenterX;
        int keyCenterX;
        if (spaceKey == null || spaceDims == null || key.glfwKey == 32) {
            return 0;
        }
        if (this.isRowAboveSpaceRow(key, spaceKey, physicalRowYs)) {
            keyCenterX = key.x + key.width / 2;
            int preferredCenterX = preferredX + dims.width / 2;
            int swayThreshold = 48 * this.pixelScale;
            if (Math.abs(preferredCenterX - keyCenterX) >= swayThreshold) {
                return 12 * this.pixelScale;
            }
        }
        if ((keyCenterX = key.x + key.width / 2) > (spaceCenterX = spaceKey.x + spaceKey.width / 2)) {
            return 0;
        }
        int preferredSpaceX = spaceKey.x + (spaceKey.width - spaceDims.width) * 1 / 2;
        int preferredSpaceRight = preferredSpaceX + spaceDims.width;
        int preferredRight = preferredX + dims.width;
        boolean bl = overlapsPreferredSpaceRegion = preferredX < preferredSpaceRight && preferredRight > preferredSpaceX;
        if (!overlapsPreferredSpaceRegion) {
            return 0;
        }
        return 8 * this.pixelScale;
    }

    private boolean isRowAboveSpaceRow(KeyboardKey key, KeyboardKey spaceKey, List<Integer> physicalRowYs) {
        int rowY;
        int rowAboveSpace = Integer.MIN_VALUE;
        Iterator<Integer> iterator = physicalRowYs.iterator();
        while (iterator.hasNext() && (rowY = iterator.next().intValue()) < spaceKey.y) {
            rowAboveSpace = rowY;
        }
        return rowAboveSpace != Integer.MIN_VALUE && key.y == rowAboveSpace;
    }

    private List<Integer> buildCenteredSearchXs(int preferredX, int minX, int maxX, int step) {
        ArrayList<Integer> positions = new ArrayList<Integer>();
        if (minX > maxX) {
            return positions;
        }
        int clampedPreferred = Math.max(minX, Math.min(preferredX, maxX));
        positions.add(clampedPreferred);
        int offset = step;
        while (true) {
            int left;
            boolean added = false;
            int right = clampedPreferred + offset;
            if (right <= maxX) {
                positions.add(right);
                added = true;
            }
            if ((left = clampedPreferred - offset) >= minX) {
                positions.add(left);
                added = true;
            }
            if (!added) break;
            offset += step;
        }
        return positions;
    }

    private boolean isCenteredSideBox(BoxTextLayout layout) {
        return layout.rows.size() <= 1;
    }

    private int sideLineEndY(KeyboardKey key, int boxY, int boxHeight, boolean centerAligned) {
        int boxCenterY = boxY + boxHeight / 2;
        if (!centerAligned) {
            return boxCenterY;
        }
        int keyCenterY = key.y + key.height / 2;
        return Math.abs(boxCenterY - keyCenterY) <= 1 ? keyCenterY : boxCenterY;
    }

    private int[] resolveGlobalCollision(int[] pos, int boxWidth, int boxHeight, Map<Integer, int[]> globalPlacedBoxes, boolean dense, int screenMinX, int screenMaxX, int screenMinY, int screenMaxY) {
        if (!this.hasBoxCollision(pos[0], pos[1], boxWidth, boxHeight, globalPlacedBoxes)) {
            return pos;
        }
        int gap = (dense ? 5 : 5) * this.pixelScale;
        ArrayList<int[]> candidates = new ArrayList<int[]>();
        for (int[] existing : globalPlacedBoxes.values()) {
            int ey = existing[1];
            int eh = existing[3];
            int ex = existing[0];
            int ew = existing[2];
            candidates.add(new int[]{pos[0], ey + eh + gap});
            candidates.add(new int[]{pos[0], ey - boxHeight - gap});
            candidates.add(new int[]{ex + ew + gap, pos[1]});
            candidates.add(new int[]{ex - boxWidth - gap, pos[1]});
            candidates.add(new int[]{ex + ew + gap, ey + eh + gap});
            candidates.add(new int[]{ex - boxWidth - gap, ey + eh + gap});
            candidates.add(new int[]{ex + ew + gap, ey - boxHeight - gap});
            candidates.add(new int[]{ex - boxWidth - gap, ey - boxHeight - gap});
        }
        candidates.sort((a, b) -> Integer.compare(Math.abs(a[0] - pos[0]) + Math.abs(a[1] - pos[1]), Math.abs(b[0] - pos[0]) + Math.abs(b[1] - pos[1])));
        for (int[] candidate : candidates) {
            int x = candidate[0];
            int y = candidate[1];
            if (x < screenMinX || x + boxWidth > screenMaxX || y < screenMinY || y + boxHeight > screenMaxY || this.hasBoxCollision(x, y, boxWidth, boxHeight, globalPlacedBoxes)) continue;
            return candidate;
        }
        return pos;
    }

    private int[] lowerTopBoxIntoOpenSpace(int[] pos, int targetY, int boxWidth, int boxHeight, Map<Integer, int[]> placedBoxes, int screenMinY, int screenMaxY) {
        if (pos[1] >= targetY) {
            return pos;
        }
        int bestY = pos[1];
        int step = Math.max(1, this.pixelScale);
        for (int candidateY = pos[1] + step; candidateY <= targetY; candidateY += step) {
            if (candidateY < screenMinY || candidateY + boxHeight > screenMaxY || this.hasBoxCollision(pos[0], candidateY, boxWidth, boxHeight, placedBoxes)) continue;
            bestY = candidateY;
        }
        if (bestY == pos[1]) {
            return pos;
        }
        return new int[]{pos[0], bestY};
    }

    private boolean hasBoxCollision(int x, int y, int boxWidth, int boxHeight, Map<Integer, int[]> placedBoxes) {
        int gap = 5 * this.pixelScale;
        for (int[] existing : placedBoxes.values()) {
            int dx = Math.abs(x + boxWidth / 2 - (existing[0] + existing[2] / 2));
            int dy = Math.abs(y + boxHeight / 2 - (existing[1] + existing[3] / 2));
            if (dx >= (boxWidth + existing[2]) / 2 + gap || dy >= (boxHeight + existing[3]) / 2 + gap) continue;
            return true;
        }
        return false;
    }

    private int computeProportionalX(KeyboardKey key, int kbMinX, int keyboardWidth, int boxWidth, int overflowX, int kbMaxX) {
        int keyCenterX = key.x + key.width / 2;
        float keyFraction = keyboardWidth > 0 ? (float)(keyCenterX - kbMinX) / (float)keyboardWidth : 0.5f;
        int totalWidth = keyboardWidth + 2 * overflowX;
        int proportionalX = kbMinX - overflowX + (int)(keyFraction * (float)totalWidth) - boxWidth / 2;
        int halfWidth = keyboardWidth / 2;
        int keyXOnKeyboard = keyCenterX - kbMinX;
        return proportionalX -= this.extraLeftBias(keyXOnKeyboard, halfWidth, boxWidth);
    }

    private int extraLeftBias(int keyXOnKeyboard, int halfWidth, int boxWidth) {
        if (keyXOnKeyboard >= halfWidth) {
            return 0;
        }
        int leftWeight = halfWidth - keyXOnKeyboard;
        int scaledBoxWidth = Math.min(boxWidth, 72 * this.pixelScale);
        int linearBias = leftWeight * (24 * this.pixelScale + scaledBoxWidth / 3) / Math.max(1, halfWidth);
        int curvedBias = leftWeight * leftWeight * (10 * this.pixelScale) / Math.max(1, halfWidth * halfWidth);
        return linearBias + curvedBias;
    }

    private int[] findBestPositionTopBorder(int preferredX, int preferredY, int boxWidth, int boxHeight, Map<Integer, int[]> placedBoxes, boolean preferRaisedLane, boolean preferLeftShift, boolean preferCenteredLane, int screenMinX, int screenMaxX, int screenMinY, int screenMaxY) {
        int laneY;
        int[] nArray;
        int gap = 8 * this.pixelScale;
        int laneStep = 18 * this.pixelScale;
        int shiftStep = Math.max(3 * this.pixelScale, 4);
        int maxShiftSteps = 18;
        if (preferRaisedLane) {
            int[] nArray2 = new int[4];
            nArray2[0] = 1;
            nArray2[1] = 2;
            nArray2[2] = 0;
            nArray = nArray2;
            nArray2[3] = 3;
        } else {
            int[] nArray3 = new int[4];
            nArray3[0] = 0;
            nArray3[1] = 1;
            nArray3[2] = 2;
            nArray = nArray3;
            nArray3[3] = 3;
        }
        int[] earlyLaneOrder = nArray;
        if (preferCenteredLane) {
            for (int laneIndex : earlyLaneOrder) {
                int clampedX;
                laneY = preferredY - laneIndex * laneStep;
                if (laneY < screenMinY || laneY + boxHeight > screenMaxY || this.hasBoxCollision(clampedX = Math.max(screenMinX, Math.min(preferredX, screenMaxX - boxWidth)), laneY, boxWidth, boxHeight, placedBoxes)) continue;
                return new int[]{clampedX, laneY};
            }
        }
        for (int laneIndex : earlyLaneOrder) {
            laneY = preferredY - laneIndex * laneStep;
            if (laneY < screenMinY || laneY + boxHeight > screenMaxY) continue;
            for (int step = 0; step <= maxShiftSteps; ++step) {
                int[] nArray4;
                if (step == 0) {
                    int[] nArray5 = new int[1];
                    nArray4 = nArray5;
                    nArray5[0] = preferredX;
                } else if (preferLeftShift) {
                    int[] nArray6 = new int[2];
                    nArray6[0] = preferredX - step * shiftStep;
                    nArray4 = nArray6;
                    nArray6[1] = preferredX + step * shiftStep;
                } else {
                    int[] nArray7 = new int[2];
                    nArray7[0] = preferredX + step * shiftStep;
                    nArray4 = nArray7;
                    nArray7[1] = preferredX - step * shiftStep;
                }
                int[] laneCandidates = nArray4;
                for (int candidateX : laneCandidates) {
                    int clampedX = Math.max(screenMinX, Math.min(candidateX, screenMaxX - boxWidth));
                    if (this.hasBoxCollision(clampedX, laneY, boxWidth, boxHeight, placedBoxes)) continue;
                    return new int[]{clampedX, laneY};
                }
            }
        }
        ArrayList<int[]> candidates = new ArrayList<int[]>();
        ArrayList<Integer> laneYs = new ArrayList<Integer>();
        for (int lane = 0; lane <= 5; ++lane) {
            laneYs.add(preferredY - lane * laneStep);
        }
        Iterator<Integer> iterator = laneYs.iterator();
        while (iterator.hasNext()) {
            int laneY2 = iterator.next();
            candidates.add(new int[]{preferredX, laneY2});
        }
        for (int[] existing : placedBoxes.values()) {
            int ex = existing[0];
            int ey = existing[1];
            int ew = existing[2];
            candidates.add(new int[]{ex + ew + gap, ey});
            candidates.add(new int[]{ex - boxWidth - gap, ey});
            Iterator<Integer> object = laneYs.iterator();
            while (object.hasNext()) {
                int laneY3 = object.next();
                candidates.add(new int[]{ex + ew + gap, laneY3});
                candidates.add(new int[]{ex - boxWidth - gap, laneY3});
            }
        }
        candidates.sort((a, b) -> Integer.compare(2 * Math.abs(a[0] - preferredX) + Math.abs(a[1] - preferredY), 2 * Math.abs(b[0] - preferredX) + Math.abs(b[1] - preferredY)));
        for (int[] candidate : candidates) {
            int x = candidate[0];
            int y = candidate[1];
            if (y > preferredY || x < screenMinX || x + boxWidth > screenMaxX || y < screenMinY || y + boxHeight > screenMaxY || this.hasBoxCollision(x, y, boxWidth, boxHeight, placedBoxes)) continue;
            return candidate;
        }
        return new int[]{Math.max(screenMinX, Math.min(preferredX, screenMaxX - boxWidth)), Math.max(screenMinY, Math.min(preferredY, screenMaxY - boxHeight))};
    }

    private boolean hasConflictingTopBoxOnSameLane(Map<Integer, int[]> placedBoxes, int preferredX, int laneY, int boxWidth, int gap) {
        int preferredRight = preferredX + boxWidth;
        for (int[] box : placedBoxes.values()) {
            if (box[1] != laneY) continue;
            int existingLeft = box[0];
            int existingRight = box[0] + box[2];
            if (existingLeft < preferredX && existingRight + gap > preferredX) {
                return true;
            }
            if (existingLeft > preferredRight + gap || existingRight < preferredX - gap) continue;
            return true;
        }
        return false;
    }

    private int[] findBestPositionBottomBorder(int preferredX, int preferredY, int boxWidth, int boxHeight, Map<Integer, int[]> placedBoxes, int screenMinX, int screenMaxX, int screenMinY, int screenMaxY) {
        int gap = 5 * this.pixelScale;
        ArrayList<int[]> candidates = new ArrayList<int[]>();
        int shiftStep = Math.max(3 * this.pixelScale, 4);
        int maxShiftSteps = 10;
        for (int lane = 0; lane <= 5; ++lane) {
            int laneY = preferredY + lane * (boxHeight + gap);
            candidates.add(new int[]{preferredX, laneY});
            for (int step = 1; step <= maxShiftSteps; ++step) {
                candidates.add(new int[]{preferredX - step * shiftStep, laneY});
                candidates.add(new int[]{preferredX + step * shiftStep, laneY});
            }
        }
        for (int[] existing : placedBoxes.values()) {
            int ex = existing[0];
            int ew = existing[2];
            int ey = existing[1];
            int eh = existing[3];
            candidates.add(new int[]{ex + ew + gap, preferredY});
            candidates.add(new int[]{ex - boxWidth - gap, preferredY});
            candidates.add(new int[]{ex + ew + gap, preferredY + boxHeight + gap});
            candidates.add(new int[]{ex - boxWidth - gap, preferredY + boxHeight + gap});
            candidates.add(new int[]{preferredX, ey + eh + gap});
        }
        candidates.sort((a, b) -> Integer.compare(Math.abs(a[0] - preferredX) + 2 * Math.abs(a[1] - preferredY), Math.abs(b[0] - preferredX) + 2 * Math.abs(b[1] - preferredY)));
        for (int[] candidate : candidates) {
            int x = candidate[0];
            int y = candidate[1];
            if (y < preferredY || x < screenMinX || x + boxWidth > screenMaxX || y < screenMinY || y + boxHeight > screenMaxY || this.hasBoxCollision(x, y, boxWidth, boxHeight, placedBoxes)) continue;
            return candidate;
        }
        return new int[]{preferredX, preferredY};
    }

    private int[] findBestPositionSideBorder(int preferredX, int preferredY, int boxWidth, int boxHeight, Map<Integer, int[]> placedBoxes, boolean isLeft, int screenMinX, int screenMaxX, int screenMinY, int screenMaxY) {
        int gap = 5 * this.pixelScale;
        ArrayList<int[]> candidates = new ArrayList<int[]>();
        int verticalStep = Math.max(3 * this.pixelScale, 4);
        int maxVerticalSteps = 8;
        int maxColumns = 2;
        for (int column = 0; column <= maxColumns; ++column) {
            int columnX = isLeft ? preferredX - column * (boxWidth + gap) : preferredX + column * (boxWidth + gap);
            candidates.add(new int[]{columnX, preferredY});
            for (int step = 1; step <= maxVerticalSteps; ++step) {
                int delta = step * verticalStep;
                candidates.add(new int[]{columnX, preferredY - delta});
                candidates.add(new int[]{columnX, preferredY + delta});
            }
        }
        for (int[] existing : placedBoxes.values()) {
            int ey = existing[1];
            int eh = existing[3];
            for (int column = 0; column <= maxColumns; ++column) {
                int columnX = isLeft ? preferredX - column * (boxWidth + gap) : preferredX + column * (boxWidth + gap);
                candidates.add(new int[]{columnX, ey + eh + gap});
                candidates.add(new int[]{columnX, ey - boxHeight - gap});
            }
        }
        candidates.sort((a, b) -> Integer.compare(2 * Math.abs(a[1] - preferredY) + Math.abs(a[0] - preferredX), 2 * Math.abs(b[1] - preferredY) + Math.abs(b[0] - preferredX)));
        for (int[] candidate : candidates) {
            int x = candidate[0];
            int y = candidate[1];
            if (x < screenMinX || x + boxWidth > screenMaxX || y < screenMinY || y + boxHeight > screenMaxY || this.hasBoxCollision(x, y, boxWidth, boxHeight, placedBoxes)) continue;
            return candidate;
        }
        return new int[]{preferredX, preferredY};
    }

    private int[] findSequentialPreferredPosition(KeyboardKey key, BoxPosition template, SequentialBoxOrientation orientation, Map<Integer, int[]> placedBoxes, int screenMinX, int screenMaxX, int screenMinY, int screenMaxY) {
        switch (orientation) {
            case TOP: {
                boolean preferRaisedLane = template.boxY < key.y - template.boxHeight - 17 * this.pixelScale;
                boolean preferLeftShift = template.boxX < key.x;
                boolean preferCenteredLane = Math.abs(template.lineEndX - (key.x + key.width / 2)) <= 32 * this.pixelScale;
                return this.findBestPositionTopBorder(template.boxX, template.boxY, template.boxWidth, template.boxHeight, placedBoxes, preferRaisedLane, preferLeftShift, preferCenteredLane, screenMinX, screenMaxX, screenMinY, screenMaxY);
            }
            case BOTTOM: {
                return this.findBestPositionBottomBorder(template.boxX, template.boxY, template.boxWidth, template.boxHeight, placedBoxes, screenMinX, screenMaxX, screenMinY, screenMaxY);
            }
            case LEFT: {
                return this.findBestPositionSideBorder(template.boxX, template.boxY, template.boxWidth, template.boxHeight, placedBoxes, true, screenMinX, screenMaxX, screenMinY, screenMaxY);
            }
        }
        return this.findBestPositionSideBorder(template.boxX, template.boxY, template.boxWidth, template.boxHeight, placedBoxes, false, screenMinX, screenMaxX, screenMinY, screenMaxY);
    }

    private void collectSequentialCandidates(LinkedHashSet<Long> candidates, BoxPosition template, int[] preferredPos, SequentialBoxOrientation orientation, Map<Integer, int[]> placedBoxes) {
        int shiftStep = Math.max(3 * this.pixelScale, 4);
        int gap = 5 * this.pixelScale;
        switch (orientation) {
            case TOP: {
                this.addTopSequentialCandidates(candidates, template, preferredPos, shiftStep);
                break;
            }
            case BOTTOM: {
                this.addBottomSequentialCandidates(candidates, template, preferredPos, shiftStep, gap);
                break;
            }
            case LEFT: {
                this.addSideSequentialCandidates(candidates, template, preferredPos, shiftStep, gap, true);
                break;
            }
            case RIGHT: {
                this.addSideSequentialCandidates(candidates, template, preferredPos, shiftStep, gap, false);
                break;
            }
        }
        for (int[] rect : placedBoxes.values()) {
            int ex = rect[0];
            int ey = rect[1];
            int ew = rect[2];
            int eh = rect[3];
            switch (orientation) {
                case TOP: {
                    this.addSequentialCandidate(candidates, ex + ew + gap, ey);
                    this.addSequentialCandidate(candidates, ex - template.boxWidth - gap, ey);
                    this.addSequentialCandidate(candidates, ex, ey - template.boxHeight - gap);
                    break;
                }
                case BOTTOM: {
                    this.addSequentialCandidate(candidates, ex + ew + gap, ey + eh + gap);
                    this.addSequentialCandidate(candidates, ex - template.boxWidth - gap, ey + eh + gap);
                    this.addSequentialCandidate(candidates, ex, ey + eh + gap);
                    break;
                }
                case LEFT: {
                    this.addSequentialCandidate(candidates, ex - template.boxWidth - gap, ey);
                    this.addSequentialCandidate(candidates, ex - template.boxWidth - gap, ey + eh + gap);
                    this.addSequentialCandidate(candidates, ex - template.boxWidth - gap, ey - template.boxHeight - gap);
                    break;
                }
                case RIGHT: {
                    this.addSequentialCandidate(candidates, ex + ew + gap, ey);
                    this.addSequentialCandidate(candidates, ex + ew + gap, ey + eh + gap);
                    this.addSequentialCandidate(candidates, ex + ew + gap, ey - template.boxHeight - gap);
                    break;
                }
            }
        }
    }

    private void addTopSequentialCandidates(LinkedHashSet<Long> candidates, BoxPosition template, int[] preferredPos, int shiftStep) {
        int laneStep = 18 * this.pixelScale;
        for (int lane = 0; lane <= 5; ++lane) {
            int y = template.boxY - lane * laneStep;
            this.addHorizontalSequentialCandidates(candidates, template.boxX, preferredPos[0], y, shiftStep, 6);
        }
    }

    private void addBottomSequentialCandidates(LinkedHashSet<Long> candidates, BoxPosition template, int[] preferredPos, int shiftStep, int gap) {
        int laneHeight = template.boxHeight + gap;
        for (int lane = 0; lane <= 5; ++lane) {
            int y = template.boxY + lane * laneHeight;
            this.addHorizontalSequentialCandidates(candidates, template.boxX, preferredPos[0], y, shiftStep, 6);
        }
    }

    private void addSideSequentialCandidates(LinkedHashSet<Long> candidates, BoxPosition template, int[] preferredPos, int verticalStep, int gap, boolean isLeft) {
        int direction = isLeft ? -1 : 1;
        for (int column = 0; column <= 2; ++column) {
            int templateX = template.boxX + direction * column * (template.boxWidth + gap);
            int preferredX = preferredPos[0] + direction * column * (template.boxWidth + gap);
            this.addVerticalSequentialCandidates(candidates, templateX, preferredX, template.boxY, preferredPos[1], verticalStep, 8);
        }
    }

    private void addHorizontalSequentialCandidates(LinkedHashSet<Long> candidates, int templateX, int preferredX, int y, int shiftStep, int maxShiftSteps) {
        this.addSequentialCandidate(candidates, templateX, y);
        this.addSequentialCandidate(candidates, preferredX, y);
        for (int step = 1; step <= maxShiftSteps; ++step) {
            int delta = step * shiftStep;
            this.addSequentialCandidate(candidates, templateX - delta, y);
            this.addSequentialCandidate(candidates, templateX + delta, y);
            this.addSequentialCandidate(candidates, preferredX - delta, y);
            this.addSequentialCandidate(candidates, preferredX + delta, y);
        }
    }

    private void addVerticalSequentialCandidates(LinkedHashSet<Long> candidates, int templateX, int preferredX, int templateY, int preferredY, int verticalStep, int maxVerticalSteps) {
        this.addSequentialCandidate(candidates, templateX, templateY);
        this.addSequentialCandidate(candidates, preferredX, preferredY);
        for (int step = 1; step <= maxVerticalSteps; ++step) {
            int delta = step * verticalStep;
            this.addSequentialCandidate(candidates, templateX, templateY - delta);
            this.addSequentialCandidate(candidates, templateX, templateY + delta);
            this.addSequentialCandidate(candidates, preferredX, preferredY - delta);
            this.addSequentialCandidate(candidates, preferredX, preferredY + delta);
        }
    }

    private int scoreSequentialCandidate(int candidateX, int candidateY, BoxPosition template, List<int[]> drawnSegments) {
        int score = Math.abs(candidateX - template.boxX) + Math.abs(candidateY - template.boxY);
        return score += this.sequentialLinePenalty(candidateX, candidateY, template.boxWidth, template.boxHeight, drawnSegments);
    }

    private int sequentialLinePenalty(int boxX, int boxY, int boxWidth, int boxHeight, List<int[]> drawnSegments) {
        int penalty = 0;
        int nearDistance = Math.max(6 * this.pixelScale, 5 * this.pixelScale);
        for (int[] segment : drawnSegments) {
            if (this.segmentIntersectsBox(segment[0], segment[1], segment[2], segment[3], boxX, boxY, boxWidth, boxHeight, 0)) {
                penalty += 1600 * this.pixelScale;
                continue;
            }
            int distance = this.orthogonalSegmentDistanceToBox(segment[0], segment[1], segment[2], segment[3], boxX, boxY, boxWidth, boxHeight);
            if (distance > nearDistance) continue;
            penalty += (nearDistance - distance + 1) * 120;
        }
        return penalty;
    }

    private int orthogonalSegmentDistanceToBox(int sx1, int sy1, int sx2, int sy2, int boxX, int boxY, int boxWidth, int boxHeight) {
        if (sy1 == sy2) {
            int segmentMinX = Math.min(sx1, sx2);
            int segmentMaxX = Math.max(sx1, sx2);
            return this.intervalDistance(segmentMinX, segmentMaxX, boxX, boxX + boxWidth) + this.axisDistance(sy1, boxY, boxY + boxHeight);
        }
        int segmentMinY = Math.min(sy1, sy2);
        int segmentMaxY = Math.max(sy1, sy2);
        return this.axisDistance(sx1, boxX, boxX + boxWidth) + this.intervalDistance(segmentMinY, segmentMaxY, boxY, boxY + boxHeight);
    }

    private boolean segmentIntersectsBox(int sx1, int sy1, int sx2, int sy2, int boxX, int boxY, int boxWidth, int boxHeight, int margin) {
        if (sy1 == sy2) {
            int segmentMinX = Math.min(sx1, sx2);
            int segmentMaxX = Math.max(sx1, sx2);
            return sy1 >= boxY - margin && sy1 <= boxY + boxHeight + margin && segmentMaxX >= boxX - margin && segmentMinX <= boxX + boxWidth + margin;
        }
        int segmentMinY = Math.min(sy1, sy2);
        int segmentMaxY = Math.max(sy1, sy2);
        return sx1 >= boxX - margin && sx1 <= boxX + boxWidth + margin && segmentMaxY >= boxY - margin && segmentMinY <= boxY + boxHeight + margin;
    }

    private int intervalDistance(int minA, int maxA, int minB, int maxB) {
        if (maxA < minB) {
            return minB - maxA;
        }
        if (maxB < minA) {
            return minA - maxB;
        }
        return 0;
    }

    private int axisDistance(int value, int min, int max) {
        if (value < min) {
            return min - value;
        }
        if (value > max) {
            return value - max;
        }
        return 0;
    }

    private BoxPosition shiftBoxPosition(BoxPosition template, int boxX, int boxY) {
        int lineOffsetX = template.lineEndX - template.boxX;
        int lineOffsetY = template.lineEndY - template.boxY;
        return new BoxPosition(boxX, boxY, boxX + lineOffsetX, boxY + lineOffsetY, template.boxWidth, template.boxHeight);
    }

    private boolean isSequentialOrientationValid(KeyboardKey key, int boxX, int boxY, BoxPosition template, SequentialBoxOrientation orientation) {
        switch (orientation) {
            case TOP: {
                return boxY + template.boxHeight <= key.y && this.keepsTemplateHorizontalSide(boxX, template);
            }
            case BOTTOM: {
                return boxY >= key.y + key.height && this.keepsTemplateHorizontalSide(boxX, template);
            }
            case LEFT: {
                return boxX + template.boxWidth <= key.x;
            }
        }
        return boxX >= key.x + key.width;
    }

    private boolean keepsTemplateHorizontalSide(int candidateBoxX, BoxPosition template) {
        int screenCenterX = this.screenWidth / 2;
        int deadZone = Math.max(6 * this.pixelScale, 4);
        int templateCenterX = template.boxX + template.boxWidth / 2;
        int candidateCenterX = candidateBoxX + template.boxWidth / 2;
        if (templateCenterX < screenCenterX - deadZone) {
            return candidateCenterX <= screenCenterX + deadZone;
        }
        if (templateCenterX > screenCenterX + deadZone) {
            return candidateCenterX >= screenCenterX - deadZone;
        }
        return true;
    }

    private int[] fallbackSequentialPosition(KeyboardKey key, BoxPosition template, SequentialBoxOrientation orientation, int clampMinX, int clampMaxX, int clampMinY, int clampMaxY) {
        int boxX = template.boxX;
        int boxY = template.boxY;
        switch (orientation) {
            case TOP: {
                boxY = key.y - template.boxHeight;
                break;
            }
            case BOTTOM: {
                boxY = key.y + key.height;
                break;
            }
            case LEFT: {
                boxX = key.x - template.boxWidth;
                break;
            }
            case RIGHT: {
                boxX = key.x + key.width;
                break;
            }
        }
        boxX = Math.max(clampMinX, Math.min(boxX, clampMaxX - template.boxWidth));
        boxY = Math.max(clampMinY, Math.min(boxY, clampMaxY - template.boxHeight));
        return new int[]{boxX, boxY};
    }

    private SequentialBoxOrientation inferSequentialOrientation(BoxPosition template) {
        int lineOffsetX = template.lineEndX - template.boxX;
        int lineOffsetY = template.lineEndY - template.boxY;
        if (lineOffsetY >= template.boxHeight) {
            return SequentialBoxOrientation.TOP;
        }
        if (lineOffsetY <= 0) {
            return SequentialBoxOrientation.BOTTOM;
        }
        if (lineOffsetX >= template.boxWidth) {
            return SequentialBoxOrientation.LEFT;
        }
        return SequentialBoxOrientation.RIGHT;
    }

    private void addSequentialCandidate(Set<Long> candidates, int x, int y) {
        candidates.add(this.packSequentialCandidate(x, y));
    }

    private long packSequentialCandidate(int x, int y) {
        return (long)x << 32 ^ (long)y & 0xFFFFFFFFL;
    }

    private int unpackSequentialX(long packedCandidate) {
        return (int)(packedCandidate >> 32);
    }

    private int unpackSequentialY(long packedCandidate) {
        return (int)packedCandidate;
    }

    private boolean isFunctionRow(List<KeyboardKey> row) {
        if (row == null || row.isEmpty()) {
            return false;
        }
        for (KeyboardKey key : row) {
            if (this.isFunctionKey(key)) continue;
            return false;
        }
        return true;
    }

    private KeyboardKey findRightEdgeAssignedKey(List<KeyboardKey> pair, Set<KeyboardKey> assignedKeySet) {
        if (pair == null || pair.isEmpty()) {
            return null;
        }
        for (int index = pair.size() - 1; index >= 0; --index) {
            KeyboardKey key = pair.get(index);
            if (!assignedKeySet.contains(key)) continue;
            return key;
        }
        return null;
    }

    private boolean hasAssignedRightEdgeBelow(int rowY, List<Integer> orderedRowYs, Map<Integer, List<KeyboardKey>> physicalRowEndPair, Set<KeyboardKey> assignedKeySet) {
        for (int candidateRowY : orderedRowYs) {
            if (candidateRowY <= rowY || this.findRightEdgeAssignedKey(physicalRowEndPair.get(candidateRowY), assignedKeySet) == null) continue;
            return true;
        }
        return false;
    }

    private KeyboardKey findNearestAssignedLeftNeighbor(List<KeyboardKey> row, KeyboardKey anchor, Set<KeyboardKey> assignedKeySet) {
        if (row == null || row.isEmpty() || anchor == null) {
            return null;
        }
        for (int index = row.size() - 1; index >= 0; --index) {
            KeyboardKey candidate = row.get(index);
            if (candidate == anchor || candidate.x + candidate.width > anchor.x || !assignedKeySet.contains(candidate)) continue;
            return candidate;
        }
        return null;
    }

    private int findNextPhysicalRowY(int rowY, List<Integer> orderedRowYs) {
        for (int candidateRowY : orderedRowYs) {
            if (candidateRowY <= rowY) continue;
            return candidateRowY;
        }
        return -1;
    }

    private boolean isFunctionKey(KeyboardKey key) {
        return key.glfwKey >= 290 && key.glfwKey <= 301;
    }

    private BoxSide classifySide(int distToTop, int distToBottom, int distToLeft, int distToRight) {
        int minDist = Math.min(Math.min(distToTop, distToBottom), Math.min(distToLeft, distToRight));
        if (minDist == distToTop) {
            return BoxSide.TOP;
        }
        if (minDist == distToBottom) {
            return BoxSide.BOTTOM;
        }
        if (minDist == distToLeft) {
            return BoxSide.LEFT;
        }
        return BoxSide.RIGHT;
    }

    private static enum BoxSide {
        TOP,
        BOTTOM,
        LEFT,
        RIGHT;

    }

    private static enum SequentialBoxOrientation {
        TOP,
        BOTTOM,
        LEFT,
        RIGHT;

    }
}

