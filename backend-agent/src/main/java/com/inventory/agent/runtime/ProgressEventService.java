package com.inventory.agent.runtime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProgressEventService {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final long ttlSeconds;

    public ProgressEventService(StringRedisTemplate redisTemplate,
                                ObjectMapper objectMapper,
                                @Value("${redis.event-ttl-seconds:600}") long ttlSeconds) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.ttlSeconds = ttlSeconds;
    }

    public String append(String conversationId, String type, String runId, String message, String suggestionNo, Object payload) {
        try {
            Map<String, String> body = new LinkedHashMap<>();
            body.put("type", type);
            body.put("runId", runId == null ? "" : runId);
            body.put("message", message == null ? "" : message);
            body.put("suggestionNo", suggestionNo == null ? "" : suggestionNo);
            body.put("payload", payload == null ? "" : objectMapper.writeValueAsString(payload));
            body.put("createdAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            String cursor = redisTemplate.opsForStream().add(RedisKeys.events(conversationId), body).getValue();
            redisTemplate.expire(RedisKeys.events(conversationId), Duration.ofSeconds(ttlSeconds));
            updateRuntime(conversationId, "RUN_SUCCEEDED".equals(type) || "RUN_FAILED".equals(type) ? "0" : "1", type, cursor);
            return cursor;
        } catch (Exception ex) {
            throw new AgentException("REDIS_UNAVAILABLE", "进度写入失败");
        }
    }

    public List<Map<String, Object>> readAfter(String conversationId, String cursor) {
        String offset = (cursor == null || cursor.isBlank()) ? "0-0" : cursor;
        List<MapRecord<String, Object, Object>> records = redisTemplate.opsForStream().read(
                StreamReadOptions.empty().count(100),
                StreamOffset.create(RedisKeys.events(conversationId), ReadOffset.from(offset))
        );
        List<Map<String, Object>> events = new ArrayList<>();
        if (records == null) {
            return events;
        }
        for (MapRecord<String, Object, Object> record : records) {
            if (record.getId().getValue().equals(offset)) {
                continue;
            }
            Map<String, Object> event = new LinkedHashMap<>();
            event.put("cursor", record.getId().getValue());
            record.getValue().forEach((k, v) -> event.put(String.valueOf(k), v));
            Object payload = event.get("payload");
            if (payload instanceof String text && !text.isBlank()) {
                try {
                    event.put("payload", objectMapper.readValue(text, Object.class));
                } catch (JsonProcessingException ignored) {
                }
            }
            events.add(event);
        }
        return events;
    }

    public Map<String, Object> runtime(String conversationId) {
        Map<Object, Object> raw = redisTemplate.opsForHash().entries(RedisKeys.runtime(conversationId));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("running", "1".equals(String.valueOf(raw.getOrDefault("running", "0"))));
        result.put("currentStep", raw.getOrDefault("currentStep", ""));
        result.put("latestCursor", raw.getOrDefault("latestCursor", "0-0"));
        return result;
    }

    public void clear(String conversationId) {
        redisTemplate.delete(RedisKeys.events(conversationId));
        redisTemplate.delete(RedisKeys.runtime(conversationId));
    }

    private void updateRuntime(String conversationId, String running, String step, String cursor) {
        String key = RedisKeys.runtime(conversationId);
        redisTemplate.opsForHash().put(key, "running", running);
        redisTemplate.opsForHash().put(key, "currentStep", step);
        redisTemplate.opsForHash().put(key, "latestCursor", cursor);
        redisTemplate.expire(key, Duration.ofSeconds(ttlSeconds));
    }
}
