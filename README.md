# ProFix

**Peer-to-peer home repair app for Sahiwal.** Customers find a plumber, AC technician or electrician, compare ratings and rates, and send a booking request straight to the technician. The technician accepts or rejects it and moves the job to completed. The customer then rates the job.

Android app in **Java**. Course: Virtual Systems & Services, University of Sahiwal.

![All screens](docs/design/ALL_SCREENS.png)

## What the app does

| Who | Can do |
|---|---|
| **Customer** | Register and log in · choose a service (Plumbing, AC Repair, Electrical) · see technicians sorted by rating, price or experience, or only 4★ and up · open a technician's profile with reviews · send a booking request (problem, address, day, time) · follow its status · call the technician · rate the job after it is completed |
| **Technician** | Register and log in · fill in a profile (service, rate, experience, area, about) · see new, active and finished requests · accept or reject a request · start the job · mark it completed · call the customer · edit the profile |

A booking moves through: **Pending → Accepted → In progress → Completed**, or **Pending → Rejected**.

## Run the app

**With Android Studio (easiest):** open the `android/` folder, wait for Gradle to finish, press ▶ Run.

**From the terminal** (Java 17 and the Android SDK installed):
```
cd android
gradle assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Demo accounts
Every password is `123456`.

| Role | Email |
|---|---|
| Customer | `ali@profix.pk`, `sara@profix.pk` |
| Technician | `usman@profix.pk` (Plumbing), `kashif@profix.pk` (AC), `asif@profix.pk` (Electrical) |

Six more technicians: `bilal@`, `hamza@`, `naveed@`, `imran@`, `waqas@`, `farhan@profix.pk`. Plus `zeeshan@profix.pk`, made through the app's Register screen during testing.

> **Backend:** Firebase project `profix-c2252`. Firebase Authentication keeps the logins, Cloud Firestore keeps the data, and screens update live. The demo accounts and bookings were made with `python3 tools/seed_firebase.py`; `python3 tools/test_rules.py` checks the security rules.

## How the code is organised

The rule is simple: **one screen = one Activity (Java) + one layout (XML)**, and their names match.
`LoginActivity.java` shows `activity_login.xml`. A list row such as `item_technician.xml` is filled by `TechnicianAdapter.java`.

### Java: `android/app/src/main/java/com/profix/app/`

| File | What it does |
|---|---|
| `SplashActivity.java` | First screen. Opens Login, or the right home screen for the logged-in user. Also has `openHome()` and `logout()` used by other screens |
| `Constants.java` | Fixed values in one place: collection names, roles, the 3 services, the 5 statuses |
| `Session.java` | Remembers the logged-in user's profile while the app is open |
| `FormHelper.java` | Removes a field's red error as soon as the user types again; "Please wait…" on buttons while saving |
| **`auth/`** | |
| `LoginActivity.java` | Email and password login |
| `RegisterActivity.java` | New account: choose customer or technician, then name, phone, email, password |
| **`customer/`** | |
| `CustomerHomeActivity.java` | Customer home: current booking banner, 3 services, My bookings |
| `TechnicianListActivity.java` | Technicians of one service, with sort and filter pills |
| `TechnicianProfileActivity.java` | One technician: rating, experience, rate, about, reviews, Request booking |
| `BookingFormActivity.java` | Booking request: problem, address, day and time |
| `MyBookingsActivity.java` | All of the customer's bookings |
| **`technician/`** | |
| `TechnicianHomeActivity.java` | Technician home: rating, jobs done, rate; requests in New, Active, Done |
| `EditProfileActivity.java` | Technician profile form (first time after register, and later from the menu) |
| **`booking/`** | |
| `BookingDetailActivity.java` | One booking for both roles: status steps, details, the other person, and the buttons for the next step (Accept, Reject, Start job, Mark as completed, Rate) |
| `StatusChip.java` | Colours a status label, e.g. green "Completed" |
| **`model/`** | Plain data classes, one per Firestore collection: `User`, `Technician`, `Booking`, `Review` |
| **`adapter/`** | Fill RecyclerView lists: `TechnicianAdapter`, `BookingAdapter` |

### Layouts: `android/app/src/main/res/layout/`

| Prefix | Meaning | Files |
|---|---|---|
| `activity_` | A whole screen | `activity_login`, `activity_register`, `activity_customer_home`, `activity_technician_list`, `activity_technician_profile`, `activity_booking_form`, `activity_my_bookings`, `activity_technician_home`, `activity_edit_profile`, `activity_booking_detail`, `activity_splash` |
| `item_` | One row or block used many times | `item_technician`, `item_booking`, `item_review`, `item_category`, `item_stat`, `item_status_step`, `item_detail_row` |
| `view_` | A shared piece of a screen | `view_bottom_button` (white bar with one big button), `view_empty_state` (icon and message when a list is empty), `view_loading` (spinner while data loads) |
| `dialog_` | Inside a pop-up | `dialog_rate` (stars and comment) |

### Other resources: `android/app/src/main/res/`

| Folder / file | What is in it |
|---|---|
| `values/strings.xml` | **Every text** the user sees |
| `values/colors.xml` | **Every colour** (one brand blue, greys, status colours) |
| `values/themes.xml` | The app theme and text styles (`Text.Title`, `Text.Body`, …), button, card and chip styles |
| `values/dimens.xml` | Spacing and sizes |
| `font/` | Plus Jakarta Sans |
| `drawable/` | Icons (Material Symbols Rounded, made with `tools/icon.py`) and shapes |
| `mipmap*/` | The app icon |

## Data (Cloud Firestore)

| Collection | One document per | Who can read it (`firestore.rules`) |
|---|---|---|
| `users/{uid}` | account: name, phone, email, role | only the owner |
| `technicians/{uid}` | technician profile: service, rate, experience, area, about, ratings | every logged-in user |
| `bookings/{id}` | booking: who, what, where, when, status | only its customer and technician |
| `reviews/{bookingId}` | review: stars, comment | every logged-in user |

## Documents

- `docs/PLAN.md`: scope and phases
- `docs/DECISIONS.md`: every decision with its date and reason
- `docs/design/DESIGN.md`: colours, type and components; `docs/design/screens/`: screenshots of every screen
- `docs/TEST_RESULTS.md`: what was tested and the result
