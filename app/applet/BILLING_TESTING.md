# Play Console In-App Billing Testing Guide

## Overview
- **App:** LAMPO Note
- **Product ID (SKU):** `remove_ads_permanently`
- **Product Type:** Non-consumable (One-time in-app purchase)
- **Billing Client:** Google Play Billing Library 7.x (`com.android.billingclient:billing-ktx`)

---

## Prerequisites (Play Console Setup)

1. **Create In-App Product in Google Play Console**:
   - Navigate to **Monetize** -> **Products** -> **In-app products**.
   - Click **Create product**.
   - **Product ID**: `remove_ads_permanently` (exact match required).
   - **Name**: `LAMPO Note - Remove Ads & Permanent Cosmic Access`
   - **Description**: `Permanent removal of banner and interstitial ads, plus lifetime premium access.`
   - Set price and click **Save** -> **Activate**.

2. **Configure License Testers**:
   - Go to **Setup** -> **License testing**.
   - Add your Google account email (`your-email@example.com`) to the license testers list.
   - Set **License response** to `RESPOND_NORMALLY`.

3. **Upload Release AAB to Internal Testing Track**:
   - Go to **Release** -> **Testing** -> **Internal testing**.
   - Create a new release and upload the signed release AAB (`app-release.aab`).
   - Add your tester account to the testers list for the internal test track.
   - Accept the opt-in invite via the provided URL on your testing device.
   - Install the app directly from the Google Play Store via the internal testing link (Play Billing requires the app to be installed by Play Store or signed with the matching uploaded certificate and matching version code).

---

## Step-by-Step Testing for the 5 Scenarios

### Scenario 1: Successful Purchase ("Always Approves")
1. Open the app on the test device.
2. Tap the crown / diamond icon in the top bar to open the **Premium / Remove Ads** screen.
3. Tap **Purchase / Remove Ads Permanently**.
4. The Google Play purchase bottom sheet will appear.
5. Select the test payment method: **"Test card, always approves"**.
6. Tap **1-Tap Buy**.
7. **Expected Results**:
   - Play Billing completes with `BillingResponseCode.OK`.
   - `handlePurchase()` acknowledges the purchase token.
   - `MonetizationManager` sets `isAdFree = true`.
   - Banner ads and reward buttons disappear.
   - App displays confirmation snackbar/dialog.

---

### Scenario 2: Cancelled / Declined Transaction
1. Open the **Premium / Remove Ads** screen in the app.
2. Tap **Purchase / Remove Ads Permanently**.
3. In the Google Play purchase bottom sheet:
   - **Case A (User Cancel):** Tap outside the bottom sheet or press the Android back button.
   - **Case B (Declined):** Select test instrument **"Test card, always declines"** and proceed.
4. **Expected Results**:
   - Play Billing logs `BillingResponseCode.USER_CANCELED` (or payment decline error).
   - App remains stable with no crashes or freezes.
   - Ad-free state remains `false`.
   - Ad units and reward options remain visible and operational.

---

### Scenario 3: Restore Purchases / Clean Reinstall
1. Ensure the Google account on the device already completed the purchase in Scenario 1.
2. Clear app storage (`Settings -> Apps -> LAMPO Note -> Storage -> Clear Data`) or uninstall and reinstall the app from Google Play.
3. Launch the app.
4. `BillingManager.queryPurchases()` runs automatically on startup during `BillingClientStateListener.onBillingSetupFinished()`.
5. You can also tap **Restore Purchases** in the Premium dialog.
6. **Expected Results**:
   - Active purchase for `remove_ads_permanently` with state `PURCHASED` is found in the returned purchase list.
   - `onPurchaseComplete(true)` is invoked.
   - `isAdFree` is restored to `true` without charging the user again.

---

### Scenario 4: Pending Transaction ("Slow Test Card")
1. In Play Console license testing, choose or configure payment method test instrument: **"Slow test card, approves after a few minutes"**.
2. Open the app and initiate purchase of `remove_ads_permanently`.
3. Complete the purchase with the slow test card.
4. **Expected Results**:
   - Play Billing returns `Purchase.PurchaseState.PENDING`.
   - The app does NOT grant ad-free status immediately while pending.
   - Once Google Play processes and approves the purchase (or when next launching the app after notification):
     - `queryPurchases()` or `onPurchasesUpdated()` detects `PurchaseState.PURCHASED`.
     - App acknowledges purchase and grants ad-free entitlement.

---

### Scenario 5: Offline Entitlement Persistence
1. With the app in the purchased (Ad-Free) state from Scenario 1 or 3, turn on Airplane mode (disable Wi-Fi and mobile data).
2. Force stop the app from Android Settings (`Force Stop`).
3. Re-launch the app completely offline.
4. **Expected Results**:
   - Even though `startConnection()` cannot connect to Google Play servers immediately, `MonetizationManager` reads the locally cached entitlement from encrypted SharedPreferences (`KEY_IS_AD_FREE = true`).
   - The app remains ad-free and does not revert to showing ads.
   - When network connectivity is restored later, background purchase reconciliation maintains state.
