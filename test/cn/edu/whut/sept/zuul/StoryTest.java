package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    /** 从同一检查点连续选择三个结局，检查重选时线索是否仍在。 */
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

    @Test
    void emptyRecordingCannotReplacePreviousTape() {
        play("photo record hold rewind record");
        assertThrows(IllegalArgumentException.class, () -> story.act("rewind"));
        play("cancel");
        assertEquals("1", story.snapshot().split("\n")[4]);
    }

    @Test
    void seventhBeatRejectedUntilUndo() {
        play("photo record hold hold hold hold hold hold");
        assertThrows(IllegalArgumentException.class, () -> story.act("wait"));
        play("undo wait rewind");
        assertEquals("111110", story.snapshot().split("\n")[4]);
    }

    @Test
    void cannotUndoBeforeBeginning() {
        play("photo record wait undo");
        assertFalse(story.actions().contains("undo"));
        assertThrows(IllegalArgumentException.class, () -> story.act("undo"));
    }

    /** 第一拍花在移动上。只要第二、三拍有电，就不必整段都拉闸。 */
    @Test
    void firstBeatCanBeSilent() {
        play("photo record wait hold hold rewind theater lens freeze");
        assertEquals(2, story.chapter());
        assertEquals("", story.snapshot().split("\n")[4]);
    }

    @Test
    void retryClearsAlignmentButKeepsTape() {
        play("photo record hold hold hold rewind theater lens retry theater");
        assertFalse(story.actions().contains("freeze"));
        play("lens freeze");
        assertEquals(2, story.chapter());
    }

    @Test
    void repairConsumesToolsAndSurvivesRetry() {
        play(FILM + " repair hall retry");
        assertFalse(story.actions().contains("repair"));
        play("hall archive mirror open");
        assertEquals(3, story.chapter());
    }

    @Test
    void cannotRepairWithoutTools() {
        play("photo record hold hold hold rewind theater lens freeze");
        assertThrows(IllegalArgumentException.class, () -> story.act("repair"));
    }

    @Test
    void secondLetterAloneCannotUnlockName() {
        play(FILM + " repair hall archive mirror open safe deduce");
        assertFalse(story.actions().contains("name"));
        assertTrue(story.actions().contains("platform"));
    }

    @Test
    void firstLetterNeedsTheSafeToo() {
        play(FILM + " drawer repair hall archive mirror open deduce");
        assertFalse(story.actions().contains("name"));
        play("safe");
        assertTrue(story.actions().contains("name"));
    }

    @Test
    void earlyGateAttemptCanBeRetried() {
        play(FILM + FILE + " stay");
        assertTrue(story.snapshot().contains("车门只在第四拍开启"));
        play("retry wait wait wait stay");
        assertEquals("keeper", story.snapshot().split("\n")[6]);
    }

    @Test
    void finishedGameOnlyAllowsReturningToGate() {
        play(FILM + FILE + " name");
        assertEquals(java.util.Set.of("again"), story.actions());
        play("again");
        assertTrue(story.actions().contains("name"));
        assertFalse(story.actions().contains("safe"));
    }
}
