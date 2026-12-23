<p align="center">
  <img src="assets/logo.svg" alt="AndroidStudio" width="120" height="120"/>
</p>

<h1 align="center"><b>AndroidStudio</b></h1>
<p align="center">
  Build real, Gradle-based Android apps — entirely on your phone.<br/>
  Gray, white &amp; teal. Fast, clean, ours.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/theme-Gray%20Glass%20Teal-14B8A6?style=for-the-badge" alt="Gray Glass Teal"/>
  <img src="https://img.shields.io/badge/package-com.gynly.androidstudio-0E9488?style=for-the-badge" alt="com.gynly.androidstudio"/>
  <img src="https://img.shields.io/badge/License-GPLv3-141A1E?style=for-the-badge" alt="GPLv3"/>
</p>

---

## ✨ What's ours

AndroidStudio is our fork of Android Code Studio / AndroidIDE, redesigned and fixed for daily mobile development.

### 🎨 Gray Glass Teal UI
- One theme only: **Gray Glass Teal** — dark gray glass (`#141A1E`), white text, teal accents (`#14B8A6`). No purple, anywhere.
- Light mode like the gaynly client; dark mode follows your system.
- **Orbitron** titles + **Rajdhani** body, small light subtext (11sp under 13sp titles) — exactly like gaynly.
- Editor syntax recolored from Dracula pink/purple to teal keywords, light-teal strings, gray comments.
- Our own teal squircle `</>` logo.

### 📁 Spck-style workspace
- Drawer tabs: **Navigation / Files / Search / Repository / Account**
- **Create file by path** — type `app/com/fb/Main.kt` and folders are created for you. Existing folders are reused, existing files open instead of erroring, and new Kotlin/Java files get their `package` line automatically.
- Files drawer with **New File / New Folder** bottom bar (full paths accepted).
- Find-in-project **Search** tab.
- **Account** tab: sign in with your GitHub username + token (stored encrypted on-device).

### 🔀 GitHub, like Spck
- **Repository** tab with Changes + History, current branch in teal, **Commit / Push** bottom bar.
- Branch sheet: Commit All, Fetch, Pull, Push, Checkout Commit, Create Pull Request, Git Credentials, Revert All.

### ⌨️ Editor commands
- Symbol row above the keyboard, led by **undo / redo / copy / cut / paste** — paste works with nothing selected.

### 🧩 Jetpack Compose preview
- `@Preview` composables render live on-device (build your project once first). XML layout preview included too.

### 🔧 Refactoring
- **Rename Package** updates everything: folders, package declarations, imports, AndroidManifest, Gradle `namespace` + `applicationId`, XML class names, ProGuard — with a preview before applying.

### ⚡ Fixes that matter daily
- **Fast project opening** — unchanged projects reuse the cached sync instead of re-processing everything every time.
- **Reliable fresh-install downloads** — resumable, retry with backoff, checksum-verified; partial progress is kept.
- Crash fixes: reopening with no project, unknown saved theme, unsaved edits no longer discarded, compileSdk 36.1/37 parsing.
- Updater points to **our own releases** (and actually downloads now).

## 📦 Identity
- **App name:** AndroidStudio
- **Package:** `com.gynly.androidstudio` — installs side-by-side with other builds, no conflict.
- **Signing:** our own key, kept out of the repo (see `signing/README.md`).

## 🚀 Building
CI builds the APK on every push to `dev` (GitHub Actions → *Build Android Code Studio* → Artifacts, `arm64-v8a` recommended).

## 🙏 Credits
Forked from [Android Code Studio](https://github.com/AndroidCSOfficial/android-code-studio) / [AndroidIDE](https://github.com/AndroidIDEOfficial/AndroidIDE). Licensed under GPLv3 — see `LICENSE`.
