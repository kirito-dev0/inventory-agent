package com.inventory.biz.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.biz.domain.BizException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class McpServerConfig {
    private final InventoryMcpTools tools;
    private final ObjectMapper objectMapper;
    private final int port;
    private final String token;
    private HttpServer server;

    public McpServerConfig(InventoryMcpTools tools,
                           ObjectMapper objectMapper,
                           @Value("${mcp.port:8081}") int port,
                           @Value("${mcp.internal-token:dev-mcp-token}") String token) {
        this.tools = tools;
        this.objectMapper = objectMapper;
        this.port = port;
        this.token = token;
    }

    @PostConstruct
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/mcp", this::handle);
        server.start();
    }

    @PreDestroy
    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            write(exchange, 405, Map.of("error", "method not allowed"));
            return;
        }
        String header = exchange.getRequestHeaders().getFirst("X-Internal-Token");
        if (token != null && !token.isBlank() && !token.equals(header)) {
            write(exchange, 401, rpcError(null, -32001, "MCP_UNAUTHORIZED"));
            return;
        }
        JsonNode request = objectMapper.readTree(exchange.getRequestBody());
        Object id = request.has("id") && !request.get("id").isNull() ? objectMapper.convertValue(request.get("id"), Object.class) : null;
        String method = request.path("method").asText();
        try {
            Object result = switch (method) {
                case "initialize" -> Map.of(
                        "protocolVersion", "2024-11-05",
                        "capabilities", Map.of("tools", Map.of()),
                        "serverInfo", Map.of("name", "inventory-biz", "version", "1.0.0")
                );
                case "notifications/initialized", "ping" -> Map.of();
                case "tools/list" -> Map.of("tools", tools.listTools());
                case "tools/call" -> callTool(request.path("params"));
                default -> throw new IllegalArgumentException("unsupported method: " + method);
            };
            if (id == null) {
                write(exchange, 202, Map.of());
                return;
            }
            write(exchange, 200, rpcResult(id, result));
        } catch (BizException ex) {
            write(exchange, 200, rpcError(id, -32000, ex.getCode() + ": " + ex.getMessage()));
        } catch (Exception ex) {
            write(exchange, 200, rpcError(id, -32603, ex.getMessage()));
        }
    }

    private Map<String, Object> callTool(JsonNode params) throws Exception {
        String name = params.path("name").asText();
        Map<String, Object> args = params.has("arguments")
                ? objectMapper.convertValue(params.get("arguments"), Map.class)
                : Map.of();
        Object data = tools.call(name, args);
        String text = objectMapper.writeValueAsString(data);
        return Map.of(
                "content", java.util.List.of(Map.of("type", "text", "text", text)),
                "isError", false
        );
    }

    private Map<String, Object> rpcResult(Object id, Object result) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("jsonrpc", "2.0");
        body.put("id", id);
        body.put("result", result);
        return body;
    }

    private Map<String, Object> rpcError(Object id, int code, String message) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("code", code);
        error.put("message", message);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("jsonrpc", "2.0");
        body.put("id", id);
        body.put("error", error);
        return body;
    }

    private void write(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = objectMapper.writeValueAsBytes(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
