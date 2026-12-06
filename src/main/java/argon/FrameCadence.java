package argon;

import java.util.concurrent.locks.LockSupport;

/**
 * Hybrid frame cadence. Unlimited caps (260 and above, or non-positive) stay vanilla.
 *
 * <p>The split between parking and spinning is not fixed. Park granularity is a property of the
 * kernel and the scheduler, so a window that is too small means the park lands late and the frame
 * goes out late, and a window that is too large means burning a core to hit the same deadline.
 * The window therefore tracks the overshoot: a park that landed late widens it by the amount it
 * missed, and a spin that finished with room to spare gives half that room back.
 */
public final class FrameCadence {
    private static final long ONE_SECOND = 1_000_000_000L;
    private static final long SPIN_FLOOR = 20_000L;
    private static final long SPIN_CEILING = 1_000_000L;

    private static long last = System.nanoTime();
    private static int lastLimit = -1;
    private static long cachedInterval = 0;
    private static long spinWindow = SPIN_CEILING;
    private static long jitterEma = 0;
    private static boolean pacing = false;
    private static long releasedFrames = 0;
    private static long lateFrames = 0;

    private FrameCadence() {
    }

    public static boolean shouldPace(int fps) {
        return fps > 0 && fps < 260;
    }

    /**
     * Called for a cap vanilla keeps, so the next cap Argon takes starts from a fresh clock. Without
     * it the interval cache still holds the cap Argon last paced, so re-enabling that same cap
     * would compare against a clock from however long ago the setting was off and skip the wait for
     * a frame.
     */
    public static void release(int fps) {
        if (lastLimit == fps && cachedInterval == 0) {
            return;
        }
        lastLimit = fps;
        cachedInterval = 0;
        spinWindow = SPIN_CEILING;
        jitterEma = 0;
        pacing = false;
        last = System.nanoTime();
    }

    /** True while Argon is the one pacing frames, false when vanilla keeps the cap. */
    public static boolean isPacing() {
        return pacing;
    }

    /**
     * Smoothed distance in microseconds between when a frame was released and when it was due.
     * Exponential average with weight 1/8, so one late wakeup moves it a little and a sustained
     * scheduler problem moves it a lot. Read-only telemetry: nothing paces on it.
     */
    public static long jitterMicros() {
        return jitterEma / 1_000L;
    }

    /** Current width of the spin stretch in microseconds. */
    public static long spinMicros() {
        return spinWindow / 1_000L;
    }

    /** Paced frames released since construction or the last {@link #resetStatistics()}. */
    public static long releasedFrames() {
        return releasedFrames;
    }

    /** Paced frames that went out after their target time since construction or the last reset. */
    public static long lateFrames() {
        return lateFrames;
    }

    /** Clears the frame counts without touching the pacing clock. */
    public static void resetStatistics() {
        releasedFrames = 0;
        lateFrames = 0;
    }

    public static void limit(int fps) {
        if (!shouldPace(fps)) {
            release(fps);
            return;
        }

        long now = System.nanoTime();
        refreshInterval(fps, now);

        long target = last + cachedInterval;
        if (target < now - cachedInterval) {
            target = now;
        }

        long released = waitUntil(target);
        long error = released - target;
        jitterEma += (error - jitterEma) >> 3;
        releasedFrames++;
        if (error > 0L) {
            lateFrames++;
        }
        pacing = true;
        last = target;
    }

    private static void refreshInterval(int fps, long now) {
        if (fps == lastLimit) {
            return;
        }
        // Round to the nearest nanosecond rather than truncating. A cap that does not divide one
        // second exactly would otherwise run a fraction of a nanosecond short on every frame, and
        // the error is free to remove.
        cachedInterval = (ONE_SECOND + fps / 2L) / fps;
        last = now;
        lastLimit = fps;
        spinWindow = SPIN_CEILING;
    }

    /**
     * Waits until the target and returns the clock reading that showed it. The caller measures its
     * jitter from that reading, so a paced frame costs one clock read in the wait and none after
     * it instead of one more.
     */
    private static long waitUntil(long target) {
        long time = System.nanoTime();
        if (time >= target) {
            return time;
        }
        long spinAt = target - spinWindow;
        // parkNanos returns immediately while the interrupt flag is set, which used to turn the
        // park loop into a busy spin until the deadline. Clear the flag for the duration of the
        // wait, like Thread.sleep does, and put it back before returning so the interrupt is not
        // swallowed.
        boolean interrupted = Thread.interrupted();
        while (time < spinAt) {
            LockSupport.parkNanos(spinAt - time);
            interrupted |= Thread.interrupted();
            time = System.nanoTime();
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
        if (time >= target) {
            widen(time - target);
            return time;
        }
        long spinStart = time;
        while (time < target) {
            Thread.onSpinWait();
            time = System.nanoTime();
        }
        narrow(spinWindow - (time - spinStart));
        return time;
    }

    private static void widen(long overshoot) {
        spinWindow = clampSpin(spinWindow + overshoot);
    }

    private static void narrow(long spare) {
        spinWindow = clampSpin(spinWindow - (spare >> 1));
    }

    private static long clampSpin(long window) {
        return Math.min(Math.max(window, SPIN_FLOOR), SPIN_CEILING);
    }
}
