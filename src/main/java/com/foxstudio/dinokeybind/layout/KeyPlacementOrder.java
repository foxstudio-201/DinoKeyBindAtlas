/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 */
package com.foxstudio.dinokeybind.layout;

import com.foxstudio.dinokeybind.layout.KeyboardKey;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class KeyPlacementOrder {
    private KeyPlacementOrder() {
    }

    public static Map<KeyboardKey, Integer> buildCenterColumnSweepPriority(Collection<KeyboardKey> physicalKeys, Collection<KeyboardKey> visibleKeys) {
        Map<Integer, List<KeyboardKey>> physicalRows = KeyPlacementOrder.buildKeyboardRows(physicalKeys);
        if (physicalRows.isEmpty()) {
            return new LinkedHashMap<KeyboardKey, Integer>();
        }
        HashSet<KeyboardKey> visibleKeyboardKeys = new HashSet<KeyboardKey>();
        for (KeyboardKey key : visibleKeys) {
            if (key.isMouseKey) continue;
            visibleKeyboardKeys.add(key);
        }
        if (visibleKeyboardKeys.isEmpty()) {
            return new LinkedHashMap<KeyboardKey, Integer>();
        }
        Map<Integer, Integer> rowPriority = KeyPlacementOrder.buildCenterOutRowPriority(physicalKeys);
        ArrayList<Integer> orderedRows = new ArrayList<Integer>(physicalRows.keySet());
        orderedRows.sort((a, b) -> Integer.compare(rowPriority.getOrDefault(a, Integer.MAX_VALUE), rowPriority.getOrDefault(b, Integer.MAX_VALUE)));
        int step2 = KeyPlacementOrder.estimateColumnStep2(physicalRows);
        int mergeThreshold2 = Math.max(4, step2 / 3);
        LinkedHashMap<Integer, Integer> rowOffset2ByY = new LinkedHashMap<Integer, Integer>();
        LinkedHashMap<KeyboardKey, Integer> normalizedCenter2ByKey = new LinkedHashMap<KeyboardKey, Integer>();
        ArrayList<Integer> referenceCenters2 = new ArrayList<Integer>();
        Iterator iterator = orderedRows.iterator();
        while (iterator.hasNext()) {
            int rowY = (Integer)iterator.next();
            List<KeyboardKey> rowKeys = physicalRows.get(rowY);
            int rowOffset2 = referenceCenters2.isEmpty() ? 0 : KeyPlacementOrder.findBestRowOffset2(rowKeys, referenceCenters2, mergeThreshold2);
            rowOffset2ByY.put(rowY, rowOffset2);
            for (KeyboardKey key : rowKeys) {
                int normalizedCenter2 = KeyPlacementOrder.center2X(key) + rowOffset2;
                normalizedCenter2ByKey.put(key, normalizedCenter2);
                referenceCenters2.add(normalizedCenter2);
            }
        }
        List<Integer> columnCenters2 = KeyPlacementOrder.collapseCenters(new ArrayList<Integer>(referenceCenters2), mergeThreshold2);
        if (columnCenters2.isEmpty()) {
            return new LinkedHashMap<KeyboardKey, Integer>();
        }
        int anchorRowY = (Integer)orderedRows.get(0);
        ArrayList<KeyboardKey> anchorRow = new ArrayList<KeyboardKey>(physicalRows.get(anchorRowY));
        anchorRow.sort((a, b) -> Integer.compare(a.x, b.x));
        KeyboardKey anchorKey = (KeyboardKey)anchorRow.get(Math.max(0, (anchorRow.size() - 1) / 2));
        int anchorCenter2 = normalizedCenter2ByKey.getOrDefault(anchorKey, KeyPlacementOrder.center2X(anchorKey));
        int centerColumnIndex = KeyPlacementOrder.findNearestColumnIndex(columnCenters2, anchorCenter2);
        LinkedHashMap<Integer, List<KeyboardKey>> visibleKeysByColumn = new LinkedHashMap<Integer, List<KeyboardKey>>();
        for (KeyboardKey key : visibleKeyboardKeys) {
            int normalizedCenter2 = normalizedCenter2ByKey.getOrDefault(key, KeyPlacementOrder.center2X(key));
            int columnIndex = KeyPlacementOrder.findNearestColumnIndex(columnCenters2, normalizedCenter2);
            visibleKeysByColumn.computeIfAbsent(columnIndex, ignored -> new ArrayList()).add(key);
        }
        LinkedHashMap<KeyboardKey, Integer> priority = new LinkedHashMap<KeyboardKey, Integer>();
        int order = 0;
        for (int columnIndex : KeyPlacementOrder.buildCenterOutColumnIndexes(columnCenters2.size(), centerColumnIndex)) {
            List<KeyboardKey> columnKeys = visibleKeysByColumn.get(columnIndex);
            if (columnKeys == null || columnKeys.isEmpty()) continue;
            int columnCenter2 = columnCenters2.get(columnIndex);
            columnKeys.sort((a, b) -> {
                int distanceB;
                int rowB;
                int rowA = rowPriority.getOrDefault(a.y, Integer.MAX_VALUE);
                if (rowA != (rowB = rowPriority.getOrDefault(b.y, Integer.MAX_VALUE).intValue())) {
                    return Integer.compare(rowA, rowB);
                }
                int distanceA = Math.abs(normalizedCenter2ByKey.getOrDefault(a, KeyPlacementOrder.center2X(a)) - columnCenter2);
                if (distanceA != (distanceB = Math.abs(normalizedCenter2ByKey.getOrDefault(b, KeyPlacementOrder.center2X(b)) - columnCenter2))) {
                    return Integer.compare(distanceA, distanceB);
                }
                if (a.y != b.y) {
                    return Integer.compare(a.y, b.y);
                }
                return Integer.compare(a.x, b.x);
            });
            for (KeyboardKey key : columnKeys) {
                if (priority.containsKey(key)) continue;
                priority.put(key, order++);
            }
        }
        return priority;
    }

    public static Map<Integer, Integer> buildCenterOutRowPriority(Collection<KeyboardKey> keys) {
        ArrayList<Integer> rows = new ArrayList<Integer>();
        for (KeyboardKey key : keys) {
            if (key.isMouseKey || rows.contains(key.y)) continue;
            rows.add(key.y);
        }
        rows.sort(Integer::compareTo);
        LinkedHashMap<Integer, Integer> priority = new LinkedHashMap<Integer, Integer>();
        if (rows.isEmpty()) {
            return priority;
        }
        int centerIndex = rows.size() / 2;
        int rank = 0;
        priority.put((Integer)rows.get(centerIndex), rank++);
        for (int offset = 1; offset < rows.size(); ++offset) {
            int lower;
            int upper = centerIndex - offset;
            if (upper >= 0) {
                priority.put((Integer)rows.get(upper), rank++);
            }
            if ((lower = centerIndex + offset) >= rows.size()) continue;
            priority.put((Integer)rows.get(lower), rank++);
        }
        return priority;
    }

    public static Map<KeyboardKey, Integer> buildGlobalEdgePriority(Collection<KeyboardKey> visibleKeys) {
        LinkedHashMap<KeyboardKey, Integer> priority = new LinkedHashMap<KeyboardKey, Integer>();
        KeyboardKey leftmost = null;
        KeyboardKey rightmost = null;
        for (KeyboardKey key : visibleKeys) {
            int bestRight;
            if (key.isMouseKey) continue;
            if (leftmost == null || key.x < leftmost.x || key.x == leftmost.x && key.y < leftmost.y) {
                leftmost = key;
            }
            int keyRight = key.x + key.width;
            int n = bestRight = rightmost == null ? Integer.MIN_VALUE : rightmost.x + rightmost.width;
            if (rightmost != null && keyRight <= bestRight && (keyRight != bestRight || key.y >= rightmost.y)) continue;
            rightmost = key;
        }
        int order = 0;
        if (leftmost != null) {
            priority.put(leftmost, order++);
        }
        if (rightmost != null && rightmost != leftmost) {
            priority.put(rightmost, order);
        }
        return priority;
    }

    public static Map<KeyboardKey, Integer> buildRowCenterOutPriority(Collection<KeyboardKey> physicalKeys, Collection<KeyboardKey> visibleKeys) {
        LinkedHashMap<Integer, List<KeyboardKey>> keysByRow = new LinkedHashMap<Integer, List<KeyboardKey>>();
        for (KeyboardKey keyboardKey : physicalKeys) {
            if (keyboardKey.isMouseKey) continue;
            keysByRow.computeIfAbsent(keyboardKey.y, ignored -> new ArrayList()).add(keyboardKey);
        }
        HashSet<KeyboardKey> visibleSet = new HashSet<KeyboardKey>();
        for (KeyboardKey key : visibleKeys) {
            if (key.isMouseKey) continue;
            visibleSet.add(key);
        }
        Map<Integer, Integer> rowPriority = KeyPlacementOrder.buildCenterOutRowPriority(physicalKeys);
        LinkedHashMap<KeyboardKey, Integer> priority = new LinkedHashMap<KeyboardKey, Integer>();
        LinkedHashMap<Integer, List<KeyboardKey>> sweepByRow = new LinkedHashMap<Integer, List<KeyboardKey>>();
        for (List<KeyboardKey> rowKeys : keysByRow.values()) {
            ArrayList<KeyboardKey> rowByX = new ArrayList<KeyboardKey>(rowKeys);
            rowByX.sort((a, b) -> Integer.compare(a.x, b.x));
            ArrayList<KeyboardKey> sweepOrder = new ArrayList<KeyboardKey>();
            int startIndex = Math.max(0, (rowByX.size() - 1) / 2);
            for (int offset = 0; offset < rowByX.size(); ++offset) {
                int leftIndex;
                int rightIndex = startIndex + offset;
                if (rightIndex < rowByX.size()) {
                    sweepOrder.add(rowByX.get(rightIndex));
                }
                if (offset == 0 || (leftIndex = startIndex - offset) < 0) continue;
                sweepOrder.add(rowByX.get(leftIndex));
            }
            sweepByRow.put(rowKeys.get(0).y, sweepOrder);
        }
        ArrayList<Integer> orderedRows = new ArrayList<Integer>(sweepByRow.keySet());
        orderedRows.sort((a, b) -> Integer.compare(rowPriority.getOrDefault(a, Integer.MAX_VALUE), rowPriority.getOrDefault(b, Integer.MAX_VALUE)));
        int order = 0;
        int maxSlots = 0;
        for (List<KeyboardKey> row : sweepByRow.values()) {
            maxSlots = Math.max(maxSlots, row.size());
        }
        for (int slot = 0; slot < maxSlots; ++slot) {
            Iterator<Integer> iterator = orderedRows.iterator();
            while (iterator.hasNext()) {
                KeyboardKey key;
                int rowY = iterator.next();
                List<KeyboardKey> row = sweepByRow.get(rowY);
                if (slot >= row.size() || !visibleSet.contains(key = row.get(slot))) continue;
                priority.put(key, order++);
            }
        }
        return priority;
    }

    public static int compareKeyboardKeys(KeyboardKey a, KeyboardKey b, Map<KeyboardKey, Integer> placementPriority) {
        int pb;
        int pa = placementPriority.getOrDefault(a, Integer.MAX_VALUE);
        if (pa != (pb = placementPriority.getOrDefault(b, Integer.MAX_VALUE).intValue())) {
            return Integer.compare(pa, pb);
        }
        if (a.y != b.y) {
            return Integer.compare(a.y, b.y);
        }
        return Integer.compare(a.x, b.x);
    }

    public static int compareKeyboardKeys(KeyboardKey a, KeyboardKey b, Map<KeyboardKey, Integer> edgePriority, Map<Integer, Integer> rowPriority, Map<KeyboardKey, Integer> rowCenterOutPriority) {
        int ob;
        int pb;
        int eb;
        int ea = edgePriority.getOrDefault(a, Integer.MAX_VALUE);
        if (ea != (eb = edgePriority.getOrDefault(b, Integer.MAX_VALUE).intValue())) {
            return Integer.compare(ea, eb);
        }
        int pa = rowPriority.getOrDefault(a.y, Integer.MAX_VALUE);
        if (pa != (pb = rowPriority.getOrDefault(b.y, Integer.MAX_VALUE).intValue())) {
            return Integer.compare(pa, pb);
        }
        int oa = rowCenterOutPriority.getOrDefault(a, Integer.MAX_VALUE);
        if (oa != (ob = rowCenterOutPriority.getOrDefault(b, Integer.MAX_VALUE).intValue())) {
            return Integer.compare(oa, ob);
        }
        if (a.y != b.y) {
            return Integer.compare(a.y, b.y);
        }
        return Integer.compare(a.x, b.x);
    }

    public static int mouseKeySortOrder(int glfwKey) {
        int mbo = -100;
        if (glfwKey == mbo + 1) {
            return 0;
        }
        if (glfwKey == mbo + 0) {
            return 1;
        }
        if (glfwKey == mbo + 4) {
            return 2;
        }
        if (glfwKey == mbo + 3) {
            return 3;
        }
        return 4;
    }

    private static Map<Integer, List<KeyboardKey>> buildKeyboardRows(Collection<KeyboardKey> keys) {
        LinkedHashMap<Integer, List<KeyboardKey>> rows = new LinkedHashMap<Integer, List<KeyboardKey>>();
        for (KeyboardKey key : keys) {
            if (key.isMouseKey) continue;
            rows.computeIfAbsent(key.y, ignored -> new ArrayList()).add(key);
        }
        for (List<KeyboardKey> row : rows.values()) {
            row.sort((a, b) -> Integer.compare(a.x, b.x));
        }
        return rows;
    }

    private static int estimateColumnStep2(Map<Integer, List<KeyboardKey>> rows) {
        ArrayList<Integer> steps2 = new ArrayList<Integer>();
        for (List<KeyboardKey> row : rows.values()) {
            for (int index = 1; index < row.size(); ++index) {
                int step2 = KeyPlacementOrder.center2X(row.get(index)) - KeyPlacementOrder.center2X(row.get(index - 1));
                if (step2 <= 0) continue;
                steps2.add(step2);
            }
        }
        if (steps2.isEmpty()) {
            return 34;
        }
        steps2.sort(Integer::compareTo);
        return (Integer)steps2.get(steps2.size() / 2);
    }

    private static int findBestRowOffset2(List<KeyboardKey> rowKeys, List<Integer> referenceCenters2, int mergeThreshold2) {
        HashSet<Integer> candidateOffsets2 = new HashSet<Integer>();
        candidateOffsets2.add(0);
        for (KeyboardKey key : rowKeys) {
            int keyCenter2 = KeyPlacementOrder.center2X(key);
            for (int referenceCenter2 : referenceCenters2) {
                candidateOffsets2.add(referenceCenter2 - keyCenter2);
            }
        }
        int bestOffset2 = 0;
        int bestMatches = Integer.MIN_VALUE;
        int bestDistance = Integer.MAX_VALUE;
        int bestMagnitude = Integer.MAX_VALUE;
        Iterator iterator = candidateOffsets2.iterator();
        while (iterator.hasNext()) {
            int candidateOffset2 = (Integer)iterator.next();
            int matches = 0;
            int totalDistance = 0;
            for (KeyboardKey key : rowKeys) {
                int distance = KeyPlacementOrder.nearestDistance(referenceCenters2, KeyPlacementOrder.center2X(key) + candidateOffset2);
                totalDistance += distance;
                if (distance > mergeThreshold2) continue;
                ++matches;
            }
            int magnitude = Math.abs(candidateOffset2);
            if (matches <= bestMatches && (matches != bestMatches || totalDistance >= bestDistance) && (matches != bestMatches || totalDistance != bestDistance || magnitude >= bestMagnitude)) continue;
            bestOffset2 = candidateOffset2;
            bestMatches = matches;
            bestDistance = totalDistance;
            bestMagnitude = magnitude;
        }
        return bestOffset2;
    }

    private static int nearestDistance(List<Integer> referenceCenters2, int targetCenter2) {
        int bestDistance = Integer.MAX_VALUE;
        for (int referenceCenter2 : referenceCenters2) {
            bestDistance = Math.min(bestDistance, Math.abs(referenceCenter2 - targetCenter2));
        }
        return bestDistance;
    }

    private static List<Integer> collapseCenters(List<Integer> centers2, int mergeThreshold2) {
        if (centers2.isEmpty()) {
            return List.of();
        }
        centers2.sort(Integer::compareTo);
        ArrayList<Integer> collapsed = new ArrayList<Integer>();
        int clusterSum = centers2.get(0);
        int clusterCount = 1;
        for (int index = 1; index < centers2.size(); ++index) {
            int clusterAverage;
            int center2 = centers2.get(index);
            if (Math.abs(center2 - (clusterAverage = clusterSum / clusterCount)) <= mergeThreshold2) {
                clusterSum += center2;
                ++clusterCount;
                continue;
            }
            collapsed.add(clusterAverage);
            clusterSum = center2;
            clusterCount = 1;
        }
        collapsed.add(clusterSum / clusterCount);
        return collapsed;
    }

    private static List<Integer> buildCenterOutColumnIndexes(int columnCount, int centerColumnIndex) {
        ArrayList<Integer> order = new ArrayList<Integer>();
        if (columnCount <= 0) {
            return order;
        }
        order.add(centerColumnIndex);
        int offset = 1;
        while (order.size() < columnCount) {
            int right;
            int left = centerColumnIndex - offset;
            if (left >= 0) {
                order.add(left);
            }
            if ((right = centerColumnIndex + offset) < columnCount) {
                order.add(right);
            }
            ++offset;
        }
        return order;
    }

    private static int findNearestColumnIndex(List<Integer> columnCenters2, int targetCenter2) {
        int bestIndex = 0;
        int bestDistance = Math.abs(columnCenters2.get(0) - targetCenter2);
        for (int index = 1; index < columnCenters2.size(); ++index) {
            int distance = Math.abs(columnCenters2.get(index) - targetCenter2);
            if (distance >= bestDistance) continue;
            bestIndex = index;
            bestDistance = distance;
        }
        return bestIndex;
    }

    private static int center2X(KeyboardKey key) {
        return key.x * 2 + key.width;
    }
}

