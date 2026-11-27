# ProFix (course assignment, not an FYP)

Android app in **Java** for a home-repair marketplace: customers find plumbers, AC and electrical technicians in Sahiwal, compare ratings and rates, send a booking request; technicians accept or reject and move the job to completed; customers rate the job. Firebase Auth + Firestore, no own backend.

- Scope: `docs/PLAN.md` section 1 (from the slides' MVP). Nothing else without the user's OK.
- Decisions: `docs/DECISIONS.md`
- Status (2026-11-27): Firebase connected (project `profix-c2252`, Auth + Firestore, live listeners). Every flow tested on the emulator against Firebase. Left: the user publishes `firestore.rules` in the console, then `python3 tools/test_rules.py`, then the APK. Screens: `docs/design/screens/` (`fb_*` = on Firebase).
- Demo accounts (password `123456`), made by `tools/seed_firebase.py`: `ali@profix.pk`, `sara@profix.pk` (customers); `usman@`, `kashif@`, `asif@profix.pk` and six more (technicians).
- Never run write tests against Firebase while the rules are not published: the database is open and the data really changes (happened once on 2026-11-27, repaired).
- Sources: the PDF (slides, sets scope) and the .docx (business proposal) in this folder.

## How we work
- Reply in Roman Urdu with English technical terms. Code, comments and docs in English.
- **Code must be readable by a beginner.** Activities + XML layouts, `findViewById`, Firebase calls inside the Activity, plain model classes. No fragments, MVVM, ViewModel, LiveData, Hilt, RxJava, Kotlin or Compose. Names match: `LoginActivity` ↔ `activity_login.xml`, `TechnicianAdapter` ↔ `item_technician.xml`.
- All text in `strings.xml`, all colours in `colors.xml`, text styles `@style/Text.*` in `themes.xml`.
- UI must still look polished: light theme only, one brand blue, Plus Jakarta Sans, Material Symbols Rounded icons (`python3 tools/icon.py <name> [filled]`). Every button has pressed, disabled and loading states.
- Tell the user before any big download (internet here can be slow).
- Commit after every working feature.

## Commands (run from `android/`)
- Environment: `export JAVA_HOME=/opt/homebrew/opt/openjdk@17 ANDROID_HOME=/opt/homebrew/share/android-commandlinetools`
- Start the emulator (no window, Pixel 7, Android 36): `$ANDROID_HOME/emulator/emulator -avd profix -no-window -no-audio -no-boot-anim -no-snapshot-save -memory 2048 -gpu swiftshader_indirect &`
- Build: `gradle assembleDebug` (APK in `app/build/outputs/apk/debug/`)
- Install on the running emulator: `$ANDROID_HOME/platform-tools/adb install -r app/build/outputs/apk/debug/app-debug.apk`
- Screenshot: `$ANDROID_HOME/platform-tools/adb exec-out screencap -p > shot.png`
