# Ulama - Live Football Tracker & Competitions

**Ulama** is a modern, clean, and privacy-focused football companion app for Android, built with Kotlin and Jetpack Compose. Designed around Material Design 3 Expressive, it delivers real-time match tracking, club and international league standings, tactical match details, and on-device live score notifications—all with zero ads, zero trackers, and complete privacy.

[<img src="https://img.shields.io/badge/Download-Latest_Release-6A994E?style=for-the-badge&logo=android&logoColor=white" height="45">](https://github.com/Ixeken-Studios/ulama-app/releases/latest)

![Ulama Feature Graphic](fastlane/metadata/android/en-US/images/featureGraphic.png)

---

## What's New in Version 2.0

> **A new era for Ulama** — The application has been redesigned from the ground up:

- **Beyond the World Cup:** Full support for major international leagues, domestic championships, club tournaments, dynamic standings tables, and tournament brackets.
- **Aesthetic Reimagination:** Refreshed visual design crafted with Material 3 Expressive, connected list groups, dynamic themes, and fluid organic motion.
- **Live Notifications & Now Bar:** Real-time on-device match tracking directly on your lock screen, notification shade, and Samsung One UI Now Bar without reliance on external servers.

---

## Key Features

### Match Center & Live Scores
- **Day-by-Day Calendar:** Fluid horizontal date picker to browse previous, ongoing, and upcoming fixtures across all supported competitions.
- **Real-Time Match Pulse:** Live score updates with animated pulsating indicators for in-play matches, halftime, and penalty shootouts.
- **Detailed Match Summary:** Tap any match to explore the timeline, live stats (possession, shots, fouls, corners), head-to-head records, venue information, and tactical pitch formations.

### Competitions & Radial Brackets
- **Comprehensive League Coverage:** Browse standings, fixtures, and club statistics for top domestic leagues (LaLiga, Premier League, Serie A, Bundesliga, Ligue 1, Liga MX, MLS, and more) and continental club tournaments.
- **Radial Knockout Brackets:** Interactive circular bracket visualization for tournament knockout stages, providing a quick, holistic view of progression from round of 16 to the final.

### On-Device Live Tracking & Now Bar
- **Lock Screen & Now Bar:** Follow match progress in real time directly from your status bar, notification center, and Samsung One UI Now Bar.
- **Autonomous Sync:** Powered by a foreground data synchronization service executing entirely on your device with no intermediary servers.
- **Pre-Match Reminders:** Configurable alarms (5 to 60 minutes before kickoff) scheduled via Android `AlarmManager` exact alarms.

### Personalization & Expressive Design
- **Material 3 Expressive:** Connected card groups, smooth spring animations, and tactile bounce feedback.
- **Color Themes & Contrast:** Select between dynamic palette styles and customize dark mode, light mode, or system default.
- **Favorite Teams & My Leagues:** Pin your favorite clubs and customize active tournaments to prioritize relevant matches at a glance.

### Adaptive Multi-Device Support
- **Phones (Portrait & Landscape):** Classic single-column layout in portrait, automatically switching to a compact `64dp` icon-only left navigation rail with up to 2 side-by-side columns in landscape while respecting display cutouts.
- **Foldables:** Official Jetpack WindowManager posture detection with a thumb-friendly bottom bar (`UlamaFoldBottomBar`) and hinge-aware dual-pane layouts that keep matches, knockout brackets, and standings cleanly separated around the physical crease.
- **Tablets & Desktop:** Left navigation rail (`UlamaNavigationRail`) paired with dynamic multi-pane grids of up to 3 columns (Matches, Knockout Bracket, and Standings), automatically substituting unused panels with extra match columns.
- **Two-Pane Settings:** Canonical List-Detail Settings layout powered by Material 3 Adaptive `1.3.0` from unfolded Fold screens up to tablets and desktop, with native Predictive Back and hinge-safe spacing.

### 100% Privacy & Offline Friendly
- **No Account Required:** Enjoy all features immediately with zero registration.
- **Zero Ads & Trackers:** No telemetry libraries, analytics, or third-party advertising SDKs.
- **Local Persistence:** All preferences and pinned selections are saved locally within your device sandbox using private preferences.

---

## Screenshots

### Phones
<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02.png" width="170" alt="Live Match Center" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/03.png" width="170" alt="Upcoming Fixtures" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/08.png" width="170" alt="Competitions & World Map" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/07.png" width="170" alt="Knockout Bracket & Standings" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/10.png" width="170" alt="32-Team World Cup Bracket" />
</p>
<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/01.png" width="170" alt="Pre-Match & Head-to-Head" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/06.png" width="170" alt="Match Stats & Details" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/04.png" width="170" alt="Tactical Lineups" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/05.png" width="170" alt="Match Events Timeline" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/09.png" width="170" alt="Settings & Customization" />
</p>

### Phone Landscape, Fold & Two-Pane Settings
<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/11.png" width="460" alt="Phone Landscape with Compact Icon Rail" />
</p>
<p align="center">
  <img src="fastlane/metadata/android/en-US/images/sevenInchScreenshots/01.png" width="380" alt="Fold Dual-Pane Match Center & Bracket" />
  <img src="fastlane/metadata/android/en-US/images/sevenInchScreenshots/02.png" width="320" alt="Two-Pane Settings on Fold & Large Screens" />
</p>

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.2 |
| **UI & Design** | Jetpack Compose, Material Design 3 Expressive (`1.5.0-alpha06`), Coil 3 |
| **Architecture** | Clean Architecture, MVVM, Unidirectional Data Flow, StateFlow |
| **Networking & API** | Retrofit 2.11, OkHttp 4.12, ESPN Public Endpoints |
| **Serialization** | Kotlinx Serialization JSON 1.7.3 |
| **Background Services** | Android Foreground Service (`dataSync`), Exact Alarms (`AlarmManager`) |
| **Tooling & Build** | AGP 9.4.1, Gradle Configuration Cache, R8 Full Mode Optimizations |

<p align="center">
  <img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/Android/android2.svg">&nbsp;&nbsp;
  <img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/Kotlin/kotlin2.svg">&nbsp;&nbsp;
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white">&nbsp;&nbsp;
  <img src="https://img.shields.io/badge/Material%20Design%203-7C4DFF?style=for-the-badge&logo=materialdesign&logoColor=white">
</p>

---

## Requirements

To build and run Ulama locally, ensure you have:
- **Android Studio Meerkat** (2025.2) or newer.
- **JDK 17** or newer (bundled Android Studio JBR recommended).
- **Android SDK Platform 37** (Minimum SDK 35) installed via SDK Manager.

---

## Getting Started

### 1. Clone the repository
```bash
git clone https://github.com/Ixeken-Studios/ulama-app.git
cd ulama-app
```

### 2. Configure local environment
Create or verify your `local.properties` file with your Android SDK path (this file is excluded from Git):
```properties
sdk.dir=PATH_TO_YOUR_ANDROID_SDK
```

### 3. Build the application

- **Debug Build:**
  - *Linux/macOS:* `./gradlew assembleDebug`
  - *Windows:* `.\gradlew.bat assembleDebug`

- **Release Build (Requires local signing in `keystore.properties`):**
  - *Linux/macOS:* `./gradlew assembleRelease`
  - *Windows:* `.\gradlew.bat assembleRelease`

The compiled APKs will be located in: `app/build/outputs/apk/release/`

---

## License

<p align="center">
  <img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/LicenceGPLv3/licencegplv32.svg">
</p>

This project is licensed under the GNU General Public License v3.0 - see the [LICENSE](LICENSE) file for details.
