package ru.itmo.web;

import java.io.Serializable;
import java.util.Objects;

public final class Point implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long id;
    private final double x;
    private final double y;

    public Point(long id, double x, double y) {
        if (id < 0) {
            throw new IllegalArgumentException(
                    "ID точки не может быть отрицательным."
            );
        }

        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException(
                    "Координаты точки должны быть конечными числами."
            );
        }

        this.id = id;
        this.x = normalizeZero(x);
        this.y = normalizeZero(y);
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

    private static double normalizeZero(double value) {
        return value == 0.0 ? 0.0 : value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof Point)) {
            return false;
        }

        Point that = (Point) other;

        return id == that.id
                && Double.compare(x, that.x) == 0
                && Double.compare(y, that.y) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, x, y);
    }

    @Override
    public String toString() {
        return "Point{"
                + "id=" + id
                + ", x=" + x
                + ", y=" + y
                + '}';
    }
}