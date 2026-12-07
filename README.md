# 台股行情 TWSE

串接臺灣證券交易所 OpenAPI 的上市個股行情 App，可以查詢每日收盤行情、排序、搜尋，並查看個股的估值資訊。

## 功能

- **股票清單**
    - 合併三支 API 的資料，每列顯示名稱、代號、收盤價和漲跌。
    - 收盤價高於月平均價顯示紅字，低於顯示綠字。
    - 漲跌價差為正顯示紅色，為負顯示綠色，平盤用中性色。
- **排序**
    - 用 bottom sheet 選擇排序欄位，預設依成交金額降序。
    - 可以排序的欄位：成交金額、成交量、漲跌幅、收盤價、殖利率、本益比、股票代號。
- **搜尋**：用股票代號或名稱篩選。
- **個股詳細頁**
    - 顯示開盤、最高、最低、收盤、月平均價、成交量、成交筆數、成交金額，以及本益比、殖利率(%)、股價淨值比。
    - 價格區間卡片會標出收盤價在當日高低價之間的位置。
    - 詳細頁頂部的收盤價和漲跌與昨收比較，與月平均價的差距另外標示在價格區間卡片。
- **下拉更新**，載入失敗時可以重試。
- **外觀主題**：可以選擇跟隨系統、淺色或深色，設定會保存下來。
- **螢幕轉向**：轉向後保留搜尋條件、排序和捲動位置；從詳細頁返回清單時，也會回到原本的位置。

## 架構

採用 MVVM，分成 data 和 ui 兩層，用 Hilt 注入依賴。

```
com.wen.twse
├── data
│   ├── remote        # Retrofit API 和 DTO
│   ├── mapper        # DTO 轉成 domain model，合併三支 API 的資料
│   ├── model         # Stock、MarketSnapshot
│   ├── repository    # StockRepository
│   ├── error         # 把例外轉成 DataError
│   └── preferences   # DataStore 保存主題設定
├── di                # Hilt modules
└── ui
    ├── list          # 股票清單、搜尋、排序
    ├── detail        # 個股詳細頁
    ├── settings      # 主題設定
    ├── common
    └── theme         # Compose 主題
```

- ViewModel 用 `StateFlow` 提供 UI state，Fragment 在 `repeatOnLifecycle` 裡收集。
- 漲跌方向、顯示文字這類判斷都在 UI model（`StockItem`、`StockDetail`）裡先算好，Adapter 只負責綁定畫面。

## 資料處理

使用的 API：

| API | 內容 |
|---|---|
| `/exchangeReport/STOCK_DAY_ALL` | 上市個股日成交資訊 |
| `/exchangeReport/STOCK_DAY_AVG_ALL` | 上市個股日收盤價及月平均價 |
| `/exchangeReport/BWIBBU_ALL` | 上市個股日本益比、殖利率及股價淨值比 |

- 三支 API 用 coroutine `async` 同時請求。以 `STOCK_DAY_ALL` 為主，依股票代號合併月平均價和估值資料。
- API 回傳的值都是字串。價格和比率轉成 `BigDecimal`，避免浮點數誤差；空值或無法解析的值轉成 `null`，畫面上顯示 `--`。
- 交易日期是民國年格式，轉換成西元日期。
- 網路錯誤依類型分成連線失敗、逾時、伺服器錯誤和資料格式錯誤，各自顯示對應的訊息。
- 使用 OkHttp HTTP 快取。TWSE 的回應帶有 `ETag` 和 `Last-Modified`，資料沒變時伺服器會回 304，不會重新下載整份資料。

## 畫面設計說明

- 清單採精簡列表，只放比較時最常用的數字；完整資訊放在詳細頁，避免每張卡片的資訊太多，不好快速瀏覽。
- 排序列固定在清單上方，隨時可以看到目前用哪個欄位、哪個方向排序，也可以直接切換升降序。
- 紅漲綠跌依照台股慣例。

## 技術

- Kotlin、XML + ViewBinding
- 部分元件用 Jetpack Compose（排序 bottom sheet、價格區間卡片），透過 `ComposeView` 嵌入
- Material Design 3
- Hilt、Coroutines / Flow
- Retrofit、OkHttp、kotlinx.serialization
- Navigation、DataStore

## 測試

- **單元測試**：API 資料合併和轉換、錯誤分類、數字格式化、排序、清單和詳細頁的 ViewModel、漲跌方向判斷。
- **UI 測試**：用假的 Repository 取代網路，測試清單載入、搜尋、無結果、進入詳細頁再返回、載入失敗後重試、切換排序欄位。

## 建置環境

- minSdk 24、targetSdk 36、compileSdk 37
- JDK 17 以上