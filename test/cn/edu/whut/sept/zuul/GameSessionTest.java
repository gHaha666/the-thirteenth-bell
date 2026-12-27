package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** 两条输入路径必须共用相同的规则。 */
class GameSessionTest {
    @Test
    void separatePlayersCanPickUpTheSameBook() {
        GameSession first = new GameSession(new Random(2));
        GameSession second = new GameSession(new Random(2));
        first.step("go south");
        first.step("take book");
        assertTrue(second.location().contains("outside"));
        second.step("go south");
        assertTrue(second.step("take book").contains("Taken: book"));
    }

    @Test
    void invalidDirectionDoesNotAddHistory() {
        GameSession game = new GameSession(new Random(2));
        String start = game.location();
        game.step("go south");
        game.step("go south extra");
        game.step("back");
        assertEquals(start, game.location());
    }

    @Test
    void cannotRestartWithAnAlreadyParsedCommand() {
        GameSession game = new GameSession(new Random(2));
        String start = game.location();
        game.step("quit");
        assertEquals("", game.step(new Command("go", "south")));
        assertEquals(start, game.location());
    }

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
