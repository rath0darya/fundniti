# PRANITHYA

### Private by design. Clear by nature.

A focused Android finance workspace for **loans, chits, paddy records, and repayments**.

[**Download latest APK**](https://github.com/rath0darya/fundniti/releases/latest) · [Build status](https://github.com/rath0darya/fundniti/actions) · [Source code](https://github.com/rath0darya/fundniti)

![Android](https://img.shields.io/badge/ANDROID-NATIVE-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/KOTLIN-JETPACK_COMPOSE-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Offline first](https://img.shields.io/badge/DATA-LOCAL_FIRST-167D68?style=flat-square)

---

## One app. Your financial records.

### 💳 Loans
Keep track of money lent and borrowed, interest, repayments, due dates, and outstanding balances.

### 👥 Chits
Organise members, contributions, lifting cycles, interest distribution, and cycle-wise net payments.

### 🌾 Paddy
Maintain seasonal records for lots, harvest weight, cutting, storage, value, and payments.

### 📈 Overview
Review portfolio totals, payment progress, balances, and summaries from one place.

### 🔔 Reminders
Stay aware of upcoming loan payment dates with scheduled reminders.

### 🔐 Backup & recovery
Create portable backups and restore your records when moving to another installation.

---

## A calmer way to manage money

- **Native Android experience** built with Kotlin, Jetpack Compose, and Material 3.
- **Clear visual hierarchy** with layered surfaces, focused navigation, and readable content.
- **Local-first records** that do not require an online account or hosted backend for everyday use.
- **Useful history** for editable records, repayments, and date-aware calculations.

## How loan interest works

PRANITHYA uses reducing-principal simple interest. Interest is not compounded.

1. A complete monthly period runs date-to-date.
2. Partial periods are prorated using the actual number of days in that monthly period.
3. A repayment first covers accrued interest; the remaining amount reduces principal.
4. Future interest is calculated using the updated principal.

**Example:** ₹10,000 at 2% per month earns ₹200 over one complete monthly period, before repayments.

Interest conventions can differ between agreements. Check the applicable terms before using a calculated amount for settlement.

---

## Get PRANITHYA

**Ready to organise your records?**

[**↓ Download the latest Android APK**](https://github.com/rath0darya/fundniti/releases/latest)

Android may ask you to allow installation from the app used to download the APK.

## Build from source

| | |
|---|---|
| **Platform** | Android |
| **Language** | Kotlin |
| **Interface** | Jetpack Compose · Material 3 |
| **Local database** | Room |
| **Background tasks** | WorkManager |
| **Build environment** | Android Studio · JDK 17 |

1. Clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync and install the required Android SDK components.
4. Build and run on an Android device or emulator.

<details>
<summary><strong>Technical notes</strong></summary>

- Application ID: `com.pranika`
- App data is stored locally on the Android device.
- No hosted database or backend account is required for core record keeping.
- Releases are built through GitHub Actions.

</details>

<details>
<summary><strong>Project resources</strong></summary>

- [Latest APK release](https://github.com/rath0darya/fundniti/releases/latest)
- [GitHub Actions build history](https://github.com/rath0darya/fundniti/actions)
- [Repository source code](https://github.com/rath0darya/fundniti)

</details>

---

<p align="center">

**PRANITHYA**

*Know what is lent. Know what is owed. Stay in control.*

</p>
