package argon;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ArgonOptionsTest {
    @Test
    @DisplayName("the feature switches default to on")
    void defaultsAreOn() {
        assertTrue(ArgonOptions.parse(null, true));
        assertTrue(ArgonOptions.parse("", true));
        assertTrue(ArgonOptions.parse("   ", true));
        assertTrue(ArgonOptions.parse("maybe", true));
        assertFalse(ArgonOptions.parse(null, false));
        assertFalse(ArgonOptions.parse("", false));
        assertFalse(ArgonOptions.parse("maybe", false));
    }

    @Test
    @DisplayName("true and false spellings are recognised regardless of case or padding")
    void recognisedSpellings() {
        for (String value : new String[] {"true", "TRUE", " True ", "1", "yes", "YES", "on", "On"}) {
            assertTrue(ArgonOptions.parse(value, false), value);
        }
        for (String value : new String[] {"false", "FALSE", " False ", "0", "no", "NO", "off", "Off"}) {
            assertFalse(ArgonOptions.parse(value, true), value);
        }
    }

    @Test
    @DisplayName("a typo falls back to the default instead of switching a feature off")
    void typosKeepTheDefault() {
        assertTrue(ArgonOptions.parse("ture", true));
        assertTrue(ArgonOptions.parse("disabled", true));
        assertFalse(ArgonOptions.parse("enabled", false));
    }
}
