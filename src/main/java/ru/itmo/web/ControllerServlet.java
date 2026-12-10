package ru.itmo.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public final class ControllerServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String INDEX_PATH = "/WEB-INF/views/index.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SessionHistory history =
                SessionHistory.getOrCreate(request.getSession(true));

        request.setAttribute("history", history);
        request.setAttribute("points", history.getPoints());
        request.setAttribute("currentPoints", history.getPoints());
        request.setAttribute("snapshots", history.getSnapshots());
        request.setAttribute("walEntries", history.getWalEntries());
        request.setAttribute("wal", history.getWalEntries());
        request.setAttribute("walEnabled", history.isWalEnabled());
        request.setAttribute("snapshotCount", history.getSnapshotCount());
        request.setAttribute(
                "currentSnapshotId",
                history.getCurrentSnapshotId()
        );
        request.setAttribute("currentSnapshot", history.getCurrentSnapshot());
        request.setAttribute("rollbackAvailable", history.isRollbackAvailable());

        request.getRequestDispatcher(INDEX_PATH).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}