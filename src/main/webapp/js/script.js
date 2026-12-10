(() => {
  "use strict";

  const canvas = document.getElementById("plot");
  const ctx = canvas ? canvas.getContext("2d") : null;

  const pointForm = document.getElementById("pointForm");
  const graphForm = document.getElementById("graphForm");

  const xInputs = Array.from(
    document.querySelectorAll('input[type="checkbox"][name="x"]')
  );

  const yInput = document.getElementById("yInput");
  const radiusInput = document.getElementById("radiusValue");
  const graphRadiusInput = document.getElementById("graphR");

  const radiusButtons = Array.from(
    document.querySelectorAll(".radius-button")
  );

  const submitBtn = document.getElementById("submitBtn");
  const xError = document.getElementById("xError");
  const yError = document.getElementById("yError");
  const rError = document.getElementById("rError");
  const statusEl = document.getElementById("status");

  const ALLOWED_R = [1, 1.5, 2, 2.5, 3];
  const ALLOWED_X = [-3, -2, -1, 0, 1, 2, 3, 4, 5];

  const X_MIN = -3;
  const X_MAX = 5;
  const Y_MIN = -5;
  const Y_MAX = 3;

  const MAX_PLOT_RADIUS = 3;
  const CANVAS_PAD = 54;
  const EPSILON = 1e-9;
  const MAX_NUMBER_LENGTH = 64;
  const MAX_FORM_X_SELECTIONS = 9;

  const NUMBER_PATTERN = /^-?\d+(?:[.,]\d+)?$/;
  const NUMERIC_FIELD_NAMES = new Set(["x", "y", "r", "radius"]);
  const NUMERIC_FIELD_IDS = new Set([
    "x",
    "y",
    "r",
    "radius",
    "xinput",
    "yinput",
    "rinput",
    "radiusinput",
    "radiusvalue"
  ]);

  let statusTimer = null;

  function isIntegerField(input) {
    return input.name.toLowerCase() === "pointid"
      || input.dataset.integer === "true";
  }

  function isNumericField(element) {
    if (!(element instanceof HTMLInputElement)) {
      return false;
    }

    const type = element.type.toLowerCase();
    if (type !== "text" && type !== "number") {
      return false;
    }

    return element.hasAttribute("data-numeric")
      || element.classList.contains("numeric-input")
      || NUMERIC_FIELD_NAMES.has(element.name.toLowerCase())
      || NUMERIC_FIELD_IDS.has(element.id.toLowerCase());
  }

  function sanitizeNumericValue(rawValue, input) {
    const value = String(rawValue ?? "");

    if (value.length > MAX_NUMBER_LENGTH) {
      return value.slice(0, MAX_NUMBER_LENGTH);
    }

    let result = "";
    let separatorFound = false;
    const integerField = isIntegerField(input);
    const isNumberInput = input.type.toLowerCase() === "number";

    for (const character of value) {
      if (character >= "0" && character <= "9") {
        result += character;
      } else if (
        !integerField
        && character === "-"
        && result.length === 0
      ) {
        result += character;
      } else if (
        !integerField
        && (character === "." || character === ",")
        && !separatorFound
        && (!isNumberInput || character !== ",")
      ) {
        result += isNumberInput ? "." : character;
        separatorFound = true;
      }
    }

    return result;
  }

  function getSelection(input) {
    try {
      const start = input.selectionStart;
      const end = input.selectionEnd;

      if (typeof start === "number" && typeof end === "number") {
        return { start, end };
      }
    } catch (ignored) {
      return null;
    }

    return null;
  }

  function getInsertedText(event) {
    if (typeof event.data === "string") {
      return event.data;
    }

    const transfer = event.dataTransfer || event.clipboardData;
    if (transfer && typeof transfer.getData === "function") {
      const text = transfer.getData("text/plain");
      if (text !== "") {
        return text;
      }
    }

    return null;
  }

  function handleNumericBeforeInput(event) {
    const input = event.target;

    if (
      !isNumericField(input)
      || !event.inputType
      || !event.inputType.startsWith("insert")
    ) {
      return;
    }

    const insertedText = getInsertedText(event);
    if (insertedText === null) {
      return;
    }

    const selection = getSelection(input);

    if (selection === null) {
      if (sanitizeNumericValue(insertedText, input) !== insertedText) {
        event.preventDefault();
      }
      return;
    }

    const candidate = input.value.slice(0, selection.start)
      + insertedText
      + input.value.slice(selection.end);

    if (sanitizeNumericValue(candidate, input) !== candidate) {
      event.preventDefault();
    }
  }

  function handleNumericInput(event) {
    const input = event.target;

    if (!isNumericField(input)) {
      return;
    }

    const currentValue = input.value;
    const sanitizedValue = sanitizeNumericValue(currentValue, input);

    if (sanitizedValue === currentValue) {
      return;
    }

    const selection = getSelection(input);
    let newStart = null;
    let newEnd = null;

    if (selection !== null) {
      newStart = sanitizeNumericValue(
        currentValue.slice(0, selection.start),
        input
      ).length;

      newEnd = sanitizeNumericValue(
        currentValue.slice(0, selection.end),
        input
      ).length;
    }

    input.value = sanitizedValue;

    if (selection !== null) {
      try {
        input.setSelectionRange(newStart, newEnd);
      } catch (ignored) {
        return;
      }
    }
  }

  function parseStrictNumber(rawValue) {
    const value = String(rawValue ?? "").trim();

    if (
      value.length === 0
      || value.length > MAX_NUMBER_LENGTH
      || !NUMBER_PATTERN.test(value)
    ) {
      return null;
    }

    const number = Number(value.replace(",", "."));
    return Number.isFinite(number) ? number : null;
  }

  function normalizeCompleteNumber(rawValue, input) {
    let value = sanitizeNumericValue(
      String(rawValue ?? "").trim(),
      input
    );

    if (value === "" || value === "-") {
      return "";
    }

    if (isIntegerField(input)) {
      return value;
    }

    const negative = value.startsWith("-");
    let unsignedValue = negative ? value.slice(1) : value;

    if (!/\d/.test(unsignedValue)) {
      return "";
    }

    if (unsignedValue.startsWith(".") || unsignedValue.startsWith(",")) {
      unsignedValue = "0" + unsignedValue;
    }

    if (unsignedValue.endsWith(".") || unsignedValue.endsWith(",")) {
      unsignedValue = unsignedValue.slice(0, -1);
    }

    value = negative ? "-" + unsignedValue : unsignedValue;
    return value;
  }

  function normalizeFormFields(form) {
    form.querySelectorAll("input").forEach(input => {
      if (isNumericField(input)) {
        input.value = normalizeCompleteNumber(input.value, input);
      }
    });
  }

  function handleNumericBlur(event) {
    const input = event.target;

    if (!isNumericField(input)) {
      return;
    }

    input.value = normalizeCompleteNumber(input.value, input);

    if (pointForm && pointForm.contains(input)) {
      validateForm(false);
    }
  }

  function isAllowedRadius(value) {
    return ALLOWED_R.some(radius => Math.abs(radius - value) <= EPSILON);
  }

  function isAllowedFormX(value) {
    return ALLOWED_X.some(x => Math.abs(x - value) <= EPSILON);
  }

  function isWithinRadius(value, radius) {
    return value >= -radius - EPSILON
      && value <= radius + EPSILON;
  }

  function isValidGraphPoint(x, y, radius) {
    return Number.isFinite(x)
      && Number.isFinite(y)
      && Number.isFinite(radius)
      && x >= X_MIN - EPSILON
      && x <= X_MAX + EPSILON
      && y >= Y_MIN - EPSILON
      && y <= Y_MAX + EPSILON
      && isAllowedRadius(radius)
      && isWithinRadius(x, radius)
      && isWithinRadius(y, radius);
  }

  function getChosenRadius() {
    if (radiusInput) {
      if (!radiusInput.value.trim()) {
        return null;
      }

      const value = parseStrictNumber(radiusInput.value);
      return value !== null && isAllowedRadius(value) ? value : null;
    }

    if (canvas) {
      const value = parseStrictNumber(canvas.dataset.r);
      return value !== null && isAllowedRadius(value) ? value : null;
    }

    return null;
  }

  function getDisplayRadius() {
    const chosen = getChosenRadius();

    if (chosen !== null) {
      return chosen;
    }

    if (canvas) {
      const fallback = parseStrictNumber(canvas.dataset.r);
      if (fallback !== null && isAllowedRadius(fallback)) {
        return fallback;
      }
    }

    return 3;
  }

  function showStatus(message, type = "warn") {
    if (!statusEl) {
      return;
    }

    statusEl.classList.remove("hidden", "ok", "warn", "err");
    statusEl.classList.add(type);
    statusEl.textContent = message;

    if (statusTimer) {
      clearTimeout(statusTimer);
    }

    statusTimer = setTimeout(() => {
      statusEl.classList.add("hidden");
      statusEl.textContent = "";
    }, 4000);
  }

  function setError(element, message) {
    if (!element) {
      return;
    }

    const text = String(message ?? "").trim();
    element.textContent = text;
    element.hidden = text.length === 0;
  }

  function validateForm(showErrors) {
    if (!pointForm) {
      return true;
    }

    let valid = true;
    const selectedX = xInputs.filter(
      input => input.checked && !input.disabled
    );
    const radius = getChosenRadius();

    let xMessage = "";

    if (selectedX.length === 0) {
      xMessage = "Выберите хотя бы одно значение X.";
    } else if (selectedX.length > MAX_FORM_X_SELECTIONS) {
      xMessage = "Выбрано слишком много значений X.";
    } else {
      const seenXValues = new Set();

      for (const input of selectedX) {
        const x = parseStrictNumber(input.value);

        if (x === null || !isAllowedFormX(x)) {
          xMessage = "Выберите допустимые значения X.";
          break;
        }

        const normalizedX = x === 0 ? 0 : x;

        if (seenXValues.has(normalizedX)) {
          xMessage = "Значения X не должны повторяться.";
          break;
        }

        seenXValues.add(normalizedX);

        if (radius !== null && !isWithinRadius(x, radius)) {
          xMessage =
            "Все выбранные значения X должны находиться в диапазоне [-R; R].";
          break;
        }
      }
    }

    if (xMessage) {
      valid = false;
    }

    setError(xError, showErrors ? xMessage : "");

    const y = yInput ? parseStrictNumber(yInput.value) : null;
    let yMessage = "";

    if (y === null) {
      yMessage = "Введите корректное числовое значение Y.";
    } else if (y < Y_MIN - EPSILON || y > Y_MAX + EPSILON) {
      yMessage = "Y должен быть в диапазоне [-5; 3].";
    } else if (radius !== null && !isWithinRadius(y, radius)) {
      yMessage = "Y должен находиться в диапазоне [-R; R].";
    }

    if (yMessage) {
      valid = false;
    }

    setError(yError, showErrors ? yMessage : "");

    if (radius === null) {
      valid = false;
      setError(
        rError,
        showErrors ? "Выберите допустимое значение R." : ""
      );
    } else {
      setError(rError, "");
    }

    if (submitBtn) {
      submitBtn.disabled = !valid;
    }

    return valid;
  }

  function getPlotMetrics() {
    const width = canvas.width;
    const height = canvas.height;
    const cx = width / 2;
    const cy = height / 2;
    const plotRadius = Math.min(width, height) / 2 - CANVAS_PAD;

    // Масштаб не меняется при выборе R: поэтому область меняет размер.
    const unit = plotRadius / MAX_PLOT_RADIUS;

    return {
      width,
      height,
      cx,
      cy,
      plotRadius,
      unit,
      toX: x => cx + x * unit,
      toY: y => cy - y * unit
    };
  }

  function drawPlot(radius) {
    if (!canvas || !ctx) {
      return;
    }

    const metrics = getPlotMetrics();
    const {
      width,
      height,
      cx,
      cy,
      plotRadius,
      unit,
      toX,
      toY
    } = metrics;

    const areaRadius = radius * unit;

    ctx.clearRect(0, 0, width, height);
    ctx.fillStyle = "#f1f1f1";
    ctx.fillRect(0, 0, width, height);

    ctx.fillStyle = "rgba(35, 132, 245, 0.38)";
    ctx.strokeStyle = "#1269c7";
    ctx.lineWidth = 2;

    // Треугольник: x <= 0, y >= 0, y <= x + R.
    ctx.beginPath();
    ctx.moveTo(toX(-radius), toY(0));
    ctx.lineTo(toX(0), toY(0));
    ctx.lineTo(toX(0), toY(radius));
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // Четверть круга: x >= 0, y <= 0.
    ctx.beginPath();
    ctx.moveTo(cx, cy);
    ctx.lineTo(toX(radius), toY(0));
    ctx.arc(
      cx,
      cy,
      areaRadius,
      0,
      Math.PI / 2,
      false
    );
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // Прямоугольник: -R <= x <= 0, -R <= y <= 0.
    ctx.beginPath();
    ctx.moveTo(toX(0), toY(0));
    ctx.lineTo(toX(-radius), toY(0));
    ctx.lineTo(toX(-radius), toY(-radius));
    ctx.lineTo(toX(0), toY(-radius));
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    drawAxes(metrics, radius);
    drawHistoryPoints(metrics);
  }

  function drawAxes(metrics, radius) {
    const {
      width,
      height,
      cx,
      cy,
      plotRadius,
      toX,
      toY
    } = metrics;

    const left = cx - plotRadius;
    const right = cx + plotRadius;
    const top = cy - plotRadius;
    const bottom = cy + plotRadius;

    ctx.strokeStyle = "#111";
    ctx.fillStyle = "#111";
    ctx.lineWidth = 2;

    // Ось X.
    ctx.beginPath();
    ctx.moveTo(left, cy);
    ctx.lineTo(right + 11, cy);
    ctx.stroke();

    ctx.beginPath();
    ctx.moveTo(right + 11, cy);
    ctx.lineTo(right + 2, cy - 5);
    ctx.lineTo(right + 2, cy + 5);
    ctx.closePath();
    ctx.fill();

    // Ось Y.
    ctx.beginPath();
    ctx.moveTo(cx, bottom);
    ctx.lineTo(cx, top - 11);
    ctx.stroke();

    ctx.beginPath();
    ctx.moveTo(cx, top - 11);
    ctx.lineTo(cx - 5, top - 2);
    ctx.lineTo(cx + 5, top - 2);
    ctx.closePath();
    ctx.fill();

    ctx.font = "14px Arial";
    ctx.textAlign = "left";
    ctx.fillText("x", right + 14, cy - 9);
    ctx.fillText("y", cx + 9, top - 11);

    const tickLength = 6;
    const ticks = [
      [-radius, "-R"],
      [-radius / 2, "-R/2"],
      [radius / 2, "R/2"],
      [radius, "R"]
    ];

    ctx.font = "12px Arial";
    ctx.textAlign = "center";

    for (const [value, label] of ticks) {
      const px = toX(value);

      ctx.beginPath();
      ctx.moveTo(px, cy - tickLength);
      ctx.lineTo(px, cy + tickLength);
      ctx.stroke();

      ctx.fillText(label, px, cy + 21);
    }

    ctx.textAlign = "left";

    for (const [value, label] of ticks) {
      const py = toY(value);

      ctx.beginPath();
      ctx.moveTo(cx - tickLength, py);
      ctx.lineTo(cx + tickLength, py);
      ctx.stroke();

      ctx.fillText(label, cx + 10, py + 4);
    }

    ctx.fillText("0", cx + 7, cy + 16);
  }

  function drawHistoryPoints(metrics) {
    const historyBody = document.getElementById("historyBody");

    if (!historyBody) {
      return;
    }

    const rows = Array.from(
      historyBody.querySelectorAll("tr[data-x][data-y]")
    );

    // Точки идут по ID от старых к новым — новые рисуются поверх.
    for (let index = 0; index < rows.length; index++) {
      const row = rows[index];
      const x = Number(row.dataset.x);
      const y = Number(row.dataset.y);

      if (!Number.isFinite(x) || !Number.isFinite(y)) {
        continue;
      }

      const px = metrics.toX(x);
      const py = metrics.toY(y);

      if (px < 0 || px > metrics.width || py < 0 || py > metrics.height) {
        continue;
      }

      const valid = row.dataset.valid === "true";
      const hit = row.dataset.hit === "true";

      ctx.beginPath();

      if (!valid) {
        ctx.fillStyle = "#1f56cf";
      } else if (hit) {
        ctx.fillStyle = "#168323";
      } else {
        ctx.fillStyle = "#c62828";
      }

      ctx.strokeStyle = "#fff";
      ctx.lineWidth = 1.5;
      ctx.arc(
        px,
        py,
        index === rows.length - 1 ? 6 : 4.5,
        0,
        Math.PI * 2
      );
      ctx.fill();
      ctx.stroke();
    }
  }

  document.addEventListener("beforeinput", handleNumericBeforeInput, true);
  document.addEventListener("input", handleNumericInput, true);
  document.addEventListener("blur", handleNumericBlur, true);

  if (pointForm) {
    xInputs.forEach(input => {
      input.addEventListener("change", () => {
        validateForm(true);
      });
    });

    if (yInput) {
      yInput.addEventListener("input", () => {
        validateForm(true);
      });
    }

    radiusButtons.forEach(button => {
      button.addEventListener("click", event => {
        event.preventDefault();

        const value = button.dataset.r;

        if (radiusInput) {
          radiusInput.value = value;
        }

        if (canvas) {
          canvas.dataset.r = value;
        }

        if (graphRadiusInput) {
          graphRadiusInput.value = value;
        }

        radiusButtons.forEach(other => {
          const selected = other === button;
          other.classList.toggle("active", selected);
          other.setAttribute("aria-pressed", String(selected));
        });

        drawPlot(getDisplayRadius());
        validateForm(true);
      });
    });

    pointForm.addEventListener("submit", event => {
      normalizeFormFields(pointForm);

      if (!validateForm(true)) {
        event.preventDefault();
      }
    });

    validateForm(false);
  }

  if (canvas) {
    drawPlot(getDisplayRadius());

    canvas.addEventListener("click", event => {
      const radius = getChosenRadius();

      if (radius === null) {
        showStatus("Сначала выберите радиус R.", "warn");
        return;
      }

      if (!graphForm) {
        showStatus("Не найдена форма отправки точки.", "err");
        return;
      }

      const graphXInput = document.getElementById("graphX");
      const graphYInput = document.getElementById("graphY");

      if (!graphXInput || !graphYInput || !graphRadiusInput) {
        showStatus("Не найдены поля отправки координат точки.", "err");
        return;
      }

      const rect = canvas.getBoundingClientRect();

      if (rect.width <= 0 || rect.height <= 0) {
        showStatus("Не удалось определить координаты точки.", "err");
        return;
      }

      const px = (event.clientX - rect.left) * canvas.width / rect.width;
      const py = (event.clientY - rect.top) * canvas.height / rect.height;
      const metrics = getPlotMetrics();

      const x = (px - metrics.cx) / metrics.unit;
      const y = (metrics.cy - py) / metrics.unit;

      if (!Number.isFinite(x) || !Number.isFinite(y)) {
        showStatus("Не удалось определить координаты точки.", "err");
        return;
      }

      const roundedX = Math.round(x * 1000) / 1000;
      const roundedY = Math.round(y * 1000) / 1000;

      if (!isValidGraphPoint(roundedX, roundedY, radius)) {
        showStatus(
          "Точка должна находиться в диапазоне [-R; R] по обеим координатам.",
          "warn"
        );
        return;
      }

      graphXInput.value = String(roundedX);
      graphYInput.value = String(roundedY);
      graphRadiusInput.value = String(radius);

      if (typeof graphForm.requestSubmit === "function") {
        graphForm.requestSubmit();
      } else {
        graphForm.submit();
      }
    });
  }
})();