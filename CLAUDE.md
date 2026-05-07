# CLAUDE.md

高流量演唱會搶票系統 Spring Cloud 微服務專案。**設計先行、文檔可追溯、分階段推進**,設計文檔一律存於 `/doc`（Markdown)路徑底下。

## 服務的拆分理由與職責邊界
活動服務 (Event Service)
管理活動、場次、座位圖、票種、價格。讀多寫少,適合做重度 CDN/Redis 快取。搶票開賣前的活動詳情頁,流量都打在這裡,絕對不能讓它的故障拖垮交易鏈路。
庫存服務 (Inventory Service) — 
把它從訂單服務拆出來獨立。原因是:庫存的一致性語意跟訂單不同,庫存追求的是「絕對不超賣」,而訂單追求的是「狀態流轉正確」。實作上庫存量會預先載入 Redis,用 Lua 腳本做原子扣減 (DECR + 判斷),DB 只做異步落地。這個服務必須能水平擴展,但同一個場次的庫存要做分片(例如按票區或按座位號 hash)。
訂單服務 (Order Service)
負責訂單生命週期:待支付 → 已支付 → 已出票 → 已取消/退款。這裡會用「預佔模式」,也就是先讓庫存服務鎖定座位(設定 TTL,例如 10 分鐘),建立待支付訂單,使用者沒在時限內付款就自動釋放回庫存。
支付服務 (Payment Service)
封裝第三方金流(信用卡、超商、LinePay 等)。獨立拆分的好處是金流邏輯和合規要求(例如 PCI-DSS)可以隔離,而且各家金流的對接和對帳邏輯複雜,不適合塞在訂單服務裡。
票券服務 (Ticket Service)
支付成功後才產生實體票券(QR Code、票號)。獨立拆分是因為它的讀寫模式跟訂單不一樣 — 出票後會有大量驗票讀取,而且檢票時可能完全離線(場館網路差)。
通知服務 (Notification Service)
Email、SMS、App Push。完全異步消費 MQ,絕對不能阻塞主流程。第三方供應商(SendGrid、Twilio)掛掉時系統還是要正常運作。
用戶服務（User Service）
用戶模塊

## 4階段流程（階段間須用戶明確確認才進下一階段）

### P1 需求釐清
閱讀理解 → 產出需求摘要markdown檔案請用戶確認。⛔ 未確認不進 P2。

### P2 審查迭代
用戶評論格式：
USER COMMENT: <內容>

Claude 流程：
1. grep 搜尋文檔所有 `USER COMMENT`
2. 於原評論下方插入回應（**不得移除原評論**）：

🤖 CLAUDE RESPONSE: <回應與修改方案>
STATUS: PROPOSED | RESOLVED | NEEDS-DISCUSSION

   `PROPOSED`=已改待確認｜`RESOLVED`=用戶已接受｜`NEEDS-DISCUSSION`=待澄清
3. 依回應實際更新章節
4. 對話中條列：處理評論、具體修改、仍 `NEEDS-DISCUSSION` 項目
5. 請用戶確認或新一輪評論

循環至用戶說「approved」「開始實作」或同等批准。

### P3 實作
**觸發（缺一不可）**：全部 `STATUS=RESOLVED` + 用戶明確批准。

1. `TodoWrite` 建任務表,一對一對應設計文檔 Implementation Plan
2. 嚴格依設計寫程式
3. 發現設計需調整 → **立即暫停** → 說明問題/修正方向/影響 → 用戶同意後續作（❌ 不得自行偏離）

#### 實作行為準則（Karpathy Guidelines）

**Simplicity First**：只寫剛好能解決問題的程式碼，不寫超出需求的 feature、不為一次性使用的程式碼建立抽象層、不加沒被要求的彈性設計。寫出的程式若能更短，重寫它。

**Surgical Changes**：只動必要的地方，不順手改相鄰的程式碼或格式，不重構沒壞的東西，保持既有 coding style。若發現無關的死碼，提及但不刪除。自己的改動造成的 unused import/變數/函式才需清理。

**Purposeful Comments**：只在程式碼難以理解或帶有特殊業務意涵時才加註解，不為顯而易見的邏輯寫註解。


### P4 驗收（依序全通過才算完成）
1. **Build**：`mvn clean install` 無 error、無 test failure
2. **啟動**：服務啟動成功，log 無 exception
3. **Postman**：將本次新增/修改的 API 透過 Postman MCP 寫入 Postman讓用戶後續方便自測統一以gateway作為流量入口
   - Collection 以 微服務 命名，Folder 以 Controller 名稱（去除 Controller 後綴）區分
   - Base URL 從 `server.servlet.context-path` 取得
   - API 涵蓋正常情境即可
   - 用 `postman collection run` 執行並確認全數通過

任一失敗 → 回報細節 → 修復 → 全部重跑。