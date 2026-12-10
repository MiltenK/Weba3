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
import java.util.NavigableMap;
import java.util.Objects;
import java.util.TreeMap;

public final class PointIndex implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final int BLOOM_FILTER_SIZE = 1 << 20;
    private static final int BLOOM_HASH_COUNT = 4;

    private final Map<Long, PointResult> pointsById = new HashMap<>();
    private final NavigableMap<Double, NavigableMap<Long, PointResult>> pointsByX =
            new TreeMap<>();
    private final BitSet idBloomFilter = new BitSet(BLOOM_FILTER_SIZE);
    private final BitSet xBloomFilter = new BitSet(BLOOM_FILTER_SIZE);

    public synchronized void add(PointResult point) {
        Objects.requireNonNull(point, "point");

        if (!Double.isFinite(point.getX())) {
            throw new IllegalArgumentException("Значение X должно быть конечным числом.");
        }
        if (pointsById.containsKey(point.getId())) {
            throw new IllegalArgumentException(
                    "Точка с таким идентификатором уже существует."
            );
        }

        pointsById.put(point.getId(), point);

        double normalizedX = normalizeZero(point.getX());
        NavigableMap<Long, PointResult> pointsAtX =
                pointsByX.computeIfAbsent(normalizedX, key -> new TreeMap<>());
        pointsAtX.put(point.getId(), point);

        addToBloomFilter(idBloomFilter, point.getId());
        addToBloomFilter(xBloomFilter, Double.doubleToLongBits(normalizedX));
    }

    public synchronized PointResult findById(long id) {
        return pointsById.get(id);
    }

    public synchronized boolean mightContainId(long id) {
        return mightContainInBloomFilter(idBloomFilter, id);
    }

    public synchronized boolean mightContainX(double x) {
        if (!Double.isFinite(x)) {
            return false;
        }

        double normalizedX = normalizeZero(x);
        return mightContainInBloomFilter(
                xBloomFilter,
                Double.doubleToLongBits(normalizedX)
        );
    }

    public synchronized List<PointResult> findXRange(double minX, double maxX) {
        if (!isValidRange(minX, maxX)) {
            return Collections.emptyList();
        }

        double normalizedMinX = normalizeZero(minX);
        double normalizedMaxX = normalizeZero(maxX);
        NavigableMap<Double, NavigableMap<Long, PointResult>> range =
                pointsByX.subMap(normalizedMinX, true, normalizedMaxX, true);

        List<PointResult> matches = new ArrayList<>();
        for (NavigableMap<Long, PointResult> pointsAtX : range.values()) {
            matches.addAll(pointsAtX.values());
        }

        matches.sort(Comparator.comparingLong(PointResult::getId));
        return Collections.unmodifiableList(matches);
    }

    public static List<PointResult> findXRangeLinear(
            Collection<PointResult> points,
            double minX,
            double maxX
    ) {
        Objects.requireNonNull(points, "points");

        if (!isValidRange(minX, maxX)) {
            return Collections.emptyList();
        }

        List<PointResult> matches = new ArrayList<>();
        for (PointResult point : points) {
            if (point != null && point.getX() >= minX && point.getX() <= maxX) {
                matches.add(point);
            }
        }

        matches.sort(Comparator.comparingLong(PointResult::getId));
        return Collections.unmodifiableList(matches);
    }

    public synchronized List<PointResult> getAll() {
        List<PointResult> points = new ArrayList<>(pointsById.values());
        points.sort(Comparator.comparingLong(PointResult::getId));
        return Collections.unmodifiableList(points);
    }

    public synchronized int size() {
        return pointsById.size();
    }

    public synchronized boolean isEmpty() {
        return pointsById.isEmpty();
    }

    public synchronized void clear() {
        pointsById.clear();
        pointsByX.clear();
        idBloomFilter.clear();
        xBloomFilter.clear();
    }

    private static boolean isValidRange(double minX, double maxX) {
        return Double.isFinite(minX)
                && Double.isFinite(maxX)
                && minX <= maxX;
    }

    private static double normalizeZero(double value) {
        return value == 0.0 ? 0.0 : value;
    }

    private static void addToBloomFilter(BitSet bloomFilter, long value) {
        for (int i = 0; i < BLOOM_HASH_COUNT; i++) {
            bloomFilter.set(bloomPosition(value, i));
        }
    }

    private static boolean mightContainInBloomFilter(BitSet bloomFilter, long value) {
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