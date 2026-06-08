"""
1. Deletes the 14 new (draft) achievements and 3 new (draft) leaderboards
2. Reverts games-ids.xml back to the original (old) IDs
"""
import sys
from google.oauth2 import service_account
from googleapiclient.discovery import build

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
XML_FILE = r"NegativeChessFree\src\main\res\values\games-ids.xml"
SCOPES   = ["https://www.googleapis.com/auth/androidpublisher"]

creds = service_account.Credentials.from_service_account_file(KEY_FILE, scopes=SCOPES)
svc   = build("gamesConfiguration", "v1configuration", credentials=creds)

# new_id -> old_id  (reverse of clone mapping)
ACH_REVERT = {
    "CgkInKCk8qsOEAIQOg": "CgkInKCk8qsOEAIQKA",
    "CgkInKCk8qsOEAIQOw": "CgkInKCk8qsOEAIQKQ",
    "CgkInKCk8qsOEAIQPA": "CgkInKCk8qsOEAIQKg",
    "CgkInKCk8qsOEAIQPQ": "CgkInKCk8qsOEAIQKw",
    "CgkInKCk8qsOEAIQPg": "CgkInKCk8qsOEAIQNQ",
    "CgkInKCk8qsOEAIQPw": "CgkInKCk8qsOEAIQLA",
    "CgkInKCk8qsOEAIQQA": "CgkInKCk8qsOEAIQLQ",
    "CgkInKCk8qsOEAIQQQ": "CgkInKCk8qsOEAIQLg",
    "CgkInKCk8qsOEAIQQg": "CgkInKCk8qsOEAIQMA",
    "CgkInKCk8qsOEAIQQw": "CgkInKCk8qsOEAIQMQ",
    "CgkInKCk8qsOEAIQRA": "CgkInKCk8qsOEAIQNg",
    "CgkInKCk8qsOEAIQRQ": "CgkInKCk8qsOEAIQMg",
    "CgkInKCk8qsOEAIQRg": "CgkInKCk8qsOEAIQNw",
    "CgkInKCk8qsOEAIQRw": "CgkInKCk8qsOEAIQLw",
}
LB_REVERT = {
    "CgkInKCk8qsOEAIQSA": "CgkInKCk8qsOEAIQIQ",
    "CgkInKCk8qsOEAIQSQ": "CgkInKCk8qsOEAIQMw",
    "CgkInKCk8qsOEAIQSg": "CgkInKCk8qsOEAIQNA",
}

# ── Delete new draft achievements ─────────────────────────────────────────────
print("Deleting new draft achievements...")
for new_id, old_id in ACH_REVERT.items():
    try:
        svc.achievementConfigurations().delete(achievementId=new_id).execute()
        print(f"  {new_id} deleted")
    except Exception as e:
        print(f"  {new_id} ERROR: {e}")

# ── Delete new draft leaderboards ─────────────────────────────────────────────
print("\nDeleting new draft leaderboards...")
for new_id, old_id in LB_REVERT.items():
    try:
        svc.leaderboardConfigurations().delete(leaderboardId=new_id).execute()
        print(f"  {new_id} deleted")
    except Exception as e:
        print(f"  {new_id} ERROR: {e}")

# ── Revert games-ids.xml ──────────────────────────────────────────────────────
print(f"\nReverting {XML_FILE}...")
with open(XML_FILE, "r", encoding="utf-8") as f:
    xml = f.read()

for new_id, old_id in {**ACH_REVERT, **LB_REVERT}.items():
    xml = xml.replace(new_id, old_id)

with open(XML_FILE, "w", encoding="utf-8") as f:
    f.write(xml)

print("Done. games-ids.xml reverted to original IDs.")
print("\nNow go to Play Console -> Publishing and publish the (Classic) rename/hide changes.")
