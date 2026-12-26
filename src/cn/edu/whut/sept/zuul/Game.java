package cn.edu.whut.sept.zuul;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Random;
import java.util.Scanner;

/**
 * 将标准输入输出连接到游戏会话。
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game {
    /** 经典模式的游戏会话。 */
    private final GameSession session;
    /** 本局输入。 */
    private final Scanner input;
    /** 本局输出。 */
    private final PrintStream out;

    /** 使用控制台开始一局。 */
    public Game() {
        this(System.in, System.out);
    }

    /**
     * 由调用方管理两个流的生命周期。
     * @param input 输入流
     * @param out 输出流
     */
    public Game(InputStream input, PrintStream out) {
        this(input, out, new Random());
    }

    /**
     * 指定随机源以便重放同一局游戏。
     * @param input 输入流
     * @param out 输出流
     * @param random 随机源
     */
    public Game(InputStream input, PrintStream out, Random random) {
        this.input = new Scanner(input);
        this.out = out;
        session = new GameSession(random);
    }

    /** 逐行分派，输入结束时正常退出。 */
    public void play() {
        out.println("Welcome to the World of Zuul!");
        out.println("Type 'help' if you need help.");
        out.println(session.location());
        while (!session.finished()) {
            out.print("> ");
            out.flush();
            if (!input.hasNextLine()) {
                break;
            }
            out.print(session.step(input.nextLine()));
        }
        out.println("Thank you for playing.  Good bye.");
    }
}
