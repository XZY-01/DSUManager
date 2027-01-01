# DSU Manager

> [!WARNING]
> **This is a vibe coding project and may contain bugs, compatibility issues, or data risks. Please back up important data and use it at your own risk.**
>
> **本项目为 Vibe Coding 作品，可能存在一些问题（包括 Bug、兼容性问题或数据风险）。请先备份重要数据，并在理解风险后使用。**

[简体中文](README.md) | **English**

> A Material 3 tool for managing multiple DSU (Dynamic System Updates) slots on Android.
> Supports Root (KernelSU / Magisk / APatch) and **Shizuku no-root native installation**, with no computer required.

![GitHub release](https://img.shields.io/github/v/release/XZY-01/DSUManager)
![Platform](https://img.shields.io/badge/Android-11%20~%2017-3ddc84)
![Language](https://img.shields.io/badge/Java-11-orange)
![UI](https://img.shields.io/badge/Material%203-Monet-6750A4)
![License](https://img.shields.io/badge/License-MIT-blue)

## Overview

**DSU Manager** is an Android app for DSU (Dynamic System Updates): install a GSI / ROM into an independent `dsu` slot, reboot to try it, and return to the main system whenever needed without modifying read-only partitions.

It started because the DSU experience on the Redmi K70 Pro running HyperOS was poor: only one slot was allowed, the installation entry was awkward, and logs were hard to inspect. It now supports multi-slot management, image/archive detection, exported installation logs, and **native installation without Root** using Shizuku to launch the system DSU installer.

- Tested device: **Redmi K70 Pro (manet / 23117RK66C)**, HyperOS 3.0 (Android 16), KernelSU
- Theoretically supports Android 11–17 (minSdk 30 / targetSdk 36)
- Pure Java + native Android Views (no AndroidX / Compose); APK is about 530 KB

## Screenshots

| Main screen (Root) | Main screen (Shizuku no-root) |
|---|---|
| <img src="docs/screenshots/main-root.jpg" width="420"> | <img src="docs/screenshots/main-shizuku.jpg" width="420"> |

| Software installation | Native installation |
|---|---|
| <img src="docs/screenshots/install-success.jpg" width="420"> | <img src="docs/screenshots/native-install.jpg" width="420"> |

| Settings | Theme color |
|---|---|
| <img src="docs/screenshots/settings.jpg" width="420"> | <img src="docs/screenshots/theme-color.jpg" width="420"> |

## Features

### Installation
- **Format detection**: `system.img`, `super.img`, `zip`, `tar`, `gzip`, Android sparse; `zst` / `xz` require system commands
- **Multi-partition installation**: `super.img` is split automatically and written partition by partition; split full-ROM folders are supported
- **Two installation modes**
  - **Software installation**: `gsi_tool` segmented pipeline, good compatibility, **requires Root**
  - **Native installation**: DSU Sideloader approach — compress to `.img.gz` locally, then launch `com.android.dynsystem` to finish installation; **no Root is required when Shizuku is authorized**
  - ⚠️ **Native installation only supports a single `system.img` (one DSU slot); multiple DSU slots require Root + software installation**
- **Software installation fallback**: if `gsi_tool` image submission is rejected by SELinux under KernelSU, a single `system.img` can be retried with **Try native installation** from the failure dialog
- **Automatic native cleanup**: after launching system DSU, installation status is polled and the temporary `.img.gz` under `Download/DSUManager/` is deleted when installation completes
- **Installation logs**: live logs during installation; success/failure dialogs include reasons; logs are exported through SAF only when **Save log** is tapped, and are not written automatically
- **Install details switch**: detailed live logs can be turned off

### Slot management
- Multi-slot list with storage usage, partition count, status, and system ✓ / userdata ✓ markers
- Boot once, every boot (sticky), disable, delete
- Move up/down, rename, resize userdata (rebuilds userdata)
- Clear failure reasons when refresh fails (permissions / SELinux / storage / missing gsi_tool, etc.)

### UI and experience
- Material 3 style; Monet dynamic colors + 8 preset colors + custom color picker
- Shows the running system by boot slot (HyperOS / ColorOS / LineageOS / MikuUI / Android), not the device name
- Slot management in Settings uses cached data for instant opening; the whole row toggles switches
- Changelog is built into the About page
- **Multilingual UI**: automatic system-language detection plus manual selection from 20 languages — Simplified Chinese, Traditional Chinese, English, Japanese, Korean, Spanish, French, German, Portuguese, Russian, Italian, Arabic, Hindi, Thai, Vietnamese, Indonesian, Turkish, Dutch, Polish, Ukrainian
- **Application log**: document icon to the left of Settings on the home screen; logs are kept in memory only, never written to disk, and disappear when the app process exits
- **DSU backup / restore**: back up a slot (system images + userdata + metadata) to `Download/DSUManager/backups/` and restore it from Settings
- **File picker selection**: choose the Android system picker (SAF) or MT Manager in Settings
- **In-app update check**: check the latest GitHub Release from About

### Environment and permissions
- Root mode: KernelSU / Magisk / APatch
- No-root mode: read slots through **Shizuku SDK**; switch the installation mode to **Native** to launch the system DSU installer through Shizuku (Shizuku must be running and authorized)
- Detects whether the app is running inside DSU and reports the main-system state separately to avoid false status

## Installation and usage

### Download
- Latest release: [Releases](https://github.com/XZY-01/DSUManager/releases/latest)
- Historical versions: the `apk/` directory contains APKs from v1.0 to the current version (also available in [Releases](https://github.com/XZY-01/DSUManager/releases))
- 123pan mirror (not always updated): https://4000162266.share.123pan.cn/123pan/46pUMh-Mps6v?pwd=9rDr#

### Requirements
- Android 11+ with DSU (dynamic partitions) support
- Root (recommended for full features; **multiple DSU slots, super/full ROMs, enabling/disabling/deleting slots require Root**)
  or [Shizuku](https://shizuku.rikka.app/) (no root: read slots + native installation of a single system.img)
- Unlocked bootloader (a normal DSU requirement)

### Quick start
1. Open the app and grant Root or Shizuku permission;
2. Tap `+` at the bottom right and choose an image, archive, or folder;
3. Set the slot name and userdata size;
4. Tap **Start installation**. Software installation requires Root; native installation automatically uses Shizuku when there is no Root;
5. After installation, choose **Boot once** or **Every boot** and reboot into DSU;
6. Installation logs can be exported anywhere through SAF using **Save log** in the result dialog.

### Native installation (DSU Sideloader approach)
```
system.img --gzip--> /sdcard/Download/DSUManager/<name>.img.gz
sh -c 'am start-activity -n com.android.dynsystem/com.android.dynsystem.VerificationActivity \
  -a android.os.image.action.START_INSTALL \
  -d file:///sdcard/Download/DSUManager/<name>.img.gz \
  --el KEY_USERDATA_SIZE <bytes> --el KEY_SYSTEM_SIZE <bytes>'
```
The actual write is performed by `com.android.dynsystem`, so a shell identity (Shizuku) is enough and Root is not required. The temporary `.img.gz` under `Download/DSUManager/` is deleted automatically when installation completes. The approach is the same as [DSU Sideloader](https://github.com/VegaBobo/DSU-Sideloader).

> ⚠️ **Limitation**: native installation can install only one `system.img` into one DSU slot, and the slot name is fixed to the system-assigned `dsu`. For **multiple DSU slots**, full ROMs, or multi-partition `super.img`, use **Root + software installation**.

## Supported formats

| Format | Description |
|---|---|
| `system.img` | Single system image (native / software installation) |
| `super.img` | Split automatically using LP metadata and installed partition by partition (software installation only) |
| `.zip` / `.tar` | Automatically looks for `system.img` / `super.img` / partition images |
| `.gz` | Decompressed and detected using the same rules |
| Android sparse | Automatically converted to raw |
| `.zst` / `.xz` | Requires `zstd` / `xz` commands on the device; otherwise reports unsupported (software installation only) |

## Build

This project **does not use Gradle**. It builds with Android SDK tools `aapt2` + `javac` + `d8` + `zipalign` + `apksigner` directly. See **[docs/BUILDING.md](docs/BUILDING.md)** for details.

```powershell
cd app
powershell -ExecutionPolicy Bypass -File .\build_apk.ps1
```

Output: `apk/DSUManager-v<version>.apk`.

## Project structure

```
DSUManager/
├── app/                  # source (Java + res + Shizuku jars + build script)
│   ├── src/com/dsh/dsumanager/
│   ├── res/
│   ├── libs/             # Shizuku SDK 12.2.0 (api / provider / aidl / shared)
│   ├── AndroidManifest.xml
│   └── build_apk.ps1
├── apk/                  # all historical APKs
├── docs/                 # build guide + screenshots
├── README.md             # Chinese README
├── README_EN.md          # English README
├── CHANGELOG.md
└── LICENSE
```

## Versions

Current version: **v3.0**. See **[CHANGELOG.md](CHANGELOG.md)** for the full version history; every version's APK is available under `apk/` and in Releases.

## Acknowledgements

- [Shizuku](https://github.com/RikkaApps/Shizuku) (RikkaApps) — no-root shell capability
- [DSU Sideloader](https://github.com/VegaBobo/DSU-Sideloader) — native installation (VerificationActivity) approach
- KernelSU / Magisk / APatch — Root solutions
- Testing and feedback: Coolapk community
- **DeepSeek** — AI contributor

## Disclaimer

- DSU installation does not modify read-only partitions. Reboot to return to the main system if installation fails or is incompatible; however, **userdata and slot data may be lost during operations**, so back up important data.
- This project is provided as-is; the authors are not responsible for flashing issues, data loss, or device damage. Use it only after understanding the risks.
- Use only system images you are legally authorized to use.

## Developers

- **XZY** — [Coolapk profile](https://www.coolapk.com/u/28096321)
- **大肥鱼** — [DeepSeek](https://www.deepseek.com/)

## License

[MIT](LICENSE). Third-party components (Shizuku SDK) follow their Apache-2.0 license; see [THIRD_PARTY.md](THIRD_PARTY.md).
