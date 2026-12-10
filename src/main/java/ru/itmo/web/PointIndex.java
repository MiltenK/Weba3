package ru.itmo.web;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class PointIndex implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final int BLOOM_FILTER_SIZE = 1 << 20;
    private static final int BLOOM_HASH_COUNT = 4;

    private final Map<Long, PointResult> pointsById = new HashMap<>();
    private final Map<Point, PointResult> pointsByPoint = new HashMap<>();

    private final BitSet idBloomFilter = new BitSet(BLOOM_FILTER_SIZE);
    private final BitSet pointBloomFilter = new BitSet(BLOOM_FILTER_SIZE);

    public synchronized void add(PointResult result) {
        Objects.requireNonNull(result, "result");

        Point point = result.getPoint();

        if (pointsById.containsKey(point.getId())) {
            throw new IllegalArgumentException(
                    "Точка с таким идентификатором уже существует."
            );
        }

        if (pointsByPoint.containsKey(point)) {
            throw new IllegalArgumentException("Такая точка уже существует.");
        }

        pointsById.put(point.getId(), result);
        pointsByPoint.put(point, result);

        addToBloomFilter(idBloomFilter, point.getId());
        addToBloomFilter(pointBloomFilter, pointFilterKey(point));
    }

    public synchronized PointResult findById(long id) {
        return pointsById.get(id);
    }

    /**
     * Ищет точку по полному объекту Point: id, x и y.
     */
    public synchronized PointResult findByPoint(Point point) {
        if (point == null
                || !mightContainInBloomFilter(
                pointBloomFilter,
                pointFilterKey(point)
        )) {
            return null;
        }

        return pointsByPoint.get(point);
    }

    public synchronized PointResult findPoint(Point point) {
        return findByPoint(point);
    }

    public synchronized boolean mightContainId(long id) {
        return mightContainInBloomFilter(idBloomFilter, id);
    }

    public synchronized boolean mightContainPoint(Point point) {
        return point != null
                && mightContainInBloomFilter(
                pointBloomFilter,
                pointFilterKey(point)
        );
    }

    public static PointResult findByPointLinear(
            Collection<PointResult> points,
            Point point
    ) {
        Objects.requireNonNull(points, "points");

        if (point == null) {
            return null;
        }

        for (PointResult result : points) {
            if (result != null && point.equals(result.getPoint())) {
                return result;
            }
        }

        return null;
    }

    public synchronized List<PointResult> getAll() {
        List<PointResult> result = new ArrayList<>(pointsById.values());
        result.sort(Comparator.comparingLong(PointResult::getId));
        return Collections.unmodifiableList(result);
    }

    public synchronized int size() {
        return pointsById.size();
    }

    public synchronized boolean isEmpty() {
        return pointsById.isEmpty();
    }

    public synchronized void clear() {
        pointsById.clear();
        pointsByPoint.clear();
        idBloomFilter.clear();
        pointBloomFilter.clear();
    }

    private static long pointFilterKey(Point point) {
        long idHash = mix64(point.getId());
        long xHash = mix64(Double.doubleToLongBits(point.getX()));
        long yHash = mix64(Double.doubleToLongBits(point.getY()));

        return mix64(
                idHash
                        ^ Long.rotateLeft(xHash, 21)
                        ^ Long.rotateLeft(yHash, 42)
        );
    }

    private static void addToBloomFilter(BitSet bloomFilter, long value) {
        for (int i = 0; i < BLOOM_HASH_COUNT; i++) {
            bloomFilter.set(bloomPosition(value, i));
        }
    }

    private static boolean mightContainInBloomFilter(
            BitSet bloomFilter,
            long value
    ) {
        for (int i = 0; i < BLOOM_HASH_COUNT; i++) {
            if (!bloomFilter.get(bloomPosition(value, i))) {
                return false;
            }
        }

        return true;
    }

    private static int bloomPosition(long value, int hashNumber) {
        long firstHash = mix64(value + 0x9E3779B97F4A7C15L);
        long secondHash = mix64(value ^ 0xC2B2AE3D27D4EB4FL) | 1L;
        long combinedHash = firstHash + hashNumber * secondHash;

        return (int) Long.remainderUnsigned(combinedHash, BLOOM_FILTER_SIZE);
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 33)) * 0xff51afd7ed558ccdL;
        value = (value ^ (value >>> 33)) * 0xc4ceb9fe1a85ec53L;
        return value ^ (value >>> 33);
    }
}