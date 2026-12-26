# Architecture & HID Protocol

## Transport Abstraction (`RemoteTransport`)
All UI and ViewModel logic talks to [RemoteTransport.kt](../wear/src/main/java/com/wearremote/wear/hid/RemoteTransport.kt) rather than Android Bluetooth APIs directly:

- **Phase 1 (`HidRemoteTransport`)**: Uses Android's `BluetoothHidDevice` profile (`SUBCLASS1_COMBO`) directly from the watch so nothing needs to be installed on the phone.
- **Phase 2 (Planned Companion Fallback)**: If a watch/phone firmware combination restricts `BluetoothHidDevice` or needs native touch-screen swipes, a lightweight `:phone` `AccessibilityService` companion module can implement the same `RemoteTransport` interface without changing the watch UI.

---

## Composite USB/Bluetooth HID Descriptor
Defined in [HidDescriptor.kt](../wear/src/main/java/com/wearremote/wear/hid/HidDescriptor.kt):

| Report ID | Device | Size | Payload |
| --- | --- | --- | --- |
| `1` | Mouse | 5 bytes | `[buttons (3 bits), dx, dy, vWheel, hPan]` |
| `2` | 6KRO Keyboard | 8 bytes | `[modifiers, reserved, key1..key6]` |
| `3` | Consumer Control | 2 bytes | 16-bit LE usage (`0x0224` Back, `0x0223` Home, `0x0030` Power) |

---

## Wear OS UX & Input Decisions
- **Swipe-to-dismiss disabled**: `android:windowSwipeToDismiss` is set to `false` in `themes.xml` so left-edge trackpad swipes never accidentally close the app. Users exit with the watch's physical side button.
- **Rotary bezel / crown focus**: `.onRotaryScrollEvent` is placed *before* `.focusRequester(focusRequester).focusable()` in Compose modifier chains so rotary events bubble cleanly from the focused container to the scroll handler.
- **Unified gesture handling**: `TrackpadScreen` uses a single `awaitEachGesture` loop with an `8.dp` touch-slop deadzone to separate taps, 450ms long-press drag-hold, and smooth sub-pixel cursor movement.
- **Serialized key pacing**: `HidRemoteTransport` wraps key-down / key-up reports in a coroutine `Mutex` (`20ms` hold, `18ms` inter-key gap) so rapid text input doesn't drop HID packets.
