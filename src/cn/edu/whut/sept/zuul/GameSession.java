package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.CommandHandler;
import cn.edu.whut.sept.zuul.command.CommandRegistry;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

/** 独立于终端的一局经典游戏，输入命令后返回本步反馈。 */
public final class GameSession {
    /** 识别和执行共用的命令表。 */
    private final CommandRegistry registry = new CommandRegistry();
    /** 单行输入解析器。 */
    private final Parser parser = new Parser(registry);
    /** 本局玩家。 */
    private final Player player;
    /** 退出后不再接受移动。 */
    private boolean closed;

    /**
     * 初始化游戏。
     * @param random 本局随机源
     */
    public GameSession(Random random) {
        player = new Player("Explorer", createRooms(random));
    }

    /**
     * 查看当前位置。
     * @return 房间说明
     */
    public String location() {
        return player.getRoom().getLongDescription();
    }

    /**
     * 检查退出状态。
     * @return 已退出时为真
     */
    public boolean finished() {
        return closed;
    }

    /**
     * 执行一行输入。
     * @param line 原始输入
     * @return 命令反馈
     */
    public String step(String line) {
        return step(parser.parseLine(line));
    }

    /**
     * 执行界面直接提交的命令。
     * @param command 已解析的动作
     * @return 命令反馈
     */
    public String step(Command command) {
        if (closed) {
            return "";
        }
        CommandHandler handler = registry.find(command.getCommandWord());
        if (handler == null) {
            return "I don't know what you mean..." + System.lineSeparator();
        }
        // 处理器仍然写入流。把本步输出收集起来，终端和网页可以各自决定怎样显示。
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            closed = handler.execute(command, player, out);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /**
     * 初始化校园地图。
     * @param random 随机源
     * @return 起点
     */
    private Room createRooms(Random random) {
        Room outside, theater, pub, lab, office;

        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 每条出口只指向一个方向，返程需要单独设置。
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        lab.items().add(new Item("tool kit", "Equipment for repairs", 3));
        lab.items().add(new Item("book", "Java handbook", 2));
        lab.items().add(new Item("key", "Office key", 1));
        pub.items().add(new Item("coffee", "A warm flask", 1));
        List<Room> rooms = List.of(outside, theater, pub, lab, office);
        Room bakery = rooms.get(random.nextInt(rooms.size()));
        bakery.items().add(new Item("cookie", "Magic cookie: eat to carry 5 kg more", 1));
        lab.setExit("south", new TransporterRoom(rooms, random));
        return outside;
    }
}
