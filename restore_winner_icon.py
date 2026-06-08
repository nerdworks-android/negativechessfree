from google.oauth2 import service_account
from googleapiclient.discovery import build
import json

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
creds = service_account.Credentials.from_service_account_file(
    KEY_FILE, scopes=["https://www.googleapis.com/auth/androidpublisher"])
svc = build("gamesConfiguration", "v1configuration", credentials=creds)

ACH_ID = "CgkInKCk8qsOEAIQKA"  # Winner (Classic)
a = svc.achievementConfigurations().get(achievementId=ACH_ID).execute()

pub_icon = a.get("published", {}).get("iconUrl")
draft    = a.get("draft", {})
draft["iconUrl"] = pub_icon  # restore from published

body = {
    "kind":            a["kind"],
    "id":              ACH_ID,
    "token":           a["token"],
    "achievementType": a.get("achievementType", "STANDARD"),
    "initialState":    a.get("initialState", "REVEALED"),
    "draft":           draft,
}

result = svc.achievementConfigurations().update(achievementId=ACH_ID, body=body).execute()
restored = result.get("draft", {}).get("iconUrl")
print("draft iconUrl after PUT:", restored)
print("SUCCESS" if restored else "FAILED - API ignored iconUrl")
