"""
Renames old achievements to "Name (Classic)" and sets them to HIDDEN.
Renames old leaderboards to "Name (Classic)".
After running, go to Play Console -> Play Games Services -> Publishing to publish changes.
"""
from google.oauth2 import service_account
from google.auth.transport.requests import AuthorizedSession
import sys

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
SCOPES   = ["https://www.googleapis.com/auth/androidpublisher"]
BASE     = "https://www.googleapis.com/games/v1configuration"

creds   = service_account.Credentials.from_service_account_file(KEY_FILE, scopes=SCOPES)
session = AuthorizedSession(creds)

# Old IDs from previous clone run
OLD_ACHIEVEMENT_IDS = [
    "CgkInKCk8qsOEAIQKA",  # Winner
    "CgkInKCk8qsOEAIQKQ",  # Three Blitz
    "CgkInKCk8qsOEAIQKg",  # Five Blitz
    "CgkInKCk8qsOEAIQKw",  # Seven Blitz
    "CgkInKCk8qsOEAIQNQ",  # Nine Blitz
    "CgkInKCk8qsOEAIQLA",  # Hot Streak
    "CgkInKCk8qsOEAIQLQ",  # Fiery Streak
    "CgkInKCk8qsOEAIQLg",  # Frenzy
    "CgkInKCk8qsOEAIQMA",  # In The Know
    "CgkInKCk8qsOEAIQMQ",  # Trending
    "CgkInKCk8qsOEAIQNg",  # Striking Gold
    "CgkInKCk8qsOEAIQMg",  # League of the Extraordinary
    "CgkInKCk8qsOEAIQNw",  # Top of the World
    "CgkInKCk8qsOEAIQLw",  # Master Blaster
]

OLD_LEADERBOARD_IDS = [
    "CgkInKCk8qsOEAIQIQ",  # Rating vs Computer
    "CgkInKCk8qsOEAIQMw",  # Online Rating
    "CgkInKCk8qsOEAIQNA",  # Coins Earned
]

def get(url):
    r = session.get(url)
    if not r.ok:
        print(f"ERROR GET {url}: {r.status_code} {r.text}")
        sys.exit(1)
    return r.json()

def put(url, body):
    r = session.put(url, json=body)
    if not r.ok:
        print(f"ERROR PUT {url}: {r.status_code} {r.text}")
        sys.exit(1)
    return r.json()

def append_classic(name_bundle):
    for t in name_bundle.get("translations", []):
        if not t["value"].endswith(" (Classic)"):
            t["value"] += " (Classic)"
    return name_bundle

# ── Achievements ──────────────────────────────────────────────────────────────
print("Updating old achievements...")
for ach_id in OLD_ACHIEVEMENT_IDS:
    a = get(f"{BASE}/achievements/{ach_id}")

    draft = a.get("draft", {})
    name_bundle = append_classic(draft.get("name", {"translations": []}))

    body = {
        "kind":            "gamesConfiguration#achievementConfiguration",
        "id":              ach_id,
        "token":           a.get("token", ""),
        "achievementType": a.get("achievementType", "STANDARD"),
        "initialState":    "HIDDEN",
        "draft": {
            "kind":        "gamesConfiguration#achievementConfigurationDetail",
            "name":        name_bundle,
            "pointValue":  draft.get("pointValue", 5),
            "sortRank":    draft.get("sortRank", 0),
        }
    }
    if "description" in draft:
        body["draft"]["description"] = draft["description"]
    if a.get("stepsToUnlock"):
        body["stepsToUnlock"] = a["stepsToUnlock"]

    result = put(f"{BASE}/achievements/{ach_id}", body)
    new_name = (result.get("draft", {}).get("name", {}).get("translations") or [{}])[0].get("value", ach_id)
    print(f"  {ach_id}  ->  '{new_name}'  [HIDDEN]")

# ── Leaderboards ──────────────────────────────────────────────────────────────
print("\nUpdating old leaderboards...")
for lb_id in OLD_LEADERBOARD_IDS:
    lb = get(f"{BASE}/leaderboards/{lb_id}")

    draft = lb.get("draft", {})
    name_bundle = append_classic(draft.get("name", {"translations": []}))

    body = {
        "kind":       "gamesConfiguration#leaderboardConfiguration",
        "id":         lb_id,
        "token":      lb.get("token", ""),
        "scoreOrder": lb.get("scoreOrder", "LARGER_IS_BETTER"),
        "draft": {
            "kind":        "gamesConfiguration#leaderboardConfigurationDetail",
            "name":        name_bundle,
            "sortRank":    draft.get("sortRank", 0),
        }
    }
    if lb.get("scoreMin") is not None: body["scoreMin"] = lb["scoreMin"]
    if lb.get("scoreMax") is not None: body["scoreMax"] = lb["scoreMax"]
    if "scoreFormat" in draft:         body["draft"]["scoreFormat"] = draft["scoreFormat"]

    result = put(f"{BASE}/leaderboards/{lb_id}", body)
    new_name = (result.get("draft", {}).get("name", {}).get("translations") or [{}])[0].get("value", lb_id)
    print(f"  {lb_id}  ->  '{new_name}'")

print("\nDone! Now go to Play Console -> Play Games Services -> Publishing")
print("and publish the changes to make them live.")
