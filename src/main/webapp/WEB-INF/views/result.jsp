<main class="page-content">
    <c:if test="${not empty operationMessage}">
        <div class="success-message" role="status">
            <c:out value="${operationMessage}"/>
        </div>
    </c:if>

    <c:if test="${not empty rollbackMessage}">
        <div class="success-message" role="status">
            <c:out value="${rollbackMessage}"/>
        </div>
    </c:if>

    <c:if test="${pointSearchPerformed}">
        <section class="panel search-result-panel">
            <h2>Результат поиска Point</h2>

            <p>
                Запрос:
                Point(
                id=<c:out value="${searchedPoint.id}"/>,
                x=<c:out value="${searchedPoint.x}"/>,
                y=<c:out value="${searchedPoint.y}"/>
                )
            </p>

            <c:choose>
                <c:when test="${pointSearchFound}">
                    <p class="success-message">
                        Точка найдена в текущей истории.
                    </p>

                    <p>
                        R: <c:out value="${searchedPointResult.r}"/>.
                        Результат проверки:
                        <c:choose>
                            <c:when test="${searchedPointResult.hit}">
                                <span class="hit">попадание</span>
                            </c:when>
                            <c:otherwise>
                                <span class="miss">промах</span>
                            </c:otherwise>
                        </c:choose>
                    </p>
                </c:when>

                <c:otherwise>
                    <p class="error-message">
                        Такой объект Point не найден. Для совпадения должны
                        совпасть ID, X и Y.
                    </p>
                </c:otherwise>
            </c:choose>

            <c:if test="${not empty pointSearchComparison}">
                <p>
                    Поиск с индексом:
                    <c:out value="${pointSearchComparison.indexedNanos}"/> нс.
                    Поиск полным проходом:
                    <c:out value="${pointSearchComparison.linearNanos}"/> нс.
                </p>

                <p>
                    <c:choose>
                        <c:when test="${pointSearchComparison.sameResults}">
                            Результаты обоих поисков совпадают.
                        </c:when>
                        <c:otherwise>
                            Результаты поиска отличаются.
                        </c:otherwise>
                    </c:choose>
                </p>
            </c:if>
        </section>
    </c:if>

    <section class="panel">
        <h2>Результат проверки</h2>

        <c:choose>
            <c:when test="${not empty results}">
                <p>Проверено точек: <c:out value="${results.size()}"/>.</p>

                <div class="table-wrapper">
                    <table>
                        <thead>
                        <tr>
                            <th scope="col">ID</th>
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
                                <td><c:out value="${point.id}"/></td>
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

            <c:when test="${not pointSearchPerformed}">
                <p>Новых точек нет.</p>
            </c:when>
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