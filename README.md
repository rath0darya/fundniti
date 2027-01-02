<div align="center">

# PRANITHYA

### Your finances. In clear view.

A private, offline-first Android finance tracker for loans, repayments, chits, and paddy records.

<br>

<a href="https://github.com/rath0darya/fundniti/releases/latest"><strong>⬇ Download for Android</strong></a>
&nbsp; · &nbsp;
<a href="https://github.com/rath0darya/fundniti/actions"><strong>Build status</strong></a>
&nbsp; · &nbsp;
<a href="https://github.com/rath0darya/fundniti"><strong>Source code</strong></a>

<br><br>

<img alt="Android" src="https://img.shields.io/badge/Android-Native-3DDC84?style=for-the-badge&logo=android&logoColor=white">
<img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
<img alt="Offline first" src="https://img.shields.io/badge/Offline--first-No%20backend-1F6F5C?style=for-the-badge">

</div>

---

## At a glance

<table>
<tr>
<td width="50%" valign="top">

### 💳 Loans

Track money lent and borrowed, interest, repayments, due dates, and outstanding balances.

</td>
<td width="50%" valign="top">

### 👥 Chits

Manage members, contribution schedules, lifting cycles, interest distribution, and net payments.

</td>
</tr>
<tr>
<td width="50%" valign="top">

### 🌾 Paddy

Keep seasonal records for lots, harvest weight, cutting, storage, value, and payments.

</td>
<td width="50%" valign="top">

### 📊 Overview

See portfolio totals, payment progress, balances, and useful summaries in one place.

</td>
</tr>
<tr>
<td width="50%" valign="top">

### 🔔 Reminders

Get reminders for upcoming loan payment dates and keep important dates in view.

</td>
<td width="50%" valign="top">

### 🔐 Backup & recovery

Create portable backups and restore records when moving to another installation.

</td>
</tr>
</table>

## Designed for everyday use

- Native Android interface built with **Jetpack Compose** and Material 3.
- Dark visual system with layered surfaces, clear typography, and focused navigation.
- Local-first data storage. Core record keeping does not depend on an online account or hosted backend.
- Search, editable records, payment history, and date-aware calculations.

## Interest calculation

Loan interest uses a reducing-principal simple-interest method. Interest is not compounded.

- A complete monthly period runs date-to-date.
- Partial periods are prorated using the actual number of days in that monthly period.
- Payments are applied to accrued interest first; any remaining amount reduces principal.
- Later interest is calculated on the updated principal.

**Illustration:** ₹10,000 at 2% per month earns ₹200 for one complete monthly period, before any repayment.

Actual agreements may use different conventions. Review the applicable terms before relying on a calculated amount for settlement.

## Get PRANITHYA

<div align="center">

### Ready to keep your records organised?

<a href="https://github.com/rath0darya/fundniti/releases/latest"><strong>Download the latest APK</strong></a>

Install the APK on your Android device. Android may ask you to allow installation from the app you used to download it.

</div>

## Build from source

| Requirement | Details |
|---|---|
| Platform | Android |
| Language | Kotlin |
| UI | Jetpack Compose · Material 3 |
| Local storage | Room |
| Background work | WorkManager |
| IDE | Android Studio |
| JDK | 17 |

1. Clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync and install the required Android SDK components.
4. Build and run the app on an Android device or emulator.

## Project links

| Resource | Open |
|---|---|
| Latest release | [GitHub Releases](https://github.com/rath0darya/fundniti/releases/latest) |
| Build history | [GitHub Actions](https://github.com/rath0darya/fundniti/actions) |
| Source | [Repository](https://github.com/rath0darya/fundniti) |

---

<div align="center">

**PRANITHYA**

*Know what is lent. Know what is owed. Stay in control.*

</div>
