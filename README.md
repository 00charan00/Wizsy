# Wizsy (Android)

An offline-first Android starter app using Kotlin, Jetpack Compose, Room, and DataStore dependency support.

## Features
- Six sections — Home, Money, Calendar, Insights, Friends, Profile — in a bottom navigation bar (side rail on tablets / landscape).
- **Plan** (calendar section 1): pick a category and tap dates — Mandatory office, My office plan, Planned WFH, Holiday, Prod issue support, Prod deployment. Support/deployment are tags, so you can still mark Office/WFH/Leave on those days. Weekly alternating pattern (e.g. 3 days / 4 days) for either office category.
- **Mark** (calendar section 2): Office / WFH / Leave per day; leave asks for the type (Annual / Sick / Casual) and shows what's left.
- Calendar weeks start on Sunday. Every category has its own colour.
- Yearly leave entitlement (annual, sick, casual); marking leave reduces the balance.
- Monthly target as a number of office days; office on mandatory days, on your own planned days and extra days are tracked separately.
- Home dashboard, Insights (yearly charts, mandatory attendance, prod support/deployment counts, leave usage).
- Reminders: every hour 9 AM–9 PM until today is marked (weekdays and any planned day, not holidays) and 9:30 PM "tomorrow's plan".
- Auto-mark by location: Office via geofence (~10 min dwell); Home → WFH from 12 PM on working days. A later office visit upgrades an auto-WFH. Never overwrites manual marks.
- Friends: share your calendar file on WhatsApp (plan only, or plan + attendance); open a friend's file with the app to view their calendar or compare office days side by side.
- Share the month's plan calendar as an image on WhatsApp.
- Profile, optional biometric lock, backup & restore (JSON), CSV import (dates become Mandatory office days).
- Google Drive sync with friends: the app uploads your calendar to a Drive folder it creates (share it with friends as Viewer); link a friend's folder once, then tap Sync to load their latest file. Optional daily upload.
- Room/SQLite local storage; no account or backend. Internet is used only for Google Drive sync. Older data is migrated (planned days → Mandatory office).

## Money (personal finance module)
Offline, INR-only personal finance, reached from the **Money** tab (drawer with 13 sections: Overview, Accounts, Transactions,
SMS Inbox, Credit Cards, Scheduled Payments, RD, FD, Provident Fund, Reports, Calculators, Financial Calendar, Backup & Restore).

- **Storage:** separate `finance.db`, encrypted with SQLCipher (AES-256). The random key is wrapped by an Android Keystore key.
  Finance data is excluded from Android cloud backup / device transfer (`res/xml/data_extraction_rules.xml`).
- **Money is stored as paise (Long)**; ids are random UUIDs so merge-restore can match records across phones.
- **Accounting rules** live in `finance/domain/Ledger.kt`: transfers, card bill payments, investments and adjustments are never income/expense;
  refunds reduce spending; pending SMS never touch balances.
- **SMS pipeline:** `SmsReceiver` → `SmsParser` (rule-based, offline) → pending review → user confirms → posted. OTP, promotional, failed,
  future-dated and balance-enquiry messages are ignored.
- **Backup:** one versioned JSON file (format 3) with office + finance + all settings, SHA-256 checksum, per-table record counts and optional
  AES-256-GCM encryption (PBKDF2 passphrase = recovery key). Monthly automatic backup to a folder you pick, verified after writing,
  keeps the last 12+. Full and merge restore, with an automatic safety backup first. Older office-only backups (format 1–2) still restore.
- **Schema changes:** bump `FinanceDatabase.VERSION`, add a Migration, commit `app/schemas/`. Never use destructive migration.
  Raw DB files are also copied to no-backup storage before the first launch of each new app version (`MigrationGuard`).
- Unit tests: `./gradlew :app:testDebugUnitTest` (SMS parser incl. the 4 reference messages, ledger rules, interest maths, backup codec).

## Open in Android Studio
1. Extract the ZIP.
2. Open the `Wizsy` folder in Android Studio.
3. Allow Gradle sync and install the Android SDK platform 35 if prompted.
4. Run the `app` configuration on an Android device or emulator (Android 8.0 / API 26 or newer).

## Google Drive sync setup (one time)
Drive sync needs a Google Cloud project so Google lets the app ask for Drive access. No keys or secrets go into the app.

1. Go to https://console.cloud.google.com, create a project (e.g. "Wizsy").
2. **APIs & Services → Library** → enable **Google Drive API**.
3. **OAuth consent screen** (Google Auth Platform) → User type **External**, app name, your email.
   - **Data access / Scopes**: add `.../auth/drive.file` and `.../auth/drive.readonly`.
   - **Audience / Test users**: add your Gmail and every friend's Gmail who will use the app.
4. **Credentials → Create credentials → OAuth client ID → Android**:
   - Package name: `com.charan.officetracker` (the app's install ID, kept from before the rename to Wizsy so existing installs update in place)
   - SHA-1: the signing certificate of the APK you install. For the debug build:
     `keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android` (or `./gradlew signingReport`).
     If you sign a release APK for friends, add a second Android client with the release key's SHA-1.
5. Install the same APK on your friends' phones (same signing key = same SHA-1).

In the app (Friends tab): **Set up my Drive folder** → **Open to share** → share the folder with friends' Gmail as *Viewer* → **Copy link** and send it. Friends do the same; you add each friend with **Add friend from Drive folder link**, then tap ↻ **Sync** whenever you want their latest plan.

Notes: while the consent screen is in *Testing*, Google may ask you to sign in again after about a week. `drive.readonly` is a restricted scope, so a public Play Store release would need Google's verification; for you and your friends (test users) it works as is.

## CSV format
```csv
date
2027-01-04
2027-01-08
2027-01-12
```

## Important notes
- This is a source project, not a prebuilt APK. It needs to be built in Android Studio.
- The current UI is a functional first implementation; automated reminders, robust backup/restore, and polished reporting are planned follow-ups.
- Export/import validation currently supports simple one-column CSV files with ISO dates.
