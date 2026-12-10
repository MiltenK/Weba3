<c:choose>
    <c:when test="${submittedR eq '1'
                    or submittedR eq '1.5'
                    or submittedR eq '1,5'
                    or submittedR eq '2'
                    or submittedR eq '2.5'
                    or submittedR eq '2,5'
                    or submittedR eq '3'}">
        <c:set var="selectedRadius" value="${submittedR}"/>
    </c:when>
    <c:otherwise>
        <c:set var="selectedRadius" value="3"/>
    </c:otherwise>
</c:choose>

<c:set var="radiusOneSelected" value="${selectedRadius eq '1'}"/>
<c:set var="radiusOneHalfSelected"
       value="${selectedRadius eq '1.5' or selectedRadius eq '1,5'}"/>
<c:set var="radiusTwoSelected" value="${selectedRadius eq '2'}"/>
<c:set var="radiusTwoHalfSelected"
       value="${selectedRadius eq '2.5' or selectedRadius eq '2,5'}"/>
<c:set var="radiusThreeSelected" value="${selectedRadius eq '3'}"/>

<main class="page-content">
    <section class="panel page-intro">
        <h2>Проверка точки</h2>
        <p>
            Выберите X, задайте Y и радиус R. Проверка выполняется отдельной
            кнопкой, а результат сохраняется в истории текущей сессии.
        </p>
    </section>

    <c:if test="${not empty validationError}">
        <div class="validation-error" role="alert">
            <c:out value="${validationError}"/>
        </div>
    </c:if>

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

    <section class="panel form-panel">
        <h2>Параметры точки</h2>

        <form id="pointForm"
              action="${pageContext.request.contextPath}/area-check"
              method="post"
              novalidate>
            <input type="hidden" name="action" value="checkPoints">
            <input type="hidden" name="source" value="form">
            <input type="hidden"
                   name="theme"
                   value="<c:out value='${param.theme}'/>">

            <fieldset>
                <legend>X — можно выбрать несколько значений</legend>

                <div class="x-options">
                    <c:forTokens var="xValue"
                                 items="-3,-2,-1,0,1,2,3,4,5"
                                 delims=",">
                        <c:set var="xSelected" value="false"/>

                        <c:forEach items="${submittedX}" var="submittedValue">
                            <c:if test="${submittedValue eq xValue}">
                                <c:set var="xSelected" value="true"/>
                            </c:if>
                        </c:forEach>

                        <label>
                            <input type="checkbox"
                                   name="x"
                                   value="${xValue}"
                                   <c:if test="${xSelected}">checked="checked"</c:if>>
                            <c:out value="${xValue}"/>
                        </label>
                    </c:forTokens>
                </div>

                <div id="xError" class="validation-error" role="alert"></div>
            </fieldset>

            <div class="form-group">
                <label for="yInput">Y</label>
                <input id="yInput"
                       name="y"
                       type="text"
                       inputmode="decimal"
                       autocomplete="off"
                       maxlength="64"
                       pattern="-?\d+(?:[.,]\d+)?"
                       aria-describedby="yHint yError"
                       value="<c:out value='${submittedY}'/>">
                <small id="yHint">Допустимый диапазон: от -5 до 3.</small>
                <div id="yError" class="validation-error" role="alert"></div>
            </div>

            <fieldset>
                <legend>Радиус R</legend>

                <input id="radiusValue"
                       name="r"
                       type="hidden"
                       value="<c:out value='${selectedRadius}'/>">

                <div class="radius-options">
                    <button type="button"
                            class="${radiusOneSelected
                                    ? 'radius-button active'
                                    : 'radius-button'}"
                            data-r="1"
                            aria-pressed="${radiusOneSelected}">1</button>

                    <button type="button"
                            class="${radiusOneHalfSelected
                                    ? 'radius-button active'
                                    : 'radius-button'}"
                            data-r="1.5"
                            aria-pressed="${radiusOneHalfSelected}">1.5</button>

                    <button type="button"
                            class="${radiusTwoSelected
                                    ? 'radius-button active'
                                    : 'radius-button'}"
                            data-r="2"
                            aria-pressed="${radiusTwoSelected}">2</button>

                    <button type="button"
                            class="${radiusTwoHalfSelected
                                    ? 'radius-button active'
                                    : 'radius-button'}"
                            data-r="2.5"
                            aria-pressed="${radiusTwoHalfSelected}">2.5</button>

                    <button type="button"
                            class="${radiusThreeSelected
                                    ? 'radius-button active'
                                    : 'radius-button'}"
                            data-r="3"
                            aria-pressed="${radiusThreeSelected}">3</button>
                </div>

                <div id="rError" class="validation-error" role="alert"></div>
            </fieldset>

            <div class="form-actions">
                <button id="submitBtn" type="submit">
                    Проверить и сохранить точки
                </button>
            </div>
        </form>
    </section>

    <section class="panel graph-panel">
        <h2>График</h2>
        <p>
            Область на графике меняет размер при выборе R.
            Нажмите на график, чтобы проверить точку.
        </p>

        <div class="graph-container">
            <canvas id="plot"
                    width="500"
                    height="500"
                    data-r="<c:out value='${selectedRadius}'/>"
                    role="img"
                    aria-label="График области попадания точки">
                Ваш браузер не поддерживает элемент canvas.
            </canvas>
        </div>

        <div id="status" class="hidden" role="status" aria-live="polite"></div>

        <form id="graphForm"
              action="${pageContext.request.contextPath}/area-check"
              method="post"
              hidden>
            <input type="hidden" name="action" value="checkPoints">
            <input type="hidden" name="source" value="graph">
            <input type="hidden"
                   name="theme"
                   value="<c:out value='${param.theme}'/>">
            <input type="hidden" id="graphX" name="x">
            <input type="hidden" id="graphY" name="y">
            <input type="hidden"
                   id="graphR"
                   name="r"
                   value="<c:out value='${selectedRadius}'/>">
        </form>
    </section>

    <%@ include file="fragments/history.jspf" %>
</main>