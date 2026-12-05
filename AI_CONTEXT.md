# Project: drrkm-app

**Goal:** Native Android companion app (`DR.RKM`, package `dev.pages.drrkm.app`) acting as a Material 3 Expressive link hub, router bar, wildcard launcher, and offline QR studio synced live with `drrkm.pages.dev/routes.json`. Built headlessly in GitHub Actions and distributed via GitHub Releases / Obtainium.

**Stack & Build:** Kotlin + Jetpack Compose (`compose-bom:2026.11.01`, Material 3 `1.5.0`, AGP `9.5.2`, Kotlin Compose plugin `2.4.21`, Java 17, `minSdk` 26, `targetSdk` 36, `compileSdk` 37 minorApiLevel 1), ZXing `core:3.5.4`, AndroidX Browser `1.10.0`, Gradle `9.9.3` on JDK 21 in GitHub Actions (`.github/workflows/build.yml`).

## Key Files

- `app/src/main/java/dev/pages/drrkm/app/MainActivity.kt` — Root M3E UI: header, router bar, spotlight cards, link sections, wildcard launchers.
- `app/src/main/java/dev/pages/drrkm/app/data/RoutesRepository.kt` — Fetches `drrkm.pages.dev/routes.json` and manages local `routes_cache.json`.
- `app/src/main/java/dev/pages/drrkm/app/data/ThemePreferences.kt` — Persists System/Dark/Light, Material You Dynamic Color, and AMOLED Black.
- `app/src/main/java/dev/pages/drrkm/app/ui/RouteMetadata.kt` — Maps route paths (`/web`, `/gh`, `/upi`, etc.) to labels, icons, and placeholders.
- `app/src/main/java/dev/pages/drrkm/app/ui/QrBottomSheet.kt` & `AppearanceSheet.kt` — Offline QR modal (merged-alias switcher, Share/Save PNG) and theme sheet.
- `app/src/main/java/dev/pages/drrkm/app/util/LinkOpener.kt` & `QrCodeHelper.kt` — Native app handoff, Chrome Custom Tabs, ZXing PNG rendering (`MediaStore`/`FileProvider`).
- `app/build.gradle.kts` & `app/src/main/AndroidManifest.xml` — Dependencies, R8 minification/resource shrinking, `INTERNET`-only permission, `FileProvider`.
- `scripts/build_icon.py` — Pillow generator building full-bleed 432x432 adaptive foreground (with feathered bleed) and 192x192 legacy/round PNGs during CI.
- `app/src/main/res/drawable/ic_launcher_monochrome.xml` & `mipmap-anydpi-v26/` — Adaptive icon layers including `DR•RKM` `<monochrome>` vector for Material You themed icons, plus Day/Night splash (`values/` & `values-night/themes.xml`).
- `.github/workflows/build.yml` — Cloud icon fetch, signed APK build, artifact upload, and GitHub Release publisher.

## Env / Secrets (Names Only)

- GitHub Actions Secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
- Gradle Signing Env Vars: `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`

## Current State & Quirks

- **Latest Release Tag:** `v1.0.0` (`58ec0a9`).
- **CI/Deploy Trigger:** Pushing to `main` does NOT build; only `v*` tags (builds + publishes GitHub Release `DR.RKM-vX.Y.Z.apk`) or manual `workflow_dispatch` (uploads build artifact only).
- **Versioning:** CI passes `github.run_number` as `appVersionCode` and tag name (sans `v`) or `dev.<run_number>` as `appVersionName`; `app/build.gradle.kts` defaults (`1` / `0.9.0-rc`) apply only to local unsigned builds.
- **Cross-Repo Icon Sync:** Launcher PNGs (`ic_launcher_foreground.png`, `ic_launcher.png`, `ic_launcher_round.png`) are gitignored and fetched in CI from `drrkm.pages.dev/_assets/favicon`.
- **Keystore Safety:** Never commit `.jks`/`.keystore` files; same release keystore is required for Obtainium/in-place upgrades.

## Next Up (Queue)

- Optional Android 17 polish: bump `targetSdk` to `37` (`app/build.gradle.kts`) and constrain wide/foldable layout (`sw >= 600dp`) in `MainActivity.kt`.
