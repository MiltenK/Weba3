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
                    "ID не может быть отрицательным."
            );
        }

        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException(
                    "Координаты должны быть конечными числами."
            );
        }

        this.id = id;
        this.x = x == 0.0 ? 0.0 : x;
        this.y = y == 0.0 ? 0.0 : y;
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

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Point)) {
            return false;
        }

        Point that = (Point) object;

        return Double.compare(x, that.x) == 0
                && Double.compare(y, that.y) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "Point{" +
                "id=" + id +
                ", x=" + x +
                ", y=" + y +
                '}';
    }
}