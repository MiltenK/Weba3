package ru.itmo.web;


import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class AreaCheckServlet extends HttpServlet {

    private static final String FORM_PAGE = "/WEB-INF/views/index.jsp";
    private static final String RESULT_PAGE = "/WEB-INF/views/result.jsp";

    private static final double[] X_OPTIONS =
            {-3, -2, -1, 0, 1, 2, 3, 4, 5};

    private static final double[] R_OPTIONS =
            {1, 1.5, 2, 2.5, 3};

    private static final double X_MIN = -3;
    private static final double X_MAX = 5;
    private static final double Y_MIN = -5;
    private static final double Y_MAX = 3;
    private static final double EPSILON = 0.0000001;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {
        response.sendError(
                HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Для проверки точки используйте POST через ControllerServlet."
        );
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String source = request.getParameter("source");
        String[] xValues = request.getParameterValues("x");
        String yRaw = request.getParameter("y");
        String rRaw = request.getParameter("r");

        Double x = xValues != null && xValues.length == 1
                ? parseNumber(xValues[0])
                : null;

        Double y = parseNumber(yRaw);
        Double r = parseNumber(rRaw);

        String error = null;

        if (!"form".equals(source) && !"graph".equals(source)) {
            error = "Не удалось определить источник запроса.";
        } else if (xValues == null || xValues.length != 1) {
            error = "Выберите ровно одно значение X.";
        } else if (x == null) {
            error = "Координата X должна быть числом.";
        } else if ("form".equals(source)
                && !isAllowed(x, X_OPTIONS)) {
            error = "Для X выберите одно из предложенных значений.";
        } else if ("graph".equals(source)
                && (x < X_MIN || x > X_MAX)) {
            error = "Координата X должна быть в диапазоне [-3; 5].";
        } else if (y == null) {
            error = "Введите корректную координату Y.";
        } else if (y < Y_MIN || y > Y_MAX) {
            error = "Координата Y должна быть в диапазоне [-5; 3].";
        } else if (r == null) {
            error = "Выберите радиус R.";
        } else if (!isAllowed(r, R_OPTIONS)) {
            error = "R должен быть одним из значений 1, 1.5, 2, 2.5 или 3.";
        }

        if (error != null) {
            showFormWithError(request, response, error, x, r);
            return;
        }

        PointResult result = new PointResult(
                x,
                y,
                r,
                AreaChecker.contains(x, y, r)
        );

        HttpSession session = request.getSession();
        SessionHistory.add(session, result);

        request.setAttribute("result", result);
        request.setAttribute("history", SessionHistory.snapshot(session));

        request.getRequestDispatcher(RESULT_PAGE)
                .forward(request, response);
    }

    private void showFormWithError(HttpServletRequest request,
                                   HttpServletResponse response,
                                   String error,
                                   Double x,
                                   Double r)
            throws ServletException, IOException {

        request.setAttribute("formError", error);
        request.setAttribute("history",
                SessionHistory.snapshot(request.getSession()));

        if (x != null && isAllowed(x, X_OPTIONS)) {
            request.setAttribute("selectedX", x);
        }

        if (r != null && isAllowed(r, R_OPTIONS)) {
            request.setAttribute("selectedR", r);
        }

        request.getRequestDispatcher(FORM_PAGE)
                .forward(request, response);
    }

    private static Double parseNumber(String raw) {
        if (raw == null) {
            return null;
        }

        String value = raw.trim();
        if (!value.matches("-?\\d+(?:[.,]\\d+)?")) {
            return null;
        }

        try {
            double number = Double.parseDouble(value.replace(',', '.'));
            return Double.isFinite(number) ? number : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static boolean isAllowed(double value, double[] options) {
        for (double option : options) {
            if (Math.abs(value - option) <= EPSILON) {
                return true;
            }
        }
        return false;
    }
}