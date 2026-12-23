package argon.debug;

import java.util.concurrent.atomic.LongAdder;

/**
 * Layout counters.
 *
 * <p>LongAdder rather than AtomicLong because these are incremented once per candidate piece test,
 * and worldgen runs that loop across chunk threads where an atomic compare-and-set on a shared
 * cell costs more than the counter itself.
 */
public final class ArgonProfiler {
    /** Jigsaw structure starts whose free region was carried by the octree. */
    public static final LongAdder LAYOUTS = new LongAdder();

    /** Candidate pieces tested against the free region. */
    public static final LongAdder PIECES_TESTED = new LongAdder();

    /** Candidate tests answered from the octree instead of a vanilla shape join. */
    public static final LongAdder OCTREE_CHECKS_SAVED = new LongAdder();

    /** Vanilla {@code Shapes.create} calls Argon deferred instead of building. */
    public static final LongAdder SHAPES_DEFERRED = new LongAdder();

    /** Deferred shapes that had to be built after all, for a vanilla fall-through. */
    public static final LongAdder SHAPES_RESOLVED = new LongAdder();

    private ArgonProfiler() {
    }

    /** Immutable point-in-time read of every counter. */
    public record Snapshot(long layouts, long piecesTested, long octreeChecksSaved,
                           long shapesDeferred, long shapesResolved) {
    }

    public static Snapshot snapshot() {
        return new Snapshot(
            LAYOUTS.sum(),
            PIECES_TESTED.sum(),
            OCTREE_CHECKS_SAVED.sum(),
            SHAPES_DEFERRED.sum(),
            SHAPES_RESOLVED.sum()
        );
    }

    public static void reset() {
        LAYOUTS.reset();
        PIECES_TESTED.reset();
        OCTREE_CHECKS_SAVED.reset();
        SHAPES_DEFERRED.reset();
        SHAPES_RESOLVED.reset();
    }
}
