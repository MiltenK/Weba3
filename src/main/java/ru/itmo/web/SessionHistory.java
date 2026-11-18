package ru.itmo.web;

import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

public final class SessionHistory {

    private static final String ATTRIBUTE_NAME = "pointHistory";

    private SessionHistory() {
    }

    public static List<PointResult> snapshot(HttpSession session) {
        synchronized (session) {
            Object stored = session.getAttribute(ATTRIBUTE_NAME);

            if (!(stored instanceof List<?>)) {
                List<PointResult> emptyHistory = new ArrayList<>();
                session.setAttribute(ATTRIBUTE_NAME, emptyHistory);
                return emptyHistory;
            }

            @SuppressWarnings("unchecked")
            List<PointResult> history = (List<PointResult>) stored;

            return new ArrayList<>(history);
        }
    }

    public static void add(HttpSession session, PointResult result) {
        synchronized (session) {
            Object stored = session.getAttribute(ATTRIBUTE_NAME);

            List<PointResult> history;
            if (stored instanceof List<?>) {
                @SuppressWarnings("unchecked")
                List<PointResult> storedHistory = (List<PointResult>) stored;
                history = storedHistory;
            } else {
                history = new ArrayList<>();
            }

            // Новые результаты выводятся в начале таблицы.
            history.add(0, result);
            session.setAttribute(ATTRIBUTE_NAME, history);
        }
    }

    public static void clear(HttpSession session) {
        synchronized (session) {
            session.removeAttribute(ATTRIBUTE_NAME);
        }
    }
}