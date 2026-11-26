# CC Coin Earning — Free Fire Esports Tournament & Wallet Platform

**CC Coin Earning** is a native Android application built with **Kotlin**, **Jetpack Compose (Material 3)**, **Firebase Authentication (Google Sign-In via Credential Manager)**, and **Cloud Firestore**.

## Features Implemented
- **Esports Neon Design System**: Deep Black (`#080B12`), Dark Navy (`#101827`), Neon Cyan (`#00E5FF`), Electric Purple (`#8B5CF6`), Coin Gold (`#FACC15`), glassmorphic cards, animated CC Coin logo, live notification ticker, and adaptive navigation (`NavigationBar` on phones, `NavigationRail` on tablets/foldables).
- **Authentication & Free Fire UID Verification**:
  - Google Sign-In via Android Jetpack `CredentialManager` (`GetSignInWithGoogleOption`).
  - One-time player registration capturing Username, unique 6–15 digit Free Fire UID (`/uidRegistry`), Phone Number, UPI ID, and optional Referral Code.
  - Real-time account and Free Fire UID ban enforcement with a full-screen `BannedFullScreenModal` and Support Appeal link.
- **Referral System**:
  - Atomic Firestore transaction credits ₹5 promotional coins to the referrer when a referred player completes registration, preventing self-referrals and duplicate rewards.
- **Tournament System**:
  - **Battle Royale**: Solo, Duo, Squad, 1v1, and 50 BR (strictly excludes Solo vs Squad).
  - **Clash Squad**: 1v1, 2v2, 3v2, 4v4 (Booyah pool, no per-kill reward).
  - **Lone Wolf**: 1v1 Entry ₹10, 100 Slots.
  - Atomic slot booking (`tournaments/{id}/slots/{slotNumber}` + `userLocks/{userId}` + `uidLocks/{ffUid}` + `joinHistory`) preventing duplicate bookings, automatically closing full brackets, and unlocking Room ID & Password only for joined participants.
- **Wallet, Dynamic UPI QR & Withdrawals**:
  - Dynamic ISO/IEC 18004 QR code rendered in Compose (`upi://pay?pa=ADMIN_UPI&pn=CCCoinEarning&am=AMOUNT&tn=USERID_TXNID`) using the administrator-configured UPI ID (`/appConfig/settings`).
  - Direct UPI intent launcher, UTR submission form with 24-hour pending countdown timer, withdrawal requests with admin-configurable min/max limits, and full transaction ledger.
- **Hidden Admin Console (5-Tap Entry)**:
  - Tap the CC Coin header 5 times to open Admin Security Gate (requires verified Admin Google account + SHA-256 Admin Security PIN stored in `/adminSecrets/pin`).
  - Manage Users & Promo adjustments, Create/Edit/Delete Tournaments, Publish Room IDs & Passwords, Approve/Reject Deposits & Withdrawals, View Permanent Match Join History, Configure UPI/Bank/Support settings, Ban/Unban Accounts & UIDs, and Publish Announcements / Inspect Audit Logs.

## Project Structure
- `app/src/main/java/com/example/data/model/`: Firestore models & `UiState`.
- `app/src/main/java/com/example/data/firebase/`: Named Firestore error handling, `GoogleAuthHelper` (Credential Manager), and `OnboardingPreferences` (DataStore).
- `app/src/main/java/com/example/data/repository/`: `UserRepository`, `TournamentRepository`, `WalletRepository`, `AdminRepository`.
- `app/src/main/java/com/example/ui/`: Theme, custom QR matrix generator, esports components, 33 screens across Auth, Home, Matches, Wallet, Community, and Admin, plus `CCCoinNavGraph`.
- `firestore.rules` & `firebase-blueprint.json`: Zero-trust Cloud Firestore rules and schema blueprint.
- `firestore.test.js`: Automated Firestore Security Rules test suite.

## Setup & Deployment
1. **Firebase Configuration**: Ensure `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` match your provisioned Firebase project and named Firestore database.
2. **Deploy Security Rules**:
   ```bash
   firebase deploy --only firestore:rules
   ```
3. **Run Firestore Rules Emulator Tests**:
   ```bash
   firebase emulators:exec --only firestore "node --test firestore.test.js"
   ```
4. **Build Android APK**:
   ```bash
   gradle :app:assembleDebug
   ```
5. **Initial Admin Setup**: Sign in with the authorized admin Google account, tap the CC Coin header 5 times to set your Admin Security PIN, configure your live UPI ID in **UPI & Support Settings**, and publish starter tournaments from the Admin Command Center.
