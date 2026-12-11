package org.gawainli.csnp.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.gawainli.csnp.entity.Env;
import org.gawainli.csnp.util.JsonReporter;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 轻量级Web服务器，用于提供膜计算仿真可视化仪表板
 */
public class DashboardServer {

    private final HttpServer server;
    private final Env env;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public DashboardServer(Env env, int port) throws IOException {
        this.env = env;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);

        // API endpoints
        server.createContext("/api/system", this::handleSystemApi);
        server.createContext("/api/simulation", this::handleSimulationApi);
        server.createContext("/api/summary", this::handleSummaryApi);

        // Static file serving
        server.createContext("/", this::handleStaticFiles);

        server.setExecutor(null);
    }

    public void start() {
        server.start();
        System.out.println("========================================");
        System.out.println("  膜计算仿真可视化仪表板已启动");
        System.out.println("  访问地址: http://localhost:" + server.getAddress().getPort());
        System.out.println("========================================");
    }

    public void stop() {
        server.stop(0);
    }

    private void handleSystemApi(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed");
            return;
        }
        Map<String, Object> structure = JsonReporter.getSystemStructure(env);
        sendJsonResponse(exchange, 200, gson.toJson(structure));
    }

    private void handleSimulationApi(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed");
            return;
        }
        JsonReporter reporter = env.getJsonReporter();
        if (reporter == null) {
            sendJsonResponse(exchange, 404, "{\"error\":\"No simulation data available\"}");
            return;
        }
        sendJsonResponse(exchange, 200, reporter.toJson());
    }

    private void handleSummaryApi(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed");
            return;
        }
        JsonReporter reporter = env.getJsonReporter();
        if (reporter == null) {
            sendJsonResponse(exchange, 404, "{\"error\":\"No simulation data available\"}");
            return;
        }
        sendJsonResponse(exchange, 200, gson.toJson(reporter.getSummary()));
    }

    private void handleStaticFiles(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/overview.html";
        }

        // Determine content type
        String contentType = getContentType(path);

        // Try to load from classpath
        String resourcePath = "web" + path;
        InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath);

        if (is == null) {
            sendResponse(exchange, 404, "File not found: " + path);
            return;
        }

        byte[] bytes = is.readAllBytes();
        is.close();

        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private void sendJsonResponse(HttpExchange exchange, int code, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(code, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private void sendResponse(HttpExchange exchange, int code, String message) throws IOException {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(code, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private String getContentType(String path) {
        if (path.endsWith(".html")) return "text/html";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".json")) return "application/json";
        if (path.endsWith(".svg")) return "image/svg+xml";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".ico")) return "image/x-icon";
        return "text/plain";
    }
}

