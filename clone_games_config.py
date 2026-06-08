"""
Reads existing achievements + leaderboards from Play Games Services Publishing API,
clones them with fresh IDs, then patches games-ids.xml with the new IDs.
"""
import json, sys, re
from google.oauth2 import service_account
from google.auth.transport.requests import AuthorizedSession

APP_ID   = "492818731036"
KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
XML_FILE = r"NegativeChessFree\src\main\res\values\games-ids.xml"
BASE     = "https://www.googleapis.com/games/v1configuration"
SCOPES   = ["https://www.googleapis.com/auth/androidpublisher"]

creds   = service_account.Credentials.from_service_account_file(KEY_FILE, scopes=SCOPES)
session = AuthorizedSession(creds)

def get_all(url):
    items, page_token = [], None
    while True:
        params = {"pageToken": page_token} if page_token else {}
        r = session.get(url, params=params)
        if not r.ok:
            print(f"ERROR {r.status_code}: {r.text}")
            sys.exit(1)
        data = r.json()
        items.extend(data.get("items", []))
        page_token = data.get("nextPageToken")
        if not page_token:
            break
    return items

def post(url, body):
    r = session.post(url, json=body)
    if not r.ok:
        print(f"ERROR {r.status_code}: {r.text}")
        sys.exit(1)
    return r.json()

# ── Achievements ──────────────────────────────────────────────────────────────
print("Reading achievements...")
achievements = get_all(f"{BASE}/applications/{APP_ID}/achievements")
print(f"  Found {len(achievements)} achievements")

ach_id_map = {}
for a in achievements:
    old_id = a["id"]
    body = {
        "achievementType": a.get("achievementType", "STANDARD"),
        "initialState":    a.get("initialState", "HIDDEN"),
    }
    if a.get("stepsToUnlock"):
        body["stepsToUnlock"] = a["stepsToUnlock"]
    if "draft" in a:
        d = a["draft"]
        body["draft"] = {}
        if "name"        in d: body["draft"]["name"]        = d["name"]
        if "description" in d: body["draft"]["description"] = d["description"]
        if "pointValue"  in d: body["draft"]["pointValue"]  = d["pointValue"]
        if "sortRank"    in d: body["draft"]["sortRank"]     = d["sortRank"]

    new_a = post(f"{BASE}/applications/{APP_ID}/achievements", body)
    new_id = new_a["id"]
    ach_id_map[old_id] = new_id
    name = (a.get("draft", {}).get("name", {}).get("translations") or [{}])[0].get("value", old_id)
    print(f"  [{name}]  {old_id}  ->  {new_id}")

# ── Leaderboards ──────────────────────────────────────────────────────────────
print("\nReading leaderboards...")
leaderboards = get_all(f"{BASE}/applications/{APP_ID}/leaderboards")
print(f"  Found {len(leaderboards)} leaderboards")

lb_id_map = {}
for lb in leaderboards:
    old_id = lb["id"]
    body = {
        "scoreOrder": lb.get("scoreOrder", "LARGER_IS_BETTER"),
    }
    if lb.get("scoreMin") is not None: body["scoreMin"] = lb["scoreMin"]
    if lb.get("scoreMax") is not None: body["scoreMax"] = lb["scoreMax"]
    if "draft" in lb:
        d = lb["draft"]
        body["draft"] = {}
        if "name"        in d: body["draft"]["name"]        = d["name"]
        if "sortRank"    in d: body["draft"]["sortRank"]     = d["sortRank"]
        if "scoreFormat" in d: body["draft"]["scoreFormat"]  = d["scoreFormat"]

    new_lb = post(f"{BASE}/applications/{APP_ID}/leaderboards", body)
    new_id = new_lb["id"]
    lb_id_map[old_id] = new_id
    name = (lb.get("draft", {}).get("name", {}).get("translations") or [{}])[0].get("value", old_id)
    print(f"  [{name}]  {old_id}  ->  {new_id}")

# ── Patch games-ids.xml ───────────────────────────────────────────────────────
print(f"\nPatching {XML_FILE}...")
with open(XML_FILE, "r", encoding="utf-8") as f:
    xml = f.read()

all_maps = {**ach_id_map, **lb_id_map}
for old_id, new_id in all_maps.items():
    xml = xml.replace(old_id, new_id)

with open(XML_FILE, "w", encoding="utf-8") as f:
    f.write(xml)

print("\nDone! New IDs written to games-ids.xml")
print("\nFull mapping:")
for old, new in all_maps.items():
    print(f"  {old}  ->  {new}")
