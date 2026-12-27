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
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 18747), 0);
        server.createContext("/", Night::serve);
        server.start();
        URI uri = URI.create("http://127.0.0.1:18747/");
        System.out.println("The Thirteenth Bell  " + uri + "   Ctrl+C to stop");
        if (args.length == 0 && Desktop.isDesktopSupported()
                && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(uri);
        }
    }

    /**
     * 每次从操作序列重算，避免标签页之间共享玩家。
     * @param path 模式
     * @param body 以换行分隔的操作
     * @return 当前状态
     */
    static String replay(String path, String body) {
        if (path.equals("/classic")) {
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
            if (!"127.0.0.1:18747".equals(request.getRequestHeaders().getFirst("Host"))
                    || origin != null && !"http://127.0.0.1:18747".equals(origin)) {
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
