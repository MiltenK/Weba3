package ru.itmo.web;

public final class AreaChecker {

    private AreaChecker() {
    }

    public static boolean contains(double x, double y, double r) {
        // Треугольник во II четверти:
        // вершины (-R, 0), (0, 0), (0, R/2).
        boolean triangle =
                x >= -r
                        && x <= 0
                        && y >= 0
                        && y <= (x + r) / 2.0;

        // Четверть круга радиуса R в III четверти.
        boolean quarterCircle =
                x <= 0
                        && y <= 0
                        && x * x + y * y <= r * r;

        // Прямоугольник в IV четверти:
        // 0 <= x <= R, -R <= y <= 0.
        boolean rectangle =
                x >= 0
                        && x <= r
                        && y >= -r
                        && y <= 0;

        return triangle || quarterCircle || rectangle;
    }
}