package argon;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Argon implements ModInitializer {
    public static final String VERSION = "0.6.0+26.4.1";
    public static final Logger LOGGER = LoggerFactory.getLogger("Argon");

    @Override
    public void onInitialize() {
        LOGGER.info("Argon {} layout optimizer ({})", VERSION, LoaderNames.current());
        logSwitches();
    }

    private static void logSwitches() {
        if (!ArgonOptions.LAYOUT) {
            LOGGER.warn("Argon layout fast path is off ({}=false); jigsaw layout runs vanilla", ArgonOptions.LAYOUT_PROPERTY);
        }
        if (!ArgonOptions.FRAME_CADENCE) {
            LOGGER.warn("Argon frame cadence is off ({}=false); the frame limiter runs vanilla", ArgonOptions.FRAME_CADENCE_PROPERTY);
        }
    }
}
