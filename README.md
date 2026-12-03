<div align="center">

<img src="https://rishabhkrmahato.github.io/assets/icons/favicon.png" alt="DR.RKM Icon" width="84" height="84" />

# DR.RKM

**Native Material 3 Expressive Android Hub & Router for [`drrkm.pages.dev`](https://drrkm.pages.dev)**  
*Dr. Rishabh Kumar Mahato · `@rishabhkrm` · Geek x Dr.*

[![Latest Release](https://img.shields.io/github/v/release/rishabhkrmahato/drrkm-app?style=flat-square&color=22d3ee&label=Release)](https://github.com/rishabhkrmahato/drrkm-app/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B-34d399?style=flat-square&logo=android&logoColor=white)](https://github.com/rishabhkrmahato/drrkm-app/releases/latest)
[![Permissions](https://img.shields.io/badge/Runtime_Permissions-Zero-8b5cf6?style=flat-square)](app/src/main/AndroidManifest.xml)
[![License: MIT](https://img.shields.io/badge/License-MIT-3b82f6?style=flat-square)](LICENSE)

<br />

[![Get it on Obtainium](https://img.shields.io/badge/Get_it_on-Obtainium-8b5cf6?style=for-the-badge&logo=android&logoColor=white)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22dev.pages.drrkm.app%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Frishabhkrmahato%2Fdrrkm-app%22%2C%22author%22%3A%22rishabhkrmahato%22%2C%22name%22%3A%22DR.RKM%22%7D)
&nbsp;
[![Download APK](https://img.shields.io/badge/Download_APK-GitHub_Releases-0891b2?style=for-the-badge&logo=github&logoColor=white)](https://github.com/rishabhkrmahato/drrkm-app/releases/latest)
&nbsp;
[![Live Web Hub](https://img.shields.io/badge/Open-drrkm.pages.dev-10b981?style=for-the-badge&logo=cloudflarepages&logoColor=white)](https://drrkm.pages.dev)

</div>

---

## About

**DR.RKM** is my first native Android app—built purely in **Kotlin + Jetpack Compose (Material 3 Expressive)** with no WebView wrapper, no ads, no tracking, and zero runtime permissions.

It connects live to [`drrkm.pages.dev/routes.json`](https://drrkm.pages.dev/routes.json) with local offline caching so family and visitors get instant, one-tap access to my website, GitHub, socials, UPI/contact cards, wildcard launchers, and offline QR codes—and any new permanent link I add to GitHub appears automatically in the app without needing an APK update.

### Highlights

* **Live Sync + Instant Offline Cache:** Opens immediately from local cache and silently refreshes `routes.json` in the background (0 Cloudflare Worker quota).
* **Spotlight Bento Cards:** Pinned `/web` (Emerald) and `/gh` (Electric Violet) cards at the top, kept distinct from categorized sections below.
* **Command / Router Bar (`drrkm.pages.dev/...`):** Filters public links in real time or jumps straight to any public or unlisted quick-link slug.
* **Native App Handoff:** Opens GitHub, YouTube, Instagram, WhatsApp, Telegram, Maps, etc. directly inside installed Android apps, falling back cleanly to themed Chrome Custom Tabs.
* **Offline QR Studio:** Generates crisp QR codes locally for any card, hub, or wildcard slug—supports alias switching on merged cards (e.g., `/upi` and `/pay`), one-tap **Share PNG**, and **Save PNG** directly to `Pictures/DR.RKM` with zero storage permissions.
* **Wildcard Launchers:** Inline input cards for `/gh/*` and `/io/*` to jump straight to repositories or GitHub Pages projects.
* **Material 3 Expressive Theming:** Spring-based tactile motion, persistent **System / Dark / Light** modes, **Pitch-Black AMOLED**, and optional **Material You Dynamic Color**.

---

## Install

### Option 1: Obtainium (Recommended — Automatic Updates)

1. Install [Obtainium](https://github.com/ImranR98/Obtainium/releases/latest) if you don't already have it.
2. Tap the **Get it on Obtainium** button at the top of this page and confirm **Add** -> **Install**.
   * *Manual alternative:* Open Obtainium -> **Add App** -> paste `https://github.com/rishabhkrmahato/drrkm-app` -> **Add**.

### Option 2: Direct APK (No Extra App Needed)

1. Open the [**Latest Release**](https://github.com/rishabhkrmahato/drrkm-app/releases/latest).
2. Under **Assets**, download **`DR.RKM-vX.Y.Z.apk`**.
3. Tap the downloaded file on your Android phone and choose **Install** (allow "Install unknown apps" for your browser if prompted).

---

## Maintenance & "Future Me" Handbook

*Everything I need to remember if I reopen this repository a year from now.*

### 1. Zero Android Studio Workflow (Clean Actions Setup)
This app is edited in **VS Code** and compiled + signed completely in the cloud by **GitHub Actions** (`.github/workflows/build.yml`).
* **Pushing normal edits to `main`** does **not** trigger a build (keeps the Actions tab tidy when editing READMEs or drafts).
* **Pushing a `v*` tag** triggers 1 clean build that compiles, signs, and automatically publishes a public **GitHub Release** with `DR.RKM-vX.Y.Z.apk` attached—which Obtainium picks up automatically.
* **Manual Test Builds:** Need a private test APK without publishing a public Release? Go to **Actions -> Build DR.RKM Android APK -> Run workflow**, then grab the APK from that run's **Artifacts**.

### 2. How to Publish a New Release
After committing your changes on `main`, bump the version tag to ship an update to Releases & Obtainium:

```powershell
git add .
git commit -m "feat: describe your change"
git push origin main

git tag v1.0.1
git push origin v1.0.1
```

*`versionCode` auto-increments via GitHub Actions `run_number`, so every tagged release upgrades smoothly over existing installs.*

### 3. Adding or Updating Links (No APK Rebuild Needed!)
Do **not** touch this repo just to add or edit a link:
1. Edit `_redirects` in [`rishabhkrmahato/my-links`](https://github.com/rishabhkrmahato/my-links).
2. `my-links` Actions automatically updates `https://drrkm.pages.dev/routes.json`.
3. Installed copies of **DR.RKM** fetch the new `routes.json` on next launch or pull-to-refresh.
4. *(Optional)* Only update `RouteMetadata.kt` here if you want a custom title or Material icon for a brand-new path.

### 4. Auto-Synced Launcher Icon (Cross-Repo Single Source of Truth)
* Launcher PNGs are **intentionally gitignored** and are not stored in this repository.
* During every CI build, `.github/workflows/build.yml` downloads `https://drrkm.pages.dev/_assets/favicon` (which 302-redirects to `rishabhkrmahato.github.io/assets/icons/favicon.png`), then runs **`scripts/build_icon.py`** (Python + Pillow) to pad and generate:
  * `app/src/main/res/drawable-nodpi/ic_launcher_foreground.png` (432x432 Adaptive Icon safe zone)
  * `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` & `ic_launcher_round.png` (192x192 legacy/Obtainium previews)
* Whenever you update your website favicon, simply pushing a new release tag here pulls the updated icon into the APK automatically.

### 5. Signing Keystore & GitHub Secrets (Critical!)
Android only allows in-place updates if every APK is signed with the **exact same keystore**.
* **Local private backup:** `drrkm-release.jks` (kept outside Git in `$HOME\AndroidKeys`, passphrase saved in Bitwarden). **Never commit `.jks` files and never lose this backup.**
* **Required GitHub Secrets** (*Settings -> Secrets and variables -> Actions*):
  * `KEYSTORE_BASE64` — Base64-encoded contents of `drrkm-release.jks`
  * `KEYSTORE_PASSWORD` — Keystore passphrase
  * `KEY_ALIAS` — `drrkm`
  * `KEY_PASSWORD` — Key passphrase (same as keystore password)

### 6. Project Map

| File | Responsibility |
|---|---|
| `app/src/main/java/.../MainActivity.kt` | Root Material 3 Expressive UI: header, router bar, spotlight cards, sections, wildcard launchers, footer |
| `app/src/main/java/.../data/RoutesRepository.kt` | Fetches `https://drrkm.pages.dev/routes.json` and manages local `routes_cache.json` |
| `app/src/main/java/.../data/ThemePreferences.kt` | Persists System/Dark/Light mode, Material You Dynamic Color, and AMOLED Black |
| `app/src/main/java/.../ui/RouteMetadata.kt` | Maps route paths (`/web`, `/gh`, `/upi`, etc.) to friendly titles, icons, and wildcard placeholders |
| `app/src/main/java/.../ui/QrBottomSheet.kt` | Offline QR modal with merged-alias switcher, inline copy/save feedback, Share & Save PNG |
| `app/src/main/java/.../ui/AppearanceSheet.kt` | Theme, Dynamic Color, and AMOLED settings bottom sheet |
| `app/src/main/java/.../util/LinkOpener.kt` | Native Android app intent handoff + themed Chrome Custom Tabs + clipboard helper |
| `app/src/main/java/.../util/QrCodeHelper.kt` | Offline ZXing QR matrix builder + branded white-card PNG renderer (MediaStore & FileProvider) |
| `scripts/build_icon.py` | Builds Adaptive & legacy launcher icons from the live website favicon during CI |
| `.github/workflows/build.yml` | Cloud Gradle 9.9.3 / AGP 9.5.2 / JDK 21 signed build & automatic tag Release publisher |

---

## Ecosystem

* **Backend & Redirect Hub:** [`rishabhkrmahato/my-links`](https://github.com/rishabhkrmahato/my-links) (`drrkm.pages.dev`)
* **Personal Website & Brand Assets:** [`rishabhkrmahato.github.io`](https://github.com/rishabhkrmahato/rishabhkrmahato.github.io)

## License

Released under the [MIT License](LICENSE) — Copyright (c) 2026 Rishabh Kumar Mahato.
