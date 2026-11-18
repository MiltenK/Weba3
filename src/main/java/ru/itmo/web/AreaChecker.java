package ru.itmo.web;

public final class AreaChecker {

    private static final double EPS = 1e-9;

    private static final double X_MIN = -3;
    private static final double X_MAX = 5;
    private static final double Y_MIN = -5;
    private static final double Y_MAX = 3;

    private static final double[] ALLOWED_X = {-3, -2, -1, 0, 1, 2, 3, 4, 5};
    private static final double[] ALLOWED_R = {1, 1.5, 2, 2.5, 3};



    public static boolean isValid(double x, double y, double r) {
        return  Double.isFinite(x)
//                && Double.isFinite(y)
//                && Double.isFinite(r)
                && x >= X_MIN - EPS
                && x <= X_MAX + EPS
                && y >= Y_MIN - EPS
                && y <= Y_MAX + EPS

                && x >= -r - EPS
                && x <= r + EPS
                && y >= -r - EPS
                && y <= r + EPS
//                && isFormXAllowed(x)
                && isRadiusAllowed(r);
    }


    public static boolean isFormXAllowed(double x) {
        return contains(ALLOWED_X, x);
    }


   // public static boolean isValidGraphClick(double x, double y, double r) {
     //   return isValid(x, y, r)
       //         && Math.abs(x) <= r + EPS
         //       && Math.abs(y) <= r + EPS;
    //}

    public static boolean isRadiusAllowed(double r) {
        return contains(ALLOWED_R, r);
    }


    public static boolean isHit(double x, double y, double r) {

        if (!isValid(x,y,r)) {
            return false;
        }

        // Треугольник: (-R, 0), (0, 0), (0, R/2).
        boolean triangle =
                x >= -r - EPS
                        && x <= EPS
                        && y >= -EPS
                        && y <= (x + r) / 2.0 + EPS;

        // Четверть круга радиуса R в III четверти.
        boolean quarterCircle =
                x <= EPS
                        && y <= EPS
                        && x * x + y * y <= r * r + EPS;

        // Прямоугольник в IV четверти.
        boolean rectangle =
                x >= -EPS
                        && x <= r + EPS
                        && y >= -r - EPS
                        && y <= EPS;

        return triangle || quarterCircle || rectangle;
    }

    private static boolean contains(double[] values, double value) {
        for (double candidate : values) {
            if (Math.abs(candidate - value) <= EPS) {
                return true;
            }
        }
        return false;
    }
}