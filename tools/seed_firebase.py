"""Put demo accounts and demo bookings into the ProFix Firebase project.

Usage (from the profix folder):  python3 tools/seed_firebase.py

It does what the app does, through Firebase's web API, logged in as each demo user:
  1. creates the accounts (Firebase Authentication) and their users/{uid} profiles,
  2. creates the technicians' profiles,
  3. for each demo review: the customer books, the technician accepts, starts and completes,
     then the customer rates (review + technician rating + booking marked rated, in one commit),
  4. adds two open bookings for Kashif (one accepted, one pending).
Because every step is made by the right user, it also checks the security rules once they are published.

All demo passwords are 123456. Run it only once: if ali@profix.pk already exists it stops.
"""
import json
import sys
import time
import urllib.error
import urllib.request
from datetime import datetime, timedelta
from pathlib import Path

CONFIG = json.loads((Path(__file__).parent.parent / "android/app/google-services.json").read_text())
API_KEY = CONFIG["client"][0]["api_key"][0]["current_key"]
PROJECT = CONFIG["project_info"]["project_id"]
DOCS = f"projects/{PROJECT}/databases/(default)/documents"
FIRESTORE = f"https://firestore.googleapis.com/v1/{DOCS}"
PASSWORD = "123456"
NOW_MS = int(time.time() * 1000)
HOUR_MS = 60 * 60 * 1000
DAY_MS = 24 * HOUR_MS


def call(method, url, body=None, token=None):
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method, headers={"Content-Type": "application/json"})
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req) as r:
            return json.loads(r.read() or b"{}")
    except urllib.error.HTTPError as e:
        raise RuntimeError(f"{method} {url.split('?')[0]} -> {e.code}: {e.read().decode()[:300]}")


def value(v):
    """Python value -> Firestore REST value"""
    if isinstance(v, bool):
        return {"booleanValue": v}
    if isinstance(v, int):
        return {"integerValue": str(v)}
    if isinstance(v, float):
        return {"doubleValue": v}
    return {"stringValue": v}


def fields(d):
    return {k: value(v) for k, v in d.items()}


def sign_up(email):
    """Returns (uid, idToken). Stops if the account already exists."""
    url = f"https://identitytoolkit.googleapis.com/v1/accounts:signUp?key={API_KEY}"
    try:
        r = call("POST", url, {"email": email, "password": PASSWORD, "returnSecureToken": True})
    except RuntimeError as e:
        if "EMAIL_EXISTS" in str(e):
            sys.exit(f"{email} already exists: the demo data is already there. Nothing done.")
        if "OPERATION_NOT_ALLOWED" in str(e) or "CONFIGURATION_NOT_FOUND" in str(e):
            sys.exit("Turn on Authentication -> Sign-in method -> Email/Password in the Firebase console first.")
        raise
    return r["localId"], r["idToken"]


def set_doc(token, path, data):
    call("PATCH", f"{FIRESTORE}/{path}", {"fields": fields(data)}, token)


def update_doc(token, path, data):
    mask = "&".join("updateMask.fieldPaths=" + k for k in data)
    call("PATCH", f"{FIRESTORE}/{path}?{mask}", {"fields": fields(data)}, token)


def new_id():
    import uuid
    return uuid.uuid4().hex[:20]


def day_text(ms):
    return datetime.fromtimestamp(ms / 1000).strftime("%a, %-d %b")  # e.g. "Thu, 20 Nov"


# ---------- Accounts ----------
users = {}  # email -> dict(uid, token, name, phone, role)


def make_user(name, phone, email, role):
    uid, token = sign_up(email)
    set_doc(token, f"users/{uid}", {"id": uid, "name": name, "phone": phone, "email": email, "role": role})
    users[email] = {"uid": uid, "token": token, "name": name, "phone": phone, "role": role}
    print("account:", email)
    return users[email]


def make_technician(name, phone, email, category, rate, rate_type, years, area, about):
    u = make_user(name, phone, email, "technician")
    set_doc(u["token"], f"technicians/{u['uid']}", {
        "id": u["uid"], "name": name, "phone": phone, "category": category, "rate": rate, "rateType": rate_type,
        "experienceYears": years, "area": area, "about": about, "ratingTotal": 0, "reviewCount": 0,
    })
    u["category"] = category
    return u


def book(customer, tech, problem, address, when_ms, time_text, ago_ms):
    """The customer creates a PENDING booking, like BookingFormActivity does."""
    bid = new_id()
    set_doc(customer["token"], f"bookings/{bid}", {
        "id": bid, "customerId": customer["uid"], "customerName": customer["name"], "customerPhone": customer["phone"],
        "technicianId": tech["uid"], "technicianName": tech["name"], "technicianPhone": tech["phone"],
        "category": tech["category"], "problem": problem, "address": address,
        "date": day_text(when_ms), "time": time_text, "status": "PENDING", "rated": False,
        "createdAt": NOW_MS - ago_ms,
    })
    return bid


def move(tech, bid, *statuses):
    """The technician presses Accept / Start job / Mark as completed."""
    for s in statuses:
        update_doc(tech["token"], f"bookings/{bid}", {"status": s})


def rate(customer, tech, bid, stars, comment, created_ms):
    """The customer rates: same three writes as BookingDetailActivity's batch."""
    call("POST", f"{FIRESTORE}:commit", {"writes": [
        {"update": {"name": f"{DOCS}/reviews/{bid}", "fields": fields({
            "id": bid, "technicianId": tech["uid"], "bookingId": bid, "customerName": customer["name"],
            "stars": stars, "comment": comment, "createdAt": created_ms})}},
        {"transform": {"document": f"{DOCS}/technicians/{tech['uid']}", "fieldTransforms": [
            {"fieldPath": "ratingTotal", "increment": {"integerValue": str(stars)}},
            {"fieldPath": "reviewCount", "increment": {"integerValue": "1"}}]}},
        {"update": {"name": f"{DOCS}/bookings/{bid}", "fields": fields({"rated": True})},
         "updateMask": {"fieldPaths": ["rated"]}},
    ]}, customer["token"])


PROBLEMS = {
    "Plumbing": "Kitchen tap is leaking and the drain is slow.",
    "AC Repair": "AC is not cooling properly and needs a service.",
    "Electrical": "Breaker keeps tripping when the iron is switched on.",
}


def finished_job(tech, customer, stars, comment, days_ago):
    ago = days_ago * DAY_MS
    bid = book(customer, tech, PROBLEMS[tech["category"]], "House 22, Street 5, Farid Town, Sahiwal",
               NOW_MS - ago, "11:00 AM", ago)
    move(tech, bid, "ACCEPTED", "IN_PROGRESS", "COMPLETED")
    rate(customer, tech, bid, stars, comment, NOW_MS - ago + HOUR_MS)
    print(f"  finished job: {customer['name']} -> {tech['name']} ({stars} stars)")


# ---------- Demo data (same as the old TempDatabase) ----------
ali = make_user("Ali Raza", "03001234567", "ali@profix.pk", "customer")
sara = make_user("Sara Ahmed", "03214567890", "sara@profix.pk", "customer")

usman = make_technician("Usman Khan", "03127654321", "usman@profix.pk", "Plumbing", 800, "per visit", 6, "Farid Town",
                        "Fixes leaks, blocked drains and geysers. Brings his own tools and gives a price before starting.")
bilal = make_technician("Bilal Ahmed", "03331122334", "bilal@profix.pk", "Plumbing", 600, "per visit", 3, "Jahaz Ground",
                        "Quick and careful. Available in the evening and on Sundays.")
make_technician("Hamza Iqbal", "03451239876", "hamza@profix.pk", "Plumbing", 500, "per hour", 1, "Fateh Sher Colony",
                "New on ProFix. Fair rates and neat work.")
kashif = make_technician("Kashif Mehmood", "03019988776", "kashif@profix.pk", "AC Repair", 1500, "per visit", 12, "Model Town",
                         "Split and inverter AC service, gas refill and installation. Twelve years with homes and shops in Sahiwal.")
naveed = make_technician("Naveed Akhtar", "03124455667", "naveed@profix.pk", "AC Repair", 1200, "per visit", 8, "Civil Lines",
                         "AC cleaning and cooling problems. Explains the fault before fixing it.")
make_technician("Imran Shah", "03067788990", "imran@profix.pk", "AC Repair", 900, "per visit", 4, "Ghalla Mandi",
                "Seasonal servicing and deep cleaning at a fair price.")
asif = make_technician("Asif Ali", "03215566778", "asif@profix.pk", "Electrical", 700, "per visit", 9, "Farid Town",
                       "Wiring, breakers, UPS installation and short-circuit repair.")
waqas = make_technician("Waqas Javed", "03336677889", "waqas@profix.pk", "Electrical", 400, "per hour", 2, "Jahaz Ground",
                        "Fans, lights, switches and sockets. Same-day visits.")
make_technician("Farhan Saeed", "03458899001", "farhan@profix.pk", "Electrical", 1000, "per visit", 15, "Model Town",
                "House re-wiring and full electrical checks for older homes.")

print("finished jobs with reviews:")
finished_job(usman, ali, 5, "Fixed the kitchen leak in half an hour. Very neat work.", 20)
finished_job(usman, sara, 5, "Came on time and the price was what he said.", 12)
finished_job(usman, sara, 4, "Good work, but came a bit late.", 5)
finished_job(kashif, ali, 5, "AC is cooling like new after the service.", 30)
finished_job(kashif, sara, 5, "Very experienced. Found the gas leak quickly.", 9)
finished_job(asif, ali, 4, "Changed the breaker and checked all the wiring.", 15)
finished_job(asif, sara, 5, "Polite and careful. Installed our UPS properly.", 3)
finished_job(bilal, ali, 4, "Cleared the blocked drain. Fair price.", 8)
finished_job(naveed, sara, 3, "Work was fine but took longer than expected.", 6)
finished_job(waqas, ali, 5, "Great service, will call again.", 2)

print("open bookings:")
b1 = book(ali, kashif, "Split AC in the bedroom is not cooling and makes a loud noise when it starts.",
          "House 14, Street 3, Farid Town, Sahiwal", NOW_MS + DAY_MS, "10:00 AM", 3 * HOUR_MS)
move(kashif, b1, "ACCEPTED")
print("  Ali -> Kashif (accepted)")
book(sara, kashif, "Need a full service of two split ACs before guests arrive.",
     "House 7, Block B, Model Town, Sahiwal", NOW_MS + 2 * DAY_MS, "3:00 PM", HOUR_MS)
print("  Sara -> Kashif (pending)")
print("done")
