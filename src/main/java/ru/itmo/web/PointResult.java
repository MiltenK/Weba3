package ru.itmo.web;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PointResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final double x;
    private final double y;
    private final double r;
    private final boolean valid;
    private final boolean hit;
    private final String checkedAt;

    public PointResult(double x, double y, double r, boolean valid, boolean hit) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.valid = valid;
        this.hit = valid && hit;
        this.checkedAt = LocalDateTime.now().format(TIME_FORMAT);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getR() {
        return r;
    }

    public boolean isValid() {
        return valid;
    }

    public boolean isHit() {
        return hit;
    }

    public String getCheckedAt() {
        return checkedAt;
    }

    public String getOutcome() {
        if (!valid) {
            return "Невалидно";
        }
        return hit ? "Попадание" : "Промах";
    }
}