# ProFix: Build Plan (Android, Java)

Status (2026-11-18): Phases 0-5 built without Firebase (data in `TempDatabase.java`, DECISIONS 2026-11-18). Left: Firebase, security rules, test table, APK.
Type: a course assignment for Virtual Systems & Services, **not an FYP**. Keep it small, simple and finished.

Sources:
- `PROFIX - Peer-to-Peer Home Repair System.pdf` (the presentation): **this sets the scope**. Its "First Release (MVP)" slide is what we build.
- `ProFix_Proposal_University_of_Sahiwal.docx`: the business and feasibility write-up. Most of its extras (maps, payments, commission, CNIC checks, push notifications) are listed by the slides as **future enhancements**, so they are not built.

---

## 0. Ground rules (learned from AI Sahara, ScamShield and AI Tutor)

| # | What went wrong before | Rule for ProFix |
|---|---|---|
| 1 | Extras were added one by one and the project kept growing | Build only section 1. Any new idea goes to the "Not built" list and waits for the user's OK |
| 2 | The stack changed mid-way | Stack is fixed in section 2 before any code |
| 3 | A fake/demo backend was built first, then replaced | Real Firebase from day one. Demo data = real accounts made through the app |
| 4 | The UI was rejected twice | Design rules (section 5) + 3 screens approved first, then the rest |
| 5 | Hover/press/loading states were added late | Every button has pressed, disabled and loading states from the first screen |
| 6 | Uncommitted work piled up | `git init` on day one; commit after every working feature |

Code must be easy for a **beginner** to read (section 4). When "clever" and "simple" conflict, simple wins.

---

## 1. What we build (from the slides)

Two roles in **one app**: Customer and Technician. Three service categories: **Plumbing, AC Repair & Service, Electrical**. Area: Sahiwal.

| # | Module (slide 5 / 8) | What it means in the app |
|---|---|---|
| 1 | **User authentication** | Register and log in with email + password (Firebase Auth). At sign-up the user picks Customer or Technician. Log out. |
| 2 | **Technician profile** (slide 3) | Technician fills: service category, rate (per hour or per job), years of experience, area, short "about". Can edit it later. |
| 3 | **Discovery & comparison** | Customer picks a category, sees technicians with rating, rate and experience. Sort by rating, rate or experience; filter by minimum rating. Opens a profile with reviews. |
| 4 | **Direct booking request** | From a profile: problem description, address, preferred date and time. Sent straight to that technician. |
| 5 | **Status lifecycle** | `PENDING → ACCEPTED → IN_PROGRESS → COMPLETED`. Technician moves it forward; both sides see the change live (Firestore listener). |
| 6 | **Ratings & reviews** | After COMPLETED, the customer gives 1-5 stars and a short comment, once per booking. The technician's average updates. Needed because slide 6 says "compare rates, reviews & ratings". |

One small addition (ask, question 1): technician can **Reject** a pending request (status `REJECTED`), otherwise unwanted requests stay pending forever.

**Not built** (slides call them future, or not mentioned): live GPS/maps, online payments (JazzCash/Easypaisa), commission and fees, CNIC verification, push notifications (FCM), chat, admin panel, password reset, profile photos, Urdu interface, iOS, dark mode.

---

## 2. Stack

| Layer | Choice | Why |
|---|---|---|
| App | **Android, Java**, XML layouts | Assignment asks for a Java mobile app |
| UI kit | Material Components (Material 3), light theme only | Built into Android Studio; good-looking buttons, inputs, chips, cards with no extra work |
| Login | **Firebase Authentication** (email/password) | Named in the slides; no server to write |
| Database | **Cloud Firestore** | Named in the slides; live status updates with one listener |
| Lists | RecyclerView | Standard Android list |
| Build | Android Studio (latest stable), minSdk 24 | Runs on almost every phone in use |

No own backend, no Retrofit, no Kotlin, no Compose, no MVVM/ViewModel/LiveData, no Hilt/Dagger, no fragments. Activities talk to Firebase directly.

The slides name HTML/CSS/JS + Firebase Hosting; we change only the frontend to Android Java (the assignment's instruction). Firebase stays, so the "cloud / virtual services" part of the course is still covered. Tell the instructor (question 4).

---

## 3. Data (Firestore)

Three plain collections. Field names are simple camelCase; status values are UPPERCASE strings kept in one `Constants` class.

**`users/{uid}`**: private, only the owner can read it
`name`, `phone`, `email`, `role` (`"customer"` or `"technician"`)

**`technicians/{uid}`**: public profile, every logged-in user can read it
`name`, `phone`, `category` (`"Plumbing"`, `"AC Repair"`, `"Electrical"`), `rate` (number, PKR), `rateType` (`"per hour"` or `"per job"`), `experienceYears`, `area`, `about`, `ratingTotal`, `reviewCount`
Average rating = `ratingTotal / reviewCount`, computed in the app.

**`bookings/{autoId}`**
`customerId`, `customerName`, `customerPhone`, `technicianId`, `technicianName`, `category`, `problem`, `address`, `date`, `time`, `status`, `rated` (true/false), `createdAt`
Names and phones are copied in, so each side sees the other without reading private `users` docs.

**`reviews/{autoId}`**
`technicianId`, `bookingId`, `customerName`, `stars` (1-5), `comment`, `createdAt`

Lists are fetched with one `whereEqualTo` (e.g. `category`, `technicianId`, `customerId`) and **sorted/filtered in Java**. That avoids composite indexes and stays easy to follow (fine for a few hundred records).

**Security rules** (`firestore.rules`, short and commented): users read/write only their own `users` doc; technicians write only their own profile; a booking is readable only by its customer and technician; only the technician changes the status, only the customer sets `rated`; a review needs a COMPLETED booking of that customer.

---

## 4. Code structure (beginner-friendly)

```
profix/
  docs/                      PLAN.md, DECISIONS.md, design screenshots
  android/                   the Android Studio project
    app/src/main/
      java/com/profix/app/
        SplashActivity.java          decides where to go after launch
        auth/
          LoginActivity.java
          RegisterActivity.java
        customer/
          CustomerHomeActivity.java      3 categories + my bookings
          TechnicianListActivity.java    list, sort, filter
          TechnicianProfileActivity.java profile + reviews
          BookingFormActivity.java       send a request
          MyBookingsActivity.java
        technician/
          TechnicianHomeActivity.java    incoming requests
          EditProfileActivity.java
        booking/
          BookingDetailActivity.java     status steps + action buttons (both roles)
        model/
          User.java  Technician.java  Booking.java  Review.java
        adapter/
          TechnicianAdapter.java  BookingAdapter.java  ReviewAdapter.java
        Constants.java                   collection names, statuses, categories
      res/
        layout/      activity_login.xml, item_technician.xml, dialog_rate.xml ...
        values/      colors.xml, strings.xml, themes.xml, dimens.xml
        drawable/    icons (Material Symbols) and shapes
        font/        Plus Jakarta Sans
  firestore.rules
```

Coding rules:
- One screen = one Activity + one layout. Names match: `LoginActivity` ↔ `activity_login.xml`; list row `TechnicianAdapter` ↔ `item_technician.xml`.
- `findViewById` (no data binding). Firebase calls stay in the Activity with `addOnSuccessListener` / `addOnFailureListener`.
- Models are plain classes: public fields and an empty constructor (Firestore fills public fields by name). No getters, almost no logic.
- Every text the user sees lives in `strings.xml`; every colour in `colors.xml`.
- Comments: one short line above anything not obvious, in plain English.
- Every Firebase call shows a loading state and, on failure, a short readable message (Snackbar).
- Input checks before saving: required fields, valid email, password ≥ 6, phone 11 digits, rate > 0.

---

## 5. Design direction

Benchmark real home-service apps before drawing anything: **Urban Company, Thumbtack, TaskRabbit, Angi** (screenshots in `docs/design/references/`). They share: a clean white screen, one strong brand colour, big clear category tiles, technician rows with rating + price at a glance, a sticky main button at the bottom of a profile, and a clear status tracker.

- **Light only.** White surfaces on a very light grey background, 1 dp borders, almost no shadows.
- **One brand blue** taken from the slides (`#0284C7`-family sky blue, darkened if needed for 4.5:1 text contrast) for buttons, links and the active state. Green / amber / red only for status meaning.
- **Font:** Plus Jakarta Sans (the slides' font), bundled in `res/font`.
- **Icons:** Material Symbols Rounded (tap, snowflake, plug for the three categories, like the slides).
- **Shapes:** 12 dp buttons and inputs, 16 dp cards, full-round status chips. 52 dp main buttons, 48 dp minimum touch targets.
- **Status chip colours:** Pending amber, Accepted blue, In progress violet, Completed green, Rejected grey; always with the word, never colour alone.
- **States:** ripple on every tappable thing, disabled look, a spinner inside the button while saving, empty states with one line of help ("No requests yet"), error states with Retry.
- **Motion:** default Android screen transitions only; nothing looping.

Design rules go into `docs/design/DESIGN.md`; three screens are approved first: **Customer Home, Technician List, Booking Detail**.

---

## 6. Screens and flow

```
Splash ──(not logged in)──> Login <──> Register (pick role)
   │                                     └─ technician ─> Edit Profile (first time)
   ├─ customer ──> Customer Home ─> Technician List ─> Technician Profile ─> Booking Form
   │                    └─> My Bookings ─> Booking Detail (rate when completed)
   └─ technician ─> Technician Home (Pending | Active | Done chips) ─> Booking Detail
                         └─> Edit Profile
```

| Screen | Main contents |
|---|---|
| Splash | Logo; reads role and opens the right home |
| Login / Register | Email, password; register adds name, phone and a Customer / Technician toggle |
| Customer Home | Greeting, 3 large category tiles, "Current booking" strip if one is active, My bookings, log out in the top menu |
| Technician List | Category title, sort chips (Top rated · Lowest price · Most experience), "4★ & up" filter chip, rows: initials avatar, name, ★ rating (count), rate, experience, area |
| Technician Profile | Header with rating, experience and rate; About; reviews list; sticky "Request booking" button |
| Booking Form | Problem (multi-line), address, date picker, time picker, summary, Send request |
| My Bookings | List with status chips, newest first |
| Booking Detail | 4-step status tracker, job details, the other person's name and phone; buttons by role and status: technician Accept / Reject → Start job → Mark completed; customer Rate (after completed, once) |
| Technician Home | Name and rating header, filter chips, request list (live) |
| Edit Profile | Category, rate + per hour/per job, experience, area, about, Save |
| Rate dialog | 5-star RatingBar, comment, Submit |

---

## 7. Phases

Each phase ends with the app running on the emulator and a commit.

| Phase | Work | Done when |
|---|---|---|
| **0. Setup** | Install Android Studio (this Mac has none, and no Java); new project `ProFix` (Java, Empty Views Activity); Firebase project, Auth + Firestore enabled, `google-services.json`; `git init`; `docs/DECISIONS.md` | Empty app runs on emulator and connects to Firebase |
| **1. Design** | Reference screenshots, `DESIGN.md`, theme/colours/fonts/icons, the 3 approval screens built with static layouts | User approves the 3 screens |
| **2. Auth** | Splash, Login, Register with role, `users` doc, log out, route by role | Both roles can register, log in, reopen app logged in, log out |
| **3. Technician profile + discovery** | Edit Profile, Customer Home, Technician List (sort, filter), Technician Profile | Customer finds and compares real technicians made in step 2 |
| **4. Booking + status** | Booking Form, My Bookings, Technician Home, Booking Detail with live status and Reject | One request goes Pending → Completed with both phones/emulators updating live |
| **5. Ratings** | Rate dialog, reviews list, average on list and profile | Rating shows up on the technician's row right after submit; second rating on the same booking is blocked |
| **6. Finish** | `firestore.rules`, empty/error/loading states everywhere, test table (`docs/TEST_RESULTS.md`), 6-9 real demo accounts, signed APK, short README | Every row of the test table passes; APK installs on a real phone |

Fits inside the slides' 8-week timeline with time to spare.

---

## 8. Test checklist (filled in Phase 6)

Register both roles · wrong password message · technician without profile is sent to Edit Profile · list sorts and filters correctly · booking appears on the technician's phone without refresh · each status button appears only at the right step · customer cannot rate twice or before completion · another user cannot read someone else's booking (rules test in the Firebase Rules Playground) · no internet shows a message, not a crash · works on a small phone (360 dp) and a large one.

---

## 9. Open questions (recommendation first)

1. **Reject button for technicians?** Recommend yes: one button, otherwise unwanted requests stay pending forever.
2. **Payments, maps, notifications?** Recommend no: the slides list them as future enhancements.
3. **One app for both roles?** Recommend yes: role chosen at sign-up, much less code than two apps.
4. **Tell the instructor** that the frontend is Android Java instead of the HTML/CSS/JS in the slides (Firebase unchanged).
5. **Whose Google account** owns the Firebase project, and the submission date?
