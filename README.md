# VideoCallSample

An Android Stringee Call2 demo for landscape kiosk tablets. It handles outgoing and incoming calls, camera and microphone permissions, and in-call audio and sensor controls. It is designed for a controlled sandbox, not deployment as a production calling station.

## Historical screenshot

Kiosk call setup from an earlier version. The current sandbox sign-in flow differs from the one shown.

![Screenshot_2025-05-14-17-35-11-455_com stringee videocallsample](https://github.com/user-attachments/assets/281460e8-73c4-4a84-8568-9c3ee852b487)

## Build

1. Install JDK 21 and Android SDK Platform 35. The app's minimum Android API is 24.
2. With network access for dependency resolution, run from the repository root:

   ```sh
   ./gradlew :app:assembleDebug
   ```

   On Windows, use `gradlew.bat :app:assembleDebug`. See the [build workflow](.github/workflows/sandbox-build.yml) for the same secret-free build in CI.

## Make a sandbox call

1. Open the app on an authorized test device. It starts disconnected.
2. Tap **Connect to sandbox** and enter a short-lived test token issued by your approved sandbox tooling. The app does not save it.
3. Enter a consenting peer's sandbox ID and tap **Make Call**. Check incoming/outgoing audio and video, permission denial, hang-up, and reconnect separately. The debug build does not exercise those device behaviors.

## Code map and limits

The [Android source](app/src/main/java/com/stringee/videocallsample) separates connection setup, incoming and outgoing call activities, and sensor utilities. Never use production tokens, customer IDs, or real recordings. Revoke any credentials previously distributed in source or APKs where applicable; a clean current tree does not erase Git history or old builds.
