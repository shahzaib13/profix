# Decisions

Newest first. Each entry says who decided and why.

## 2026-12-09: Code made simpler for students (asked by the user)
- The user asked for code a student can explain to the teacher, without extra "production" parts, keeping every feature and the same UI.
- `FormHelper.java` and `booking/StatusChip.java` merged into one `Helper.java`, together with code that was copied in several screens: service icon, rating text ("New" or "4.5"), stat box.
- Login helpers (`loadUserAndOpenHome`, `openHome`, `logout`) moved from `SplashActivity` to `Session`, so the Splash screen only shows the logo.
- `item_status_step.xml` uses LinearLayouts instead of ConstraintLayout, the only layout that used it; the `constraintlayout` line left `build.gradle` (Material still brings it in internally).
- Nested `a ? b : c ? d : e` replaced with if/else, casts like `((TextView) findViewById(...))` replaced with a variable, `this::showMenu` with `v -> showMenu(v)`, `ContextCompat.getColor` with `getColor`.
- Unused resources removed: 8 icons, `font/jakarta.xml`, 5 unused values.
- Fixed on the way: on a live update a step title (e.g. "Accepted") stayed grey after the step was reached.
- Kept on purpose, because removing them would break something: `Session.isMissing` (app reopened after Android closed it), live listeners, the rating batch, `Locale.US` in number and date formats.

## 2026-11-27: Firebase connected (decided by the user)
- Project `profix-c2252` (the user's Google account), Firestore in test mode until `firestore.rules` is published. `google-services.json` is in `android/app/`.
- `TempDatabase.java` is gone. Login and register use Firebase Authentication; the profile is read from `users/{uid}` into `Session.user`. Lists use one `whereEqualTo` query and sort on the phone, so no Firestore indexes are needed.
- Live updates with `addSnapshotListener(activity, ...)` on Customer Home, My bookings, Technician Home and the booking screen: Android stops listening when the screen is hidden, so there is nothing to clean up.
- A review's id is its booking's id (one review per booking). Rating = one batch: the review, `FieldValue.increment` on the technician's ratingTotal and reviewCount, and `rated = true` on the booking.
- Demo data is created by `tools/seed_firebase.py` through Firebase's web API, logged in as each demo user, so it follows the same rules as the app.
- Mistake and fix: `tools/test_rules.py` was first run before the rules were published; its "must be blocked" writes went through and changed one booking, one review and Kashif's rating and rate. All were put back the same hour from the seed values, and the script now stops before any write when the database is open.

## 2026-11-18: All features first, Firebase at the end (decided by the user)
- The user asked to finish every feature except Firebase, and to connect Firebase at the end.
- `TempDatabase.java` keeps users, technicians, bookings and reviews in the phone's memory, with demo accounts (password `123456`): customers `ali@profix.pk`, `sara@profix.pk`; technicians `usman@profix.pk` (Plumbing), `kashif@profix.pk` (AC), `asif@profix.pk` (Electrical), and six more. Data is lost when the app closes.
- Every place that will call Firebase has a `// TODO Firebase:` comment naming the exact call, so the switch is one search away. Then `TempDatabase.java` is deleted.
- Risk (lesson 3 of the plan): Firebase calls are asynchronous, so each `load...` method will change shape (callbacks) when Firebase arrives. The screens and layouts stay as they are.
- Booking date and time are chosen with chips (next 7 days; 9 AM to 7 PM every 2 hours), like Urban Company, instead of calendar dialogs: fewer taps and less code.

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
