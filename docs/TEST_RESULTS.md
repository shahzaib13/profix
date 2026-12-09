# Test Results

Tested on the Android emulator (Pixel 7, Android 16 / API 36), app version 1.0, data in `TempDatabase.java` (before Firebase).
Every test was run by tapping through the real app; the screenshot named in the last column is in `design/screens/`.

## Results (2026-11-18 and 2026-11-19)

| # | Test | Steps | Expected | Result | Screenshot |
|---|---|---|---|---|---|
| 1 | Login, empty form | Press Log in with nothing typed | Email field shows an error | Pass | `02_login_errors` |
| 2 | Login, wrong password | `ali@profix.pk` + `wrong1` | "Email or password is wrong" | Pass | `03_login_wrong_password` |
| 3 | Login, correct | `ali@profix.pk` + `123456` | Customer Home opens | Pass | `20_customer_home` |
| 4 | Register, empty form | Press Create account | Error under all 4 fields | Pass | `05_register_errors` |
| 5 | Register as technician | Fill the form, choose "I am a technician" | Profile setup opens, with no back arrow | Pass | `07_setup_profile_empty` |
| 6 | Profile setup, empty | Press Save profile | Errors for service, rate, experience, area | Pass | `08_setup_profile_errors` |
| 7 | Profile setup, filled | Electrical, Rs 600, 5 years, Ghalla Mandi | Technician Home with 0 requests and "New" rating | Pass | `10_technician_home_new_account` |
| 8 | Log out | Avatar → Log out, then press Back | Login screen; Back does not return to the app | Pass | `11_technician_menu` |
| 9 | Technician home | Log in as `kashif@profix.pk` | Rating 5.0, 2 jobs done, Rs 1,500; New (1), Active (1), Done (2) | Pass | `12_technician_home`, `13_technician_done` |
| 10 | Accept | Open Sara's pending request → Accept | Status Accepted, button becomes Start job | Pass | `14_tech_booking_pending`, `15_tech_booking_accepted` |
| 11 | Start job | Press Start job | Status In progress, button becomes Mark as completed | Pass | `16_tech_booking_in_progress` |
| 12 | Complete | Mark as completed → confirm | Asks first, then Completed with all 4 steps ticked | Pass | `17_tech_complete_confirm`, `18_tech_booking_completed` |
| 13 | Reject | Pending request → Reject → confirm | Asks first; both sides then see "Rejected" and a message | Pass | `39_reject_confirm`, `40_tech_rejected`, `44_customer_rejected` |
| 14 | Sort | Top rated / Lowest price / Experience | 4.9→4.8→4.5→3.6 · Rs 500→600→700 · 12→8→6→3 years | Pass | `21_technician_list_plumbing` |
| 15 | 4★ filter | Turn on "4★ & up" | Technicians under 4.0 and "New" ones disappear; the count updates | Pass | (checked through the screen text) |
| 16 | Technician profile | Open Usman Khan | Rating 4.7 (3 reviews), 6 yrs, Rs 800, about, reviews newest first | Pass | `22_technician_profile`, `23_technician_profile_reviews` |
| 17 | Booking form, empty | Press Send request | Errors for problem, address, and day/time | Pass | `25_booking_form_errors` |
| 18 | Errors clear | Choose a day and a time after the error | The red day/time message goes away | Pass (after fix) | `25b_booking_form_label_reset` |
| 19 | Send booking | Fill the form, choose Tomorrow 11:00 AM | Booking opens as Pending; Home banner and My bookings show it | Pass | `26_booking_form_filled`, `27_booking_sent_pending`, `29_my_bookings` |
| 20 | Request reaches technician | Log in as `usman@profix.pk` | New (1) shows Ali's request | Pass | `30_usman_home_new_request` |
| 21 | Rate, no stars | Rate this job → Submit with no stars | Dialog stays open with "Tap the stars" | Pass | `34_rate_dialog_error` |
| 22 | Rate | 5 stars + comment → Submit | Rate button disappears; Usman goes from 4.7 (3) to 4.8 (4); the review is first in his list | Pass | `36_customer_rated`, `37_list_after_rating`, `38_profile_new_review` |
| 23 | Rate only once | Open the rated booking again | No Rate button | Pass | `36_customer_rated` |
| 24 | Call | Tap the phone number on a booking | The phone's dialer opens with the number | Pass | (checked with the running screen's name) |
| 25 | Edit profile | Technician → avatar → Edit profile | Form opens filled with the saved profile | Pass | `41_edit_profile` |
| 26 | No active booking | Log in as Sara after her request was rejected | Home has no booking banner | Pass | `42_sara_home_no_active` |
| 27 | Small phone (360 dp wide) | Home, list, booking form, booking | No cut text, no sideways scroll, buttons reachable | Pass | `small_*` |
| 28 | App icon | Home screen of the phone | Blue ProFix icon with white tools | Pass | (seen on the emulator home screen) |
| 29 | Turn the phone sideways | Booking form and technician profile, turn and turn back | No crash; the form scrolls; screens stay open | Pass (the chosen day pill is cleared after turning) | (crash log empty) |

## On Firebase (2026-11-27)

Same app, now on Firebase project `profix-c2252` (Authentication + Firestore). Screenshots start with `fb_`.

| # | Test | Expected | Result | Screenshot |
|---|---|---|---|---|
| F1 | Wrong password | Firebase refuses; "Email or password is wrong" | Pass | `fb_01_wrong_password` |
| F2 | Login as Ali | Home with his accepted booking from Firestore | Pass | `fb_03_customer_home` |
| F3 | Stay logged in | Closing and opening the app goes straight to the home screen | Pass | `fb_20_after_restart` |
| F4 | Technician list and profile from Firestore | 3 AC technicians; Kashif 5.0 (2 reviews) with reviews | Pass | `fb_04_ac_list`, `fb_05_kashif_profile` |
| F5 | Send booking | Saved in Firestore, opens as Pending | Pass | `fb_06_booking_sent` |
| F6 | **Live update** | Kashif accepts from outside the app; Ali's open screen changes to Accepted by itself in about 3 s | Pass | `fb_06_booking_sent` → `fb_07_live_update` |
| F7 | Technician home | Kashif: New, Active, Done from Firestore | Pass | `fb_09_kashif_active` |
| F8 | Start job → Mark as completed | Status saved in Firestore | Pass | `fb_10_completed` |
| F9 | Rate | Review saved; Kashif goes from 5.0 (2) to 5.0 (3) | Pass | `fb_13_rating`, `fb_15_list_new_rating` |
| F10 | Register a technician | Account in Firebase Authentication, `users` and `technicians` documents saved | Pass | `fb_17_new_tech_home` |
| F11 | Reject | Status Rejected; counts move from New to Done | Pass | `fb_22_reject_confirm`, `fb_23_rejected`, `fb_24_done_list` |
| F12 | Security rules (`tools/test_rules.py`) | 16 of 16 PASS | **Waiting**: the rules are not published yet; the 5 "allowed" checks pass | — |

Found on Firebase and fixed: the booking screen showed empty buttons before the booking loaded (now a spinner); the technician's tab pills had no names before loading; the splash screen gave no sign of work while Firebase starts (now a spinner).

## Bugs found during testing (all fixed)

| Bug | Fix |
|---|---|
| Old red errors stayed after the user fixed the field | Errors clear as soon as the user types (`Helper.clearErrorWhenTyping`) or picks a chip |
| "Choose your service" and "Choose a date and a time" stayed red after choosing | Cleared when a chip is chosen |
| Empty stars in the rating dialog were almost invisible | Darker grey for empty stars (`star_empty`) |
| "Tap the stars" stayed after choosing stars | Hidden when the rating changes |
| "1 yrs experience" | Plural strings: "1 yr", "2 yrs" |
| Phone number was only half a link (Android could not read the Pakistani format) | The number opens the dialer from code |
| Home content slid under the status bar while scrolling | Content kept below the status bar |
| The "4★" pill was off screen | Shorter labels and padding |
| Form fields were too close together | 12 dp between fields |
| Dialog titles used the system font | Dialog title style set to the app font |

## Not tested yet

- `firestore.rules`: written, waiting to be published in the Firebase console (then `python3 tools/test_rules.py`).
- Two real phones at the same time (live updates were checked with the emulator and Firebase's web API).
- A real Android phone (the user asked to test on the emulator only).
- No internet.
