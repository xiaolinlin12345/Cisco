# Cisco development progress

> This page is a project tracker, not a live telemetry feed. The GitHub Actions link below shows the real-time build state.

## Current snapshot — 2026-12-21
- [x] GitHub repository connected and Android project scaffold committed.
- [x] Kotlin/Jetpack Compose starter screen added.
- [x] GitHub Actions workflow configured to build a debug APK and upload it as an artifact.
- [ ] First APK build: **currently running at last check**. The setup, checkout, JDK 17, and Gradle setup steps passed; `gradle assembleDebug` was still running. APK upload had not started, so there is no verified downloadable APK yet.
- [ ] Replace local placeholder chat replies with a real AI service.
- [ ] Add voice input and spoken responses.
- [ ] Add Android floating companion and permission flow.
- [ ] Add web tools, memory, and media creation integrations.
- [ ] Test installation and behavior on a real Android phone.

## What is actually working now
The repository contains an early Android app scaffold. The chat UI is only a prototype; its reply is a local placeholder. Voice, floating overlay, cloud AI, browsing, memory, and media generation are not yet implemented.

## Check progress from your phone
1. Open [Actions](https://github.com/xiaolinlin12345/Cisco/actions) to see each build live.
2. Open the latest **Build Cisco Android APK** run.
3. When it says **Success**, open the run's Artifacts section and download `Cisco-debug-apk`.
4. If it says **Failure**, open the build job and its logs to see the exact error.

## Next development priorities
1. Confirm and fix the first Android build.
2. Deliver a verified APK artifact.
3. Build the voice-first chat experience.
4. Implement the floating assistant character.
5. Connect a strong AI provider after checking official model availability, privacy, and API costs.
