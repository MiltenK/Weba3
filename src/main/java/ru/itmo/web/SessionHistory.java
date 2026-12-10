package ru.itmo.web;

import jakarta.servlet.http.HttpSession;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class SessionHistory {
    public static final String SESSION_KEY = "areaCheckerState";

    private final State state;

    public SessionHistory() {
        this(new State());
    }

    private SessionHistory(State state) {
        this.state = state;
    }

    public static SessionHistory getOrCreate(HttpSession session) {
        Objects.requireNonNull(session, "session");

        Object storedValue = session.getAttribute(SESSION_KEY);
        State state;

        if (storedValue instanceof State) {
            state = (State) storedValue;
        } else {
            state = new State();
            session.setAttribute(SESSION_KEY, state);
        }

        return new SessionHistory(state);
    }

    public State getState() {
        return state;
    }

    public List<PointResult> addAll(Collection<PointResult> candidates) {
        Objects.requireNonNull(candidates, "candidates");

        List<PointResult> candidateCopy = new ArrayList<>(candidates);
        for (PointResult candidate : candidateCopy) {
            Objects.requireNonNull(candidate, "candidate");
        }

        if (candidateCopy.isEmpty()) {
            return Collections.emptyList();
        }

        synchronized (state) {
            long nextPointId = state.nextPointId;
            List<PointResult> addedPoints =
                    new ArrayList<>(candidateCopy.size());

            for (PointResult candidate : candidateCopy) {
                Point candidatePoint = candidate.getPoint();
                double radius = candidate.getR();

                if (!AreaChecker.isValidGraphPoint(candidatePoint, radius)) {
                    throw new IllegalArgumentException(
                            "Недопустимое значение X, Y или радиуса."
                    );
                }

                if (nextPointId <= 0 || nextPointId == Long.MAX_VALUE) {
                    throw new IllegalStateException(
                            "Достигнут предел количества точек."
                    );
                }

                Point point = new Point(
                        nextPointId++,
                        candidatePoint.getX(),
                        candidatePoint.getY()
                );

                addedPoints.add(new PointResult(
                        point,
                        radius,
                        AreaChecker.isHit(point, radius)
                ));
            }

            List<PointResult> updatedPoints =
                    new ArrayList<>(state.points);
            updatedPoints.addAll(addedPoints);

            PointIndex updatedIndex = new PointIndex();
            for (PointResult point : updatedPoints) {
                updatedIndex.add(point);
            }

            long parentSnapshotId = state.currentSnapshotId;
            state.points = updatedPoints;
            state.index = updatedIndex;
            state.nextPointId = nextPointId;

            recordSnapshotLocked(
                    parentSnapshotId,
                    "ADD",
                    "Добавлено точек: " + addedPoints.size()
            );

            return Collections.unmodifiableList(
                    new ArrayList<>(addedPoints)
            );
        }
    }

    public PointResult add(PointResult candidate) {
        List<PointResult> added =
                addAll(Collections.singletonList(candidate));
        return added.get(0);
    }

    public void clear() {
        synchronized (state) {
            long parentSnapshotId = state.currentSnapshotId;
            state.points = new ArrayList<>();
            state.index = new PointIndex();

            recordSnapshotLocked(
                    parentSnapshotId,
                    "CLEAR",
                    "Точки очищены"
            );
        }
    }

    public Snapshot createSnapshot() {
        synchronized (state) {
            return recordSnapshotLocked(
                    state.currentSnapshotId,
                    "CREATE_SNAPSHOT",
                    "Создан snapshot текущего состояния"
            );
        }
    }

    /**
     * Удаляет все snapshots, сохраняя текущий список точек.
     */
    public int deleteAllSnapshots() {
        synchronized (state) {
            int deletedCount = state.snapshots.size();

            state.snapshots.clear();
            state.currentSnapshotId = -1;

            appendWalLocked(
                    "DELETE_ALL_SNAPSHOTS",
                    -1,
                    "Удалено snapshots: " + deletedCount
            );

            return deletedCount;
        }
    }

    public boolean setWalEnabled(boolean enabled) {
        synchronized (state) {
            if (state.walEnabled == enabled) {
                return false;
            }

            if (enabled) {
                state.walEnabled = true;
                appendWalLocked(
                        "WAL_ENABLED",
                        state.currentSnapshotId,
                        "WAL-журнал включён"
                );
            } else {
                appendWalLocked(
                        "WAL_DISABLED",
                        state.currentSnapshotId,
                        "WAL-журнал выключен"
                );
                state.walEnabled = false;
            }

            return true;
        }
    }

    public boolean isWalEnabled() {
        synchronized (state) {
            return state.walEnabled;
        }
    }

    public boolean rollbackToPreviousSnapshot() {
        synchronized (state) {
            Snapshot currentSnapshot =
                    state.snapshots.get(state.currentSnapshotId);

            if (currentSnapshot == null
                    || currentSnapshot.getParentId() < 0) {
                return false;
            }

            return rollbackToSnapshotLocked(
                    currentSnapshot.getParentId()
            );
        }
    }

    public boolean rollbackToSnapshot(long snapshotId) {
        synchronized (state) {
            return rollbackToSnapshotLocked(snapshotId);
        }
    }

    private boolean rollbackToSnapshotLocked(long snapshotId) {
        Snapshot targetSnapshot = state.snapshots.get(snapshotId);

        if (targetSnapshot == null) {
            return false;
        }

        List<PointResult> restoredPoints =
                new ArrayList<>(targetSnapshot.getPoints());

        PointIndex restoredIndex = new PointIndex();
        for (PointResult point : restoredPoints) {
            restoredIndex.add(point);
        }

        state.points = restoredPoints;
        state.index = restoredIndex;
        state.currentSnapshotId = targetSnapshot.getId();

        appendWalLocked(
                "ROLLBACK",
                targetSnapshot.getId(),
                "Восстановлен snapshot #" + targetSnapshot.getId()
        );

        return true;
    }

    public PointResult searchPoint(Point point) {
        synchronized (state) {
            return state.index.findByPoint(point);
        }
    }

    public PointResult findPoint(Point point) {
        return searchPoint(point);
    }

    public PointResult searchPointLinear(Point point) {
        synchronized (state) {
            return PointIndex.findByPointLinear(state.points, point);
        }
    }

    public SearchComparison compareSearchStrategies(Point point) {
        Objects.requireNonNull(point, "point");

        synchronized (state) {
            long indexedStart = System.nanoTime();
            PointResult indexedResult = state.index.findByPoint(point);
            long indexedNanos = System.nanoTime() - indexedStart;

            long linearStart = System.nanoTime();
            PointResult linearResult =
                    PointIndex.findByPointLinear(state.points, point);
            long linearNanos = System.nanoTime() - linearStart;

            return new SearchComparison(
                    toResultList(indexedResult),
                    toResultList(linearResult),
                    indexedNanos,
                    linearNanos
            );
        }
    }

    private static List<PointResult> toResultList(PointResult result) {
        return result == null
                ? Collections.emptyList()
                : Collections.singletonList(result);
    }

    public List<PointResult> getPoints() {
        synchronized (state) {
            return Collections.unmodifiableList(
                    new ArrayList<>(state.points)
            );
        }
    }

    public List<PointResult> getCurrentPoints() {
        return getPoints();
    }

    public int getPointCount() {
        synchronized (state) {
            return state.points.size();
        }
    }

    public long getCurrentSnapshotId() {
        synchronized (state) {
            return state.currentSnapshotId;
        }
    }

    public Snapshot getCurrentSnapshot() {
        synchronized (state) {
            return state.snapshots.get(state.currentSnapshotId);
        }
    }

    public int getSnapshotCount() {
        synchronized (state) {
            return state.snapshots.size();
        }
    }

    public boolean isRollbackAvailable() {
        synchronized (state) {
            Snapshot currentSnapshot =
                    state.snapshots.get(state.currentSnapshotId);

            return currentSnapshot != null
                    && currentSnapshot.getParentId() >= 0
                    && state.snapshots.containsKey(
                    currentSnapshot.getParentId()
            );
        }
    }

    public List<Snapshot> getSnapshots() {
        synchronized (state) {
            return Collections.unmodifiableList(
                    new ArrayList<>(state.snapshots.values())
            );
        }
    }

    public List<Snapshot> getPreviousSnapshots() {
        synchronized (state) {
            List<Snapshot> snapshots =
                    new ArrayList<>(state.snapshots.values());
            List<Snapshot> previousSnapshots = new ArrayList<>();

            for (int i = snapshots.size() - 1; i >= 0; i--) {
                Snapshot snapshot = snapshots.get(i);

                if (snapshot.getId() != state.currentSnapshotId) {
                    previousSnapshots.add(snapshot);
                }
            }

            return Collections.unmodifiableList(previousSnapshots);
        }
    }

    public List<WalEntry> getWalEntries() {
        synchronized (state) {
            return Collections.unmodifiableList(
                    new ArrayList<>(state.walEntries)
            );
        }
    }

    public List<WalEntry> getWalArchive() {
        return getWalEntries();
    }

    private Snapshot recordSnapshotLocked(
            long parentSnapshotId,
            String operation,
            String details
    ) {
        if (state.nextSnapshotId <= 0
                || state.nextSnapshotId == Long.MAX_VALUE) {
            throw new IllegalStateException(
                    "Достигнут предел количества snapshots."
            );
        }

        long snapshotId = state.nextSnapshotId++;

        Snapshot snapshot = new Snapshot(
                snapshotId,
                parentSnapshotId,
                state.points,
                Instant.now()
        );

        state.snapshots.put(snapshotId, snapshot);
        state.currentSnapshotId = snapshotId;

        appendWalLocked(operation, snapshotId, details);
        return snapshot;
    }

    private void appendWalLocked(
            String operation,
            long snapshotId,
            String details
    ) {
        if (!state.walEnabled) {
            return;
        }

        if (state.nextWalSequence <= 0
                || state.nextWalSequence == Long.MAX_VALUE) {
            throw new IllegalStateException(
                    "Достигнут предел размера WAL-журнала."
            );
        }

        state.walEntries.add(new WalEntry(
                state.nextWalSequence++,
                operation,
                snapshotId,
                details,
                Instant.now()
        ));
    }

    public static final class State implements Serializable {
        private static final long serialVersionUID = 1L;

        private List<PointResult> points;
        private PointIndex index;
        private final Map<Long, Snapshot> snapshots;
        private final List<WalEntry> walEntries;

        private long nextPointId;
        private long nextSnapshotId;
        private long nextWalSequence;
        private long currentSnapshotId;
        private boolean walEnabled;

        public State() {
            points = new ArrayList<>();
            index = new PointIndex();
            snapshots = new LinkedHashMap<>();
            walEntries = new ArrayList<>();

            nextPointId = 1;
            nextSnapshotId = 1;
            nextWalSequence = 1;
            currentSnapshotId = 0;
            walEnabled = true;

            snapshots.put(
                    0L,
                    new Snapshot(
                            0,
                            -1,
                            Collections.emptyList(),
                            Instant.now()
                    )
            );
        }
    }

    public static final class Snapshot implements Serializable {
        private static final long serialVersionUID = 1L;

        private final long id;
        private final long parentId;
        private final List<PointResult> points;
        private final PointIndex index;
        private final Instant createdAt;

        private Snapshot(
                long id,
                long parentId,
                Collection<PointResult> points,
                Instant createdAt
        ) {
            this.id = id;
            this.parentId = parentId;
            this.points = Collections.unmodifiableList(
                    new ArrayList<>(points)
            );
            this.createdAt = Objects.requireNonNull(
                    createdAt,
                    "createdAt"
            );

            this.index = new PointIndex();
            for (PointResult point : this.points) {
                this.index.add(point);
            }
        }

        public long getId() {
            return id;
        }

        public long getParentId() {
            return parentId;
        }

        public List<PointResult> getPoints() {
            return points;
        }

        public int getPointCount() {
            return points.size();
        }

        public Instant getCreatedAt() {
            return createdAt;
        }

        public PointResult findPoint(Point point) {
            return index.findByPoint(point);
        }
    }

    public static final class WalEntry implements Serializable {
        private static final long serialVersionUID = 1L;

        private final long sequence;
        private final String operation;
        private final long snapshotId;
        private final String details;
        private final Instant createdAt;

        private WalEntry(
                long sequence,
                String operation,
                long snapshotId,
                String details,
                Instant createdAt
        ) {
            this.sequence = sequence;
            this.operation = Objects.requireNonNull(operation, "operation");
            this.snapshotId = snapshotId;
            this.details = Objects.requireNonNull(details, "details");
            this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        }

        public long getSequence() {
            return sequence;
        }

        public String getOperation() {
            return operation;
        }

        public String getAction() {
            return operation;
        }

        public long getSnapshotId() {
            return snapshotId;
        }

        public String getDetails() {
            return details;
        }

        public Instant getCreatedAt() {
            return createdAt;
        }
    }

    public static final class SearchComparison {
        private final List<PointResult> indexedResults;
        private final List<PointResult> linearResults;
        private final long indexedNanos;
        private final long linearNanos;
        private final boolean sameResults;

        private SearchComparison(
                Collection<PointResult> indexedResults,
                Collection<PointResult> linearResults,
                long indexedNanos,
                long linearNanos
        ) {
            this.indexedResults = Collections.unmodifiableList(
                    new ArrayList<>(indexedResults)
            );
            this.linearResults = Collections.unmodifiableList(
                    new ArrayList<>(linearResults)
            );
            this.indexedNanos = indexedNanos;
            this.linearNanos = linearNanos;
            this.sameResults = this.indexedResults.equals(this.linearResults);
        }

        public List<PointResult> getIndexedResults() {
            return indexedResults;
        }

        public List<PointResult> getLinearResults() {
            return linearResults;
        }

        public long getIndexedNanos() {
            return indexedNanos;
        }

        public long getLinearNanos() {
            return linearNanos;
        }

        public boolean isSameResults() {
            return sameResults;
        }

        public int getResultCount() {
            return indexedResults.size();
        }
    }
}