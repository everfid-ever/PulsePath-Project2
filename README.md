# PulsePath Project 2

PulsePath is an Android hydration app supporting SDG 3: Good Health and Well-being. It stores water records on the device, displays live Kuala Lumpur weather, shows accelerometer readings, and offers a personal cloud backup and an opt-in community hydration feed.

## Features

- Room stores, displays, and deletes local water records.
- Open-Meteo provides live weather for fixed Kuala Lumpur coordinates through a REST API.
- The accelerometer displays device acceleration along the X, Y, and Z axes.
- Firebase Authentication and Cloud Firestore support manual backup of the latest water record.
- The community feed lets a user share the latest record's glass count and sharing time. Other signed-in users can view it, and its owner can delete it. Personal notes are not shared to the community.

## Build and Firebase setup

1. Open this folder in Android Studio, allow Gradle to sync, and run the app configuration. The application ID is `com.example.pulsepath.project2`.
2. Create a Firebase project, register an Android app with that application ID, and place its matching `google-services.json` in the `app` directory. This configuration file is not included in this repository.
3. Create a Cloud Firestore database and enable the Anonymous sign-in provider in Firebase Authentication.
4. Review and publish the repository's `firestore.rules` in Firestore Database → Rules. These rules preserve private user backups and allow authenticated community sharing.
5. Add a local water record, open Cloud backup, and tap **Back up latest record** to test personal backup. Choose **Explore community hydration** and tap **Share latest record** to test the shared feed.

## Verify

- Add a water record, restart the app, and confirm that it remains available locally.
- Open Weather and refresh the Open-Meteo response. Open Movement and tilt the device or use the emulator's virtual accelerometer controls.
- Check the personal backup at `users/{userId}/water_backups/{backupId}` and the community share at `community_water_entries/{postId}` in Firestore.
- Use two separately authenticated installations to verify that both can see community shares and that users cannot delete another user's share.

Personal backup is manual and stores only the latest record when requested; it does not restore records or automatically synchronize Room. Clearing app data or uninstalling may make an anonymous account's personal backup inaccessible. The community feed shows up to 30 recent shares. The accelerometer includes gravity and is not a step counter. The home screen totals all saved entries, not only entries from the current day.
