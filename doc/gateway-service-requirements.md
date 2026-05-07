# Gateway Service 需求摘要

## 目標
新建 `ticketing-gateway` 模組，作為所有微服務的統一入口，負責 JWT Token 驗證並將用戶身份（`X-User-Id`、`X-Username`）透過 Header 傳遞給下游服務。

---

## 核心功能

### 1. 路由轉發
將請求依路徑前綴路由到對應的下游服務：

| 路徑前綴 | 目標服務 | 端口 |
|---------|---------|------|
| `/user/**` | ticketing-user | 8087 |
| `/event/**` | ticketing-event | 8081 |
| `/inventory/**` | ticketing-inventory | 8082 |
| `/order/**` | ticketing-order | 8083 |
| `/payment/**` | ticketing-payment | 8084 |
| `/ticket/**` | ticketing-ticket | 8085 |
| `/notify/**` | ticketing-notify | 8086 |

Gateway 自身端口：**8080**

### 2. JWT Token 驗證（Global Filter）
- 從 `Authorization: Bearer <token>` Header 中取出 Token
- 使用與 ticketing-user 相同的 JWT secret 解析並驗證簽名與過期時間
- 驗證通過後從 Claims 中提取 `userId`（subject）和 `username`（claim），注入到下游請求的 `X-User-Id` 和 `X-Username` Header
- 驗證 Token 是否存在於 Redis（key: `user:token:{userId}`），確保已登出的 Token 無法使用

### 3. 白名單（不需 Token 的路徑）
以下路徑不做 Token 校驗，直接放行：
- `/user/api/user/login` — 登入
- `/user/api/user/register` — 註冊
- `/user/api/user/{id}` — 公開查詢用戶

> 其餘所有 `/web/**` 路徑皆需驗證 Token。

### 4. 錯誤回應
Token 缺失、過期、無效、已登出時，Gateway 直接回傳 JSON：
```json
{
  "code": 401,
  "message": "未登入或 Token 已失效",
  "data": null
}
```

---

## 技術選型

| 項目 | 選擇 | 理由 |
|------|------|------|
| 框架 | Spring Cloud Gateway (WebFlux) | Spring Cloud 生態標準 Gateway，非阻塞式 |
| JWT 解析 | JJWT 0.12.6 | 與 ticketing-user 保持一致 |
| Redis | spring-boot-starter-data-redis-reactive | Gateway 是 WebFlux，需要 Reactive Redis |
| 設定方式 | application.yml 靜態路由 | 目前無服務註冊中心，直接配 URI |

---

## 模組結構（預計）

```
ticketing-gateway/
├── pom.xml
└── src/main/
    ├── java/com/jeff/ticketing/gateway/
    │   ├── GatewayApplication.java
    │   ├── config/
    │   │   └── WhiteListConfig.java        # 白名單配置
    │   ├── filter/
    │   │   └── AuthGlobalFilter.java        # JWT 驗證 Global Filter
    │   └── util/
    │       └── JwtUtil.java                 # JWT 解析工具（從 user 模組複製精簡版）
    └── resources/
        └── application.yml                  # 路由 + JWT + Redis 配置
```

> **注意**：Gateway 基於 WebFlux，**不能依賴** ticketing-common（它引入了 `spring-boot-starter-web`，與 WebFlux 衝突）。JWT 解析邏輯需在 Gateway 內獨立實作。

---

## 與現有架構的銜接

1. **UserContextFilter**（common 模組）已在各下游服務中讀取 `X-User-Id` / `X-Username` Header → Gateway 只需注入這兩個 Header，下游無需改動。
2. **TraceFilter**（common 模組）已處理 `X-Trace-Id` → Gateway 不需額外處理 traceId（由下游自行生成或傳遞）。
3. **JWT secret / Redis 配置** 需與 ticketing-user 保持一致。

---

## Implementation Plan

1. 父 POM 新增 `<module>ticketing-gateway</module>` 及 JJWT version 管理
2. 建立 `ticketing-gateway/pom.xml`（依賴 spring-cloud-starter-gateway、reactive redis、JJWT）
3. 建立 `GatewayApplication.java`
4. 建立 `application.yml`（路由規則、JWT 配置、Redis 配置）
5. 建立 `JwtUtil.java`（精簡版，只需 parseToken）
6. 建立 `WhiteListConfig.java`（白名單路徑列表）
7. 建立 `AuthGlobalFilter.java`（核心過濾器邏輯）
8. 建構驗證 `mvn clean install`

---

**請確認以上需求摘要是否正確，或有需要調整的地方。確認後進入 P2 設計審查。**
