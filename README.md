# GCalculatorCurrency

一個基於 **LSPosed（libxposed API 102）** 的模組，用於在 Google 計算機 10.0+（`com.google.android.calculator`）強制開啟**單位與匯率轉換（Rosetta）**功能。

## 為什麼需要這個模組？

Google 計算機 10.0+ 已經內建單位與匯率轉換功能，但目前由伺服器端 Phenotype 旗標（`com.google.android.calculator.device`）分批推送控制，預設皆為 `false`：

- `45810769` — 開啟「單位轉換（Rosetta）」模式
- `45810770` — 開啟「匯率轉換（`CurrencyFeatureImpl`）」功能

## 運作原理

- 採用 **libxposed API 102**（`io.github.libxposed:api:102.0.0`），並透過 `staticScope=true` 鎖定作用域為 `com.google.android.calculator`。
- 使用 **DexKit** 依據穩定的 Phenotype 旗標字串 `"45810769"` 與 `"45810770"` 動態定位混淆後的 `boolean()` 旗標讀取方法，支援後續 Google 計算機更新而無需手動修改類名。
- 掃描結果會快取於目標 App 的快取目錄（`gcalc_currency_hooks.properties`），並以 APK 時間戳與檔案大小作為快取鍵，確保後續啟動幾乎零延遲。
- 使用 `PROTECTIVE` 例外保護模式，即使發生異常也不會導致計算機閃退。

## 系統需求

- Android 10 以上（`minSdk 29`）
- 支援 **libxposed API 102** 的 LSPosed 框架
- Google 計算機 `10.0` 或更新版本

## 安裝與使用

1. 前往 [Releases](../../releases) 下載並安裝 APK。
2. 開啟 **LSPosed Manager** 並啟用 **GCalculator Currency**（作用域已自動鎖定為 `com.google.android.calculator`）。
3. 強制停止 **Google 計算機** 後重新開啟。
4. 在鍵盤上方的模式切換列點選**單位轉換**，再選擇**匯率（Currency）**即可使用。

## 自行編譯

```bash
./gradlew assembleDebug
```

---

## English

An **LSPosed (libxposed API 102)** module that force-enables **Unit & Currency Conversion ("Rosetta")** in Google Calculator 10.0+ (`com.google.android.calculator`).

### Why?

Google Calculator 10.0+ ships with built-in unit and currency conversion, but both features are gated behind server-side Phenotype feature flags under `com.google.android.calculator.device` (defaulting to `false` during staged rollout):

- `45810769` — Enables Unit Conversion (`Rosetta`) mode
- `45810770` — Enables Currency Conversion (`CurrencyFeatureImpl`)

### How It Works

- Built on **libxposed API 102** (`io.github.libxposed:api:102.0.0`) with `staticScope=true` targeting `com.google.android.calculator`.
- Uses **DexKit** to dynamically locate the obfuscated `boolean()` flag getter methods referencing `"45810769"` and `"45810770"`, so it continues working across Google Calculator updates.
- Caches resolved hook descriptors in the target app's cache directory (`gcalc_currency_hooks.properties`) keyed by APK timestamp & size for instant subsequent cold starts.
- Uses `PROTECTIVE` exception mode so hook errors never crash Google Calculator.

### Requirements

- Android 10+ (`minSdk 29`)
- LSPosed supporting **libxposed API 102**
- Google Calculator `10.0` or newer

### Installation

1. Download the APK from [Releases](../../releases) and install it.
2. Open **LSPosed Manager** and enable **GCalculator Currency** (scope is automatically set to `com.google.android.calculator`).
3. Force-stop and relaunch **Google Calculator**.
4. Switch to the **Unit Conversion** tab in the mode switcher above the keypad and select **Currency**.

### Build

```bash
./gradlew assembleDebug
```
