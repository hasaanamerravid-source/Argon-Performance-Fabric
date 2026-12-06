package argon.debug;

import argon.Argon;
import argon.FrameCadence;
import argon.LoaderNames;

public final class ArgonDebugLines {
    private static final char CODE = '§';
    public static final String BRAND = CODE + "bArgon-" + LoaderNames.current()
        + " " + CODE + "a(" + Argon.VERSION + ")";

    private static Counts shown;

    private ArgonDebugLines() {
    }

    /**
     * Only Argon's own line counts, and only when the line starts with the exact brand text. The
     * matcher rewrites and deletes lines, so matching on a loose substring would let a line from
     * another mod that merely mentions the name be swallowed as well.
     */
    public static boolean isBrandLine(String line) {
        return line != null && line.startsWith(BRAND);
    }

    /**
     * The F3 line built from the frame cadence state Argon can see on its own.
     */
    public static String current() {
        return current(FrameCadence.isPacing());
    }

    /**
     * The F3 line, rebuilt only when a counter actually moved. 26.3 runs the extract path more than
     * once per frame and the layout counters sit still for most of them, so caching on the counts
     * keeps the concatenation and the counter reads off the steady-state frame. The text and the
     * counts it was built from are kept in one immutable holder so a reader can never see a line
     * that disagrees with its own numbers.
     *
     * @param pacing whether Argon is the one pacing frames right now
     */
    public static String current(boolean pacing) {
        ArgonProfiler.Snapshot snapshot = ArgonProfiler.snapshot();
        long tested = snapshot.piecesTested();
        long saved = snapshot.octreeChecksSaved();
        long deferred = snapshot.shapesDeferred();
        long resolved = snapshot.shapesResolved();
        long jitter = pacing ? FrameCadence.jitterMicros() : 0L;
        long spin = pacing ? FrameCadence.spinMicros() : 0L;
        Counts cached = shown;
        if (cached != null && cached.tested() == tested && cached.saved() == saved
            && cached.deferred() == deferred && cached.resolved() == resolved
            && cached.pacing() == pacing && cached.jitter() == jitter && cached.spin() == spin) {
            return cached.text();
        }
        StringBuilder text = new StringBuilder(BRAND);
        if (tested != 0L || deferred != 0L) {
            text.append(CODE).append("7 ").append(tested).append("p ").append(saved).append('o');
            text.append(' ').append(deferred).append("d ").append(resolved).append('r');
        }
        if (pacing) {
            text.append(CODE).append("8 | ").append(CODE).append("7jitter ").append(jitter)
                .append("us spin ").append(spin).append("us");
        }
        String built = text.toString();
        shown = new Counts(tested, saved, deferred, resolved, pacing, jitter, spin, built);
        return built;
    }

    private record Counts(long tested, long saved, long deferred, long resolved,
                          boolean pacing, long jitter, long spin, String text) {
    }
}
