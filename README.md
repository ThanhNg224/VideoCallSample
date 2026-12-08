# VideoCallSample

A legacy Android Stringee Call2 kiosk demo designed for landscape tablets. It supports incoming/outgoing calls, camera and microphone permission handling, and call audio/sensor controls. It is a sample rather than a production call station.

## Build

Use JDK 21 for the app's Java target and Android SDK Platform 35. The minimum Android version is API 24. Use the checked-in Gradle wrapper:

```sh
./gradlew --version
./gradlew :app:assembleDebug
```

Windows: run `gradlew.bat` with the same arguments. The build needs network access to resolve the existing Stringee Android SDK dependency.

## Sandbox test

On a test device, open the app. It stays disconnected until you tap **Connect to sandbox** and enter a short-lived token issued by your approved sandbox tooling. Tokens are not saved by the app. Enter a consenting test peer's sandbox ID explicitly. A blank peer or disconnected client cannot start a call. Verify call, permission-denial, hang-up, and reconnect on isolated test devices. Do not use production tokens, customer IDs, or real recordings.

Any token shipped in older source or APK versions should be treated as exposed and revoked where applicable. Updating the current source does not erase Git history or old APKs.
