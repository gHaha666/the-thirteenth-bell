package cn.edu.whut.sept.zuul;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Random;

/** 仅在回环地址提供随包资源和操作记录重放服务。 */
public final class Night {
    /** 防止通过任意路径访问其他资源。 */
    private static final Map<String, String> TYPES = Map.of(
            "/snow.mp3", "audio/mpeg",
            "/index.html", "text/html", "/night.js", "text/javascript", "/night.css", "text/css",
            "/campus.png", "image/png", "/rooms.png", "image/png", "/station.png", "image/png");

    /** 工具类无需实例。 */
    private Night() {
    }

    /**
     * 启动本机游戏。
     * @param args 可选 --quiet 禁止自动启动浏览器
     * @throws IOException 端口占用或浏览器启动失败
     */
    public static void main(String[] args) throws IOException {
        start(18747);
        URI uri = URI.create("http://127.0.0.1:18747/");
        System.out.println("The Thirteenth Bell  " + uri + "   Ctrl+C to stop");
        if (args.length == 0 && Desktop.isDesktopSupported()
                && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(uri);
        }
    }

    /**
     * 只监听本机。测试传入 0，让系统分配空闲端口，避免占用正在游戏的窗口。
     * @param port 监听端口，0 表示由系统选择
     * @return 已启动的服务，调用方负责在结束时停止
     * @throws IOException 地址无法绑定时抛出
     */
    static HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", Night::serve);
        server.start();
        return server;
    }

    /**
     * 每次从操作序列重算，避免标签页之间共享玩家。
     * @param path 已由请求处理器确认的 /classic 或 /story
     * @param body 以换行分隔的操作
     * @return 经典模式的终端记录或故事的九行快照
     * @throws IllegalArgumentException 故事中出现当前不可执行的动作
     */
    static String replay(String path, String body) {
        if (path.equals("/classic")) {
            // 重放时要抽到相同的饼干位置和传送落点，不能每次按系统时间重新抽取。
            GameSession game = new GameSession(new Random(2));
            StringBuilder text = new StringBuilder(game.location()).append("\n");
            for (String line : body.lines().toArray(String[]::new)) {
                text.append("> ").append(line).append("\n").append(game.step(line));
                if (game.finished()) {
                    text.append("Good bye.");
                    break;
                }
            }
            return text.toString();
        }
        Story game = new Story();
        body.lines().forEach(game::act);
        return game.snapshot();
    }

    /**
     * 处理资源与游戏请求，不接受跨站提交。
     * @param request 本机请求
     * @throws IOException 读写失败
     */
    private static void serve(HttpExchange request) throws IOException {
        try {
            String path = request.getRequestURI().getPath();
            String origin = request.getRequestHeaders().getFirst("Origin");
            String host = "127.0.0.1:" + request.getLocalAddress().getPort();
            if (!host.equals(request.getRequestHeaders().getFirst("Host"))
                    || origin != null && !("http://" + host).equals(origin)) {
                request.sendResponseHeaders(403, -1);
                return;
            }
            byte[] bytes;
            String type;
            if (path.equals("/story") || path.equals("/classic")) {
                if (!request.getRequestMethod().equals("POST")) {
                    request.sendResponseHeaders(405, -1);
                    return;
                }
                // 多读一个字节才能区分恰好 32 KiB 和被截断的记录。
                byte[] input = request.getRequestBody().readNBytes(32769);
                if (input.length > 32768) {
                    request.sendResponseHeaders(413, -1);
                    return;
                }
                try {
                    bytes = replay(path, new String(input, StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8);
                } catch (IllegalArgumentException badAction) {
                    request.sendResponseHeaders(400, -1);
                    return;
                }
                type = "text/plain";
            } else {
                if (path.equals("/")) {
                    path = "/index.html";
                }
                type = TYPES.get(path);
                if (type == null) {
                    request.sendResponseHeaders(404, -1);
                    return;
                }
                try (InputStream resource = Night.class.getResourceAsStream("/web" + path)) {
                    bytes = resource.readAllBytes();
                }
            }
            request.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
            request.getResponseHeaders().set("Cache-Control", "no-store");
            request.getResponseHeaders().set("X-Frame-Options", "DENY");
            request.sendResponseHeaders(200, bytes.length);
            try (OutputStream response = request.getResponseBody()) {
                response.write(bytes);
            }
        } finally {
            request.close();
        }
    }
}
