package ru.itmo.web;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class ControllerServletTest {

    private ControllerServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        servlet = new ControllerServlet();

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getSession())
                .thenReturn(session);

        when(request.getSession(true))
                .thenReturn(session);

        when(request.getRequestDispatcher(anyString()))
                .thenReturn(dispatcher);
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/controller.csv",
            numLinesToSkip = 1
    )
    void testController(
            String method,
            double x, double y, double r,
            int count, boolean walEnabled,
            String expectedPath
    ) throws Exception {

        SessionHistory history = new SessionHistory();

        history.setWalEnabled(walEnabled);

        for (int i = 0; i < count; i++) {
            history.add(new PointResult(
                    new Point(0, x, y),
                    r,
                    AreaChecker.isHit(x, y, r)
            ));
        }

        when(session.getAttribute(
                SessionHistory.SESSION_KEY
        )).thenReturn(history.getState());

        if ("GET".equals(method)) {
            servlet.doGet(request, response);
        } else {
            servlet.doPost(request, response);
        }

        verify(request).setAttribute(
                "points",
                history.getPoints()
        );

        verify(request).setAttribute(
                "currentPoints",
                history.getPoints()
        );

        verify(request).setAttribute(
                "snapshots",
                history.getSnapshots()
        );

        verify(request).setAttribute(
                "walEnabled",
                walEnabled
        );

        verify(request).setAttribute(
                "snapshotCount",
                history.getSnapshotCount()
        );

        verify(request).setAttribute(
                "currentSnapshotId",
                history.getCurrentSnapshotId()
        );

        verify(request).setAttribute(
                "rollbackAvailable",
                history.isRollbackAvailable()
        );

        verify(request)
                .getRequestDispatcher(expectedPath);

        verify(dispatcher)
                .forward(request, response);
    }
}