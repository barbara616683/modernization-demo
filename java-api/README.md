# 帳戶查詢 API (Java/Spring Boot 版本)

## 專案說明

這是從 .NET Core 遷移到 Java/Spring Boot 的帳戶查詢 API。此專案展示了一個完整的 RESTful API 設計，提供帳戶餘額查詢和交易記錄查詢功能。

## 專案結構

```
java-api/
├── src/main/java/com/kgi/account/
│   ├── AccountApplication.java          # Spring Boot 應用程式進入點
│   ├── controller/
│   │   └── AccountController.java       # REST 控制器
│   ├── service/
│   │   └── AccountService.java          # 業務邏輯服務
│   ├── model/
│   │   ├── BalanceResponse.java         # 餘額回應 DTO
│   │   ├── Transaction.java             # 交易記錄 DTO
│   │   └── ErrorResponse.java           # 錯誤回應 DTO
│   └── config/
│       └── CorsConfig.java              # CORS 配置
├── src/main/resources/
│   └── application.properties           # 應用程式配置
└── pom.xml                              # Maven 專案配置
```

## 技術堆疊

- **框架：** Spring Boot 3.2.4
- **Java 版本：** Java 17 LTS
- **建置工具：** Maven 3.9.x
- **Web 框架：** Spring Web MVC
- **JSON 序列化：** Jackson
- **HTTP 伺服器：** Embedded Tomcat

## 業務功能

### 1. 查詢帳戶餘額
**端點：** `GET /api/account/{accountId}/balance`

**成功回應 (200 OK):**
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

**失敗回應 (404 Not Found):**
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

### 2. 查詢交易記錄
**端點：** `GET /api/account/{accountId}/transactions`

**成功回應 (200 OK):**
```json
[
  {
    "date": "2024-03-30T10:30:00",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  {
    "date": "2024-03-29T14:20:00",
    "amount": 3000,
    "description": "薪資入帳",
    "balance": 50500.00
  },
  {
    "date": "2024-03-26T09:15:00",
    "amount": -1200,
    "description": "信用卡繳費",
    "balance": 47500.00
  }
]
```

## 測試資料

| 帳號 | 戶名 | 餘額 (TWD) |
|------|------|-----------|
| ACC001 | 張先生 | 50,000.00 |
| ACC002 | 李小姐 | 120,000.00 |
| ACC003 | 王先生 | 8,500.50 |

## 環境需求

- Java 17 或更高版本
- Maven 3.6 或更高版本

## 測試

### 執行單元測試

```bash
# 執行所有測試
mvn test

# 執行特定測試類別
mvn test -Dtest=AccountServiceTest
mvn test -Dtest=AccountControllerTest

# 執行測試並產生覆蓋率報告
mvn clean test jacoco:report
```

### 測試覆蓋範圍

- ✅ **AccountServiceTest** - 服務層單元測試
  - 測試帳戶餘額查詢（3 個測試帳戶）
  - 測試帳號存在性檢查
  - 測試交易記錄查詢
  - 測試金額精度（BigDecimal）
  - 測試交易記錄日期順序

- ✅ **AccountControllerTest** - 控制器層單元測試（使用 Mockito）
  - 測試 HTTP 200 OK 回應
  - 測試 HTTP 404 Not Found 回應
  - 測試錯誤回應格式
  - 測試 Service 方法呼叫
  - 測試所有 API 端點

## 建置與執行

### 1. 建置專案

```bash
# 進入專案目錄
cd java-api

# 使用 Maven 建置專案
mvn clean package
```

建置成功後，會在 `target/` 目錄下產生 `account-api-1.0.0.jar` 檔案。

### 2. 執行應用程式

```bash
# 方法 1: 使用 Maven 執行
mvn spring-boot:run

# 方法 2: 直接執行 JAR 檔案
java -jar target/account-api-1.0.0.jar
```

應用程式啟動後，會顯示以下訊息：

```
===========================================
凱基銀行帳戶查詢 API (Java/Spring Boot) 已啟動
API 端點：http://localhost:8080
===========================================
測試指令：
  curl http://localhost:8080/api/account/ACC001/balance
  curl http://localhost:8080/api/account/ACC001/transactions
===========================================
```

### 3. 停止應用程式

按 `Ctrl + C` 停止應用程式。

## API 測試

### 測試案例 1: 查詢存在的帳戶餘額

```bash
curl http://localhost:8080/api/account/ACC001/balance
```

**預期回應:**
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

### 測試案例 2: 查詢不存在的帳戶

```bash
curl http://localhost:8080/api/account/ACC999/balance
```

**預期回應:**
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

### 測試案例 3: 查詢交易記錄

```bash
curl http://localhost:8080/api/account/ACC001/transactions
```

**預期回應:**
```json
[
  {
    "date": "2024-03-30T...",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  {
    "date": "2024-03-29T...",
    "amount": 3000,
    "description": "薪資入帳",
    "balance": 50500.00
  },
  {
    "date": "2024-03-26T...",
    "amount": -1200,
    "description": "信用卡繳費",
    "balance": 47500.00
  }
]
```

### 測試案例 4: 測試所有帳戶

```bash
# 測試 ACC001
curl http://localhost:8080/api/account/ACC001/balance

# 測試 ACC002
curl http://localhost:8080/api/account/ACC002/balance

# 測試 ACC003
curl http://localhost:8080/api/account/ACC003/balance
```

## 配置說明

### application.properties

```properties
# 伺服器配置
server.port=8080

# 應用程式名稱
spring.application.name=account-api

# JSON 序列化配置
spring.jackson.serialization.write-dates-as-timestamps=false
spring.jackson.time-zone=Asia/Taipei

# 日誌配置
logging.level.root=INFO
logging.level.com.kgi.account=DEBUG
```

### CORS 配置

CORS 配置位於 `CorsConfig.java`，允許所有來源的跨域請求（開發環境）。

**注意：** 生產環境應該限制允許的來源。

## 開發指南

### 程式碼結構

- **Controller 層：** 處理 HTTP 請求和回應
- **Service 層：** 實作業務邏輯
- **Model 層：** 定義資料傳輸物件（DTO）
- **Config 層：** 應用程式配置

### 命名慣例

- 類別名稱：大駝峰式（PascalCase）
- 方法名稱：小駝峰式（camelCase）
- 常數：全大寫加底線（UPPER_SNAKE_CASE）

### 最佳實踐

1. **使用 BigDecimal 處理金額**
   - 確保金額精度，避免浮點數誤差

2. **建構子注入**
   - 使用建構子注入依賴，而非欄位注入

3. **常數定義**
   - 避免硬編碼，使用常數定義

4. **Javadoc 註解**
   - 所有 public 方法都應有 Javadoc 註解

## 與 .NET Core 版本的對照

| 功能 | .NET Core | Java/Spring Boot |
|------|-----------|------------------|
| 端點路徑 | `/api/account/{id}/balance` | `/api/account/{id}/balance` |
| 回應格式 | JSON | JSON |
| 測試資料 | 3 個帳戶 | 3 個帳戶 |
| 錯誤處理 | 404 Not Found | 404 Not Found |
| CORS 支援 | ✅ | ✅ |

## 疑難排解

### 問題 1: Port 8080 已被佔用

**解決方法：** 修改 `application.properties` 中的 `server.port`

```properties
server.port=8081
```

### 問題 2: Java 版本不符

**解決方法：** 確認 Java 版本

```bash
java -version
```

應該顯示 Java 17 或更高版本。

### 問題 3: Maven 建置失敗

**解決方法：** 清除 Maven 快取並重新建置

```bash
mvn clean install -U
```

## 效能指標

- 餘額查詢回應時間：< 100ms
- 交易記錄查詢回應時間：< 150ms
- 支援並發請求：100+

## 授權

本專案為 IBM Bob Workshop 示範專案。

## 聯絡資訊

如有問題，請參考專案根目錄的 `MIGRATION_DESIGN.md` 設計文件。

---

**Made with Bob AI** 🤖