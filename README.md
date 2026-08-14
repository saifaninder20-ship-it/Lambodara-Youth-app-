# Lambodara Youth Ganesh Chanda Collection App

Native Android (Kotlin) application for **Ganesh Chanda** collection management, app-only payment status tracking, receipt preview, and ESC/POS Bluetooth thermal receipt printing.

## Branding

- Header title: `LAMBODARA YOUTH`
- Subtitle/location: `KOTHIRAMPUR, KARIMNAGAR`
- Default generated circular logo is included in code; admins can upload/change the header logo from the app.
- Admin can upload a UPI QR image. When payment mode is `UPI`, both the HTML preview and the thermal receipt include the QR code.

## Admin Login

- User: `7936097176`
- Password: `12112008`

All interface customization options are available only after admin login:

- Change header title
- Change subtitle/location
- Change receipt footer
- Upload/change header logo
- Upload/change UPI QR code

## Features

- Add donation collection records with receipt number, date/time, donor name, mobile number, amount, payment mode, received by, and internal status.
- Mark records as `Received` or `Pending` inside the app.
- Internal status is intentionally **not printed** on the physical thermal receipt.
- Dashboard summaries:
  - Total collections
  - Total received amount
  - Total pending amount
  - Donor list filtered by `All`, `Received`, or `Pending`
- HTML receipt preview before printing.
- Bluetooth paired-printer selection and ESC/POS printing.
- ESC/POS image raster generation converts uploaded logo and QR images to monochrome bitmaps for 58mm/80mm compatible printers.

## Project Structure

```text
app/src/main/java/com/lambodarayouth/chanda/
├── MainActivity.kt   # UI, dashboard, admin panel, HTML preview, image upload, printer selection
├── Database.kt       # SQLite database for records and app settings
├── Models.kt         # Data models for collection records and settings
└── Printer.kt        # ESC/POS Bluetooth printer integration and bitmap raster commands
```

## Visual Preview

Open `docs/preview.html` in a browser to see a static visual preview of the dashboard, admin panel, and thermal receipt layout before installing the APK.

## Build APK

Prerequisites:

- Android Studio or command-line Android SDK
- JDK compatible with Android Gradle Plugin
- Internet access on first build to download Gradle dependencies

Commands:

```bash
gradle assembleDebug
```

The debug APK will be generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

For a release APK, configure signing in `app/build.gradle`, then run:

```bash
gradle assembleRelease
```

## Printer Setup

1. Pair the thermal printer from Android Bluetooth settings.
2. Open the app and create/open a receipt.
3. Tap **Print Receipt**.
4. Select the paired printer.
5. The app stores the selected printer address for reconnect-style reuse in printer code.

## Notes

Thermal printers do not support true opacity watermarks. The app prints the selected logo as a clean monochrome centered header bitmap, and prints the UPI QR bitmap only when the record payment mode is `UPI`.
