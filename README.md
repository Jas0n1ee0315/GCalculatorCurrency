# GCalculatorCurrency

An **LSPosed (libxposed API 102)** module that force-enables **Unit & Currency Conversion ("Rosetta")** in Google Calculator 10.0+ (`com.google.android.calculator`).

## Why?

Google Calculator 10.0+ ships with built-in unit and currency conversion, but both features are gated behind server-side Phenotype feature flags under `com.google.android.calculator.device` (defaulting to `false` during staged rollout):

- `45810769` — Enables Unit Conversion (`Rosetta`) mode
- `45810770` — Enables Currency Conversion (`CurrencyFeatureImpl`)

## How It Works

- Built on **libxposed API 102** (`io.github.libxposed:api:102.0.0`) with `staticScope=true` targeting `com.google.android.calculator`.
- Uses **DexKit** to dynamically locate the obfuscated `boolean()` flag getter methods referencing `"45810769"` and `"45810770"`, so it continues working across Google Calculator updates.
- Caches resolved hook descriptors in the target app's cache directory (`gcalc_currency_hooks.properties`) keyed by APK timestamp & size for instant subsequent cold starts.
- Uses `PROTECTIVE` exception mode so hook errors never crash Google Calculator.

## Requirements

- Android 10+ (`minSdk 29`)
- LSPosed supporting **libxposed API 102**
- Google Calculator `10.0` or newer

## Installation

1. Download the APK from [Releases](../../releases) and install it.
2. Open **LSPosed Manager** and enable **GCalculator Currency** (scope is automatically set to `com.google.android.calculator`).
3. Force-stop and relaunch **Google Calculator**.
4. Switch to the **Unit Conversion** tab in the mode switcher above the keypad and select **Currency**.

## Build

```bash
./gradlew assembleDebug
```
