package ru.itmo.web;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

public final class PointResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Point point;
    private final double r;
    private final boolean hit;
    private final Instant createdAt;

    public PointResult(long id, double x, double y, double r, boolean hit) {
        this(new Point(id, x, y), r, hit, Instant.now());
    }

    public PointResult(
            long id,
            double x,
            double y,
            double r,
            boolean hit,
            Instant createdAt
    ) {
        this(new Point(id, x, y), r, hit, createdAt);
    }

    public PointResult(Point point, double r, boolean hit) {
        this(point, r, hit, Instant.now());
    }

    public PointResult(
            Point point,
            double r,
            boolean hit,
            Instant createdAt
    ) {
        if (!Double.isFinite(r)) {
            throw new IllegalArgumentException(
                    "Радиус должен быть конечным числом."
            );
        }

        this.point = Objects.requireNonNull(point, "point");
        this.r = r;
        this.hit = hit;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public Point getPoint() {
        return point;
    }

    public long getId() {
        return point.getId();
    }

    public double getX() {
        return point.getX();
    }

    public double getY() {
        return point.getY();
    }

    public double getR() {
        return r;
    }

    public boolean isHit() {
        return hit;
    }

    public boolean getHit() {
        return hit;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getTimestamp() {
        return createdAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof PointResult)) {
            return false;
        }

        PointResult that = (PointResult) other;

        return point.equals(that.point)
                && Double.compare(r, that.r) == 0
                && hit == that.hit
                && createdAt.equals(that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(point, r, hit, createdAt);
    }

    @Override
    public String toString() {
        return "PointResult{"
                + "point=" + point
                + ", r=" + r
                + ", hit=" + hit
                + ", createdAt=" + createdAt
                + '}';
    }
}