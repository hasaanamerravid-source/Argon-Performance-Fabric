package argon;

import java.util.Locale;

/**
 * Runtime switches, read once from JVM system properties at class initialization.
 *
 * <p>Argon still ships without a config file. These switches exist so a player who suspects one
 * half of the mod can turn it off from the launcher's JVM arguments without removing the jar:
 *
 * <ul>
 *   <li>{@code -Dargon.layout=false} disables the jigsaw layout fast path and leaves every
 *       layout call to vanilla.</li>
 *   <li>{@code -Dargon.frameCadence=false} disables frame pacing and leaves the frame limiter to
 *       vanilla.</li>
 * </ul>
 *
 * <p>Unrecognised values fall back to the default, so a typo cannot silently switch a feature off.
 * Both switches default to on.
 */
public final class ArgonOptions {
    public static final String LAYOUT_PROPERTY = "argon.layout";
    public static final String FRAME_CADENCE_PROPERTY = "argon.frameCadence";

    /** Whether the jigsaw layout mixins answer instead of vanilla. */
    public static final boolean LAYOUT = flag(LAYOUT_PROPERTY, true);

    /** Whether Argon replaces the frame limiter for caps below 260. */
    public static final boolean FRAME_CADENCE = flag(FRAME_CADENCE_PROPERTY, true);

    private ArgonOptions() {
    }

    private static boolean flag(String property, boolean fallback) {
        return parse(System.getProperty(property), fallback);
    }

    /**
     * Reads a boolean switch value. Case and surrounding whitespace are ignored, and a missing,
     * blank, or unrecognised value returns the fallback rather than guessing.
     */
    public static boolean parse(String value, boolean fallback) {
        if (value == null) {
            return fallback;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "true", "1", "yes", "on" -> true;
            case "false", "0", "no", "off" -> false;
            default -> fallback;
        };
    }
}
