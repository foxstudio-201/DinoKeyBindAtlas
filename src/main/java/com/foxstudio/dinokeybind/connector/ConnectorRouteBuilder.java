/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 */
package com.foxstudio.dinokeybind.connector;

import com.foxstudio.dinokeybind.box.BoxPosition;
import com.foxstudio.dinokeybind.connector.ConnectorGeometry;
import com.foxstudio.dinokeybind.connector.OrthogonalAStarRouter;
import com.foxstudio.dinokeybind.layout.KeyPlacementOrder;
import com.foxstudio.dinokeybind.layout.KeyboardKey;
import com.foxstudio.dinokeybind.layout.KeyboardLayouts;
import com.foxstudio.dinokeybind.render.OverlayRenderHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

public final class ConnectorRouteBuilder {
    private final List<KeyboardKey> allKeys;
    private final int pixelScale;
    private final boolean debugMode;
    private final BooleanSupplier cancelled;
    private final Map<Integer, List<KeyboardKey>> keyRowsByY;
    private final Map<Integer, int[]> gapXByRow;
    private final OrthogonalAStarRouter router;

    public ConnectorRouteBuilder(List<KeyboardKey> allKeys, List<KeyboardKey> obstacleKeys, int keyboardMinX, int keyboardMaxX, int keyboardMinY, int keyboardMaxY, int pixelScale, boolean debugMode, int screenWidth, int screenHeight) {
        this(allKeys, obstacleKeys, keyboardMinX, keyboardMaxX, keyboardMinY, keyboardMaxY, pixelScale, debugMode, screenWidth, screenHeight, () -> false);
    }

    public ConnectorRouteBuilder(List<KeyboardKey> allKeys, List<KeyboardKey> obstacleKeys, int keyboardMinX, int keyboardMaxX, int keyboardMinY, int keyboardMaxY, int pixelScale, boolean debugMode, int screenWidth, int screenHeight, BooleanSupplier cancelled) {
        this.allKeys = allKeys;
        this.pixelScale = pixelScale;
        this.debugMode = debugMode;
        this.cancelled = cancelled;
        ArrayList<int[]> obstacleRects = new ArrayList<int[]>(obstacleKeys.size());
        for (KeyboardKey keyboardKey : obstacleKeys) {
            obstacleRects.add(new int[]{this.keyObstacleMinX(keyboardKey), keyboardKey.y, this.keyObstacleMaxX(keyboardKey), keyboardKey.y + keyboardKey.height});
        }
        HashMap<Integer, List<KeyboardKey>> rowMap = new HashMap<Integer, List<KeyboardKey>>();
        for (KeyboardKey key : allKeys) {
            rowMap.computeIfAbsent(key.y, unused -> new ArrayList()).add(key);
        }
        for (List<KeyboardKey> row : rowMap.values()) {
            row.sort((a, b) -> Integer.compare(a.x, b.x));
        }
        this.keyRowsByY = rowMap;
        HashMap<Integer, int[]> hashMap = new HashMap<Integer, int[]>();
        for (Map.Entry entry : rowMap.entrySet()) {
            List row = (List)entry.getValue();
            if (row.size() < 2) continue;
            int[] gaps = new int[row.size() - 1];
            for (int index = 0; index < row.size() - 1; ++index) {
                gaps[index] = ((KeyboardKey)row.get((int)index)).x + ((KeyboardKey)row.get((int)index)).width + 1;
            }
            hashMap.put((Integer)entry.getKey(), gaps);
        }
        this.gapXByRow = hashMap;
        this.router = new OrthogonalAStarRouter(allKeys, obstacleRects, keyboardMinX, keyboardMaxX, keyboardMinY, keyboardMaxY, pixelScale, screenWidth, screenHeight, cancelled);
    }

    private int keyObstacleMinX(KeyboardKey key) {
        if (key.glfwKey == 32) {
            int center = key.x + key.width / 2;
            int halfZone = 20 * this.pixelScale;
            return center - halfZone;
        }
        return key.x;
    }

    private int keyObstacleMaxX(KeyboardKey key) {
        if (key.glfwKey == 32) {
            int center = key.x + key.width / 2;
            int halfZone = 20 * this.pixelScale;
            return center + halfZone;
        }
        return key.x + key.width;
    }

    public List<ConnectorGeometry> build(List<KeyboardKey> keysWithBindings, Map<KeyboardKey, BoxPosition> boxPositions) {
        if (keysWithBindings.isEmpty()) {
            return List.of();
        }
        List<KeyboardKey> orderedKeys = this.orderConnectorKeysCenterOut(keysWithBindings);
        HashMap<KeyboardKey, Integer> bindingIndexByKey = new HashMap<KeyboardKey, Integer>();
        for (int index = 0; index < orderedKeys.size(); ++index) {
            bindingIndexByKey.put(orderedKeys.get(index), index);
        }
        ArrayList<int[]> drawnSegments = new ArrayList<int[]>();
        ArrayList<BoxPosition> allBoxes = new ArrayList<BoxPosition>(boxPositions.values());
        HashMap<BoxPosition, int[]> committedBoxRects = new HashMap<BoxPosition, int[]>();
        HashMap<KeyboardKey, ConnectorGeometry> geometryByKey = new HashMap<KeyboardKey, ConnectorGeometry>();
        for (KeyboardKey button : orderedKeys) {
            if (this.cancelled.getAsBoolean() || Thread.currentThread().isInterrupted()) break;
            BoxPosition boxPos = boxPositions.get(button);
            if (boxPos == null) continue;
            ArrayList<BoxPosition> otherBoxes = new ArrayList<BoxPosition>(allBoxes.size() - 1);
            for (BoxPosition candidate : allBoxes) {
                if (candidate == boxPos) continue;
                otherBoxes.add(candidate);
            }
            int bindingIndex = bindingIndexByKey.getOrDefault(button, geometryByKey.size());
            ConnectorGeometry connectorGeometry = this.buildForKey(button, boxPos, bindingIndex, drawnSegments, committedBoxRects, otherBoxes);
            if (connectorGeometry == null) continue;
            geometryByKey.put(button, connectorGeometry);
            this.addRouteSegments(connectorGeometry.waypoints, drawnSegments);
        }
        ArrayList<ConnectorGeometry> geometry = new ArrayList<ConnectorGeometry>(geometryByKey.size());
        for (KeyboardKey key : orderedKeys) {
            ConnectorGeometry connectorGeometry = (ConnectorGeometry)geometryByKey.get(key);
            if (connectorGeometry == null) continue;
            geometry.add(connectorGeometry);
        }
        return this.finalizeGeometry(geometry);
    }

    public ConnectorGeometry buildForKey(KeyboardKey button, BoxPosition boxPos, int bindingIndex, List<int[]> drawnSegments, Map<BoxPosition, int[]> committedBoxRects) {
        return this.buildForKey(button, boxPos, bindingIndex, drawnSegments, committedBoxRects, this.committedOtherBoxes(committedBoxRects, boxPos));
    }

    public void addRouteSegments(int[] waypoints, List<int[]> drawnSegments) {
        int index = 0;
        while (index + 3 < waypoints.length) {
            drawnSegments.add(new int[]{waypoints[index], waypoints[index + 1], waypoints[index + 2], waypoints[index + 3]});
            index += 2;
        }
    }

    public List<ConnectorGeometry> finalizeGeometry(List<ConnectorGeometry> geometry) {
        List<ConnectorGeometry> coloredGeometry = this.assignAlternatingColors(geometry);
        coloredGeometry.sort((a, b) -> Integer.compare(a.bindingIndex, b.bindingIndex));
        return List.copyOf(coloredGeometry);
    }

    private int[] findNonOverlappingNudge(BoxPosition boxPos, boolean boxAbove, boolean boxBelow, boolean boxLeft, boolean boxRight, Map<BoxPosition, int[]> committedBoxRects) {
        int maxNudge = boxAbove || boxBelow ? 6 * this.pixelScale : 4 * this.pixelScale;
        int step = Math.max(1, this.pixelScale);
        for (int delta = 0; delta <= maxNudge; delta += step) {
            int[] attempts;
            int[] nArray;
            if (delta == 0) {
                int[] nArray2 = new int[1];
                nArray = nArray2;
                nArray2[0] = 0;
            } else {
                int[] nArray3 = new int[2];
                nArray3[0] = delta;
                nArray = nArray3;
                nArray3[1] = -delta;
            }
            for (int signedDelta : attempts = nArray) {
                int candidateY;
                int candidateX = boxAbove || boxBelow ? signedDelta : 0;
                int n = candidateY = boxLeft || boxRight ? signedDelta : 0;
                if (this.nudgeOverlapsOtherBox(boxPos.boxX + candidateX, boxPos.boxY + candidateY, boxPos.boxWidth, boxPos.boxHeight, boxPos, committedBoxRects)) continue;
                return new int[]{candidateX, candidateY};
            }
        }
        return new int[]{0, 0};
    }

    private List<ConnectorGeometry> assignAlternatingColors(List<ConnectorGeometry> geometry) {
        int proximityThreshold = Math.max(3, this.pixelScale + 2);
        boolean[] dark = new boolean[geometry.size()];
        for (int index = 0; index < geometry.size(); ++index) {
            boolean needsDark = false;
            int[] waypoints = geometry.get((int)index).waypoints;
            for (int previous = 0; previous < index; ++previous) {
                if (dark[previous] || !this.segmentsAreClose(waypoints, geometry.get((int)previous).waypoints, proximityThreshold)) continue;
                needsDark = true;
                break;
            }
            dark[index] = needsDark;
        }
        ArrayList<ConnectorGeometry> result = new ArrayList<ConnectorGeometry>(geometry.size());
        for (int index = 0; index < geometry.size(); ++index) {
            ConnectorGeometry connectorGeometry = geometry.get(index);
            result.add(new ConnectorGeometry(connectorGeometry.bindingIndex, connectorGeometry.button, connectorGeometry.boxPos, connectorGeometry.boxAbove, connectorGeometry.boxBelow, connectorGeometry.boxLeft, connectorGeometry.boxRight, connectorGeometry.nudgeX, connectorGeometry.nudgeY, connectorGeometry.waypoints, connectorGeometry.totalLineLength, connectorGeometry.routeMode, connectorGeometry.routeDebug, dark[index]));
        }
        return result;
    }

    private boolean segmentsAreClose(int[] waypointsA, int[] waypointsB, int threshold) {
        int aIndex = 0;
        while (aIndex + 3 < waypointsA.length) {
            int ax1 = waypointsA[aIndex];
            int ay1 = waypointsA[aIndex + 1];
            int ax2 = waypointsA[aIndex + 2];
            int ay2 = waypointsA[aIndex + 3];
            int bIndex = 0;
            while (bIndex + 3 < waypointsB.length) {
                int bx1 = waypointsB[bIndex];
                int by1 = waypointsB[bIndex + 1];
                int bx2 = waypointsB[bIndex + 2];
                int by2 = waypointsB[bIndex + 3];
                if (this.orthoSegmentsClose(ax1, ay1, ax2, ay2, bx1, by1, bx2, by2, threshold)) {
                    return true;
                }
                bIndex += 2;
            }
            aIndex += 2;
        }
        return false;
    }

    private boolean orthoSegmentsClose(int ax1, int ay1, int ax2, int ay2, int bx1, int by1, int bx2, int by2, int threshold) {
        int distance;
        if (ay1 == ay2 && by1 == by2 && (distance = Math.abs(ay1 - by1)) <= threshold && this.overlapLength(ax1, ax2, bx1, bx2) > 0) {
            return true;
        }
        if (ax1 == ax2 && bx1 == bx2 && (distance = Math.abs(ax1 - bx1)) <= threshold && this.overlapLength(ay1, ay2, by1, by2) > 0) {
            return true;
        }
        if (ax1 == ax2 && by1 == by2) {
            int verticalMinY = Math.min(ay1, ay2);
            int verticalMaxY = Math.max(ay1, ay2);
            int horizontalMinX = Math.min(bx1, bx2);
            int horizontalMaxX = Math.max(bx1, bx2);
            if (ax1 >= horizontalMinX - threshold && ax1 <= horizontalMaxX + threshold && by1 >= verticalMinY - threshold && by1 <= verticalMaxY + threshold) {
                return true;
            }
        }
        if (ay1 == ay2 && bx1 == bx2) {
            int horizontalMinX = Math.min(ax1, ax2);
            int horizontalMaxX = Math.max(ax1, ax2);
            int verticalMinY = Math.min(by1, by2);
            int verticalMaxY = Math.max(by1, by2);
            if (bx1 >= horizontalMinX - threshold && bx1 <= horizontalMaxX + threshold && ay1 >= verticalMinY - threshold && ay1 <= verticalMaxY + threshold) {
                return true;
            }
        }
        return false;
    }

    public List<KeyboardKey> orderConnectorKeysCenterOut(List<KeyboardKey> keysWithBindings) {
        ArrayList<KeyboardKey> keyboardKeys = new ArrayList<KeyboardKey>();
        ArrayList<KeyboardKey> mouseKeys = new ArrayList<KeyboardKey>();
        for (KeyboardKey key : keysWithBindings) {
            if (key.isMouseKey) {
                mouseKeys.add(key);
                continue;
            }
            keyboardKeys.add(key);
        }
        Map<KeyboardKey, Integer> placementPriority = KeyPlacementOrder.buildCenterColumnSweepPriority(this.allKeys, keyboardKeys);
        ArrayList<KeyboardKey> ordered = new ArrayList<KeyboardKey>(keyboardKeys);
        ordered.sort((a, b) -> KeyPlacementOrder.compareKeyboardKeys(a, b, placementPriority));
        this.promoteKeyAheadOf(ordered, 77, 74);
        this.promoteKeyAheadOf(ordered, 44, 75);
        this.promoteKeyAheadOf(ordered, 46, 76);
        ordered.addAll(this.orderMouseKeys(mouseKeys));
        return ordered;
    }

    private void promoteKeyAheadOf(List<KeyboardKey> ordered, int keyToMoveGlfw, int keyToPrecedeGlfw) {
        int moveIndex = this.findKeyIndex(ordered, keyToMoveGlfw);
        int precedeIndex = this.findKeyIndex(ordered, keyToPrecedeGlfw);
        if (moveIndex < 0 || precedeIndex < 0 || moveIndex < precedeIndex) {
            return;
        }
        KeyboardKey keyToMove = ordered.remove(moveIndex);
        ordered.add(precedeIndex, keyToMove);
    }

    private int findKeyIndex(List<KeyboardKey> ordered, int glfwKey) {
        for (int index = 0; index < ordered.size(); ++index) {
            if (ordered.get((int)index).glfwKey != glfwKey) continue;
            return index;
        }
        return -1;
    }

    private ConnectorGeometry buildForKey(KeyboardKey button, BoxPosition boxPos, int bindingIndex, List<int[]> drawnSegments, Map<BoxPosition, int[]> committedBoxRects, List<BoxPosition> otherBoxes) {
        if (this.cancelled.getAsBoolean() || Thread.currentThread().isInterrupted() || boxPos == null) {
            return null;
        }
        boolean boxLeft = boxPos.boxX + boxPos.boxWidth < button.x;
        boolean boxRight = boxPos.boxX > button.x + button.width;
        boolean boxAbove = boxPos.boxY + boxPos.boxHeight < button.y;
        boolean boxBelow = boxPos.boxY > button.y + button.height;
        int[] nudge = this.findNonOverlappingNudge(boxPos, boxAbove, boxBelow, boxLeft, boxRight, committedBoxRects);
        int nudgeX = nudge[0];
        int nudgeY = nudge[1];
        committedBoxRects.put(boxPos, new int[]{boxPos.boxX + nudgeX, boxPos.boxY + nudgeY, boxPos.boxWidth, boxPos.boxHeight});
        int preferredGapStartX = this.findPreferredAdjacentRowGapStartX(button, boxAbove, boxBelow, boxLeft, boxRight, boxPos.lineEndX + nudgeX);
        OrthogonalAStarRouter.RouteResult route = this.router.route(button, boxPos, boxAbove, boxBelow, boxLeft, boxRight, nudgeX, nudgeY, otherBoxes, drawnSegments, preferredGapStartX, this.debugMode);
        return new ConnectorGeometry(bindingIndex, button, boxPos, boxAbove, boxBelow, boxLeft, boxRight, nudgeX, nudgeY, route.waypoints, OverlayRenderHelper.polylineLength(route.waypoints), route.routeMode, route.routeDebug);
    }

    private List<BoxPosition> committedOtherBoxes(Map<BoxPosition, int[]> committedBoxRects, BoxPosition self) {
        ArrayList<BoxPosition> otherBoxes = new ArrayList<BoxPosition>(committedBoxRects.size());
        for (Map.Entry<BoxPosition, int[]> entry : committedBoxRects.entrySet()) {
            if (entry.getKey() == self) continue;
            BoxPosition original = entry.getKey();
            int[] rect = entry.getValue();
            int lineOffsetX = original.lineEndX - original.boxX;
            int lineOffsetY = original.lineEndY - original.boxY;
            otherBoxes.add(new BoxPosition(rect[0], rect[1], rect[0] + lineOffsetX, rect[1] + lineOffsetY, rect[2], rect[3]));
        }
        return otherBoxes;
    }

    private List<KeyboardKey> orderMouseKeys(List<KeyboardKey> mouseKeys) {
        ArrayList<KeyboardKey> ordered = new ArrayList<KeyboardKey>(mouseKeys);
        ordered.sort((a, b) -> {
            int order = KeyPlacementOrder.mouseKeySortOrder(a.glfwKey) - KeyPlacementOrder.mouseKeySortOrder(b.glfwKey);
            return order != 0 ? order : Integer.compare(a.glfwKey, b.glfwKey);
        });
        return ordered;
    }

    private boolean nudgeOverlapsOtherBox(int x, int y, int width, int height, BoxPosition self, Map<BoxPosition, int[]> committedBoxRects) {
        for (Map.Entry<BoxPosition, int[]> entry : committedBoxRects.entrySet()) {
            int[] other;
            if (entry.getKey() == self || x >= (other = entry.getValue())[0] + other[2] || x + width <= other[0] || y >= other[1] + other[3] || y + height <= other[1]) continue;
            return true;
        }
        return false;
    }

    private int findGapInAdjacentRow(int targetX, KeyboardKey key, boolean above) {
        int adjacentY = this.findAdjacentRowY(key, above);
        if (adjacentY < 0) {
            return -1;
        }
        int[] gaps = this.gapXByRow.get(adjacentY);
        if (gaps == null) {
            return -1;
        }
        int best = -1;
        int bestDistance = Integer.MAX_VALUE;
        for (int gapX : gaps) {
            int distance;
            if (gapX < key.x || gapX > key.x + key.width || (distance = Math.abs(gapX - targetX)) >= bestDistance) continue;
            bestDistance = distance;
            best = gapX;
        }
        return best;
    }

    private int findPreferredAdjacentRowGapStartX(KeyboardKey key, boolean boxAbove, boolean boxBelow, boolean boxLeft, boolean boxRight, int targetX) {
        int leftmostGap;
        if (!boxAbove && !boxBelow) {
            return -1;
        }
        boolean above = boxAbove;
        if (boxLeft) {
            int rightmostGap = this.findExtremeGapInAdjacentRow(key, above, true);
            if (rightmostGap >= 0) {
                return rightmostGap;
            }
        } else if (boxRight && (leftmostGap = this.findExtremeGapInAdjacentRow(key, above, false)) >= 0) {
            return leftmostGap;
        }
        return this.findGapInAdjacentRow(targetX, key, above);
    }

    private int findExtremeGapInAdjacentRow(KeyboardKey key, boolean above, boolean preferRightmost) {
        int adjacentY = this.findAdjacentRowY(key, above);
        if (adjacentY < 0) {
            return -1;
        }
        int[] gaps = this.gapXByRow.get(adjacentY);
        if (gaps == null || gaps.length == 0) {
            return -1;
        }
        int best = -1;
        for (int gapX : gaps) {
            if (gapX < key.x || gapX > key.x + key.width || best >= 0 && (!preferRightmost || gapX <= best) && (preferRightmost || gapX >= best)) continue;
            best = gapX;
        }
        return best;
    }

    private int findAdjacentRowY(KeyboardKey key, boolean above) {
        int padding = KeyboardLayouts.scaledPadding(this.pixelScale);
        int adjacentY = -1;
        int bestDistance = Integer.MAX_VALUE;
        for (int rowY : this.keyRowsByY.keySet()) {
            int distance = above ? Math.abs(rowY + this.keyRowsByY.get((Object)Integer.valueOf((int)rowY)).get((int)0).height + padding - key.y) : Math.abs(rowY - (key.y + key.height + padding));
            if (distance > 1 || distance >= bestDistance) continue;
            bestDistance = distance;
            adjacentY = rowY;
        }
        return adjacentY;
    }

    private int overlapLength(int a1, int a2, int b1, int b2) {
        int low = Math.max(Math.min(a1, a2), Math.min(b1, b2));
        int high = Math.min(Math.max(a1, a2), Math.max(b1, b2));
        return high - low;
    }
}

