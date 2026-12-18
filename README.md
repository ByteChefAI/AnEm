# Focus Flow

A tiny native Android focus timer demo. Start, pause, or reset a 25-minute
session, and check off a few daily tasks.

## Build

Install JDK 17 or newer and Android SDK Platform 36, then run:

```sh
./gradlew assembleDebug
```

The APK is written to
`app/build/outputs/apk/debug/app-debug.apk`.

## Run in the WebAssembly Android emulator

Focus Flow can be run in [Vetro](https://1vcian.me/Vetro/app/), a full Android
system running in WebAssembly in a desktop Chromium browser:

1. Build the APK using the steps above.
2. Open Vetro and wait for the Android home screen to appear.
3. Open its Apps panel and drop `app-debug.apk` onto the phone.

The first visit downloads a large Android snapshot and needs several gigabytes
of free memory. Vetro currently supports desktop Chrome or Edge.