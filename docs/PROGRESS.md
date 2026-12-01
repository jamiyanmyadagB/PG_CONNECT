# PGConnect — progress

_Last updated: 2026-12-01 · branch `feature/ui-soft-wave` (from `develop`)_

## Environment proof

| Item | Value |
|---|---|
| Shell | Git Bash on Windows (`MINGW64`), **not** WSL/Linux. AGENTS.md 0.1 asks for Linux bash; on this machine Git Bash is the POSIX shell available, so all commands and docs use bash syntax (`./gradlew`, `adb`, forward-slash paths). |
| JDK | Temurin 21.0.13 |
| Android SDK | `C:\Users\baata\AppData\Local\Android\Sdk` — platforms 34/35/36.1/37.0, build-tools 34–37 |
| Gradle | 9.3.1 wrapper (distribution reused from the local Gradle cache) |
| Emulator used | `pgconnectUi` (API 36, `google_apis`, x86_64, 1080×2400 @ 420dpi), created under `D:\android-avd` because `C:` had 1.8 GB free |
| Backend | `pgconnect-api` on `develop` is an Express + Mongoose service, **not** the Java/Spring backend AGENTS.md section 2 describes. Pre-existing repo state; untouched in this slice. |

## What this slice adds — "Soft Wave" design system (AGENTS.md section 20, Step 1)

The repository had no Android module at all on `develop` (only `.gitignore` and `pgconnect-api`), so
Step 1 also creates the minimum Compose app that can host the design system. No feature screens,
navigation, networking, auth or backend calls were added.

Design system: `pgconnect-android/app/src/main/java/com/pgconnect/app/designsystem/`

| Area | Files |
|---|---|
| Tokens | `theme/PgColor.kt` (ARGB token + WCAG math), `theme/PgPalette.kt` (sheet/dark/semantic + three role palettes), `theme/PgDimensions.kt` (spacing, radius, size, depth, motion), `theme/PgTypography.kt` (Plus Jakarta Sans), `theme/PgConnectTheme.kt` |
| Effects | `effects/ReducedEffects.kt` — `LocalReducedEffects` (default ON for low-RAM devices) and `LocalAnimationsEnabled` (follows "remove animations") |
| Drawing primitives | `draw/Neumorphic.kt` (`Modifier.neuRaised` / `neuInset` / `neuFlat`, `focusRing`, `NeuShadowStrategy`), `draw/WaveShapes.kt` (`WaveEdgeShape`, cubic `cubicTo` S-curve), `draw/NotchShape.kt` |
| Components (20.3) | `NeuSurface`, `NeuTile`, `GlassCard` + progress, `WaveSheetScaffold` (incl. flipped), `NotchedTopBar` + `SearchPill`, `CenterActionBottomBar`, `PillStrip`, `NeuSegmentedControl`, `NeuChip`, `NeuTextField`, `StatusChip`, `PriorityChip`, `BedTile` + `BedLegend`, `ChartCard` (donut/line/bars), `ChatBubble`, `EmptyState` / `ErrorState` / `LoadingSkeleton` |
| Icons | 19 original vector drawables (`res/drawable/ic_*.xml`), 24dp grid, 1.8dp rounded strokes |
| Debug gallery | `app/src/debug/java/.../debug/DesignGalleryScreen.kt` + `DesignGalleryActivity` (debug source set only) — accepts `--es role OWNER` and `--ez reduced true` for review |
| Tests | `app/src/test/.../theme/ContrastTest.kt` — every text pair ≥ 4.5:1, icon pairs ≥ 3:1, role accents distinct |

### Shadow rendering (section 20.4 requirement)

`Paint.setShadowLayer` only shadows **text** on hardware-accelerated canvases; for shape geometry it
draws nothing unless the canvas is software-backed, and Compose draws through hardware RenderNodes.
Shipping it would have produced invisible shadows on some API levels.

- Default `NeuShadowStrategy.Gradient`: dual shadow built from stacked translucent rounded rects plus
  gradient rims inside `drawWithCache` — no per-frame allocation, no software layer, identical on
  API 26+ and latest.
- `NeuShadowStrategy.BlurPaint` and `Flat` remain selectable; the gallery shows a Gradient vs
  setShadowLayer comparison tile (`07_resident_states_bottom_bar_shadows.png`) so the behaviour can
  be re-checked on any device.
- Reduced Effects mode forces `Flat` (solid surface + 1dp border) everywhere.

## How to see it

```bash
cd pgconnect-android
./gradlew assembleDevDebug
adb install -r app/build/outputs/apk/dev/debug/app-dev-debug.apk
adb shell am start -n com.pgconnect.app.dev/com.pgconnect.app.debug.DesignGalleryActivity
# variants:
adb shell am start -n com.pgconnect.app.dev/com.pgconnect.app.debug.DesignGalleryActivity --es role OWNER
adb shell am start -n com.pgconnect.app.dev/com.pgconnect.app.debug.DesignGalleryActivity --ez reduced true
```

## Gate (this slice)

`cd pgconnect-android && ./gradlew lint ktlintCheck detekt testDevDebugUnitTest assembleDevDebug`
→ **BUILD SUCCESSFUL**; `app-dev-debug.apk` produced.
Installed and launched on the API 36 emulator; `adb logcat -d | grep -E "FATAL|ANR" | grep -i pgconnect`
returned nothing; the gallery process stayed alive (`pidof` non-empty).

The contrast test caught a real defect while building: white text on the resident accent `#5B6CFF` is
4.17:1. Solid controls now use `strong` + `onStrong` (7.03 / 6.56 / 7.11:1); the bright `fill` is
kept for decorative gradients and icon circles (≥ 3:1).

## Screenshots (API 36 emulator, 1080×2400 @ 420dpi)

`docs/screens/impl/` — captured with `adb exec-out screencap -p`:

| File | What it shows |
|---|---|
| `01_resident_top.png` | Gallery header, role chips, Reduced Effects switch, colour tokens, type tokens, `NeuSurface` raised/inset/flat, wave sheet |
| `02_resident_wave_topbar_glass.png` | Wave sheet, notched top bar with sync badge + bell badge, search pill, glass rent card |
| `03_resident_stat_tiles.png` | Glass card, 3×2 `NeuTile` stat grid, disabled tile, pill strip |
| `04_resident_pills_fields.png` | Pill strip, segmented control, suggestion chips, text fields default/error/disabled, status + priority chips, bed tiles + legend |
| `05_resident_chips_and_beds.png` | Bed tiles, legend, chart cards (donut/line/bars) |
| `06_resident_charts_and_chat.png` | Chart cards and chat bubbles |
| `07_resident_states_bottom_bar_shadows.png` | Empty / error / loading states, bottom bar with centre action, Gradient vs setShadowLayer tiles |
| `08_caretaker_tiles.png` | Caretaker (teal) theme: glass card, 3×2 stat tiles, pills |
| `09_owner_top.png` | Owner (violet) theme top of gallery |
| `10_owner_charts.png` | Owner charts and chat |
| `11_reduced_effects_tiles.png` | Reduced Effects ON: flat surfaces, hairline borders, wave + top bar |

## Known issues / not tested

- **API 26 (minSdk) verification: NOT DONE.** No API 26 system image is installed and `C:` has
  1.8 GB free, so one cannot be downloaded here — see the FOR KOORKON block in the step-1 report.
- `docs/screens/style-reference.jpeg` referenced by AGENTS.md section 20 is **not in the repository**;
  the look was built from the written spec only. No artwork from the reference was copied.
- The emulator's System UI threw an ANR during boot (system process, before the app was installed);
  `hide_error_dialogs` was set to capture clean screenshots. Not an app defect.
- Status bar content can overlap gallery content while scrolled (debug gallery only; real screens use
  `WaveSheetScaffold`/`statusBarsPadding`).
- Not done in this slice (Step 3 / later phases): TalkBack pass, font scale 1.3/2.0 matrix, small and
  large screen matrix, `dumpsys gfxinfo` scroll measurement, release/R8 walk-through, Compose UI and
  instrumented tests, feature screens.
- The app has no navigation, data layer, tokens storage or auth yet; `MainActivity` is a placeholder.

## Next

Step 2 — only after approval of the look: splash/login, resident home, caretaker and owner
placeholder dashboards, per-role bottom bars, and Loading/Content/Empty/Error on every screen.
