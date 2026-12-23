# PulsePath Project 2

SDG 3: Good Health and Well-being. PulsePath tracks local water records, displays current Kuala Lumpur weather, reads the device accelerometer, and can back up a record to Cloud Firestore.

## Build

Open this folder in Android Studio and run the app configuration. The application ID is com.example.pulsepath.project2. The Room database is pulsepath_database, with table water_entries.

## Firebase setup

1. Create a Firebase project and register an Android app with package name com.example.pulsepath.project2.
2. Create a Cloud Firestore database. Configure security rules appropriate for your project and authentication policy. Enable Firebase Authentication with the Anonymous sign-in provider. Configure Firestore rules so an authenticated user can access only their own users/{userId}/water_backups/{backupId} documents.
3. Put the matching google-services.json file in the app directory; the Google services plugin reads it during the build.
4. Run the app, add a local record, open Cloud backup and tap Backup newest record. Verify the document under users/{userId}/water_backups in the Firestore console.
5. If access is denied, use an instructor-approved, limited-scope test setup. Do not upload sensitive data or leave an unrestricted database publicly writable.

The app uses Firebase configuration from google-services.json. This prototype uploads one record only on explicit action; it uses anonymous authentication and does not provide automatic sync, cloud retrieval, or conflict handling. An anonymous account may be lost after app data is cleared or the app is uninstalled, so this is not a cross-device recovery solution.

## Verify

- Add a water record, restart the app, and verify it is still shown.
- Open Live weather and refresh; the response comes from Open-Meteo, using fixed Kuala Lumpur coordinates.
- Open Movement sensor and tilt a device, or use the emulator's virtual accelerometer controls.
- After Firebase configuration, upload a sample record and inspect it in Firestore.

The accelerometer includes gravity and is not a step counter. The records screen sums all stored entries, not only records from the current day.
