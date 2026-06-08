"""Inspect Winner achievement state and attempt to revert draft to published state."""
import json
from google.oauth2 import service_account
from googleapiclient.discovery import build

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
SCOPES   = ["https://www.googleapis.com/auth/androidpublisher"]

creds = service_account.Credentials.from_service_account_file(KEY_FILE, scopes=SCOPES)
svc   = build("gamesConfiguration", "v1configuration", credentials=creds)

ACH_ID = "CgkInKCk8qsOEAIQKA"
a = svc.achievementConfigurations().get(achievementId=ACH_ID).execute()

print("=== CURRENT STATE ===")
print(json.dumps(a, indent=2))

pub  = a.get("published", {})
draft = a.get("draft", {})

print("\n=== draft vs published differences ===")
print(f"  name  draft:     {draft.get('name', {}).get('translations', [{}])[0].get('value')}")
print(f"  name  published: {pub.get('name', {}).get('translations', [{}])[0].get('value')}")
print(f"  state draft:     {a.get('initialState')}")
print(f"  iconUrl draft:   {draft.get('iconUrl')}")
print(f"  iconUrl pub:     {pub.get('iconUrl')}")
