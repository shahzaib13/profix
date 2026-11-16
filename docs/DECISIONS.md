# Decisions

Newest first. Each entry says who decided and why.

## 2026-11-16: Setup without Android Studio (decided by the user)
- This Mac had no Android tooling. The user asked not to connect a phone and to run everything here.
- Installed from the terminal: Java 17 (`openjdk@17`), Android command-line tools, Gradle 9.9.1 (Homebrew), then SDK platform 36, build-tools 36.0.0, platform-tools and the emulator. Android Studio is not needed; it can open `android/` later if wanted.
- The emulator runs without a window; Claude takes screenshots with `adb` to show the screens.
- Versions: Android Gradle Plugin 9.5.1, compileSdk/targetSdk 36, minSdk 24, Material 1.14.0.

## 2026-11-16: Scope answers (decided by the user)
- **Reject:** technicians can reject a pending request (`REJECTED`). Not on the slides, added so unwanted requests do not stay pending forever.
- **Firebase:** the user creates the Firebase project in their own Google account and gives `google-services.json`. Until then, screens are built without Firebase.
- **Plan approved:** `docs/PLAN.md`; Phase 0 started.
- `google-services.json` is committed, not ignored: teammates need it to build, and Firebase's own docs say it is not a secret (data is protected by the security rules).

## 2026-11-16: Android Java instead of the slides' HTML/CSS/JS (assignment instruction)
- The assignment asks for a Java mobile app. Firebase Auth and Firestore stay as on the slides, so only the frontend changes. Tell the instructor.
- Not built (the slides call them future work): maps, payments, commission, CNIC checks, push notifications.
