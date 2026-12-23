package argon.debug;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ArgonProfilerTest {
    @Test
    @DisplayName("snapshot reads every counter, and reset zeroes them all")
    void snapshotAndReset() {
        ArgonProfiler.reset();
        assertEquals(new ArgonProfiler.Snapshot(0L, 0L, 0L, 0L, 0L), ArgonProfiler.snapshot());

        ArgonProfiler.LAYOUTS.add(1);
        ArgonProfiler.PIECES_TESTED.add(3);
        ArgonProfiler.OCTREE_CHECKS_SAVED.add(2);
        ArgonProfiler.SHAPES_DEFERRED.add(5);
        ArgonProfiler.SHAPES_RESOLVED.add(1);

        ArgonProfiler.Snapshot snapshot = ArgonProfiler.snapshot();
        assertEquals(1L, snapshot.layouts());
        assertEquals(3L, snapshot.piecesTested());
        assertEquals(2L, snapshot.octreeChecksSaved());
        assertEquals(5L, snapshot.shapesDeferred());
        assertEquals(1L, snapshot.shapesResolved());

        ArgonProfiler.reset();
        assertEquals(new ArgonProfiler.Snapshot(0L, 0L, 0L, 0L, 0L), ArgonProfiler.snapshot());
    }
}
