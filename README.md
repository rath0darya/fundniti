![PRANITHYA — a personal financial ledger](assets/pranithya-ledger.svg)

<p align="center">
  <strong>Private by design. Clear by nature.</strong><br/>
  A native Android workspace for loans, chits, paddy records and repayments.
</p>

<p align="center">
  <a href="https://github.com/rath0darya/fundniti/releases/latest"><strong>⇩ Get the latest APK</strong></a>
  &nbsp; · &nbsp;
  <a href="https://github.com/rath0darya/fundniti/actions">Build history</a>
  &nbsp; · &nbsp;
  <a href="https://github.com/rath0darya/fundniti">Source</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/ANDROID-NATIVE-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Native Android"/>
  <img src="https://img.shields.io/badge/KOTLIN-JETPACK_COMPOSE-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin and Jetpack Compose"/>
  <img src="https://img.shields.io/badge/DATA-LOCAL_FIRST-52796F?style=flat-square" alt="Local first"/>
</p>

---

## The ledger

A familiar, organised way to keep important financial records together.

![PRANITHYA ledger features — six responsive glass-style cards for Loans, Chits, Paddy, Overview, Reminders, and Backup & recovery](assets/ledger-glass-cards.svg)

---

## How the ledger works

**Loan interest**

PRANITHYA uses reducing-principal simple interest. Interest is not compounded.

1. A complete monthly period runs date-to-date.
2. Partial periods are prorated using the actual number of days in that monthly period.
3. A repayment first covers accrued interest; the remainder reduces principal.
4. Future interest is calculated against the updated principal.

> **Illustration**
>
> ₹10,000 at 2% per month = ₹200 for one complete monthly period, before repayments.

Interest conventions can differ between agreements. Check the applicable terms before using a calculated amount for settlement.

---

## Made for everyday use

- English (default) and Telugu language selection in **Settings → Appearance & Language**. Telugu UI strings are translated on-device with ML Kit; the Telugu model can be downloaded over Wi-Fi, mobile data (4G/5G), hotspot or Ethernet, then translation runs offline. Telugu typography requests the Gautami Bold system font family; Android uses its Telugu fallback if Gautami is not installed on the device. Only strings explicitly marked as interface text are translated. Names, notes, phone numbers, amounts, financial records and calculations are not rewritten. Selecting Telugu queues a persistent WorkManager download over any connected network. The saved language is restored on startup, and if Telugu is selected the app queues the download automatically. Failed attempts are shown in the app status and WorkManager retries transient failures. The download continues in the background while the app remains usable. Settings shows preparation/download status with an animated progress indicator. ML Kit manages the model transfer internally and does not expose its total byte size or downloaded bytes, so exact percentage, measured network speed and ETA are not available.


- Native Android interface built with Kotlin, Jetpack Compose and Material 3.
- Local-first records for everyday use without an online account.
- Clear navigation and readable, focused screens.
- Loan statements, record history, repayments and date-aware calculations.

---

## Take PRANITHYA with you

<p align="center">
  <a href="https://github.com/rath0darya/fundniti/releases/latest"><strong>⇩ DOWNLOAD LATEST ANDROID APK</strong></a>
</p>

Android may ask you to allow installation from the app used to download the APK.

---

<details>
<summary><strong>Build from source</strong></summary>

**Requirements**

- Android Studio
- JDK 17
- Android SDK components required by the project

**Steps**

1. Clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync and install the required SDK components.
4. Build and run on an Android device or emulator.

</details>

<details>
<summary><strong>Project details</strong></summary>

- Application ID: `com.pranika`
- Language: Kotlin
- UI: Jetpack Compose · Material 3
- Local persistence: Room
- Background work: WorkManager
- Release builds: GitHub Actions

</details>

---

<p align="center">
  <strong>PRANITHYA</strong><br/>
  <em>Know what is lent. Know what is owed. Stay in control.</em>
</p>
