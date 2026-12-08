# WakeCycle — Screen Timeout Widget for Android

**WakeCycle** is a lightweight, minimalist Android home screen widget that lets you cycle through screen timeout durations with a single tap—without ever opening your device's system settings.

---

## Why WakeCycle?

Whether you are a **university student typing up lecture notes on your phone**, **reviewing study materials during your daily commute**, or following a recipe, having your screen constantly dim and lock every 30 seconds is frustrating. Diving into *Settings → Display → Screen timeout* every time you switch tasks breaks your focus.

WakeCycle puts a clean, high-contrast toggle right on your home screen so you can keep your display awake when you need it, and quickly switch back to save battery when you're done.

---

## Features

- **One-Tap Cycling:** Tap the widget to instantly cycle through 4 preset timeout durations:
  `30s` → `1m` → `5m` → `10m` → `30s`
- **Persistent State:** Remembers your last selected timeout using `SharedPreferences` and stays in sync with Android's system display settings.
- **Minimalist Dark UI:** Pure black (`#000000`) rounded-corner background with bold, crisp white typography that blends seamlessly into any home screen setup.
- **Flexible Sizing:** Designed to look sharp and readable as both a compact `1x1` icon-sized widget or a larger `2x2` tile.
- **Zero Bloat:** No background services, no ads, no tracking, and no unnecessary UI—just a single permission prompt on first launch.

---

## Use Cases

- **Students on the Go:** Keep your screen awake for 5 or 10 minutes while reading PDFs, flashcards, or lecture notes on the bus or train, then tap back to 30 seconds once you arrive.
- **Quick Note-Taking:** Prevent the screen from sleeping while jotting down ideas or transcribing notes on your phone.
- **Battery Saver:** Easily revert long screen-on times back to 30 seconds with a single tap before putting your phone in your pocket.

---

## Installation & Setup

### 1. Build from Source
1. Clone this repository and open the project folder in **Android Studio**.
2. Wait for Gradle to sync (requires **AGP 8.6.0** / **Gradle 8.7** or compatible).
3. Build the APK via **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Transfer `app-debug.apk` to your Android device and install it.

### 2. Grant System Permission
1. Launch the **WakeCycle** app once from your app drawer.
2. You will be automatically redirected to Android's **Modify system settings** screen—toggle the permission **ON**.
   > **Note for Android 13+ (Samsung, Xiaomi, Pixel, etc.):** If the toggle is grayed out due to *Restricted Settings*, open **Settings → Apps → WakeCycle**, tap the **three-dot menu (⋮)** in the top-right corner, and select **Allow restricted settings**.

### 3. Add to Home Screen
1. Long-press an empty space on your home screen and open **Widgets**.
2. Find **WakeCycle** and drag it onto your home screen (`1x1` or `2x2`).
3. Tap the widget anytime to cycle through `30mp` (`30s`), `1p` (`1m`), `5p` (`5m`), and `10p` (`10m`).

---

## Permissions

- `android.permission.WRITE_SETTINGS`: Required strictly to update the system `SCREEN_OFF_TIMEOUT` value when you tap the widget.

---

## License

This project is open-source and available under the [MIT License](LICENSE).
