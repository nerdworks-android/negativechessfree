"""
Revert Winner achievement draft to match its published state.
This removes the '(Classic)' rename and HIDDEN state from the draft,
leaving it with no pending changes — so it won't block publishing
the other 13 achievements.
"""
import json
from google.oauth2 import service_account
from googleapiclient.discovery import build

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
SCOPES   = ["https://www.googleapis.com/auth/androidpublisher"]

creds = service_account.Credentials.from_service_account_file(KEY_FILE, scopes=SCOPES)
svc   = build("gamesConfiguration", "v1configuration", credentials=creds)

ACH_ID = "CgkInKCk8qsOEAIQKA"
a = svc.achievementConfigurations().get(achievementId=ACH_ID).execute()

pub = a["published"]

# Rebuild draft to exactly match published (minus read-only iconUrl)
reverted_draft = {
    "kind": "gamesConfiguration#achievementConfigurationDetail",
    "name": pub["name"],
    "description": pub["description"],
    "pointValue": pub["pointValue"],
    "sortRank": pub.get("sortRank", 1),
}

body = {
    "kind":            a["kind"],
    "id":              ACH_ID,
    "token":           a["token"],
    "achievementType": a.get("achievementType", "STANDARD"),
    "initialState":    "REVEALED",   # match published (not HIDDEN)
    "draft":           reverted_draft,
}

result = svc.achievementConfigurations().update(achievementId=ACH_ID, body=body).execute()

print("=== RESULT ===")
print(json.dumps(result, indent=2))

# Check what draft looks like now
draft_name = result.get("draft", {}).get("name", {}).get("translations", [{}])[0].get("value")
init_state = result.get("initialState")
print(f"\ndraft name:    {draft_name}")
print(f"initialState:  {init_state}")
print(f"draft iconUrl: {result.get('draft', {}).get('iconUrl')}")
print(f"pub   iconUrl: {result.get('published', {}).get('iconUrl')}")
