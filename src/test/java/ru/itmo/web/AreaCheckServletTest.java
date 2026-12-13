package ru.itmo.web;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AreaCheckServletTest {

    private AreaCheckServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private SessionHistory history;

    @BeforeEach
    void setUp() {
        servlet = new AreaCheckServlet();

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        history = new SessionHistory();

        when(request.getSession(true))
                .thenReturn(session);

        when(request.getSession())
                .thenReturn(session);

        when(session.getAttribute(
                SessionHistory.SESSION_KEY
        )).thenReturn(history.getState());

        when(request.getRequestDispatcher(anyString()))
                .thenReturn(dispatcher);
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/servlet-redirect.csv",
            numLinesToSkip = 1
    )
    void testDoGet(
            String contextPath,
            String expectedRedirect
    ) throws Exception {

        when(request.getContextPath())
                .thenReturn(contextPath);

        servlet.doGet(request, response);

        verify(response)
                .sendRedirect(expectedRedirect);
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/servlet.csv",
            numLinesToSkip = 1
    )
    void testCheckPoint(
            String source, String x,
            String y, String r,
            boolean valid
    ) throws Exception {

        when(request.getParameter("action"))
                .thenReturn("checkPoints");

        when(request.getParameter("source"))
                .thenReturn(source);

        when(request.getParameterValues("x"))
                .thenReturn(new String[]{x});

        when(request.getParameter("y"))
                .thenReturn(y);

        when(request.getParameter("r"))
                .thenReturn(r);

        servlet.doPost(request, response);

        assertEquals(
                valid ? 1 : 0,
                history.getPoints().size()
        );

        if (valid) {
            verify(request).getRequestDispatcher(
                    "/WEB-INF/views/result.jsp"
            );

            verify(request, never()).setAttribute(
                    eq("validationError"), any()
            );
        } else {
            verify(request).getRequestDispatcher(
                    "/WEB-INF/views/index.jsp"
            );

            verify(request).setAttribute(
                    eq("validationError"),
                    anyString()
            );
        }

        verify(dispatcher).forward(request, response);
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/servlet-search.csv",
            numLinesToSkip = 1
    )
    void testSearchWithoutId(
            double x, double y, double r,
            String searchX, String searchY,
            boolean expected
    ) throws Exception {

        history.add(new PointResult(
                new Point(0, x, y),
                r,
                AreaChecker.isHit(x, y, r)
        ));

        when(request.getParameter("action"))
                .thenReturn("searchPoint");

        when(request.getParameter("pointX"))
                .thenReturn(searchX);

        when(request.getParameter("pointY"))
                .thenReturn(searchY);

        servlet.doPost(request, response);

        verify(request).setAttribute(
                "pointSearchPerformed", true
        );

        verify(request).setAttribute(
                "pointSearchFound", expected
        );

        verify(request, never())
                .getParameter("pointId");

        verify(request).getRequestDispatcher(
                "/WEB-INF/views/result.jsp"
        );

        verify(dispatcher).forward(request, response);
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/servlet-actions.csv",
            numLinesToSkip = 1
    )
    void testHistoryActions(
            String action,
            int expectedPoints,
            int expectedSnapshots
    ) throws Exception {

        history.add(new PointResult(
                new Point(0, 0, 0),
                1,
                true
        ));

        when(request.getParameter("action"))
                .thenReturn(action);

        servlet.doPost(request, response);

        assertEquals(
                expectedPoints,
                history.getPoints().size()
        );

        assertEquals(
                expectedSnapshots,
                history.getSnapshotCount()
        );

        verify(request).getRequestDispatcher(
                "/WEB-INF/views/result.jsp"
        );

        verify(dispatcher).forward(request, response);
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/servlet-wal.csv",
            numLinesToSkip = 1
    )
    void testToggleWal(
            String parameter,
            boolean expected
    ) throws Exception {

        when(request.getParameter("action"))
                .thenReturn("toggleWal");

        when(request.getParameter("walEnabled"))
                .thenReturn(parameter);

        servlet.doPost(request, response);

        assertEquals(
                expected,
                history.isWalEnabled()
        );

        verify(dispatcher).forward(request, response);
    }
}