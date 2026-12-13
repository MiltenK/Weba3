package ru.itmo.web;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.*;

class PointIndexTest {

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/point-index.csv",
            numLinesToSkip = 1
    )
    void testSearch(
            long id, double x, double y,
            double r, boolean hit,
            long searchId,
            double searchX, double searchY,
            boolean expected
    ) {
        PointIndex index = new PointIndex();

        PointResult result = new PointResult(
                new Point(id, x, y),
                r,
                hit
        );

        index.add(result);

        Point query = new Point(
                searchId, searchX, searchY
        );

        PointResult indexed =
                index.findByPoint(query);

        PointResult linear =
                PointIndex.findByPointLinear(
                        index.getAll(),
                        query
                );

        assertEquals(expected, indexed != null);
        assertSame(indexed, linear);

        if (expected) {
            assertSame(result, indexed);
            assertTrue(index.mightContainPoint(query));
        }
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/point-index.csv",
            numLinesToSkip = 1
    )
    void testDuplicateCoordinates(
            long id, double x, double y,
            double r, boolean hit,
            long searchId,
            double searchX, double searchY,
            boolean expected
    ) {
        PointIndex index = new PointIndex();

        PointResult first = new PointResult(
                new Point(id, x, y), r, hit
        );

        PointResult second = new PointResult(
                new Point(id + 1, x, y), r, hit
        );

        index.add(first);
        index.add(second);

        assertEquals(2, index.getAll().size());

        assertSame(
                first,
                index.findByPoint(new Point(0, x, y))
        );

        assertSame(first, index.findById(id));

        assertSame(
                second,
                index.findById(id + 1)
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/point-index.csv",
            numLinesToSkip = 1
    )
    void testClear(
            long id, double x, double y,
            double r, boolean hit,
            long searchId,
            double searchX, double searchY,
            boolean expected
    ) {
        PointIndex index = new PointIndex();

        Point point = new Point(id, x, y);

        index.add(
                new PointResult(point, r, hit)
        );

        assertTrue(index.mightContainId(id));
        assertTrue(index.mightContainPoint(point));

        index.clear();

        assertTrue(index.getAll().isEmpty());

        assertNull(index.findById(id));
        assertNull(index.findByPoint(point));

        assertFalse(index.mightContainId(id));
        assertFalse(index.mightContainPoint(point));
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/point-index.csv",
            numLinesToSkip = 1
    )
    void testDuplicateId(
            long id, double x, double y,
            double r, boolean hit,
            long searchId,
            double searchX, double searchY,
            boolean expected
    ) {
        PointIndex index = new PointIndex();

        PointResult result = new PointResult(
                new Point(id, x, y), r, hit
        );

        index.add(result);

        assertThrows(
                IllegalArgumentException.class,
                () -> index.add(result)
        );
    }
}