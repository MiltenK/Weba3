package ru.itmo.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class AreaCheckServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String INDEX_PATH = "/WEB-INF/views/index.jsp";
    private static final String RESULT_PATH = "/WEB-INF/views/result.jsp";
    private static final int MAX_NUMBER_LENGTH = 64;
    private static final int MAX_FORM_X_SELECTIONS = 9;

    private static final Pattern NUMBER_PATTERN =
            Pattern.compile("-?\\d+(?:[.,]\\d+)?");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/controller");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        SessionHistory history = SessionHistory.getOrCreate(request.getSession(true));
        String action = request.getParameter("action");

        if ("clear".equals(action)) {
            history.clear();
            forwardResult(request, response, history, Collections.emptyList());
            return;
        }

        if ("rollback".equals(action)) {
            request.setAttribute(
                    "rollbackMessage",
                    history.rollbackToPreviousSnapshot()
                            ? "Выполнен откат к предыдущему snapshot."
                            : "Предыдущий snapshot отсутствует."
            );
            forwardResult(request, response, history, Collections.emptyList());
            return;
        }

        try {
            List<PointResult> candidates = parsePoints(request);
            List<PointResult> addedPoints = history.addAll(candidates);
            forwardResult(request, response, history, addedPoints);
        } catch (IllegalArgumentException exception) {
            request.setAttribute("validationError", exception.getMessage());
            request.setAttribute("submittedX", request.getParameterValues("x"));
            request.setAttribute("submittedY", request.getParameter("y"));
            request.setAttribute("submittedR", getRadiusParameter(request));
            prepareHistoryAttributes(request, history);
            request.getRequestDispatcher(INDEX_PATH).forward(request, response);
        }
    }

    static double parseNumber(String rawValue) {
        if (rawValue == null) {
            throw new IllegalArgumentException("Введите числовое значение.");
        }

        String value = rawValue.trim();
        if (value.isEmpty()
                || value.length() > MAX_NUMBER_LENGTH
                || !NUMBER_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Введите корректное числовое значение.");
        }

        double parsedValue;
        try {
            parsedValue = Double.parseDouble(value.replace(',', '.'));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Введите корректное числовое значение.");
        }

        if (!Double.isFinite(parsedValue)) {
            throw new IllegalArgumentException("Числовое значение должно быть конечным.");
        }

        return parsedValue;
    }

    private List<PointResult> parsePoints(HttpServletRequest request) {
        String[] rawXValues = request.getParameterValues("x");
        if (rawXValues == null) {
            String singleXValue = request.getParameter("x");
            if (singleXValue != null) {
                rawXValues = new String[]{singleXValue};
            }
        }

        if (rawXValues == null || rawXValues.length == 0) {
            throw new IllegalArgumentException("Выберите хотя бы одно значение X.");
        }

        boolean graphPoint = "graph".equalsIgnoreCase(request.getParameter("source"));
        if (graphPoint && rawXValues.length != 1) {
            throw new IllegalArgumentException(
                    "Для точки на графике укажите одно значение X."
            );
        }

        if (!graphPoint && rawXValues.length > MAX_FORM_X_SELECTIONS) {
            throw new IllegalArgumentException("Выбрано слишком много значений X.");
        }

        double y = parseNumber(request.getParameter("y"));
        double r = parseNumber(getRadiusParameter(request));

        List<PointResult> candidates = new ArrayList<>(rawXValues.length);
        Set<Long> seenXValues = new HashSet<>();

        for (String rawXValue : rawXValues) {
            double x = parseNumber(rawXValue);
            double normalizedX = x == 0.0 ? 0.0 : x;
            long xKey = Double.doubleToLongBits(normalizedX);

            if (!seenXValues.add(xKey)) {
                throw new IllegalArgumentException("Значения X не должны повторяться.");
            }

            boolean valid = graphPoint
                    ? AreaChecker.isValidGraphPoint(x, y, r)
                    : AreaChecker.isValidFormPoint(x, y, r);

            if (!valid) {
                throw new IllegalArgumentException(
                        "Недопустимое значение X, Y или радиуса."
                );
            }

            candidates.add(new PointResult(
                    0,
                    x,
                    y,
                    r,
                    AreaChecker.isHit(x, y, r)
            ));
        }

        return candidates;
    }

    private String getRadiusParameter(HttpServletRequest request) {
        String radius = request.getParameter("r");
        if (radius == null || radius.trim().isEmpty()) {
            radius = request.getParameter("radius");
        }
        return radius;
    }

    private void forwardResult(
            HttpServletRequest request,
            HttpServletResponse response,
            SessionHistory history,
            List<PointResult> results
    ) throws ServletException, IOException {
        request.setAttribute("results", results);
        prepareHistoryAttributes(request, history);
        request.getRequestDispatcher(RESULT_PATH).forward(request, response);
    }

    private void prepareHistoryAttributes(
            HttpServletRequest request,
            SessionHistory history
    ) {
        request.setAttribute("history", history);
        request.setAttribute("points", history.getPoints());
        request.setAttribute("currentPoints", history.getPoints());
        request.setAttribute("snapshots", history.getSnapshots());
        request.setAttribute("walEntries", history.getWalEntries());
        request.setAttribute("wal", history.getWalEntries());
        request.setAttribute("rollbackAvailable", history.isRollbackAvailable());
        request.setAttribute(
                "searchComparison",
                history.compareSearchStrategies(AreaChecker.X_MIN, AreaChecker.X_MAX)
        );
        request.setAttribute(
                "previousSnapshotSearch",
                history.searchPreviousSnapshots(AreaChecker.X_MIN, AreaChecker.X_MAX)
        );
    }
}