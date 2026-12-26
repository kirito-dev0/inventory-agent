package com.inventory.agent.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.agent.runtime.AgentException;
import com.inventory.agent.runtime.RunTraceService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class BizMcpClient {
    private final String baseUrl;
    private final String token;
    private final ObjectMapper objectMapper;
    private final RunTraceService runTraceService;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final AtomicInteger idSeq = new AtomicInteger(1);
    private volatile boolean initialized;

    public BizMcpClient(@Value("${mcp.biz-base-url}") String baseUrl,
                        @Value("${mcp.internal-token}") String token,
                        ObjectMapper objectMapper,
                        RunTraceService runTraceService) {
        this.baseUrl = baseUrl;
        this.token = token;
        this.objectMapper = objectMapper;
        this.runTraceService = runTraceService;
    }

    public JsonNode callTool(String name, Map<String, Object> arguments) {
        ensureInit();
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("name", name);
        params.put("arguments", arguments == null ? Map.of() : arguments);
        try {
            JsonNode result = rpc("tools/call", params);
            JsonNode content = result.path("content");
            JsonNode parsed = result;
            if (content.isArray() && content.size() > 0) {
                String text = content.get(0).path("text").asText();
                try {
                    parsed = objectMapper.readTree(text);
                } catch (Exception ex) {
                    throw new AgentException("INVALID_PARAM", "MCP 返回无法解析");
                }
            }
            recordMcp(name, arguments, parsed, null);
            return parsed;
        } catch (RuntimeException ex) {
            recordMcp(name, arguments, null, ex.getMessage());
            throw ex;
        }
    }

    private void recordMcp(String name, Map<String, Object> arguments, JsonNode result, String error) {
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("tool", name);
        detail.put("arguments", arguments == null ? Map.of() : arguments);
        detail.put("result", result);
        detail.put("error", error);
        runTraceService.record("MCP", "调用业务 MCP：" + name, detail);
    }

    public JsonNode listTools() {
        ensureInit();
        return rpc("tools/list", Map.of());
    }

    private void ensureInit() {
        if (initialized) {
            return;
        }
        synchronized (this) {
            if (!initialized) {
                rpc("initialize", Map.of(
                        "protocolVersion", "2024-11-05",
                        "capabilities", Map.of(),
                        "clientInfo", Map.of("name", "inventory-agent", "version", "1.0.0")
                ));
                initialized = true;
            }
        }
    }

    private JsonNode rpc(String method, Map<String, Object> params) {
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("jsonrpc", "2.0");
            body.put("id", idSeq.getAndIncrement());
            body.put("method", method);
            body.put("params", params);
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("X-Internal-Token", token)
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 401) {
                throw new AgentException("MCP_UNAUTHORIZED", "MCP 令牌无效");
            }
            JsonNode root = objectMapper.readTree(response.body());
            if (root.has("error")) {
                throw new AgentException("INVALID_PARAM", root.path("error").path("message").asText());
            }
            return root.path("result");
        } catch (AgentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AgentException("LLM_UNAVAILABLE", "业务 MCP 调用失败: " + ex.getMessage());
        }
    }
}
