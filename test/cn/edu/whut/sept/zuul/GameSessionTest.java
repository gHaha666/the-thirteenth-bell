package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** 两条输入路径必须共用相同的规则。 */
class GameSessionTest {
    @Test
    void directActionsMatchTypedCommands() {
        GameSession console = new GameSession(new Random(2));
        GameSession ui = new GameSession(new Random(2));
        for (String line : new String[] {"go south", "take tool kit", "go south", "back", "items", "quit"}) {
            String[] words = line.split(" ", 2);
            assertEquals(console.step(line), ui.step(new Command(words[0], words.length > 1 ? words[1] : null)));
            assertEquals(console.location(), ui.location());
        }
        assertTrue(ui.finished());
        assertEquals("", ui.step("go south"));
    }
}
