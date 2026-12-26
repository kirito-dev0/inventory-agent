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
);
