package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 用玩家可实际执行的操作重放谜题。 */
class StoryTest {
    private final Story story = new Story();
    private static final String FILM = "photo tools record hold hold hold rewind theater lens freeze";
    private static final String FILE = " drawer repair hall archive mirror open safe deduce";

    private void play(String actions) {
        for (String action : actions.split(" ")) {
            story.act(action);
        }
    }

    @Test
    void oneBeatShort() {
        play("photo record hold hold rewind theater lens freeze");
        assertTrue(story.snapshot().contains("同步中断"));
        assertEquals(1, story.chapter());
    }

    @Test
    void sixBeatsAndRetry() {
        play("photo wait wait wait wait wait wait");
        assertThrows(IllegalArgumentException.class, () -> story.act("wait"));
        play("retry record wait undo hold hold hold rewind record wait cancel theater lens freeze");
        assertEquals(2, story.chapter());
    }

    @Test
    void bothMirrorsNeedPower() {
        play(FILM + " record wait wait hold hold rewind hall archive mirror open deduce");
        assertEquals(3, story.chapter());
        assertThrows(IllegalArgumentException.class, () -> story.act("name"));
    }

    @Test
    void allEndingsFromOneCheckpoint() {
        play(FILM + FILE + " name");
        assertTrue(story.snapshot().contains("together"));
        play("again wait wait wait stay");
        assertTrue(story.snapshot().contains("keeper"));
        play("again record wait wait wait hold rewind platform wait wait board");
        assertTrue(story.snapshot().contains("train"));
    }

    @Test
    void noBoardingWithoutEcho() {
        play(FILM + FILE + " platform wait wait board");
        assertTrue(story.snapshot().contains("无人压闸"));
    }

    @Test
    void waitingBreaksAlignment() {
        play("photo record hold hold hold hold rewind theater lens wait freeze");
        assertEquals(1, story.chapter());
    }
}
