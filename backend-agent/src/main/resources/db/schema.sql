CREATE TABLE IF NOT EXISTS conversation (
  conversation_id VARCHAR(64) PRIMARY KEY,
  shop_id VARCHAR(32) NOT NULL,
  uid VARCHAR(64) NOT NULL,
  last_query VARCHAR(1024) NULL,
  last_run_id VARCHAR(64) NULL,
  last_sku_code VARCHAR(64) NULL,
  last_suggestion_no VARCHAR(32) NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_shop_uid (shop_id, uid)
);

CREATE TABLE IF NOT EXISTS run_record (
  run_id VARCHAR(64) PRIMARY KEY,
  conversation_id VARCHAR(64) NOT NULL,
  query_text VARCHAR(1024) NOT NULL,
  status VARCHAR(16) NOT NULL,
  suggestion_no VARCHAR(32) NULL,
  reply_text TEXT NULL,
  created_at DATETIME NOT NULL,
  finished_at DATETIME NULL,
  KEY idx_conversation_created (conversation_id, created_at)
);

CREATE TABLE IF NOT EXISTS chat_message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  conversation_id VARCHAR(64) NOT NULL,
  run_id VARCHAR(64) NOT NULL,
  role VARCHAR(16) NOT NULL,
  content TEXT NOT NULL,
  created_at DATETIME NOT NULL,
  KEY idx_conversation_id (conversation_id, id)
);

CREATE TABLE IF NOT EXISTS run_step (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  conversation_id VARCHAR(64) NOT NULL,
  run_id VARCHAR(64) NOT NULL,
  seq INT NOT NULL,
  step_type VARCHAR(32) NOT NULL,
  title VARCHAR(128) NOT NULL,
  detail_json JSON NULL,
  created_at DATETIME NOT NULL,
  KEY idx_run_seq (run_id, seq),
  KEY idx_conversation_id (conversation_id, id)
);
