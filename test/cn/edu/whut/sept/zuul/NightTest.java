package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 验证图形版与经典终端的重放边界。 */
class NightTest {
    @Test
    void tabsDoNotShareProgress() {
        String history = "photo\nrecord\nhold\nrewind";
        String saved = Night.replay("/story", history);
        assertTrue(saved.startsWith("lab\n"));
        assertTrue(Night.replay("/story", "").startsWith("snow\n"));
        assertEquals(saved, Night.replay("/story", history));
    }

    @Test
    void cannotSkipToEnding() {
        assertThrows(IllegalArgumentException.class, () -> Night.replay("/story", "photo\nboard"));
    }

    @Test
    void classicStopsAtQuit() {
        String log = Night.replay("/classic", "quit\nlook");
        assertTrue(log.contains("Good bye."));
        assertFalse(log.contains("> look"));
    }
}
