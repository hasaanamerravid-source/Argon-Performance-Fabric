package argon.debug;

import argon.Argon;
import argon.ArgonOptions;
import argon.FrameCadence;
import argon.LoaderNames;

/**
 * Argon's debug-screen line.
 *
 * <p>26.4 renders each enabled debug entry once per frame, so the line is written exactly once
 * and there is no per-batch duplicate to strip any more. The layout counters sit still across
 * most frames, so the text is still cached until one of them moves. The text and the counts it
 * was built from are held in one immutable holder, so a reader can never see a line that
 * disagrees with its own numbers.
 *
 * <p>The line also reports a feature that was switched off with a system property, so a bug
 * report from a launcher with {@code -Dargon.layout=false} cannot be mistaken for an Argon run.
 */
public final class ArgonDebugLines {
    private static final char CODE = '§';
    public static final String BRAND = CODE + "bArgon-" + LoaderNames.current()
        + " " + CODE + "a(" + Argon.VERSION + ")";
    private static final String DISABLED_LAYOUT = CODE + "c layout off";
    private static final String DISABLED_CADENCE = CODE + "c cadence off";

    private static Counts shown;

    private ArgonDebugLines() {
    }

    /**
     * The debug line, rebuilt only when a counter actually moved.
     *
     * @param pacing whether Argon is the one pacing frames right now
     */
    public static String current(boolean pacing) {
        ArgonProfiler.Snapshot snapshot = ArgonProfiler.snapshot();
        long layouts = snapshot.layouts();
        long tested = snapshot.piecesTested();
        long saved = snapshot.octreeChecksSaved();
        long deferred = snapshot.shapesDeferred();
        long resolved = snapshot.shapesResolved();
        long jitter = pacing ? FrameCadence.jitterMicros() : 0L;
        long spin = pacing ? FrameCadence.spinMicros() : 0L;
        Counts cached = shown;
        if (cached != null && cached.layouts() == layouts && cached.tested() == tested
            && cached.saved() == saved && cached.deferred() == deferred
            && cached.resolved() == resolved && cached.pacing() == pacing
            && cached.jitter() == jitter && cached.spin() == spin) {
            return cached.text();
        }
        StringBuilder text = new StringBuilder(BRAND);
        if (tested != 0L || deferred != 0L) {
            text.append(CODE).append("7 ").append(tested).append("p ").append(saved).append('o');
            text.append(' ').append(deferred).append("d ").append(resolved).append('r');
            text.append(' ').append(layouts).append('l');
        }
        if (!ArgonOptions.LAYOUT) {
            text.append(DISABLED_LAYOUT);
        }
        if (!ArgonOptions.FRAME_CADENCE) {
            text.append(DISABLED_CADENCE);
        }
        if (pacing) {
            text.append(CODE).append("8 | ").append(CODE).append("7jitter ").append(jitter)
                .append("us spin ").append(spin).append("us");
        }
        String built = text.toString();
        shown = new Counts(layouts, tested, saved, deferred, resolved, pacing, jitter, spin, built);
        return built;
    }

    private record Counts(long layouts, long tested, long saved, long deferred, long resolved,
                          boolean pacing, long jitter, long spin, String text) {
    }
}
