# Setup & Pairing Guide

## 1. Install on Galaxy Watch (Wireless Debugging)
1. On your watch, open **Settings → About watch → Software information** and tap **Software version** 7 times to enable **Developer options**.
2. Open **Settings → Developer options** and turn on **ADB debugging** and **Wireless debugging**.
3. Make sure your watch and computer are on the **same Wi-Fi network**.
4. Tap **Pair new device** on the watch, then run on your computer:
   ```bash
   # Auto-discover your watch's pairing and debug ports over Wi-Fi
   adb mdns services

   # Pair using the _adb-tls-pairing._tcp IP:PORT and 6-digit code
   adb pair <WATCH_IP>:<PAIR_PORT> <6_DIGIT_CODE>

   # Connect to the _adb-tls-connect._tcp IP:PORT
   adb connect <WATCH_IP>:<DEBUG_PORT>

   # Install targeting only the watch
   adb -s <WATCH_IP>:<DEBUG_PORT> install -r wear/build/outputs/apk/debug/wear-debug.apk
   ```

Once paired, future installs only need `adb mdns services` + `adb connect <WATCH_IP>:<DEBUG_PORT>`.

---

## 2. Connect Watch → Phone
1. Ensure your phone and watch are paired in **Bluetooth settings**.
2. Open **Wear Remote** on your watch and grant **Bluetooth** permissions.
3. On the **Connect** screen (`●`), tap your phone to connect as a Bluetooth mouse & keyboard.
   - Accept any "Allow input device" prompt on your phone if shown.
4. Once connected, Wear Remote switches directly to the **Trackpad**.

---

## 3. Connect Watch → Mac (Optional)
Standard HID mouse and keyboard input also works with macOS:
1. On the watch's **Connect** screen, tap **Make Watch Discoverable**.
2. Pair the watch in **macOS System Settings → Bluetooth**.
3. **Important**: Always initiate the connection **from Wear Remote on the watch** (tap your Mac in **Paired Devices**) rather than clicking the watch in macOS Bluetooth settings — macOS drops incoming general-profile connections to Wear OS watches.
4. `Recents` maps to `GUI + Tab` (`⌘ + Tab` app switcher on macOS). `Back` / `Home` use Android Consumer Control codes.
