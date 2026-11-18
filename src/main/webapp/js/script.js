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

  const radiusButtons = Array.from(
    document.querySelectorAll(".radius-button")
  );

  const submitBtn = document.getElementById("submitBtn");
  const xError = document.getElementById("xError");
  const yError = document.getElementById("yError");
  const rError = document.getElementById("rError");
  const statusEl = document.getElementById("status");

  const ALLOWED_R = [1, 1.5, 2, 2.5, 3];
  const X_MIN = -3;
  const X_MAX = 5;
  const Y_MIN = -5;
  const Y_MAX = 3;
  const CANVAS_PAD = 54;

  let statusTimer = null;

  function parseStrictNumber(raw) {
    const value = String(raw ?? "").trim();

    if (!/^-?\d+(?:[.,]\d+)?$/.test(value)) {
      return null;
    }

    const number = Number(value.replace(",", "."));
    return Number.isFinite(number) ? number : null;
  }

  function isAllowedRadius(value) {
    return ALLOWED_R.some(r => Math.abs(r - value) < 0.0000001);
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
    if (element) {
      element.textContent = message;
    }
  }

  function validateForm(showErrors) {
    if (!pointForm) {
      return true;
    }

    let valid = true;

    const selectedX = xInputs.filter(input => input.checked);

    if (selectedX.length !== 1) {
      valid = false;
      setError(
        xError,
        showErrors ? "Выберите ровно одно значение X." : ""
      );
    } else {
      setError(xError, "");
    }

    const y = yInput ? parseStrictNumber(yInput.value) : null;

    if (y === null) {
      valid = false;
      setError(
        yError,
        showErrors
          ? "Введите корректное числовое значение Y."
          : ""
      );
    } else if (y < Y_MIN || y > Y_MAX) {
      valid = false;
      setError(
        yError,
        showErrors ? "Y должен быть в диапазоне [-5; 3]." : ""
      );
    } else {
      setError(yError, "");
    }

    const r = getChosenRadius();

    if (r === null) {
      valid = false;
      setError(rError, showErrors ? "Выберите значение R." : "");
    } else {
      setError(rError, "");
    }

    if (submitBtn) {
      submitBtn.disabled = !valid;
    }

    return valid;
  }

  function getPlotMetrics(radius) {
    const width = canvas.width;
    const height = canvas.height;
    const cx = width / 2;
    const cy = height / 2;
    const plotRadius = Math.min(width, height) / 2 - CANVAS_PAD;
    const unit = plotRadius / radius;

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

    const metrics = getPlotMetrics(radius);
    const { width, height, cx, cy, plotRadius, toX, toY } = metrics;

    ctx.clearRect(0, 0, width, height);
    ctx.fillStyle = "#f1f1f1";
    ctx.fillRect(0, 0, width, height);

    //ctx.fillStyle = "rgba(35, 132, 245, 0.68)";
    ctx.strokeStyle = "#1269c7";
    ctx.lineWidth = 2;

    // Треугольник во II четверти.
    ctx.beginPath();
    ctx.moveTo(toX(-radius), toY(0));
    ctx.lineTo(toX(0), toY(0));
    ctx.lineTo(toX(0), toY(radius / 2));
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // Четверть круга в III четверти.
    ctx.beginPath();
    ctx.moveTo(cx, cy);
    ctx.lineTo(toX(-radius), toY(0));
    ctx.arc(
      cx,
      cy,
      plotRadius,
      Math.PI,
      Math.PI / 2,
      true
    );
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // Прямоугольник в IV четверти.
    ctx.beginPath();
    ctx.moveTo(toX(0), toY(0));
    ctx.lineTo(toX(radius), toY(0));
    ctx.lineTo(toX(radius), toY(-radius));
    ctx.lineTo(toX(0), toY(-radius));
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    drawAxes(metrics, radius);
    drawHistoryPoints(metrics);
  }

  function drawAxes(metrics, radius) {
    const { width, height, cx, cy, plotRadius, toX, toY } = metrics;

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

    const xTicks = [
      [-radius, "-R"],
      [-radius / 2, "-R/2"],
      [radius / 2, "R/2"],
      [radius, "R"]
    ];

    ctx.font = "12px Arial";
    ctx.textAlign = "center";

    for (const [value, label] of xTicks) {
      const px = toX(value);

      ctx.beginPath();
      ctx.moveTo(px, cy - tickLength);
      ctx.lineTo(px, cy + tickLength);
      ctx.stroke();

      ctx.fillText(label, px, cy + 21);
    }

    const yTicks = [
      [-radius, "-R"],
      [-radius / 2, "-R/2"],
      [radius / 2, "R/2"],
      [radius, "R"]
    ];

    ctx.textAlign = "left";

    for (const [value, label] of yTicks) {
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

    // Рисуем старые точки сначала, новую — поверх них.
    for (let index = rows.length - 1; index >= 0; index--) {
      const row = rows[index];
      const x = Number(row.dataset.x);
      const y = Number(row.dataset.y);

      if (!Number.isFinite(x) || !Number.isFinite(y)) {
        continue;
      }

      const px = metrics.toX(x);
      const py = metrics.toY(y);

      // Если точка при текущем масштабе вне canvas, она не видна.
      if (px < 0 || px > metrics.width || py < 0 || py > metrics.height) {
        continue;
      }

      const valid = row.dataset.valid === "true";
      const hit = row.dataset.hit === "true";

      ctx.beginPath();

      if (!valid) {
        ctx.fillStyle = "#1f56cf"; // невалидная — синяя
      } else if (hit) {
        ctx.fillStyle = "#168323"; // попадание — зелёное
      } else {
        ctx.fillStyle = "#c62828"; // промах — красный
      }

      ctx.strokeStyle = "#fff";
      ctx.lineWidth = 1.5;
      ctx.arc(px, py, index === 0 ? 6 : 4.5, 0, Math.PI * 2);
      ctx.fill();
      ctx.stroke();
    }
  }

  if (pointForm) {
    xInputs.forEach(input => {
      input.addEventListener("change", () => {
        // Checkbox, но для точки выбирается ровно один X.
        if (input.checked) {
          xInputs.forEach(other => {
            if (other !== input) {
              other.checked = false;
            }
          });
        }

        validateForm(true);
      });
    });

    if (yInput) {
      yInput.addEventListener("input", () => validateForm(true));
    }

    radiusButtons.forEach(button => {
      button.addEventListener("click", () => {
        const value = button.dataset.r;

        if (radiusInput) {
          radiusInput.value = value;
        }

        if (canvas) {
          canvas.dataset.r = value;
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

      const rect = canvas.getBoundingClientRect();
      const px = (event.clientX - rect.left) * canvas.width / rect.width;
      const py = (event.clientY - rect.top) * canvas.height / rect.height;
      const metrics = getPlotMetrics(radius);

      const x = (px - metrics.cx) / metrics.unit;
      const y = (metrics.cy - py) / metrics.unit;

      if (!Number.isFinite(x) || !Number.isFinite(y)) {
        showStatus("Не удалось определить координаты точки.", "err");
        return;
      }


      const roundedX = Math.round(x * 1000) / 1000;
      const roundedY = Math.round(y * 1000) / 1000;

      document.getElementById("graphX").value = String(roundedX);
      document.getElementById("graphY").value = String(roundedY);
      document.getElementById("graphR").value = String(radius);

      graphForm.submit();
    });
  }
})();