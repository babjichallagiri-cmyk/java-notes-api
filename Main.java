import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class Main {
    private static final Map<Integer, String> NOTES = new ConcurrentHashMap<>();
    private static final AtomicInteger IDS = new AtomicInteger();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/notes", Main::handle);
        server.start();
        System.out.println("Notes API running on http://localhost:8080/notes");
    }

    static void handle(HttpExchange ex) throws IOException {
        String[] parts = ex.getRequestURI().getPath().split("/");
        String method = ex.getRequestMethod();
        try {
            if (parts.length == 2 && method.equals("GET")) {
                String json = new TreeMap<>(NOTES).entrySet().stream()
                    .map(e -> "{\"id\":" + e.getKey() + ",\"text\":\"" + esc(e.getValue()) + "\"}")
                    .collect(Collectors.joining(",", "[", "]"));
                send(ex, 200, json);
            } else if (parts.length == 2 && method.equals("POST")) {
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).trim();
                if (body.isEmpty()) { send(ex, 400, "{\"error\":\"empty body\"}"); return; }
                int id = IDS.incrementAndGet();
                NOTES.put(id, body);
                send(ex, 201, "{\"id\":" + id + "}");
            } else if (parts.length == 3 && method.equals("DELETE")) {
                boolean removed = NOTES.remove(Integer.parseInt(parts[2])) != null;
                send(ex, removed ? 200 : 404, removed ? "{\"deleted\":true}" : "{\"error\":\"not found\"}");
            } else {
                send(ex, 405, "{\"error\":\"unsupported\"}");
            }
        } catch (NumberFormatException e) {
            send(ex, 400, "{\"error\":\"bad id\"}");
        }
    }

    static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    static void send(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }
}
