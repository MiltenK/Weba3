<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"
         import="java.util.List,java.util.Collections,ru.itmo.web.PointResult" %>
<%
    List<PointResult> history =
            (List<PointResult>) request.getAttribute("history");

    if (history == null) {
        history = Collections.emptyList();
    }

    Double selectedX =
            request.getAttribute("selectedX") instanceof Double
                    ? (Double) request.getAttribute("selectedX")
                    : null;

    Double selectedR =
            request.getAttribute("selectedR") instanceof Double
                    ? (Double) request.getAttribute("selectedR")
                    : null;

    String formError = (String) request.getAttribute("formError");
    String contextPath = request.getContextPath();

    boolean historyCleared =
            Boolean.TRUE.equals(request.getAttribute("historyCleared"));

    double displayR = selectedR == null ? 3.0 : selectedR;
    String radiusValue = selectedR == null ? "" : String.valueOf(selectedR);

    int[] xOptions = {-3, -2, -1, 0, 1, 2, 3, 4, 5};
    double[] rOptions = {1, 1.5, 2, 2.5, 3};
%>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Проверка попадания точки</title>
    <link rel="stylesheet" href="<%= contextPath %>/css/style3.css">
</head>
<body>

<header class="page-header">
    <div class="header-name">Куприянов Дмитрий Алексеевич</div>
    <div>Группа: P3218</div>
    <div>Вариант: 4721</div>
</header>

<main class="page-content">
    <% if (formError != null) { %>
        <div class="server-error" role="alert"><%= formError %></div>
    <% } %>

    <% if (historyCleared) { %>
        <div class="status ok">История очищена.</div>
    <% } %>

    <div class="top-grid">
        <section class="panel">
            <h1>График</h1>

            <canvas id="plot"
                    width="500"
                    height="500"
                    data-r="<%= displayR %>"
                    aria-label="График области. Нажмите, чтобы проверить точку.">
                Ваш браузер не поддерживает canvas.
            </canvas>

            <p class="hint">
                Область состоит из треугольника во II четверти,
                четверти круга в III четверти и прямоугольника в IV четверти.
                Для проверки кликом сначала выберите R.
                Клик за пределами координатной сетки будет сохранён как
                невалидная точка.
            </p>

            <div id="status" class="status hidden" aria-live="polite"></div>
        </section>

        <section class="panel">
            <h1>Форма</h1>

            <form id="pointForm"
                  action="<%= contextPath %>/controller"
                  method="post"
                  novalidate>

                <input type="hidden" name="source" value="form">
                <input type="hidden"
                       id="radiusValue"
                       name="r"
                       value="<%= radiusValue %>">

                <div class="field">
                    <div class="field-label">X — выберите одно значение:</div>

                    <div id="xGroup" class="x-group" role="group"
                         aria-label="Выбор координаты X">
                        <%
                            for (int xValue : xOptions) {
                                boolean checked = selectedX != null
                                        && Math.abs(selectedX - xValue) < 0.0000001;
                        %>
                            <label class="check-option">
                                <input type="checkbox"
                                       name="x"
                                       value="<%= xValue %>"
                                       <%= checked ? "checked" : "" %>>
                                <span><%= xValue %></span>
                            </label>
                        <%
                            }
                        %>
                    </div>

                    <div id="xError" class="field-error"
                         aria-live="polite"></div>
                </div>

                <div class="field">
                    <label class="field-label" for="yInput">
                        Y — число в диапазоне [-5; 3]:
                    </label>
                    <input id="yInput"
                           name="y"
                           type="text"
                           inputmode="decimal"
                           autocomplete="off"
                           placeholder="Например: -1,5 или -1.5">
                    <div id="yError" class="field-error"
                         aria-live="polite"></div>
                </div>

                <div class="field">
                    <div class="field-label">R — выберите радиус:</div>

                    <div id="radiusGroup" class="radius-group">
                        <%
                            for (double rOption : rOptions) {
                                boolean selected = selectedR != null
                                        && Math.abs(selectedR - rOption) < 0.0000001;

                                String radiusText =
                                        rOption == Math.rint(rOption)
                                                ? Integer.toString((int) rOption)
                                                : Double.toString(rOption);
                        %>
                            <button type="button"
                                    class="radius-button <%= selected ? "active" : "" %>"
                                    data-r="<%= radiusText %>"
                                    aria-pressed="<%= selected %>">
                                <%= radiusText %>
                            </button>
                        <%
                            }
                        %>
                    </div>

                    <div id="rError" class="field-error"
                         aria-live="polite"></div>
                </div>

                <div class="form-buttons">
                    <button id="submitBtn" type="submit" disabled>
                        Проверить
                    </button>
                </div>
            </form>
        </section>
    </div>

    <section class="panel history-panel">
        <div class="history-heading">
            <h2>Результаты из HTTP-сессии</h2>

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