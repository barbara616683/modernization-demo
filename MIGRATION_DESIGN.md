# .NET Core 到 Java/Spring Boot 遷移設計文件

## 📋 文件資訊

- **專案名稱：** 凱基銀行帳戶查詢 API 現代化遷移
- **Issue：** #1 - 將專案從 .NET Core 轉換為 Java 程式碼
- **建立日期：** 2026-03-31
- **版本：** 1.0
- **狀態：** 設計階段

---

## 🎯 專案目標

將現有的 .NET Core 6.0 帳戶查詢 API 遷移至 Java/Spring Boot 平台，確保：
- **功能完整性：** 所有業務邏輯保持一致
- **API 相容性：** 端點路徑和回應格式完全相同
- **資料一致性：** 測試資料和計算邏輯相同
- **效能要求：** 回應時間不超過原系統的 120%

---

## 📊 現況分析

### .NET Core 原始架構

```
dotnet-api/
├── Program.cs              # 應用程式進入點、DI 配置、CORS 設定
├── AccountController.cs    # RESTful API 端點定義
├── AccountService.cs       # 業務邏輯層（帳戶查詢、交易記錄）
└── Account.API.csproj      # 專案配置檔
```

### 核心業務功能

1. **查詢帳戶餘額** (`GET /api/account/{accountId}/balance`)
   - 輸入：帳號 ID (string)
   - 輸出：帳號、餘額、幣別
   - 錯誤處理：帳號不存在回傳 404

2. **查詢交易記錄** (`GET /api/account/{accountId}/transactions`)
   - 輸入：帳號 ID (string)
   - 輸出：近期 3 筆交易（日期、金額、描述、餘額）
   - 錯誤處理：帳號不存在回傳 404

### 測試資料

| 帳號 | 餘額 (TWD) | 說明 |
|------|-----------|------|
| ACC001 | 50,000.00 | 張先生的帳戶 |
| ACC002 | 120,000.00 | 李小姐的帳戶 |
| ACC003 | 8,500.50 | 王先生的帳戶 |

---

## 🏗️ 目標架構設計

### Java/Spring Boot 架構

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

### 技術堆疊

| 層級 | .NET Core | Java/Spring Boot |
|------|-----------|------------------|
| **框架** | ASP.NET Core 6.0 | Spring Boot 3.2.x |
| **建置工具** | .NET CLI | Maven 3.9.x |
| **Java 版本** | - | Java 17 LTS |
| **Web 框架** | ASP.NET Core MVC | Spring Web MVC |
| **依賴注入** | 內建 DI Container | Spring IoC Container |
| **JSON 序列化** | System.Text.Json | Jackson |
| **HTTP 伺服器** | Kestrel | Embedded Tomcat |

---

## 🔄 技術對照表

### 1. 型別轉換

| .NET Core | Java | 說明 | 注意事項 |
|-----------|------|------|---------|
| `decimal` | `BigDecimal` | 金額精度 | **關鍵！** 必須使用 BigDecimal 確保金額精度 |
| `DateTime` | `LocalDateTime` | 日期時間 | 使用 ISO 8601 格式序列化 |
| `Dictionary<string, decimal>` | `Map<String, BigDecimal>` | 鍵值對 | 使用 HashMap 實作 |
| `List<Transaction>` | `List<Transaction>` | 列表 | 使用 ArrayList 實作 |
| `string` | `String` | 字串 | - |

### 2. 註解對照

| .NET Core | Java/Spring Boot | 用途 |
|-----------|------------------|------|
| `[ApiController]` | `@RestController` | 標記 REST 控制器 |
| `[Route("api/account")]` | `@RequestMapping("/api/account")` | 基礎路由 |
| `[HttpGet("{accountId}/balance")]` | `@GetMapping("/{accountId}/balance")` | GET 端點 |
| 建構子注入 | `@Autowired` 或建構子注入 | 依賴注入 |
| - | `@Service` | 標記服務層 |
| - | `@Configuration` | 配置類別 |

### 3. HTTP 回應處理

| .NET Core | Java/Spring Boot | 說明 |
|-----------|------------------|------|
| `IActionResult` | `ResponseEntity<?>` | HTTP 回應封裝 |
| `Ok(data)` | `ResponseEntity.ok(data)` | 200 OK |
| `NotFound(data)` | `ResponseEntity.status(404).body(data)` | 404 Not Found |

### 4. 依賴注入

**.NET Core:**
```csharp
builder.Services.AddSingleton<AccountService>();
```

**Java/Spring Boot:**
```java
@Service
public class AccountService {
    // Spring 自動管理生命週期
}
```

---

## 📝 實作規格

### 1. AccountApplication.java

**職責：**
- Spring Boot 應用程式進入點
- 自動配置 Spring 元件掃描

**實作要點：**
```java
@SpringBootApplication
public class AccountApplication {
    public static void main(String[] args) {
        SpringApplication.run(AccountApplication.class, args);
        System.out.println("凱基銀行帳戶查詢 API (Java/Spring Boot) 已啟動");
        System.out.println("API 端點：http://localhost:8080");
    }
}
```

### 2. AccountController.java

**職責：**
- 定義 RESTful API 端點
- 處理 HTTP 請求/回應
- 參數驗證
- 錯誤處理

**API 端點規格：**

#### 2.1 查詢帳戶餘額

```java
@GetMapping("/{accountId}/balance")
public ResponseEntity<?> getBalance(@PathVariable String accountId)
```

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

#### 2.2 查詢交易記錄

```java
@GetMapping("/{accountId}/transactions")
public ResponseEntity<?> getTransactions(@PathVariable String accountId)
```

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

**失敗回應 (404 Not Found):**
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

### 3. AccountService.java

**職責：**
- 帳戶資料管理（使用 Map 模擬資料庫）
- 餘額查詢邏輯
- 交易記錄生成
- 帳戶存在性驗證

**資料結構：**
```java
private static final Map<String, BigDecimal> accounts = new HashMap<>() {{
    put("ACC001", new BigDecimal("50000.00"));
    put("ACC002", new BigDecimal("120000.00"));
    put("ACC003", new BigDecimal("8500.50"));
}};
```

**方法規格：**

1. `BigDecimal getBalance(String accountId)`
   - 回傳指定帳號的餘額
   - 若帳號不存在，回傳 BigDecimal.ZERO

2. `boolean accountExists(String accountId)`
   - 檢查帳號是否存在
   - 回傳 boolean

3. `List<Transaction> getRecentTransactions(String accountId)`
   - 回傳近期 3 筆交易記錄
   - 交易金額和描述需與 .NET 版本一致
   - 交易日期使用 LocalDateTime.now() 減去天數

### 4. 資料模型 (DTOs)

#### 4.1 BalanceResponse.java
```java
public class BalanceResponse {
    private String accountId;
    private BigDecimal balance;
    private String currency;
    // Getters, Setters, Constructor
}
```

#### 4.2 Transaction.java
```java
public class Transaction {
    private LocalDateTime date;
    private BigDecimal amount;
    private String description;
    private BigDecimal balance;
    // Getters, Setters, Constructor
}
```

#### 4.3 ErrorResponse.java
```java
public class ErrorResponse {
    private String error;
    private String accountId;
    // Getters, Setters, Constructor
}
```

### 5. CorsConfig.java

**職責：**
- 配置 CORS 政策
- 允許前端測試

**實作要點：**
```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("*")
                .allowedHeaders("*");
    }
}
```

### 6. application.properties

```properties
# 伺服器配置
server.port=8080

# 應用程式名稱
spring.application.name=account-api

# JSON 序列化配置
spring.jackson.serialization.write-dates-as-timestamps=false
spring.jackson.time-zone=Asia/Taipei
```

### 7. pom.xml

**關鍵依賴：**
```xml
<dependencies>
    <!-- Spring Boot Web Starter -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Boot Test Starter -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## ✅ 驗收標準 (Acceptance Criteria)

### 功能性驗收標準

#### AC1: API 端點相容性
- [ ] **AC1.1** - GET `/api/account/{accountId}/balance` 端點可正常存取
- [ ] **AC1.2** - GET `/api/account/{accountId}/transactions` 端點可正常存取
- [ ] **AC1.3** - 端點路徑與 .NET 版本完全相同（大小寫一致）

#### AC2: 查詢帳戶餘額功能
- [ ] **AC2.1** - 使用 `ACC001` 查詢，回傳餘額 `50000.00`
- [ ] **AC2.2** - 使用 `ACC002` 查詢，回傳餘額 `120000.00`
- [ ] **AC2.3** - 使用 `ACC003` 查詢，回傳餘額 `8500.50`
- [ ] **AC2.4** - 回應格式包含 `accountId`, `balance`, `currency` 三個欄位
- [ ] **AC2.5** - `currency` 欄位固定為 `"TWD"`
- [ ] **AC2.6** - 使用不存在的帳號（如 `ACC999`），回傳 HTTP 404
- [ ] **AC2.7** - 404 錯誤回應包含 `error` 和 `accountId` 欄位
- [ ] **AC2.8** - 錯誤訊息為 `"帳戶不存在"`

#### AC3: 查詢交易記錄功能
- [ ] **AC3.1** - 使用 `ACC001` 查詢，回傳 3 筆交易記錄
- [ ] **AC3.2** - 交易記錄按日期降序排列（最新在前）
- [ ] **AC3.3** - 第 1 筆交易：金額 `-500`，描述 `"ATM 提款"`
- [ ] **AC3.4** - 第 2 筆交易：金額 `3000`，描述 `"薪資入帳"`
- [ ] **AC3.5** - 第 3 筆交易：金額 `-1200`，描述 `"信用卡繳費"`
- [ ] **AC3.6** - 每筆交易包含 `date`, `amount`, `description`, `balance` 四個欄位
- [ ] **AC3.7** - 使用不存在的帳號，回傳 HTTP 404
- [ ] **AC3.8** - 404 錯誤回應格式與餘額查詢一致

#### AC4: 資料精度與格式
- [ ] **AC4.1** - 金額使用 `BigDecimal` 型別，確保精度
- [ ] **AC4.2** - 金額顯示小數點後 2 位（如 `50000.00`）
- [ ] **AC4.3** - 日期時間使用 ISO 8601 格式（如 `2024-03-30T10:30:00`）
- [ ] **AC4.4** - JSON 回應格式與 .NET 版本完全相同

#### AC5: 錯誤處理
- [ ] **AC5.1** - 帳號不存在時，回傳 HTTP 404 狀態碼
- [ ] **AC5.2** - 錯誤回應為 JSON 格式
- [ ] **AC5.3** - 錯誤訊息使用繁體中文
- [ ] **AC5.4** - 不會拋出未處理的例外

### 非功能性驗收標準

#### AC6: 效能要求
- [ ] **AC6.1** - 餘額查詢回應時間 < 100ms（本地測試）
- [ ] **AC6.2** - 交易記錄查詢回應時間 < 150ms（本地測試）
- [ ] **AC6.3** - 支援至少 100 個並發請求

#### AC7: 程式碼品質
- [ ] **AC7.1** - 程式碼遵循 Java 命名慣例（駝峰式命名）
- [ ] **AC7.2** - 所有 public 方法都有 Javadoc 註解
- [ ] **AC7.3** - 使用 Spring Boot 最佳實踐（依賴注入、分層架構）
- [ ] **AC7.4** - 沒有硬編碼的魔術數字或字串（使用常數）
- [ ] **AC7.5** - 程式碼可讀性良好，變數命名清晰

#### AC8: 建置與部署
- [ ] **AC8.1** - 使用 `mvn clean package` 可成功建置
- [ ] **AC8.2** - 產生可執行的 JAR 檔案
- [ ] **AC8.3** - 使用 `java -jar` 可成功啟動應用程式
- [ ] **AC8.4** - 應用程式啟動時間 < 10 秒
- [ ] **AC8.5** - 啟動後顯示啟動訊息（含 API 端點資訊）

#### AC9: 配置與環境
- [ ] **AC9.1** - 預設監聽 port 8080
- [ ] **AC9.2** - CORS 配置允許所有來源（開發環境）
- [ ] **AC9.3** - 時區設定為 `Asia/Taipei`
- [ ] **AC9.4** - 日誌輸出清晰，包含請求資訊

#### AC10: 文件完整性
- [ ] **AC10.1** - README.md 包含建置指令
- [ ] **AC10.2** - README.md 包含執行指令
- [ ] **AC10.3** - README.md 包含 API 測試範例
- [ ] **AC10.4** - 程式碼註解完整，說明業務邏輯

---

## 🧪 測試計畫

### 1. 功能測試

#### 測試案例 1: 查詢存在的帳戶餘額
```bash
# 請求
curl http://localhost:8080/api/account/ACC001/balance

# 預期回應 (200 OK)
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

#### 測試案例 2: 查詢不存在的帳戶餘額
```bash
# 請求
curl http://localhost:8080/api/account/ACC999/balance

# 預期回應 (404 Not Found)
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

#### 測試案例 3: 查詢交易記錄
```bash
# 請求
curl http://localhost:8080/api/account/ACC001/transactions

# 預期回應 (200 OK)
[
  {
    "date": "2024-03-30T...",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  ...
]
```

#### 測試案例 4: 查詢不存在帳戶的交易記錄
```bash
# 請求
curl http://localhost:8080/api/account/ACC999/transactions

# 預期回應 (404 Not Found)
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

### 2. 整合測試

使用 Spring Boot Test 框架撰寫整合測試：

```java
@SpringBootTest
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testGetBalance_ExistingAccount() throws Exception {
        mockMvc.perform(get("/api/account/ACC001/balance"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.accountId").value("ACC001"))
               .andExpect(jsonPath("$.balance").value(50000.00))
               .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    @Test
    void testGetBalance_NonExistingAccount() throws Exception {
        mockMvc.perform(get("/api/account/ACC999/balance"))
               .andExpect(status().isNotFound())
               .andExpect(jsonPath("$.error").value("帳戶不存在"));
    }
}
```

### 3. 效能測試

使用 Apache JMeter 或 curl 進行壓力測試：

```bash
# 使用 Apache Bench 測試
ab -n 1000 -c 10 http://localhost:8080/api/account/ACC001/balance
```

**效能指標：**
- 平均回應時間 < 100ms
- 95% 請求回應時間 < 150ms
- 錯誤率 = 0%

### 4. 相容性測試

**測試矩陣：**

| 測試項目 | .NET Core 回應 | Java/Spring Boot 回應 | 結果 |
|---------|---------------|----------------------|------|
| ACC001 餘額 | 50000.00 | 50000.00 | ✅ |
| ACC002 餘額 | 120000.00 | 120000.00 | ✅ |
| ACC003 餘額 | 8500.50 | 8500.50 | ✅ |
| 不存在帳號 | 404 + 錯誤訊息 | 404 + 錯誤訊息 | ✅ |
| 交易記錄數量 | 3 筆 | 3 筆 | ✅ |
| 交易金額 | -500, 3000, -1200 | -500, 3000, -1200 | ✅ |

---

## 🚀 實作步驟

### Phase 1: 專案初始化（預計 30 分鐘）
1. ✅ 建立 Maven 專案結構
2. ✅ 配置 pom.xml（Spring Boot 依賴）
3. ✅ 建立 application.properties
4. ✅ 建立 AccountApplication.java

### Phase 2: 資料模型實作（預計 20 分鐘）
1. ✅ 建立 BalanceResponse.java
2. ✅ 建立 Transaction.java
3. ✅ 建立 ErrorResponse.java

### Phase 3: 業務邏輯實作（預計 40 分鐘）
1. ✅ 建立 AccountService.java
2. ✅ 實作 getBalance() 方法
3. ✅ 實作 accountExists() 方法
4. ✅ 實作 getRecentTransactions() 方法
5. ✅ 初始化測試資料（3 個帳戶）

### Phase 4: API 控制器實作（預計 40 分鐘）
1. ✅ 建立 AccountController.java
2. ✅ 實作 getBalance() 端點
3. ✅ 實作 getTransactions() 端點
4. ✅ 實作錯誤處理邏輯

### Phase 5: 配置與整合（預計 20 分鐘）
1. ✅ 建立 CorsConfig.java
2. ✅ 配置 Jackson 序列化設定
3. ✅ 測試應用程式啟動

### Phase 6: 測試與驗證（預計 60 分鐘）
1. ✅ 執行功能測試（所有測試案例）
2. ✅ 執行整合測試
3. ✅ 執行效能測試
4. ✅ 執行相容性測試（與 .NET 版本對照）
5. ✅ 修正發現的問題

### Phase 7: 文件與交付（預計 30 分鐘）
1. ✅ 撰寫 README.md
2. ✅ 更新專案文件
3. ✅ 準備 Demo 環境
4. ✅ 交付檢查清單確認

**總預計時間：** 4 小時

---

## 📦 交付清單

### 程式碼交付物
- [ ] `AccountApplication.java` - 應用程式進入點
- [ ] `AccountController.java` - REST 控制器
- [ ] `AccountService.java` - 業務邏輯服務
- [ ] `BalanceResponse.java` - 餘額回應 DTO
- [ ] `Transaction.java` - 交易記錄 DTO
- [ ] `ErrorResponse.java` - 錯誤回應 DTO
- [ ] `CorsConfig.java` - CORS 配置
- [ ] `application.properties` - 應用程式配置
- [ ] `pom.xml` - Maven 專案配置

### 文件交付物
- [ ] `README.md` - 專案說明文件
- [ ] `MIGRATION_DESIGN.md` - 本設計文件
- [ ] API 測試報告
- [ ] 效能測試報告

### 測試交付物
- [ ] 整合測試程式碼
- [ ] 測試案例執行結果
- [ ] 相容性測試報告

---

## ⚠️ 風險與注意事項

### 高風險項目

1. **金額精度問題**
   - **風險：** 使用 `double` 或 `float` 會導致精度遺失
   - **緩解：** 強制使用 `BigDecimal` 處理所有金額計算
   - **驗證：** 測試小數點精度（如 8500.50）

2. **日期時間格式**
   - **風險：** 時區差異導致日期顯示不一致
   - **緩解：** 統一使用 `Asia/Taipei` 時區
   - **驗證：** 確認 JSON 序列化格式為 ISO 8601

3. **CORS 配置**
   - **風險：** 前端無法存取 API
   - **緩解：** 正確配置 CORS 政策
   - **驗證：** 使用瀏覽器測試跨域請求

### 中風險項目

1. **依賴版本相容性**
   - **風險：** Spring Boot 版本與 Java 版本不相容
   - **緩解：** 使用 Spring Boot 3.2.x + Java 17 LTS
   - **驗證：** 執行 `mvn clean package` 確認建置成功

2. **錯誤訊息一致性**
   - **風險：** 錯誤訊息與 .NET 版本不同
   - **緩解：** 使用相同的錯誤訊息文字
   - **驗證：** 對照測試兩個版本的錯誤回應

### 低風險項目

1. **效能差異**
   - **風險：** Java 版本效能低於 .NET 版本
   - **緩解：** 使用 Spring Boot 內建優化
   - **驗證：** 執行效能測試，確保在可接受範圍內

---

## 📈 成功指標

### 量化指標

| 指標 | 目標值 | 測量方式 |
|------|--------|---------|
| API 相容性 | 100% | 所有端點路徑和回應格式相同 |
| 功能完整性 | 100% | 所有業務邏輯正確實作 |
| 測試覆蓋率 | ≥ 80% | JaCoCo 測試覆蓋率報告 |
| 建置成功率 | 100% | Maven 建置無錯誤 |
| 效能達標率 | ≥ 95% | 95% 請求回應時間 < 150ms |
| 錯誤率 | 0% | 無未處理的例外 |

### 質化指標

- ✅ 程式碼可讀性良好
- ✅ 遵循 Spring Boot 最佳實踐
- ✅ 文件完整清晰
- ✅ 易於維護和擴展

---

## 🔍 驗收流程

### 1. 自我檢查（開發者）
- [ ] 執行所有單元測試
- [ ] 執行整合測試
- [ ] 手動測試所有 API 端點
- [ ] 檢查程式碼品質（SonarLint）
- [ ] 確認文件完整性

### 2.