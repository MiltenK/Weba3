<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"
         import="java.util.List,java.util.Collections,ru.itmo.web.PointResult" %>
<%
    PointResult result = (PointResult) request.getAttribute("result");
    String contextPath = request.getContextPath();

    if (result == null) {
        response.sendRedirect(contextPath + "/controller");
        return;
    }

    List<PointResult> history =
            (List<PointResult>) request.getAttribute("history");

    if (history == null) {
        history = Collections.emptyList();
    }

    String bannerClass =
            !result.isValid()
                    ? "invalid-result"
                    : (result.isHit() ? "hit-result" : "miss-result");
%>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Результат проверки точки</title>
    <link rel="stylesheet" href="<%= contextPath %>/css/style3.css">
</head>
<body>

<header class="page-header">
    <div class="header-name">Куприянов Дмитрий Алексеевич</div>
    <div>Группа: P3218</div>
    <div>Вариант: 4721</div>
</header>

<main class="page-content">
    <div class="top-grid">
        <section class="panel">
            <h1>График</h1>

            <canvas id="plot"
                    width="500"
                    height="500"
                    data-r="<%= result.getR() %>"
                    aria-label="График области и результатов проверок.">
                Ваш браузер не поддерживает canvas.
            </canvas>

            <p class="hint">
                На графике показаны результаты проверок из текущей
                HTTP-сессии. Клик по графику отправит новую точку
                с радиусом R=<%= result.getR() %>.
            </p>

            <div id="status" class="status hidden" aria-live="polite"></div>
        </section>

        <section class="panel">
            <h1>Результат проверки</h1>

            <div class="result-banner <%= bannerClass %>">
                <%= result.getOutcome() %>
            </div>

            <div class="table-wrap">
                <table class="summary-table">
                    <thead>
                    <tr>
                        <th>X</th>
                        <th>Y</th>
                        <th>R</th>
                        <th>Результат</th>
                        <th>Дата и время</th>
                    </tr>
                    </thead>
                    <tbody>
                    <tr>
                        <td><%= result.getX() %></td>
                        <td><%= result.getY() %></td>
                        <td><%= result.getR() %></td>
                        <td><%= result.getOutcome() %></td>
                        <td><%= result.getCheckedAt() %></td>
                    </tr>
                    </tbody>
                </table>
            </div>

            <p>
                <a class="link-button" href="<%= contextPath %>/controller">
                    Перейти к новой проверке
                </a>
            </p>
        </section>
    </div>

    <section class="panel history-panel">
        <div class="history-heading">
            <h2>История проверок из HTTP-сессии</h2>

            <form class="clear-history-form"
                  action="<%= contextPath %>/controller"
                  method="post"
                  onsubmit="return confirm('Очистить историю текущей сессии?');">
                <input type="hidden" name="action" value="clear">
                <button type="submit" class="clear-button">
                    Очистить историю
                </button>
            </form>
        </div>

        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>X</th>
                    <th>Y</th>
                    <th>R</th>
                    <th>Результат</th>
                    <th>Дата и время</th>
                </tr>
                </thead>
                <tbody id="historyBody">
                <% if (history.isEmpty()) { %>
                    <tr>
                        <td colspan="5" class="empty-cell">
                            Проверок пока нет.
                        </td>
                    </tr>
                <% } else {
                    for (PointResult item : history) {
                %>
                    <tr class="<%= item.isValid() ? "" : "row-invalid" %>"
                        data-x="<%= item.getX() %>"
                        data-y="<%= item.getY() %>"
                        data-r="<%= item.getR() %>"
                        data-valid="<%= item.isValid() %>"
                        data-hit="<%= item.isHit() %>">
                        <td><%= item.getX() %></td>
                        <td><%= item.getY() %></td>
                        <td><%= item.getR() %></td>
                        <td><%= item.getOutcome() %></td>
                        <td><%= item.getCheckedAt() %></td>
                    </tr>
                <%  }
                   } %>
                </tbody>
            </table>
        </div>
    </section>
</main>

<form id="graphForm"
      class="hidden-form"
      action="<%= contextPath %>/controller"
      method="post">
    <input type="hidden" id="graphX" name="x">
    <input type="hidden" id="graphY" name="y">
    <input type="hidden" id="graphR" name="r">
    <input type="hidden" name="source" value="graph">
</form>

<script src="<%= contextPath %>/js/script.js" defer></script>
</body>
</html>