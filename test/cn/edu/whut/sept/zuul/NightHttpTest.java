package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** 从真实 HTTP 入口验证资源、动作与拒绝路径。每个请求提供自己的操作记录。 */
class NightHttpTest {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static HttpServer server;
    private static String origin;

    @BeforeAll
    static void startServer() throws IOException {
        server = Night.start(0);
        origin = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    /** 限定等待时间，避免服务无响应时测试一直挂起。 */
    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(origin + path)).timeout(Duration.ofSeconds(8));
    }

    private HttpResponse<String> send(HttpRequest.Builder builder) throws IOException, InterruptedException {
        return CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder post(String path, String history) {
        return request(path).POST(HttpRequest.BodyPublishers.ofString(history));
    }

    @Test
    void rootServesTheGame() throws Exception {
        HttpResponse<String> page = send(request("/"));
        assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("第十三声铃"));
        assertEquals(send(request("/index.html")).body(), page.body());
        assertEquals("no-store", page.headers().firstValue("Cache-Control").orElseThrow());
    }

    @Test
    void musicIsAudioRatherThanAnHtmlError() throws Exception {
        HttpResponse<byte[]> response = CLIENT.send(
                request("/snow.mp3").build(), HttpResponse.BodyHandlers.ofByteArray());
        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow().startsWith("audio/mpeg"));
        assertTrue(response.body().length > 0);
    }

    @Test
    void unknownResourceIsNotServed() throws Exception {
        assertEquals(404, send(request("/missing.png")).statusCode());
    }

    @Test
    void actionsRequirePost() throws Exception {
        assertEquals(405, send(request("/story")).statusCode());
        assertEquals(405, send(request("/classic")).statusCode());
    }

    @Test
    void sameOriginStoryResumesInTheLab() throws Exception {
        HttpResponse<String> response = send(post("/story", "photo").header("Origin", origin));
        assertEquals(200, response.statusCode());
        assertTrue(response.body().startsWith("lab\n1\nticket\n"));
    }

    @Test
    void differentOriginIsRejected() throws Exception {
        assertEquals(403, send(post("/story", "photo").header("Origin", "https://example.org")).statusCode());
    }

    @Test
    void invalidActionDoesNotBreakNextRequest() throws Exception {
        assertEquals(400, send(post("/story", "photo\nboard")).statusCode());
        assertTrue(send(post("/story", "")).body().startsWith("snow\n"));
    }

    @Test
    void classicUsesTheSameCommandRules() throws Exception {
        String text = send(post("/classic", "go south\ntake book\nitems")).body();
        assertTrue(text.contains("Taken: book"));
        assertTrue(text.contains("Load: 2/5 kg"));
    }

    /** quit 之后的内容不执行，能把请求长度校验与命令语义分开。 */
    @Test
    void acceptsExactly32KiB() throws Exception {
        String body = "quit\n" + " ".repeat(32768 - 5);
        assertEquals(200, send(post("/classic", body)).statusCode());
        assertEquals(413, send(post("/classic", body + " ")).statusCode());
    }

    @Test
    void limitCountsUtf8Bytes() throws Exception {
        String body = "铃".repeat(10923);
        assertEquals(413, send(post("/story", body)).statusCode());
    }
}
