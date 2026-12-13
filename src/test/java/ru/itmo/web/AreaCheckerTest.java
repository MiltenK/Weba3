package ru.itmo.web;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.*;

class AreaCheckerTest {

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/area-hit.csv",
            numLinesToSkip = 1
    )
    void testIsHit(
            double x, double y,
            double r, boolean expected
    ) {
        assertEquals(
                expected,
                AreaChecker.isHit(x, y, r)
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/area-graph.csv",
            numLinesToSkip = 1
    )
    void testIsValidGraphPoint(
            double x, double y,
            double r, boolean expected
    ) {
        assertEquals(
                expected,
                AreaChecker.isValidGraphPoint(x, y, r)
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/area-form.csv",
            numLinesToSkip = 1
    )
    void testIsValidFormPoint(
            double x, double y,
            double r, boolean expected
    ) {
        assertEquals(
                expected,
                AreaChecker.isValidFormPoint(x, y, r)
        );
    }
}