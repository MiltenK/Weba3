<main class="page-content">
    <section class="panel">
        <h2>Результат проверки</h2>

        <c:if test="${not empty rollbackMessage}">
            <div class="success-message" role="status">
                <c:out value="${rollbackMessage}"/>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${not empty results}">
                <p>Проверено точек: <c:out value="${results.size()}"/>.</p>

                <div class="table-wrapper">
                    <table>
                        <thead>
                        <tr>
                            <th scope="col">X</th>
                            <th scope="col">Y</th>
                            <th scope="col">R</th>
                            <th scope="col">Результат</th>
                            <th scope="col">Время</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach items="${results}" var="point">
                            <tr data-x="<c:out value='${point.x}'/>"
                                data-y="<c:out value='${point.y}'/>"
                                data-valid="true"
                                data-hit="<c:out value='${point.hit}'/>">
                                <td><c:out value="${point.x}"/></td>
                                <td><c:out value="${point.y}"/></td>
                                <td><c:out value="${point.r}"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${point.hit}">
                                            <span class="hit">Попадание</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="miss">Промах</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td><c:out value="${point.createdAt}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <p>Новых точек нет.</p>
            </c:otherwise>
        </c:choose>

        <p>
            <a class="button"
               href="${pageContext.request.contextPath}/controller?theme=${param.theme}">
                Вернуться к форме
            </a>
        </p>
    </section>

    <%@ include file="fragments/history.jspf" %>
</main>