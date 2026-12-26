package com.inventory.biz.domain.demo;

import com.inventory.biz.domain.ledger.InventoryLedgerService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DemoResetService {
    private final JdbcTemplate jdbcTemplate;
    private final InventoryLedgerService ledgerService;

    public DemoResetService(JdbcTemplate jdbcTemplate, InventoryLedgerService ledgerService) {
        this.jdbcTemplate = jdbcTemplate;
        this.ledgerService = ledgerService;
    }

    public void initSchema() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS spu (id BIGINT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(128) NOT NULL, status VARCHAR(16) NOT NULL DEFAULT 'ON_SALE')");
        runSchema();
    }

    public void runSchema() {
        String[] sqls = schemaSql().split(";");
        for (String sql : sqls) {
            String trimmed = sql.trim();
            if (!trimmed.isEmpty()) {
                jdbcTemplate.execute(trimmed);
            }
        }
    }

    @Transactional
    public void seedIfEmpty() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM sku", Integer.class);
        if (count != null && count > 0) {
            return;
        }
        resetCatalog();
    }

    @Transactional
    public void reset() {
        jdbcTemplate.update("DELETE FROM inventory_ledger");
        jdbcTemplate.update("DELETE FROM operation_step");
        jdbcTemplate.update("DELETE FROM replenish_suggestion_item");
        jdbcTemplate.update("DELETE FROM replenish_suggestion");
        jdbcTemplate.update("DELETE FROM sku_sales_daily");
        jdbcTemplate.update("DELETE FROM sku_stock");
        jdbcTemplate.update("DELETE FROM sku");
        jdbcTemplate.update("DELETE FROM spu");
        resetCatalog();
    }

    private void resetCatalog() {
        for (SeedSku seed : SeedSku.all()) {
            Long spuId = findOrCreateSpu(seed.spuName);
            jdbcTemplate.update("INSERT INTO sku(spu_id, sku_code, spec, status) VALUES (?,?,?, 'ON_SALE')",
                    spuId, seed.skuCode, seed.spec);
            Long skuId = jdbcTemplate.queryForObject("SELECT id FROM sku WHERE sku_code = ?", Long.class, seed.skuCode);
            jdbcTemplate.update("INSERT INTO sku_stock(sku_id, sellable_qty, version, updated_at) VALUES (?,?,0,NOW())",
                    skuId, seed.stock);
            writeSales(skuId, seed.sales7d);
            ledgerService.write(skuId, seed.skuCode, "INIT", 0, seed.stock, seed.stock, null, null, "SEED");
        }
    }

    private Long findOrCreateSpu(String name) {
        List<Long> ids = jdbcTemplate.query("SELECT id FROM spu WHERE name = ?", (rs, i) -> rs.getLong(1), name);
        if (!ids.isEmpty()) {
            return ids.get(0);
        }
        jdbcTemplate.update("INSERT INTO spu(name, status) VALUES (?, 'ON_SALE')", name);
        return jdbcTemplate.queryForObject("SELECT id FROM spu WHERE name = ?", Long.class, name);
    }

    private void writeSales(Long skuId, int sales7d) {
        int[] last7 = splitSales(sales7d);
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 30; i++) {
            LocalDate date = today.minusDays(i);
            int qty = last7[i % 7];
            jdbcTemplate.update("INSERT INTO sku_sales_daily(sku_id, sale_date, sold_qty) VALUES (?,?,?)",
                    skuId, date, qty);
        }
    }

    static int[] splitSales(int sales7d) {
        int[] days = new int[7];
        int base = sales7d / 7;
        int remain = sales7d % 7;
        for (int i = 0; i < 7; i++) {
            days[i] = base + (i < remain ? 1 : 0);
        }
        return days;
    }

    private String schemaSql() {
        return """
                CREATE TABLE IF NOT EXISTS spu (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  name VARCHAR(128) NOT NULL,
                  status VARCHAR(16) NOT NULL DEFAULT 'ON_SALE'
                );
                CREATE TABLE IF NOT EXISTS sku (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  spu_id BIGINT NOT NULL,
                  sku_code VARCHAR(64) NOT NULL,
                  spec VARCHAR(128) NOT NULL,
                  status VARCHAR(16) NOT NULL DEFAULT 'ON_SALE',
                  UNIQUE KEY uk_sku_code (sku_code),
                  KEY idx_spu_id (spu_id)
                );
                CREATE TABLE IF NOT EXISTS sku_stock (
                  sku_id BIGINT PRIMARY KEY,
                  sellable_qty INT NOT NULL,
                  version INT NOT NULL DEFAULT 0,
                  updated_at DATETIME NOT NULL
                );
                CREATE TABLE IF NOT EXISTS sku_sales_daily (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  sku_id BIGINT NOT NULL,
                  sale_date DATE NOT NULL,
                  sold_qty INT NOT NULL,
                  UNIQUE KEY uk_sku_date (sku_id, sale_date)
                );
                CREATE TABLE IF NOT EXISTS replenish_suggestion (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  suggestion_no VARCHAR(32) NOT NULL,
                  run_id VARCHAR(64) NULL,
                  conversation_id VARCHAR(64) NULL,
                  source VARCHAR(16) NOT NULL,
                  status VARCHAR(24) NOT NULL,
                  sales_window_days INT NOT NULL,
                  top_n INT NOT NULL,
                  cover_days INT NOT NULL,
                  payload_json JSON NOT NULL,
                  created_at DATETIME NOT NULL,
                  confirmed_at DATETIME NULL,
                  cancelled_at DATETIME NULL,
                  UNIQUE KEY uk_suggestion_no (suggestion_no),
                  KEY idx_status_created (status, created_at)
                );
                CREATE TABLE IF NOT EXISTS replenish_suggestion_item (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  suggestion_id BIGINT NOT NULL,
                  sku_id BIGINT NOT NULL,
                  sku_code VARCHAR(64) NOT NULL,
                  sales_qty INT NOT NULL,
                  avg_daily_sales DECIMAL(10,2) NOT NULL,
                  stock_before INT NOT NULL,
                  cover_days_before DECIMAL(10,1) NOT NULL,
                  suggest_qty INT NOT NULL,
                  stock_after_expected INT NOT NULL,
                  KEY idx_suggestion_id (suggestion_id)
                );
                CREATE TABLE IF NOT EXISTS operation_step (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  step_id VARCHAR(64) NOT NULL,
                  suggestion_no VARCHAR(32) NOT NULL,
                  idempotency_key VARCHAR(128) NOT NULL,
                  status VARCHAR(16) NOT NULL,
                  request_json JSON NOT NULL,
                  result_json JSON NULL,
                  created_at DATETIME NOT NULL,
                  finished_at DATETIME NULL,
                  UNIQUE KEY uk_step_id (step_id),
                  UNIQUE KEY uk_idempotency_key (idempotency_key),
                  KEY idx_suggestion_no (suggestion_no)
                );
                CREATE TABLE IF NOT EXISTS inventory_ledger (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  ledger_no VARCHAR(32) NOT NULL,
                  sku_id BIGINT NOT NULL,
                  sku_code VARCHAR(64) NOT NULL,
                  change_type VARCHAR(16) NOT NULL,
                  qty_before INT NOT NULL,
                  qty_delta INT NOT NULL,
                  qty_after INT NOT NULL,
                  suggestion_no VARCHAR(32) NULL,
                  step_id VARCHAR(64) NULL,
                  source VARCHAR(16) NOT NULL,
                  created_at DATETIME NOT NULL,
                  UNIQUE KEY uk_ledger_no (ledger_no),
                  UNIQUE KEY uk_replenish_once (suggestion_no, sku_id, change_type),
                  KEY idx_sku_created (sku_code, created_at)
                )
                """;
    }

    public record SeedSku(String skuCode, String spuName, String spec, int sales7d, int stock) {
        static List<SeedSku> all() {
            return List.of(
                    new SeedSku("TEE-WHITE-M", "纯棉短袖 T 恤", "白色 / M", 70, 18),
                    new SeedSku("TEE-BLACK-L", "纯棉短袖 T 恤", "黑色 / L", 63, 20),
                    new SeedSku("HOODIE-GREY-L", "连帽卫衣", "灰色 / L", 56, 12),
                    new SeedSku("JEANS-BLUE-32", "直筒牛仔裤", "蓝色 / 32", 49, 80),
                    new SeedSku("SHOES-WHITE-42", "小白鞋", "白色 / 42", 45, 90),
                    new SeedSku("BAG-BLACK", "帆布托特包", "黑色", 42, 70),
                    new SeedSku("HAT-BEIGE", "棒球帽", "米色", 8, 2),
                    new SeedSku("SOCKS-WHITE", "运动袜", "白色", 6, 1),
                    new SeedSku("BELT-BROWN", "皮带", "棕色", 5, 0),
                    new SeedSku("MUG-WHITE", "陶瓷杯", "白色", 0, 15),
                    new SeedSku("NOTE-A5", "笔记本", "A5", 0, 0),
                    new SeedSku("TEE-WHITE-L", "纯棉短袖 T 恤", "白色 / L", 28, 40),
                    new SeedSku("TEE-BLACK-M", "纯棉短袖 T 恤", "黑色 / M", 24, 36),
                    new SeedSku("PANTS-KHAKI-31", "休闲裤", "卡其 / 31", 21, 30),
                    new SeedSku("SHOES-BLACK-41", "小白鞋", "黑色 / 41", 18, 22),
                    new SeedSku("SCARF-GREY", "围巾", "灰色", 14, 16)
            );
        }
    }
}
