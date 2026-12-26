# hid-watch

A lightweight, standalone Wear OS Bluetooth HID remote (**Wear Remote** `v0.2.0`) that turns your smartwatch into a wireless trackpad, keyboard, and navigation controller for your phone — with zero phone-side setup.

<details>
<summary><b>Why I built this</b></summary>

After a display issue, touch on my phone occasionally drops out at the worst moments — like in the middle of a payment or a quick task. Since I already have a Wear OS watch on my wrist, I built this strictly as a lightweight fallback and extra preparation for whenever a phone screen breaks or stops cooperating: a standalone Bluetooth HID remote to move a cursor, navigate, and type basic input straight from the watch.

</details>

## Features
- **Trackpad (`Pad`)**: Slide to move the cursor, tap to click, long-press to toggle drag-hold, rotate the bezel or crown to scroll, and expand to **Fullscreen** edge-to-edge on round watches.
- **Nav Pad (`Nav`)**: Circular D-Pad (`Up` / `Down` / `Left` / `Right` / `OK`), bezel scroll, plus `Back`, `Home`, and `Recents` (long-press `Recents` for quick app switch).
- **Keyboard**: `Type / Speak` using your watch's native keyboard or voice dictation, plus instant `⌫`, `Space`, `↵`, `Esc`, `Tab`, and `Wake` keys.
- **Connect (`●`)**: Paired device list (phones sorted first), explicit **Disconnect / Cancel**, trackpad speed (`0.7x` / `1.2x` / `1.9x` / `2.6x`), discoverable toggle, and live HID diagnostics.

> Tip: Press your watch's physical side button to exit the app — edge swipes stay reserved for the trackpad.

## Quick Install
1. **From GitHub Actions**: Download `wear-remote-debug-apk` from the latest **Build Wear Remote** run under **Actions** and unzip `wear-debug.apk`.
2. **Or build locally**:
   ```bash
   ./gradlew :wear:testDebugUnitTest :wear:assembleDebug
   ```
3. **Sideload to your watch** via Wireless Debugging (`adb install -r wear-debug.apk`).

## Documentation
- [Setup & Pairing Guide](docs/setup.md) — Wireless Debugging, `adb mdns services`, Watch ↔ Phone & Mac connection.
- [Architecture & HID Protocol](docs/architecture.md) — Composite HID descriptors, `RemoteTransport`, Wear OS UX decisions, and Phase 2 roadmap.
- [Changelog](CHANGELOG.md) — Release history.
