package ru.itmo.web;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

public final class PointResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long id;
    private final double x;
    private final double y;
    private final double r;
    private final boolean hit;
    private final Instant createdAt;

    public PointResult(long id, double x, double y, double r, boolean hit) {
        this(id, x, y, r, hit, Instant.now());
    }

    public PointResult(
            long id,
            double x,
            double y,
            double r,
            boolean hit,
            Instant createdAt
    ) {
        if (id < 0) {
            throw new IllegalArgumentException(
                    "Идентификатор точки не может быть отрицательным."
            );
        }
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(r)) {
            throw new IllegalArgumentException(
                    "Координаты и радиус должны быть конечными числами."
            );
        }

        this.id = id;
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public long getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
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
        return id == that.id
                && Double.compare(x, that.x) == 0
                && Double.compare(y, that.y) == 0
                && Double.compare(r, that.r) == 0
                && hit == that.hit
                && createdAt.equals(that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, x, y, r, hit, createdAt);
    }

    @Override
    public String toString() {
        return "PointResult{"
                + "id=" + id
                + ", x=" + x
                + ", y=" + y
                + ", r=" + r
                + ", hit=" + hit
                + ", createdAt=" + createdAt
                + '}';
    }
}