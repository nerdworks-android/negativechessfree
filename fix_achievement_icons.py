"""
Copies iconUrl from old (classic) achievements into new cloned achievement drafts via PUT.
"""
import sys
from google.oauth2 import service_account
from googleapiclient.discovery import build

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
SCOPES   = ["https://www.googleapis.com/auth/androidpublisher"]

creds = service_account.Credentials.from_service_account_file(KEY_FILE, scopes=SCOPES)
svc   = build("gamesConfiguration", "v1configuration", credentials=creds)

# old_id -> new_id
ACH_MAP = {
    "CgkInKCk8qsOEAIQKA": "CgkInKCk8qsOEAIQOg",  # Winner
    "CgkInKCk8qsOEAIQKQ": "CgkInKCk8qsOEAIQOw",  # Three Blitz
    "CgkInKCk8qsOEAIQKg": "CgkInKCk8qsOEAIQPA",  # Five Blitz
    "CgkInKCk8qsOEAIQKw": "CgkInKCk8qsOEAIQPQ",  # Seven Blitz
    "CgkInKCk8qsOEAIQNQ": "CgkInKCk8qsOEAIQPg",  # Nine Blitz
    "CgkInKCk8qsOEAIQLA": "CgkInKCk8qsOEAIQPw",  # Hot Streak
    "CgkInKCk8qsOEAIQLQ": "CgkInKCk8qsOEAIQQA",  # Fiery Streak
    "CgkInKCk8qsOEAIQLg": "CgkInKCk8qsOEAIQQQ",  # Frenzy
    "CgkInKCk8qsOEAIQMA": "CgkInKCk8qsOEAIQQg",  # In The Know
    "CgkInKCk8qsOEAIQMQ": "CgkInKCk8qsOEAIQQw",  # Trending
    "CgkInKCk8qsOEAIQNg": "CgkInKCk8qsOEAIQRA",  # Striking Gold
    "CgkInKCk8qsOEAIQMg": "CgkInKCk8qsOEAIQRQ",  # League of the Extraordinary
    "CgkInKCk8qsOEAIQNw": "CgkInKCk8qsOEAIQRg",  # Top of the World
    "CgkInKCk8qsOEAIQLw": "CgkInKCk8qsOEAIQRw",  # Master Blaster
}

for old_id, new_id in ACH_MAP.items():
    # Get icon from old (classic) achievement draft
    old_a = svc.achievementConfigurations().get(achievementId=old_id).execute()
    icon_url = old_a.get("draft", {}).get("iconUrl") or \
               old_a.get("published", {}).get("iconUrl")
    label = (old_a.get("draft", {}).get("name", {}).get("translations") or [{}])[0].get("value", old_id)

    if not icon_url:
        print(f"  [{label}] no icon found, skipping")
        continue

    # Get new achievement and patch its draft with the icon
    new_a = svc.achievementConfigurations().get(achievementId=new_id).execute()
    draft = new_a.get("draft", {})
    draft["iconUrl"] = icon_url

    body = {
        "kind":            new_a["kind"],
        "id":              new_id,
        "token":           new_a["token"],
        "achievementType": new_a.get("achievementType", "STANDARD"),
        "initialState":    new_a.get("initialState", "REVEALED"),
        "draft":           draft,
    }
    if new_a.get("stepsToUnlock"):
        body["stepsToUnlock"] = new_a["stepsToUnlock"]

    try:
        svc.achievementConfigurations().update(achievementId=new_id, body=body).execute()
        print(f"  [{label}]  icon set on new achievement OK")
    except Exception as e:
        print(f"  [{label}]  ERROR: {e}")

print("\nDone! Go to Play Console -> Publishing and try again.")
