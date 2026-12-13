package ru.itmo.web;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.*;

class PointResultTest {

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/point-result.csv",
            numLinesToSkip = 1
    )
    void testPointResult(
            long id, double x, double y,
            double r, boolean hit, boolean valid
    ) {
        Point point = new Point(id, x, y);

        if (!valid) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> new PointResult(point, r, hit)
            );

            return;
        }

        PointResult result =
                new PointResult(point, r, hit);

        assertEquals(id, result.getId());
        assertEquals(x, result.getX());
        assertEquals(y, result.getY());
        assertEquals(r, result.getR());

        assertEquals(hit, result.isHit());
        assertEquals(hit, result.getHit());

        assertEquals(point, result.getPoint());

        assertNotNull(result.getCreatedAt());

        assertEquals(
                result.getCreatedAt(),
                result.getTimestamp()
        );
    }
}