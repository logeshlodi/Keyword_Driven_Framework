package io.github.logeshlodi.keyworddriven.practice;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * Serves the Practice HRM pages from {@code src/main/resources/practice-site} on this machine.
 *
 * <p>Why: public demo sites change their pages, slow down or go offline, and CI should not fail
 * because of someone else's server. The JDK's built-in HTTP server needs no extra dependency.
 * It listens on the loopback address only, on a free port chosen by the operating system.
 */
public final class PracticeSite implements AutoCloseable {

    private static final String ROOT = "/practice-site";
    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8");

    private final HttpServer server;

    private PracticeSite(HttpServer server) {
        this.server = server;
    }

    /** Starts the site on a free port. */
    public static PracticeSite start() {
        return start(0);
    }

    public static PracticeSite start(int port) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
            server.createContext("/", PracticeSite::serve);
            server.start();
            return new PracticeSite(server);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not start the practice site", e);
        }
    }

    /** For example {@code http://127.0.0.1:53817}; sheets use it as {@code ${baseUrl}}. */
    public String baseUrl() {
        return "http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort();
    }

    private static void serve(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }
            if (path.contains("..") || !"GET".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(400, -1);
                return;
            }
            try (InputStream page = PracticeSite.class.getResourceAsStream(ROOT + path)) {
                if (page == null) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }
                byte[] body = page.readAllBytes();
                String extension = path.substring(path.lastIndexOf('.') + 1);
                exchange.getResponseHeaders().set("Content-Type",
                        TYPES.getOrDefault(extension, "application/octet-stream"));
                exchange.sendResponseHeaders(200, body.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(body);
                }
            }
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }

    /** Keeps the site running for manual practice: {@code ./mvnw compile exec:java -Dexec.mainClass=...}. */
    public static void main(String[] args) throws InterruptedException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        PracticeSite site = start(port);
        System.out.println("Practice HRM is running at " + site.baseUrl() + "/login.html (Ctrl+C to stop)");
        Thread.currentThread().join();
    }
}
