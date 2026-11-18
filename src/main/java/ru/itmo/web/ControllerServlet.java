package ru.itmo.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ControllerServlet extends HttpServlet {

    private static final String FORM_PAGE = "/WEB-INF/views/index.jsp";

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        if (containsPointData(request)) {
            response.sendError(
                    HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    "Для проверки точки используйте POST."
            );
            return;
        }

        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        if ("clear".equals(request.getParameter("action"))) {
            SessionHistory.clear(request.getSession());

            String url = request.getContextPath()
                    + "/controller?cleared=1";

            response.sendRedirect(response.encodeRedirectURL(url));
            return;
        }

        if (containsPointData(request)) {
            request.getRequestDispatcher("/area-check")
                    .forward(request, response);
            return;
        }

        showForm(request, response);
    }

    private boolean containsPointData(HttpServletRequest request) {
        return request.getParameter("source") != null
                || request.getParameter("x") != null
                || request.getParameter("y") != null
                || request.getParameter("r") != null;
    }

    private void showForm(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        request.setAttribute(
                "history",
                SessionHistory.snapshot(request.getSession())
        );

        request.setAttribute(
                "historyCleared",
                "1".equals(request.getParameter("cleared"))
        );

        request.getRequestDispatcher(FORM_PAGE)
                .forward(request, response);
    }
}