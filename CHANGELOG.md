# Changelog

All notable changes to **hid-watch** are documented in this file.

## [0.2.0] - 2026-12-26
### Added
- Fullscreen Trackpad toggle (`OpenInFull` / `CloseFullscreen`) for edge-to-edge cursor movement on round watches.
- Explicit **Disconnect / Cancel** action while `Connecting`, plus a 10s connection timeout and accurate per-device subtitles.
- Horizontal `AC Pan` (`0x0238`) support in the HID Mouse report descriptor.
- `docs/setup.md`, `docs/architecture.md`, and `CHANGELOG.md`.

### Changed
- Redesigned Wear OS adaptive launcher icon with a watch-dial bezel, depth-layered pointer, and wireless signal arcs.
- Replaced `"KB"` text pill with a keyboard icon in the top mode bar.
- Streamlined `ConnectScreen` (`autoCentering = null`) and tightened `NavPadScreen` button sizing for symmetrical circles on `450×450` displays.
- Simplified `README.md` and updated repository remote to `anishcreations/hid-watch`.

### Fixed
- Fixed rotary bezel/crown scrolling by ordering `.onRotaryScrollEvent` before `.focusable()` and lowering the scroll threshold to `16f`.
- Replaced competing gesture detectors on `TrackpadScreen` with a unified `awaitEachGesture` handler.

## [0.1.0] - 2026-12-26
### Added
- Initial standalone Wear OS Bluetooth HID remote (`:wear` module).
- Composite HID descriptor for Mouse, 6KRO Keyboard, and Consumer Control (`Back`, `Home`, `Wake`).
- Trackpad, circular Nav Pad, `Type / Speak` Keyboard (`RemoteInputIntentHelper`), and Connect + HID Diagnostics screens.
- JVM unit tests (`HidDescriptorTest`, `HidKeyMapTest`, `HidReportBuilderTest`) and GitHub Actions APK build workflow.
