# Oops2Fixed 校園報修系統

> 把校園報修從回報、接案、排程到進度查詢，整合在同一個系統裡。Java 課程期末專案，以 Swing、JavaFX 與 MySQL 開發的桌面應用程式。

**[線上展示](https://karen623.github.io/-Final-Project/)**：免安裝，手機也能操作。維修人員登入時，示範帳號已自動填好。

![網頁展示版](docs/screenshots/web-demo.png)

> [!NOTE]
> 原作是 Java 桌面程式，無法直接在瀏覽器執行。線上展示版依照相同的流程與配色，以 HTML、CSS、JavaScript 重製；資料皆為虛構，只存在你自己的瀏覽器。

## 目錄

- [主要功能](#主要功能)
- [桌面程式畫面](#桌面程式畫面)
- [使用流程](#使用流程)
- [技術架構](#技術架構)
- [資料庫設計](#資料庫設計)
- [專案結構](#專案結構)
- [本機執行](#本機執行)
- [網頁展示版](#網頁展示版)
- [已知限制與後續改進](#已知限制與後續改進)
- [貢獻者](#貢獻者)

## 主要功能

### 使用者（免登入）

| 功能 | 說明 |
| --- | --- |
| 我要報修 | 選擇報修類別與故障地點，填寫描述，可附上 JPG 或 PNG 照片 |
| 進度查詢 | 以回報編號查詢狀況、地點、回報時間與維修進度 |
| 熱門進度查詢 | 列出查詢次數最多的 10 筆，點一下直接查看 |
| 最新公告 | 顯示最近 10 則公告 |
| Q&A | 展開式常見問題 |

### 維修人員（需登入）

| 功能 | 說明 |
| --- | --- |
| 接案系統 | 列出尚未有人承接的案件，接受後記錄承接人員與時間 |
| 待維修月曆 | 依接案日期查看案件，並回報「尚未維修／維修中／維修完成」 |
| 設定 Q&A | 新增、修改、刪除常見問題 |
| 發布公告 | 發布後顯示在使用者頁面 |

## 桌面程式畫面

以下為原始 Java 程式的實際執行畫面（使用虛構的範例資料）：

| 使用者頁面 | 接案系統 |
| --- | --- |
| ![使用者頁面](docs/screenshots/user.png) | ![接案系統](docs/screenshots/accept.png) |
| **待維修月曆** | **Q&A 管理** |
| ![待維修月曆](docs/screenshots/schedule.png) | ![Q&A 管理](docs/screenshots/qa.png) |

## 使用流程

```mermaid
flowchart LR
  A["使用者送出報修"] --> B["出現在接案系統"]
  B --> C["維修人員接受案件"]
  C --> D["排入接案當天的月曆"]
  D --> E["回報維修進度"]
  E --> F["使用者以編號查詢"]
```

## 技術架構

| 項目 | 技術 |
| --- | --- |
| 語言 | Java（使用 Text Blocks，需要 Java 15 以上） |
| 介面 | Swing 為主，以 `JFXPanel` 嵌入 JavaFX 的使用者首頁與 Q&A |
| 資料庫 | MySQL，透過 JDBC 連線 |
| 開發環境 | Eclipse |

實作重點：

- **Swing 與 JavaFX 整合**：先以 `Platform.startup` 啟動 JavaFX，再於 Swing 執行緒開啟主視窗；更新 JavaFX 元件時統一使用 `Platform.runLater`。
- **單一視窗切換**：以 `CardLayout` 管理各頁面，不需要反覆開啟新視窗。
- **共用樣式**：`Style` 介面集中定義配色與字型，`JavaFxFontTransfer` 負責把 AWT 的字型與顏色轉換給 JavaFX 使用。
- **接案篩選**：以子查詢排除 `accepted_cases` 中已承接的案件，並 `JOIN` 地點與類別名稱。

## 資料庫設計

```mermaid
erDiagram
  categories ||--o{ reports : "分類"
  location ||--o{ reports : "地點"
  reports ||--o| accepted_cases : "承接"
  login ||--o{ accepted_cases : "接案"

  reports {
    int id PK
    int category_id FK
    int location_id FK
    string description_place
    string description_situation
    string image_path
    string status
    int query_count
    datetime created_at
  }
  accepted_cases {
    int report_id FK
    int maintenance_id FK
    datetime accepted_at
  }
  login {
    int id PK
    string username
    string password
    string role
  }
  categories {
    int id PK
    string name
  }
  location {
    int id PK
    string name
  }
  Announce {
    int ID PK
    string Title
    string Content
  }
  QA {
    string Question
    string Answer
  }
```

`QA` 在資料庫中的實際名稱是 `` `Q&A` ``。[`database/schema.sql`](database/schema.sql) 依程式中的 SQL 查詢整理而成，並附虛構範例資料；欄位長度與型別為參考值，不是原始資料庫的匯出檔。

## 專案結構

```text
.
├── src/Main/
│   ├── Main.java                 # 程式進入點
│   ├── Style.java                # 共用配色與字型
│   ├── JavaFxFontTransfer.java   # AWT 與 JavaFX 樣式轉換
│   ├── StartPage/                # 身分選擇與登入視窗
│   ├── UserPage/                 # 報修、進度查詢、Q&A
│   └── MaintenancePage/          # 接案、月曆、Q&A 管理、公告
├── database/schema.sql           # 建表語法與範例資料
└── docs/                         # 網頁展示版與截圖
```

## 本機執行

### 1. 環境需求

- JDK 17 以上
- [JavaFX SDK](https://openjfx.io/)，版本需與 JDK 相容
- MySQL 8 與 [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/)

### 2. 下載專案

```bash
git clone https://github.com/karen623/-Final-Project.git
cd ./-Final-Project
```

資料夾名稱以 `-` 開頭，請用 `./-Final-Project`，直接輸入 `cd -Final-Project` 會被當成參數。

### 3. 建立資料庫

```bash
mysql -u root -p < database/schema.sql
```

這會建立 `repair_system` 資料庫，以及維修人員測試帳號 `demo`／`demo1234`。

### 4. 修改連線設定

連線網址、帳號與密碼目前分別寫在下列檔案，請改成你自己的資料庫：

- `StartPage/LoginDialog.java`
- `UserPage/`：`UserPage.java`、`ReportPage.java`、`CheckPage.java`、`QAPageForUser.java`
- `MaintenancePage/`：`MaintenanceAcceptPage.java`、`SchedulePage.java`、`QAPageForMaintenance.java`、`AnnouncePage.java`

### 5. 編譯與執行

macOS / Linux：

```bash
export FX=/path/to/javafx-sdk/lib
export DRIVER=/path/to/mysql-connector-j.jar

javac -encoding UTF-8 --module-path "$FX" \
  --add-modules javafx.controls,javafx.swing \
  -d bin $(find src/Main -name '*.java')

java --module-path "$FX" --add-modules javafx.controls,javafx.swing \
  -cp "bin:$DRIVER" Main.Main
```

使用 Eclipse：匯入專案後，將 JavaFX 與 Connector/J 加入 Build Path，並在 `Main.java` 的 VM arguments 加上：

```text
--module-path "JavaFX SDK 的 lib 路徑" --add-modules javafx.controls,javafx.swing
```

## 網頁展示版

`docs/index.html` 是單一檔案，沒有後端也不需要建置，直接用瀏覽器就能開啟。與桌面程式的差異：

- 送出報修後會顯示回報編號
- 月曆標示每天的案件數，並列出當天所有案件
- 表單會檢查必填欄位，刪除 Q&A 前會再次確認
- 照片只在本頁預覽，不會上傳

GitHub Pages 設定：**Settings → Pages → Deploy from a branch**，選擇 `main` 與 `/docs`。

## 已知限制與後續改進

- 將分散的資料庫連線設定集中到不進版控的設定檔。
- Q&A 與公告的寫入改用 `PreparedStatement`，密碼改以雜湊儲存。
- 送出報修後顯示回報編號，並自動返回使用者首頁。
- 月曆目前每天只顯示一筆案件，應支援同日多筆。
- 在「新增 Q&A」視窗按取消時，不應寫入資料。
- 地圖頁（`MapPage`）尚未實作。

## 貢獻者

本專案由課程小組共同開發。此 repo 為 [hayden060504/-Final-Project](https://github.com/hayden060504/-Final-Project) 的 fork，原始開發紀錄詳見 [Contributors](https://github.com/hayden060504/-Final-Project/graphs/contributors)。
