package ru.itmo.web;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.*;

class PointTest {

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/point-equals.csv",
            numLinesToSkip = 1
    )
    void testEqualsAndHashCode(
            long id1, double x1, double y1,
            long id2, double x2, double y2,
            boolean expected
    ) {
        Point first = new Point(id1, x1, y1);
        Point second = new Point(id2, x2, y2);

        assertEquals(expected, first.equals(second));
        assertEquals(expected, second.equals(first));

        if (expected) {
            assertEquals(
                    first.hashCode(),
                    second.hashCode()
            );
        }
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/point-equals.csv",
            numLinesToSkip = 1
    )
    void testGetters(
            long id1, double x1, double y1,
            long id2, double x2, double y2,
            boolean expected
    ) {
        Point point = new Point(id1, x1, y1);

        assertEquals(id1, point.getId());

        assertEquals(
                x1 == 0.0 ? 0.0 : x1,
                point.getX()
        );

        assertEquals(
                y1 == 0.0 ? 0.0 : y1,
                point.getY()
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/point-invalid.csv",
            numLinesToSkip = 1
    )
    void testInvalidConstructor(
            long id, double x, double y
    ) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Point(id, x, y)
        );
    }
}