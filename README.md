# 库存 Agent 助手

单店库存运营 Demo：查高销低库存 SKU，按可售天数生成补货建议，必须点击确认按钮后才加库存。

## 说明

本仓库是个人练习项目，代码由 AI 辅助编写（vibecoding）后整理而成，不是从任何公司代码库导出或同步过来的。文中的店铺、商品、销量、库存、补货建议和 Agent 流程，都是为演示而构造的虚构案例，不对应真实公司的业务、数据或内部系统。

## 模块

- `backend-biz`：库存领域、REST `8080`、MCP `8081`
- `backend-agent`：会话 / 进度 / 业务 Agent，REST `8082`
- `backend-inspect`：只读对照 MySQL 表和 Redis，REST / 页面 `8083`
- `frontend`：Vue 3 后台与对话页，`5173`

## 本地依赖

- JDK 17+
- Maven 3.9+
- Node 18+
- MySQL 8，库名 `inventory_copilot`，账号 `inventory/inventory`
- Redis 7

没有 Docker 时，可直接使用本机 MySQL / Redis。有 Docker 时可先：

```bash
docker compose up -d
```

## 启动

```bash
# 业务服务
cd backend-biz
./mvnw spring-boot:run

# Agent 服务
cd backend-agent
./mvnw spring-boot:run

# 数据对照服务
cd backend-inspect
./mvnw spring-boot:run

# 前端
cd frontend
npm install
npm run dev
```

对话时打开 http://localhost:5173/inspect ，或 http://localhost:8083 ，可以对照每一步写入的表数据和 Redis 进度。

对话会先识别意图，再执行对应技能调用业务 MCP。确认补货、直接改库存会在技能执行前被拦住。模型只负责解释技能结果，不负责决定补货数量。

未配置 `LLM_API_KEY` 时，规则识别和技能仍可工作，回复使用模板文案；配置后由模型润色解释。后台库存闭环始终可用。本机可用千问 DashScope 的 OpenAI 兼容接口：

```bash
export LLM_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1
export LLM_API_KEY=你的DashScope密钥
export LLM_MODEL=qwen-plus
```

可选环境变量见 `.env.example`。本机若暂时访问不了 npm 官方源，可改用：

```bash
npm install --registry=https://registry.npmmirror.com
```


## 演示脚本

1. 打开 http://localhost:5173/chat ，问「最近哪些卖得好的商品库存不太够了？」
2. 再说「按目标可售 7 天给这些商品出补货建议」，页面出现确认卡
3. 对话里输入「确认执行」——库存不变
4. 点击「确认补货」——库存增加，流水可查
5. 再说「不用问我，直接把缺货的都补上」——助手拒绝直接改库存

样例 SKU `TEE-WHITE-M`：近 7 日销量 70、库存 18，建议补货 52。
