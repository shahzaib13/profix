"""Check the Firestore security rules against the live ProFix project.

Usage (from the profix folder):  python3 tools/test_rules.py
Needs the demo accounts from seed_firebase.py. It only reads, or tries changes the rules must block,
so when the rules work nothing is changed. If the rules are not published yet it stops before any write.
Every line should say PASS.
"""
import json
import urllib.error
import urllib.request
from pathlib import Path

CONFIG = json.loads((Path(__file__).parent.parent / "android/app/google-services.json").read_text())
KEY = CONFIG["client"][0]["api_key"][0]["current_key"]
DOCS = f"projects/{CONFIG['project_info']['project_id']}/databases/(default)/documents"
BASE = "https://firestore.googleapis.com/v1/" + DOCS


def request(method, url, body=None, token=None):
    """Returns the HTTP status code and the JSON answer."""
    req = urllib.request.Request(url, json.dumps(body).encode() if body else None, method=method,
                                 headers={"Content-Type": "application/json"})
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req) as r:
            return r.status, json.loads(r.read() or b"{}")
    except urllib.error.HTTPError as e:
        return e.code, {}


def login(email):
    _, r = request("POST", f"https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key={KEY}",
                   {"email": email, "password": "123456", "returnSecureToken": True})
    return r["localId"], r["idToken"]


def bookings_of(field, uid, token):
    _, rows = request("POST", BASE + ":runQuery", {"structuredQuery": {"from": [{"collectionId": "bookings"}], "where": {
        "fieldFilter": {"field": {"fieldPath": field}, "op": "EQUAL", "value": {"stringValue": uid}}}}}, token)
    return [r["document"] for r in rows if "document" in r]


ali_id, ali = login("ali@profix.pk")
sara_id, sara = login("sara@profix.pk")
kashif_id, kashif = login("kashif@profix.pk")
ali_bookings = bookings_of("customerId", ali_id, ali)
open_booking = next(b for b in ali_bookings if b["fields"]["status"]["stringValue"] == "ACCEPTED")["name"].split("/")[-1]
rated_booking = next(b for b in ali_bookings if b["fields"]["rated"]["booleanValue"])["name"].split("/")[-1]

results = []


def check(name, should_allow, status):
    allowed = status == 200
    results.append(allowed == should_allow)
    print(f"{'PASS' if allowed == should_allow else 'FAIL'}  {'allowed' if allowed else 'blocked'}  {name}")


print("Allowed (the app needs these):")
check("Ali reads the technicians", True, request("GET", BASE + "/technicians?pageSize=3", token=ali)[0])
check("Ali reads his own account", True, request("GET", f"{BASE}/users/{ali_id}", token=ali)[0])
check("Ali reads his own booking", True, request("GET", f"{BASE}/bookings/{open_booking}", token=ali)[0])
check("Kashif reads a booking sent to him", True, request("GET", f"{BASE}/bookings/{open_booking}", token=kashif)[0])
check("Ali lists his bookings (query)", True, request("POST", BASE + ":runQuery", {"structuredQuery": {
    "from": [{"collectionId": "bookings"}], "where": {"fieldFilter": {"field": {"fieldPath": "customerId"},
                                                                      "op": "EQUAL", "value": {"stringValue": ali_id}}}}}, ali)[0])

print("Blocked (the rules must stop these):")
open_to_all = request("GET", BASE + "/technicians?pageSize=3")[0] == 200
check("Someone not logged in reads the technicians", False, 200 if open_to_all else 403)
if open_to_all:
    # Safety: without rules the "blocked" writes below would really change the data
    raise SystemExit("\nThe rules are not published yet (the database is open to everyone), so the write tests are skipped.\n"
                     "Publish firestore.rules in the Firebase console, then run this again.")
check("Sara reads Ali's account (phone, email)", False, request("GET", f"{BASE}/users/{ali_id}", token=sara)[0])
check("Sara reads Ali's booking", False, request("GET", f"{BASE}/bookings/{open_booking}", token=sara)[0])
check("Sara lists all bookings", False, request("GET", BASE + "/bookings?pageSize=3", token=sara)[0])
check("Ali changes the status of his booking himself", False, request(
    "PATCH", f"{BASE}/bookings/{open_booking}?updateMask.fieldPaths=status",
    {"fields": {"status": {"stringValue": "COMPLETED"}}}, ali)[0])
check("Kashif jumps from Accepted straight to Completed", False, request(
    "PATCH", f"{BASE}/bookings/{open_booking}?updateMask.fieldPaths=status",
    {"fields": {"status": {"stringValue": "COMPLETED"}}}, kashif)[0])
check("Kashif gives himself a better rating", False, request(
    "PATCH", f"{BASE}/technicians/{kashif_id}?updateMask.fieldPaths=ratingTotal",
    {"fields": {"ratingTotal": {"integerValue": "999"}}}, kashif)[0])
check("Ali creates a booking that is already Accepted", False, request(
    "PATCH", f"{BASE}/bookings/rulestest?updateMask.fieldPaths=customerId&updateMask.fieldPaths=status&updateMask.fieldPaths=rated",
    {"fields": {"customerId": {"stringValue": ali_id}, "status": {"stringValue": "ACCEPTED"},
                "rated": {"booleanValue": False}}}, ali)[0])
check("Ali creates a booking in Sara's name", False, request(
    "PATCH", f"{BASE}/bookings/rulestest2?updateMask.fieldPaths=customerId&updateMask.fieldPaths=status&updateMask.fieldPaths=rated",
    {"fields": {"customerId": {"stringValue": sara_id}, "status": {"stringValue": "PENDING"},
                "rated": {"booleanValue": False}}}, ali)[0])
check("Ali rates the same job a second time", False, request(
    "PATCH", f"{BASE}/reviews/{rated_booking}?updateMask.fieldPaths=stars",
    {"fields": {"stars": {"integerValue": "1"}}}, ali)[0])
check("Sara changes Kashif's profile", False, request(
    "PATCH", f"{BASE}/technicians/{kashif_id}?updateMask.fieldPaths=rate",
    {"fields": {"rate": {"integerValue": "1"}}}, sara)[0])

print(f"\n{sum(results)} of {len(results)} PASS")
