package com.inventory.inspect;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.connection.DataType;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class InspectService {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int DEFAULT_LIMIT = 300;

    private final JdbcTemplate jdbcTemplate;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public InspectService(JdbcTemplate jdbcTemplate, StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> snapshot(String conversationId) {
        String cid = conversationId == null || conversationId.isBlank() ? "c_10001_demo" : conversationId;
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("generatedAt", LocalDateTime.now().format(TIME));
        data.put("conversationId", cid);
        data.put("tables", tables());
        data.put("redis", redis());
        data.put("timeline", timeline(cid));
        return data;
    }

    public List<Map<String, Object>> tables() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (TableCatalog.TableMeta meta : TableCatalog.TABLES) {
            list.add(table(meta.name(), DEFAULT_LIMIT));
        }
        return list;
    }

    public Map<String, Object> table(String name, Integer limit) {
        TableCatalog.TableMeta meta = TableCatalog.require(name);
        int size = limit == null || limit <= 0 ? DEFAULT_LIMIT : Math.min(limit, 1000);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", meta.name());
        data.put("group", meta.group());
        data.put("label", meta.label());
        try {
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM `" + meta.name() + "`", Integer.class);
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT * FROM `" + meta.name() + "` ORDER BY 1 DESC LIMIT " + size
            );
            data.put("exists", true);
            data.put("count", count == null ? 0 : count);
            data.put("rows", normalizeRows(rows));
            data.put("error", null);
        } catch (Exception ex) {
            data.put("exists", false);
            data.put("count", 0);
            data.put("rows", List.of());
            data.put("error", ex.getMessage());
        }
        return data;
    }

    public Map<String, Object> redis() {
        Map<String, Object> data = new LinkedHashMap<>();
        List<Map<String, Object>> keys = new ArrayList<>();
        try {
            ScanOptions options = ScanOptions.scanOptions().match("stock_agent:*").count(100).build();
            try (Cursor<String> cursor = redisTemplate.scan(options)) {
                while (cursor.hasNext()) {
                    keys.add(redisKey(cursor.next()));
                }
            }
            data.put("ok", true);
            data.put("error", null);
        } catch (Exception ex) {
            data.put("ok", false);
            data.put("error", ex.getMessage());
        }
        keys.sort((a, b) -> String.valueOf(a.get("key")).compareTo(String.valueOf(b.get("key"))));
        data.put("keys", keys);
        return data;
    }

    public Map<String, Object> timeline(String conversationId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("conversation", firstOrNull(safeQuery("SELECT * FROM conversation WHERE conversation_id = ?", conversationId)));
        data.put("runs", safeQuery("SELECT * FROM run_record WHERE conversation_id = ? ORDER BY created_at DESC LIMIT 20", conversationId));
        data.put("messages", safeQuery("SELECT * FROM chat_message WHERE conversation_id = ? ORDER BY id DESC LIMIT 40", conversationId));
        data.put("steps", safeQuery("SELECT * FROM run_step WHERE conversation_id = ? ORDER BY id DESC LIMIT 80", conversationId));
        data.put("events", redisEvents(conversationId));
        data.put("runtime", redisRuntime(conversationId));
        return data;
    }

    private Map<String, Object> redisKey(String key) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("key", key);
        DataType type = redisTemplate.type(key);
        item.put("type", type == null ? "none" : type.code());
        Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        item.put("ttlSeconds", ttl);
        if (type == DataType.HASH) {
            item.put("value", redisTemplate.opsForHash().entries(key));
        } else if (type == DataType.STREAM) {
            item.put("value", readStream(key));
        } else if (type == DataType.STRING) {
            item.put("value", redisTemplate.opsForValue().get(key));
        } else {
            item.put("value", null);
        }
        return item;
    }

    private List<Map<String, Object>> redisEvents(String conversationId) {
        try {
            return readStream("stock_agent:v1:" + conversationId + ":events");
        } catch (Exception ex) {
            return List.of();
        }
    }

    private Map<String, Object> redisRuntime(String conversationId) {
        try {
            Map<Object, Object> raw = redisTemplate.opsForHash().entries("stock_agent:v1:" + conversationId + ":runtime");
            Map<String, Object> data = new LinkedHashMap<>();
            raw.forEach((k, v) -> data.put(String.valueOf(k), v));
            return data;
        } catch (Exception ex) {
            return Map.of();
        }
    }

    private List<Map<String, Object>> readStream(String key) {
        List<MapRecord<String, Object, Object>> records = redisTemplate.opsForStream().range(key, org.springframework.data.domain.Range.unbounded());
        List<Map<String, Object>> events = new ArrayList<>();
        if (records == null) {
            return events;
        }
        for (MapRecord<String, Object, Object> record : records) {
            Map<String, Object> event = new LinkedHashMap<>();
            event.put("cursor", record.getId().getValue());
            record.getValue().forEach((k, v) -> event.put(String.valueOf(k), parseMaybeJson(v)));
            events.add(event);
        }
        return events;
    }

    private List<Map<String, Object>> safeQuery(String sql, Object... args) {
        try {
            return normalizeRows(jdbcTemplate.queryForList(sql, args));
        } catch (Exception ex) {
            return List.of();
        }
    }

    private Map<String, Object> firstOrNull(List<Map<String, Object>> rows) {
        return rows == null || rows.isEmpty() ? null : rows.get(0);
    }

    private List<Map<String, Object>> normalizeRows(List<Map<String, Object>> rows) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            row.forEach((key, value) -> item.put(key, normalize(value)));
            list.add(item);
        }
        return list;
    }

    private Object normalize(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime().format(TIME);
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime.format(TIME);
        }
        if (value instanceof LocalDate date) {
            return date.toString();
        }
        if (value instanceof byte[] bytes) {
            return parseMaybeJson(new String(bytes));
        }
        if (value instanceof String text) {
            return parseMaybeJson(text);
        }
        return value;
    }

    private Object parseMaybeJson(Object value) {
        if (!(value instanceof String text)) {
            return value;
        }
        String trimmed = text.trim();
        if (!(trimmed.startsWith("{") || trimmed.startsWith("["))) {
            return text;
        }
        try {
            JsonNode node = objectMapper.readTree(trimmed);
            return objectMapper.convertValue(node, Object.class);
        } catch (Exception ex) {
            return text;
        }
    }
}
