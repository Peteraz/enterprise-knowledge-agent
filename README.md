# AI Enterprise Knowledge Hub

企业级 AI 知识库与智能问答工作台。

它不是一个通用 ChatGPT 壳子，而是一个面向企业内部客服、运营、技术支持、产品和研发团队的 AI 工作台：支持知识库上传、RAG 检索、Tool Calling、Agent 推理、会话记忆、可视化前端和 MCP Server。

> 项目中仍保留了一组订单、错误码、退款 SOP 示例工具，用来演示企业业务系统如何接入 Agent。你可以很容易把它替换成 CRM、工单、库存、运维、审批、财务等任何企业内部工具。

## 在线能力一览

| 能力 | 说明 |
|---|---|
| Vue3 Web UI | 登录、聊天、知识库、历史记录、系统监控、设置 |
| JWT 登录 | 用户注册、登录、鉴权、当前用户信息 |
| RAG 知识库 | Markdown/TXT/PDF/DOCX 上传、文本解析、切片、Embedding、ES 向量检索 |
| Agent | 规则优先的意图路由、工具决策、工具调用、知识检索、最终回答 |
| Tool Calling | 示例工具包含 `queryOrder`、`queryErrorCode`、`searchKnowledge` |
| Memory | Redis 短期记忆、MySQL 长期对话记录 |
| Streaming Chat | 前端 SSE 流式显示 Agent 回答 |
| Dashboard | 知识库、文档、Chunk、消息量、Token 估算、趋势图 |
| MCP Server | 将现有工具能力暴露给 MCP Client |

## 技术栈

后端：

- Java 21
- Spring Boot 3.3.5
- Spring AI 1.0.3
- MyBatis Plus
- MySQL 8.4
- Redis 7.2
- Elasticsearch 8.15
- JWT
- MCP Server

前端：

- Vue 3
- Vite
- TypeScript
- Element Plus
- Pinia
- Vue Router
- Axios
- Markdown-it
- Highlight.js
- ECharts

## 项目结构

```text
.
|-- agent-core                 # Spring Boot 启动模块、Agent API、Memory、系统监控
|-- common                     # 通用返回体、异常、Jackson 配置
|-- user-service               # 用户、角色、权限、JWT 登录
|-- rag-service                # RAG 检索、Embedding、Elasticsearch Vector
|-- knowledge-service          # 知识库上传、文档解析、Chunk 入库
|-- tool-service               # Agent 工具能力
|-- payment-mcp-server         # MCP Server 模块，暴露企业工具能力
|-- web-ui                     # Vue3 可视化工作台
|-- docker                     # MySQL 初始化 SQL、ES mapping
|-- test-data                  # 示例知识库文档
|-- docker-compose.yml         # 本地基础设施
```

说明：`payment-mcp-server` 是早期模块目录名，当前产品定位已经升级为企业知识库工作台；Maven artifact 已改为 `enterprise-knowledge-mcp-server`。

## 快速开始

### 1. 准备环境

本地需要：

- JDK 21
- Maven 3.9+
- Node.js 18+
- Docker Desktop
- 一个兼容 OpenAI API 的模型服务 Key，例如 DashScope/千问兼容模式

### 2. 启动基础设施

在项目根目录执行：

```powershell
cd D:\skiltest\payment-agent
docker compose up -d
```

默认会启动：

| 服务 | 地址 |
|---|---|
| MySQL | `localhost:3306` |
| Redis | `localhost:6379` |
| Elasticsearch | `http://localhost:9200` |

检查容器：

```powershell
docker ps
```

### 3. 配置模型环境变量

如果你使用千问 DashScope 兼容 OpenAI 模式，可以在 PowerShell 中这样设置：

```powershell
$env:OPENAI_API_KEY="你的千问APIKey"
$env:OPENAI_BASE_URL="https://dashscope.aliyuncs.com/compatible-mode"
$env:OPENAI_CHAT_MODEL="qwen-plus"
$env:OPENAI_EMBEDDING_MODEL="text-embedding-v4"
$env:SPRING_AI_OPENAI_EMBEDDING_OPTIONS_DIMENSIONS="1536"
$env:EMBEDDING_DIMENSIONS="1536"
```

默认使用 Spring AI；如需切换到 LangChain4j 适配器，可设置：

```powershell
$env:PAYMENT_AI_PROVIDER="langchain4j"
$env:LANGCHAIN4J_API_KEY=$env:OPENAI_API_KEY
$env:LANGCHAIN4J_BASE_URL="https://dashscope.aliyuncs.com/compatible-mode/v1"
```

### Agent 意图路由

默认启用“规则优先、模型兜底”路由：明确的退款失败、订单查询和非支付类流程问题不会再调用意图分类模型；表达模糊时才调用模型分类。可通过以下环境变量调整：

```powershell
$env:AGENT_INTENT_RULE_FIRST_ENABLED="true"
$env:AGENT_INTENT_CLASSIFIER_FALLBACK_ENABLED="true"
# 灰度比对规则与模型结果；开启后会额外产生一次分类模型调用。
$env:AGENT_INTENT_SHADOW_CLASSIFICATION_ENABLED="false"
```

数据库和中间件默认配置：

```powershell
$env:MYSQL_HOST="localhost"
$env:MYSQL_PORT="3306"
$env:MYSQL_DATABASE="payment_agent"
$env:MYSQL_USERNAME="payment_agent"
$env:MYSQL_PASSWORD="payment_agent"
$env:REDIS_HOST="localhost"
$env:REDIS_PORT="6379"
$env:REDIS_PASSWORD=""
$env:REDIS_DATABASE="0"
$env:ELASTICSEARCH_URIS="http://localhost:9200"
$env:JWT_SECRET="ai-enterprise-knowledge-hub-local-development-secret-key"
```

注意：数据库名仍默认使用 `payment_agent`，这是为了兼容已有初始化 SQL 和本地 Docker 数据。它不影响产品定位。

### 4. 启动后端

```powershell
cd D:\skiltest\payment-agent
mvn.cmd -pl agent-core -am spring-boot:run
```

后端地址：

```text
http://localhost:18080/api
```

健康检查：

```powershell
curl.exe http://localhost:18080/api/actuator/health
```

### 5. 启动前端

打开新的 PowerShell：

```powershell
cd D:\skiltest\payment-agent\web-ui
npm install
npm run dev
```

前端地址：

```text
http://localhost:5173
```

默认 Vite 代理会把 `/api` 转发到 `http://localhost:18080`。

## Web 使用手册

### 1. 登录

打开：

```text
http://localhost:5173
```

注册 API 当前只会创建 `OPERATOR` 用户；它不能通过请求体指定管理员角色，也不会自动加入知识空间。要使用聊天和知识库，请按下文的“初始化本地管理员与默认知识空间成员关系”完成本地开发初始化。

### 2. 聊天

进入 `Chat` 页面后，可以直接提问：

```text
订单10086退款失败应该怎么处理？
```

页面会展示：

- Thinking
- Tool Calling
- Knowledge Search
- Generate Answer
- 最终 Markdown 回答
- 本次工具调用
- 引用知识文档

### 3. 知识库

进入 `Knowledge` 页面：

- 上传 Markdown/TXT/PDF/DOCX
- 查看解析状态
- 查看文档 Chunk
- 删除文档

示例文档在：

```text
test-data/refund-failure-sop.md
```

### 4. 历史记录

进入 `History` 页面：

- 查看本地会话
- 搜索会话
- 继续聊天
- 删除历史

### 5. Dashboard

进入 `Dashboard` 页面查看：

- 知识库数量
- 文档数量
- Chunk 数量
- Embedding 数量
- 消息数量、Token 估算与今日请求数
- 最近 7 天消息趋势

说明：当前 `Agent calls`、`Tool calls` 和平均响应时间卡片仍是预留字段，不代表实际调用统计；Token 数量根据保存消息的文本长度估算，不是模型提供商的计费 token。

### 6. 设置

进入 `Settings` 页面查看：

- 当前 Chat Model
- 当前 Embedding Model
- Temperature / TopP / TopK
- MySQL / Redis / Elasticsearch 状态
- 测试连接

## API 测试命令

以下命令适合 Windows PowerShell 直接复制。

### 1. 设置基础地址

```powershell
$baseUrl="http://localhost:18080/api"
```

### 2. 注册用户

```powershell
@'
{"username":"admin","password":"Password123!","displayName":"Admin"}
'@ | Set-Content -Encoding utf8 register.json

curl.exe -X POST "$baseUrl/auth/register" `
  -H "Content-Type: application/json" `
  --data-binary "@register.json"
```

如果提示用户已存在，可以直接登录。

### 2.1 初始化本地管理员与默认知识空间成员关系

注册接口默认创建 `OPERATOR` 角色。以下命令仅用于本地 Docker 开发环境：为刚注册的用户追加 `ADMIN` 角色，并赋予默认知识空间的写入权限。先从注册响应中取得 `userId`，再执行：

```powershell
$userId = "注册响应 data.userId"

docker exec payment-agent-mysql mysql -upayment_agent -ppayment_agent payment_agent -e "
INSERT INTO sys_user_role (id, user_id, role_id)
VALUES (UUID_SHORT(), $userId, 1001)
ON DUPLICATE KEY UPDATE deleted = 0;
INSERT INTO kb_space_member (id, space_id, user_id, role, status)
VALUES (UUID_SHORT(), 1, $userId, 'OWNER', 1)
ON DUPLICATE KEY UPDATE role = 'OWNER', status = 1, deleted = 0;"
```

完成后重新登录，使 JWT 重新加载管理员权限。生产环境应通过正式的用户与知识空间成员管理流程完成授权，不应直接执行 SQL。

### 3. 登录并保存 Token

```powershell
@'
{"username":"admin","password":"Password123!"}
'@ | Set-Content -Encoding utf8 login.json

$login = curl.exe -s -X POST "$baseUrl/auth/login" `
  -H "Content-Type: application/json" `
  --data-binary "@login.json" | ConvertFrom-Json

$token = $login.data.accessToken
$headers = @{ Authorization = "Bearer $token" }
$token
```

### 4. 查看当前用户

```powershell
Invoke-RestMethod -Method GET -Uri "$baseUrl/auth/me" -Headers $headers
```

### 5. 上传知识库文档

```powershell
curl.exe -X POST "$baseUrl/knowledge/upload" `
  -H "Authorization: Bearer $token" `
  -F "spaceId=1" `
  -F "tags=refund,sop,operation" `
  -F "file=@test-data/refund-failure-sop.md"
```

### 6. 查看知识库文档

```powershell
Invoke-RestMethod -Method GET -Uri "$baseUrl/knowledge/documents?spaceId=1" -Headers $headers
```

### 7. Agent 普通问答

```powershell
@'
{"message":"订单10086退款失败应该怎么处理？","spaceId":1}
'@ | Set-Content -Encoding utf8 agent-chat.json

curl.exe -X POST "$baseUrl/agent/chat" `
  -H "Content-Type: application/json" `
  -H "Authorization: Bearer $token" `
  --data-binary "@agent-chat.json"
```

### 8. Agent 流式问答

```powershell
curl.exe -N -X POST "$baseUrl/agent/chat/stream" `
  -H "Content-Type: application/json" `
  -H "Authorization: Bearer $token" `
  --data-binary "@agent-chat.json"
```

### 9. Dashboard

```powershell
Invoke-RestMethod -Method GET -Uri "$baseUrl/system/dashboard" -Headers $headers
```

### 10. 系统设置

```powershell
Invoke-RestMethod -Method GET -Uri "$baseUrl/system/settings" -Headers $headers
```

### 11. 测试连接

```powershell
Invoke-RestMethod -Method GET -Uri "$baseUrl/system/connections" -Headers $headers
```

## MCP Server

项目包含独立 MCP Server 模块，可将现有企业工具暴露给 MCP Client。MCP Server 必须配置 API Key，并且 Client 连接 SSE 和 Messages 端点时必须携带 `X-MCP-API-Key` 请求头。

启动：

```powershell
cd D:\skiltest\payment-agent
$env:MCP_API_KEY="replace-with-a-local-development-secret"
mvn.cmd -pl payment-mcp-server -am spring-boot:run
```

默认端口：

```text
http://localhost:8090
```

MCP SSE Endpoint：

```text
http://localhost:8090/mcp/sse
```

MCP Messages Endpoint：

```text
http://localhost:8090/mcp/messages
```

当前暴露工具：

| Tool | 说明 |
|---|---|
| `queryOrder` | 查询示例订单状态 |
| `queryErrorCode` | 查询错误码含义和处理建议 |
| `searchKnowledge` | 查询企业知识库 |

## 常见问题

### 1. Maven 提示找不到 main class

不要在根项目直接执行 `spring-boot:run`，根项目是聚合 POM。

请运行：

```powershell
mvn.cmd -pl agent-core -am spring-boot:run
```

### 2. 端口 8080 或 18080 被占用

检查端口：

```powershell
netstat -ano | findstr :18080
```

或者在 IDEA 的 Environment Variables 中设置：

```text
SERVER_PORT=18081
```

### 3. 登录后访问页面仍 Unauthorized

先确认前端请求是否带上 JWT：

```powershell
Invoke-RestMethod -Method GET -Uri "$baseUrl/auth/me" -Headers $headers
```

如果刚改过 `JWT_SECRET` 或 `issuer`，旧 token 会失效，重新登录即可。

若 `/agent/chat` 或知识库接口返回知识空间权限错误，还需确认该用户已加入目标 `kb_space_member`；仅拥有 `ADMIN` 或 `OPERATOR` 角色不足以获得知识空间访问权限。

### 4. MySQL Access denied

确认 Docker 中的数据库用户和应用环境变量一致：

```powershell
docker exec -it payment-agent-mysql mysql -uroot -proot -e "SELECT user, host FROM mysql.user;"
```

默认应用配置：

```text
MYSQL_USERNAME=payment_agent
MYSQL_PASSWORD=payment_agent
MYSQL_DATABASE=payment_agent
```

### 5. RAG 召回混入无关文档

当前已经内置相关性过滤参数：

```text
RAG_CANDIDATE_MULTIPLIER=3
RAG_MIN_SCORE=1.5
RAG_HIGH_CONFIDENCE_SCORE=1.75
RAG_MIN_KEYWORD_MATCHES=1
```

如果你的知识库语料差异较大，可以适当调高 `RAG_MIN_SCORE` 或 `RAG_MIN_KEYWORD_MATCHES`。

### 6. 千问 Embedding 维度不匹配

确保以下两个值一致：

```text
SPRING_AI_OPENAI_EMBEDDING_OPTIONS_DIMENSIONS=1536
EMBEDDING_DIMENSIONS=1536
```

## 构建验证

后端测试：

```powershell
mvn.cmd -pl agent-core -am test
```

前端构建：

```powershell
cd web-ui
npm run build
```

## 适合二次开发的方向

- 接入企业工单系统
- 接入 CRM 客户画像
- 接入运维告警平台
- 接入审批/合同/财务系统
- 支持多租户知识库
- 支持部门级权限过滤
- 支持混合检索：BM25 + Vector + Rerank
- 支持模型原生 token streaming
- 支持更多 MCP 工具和资源

## 为什么值得 Star

这个项目不是停留在 Demo 层面的聊天页面，而是把企业 AI 应用常见的关键拼图放在了一起：

- 可运行的 Spring Boot AI 后端
- 可演示的 Vue3 企业工作台
- 可上传、可检索、可引用的知识库
- 可审计的 Agent 工具调用轨迹
- Redis + MySQL 的对话记忆
- Elasticsearch Vector 的 RAG 检索
- MCP Server 工具暴露
- Windows 本地开发友好的启动步骤

如果你正在学习或搭建企业内部 AI 助手，这个仓库可以作为一个清晰、可运行、可扩展的起点。
