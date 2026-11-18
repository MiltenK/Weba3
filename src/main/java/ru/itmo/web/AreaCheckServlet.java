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

//        String source = request.getParameter("source");

//        if (!"form".equals(source) && !"graph".equals(source)) {
//            showFormWithError(request, response,
//                    "Не удалось определить источник запроса.", null, null);
//            return;
//        }
        String[] xValues = request.getParameterValues("x");

        if (xValues == null || xValues.length != 1) {
            showFormWithError(request, response,
                    "Для проверки нужно задать одну координату X.", null, null);
            return;
        }

        Double x = parseNumber(xValues[0]);
        Double y = parseNumber(request.getParameter("y"));
        Double r = parseNumber(request.getParameter("r"));

        if (x == null || y == null || r == null) {
            showFormWithError(request, response,
                    "X, Y и R должны быть конечными числами.", x, r);
            return;
        }

        boolean valid = AreaChecker.isValid(x, y, r);

//        if ("form".equals(source)) {
//            valid = AreaChecker.isValid(x, y, r)
//                    && AreaChecker.isFormXAllowed(x);
//        } else {
//            valid = AreaChecker.isValidGraphClick(x, y, r);
//        }

        boolean hit = AreaChecker.isHit(x, y, r);
        PointResult result = new PointResult(x, y, r, valid, hit);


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
        request.setAttribute(
                "history",
                SessionHistory.snapshot(request.getSession())
        );

        if (x != null && AreaChecker.isFormXAllowed(x)) {
            request.setAttribute("selectedX", x);
        }

        if (r != null && AreaChecker.isRadiusAllowed(r)) {
            request.setAttribute("selectedR", r);
        }

        response.setContentType("text/html;charset=UTF-8");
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
}