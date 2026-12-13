Grace Launcher
Your home screen, your design.
Grace Launcher is a free and open-source Android launcher inspired by the list-based design of Niagara Launcher. It focuses on a simple app list, personalisation, useful home-screen information and on-device privacy.
This repository is the source project. APKs built by the workflow in this repository are custom CI builds and should not be confused with an upstream or store release.
Features
Simple app discovery: keep favourite apps accessible, organise apps into folders and browse an alphabetical app list.
Custom icons and icon packs: choose installed icon packs, set their priority and customise individual app icons with the Icon Designer.
Custom fonts: import fonts and use them in the launcher and clock.
Custom clock widget: design a home-screen clock with your preferred layout, font, weight, size, spacing and shadow.
Themes and appearance: support for Material You/dynamic colours, light and dark themes, and adjustable background blur.
App shortcuts and widgets: customise shortcut pop-ups, add widgets and resize home-screen widgets.
Agenda and notifications: view home-screen notifications and an integrated calendar agenda.
Music controls: control active media playback from the home screen.
Privacy-focused design: no advertising or tracking; the launcher does not request the Android INTERNET permission.
Weather information is provided by the separate Breezy Weather app. Install and configure Breezy Weather separately to use that integration.
Compatibility
Minimum Android version: Android 9 (API 28) or later.
Some functions depend on Android version, device configuration and optional permissions.
Grace Launcher is an Android launcher; make it the default Home app to use it as your main home screen.
Screenshots
See the screenshots in the upstream project README or add screenshots of your own build to this repository and link them here.
Download and install
Official project builds
Use the upstream project's GitHub Releases or its F-Droid listing. Check the release notes and device requirements before installing.
Build produced by this repository's GitHub Actions
Open this repository on GitHub.
Select Actions.
Open Build Grace Launcher APK.
Select Run workflow when running manually, then choose the branch and start the workflow.
Open the completed workflow run.
Under Artifacts, download grace-launcher-debug-apk.
Extract the downloaded artifact ZIP and install the APK on a compatible Android device.
The workflow also uploads grace-launcher-build-diagnostics when a run finishes. It contains environment/build diagnostic information and is useful when a build fails.
Build type: the workflow builds a debug APK. It does not create a Play-Store-ready release, configure a signing key or publish an APK to a store. Android may require you to allow installation from the app or browser used to open the APK. Only install APKs from sources you trust.
Build from source locally
Requirements
The current upstream build instructions specify:
OpenJDK 21
Android SDK Platform 37
Android SDK Build-Tools 36.1.0
The Gradle Wrapper included in this repository
Install the Android SDK packages using Android Studio's SDK Manager or sdkmanager, and accept the Android SDK licences.
Linux or macOS
git clone https://github.com/Galaxy-rio/GraceLauncher.git
cd GraceLauncher
chmod +x ./gradlew
./gradlew :app:assembleDebug
Windows (PowerShell)
git clone https://github.com/Galaxy-rio/GraceLauncher.git
cd GraceLauncher
.\gradlew.bat :app:assembleDebug
The debug APK is normally generated at:
app/build/outputs/apk/debug/app-debug.apk
Use the Gradle Wrapper (./gradlew or gradlew.bat) rather than installing a separate Gradle version. The wrapper selects the Gradle version expected by the project.
GitHub Actions workflow
This repository can use the workflow file:
.github/workflows/grace-launcher-build.yml
The workflow checks out the repository, configures JDK 21 and the Android SDK, validates the Android project structure, then runs:
./gradlew --no-daemon --stacktrace --warning-mode all :app:assembleDebug
On success, the workflow uploads the APK and SHA256SUMS.txt in the grace-launcher-debug-apk artifact. It also uploads diagnostic files as grace-launcher-build-diagnostics.
The workflow is configured for manual runs and for selected source/workflow changes on the main and master branches. A README-only change may not automatically trigger it; use Actions → Build Grace Launcher APK → Run workflow to start a build manually.
Expected repository structure
Keep the Android project files at the repository root. At minimum, the workflow expects:
.
├── .github/
│   └── workflows/
│       └── grace-launcher-build.yml
├── app/
├── gradle/
├── gradlew
├── settings.gradle.kts
├── build.gradle.kts
└── gradle.properties
Do not upload a ZIP containing another nested project folder unless you first extract the project so that gradlew, settings.gradle(.kts) and app/ are at the repository root.
Permissions and optional integrations
Grace Launcher is designed to keep launcher data on the device. The following permissions or companion apps are optional and enable specific features:
Calendar permission: enables calendar agenda information.
Notification access: enables notification display on the home screen and media-session controls. Grant this only if you want those functions.
Breezy Weather: must be installed and configured separately for weather information.
You can use the launcher without granting optional permissions, but the corresponding feature will be unavailable. Permission names and settings locations may vary by Android version and device manufacturer.
Troubleshooting
gradlew or Gradle wrapper not found
Make sure you are building from the repository root and that gradlew (or gradlew.bat on Windows) and the gradle/wrapper/ directory are present. Do not rename the wrapper files.
Android SDK platform or Build-Tools missing
Install Android SDK Platform 37 and Build-Tools 36.1.0 from Android Studio's SDK Manager, then rerun the build. Confirm that the CI runner is using JDK 21.
:app:assembleDebug fails
Open the failed GitHub Actions run and expand the Build debug APK step. Look for the first What went wrong: section and the first relevant Caused by: message; the final Process completed with exit code 1 line is only a summary. Download grace-launcher-build-diagnostics as well and share the relevant error text when asking for help. Do not share signing passwords, API tokens or other secrets.
APK installs but does not become the Home app
Open Android Settings → Apps → Default apps → Home app (the wording differs by device), then select Grace Launcher. You may also press the Home button and choose the launcher when Android asks.
A feature is unavailable
Check whether its optional permission or companion app is enabled. Calendar, notification access and weather integration are not all enabled automatically.
Privacy
The upstream project states that Grace Launcher does not request the Android INTERNET permission and contains no advertising or tracking. Launcher data is stored locally on the device. Review the source code and the permissions of the exact build you install, especially if you use a fork or modified version.
Contributing
Report bugs or request features through GitHub Issues.
Submit changes through pull requests.
Help with translations through Weblate.
For a fork, clearly identify your changes and retain the original copyright, attribution and licence notices.
Credits and acknowledgements
Grace Launcher is inspired by the list-based interaction design of Niagara Launcher. Grace Launcher is an independent project and is not affiliated with or endorsed by Niagara Launcher.
Weather integration uses Breezy Weather as a separately installed companion app. See the Breezy Weather project for its own licence and terms.
License
Grace Launcher is licensed under the GNU General Public License v3.0 (GPL-3.0). See the LICENSE file for the full licence text.
If you distribute a modified version, comply with GPL-3.0, including providing the corresponding source code and preserving required copyright and licence notices. This README is documentation and does not replace the licence.
Upstream source: https://github.com/Galaxy-rio/GraceLauncher
