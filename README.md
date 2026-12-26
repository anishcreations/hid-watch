# hid-watch

**Wear Remote** — use your Wear OS Galaxy Watch (Watch 4 / 5 / 6 / 7 / Ultra / FE) as a Bluetooth HID **trackpad + touch digitizer + keyboard + navigation remote** for your Android phone — no phone app required in Phase 1.

<details>
<summary><b>Why I built this</b></summary>

After a display issue, touch on my phone occasionally drops out at the worst moments — like in the middle of a payment or a quick task. Since I already have a Wear OS watch on my wrist, I built this strictly as a lightweight fallback and extra preparation for whenever a phone screen breaks or stops cooperating: a standalone Bluetooth HID remote to move a cursor, navigate, and type basic input straight from the watch.

</details>

## Features (Phase 1 — Bluetooth HID)
- **Trackpad (`Pad`)**: Slide to move cursor, tap to left-click, long-press to toggle drag-hold, rotate bezel/crown to scroll, plus bottom `Back` / `Home` / `Recents` buttons.
  - **`Touch: ON` / `Cursor` toggle**: Switch to real HID Touch Digitizer (`Touch: ON`) for direct finger-like swipes and scrolling, or stay in `Cursor` mode for mouse pointer control.
  - **Fullscreen Trackpad**: Tap the subtle expand icon in the top-right corner of the pad to use the entire round watch face edge-to-edge.
- **Nav Pad (`Nav`)**: Circular D-Pad (`Up` / `Down` / `Left` / `Right` / `OK`), bezel/crown scroll, `Back` / `Home` / `Recents` (long-press `Recents` for quick app switch `Alt+Tab`).
- **Keyboard**: `Type / Speak` using your watch's native keyboard or voice dictation, plus instant `⌫`, `Space`, `↵`, `Esc`, `Tab`, and `Wake` (Power) keys.
- **Connect (`●`)**: Lists paired devices (phones sorted first), explicit **Disconnect / Cancel**, trackpad speed (`0.7x` / `1.2x` / `1.9x` / `2.6x`), discoverable toggle, and live HID diagnostics.

> Exit the app using your watch's physical side button (`windowSwipeToDismiss` is disabled so left-edge trackpad swipes don't close the app).

---

## Install on Galaxy Watch

### Option A: Download from GitHub Actions
1. Open the **Actions** tab on `hid-watch`.
2. Open the latest **Build Wear Remote** run and download **`wear-remote-debug-apk`**.
3. Unzip to get `wear-debug.apk`.

### Option B: Build locally
```bash
./gradlew :wear:testDebugUnitTest :wear:assembleDebug
```
The APK is output to `wear/build/outputs/apk/debug/wear-debug.apk`.

### Sideload via Wireless Debugging (`adb`)
1. On your Galaxy Watch: **Settings → About watch → Software information → tap Software version 7 times** to enable Developer options.
2. Go to **Settings → Developer options → ADB debugging** (On) → **Wireless debugging** (On).
3. Tap **Pair new device** on the watch, then on your computer run:
   ```bash
   adb mdns services
   adb pair <WATCH_IP>:<PAIR_PORT> <6_DIGIT_CODE>
   adb connect <WATCH_IP>:<DEBUG_PORT>
   adb -s <WATCH_IP>:<DEBUG_PORT> install -r wear/build/outputs/apk/debug/wear-debug.apk
   ```

---

## First-Time Connection (Watch ↔ Phone)
1. Open **Wear Remote** on your watch and allow **Bluetooth** permissions.
2. Make sure your phone and watch are paired in Bluetooth settings.
3. On the **Connect** screen, tap your phone to connect as a Bluetooth mouse, touch digitizer, and keyboard.
   - If the phone prompts to allow input device access, accept it.
4. Once connected, Wear Remote automatically opens the **Trackpad**.

---

## Phase 1 vs. Phase 2 Note
Phase 1 uses the standard Android `BluetoothHidDevice` profile directly from the watch so nothing needs to be installed on your phone. If a specific phone or One UI Watch firmware build restricts `BluetoothHidDevice` (shown under **HID Diagnostics** on the Connect screen), Phase 2 will add a lightweight `:phone` companion APK using an `AccessibilityService` over the existing Wear OS connection.
