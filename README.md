<div align="center">

# Pranika

### Private by design. Clear by nature.

An elegant, offline-first Android loan ledger for money lent, money borrowed, and every repayment in between.


[**Download latest release**](https://github.com/rath0darya/fundniti/releases/latest) · [**View build status**](https://github.com/rath0darya/fundniti/actions) · [**Browse source**](https://github.com/rath0darya/fundniti)

</div>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white">
  <img alt="Language" src="https://img.shields.io/badge/Kotlin-Native-7F52FF?logo=kotlin&logoColor=white">
  <img alt="UI" src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white">
  <img alt="Storage" src="https://img.shields.io/badge/Storage-Offline%20%7C%20Room-126B55">
  <img alt="Backend" src="https://img.shields.io/badge/Backend-None-success">
</p>

---

## ✨ Features

- **People & loans** — Track multiple people, loan direction, principal, monthly rate, dates, repayments and notes.
- **Chits ledger** — Create and edit chit records with a 1–12 month cycle interval, total chit amount, automatically derived per-member amount, member roster, lifting cycle, scheduled dates, equal non-lifter interest distribution and payment history.
- **Paddy ledger** — Track seasons, lots, harvest weight, cutting, storage, value and payments.
- **Interest calculation** — Fixed monthly simple interest with daily proration for partial monthly periods.
- **Repayment ledger** — Keep payment dates, methods, transaction references, and notes together.
- **Balances & insights** — Review paid amounts, outstanding balances, portfolio totals, and monthly comparisons.
- **Search & reminders** — Find loan records and schedule reminders for due dates.
- **Backup & restore** — Replace the automatic snapshot with the latest full database state; export or restore backup files.

## 🎨 Appearance

- **Premium dark appearance** with four typography sizes, an 8-point spacing rhythm, restrained amber and teal accents, and layered dark cards.
- A charcoal canvas, Syne display typography, Sora supporting typography, hairline borders, amber and teal accents, and restrained native card surfaces create a premium financial workspace.
- Android dynamic colours are intentionally disabled for a consistent ledger palette.
- Native Jetpack Compose and Material 3 interface.

## 🧮 Interest method

Pranika uses **reducing-principal simple interest**. Interest is not compounded. Repayments are replayed chronologically and allocated to accrued interest first; any remainder reduces outstanding principal. Future interest is calculated only on that reduced principal.

- Full monthly period: one complete date-to-date anniversary (for example, Dec 24 → Jan 24) earns `outstanding principal × monthly rate ÷ 100`.
- Partial monthly period: prorate the monthly interest by `elapsed days ÷ actual days in that specific date-to-date period` (including leap years).
- Interest is rounded to the nearest paise (two decimal places, half-up).
- Editing or deleting a repayment recalculates all subsequent interest from the transaction history.

**Example:** ₹10,000 at 2% per month earns ₹200 for one complete monthly period. A payment first settles accrued interest; the remainder reduces principal, and subsequent interest uses the new principal.

> Interest conventions differ between agreements and lenders. Confirm the applicable method before using a result as a settlement figure. Pranika is a tracking tool, not financial or legal advice.

## 🔐 Storage, privacy & recovery

- The Room database is the app's working database and remains inside Android's app sandbox.
- The current automatic snapshot is saved to `Download/Pranika/Backup/Pranika-Data.json` in shared Downloads.
- Each backup run replaces the existing snapshot with the latest complete database state; it does not append to old data.
- New backups include a SHA-256 integrity checksum. Pranika verifies it before restoring and continues to accept older backups without a checksum.
- On a fresh installation, Pranika asks whether to load the automatic snapshot when the database is empty and a readable backup is present.
- Every loan, repayment, and paddy add, edit, or delete refreshes the same portable snapshot. Chits are stored in a dedicated Room database.
- Open **Backup → Save portable backup to Drive / files** to pick Google Drive or another Android file provider. This portable JSON can be restored on another installation.
- Open **Backup → Back up all data now** to write a fresh snapshot immediately.
- Manual `.lendora` exports use AES-GCM encryption with Android Keystore and are generally tied to the original installation/device key. Use the portable JSON export for Drive or moving to another installation.
- The automatic JSON snapshot is unencrypted so a fresh installation can read it without the old Keystore key. It contains sensitive financial records; protect your device and do not share the file.
- Keep a second backup copy in a location you control; no app can guarantee recovery after storage cleanup, device failure, or file deletion.

## 🛠️ Download or build

- **Install the APK:** [Get the latest Pranika release](https://github.com/rath0darya/fundniti/releases/latest)
- **Build status:** [Latest GitHub Actions runs](https://github.com/rath0darya/fundniti/actions)
- Each successful main branch build publishes a versioned APK in GitHub Releases.
- **Build from source:** Open the repository in Android Studio with JDK 17 and the Android SDK required by the project, sync Gradle, then run on a device or emulator.

## 🧱 Technology

- Kotlin · Native Android
- Jetpack Compose · Material 3
- Room local database
- WorkManager for scheduled reminders
- Android Keystore · AES-GCM encrypted manual backups

## 📱 App details

- **App name:** Pranika
- **Application ID:** `com.pranika`
- **Current version:** `1.11.0`
- **Data storage:** On-device Room database
- **Upgrade note:** `com.pranika` installs as a separate Android app from earlier `com.rath0darya.loanmanager` builds. Keep the automatic `Pranika-Data.json` snapshot and restore it in the new app; encrypted `.lendora` exports are tied to the installation key.
- **Network backend:** None required
- **Interest method:** Reducing-principal simple interest with daily proration


---

<div align="center">

**Pranika — know what is lent, what is owed, and what comes next.**

</div>


## Pranika 1.8.0 — Calculator experience

- Simplified calculator navigation with compact Interest, Date duration and Paddy selectors.
- Streamlined calculator card spacing and result hierarchy.
- Existing calculation formulas, validation rules, date handling and share/export behaviour are unchanged.
- APK builds automatically from updates pushed to `main`; pull-request build triggers are disabled.


## Pranika 1.11.0 — Chit ledger

- Chit cycle interval is selectable from 1 to 12 months; future cycle dates are calculated from the start date.
- Total chit amount and member count derive the contribution per member. The interest pool follows one per-member contribution for each six members and is shared equally by eligible non-lifters.
- Current-cycle and previously lifted members pay the full per-member amount; non-lifters pay the per-member amount less their interest share.
- Member names are optional; blank rosters are generated as Person 1, Person 2, and so on. Lifting cycle assignments can be edited.
- Existing chit records can be edited, with their contribution history retained. Indian currency grouping and amount-in-words labels are used in the chit ledger.

- Cycle selection uses the actual calculated due dates, including month-end dates such as January 31 → February 28/29.


## Pranika 1.11.0 — Member-wise chit schedule

- Chit creation no longer asks for individual member names or lifting cycles. It creates Person 1, Person 2, etc. automatically.
- Members can be renamed individually after creation; each member's lifting cycle is managed from that member's edit action.
- The full schedule is displayed as a horizontally scrollable table: cycle dates are rows and each member has a Net Payment column.
- Every cycle date is generated from the start date and selected 1–12 month interval using the backend date calculation. Lifting members receive no interest in their lifting cycle or later cycles; only members not yet lifted share the cycle interest pool equally.
