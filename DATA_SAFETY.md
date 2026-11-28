# Google Play Console — Data Safety Form Guide for LAMPO Note

This document specifies the exact answers for the **Data Safety** questionnaire in Google Play Console for **LAMPO Note**.

---

### 1. Data Collection Overview
* **Does your app collect or share any of the required user data types?**
  * **Yes** (Collected/Shared via Google AdMob and Google Play Billing).
* **Is all of the user data collected by your app encrypted in transit?**
  * **Yes** (All network traffic uses secure HTTPS/TLS 1.3).
* **Do you provide a way for users to request that their data be deleted?**
  * **Yes** (Local data can be cleared or deleted in-app; remote privacy requests handled via omegalampo7@gmail.com).

---

### 2. Specific Data Types Declared

#### A. Device or other IDs
* **Collected?** Yes.
* **Shared?** Yes (Shared with Google AdMob).
* **Purpose:**
  * Advertising or marketing (Delivering banner & rewarded ads according to user consent).
  * Analytics / Fraud prevention.
* **Ephemeral processing?** No.
* **Is this data required or optional?** Required for free ad-supported tier.

#### B. Financial Info (Purchase history)
* **Collected?** Yes (Handled by Google Play Billing).
* **Shared?** No (Stored and verified through Google Play).
* **Purpose:**
  * App functionality (Activating and restoring the "Remove Ads Permanently" license).
* **Is this data required or optional?** Optional (Only when user purchases ad removal).

#### C. App info and performance (Diagnostics)
* **Collected?** Yes (Crash logs & performance diagnostics via Google Play Services).
* **Shared?** Yes (With Google Play / AdMob).
* **Purpose:**
  * Analytics & app functionality (Troubleshooting and stability).

#### D. Personal Information (Name, Email, Address)
* **Collected?** **No**. LAMPO Note requires no registration or personal account.

#### E. Photos, Videos, Audio, Files
* **Collected?** **No**. Note content, audio synthesizer files, and book pages stay 100% locally on device in SQLite (Room DB).

---

### 3. Gemini AI Co-Writer Disclosure
* When users opt-in to request a writing continuation, prompt excerpts are transmitted via HTTPS to the Google Gemini API solely for response generation.
* User text is **not** retained for model training or shared with other third parties.

---

### 4. Official Privacy Policy URL
* Hosted GitHub Pages URL: `https://<user-github>.github.io/LampoNote/privacy-policy.html`
* Contact Email: `omegalampo7@gmail.com`
