# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

**Wizsy** (formerly Office Day Tracker): single-module (`:app`) Android app. Kotlin package / namespace `com.charan.wizsy`; `applicationId` is still `com.charan.officetracker` (see the rename notes below). Kotlin + Jetpack Compose (Material 3), Room (KSP), DataStore, WorkManager, Play Services (location/auth). minSdk 26, compile/target SDK 35, JVM 17. Offline-first: no backend; network is used only for Google Drive sync with friends (`data/DriveApi.kt`, `DriveSync.kt`). `README.md` describes user-facing features and the one-time Google Cloud OAuth setup that Drive sync needs.

## Commands

Windows host: use `gradlew.bat` (or `./gradlew` from bash).

```
./gradlew :app:assembleDebug                 # build debug APK
./gradlew :app:installDebug                  # install on connected device/emulator
./gradlew :app:testDebugUnitTest             # all JVM unit tests
./gradlew :app:testDebugUnitTest --tests "com.charan.wizsy.finance.SmsParserTest"   # one class
./gradlew :app:testDebugUnitTest --tests "*SmsParserTest.someTestName"                       # one test
./gradlew :app:lintDebug                     # Android lint
./gradlew signingReport                      # SHA-1 needed for the Drive OAuth client
```

Unit tests (JUnit 4, `app/src/test`) cover only the pure finance domain: SMS parser (including 4 reference messages), ledger rules, interest maths, backup codec. There are no instrumented tests.

## Architecture

**No DI framework.** Singletons are `object`s or `companion object { fun get(context) }` (e.g. `TrackerDatabase.get`, `FinanceDatabase.get`). ViewModels are `AndroidViewModel`s obtained with `viewModel()` and build their own repositories from the `Application`.

**Navigation** is not Jetpack Navigation: `ui/AppRoot.kt` gates loading → biometric lock → create profile → main app, then `MainNavigation` switches a `rememberSaveable` `Area` enum: `HUB` (`ui/HubScreen.kt`, greeting + Office/Money tracker cards), `OFFICE` (`OfficeTab` enum — Today/Calendar/Insights/Friends — inside `NavigationSuiteScaffold`, bottom bar / rail), `MONEY` and `PROFILE`. Back always steps towards the hub. The Money tracker (`finance/ui/FinanceRoot.kt`) has its own grouped drawer with a `Section` enum and an `onExit` back to the hub. Intents (shared friend `.json` files, reminder actions) arrive in `MainActivity` and are passed down as `pendingImport` / `pendingMarkDate`.

**Two separate databases — keep them isolated:**
- `data/TrackerDatabase.kt` — `wizsy.db` (renamed from `office_tracker.db` on first launch by `renameLegacyFile`), office tracking + friends. Plain Room, `exportSchema = false`, hand-written `MIGRATION_x_y`s. `SCHEMA_VERSION` must be kept in sync with `@Database(version)` (it is recorded in backups). Domain model: one `DayEntity` per date with a `plan` (`DayPlan`), an actual `status` (`DayStatus`), prod-support/deployment tags, and `autoMarked` (location-set marks may be upgraded; manual marks are never overwritten). Use `label()` functions / `Labels` for all user-facing category names.
- `finance/data/FinanceDatabase.kt` — `finance.db`, encrypted with SQLCipher; the random raw key is wrapped by an Android Keystore key (`finance/security/SecretStore.kt`). `exportSchema = true` → `app/schemas/`. Schema change: bump `FinanceDatabase.VERSION`, add to `MIGRATIONS`, commit the exported schema. **Never use destructive migration.** If the key is lost the old DB is moved aside, not deleted.
- `MigrationGuard` (in `WizsyApp.kt`) copies both raw DB files to no-backup storage on each app version change, before any DB is opened.

**Finance module layering** (`finance/`): `model` (entities) → `data` (DAO, repository, settings) → `domain` (pure Kotlin: `Money`, `Ledger`, `InterestCalc`, `SmsParser`) → `ui`. Rules:
- Money is stored as paise (`Long`), INR only. Record ids are random UUIDs so merge-restore can match across phones.
- Accounting rules live in `finance/domain/Ledger.kt`: transfers, card bill payments, investments and adjustments are never income/expense; refunds reduce spending; pending SMS never affect balances.
- SMS pipeline: `finance/sms/SmsReceiver` → `SmsParser` (offline, rule-based) → pending review → user confirms → posted. OTP/promotional/failed/future-dated/balance-enquiry messages are ignored.

**Backup** (`finance/backup/`): `BackupEngine` collects office DB + finance DB + `SettingsRepository` + `FinanceSettingsRepository` exports into one JSON (`BackupCodec.FORMAT_VERSION` = 3) with SHA-256 checksum, per-table counts and optional AES-256-GCM (PBKDF2 passphrase). Writes are read back and verified; restores (full or merge) first write a safety backup. Older office-only formats 1–2 (`data/BackupManager.kt`) must still restore. **When adding a table, entity field, or setting, update the backup collect/restore path and codec too.** Finance data is excluded from Android cloud backup via `res/xml/data_extraction_rules.xml`.

**Device sync** (`sync/`, phone ↔ tablet over Nearby Connections, `play-services-nearby` pinned to 19.3.0 because 19.4+ needs Kotlin ≥ 2.3 metadata). `SyncStore` (in `noBackupFilesDir`) holds a random device id, the `DeviceRole` (MAIN = receives SMS, advertises and merges; COMPANION = no SMS UI/receiver/notifications, discovers) and per-peer record fingerprints from the last sync. `SyncMerge` (pure, unit-tested) does a three-way merge of `OfficeModule`/`FinanceModule` tables against those fingerprints, which detects edits *and* deletions without change tracking; conflicts → newer `updatedAt`, else the main device; on a first sync a fresh device adopts the other's data. `DeviceSync` runs the protocol (code confirm → companion sends DATA → main merges, applies, sends RESULT → companion applies, ACKs → both store the base). Only data tables sync, never settings. New tables sync automatically via the backup modules; if a table's primary key isn't `id`, add it to `SyncMerge.KEY_FIELDS`.

**Rename from Office Day Tracker to Wizsy (v3.0.0).** Old names are still *read* everywhere so existing installs, backups and friends keep working:
- `BackupCodec.APP_ID = "Wizsy"`; `LEGACY_APP_ID = "OfficeDayTracker"` is accepted. The app id is the AES-GCM AAD, so decryption must use the id stored in the file's metadata.
- Backup file prefixes `wizsy-*`; `BackupEngine` also lists/prunes `office-days-*`. Drive share files `wizsy-share-*`; `FriendShare.shareIdOf` / `DriveApi.listShareFiles` also match `office-days-share-*`.
- WorkManager stores worker class names, so `BootReceiver` (on `MY_PACKAGE_REPLACED`) re-enqueues periodic work; `FinanceReminders` uses `UPDATE`, not `KEEP`.
- Deliberately unchanged: `applicationId` `com.charan.officetracker` (a new id installs as a separate app without the data, and the Drive OAuth client is registered to it) and the Keystore alias `officetracker_finance_master` in `SecretStore` (a new alias can't unwrap the finance DB key).

**Background work** is WorkManager `CoroutineWorker`s nested inside scheduler objects: `notify/Reminders` (hourly 9 AM–9 PM until today is marked, 9:30 PM tomorrow's plan), `data/AutoBackup` (monthly), `data/DriveSync.UploadWorker` (daily optional), `finance/notify/FinanceReminders`. Location auto-marking: `location/OfficeGeofence` + `GeofenceReceiver` + `AutoMark`; `BootReceiver` re-registers geofences after reboot/update.
