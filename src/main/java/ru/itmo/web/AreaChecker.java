package ru.itmo.web;

public final class AreaChecker {
    private static final double EPS = 1e-9;

    public static final double X_MIN = -3;
    public static final double X_MAX = 5;
    public static final double Y_MIN = -5;
    public static final double Y_MAX = 3;

    private static final double[] ALLOWED_X_VALUES = {
            -3, -2, -1, 0, 1, 2, 3, 4, 5
    };

    private static final double[] ALLOWED_RADII = {
            1, 1.5, 2, 2.5, 3
    };

    private AreaChecker() {
    }

    public static boolean isValid(double x, double y, double r) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(r)) {
            return false;
        }

        if (x < X_MIN - EPS || x > X_MAX + EPS
                || y < Y_MIN - EPS || y > Y_MAX + EPS) {
            return false;
        }

        if (!isAllowedRadius(r)) {
            return false;
        }

        return x >= -r - EPS
                && x <= r + EPS
                && y >= -r - EPS
                && y <= r + EPS;
    }

    public static boolean isValidGraphPoint(double x, double y, double r) {
        return isValid(x, y, r);
    }

    public static boolean isValidGraphPoint(Point point, double r) {
        return point != null && isValidGraphPoint(point.getX(), point.getY(), r);
    }

    public static boolean isValidFormPoint(double x, double y, double r) {
        return isValid(x, y, r) && isAllowedFormX(x);
    }

    public static boolean isValidFormPoint(Point point, double r) {
        return point != null && isValidFormPoint(point.getX(), point.getY(), r);
    }

    public static boolean isHit(double x, double y, double r) {
        if (!isValidGraphPoint(x, y, r)) {
            return false;
        }

        boolean inTriangle = x <= EPS
                && y >= -EPS
                && y <= x + r + EPS;

        boolean inRectangle = x <= EPS
                && y <= EPS
                && x >= -r - EPS
                && y >= -r - EPS;

        boolean inCircle = x >= -EPS
                && y <= EPS
                && x * x + y * y <= r * r + EPS;

        return inTriangle || inRectangle || inCircle;
    }

    public static boolean isHit(Point point, double r) {
        return point != null && isHit(point.getX(), point.getY(), r);
    }

    private static boolean isAllowedFormX(double x) {
        for (double allowedX : ALLOWED_X_VALUES) {
            if (Math.abs(x - allowedX) <= EPS) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAllowedRadius(double r) {
        for (double allowedRadius : ALLOWED_RADII) {
            if (Math.abs(r - allowedRadius) <= EPS) {
                return true;
            }
        }
        return false;
    }
}