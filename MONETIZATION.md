# LAMPO Note — Monetization & Release Configuration

This document describes every monetized/gated feature in the app, the ad & billing identifiers currently configured, and the steps to switch from Google's official test IDs to production IDs before releasing on Google Play.

---

## 1. Gated Features

| Feature | Gate Mechanism | Where Gated | How It Unlocks |
| :--- | :--- | :--- | :--- |
| **Gemini AI Co-Writer (`Finish & Expand Note`)** | 2 Rewarded Ads -> 24h access, capped at **20 requests/day** | `NoteEditorScreen.kt` (`onTriggerAiExpand`), `AiNoteSuggestionBottomSheet.kt` (`runGeneration()`), `MonetizationManager.kt` (`consumeAiUsage()`) | Watch **2 rewarded video ads** (`AiUnlockDialog.kt` or `MonetizationHubSheet.kt`). Rewards are granted strictly inside `OnUserEarnedRewardListener.onUserEarnedReward`. |
| **24-Hour Ad-Free Pass (Home Banner Removal)** | 1 Rewarded Ad -> 24h ad-free (`isAdFree`) | `BannerAdDisplayManager.kt` (`BannerAdView` returns early when `isAdFree == true`), `LampoBannerAd.kt`, `HomeScreen.kt` | Watch **1 rewarded video ad** in `MonetizationHubSheet.kt` (`Watch Rewarded Ad`). Rewards are granted strictly inside `OnUserEarnedRewardListener.onUserEarnedReward`. |
| **Permanent Ad Removal (`$2.99` IAP)** | Non-consumable Google Play Billing purchase (`remove_ads_permanently`) | `BannerAdDisplayManager.kt`, `BillingManager.kt`, `MonetizationManager.kt`, `MonetizationHubSheet.kt` | Purchase via `BillingManager.launchPurchaseFlow(activity)` or restore an existing Play purchase via `BillingManager.restorePurchases(...)`. Entitlement activates **only** after Google Play returns `PurchaseState.PURCHASED` and `acknowledgePurchase` succeeds. On non-Play installs or when Play Billing is unavailable, no unlock occurs and the UI displays `"Purchases are only available in the Google Play version."` |

> **Free Features:** Note creation/editing, local Room persistence, 2D themes & vibes, ambient soundscapes, Pomodoro focus timer, offline translator, TTS reader, PIN/biometric note lock, and the Cosmic Muse prompt vault are completely free and ungated.

---

## 2. Identifiers to Replace Before Release

All AdMob IDs are centralized in **`app/src/main/java/com/example/monetization/AdMobConstants.kt`** (referenced by `MonetizationConfig.kt`, `MonetizationManager.kt`, `LampoBannerAd.kt`, and `BannerAdDisplayManager.kt`), with the AdMob App ID also declared in **`app/src/main/AndroidManifest.xml`**.

| Identifier | Current Test / Config Value | Where Configured | Replace Before Release? |
| :--- | :--- | :--- | :--- |
| **AdMob App ID** | `ca-app-pub-3940256099942544~3347511713` *(Google Test App ID)* | `AdMobConstants.ADMOB_APP_ID` & `app/src/main/AndroidManifest.xml` (`com.google.android.gms.ads.APPLICATION_ID`) | **Yes** — set your production AdMob App ID in both places |
| **Banner Ad Unit ID** | `ca-app-pub-3940256099942544/6300978111` *(Google Test Banner ID)* | `AdMobConstants.BANNER_AD_UNIT_ID` | **Yes** — set your production Banner Ad Unit ID |
| **Rewarded Ad Unit ID** | `ca-app-pub-3940256099942544/5224354917` *(Google Test Rewarded ID)* | `AdMobConstants.REWARDED_AD_UNIT_ID` | **Yes** — set your production Rewarded Ad Unit ID |
| **Permanent Ad-Free SKU** | `remove_ads_permanently` | `MonetizationConfig.SKU_PERMANENT_REMOVE_ADS` | **Match Play Console** — create this exact non-consumable one-time product ID in Google Play Console |

---

## 3. Switching From Test IDs to Production IDs

1. **Create your AdMob App & Ad Units** in the [Google AdMob Console](https://admob.google.com/):
   - Create an Android app and copy its **App ID** (`ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY`).
   - Create an **Anchored Adaptive Banner** ad unit and copy its **Ad Unit ID**.
   - Create a **Rewarded** ad unit and copy its **Ad Unit ID**.
2. **Update `AdMobConstants.kt`**:
   - Replace `ADMOB_APP_ID`, `BANNER_AD_UNIT_ID`, and `REWARDED_AD_UNIT_ID` in `app/src/main/java/com/example/monetization/AdMobConstants.kt`.
3. **Update `AndroidManifest.xml`**:
   - Update `<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID" android:value="..." />` in `app/src/main/AndroidManifest.xml` to match `AdMobConstants.ADMOB_APP_ID`.
4. **Configure Google Play Billing Product**:
   - In **Google Play Console -> Monetize -> Products -> One-time products**, create a non-consumable product with Product ID **`remove_ads_permanently`** (matching `MonetizationConfig.SKU_PERMANENT_REMOVE_ADS`), set the price (update `MonetizationConfig.PERMANENT_PREMIUM_PRICE` if different from `"$2.99"`), and activate it.
5. **Verify Before Production Rollout**:
   - Upload a signed build to Google Play Internal Testing, add license testers in Play Console, verify real test purchases + `Restore Purchases`, and verify production ads only on real store-distributed / test-device-registered builds (never click live production ads on development devices).
