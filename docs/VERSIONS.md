# Versions and licenses

Every version here was taken from an official source (release notes or the artifact repository
metadata), never from memory. Reasons are recorded next to each choice.

## Android app (`pgconnect-android`)

| Tool | Version | Why |
|---|---|---|
| Gradle | 9.3.1 | Minimum Gradle for AGP 9.1.1 per the AGP 9.1 release notes; already present in the local Gradle cache. |
| Android Gradle Plugin | 9.1.1 | Current stable 9.1 line; release notes state it supports Android API 37.0 and lower and requires Gradle 9.3.1 / KGP 2.2.10. |
| Kotlin (KGP) | 2.2.10 | The KGP version AGP 9.1.1 depends on at runtime; declared only through `org.jetbrains.kotlin.plugin.compose`. |
| Kotlin mode | AGP **built-in Kotlin** | AGP 9.0+ enables built-in Kotlin. Applying `org.jetbrains.kotlin.android` with AGP 9.1's new DSL fails (`ApplicationExtensionImpl cannot be cast to BaseExtension`), so the module follows the official migration: no `kotlin-android` plugin. |
| Compose BOM | 2026.06.01 | Newest BOM in Google's Maven metadata that targets a compileSdk this toolchain supports; maps core Compose to the 1.11 line and Material 3 to 1.4.x. |
| compileSdk | 37 | Installed platform (`android-37.0`); AGP 9.1.1 supports API 37.0. |
| targetSdk | 36 | Google Play requires new apps and updates to target Android 16 (API 36) from 31 Aug 2026. |
| minSdk | 26 | Fixed by AGENTS.md section 2. |
| JDK | 21 (Temurin) | Installed JDK; modules compile to Java/Kotlin target 17, which AGP 9 recommends. |
| ktlint Gradle plugin | 14.2.0 | Latest stable (12 Mar 2026) on the Gradle Plugin Portal. |
| detekt | 1.23.8 | Latest **stable** 1.x (detekt 2.x is still alpha, so it was not adopted). |
| JUnit | 4.13.2 | Standard JVM test runner for the design-system unit tests. |

Notes:
- AndroidX versions (core-ktx 1.19.1, activity-compose 1.13.0, lifecycle 2.11.1) come from Google's
  Maven metadata.

## Font

**Plus Jakarta Sans** by Tokotype, licensed under the **SIL Open Font License 1.1**
(`https://github.com/tokotype/PlusJakartaSans/blob/master/OFL.txt`). Licensed for bundling and
redistribution with the app; the license permits inclusion in commercial software. Files bundled
in `app/src/main/res/font/`:

- `plus_jakarta_sans_regular.ttf` (400)
- `plus_jakarta_sans_medium.ttf` (500)
- `plus_jakarta_sans_semibold.ttf` (600)
- `plus_jakarta_sans_bold.ttf` (700)

## Icons

All icons in `app/src/main/res/drawable/ic_*.xml` are original PGConnect vector artwork drawn on a
24dp grid (1.8dp rounded strokes). No artwork was copied from the reference screenshot.
