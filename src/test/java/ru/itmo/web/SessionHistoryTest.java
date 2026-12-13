package ru.itmo.web;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.*;

class SessionHistoryTest {

    private PointResult createResult(
            double x, double y,
            double r, boolean hit
    ) {
        return new PointResult(
                new Point(0, x, y),
                r,
                hit
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/history.csv",
            numLinesToSkip = 1
    )
    void testAddPoints(
            double x, double y, double r,
            boolean hit, int count,
            boolean walEnabled
    ) {
        SessionHistory history = new SessionHistory();

        for (int i = 1; i <= count; i++) {
            PointResult result = history.add(
                    createResult(x, y, r, hit)
            );

            assertEquals((long) i, result.getId());

            assertEquals(x, result.getX());
            assertEquals(y, result.getY());
            assertEquals(r, result.getR());
            assertEquals(hit, result.isHit());
        }

        assertEquals(
                count,
                history.getPoints().size()
        );

        assertEquals(
                count + 1,
                history.getSnapshotCount()
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/history.csv",
            numLinesToSkip = 1
    )
    void testSearch(
            double x, double y, double r,
            boolean hit, int count,
            boolean walEnabled
    ) {
        SessionHistory history = new SessionHistory();

        PointResult added = history.add(
                createResult(x, y, r, hit)
        );

        Point query = new Point(0, x, y);

        PointResult indexed =
                history.searchPoint(query);

        PointResult linear =
                history.searchPointLinear(query);

        assertSame(added, indexed);
        assertSame(indexed, linear);

        SessionHistory.SearchComparison comparison =
                history.compareSearchStrategies(query);

        assertTrue(comparison.isSameResults());

        assertEquals(
                1,
                comparison.getResultCount()
        );

        assertTrue(
                comparison.getIndexedNanos() >= 0
        );

        assertTrue(
                comparison.getLinearNanos() >= 0
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/history.csv",
            numLinesToSkip = 1
    )
    void testClear(
            double x, double y, double r,
            boolean hit, int count,
            boolean walEnabled
    ) {
        SessionHistory history = new SessionHistory();

        for (int i = 0; i < count; i++) {
            history.add(
                    createResult(x, y, r, hit)
            );
        }

        int before = history.getSnapshotCount();

        history.clear();

        assertTrue(history.getPoints().isEmpty());

        assertNull(
                history.searchPoint(new Point(0, x, y))
        );

        assertEquals(
                before + 1,
                history.getSnapshotCount()
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/history.csv",
            numLinesToSkip = 1
    )
    void testCreateSnapshot(
            double x, double y, double r,
            boolean hit, int count,
            boolean walEnabled
    ) {
        SessionHistory history = new SessionHistory();

        for (int i = 0; i < count; i++) {
            history.add(
                    createResult(x, y, r, hit)
            );
        }

        long parentId =
                history.getCurrentSnapshotId();

        int before = history.getSnapshotCount();

        SessionHistory.Snapshot snapshot =
                history.createSnapshot();

        assertEquals(
                count,
                snapshot.getPoints().size()
        );

        assertEquals(
                parentId,
                snapshot.getParentId()
        );

        assertEquals(
                snapshot.getId(),
                history.getCurrentSnapshotId()
        );

        assertEquals(
                before + 1,
                history.getSnapshotCount()
        );

        assertNotNull(snapshot.getCreatedAt());

        assertNotNull(
                snapshot.findPoint(new Point(0, x, y))
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/history.csv",
            numLinesToSkip = 1
    )
    void testRollback(
            double x, double y, double r,
            boolean hit, int count,
            boolean walEnabled
    ) {
        SessionHistory history = new SessionHistory();

        history.add(
                createResult(x, y, r, hit)
        );

        long snapshotId =
                history.getCurrentSnapshotId();

        history.clear();

        assertTrue(history.getPoints().isEmpty());

        assertTrue(
                history.rollbackToSnapshot(snapshotId)
        );

        assertEquals(
                1,
                history.getPoints().size()
        );

        assertNotNull(
                history.searchPoint(new Point(0, x, y))
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/history.csv",
            numLinesToSkip = 1
    )
    void testRollbackToPreviousSnapshot(
            double x, double y, double r,
            boolean hit, int count,
            boolean walEnabled
    ) {
        SessionHistory history = new SessionHistory();

        history.add(
                createResult(x, y, r, hit)
        );

        assertTrue(history.isRollbackAvailable());

        assertTrue(
                history.rollbackToPreviousSnapshot()
        );

        assertTrue(history.getPoints().isEmpty());

        assertEquals(
                0L,
                history.getCurrentSnapshotId()
        );
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/history.csv",
            numLinesToSkip = 1
    )
    void testDeleteSnapshots(
            double x, double y, double r,
            boolean hit, int count,
            boolean walEnabled
    ) {
        SessionHistory history = new SessionHistory();

        for (int i = 0; i < count; i++) {
            history.add(
                    createResult(x, y, r, hit)
            );
        }

        int before = history.getSnapshotCount();

        assertEquals(
                before,
                history.deleteAllSnapshots()
        );

        assertEquals(
                0,
                history.getSnapshotCount()
        );

        assertEquals(
                count,
                history.getPoints().size()
        );

        assertEquals(
                -1L,
                history.getCurrentSnapshotId()
        );

        assertFalse(history.isRollbackAvailable());
    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/csv/history.csv",
            numLinesToSkip = 1
    )
    void testWal(
            double x, double y, double r,
            boolean hit, int count,
            boolean walEnabled
    ) {
        SessionHistory history = new SessionHistory();

        history.setWalEnabled(walEnabled);

        int before = history.getWalEntries().size();

        for (int i = 0; i < count; i++) {
            history.add(
                    createResult(x, y, r, hit)
            );
        }

        int after = history.getWalEntries().size();

        assertEquals(
                walEnabled,
                history.isWalEnabled()
        );

        assertEquals(
                walEnabled ? count : 0,
                after - before
        );
    }
}