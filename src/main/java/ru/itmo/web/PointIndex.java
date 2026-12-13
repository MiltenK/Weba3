package ru.itmo.web;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class PointIndex implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int BLOOM_SIZE = 1 << 20;
    private static final int HASH_COUNT = 4;

    private final Map<Long, PointResult> byId = new HashMap<>();

    private final Map<Point, PointResult> byPoint = new HashMap<>();

    private final BitSet idFilter = new BitSet(BLOOM_SIZE);
    private final BitSet pointFilter = new BitSet(BLOOM_SIZE);

    public synchronized void add(PointResult result) {
        Objects.requireNonNull(result, "result");

        Point point = result.getPoint();
        long id = point.getId();

        if (byId.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Точка с таким ID уже существует."
            );
        }

        byId.put(id, result);

        // Сохраняем первую точку с такими координатами.
        byPoint.putIfAbsent(point, result);

        addToFilter(idFilter, id);
        addToFilter(pointFilter, pointFilterKey(point));
    }

    public synchronized PointResult findById(long id) {
        return byId.get(id);
    }

    public synchronized PointResult findByPoint(Point point) {
        Objects.requireNonNull(point, "point");

        if (!mightContainPoint(point)) {
            return null;
        }

        return byPoint.get(point);
    }

    public synchronized PointResult findPoint(Point point) {
        return findByPoint(point);
    }

    public synchronized boolean mightContainId(long id) {
        return mightContain(idFilter, id);
    }

    public synchronized boolean mightContainPoint(Point point) {
        Objects.requireNonNull(point, "point");

        return mightContain(
                pointFilter,
                pointFilterKey(point)
        );
    }

    public static PointResult findByPointLinear(
            Collection<PointResult> results,
            Point point
    ) {
        Objects.requireNonNull(results, "results");
        Objects.requireNonNull(point, "point");

        for (PointResult result : results) {
            if (point.equals(result.getPoint())) {
                return result;
            }
        }

        return null;
    }

    public synchronized List<PointResult> getAll() {
        List<PointResult> results =
                new ArrayList<>(byId.values());

        results.sort(
                Comparator.comparingLong(PointResult::getId)
        );

        return results;
    }

    public synchronized void clear() {
        byId.clear();
        byPoint.clear();

        idFilter.clear();
        pointFilter.clear();
    }

    private static long pointFilterKey(Point point) {
        long xBits = Double.doubleToLongBits(point.getX());
        long yBits = Double.doubleToLongBits(point.getY());

        // ID больше не участвует в вычислении ключа.
        return mix64(
                xBits ^ Long.rotateLeft(yBits, 32)
        );
    }

    private static void addToFilter(BitSet filter, long key) {
        long hash1 = mix64(key);
        long hash2 = mix64(
                key ^ 0x9E3779B97F4A7C15L
        ) | 1L;

        for (int i = 0; i < HASH_COUNT; i++) {
            int index = (int) Math.floorMod(
                    hash1 + i * hash2,
                    (long) BLOOM_SIZE
            );

            filter.set(index);
        }
    }

    private static boolean mightContain(BitSet filter, long key) {
        long hash1 = mix64(key);
        long hash2 = mix64(
                key ^ 0x9E3779B97F4A7C15L
        ) | 1L;

        for (int i = 0; i < HASH_COUNT; i++) {
            int index = (int) Math.floorMod(
                    hash1 + i * hash2,
                    (long) BLOOM_SIZE
            );

            if (!filter.get(index)) {
                return false;
            }
        }

        return true;
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 33))
                * 0xff51afd7ed558ccdL;

        value = (value ^ (value >>> 33))
                * 0xc4ceb9fe1a85ec53L;

        return value ^ (value >>> 33);
    }
}