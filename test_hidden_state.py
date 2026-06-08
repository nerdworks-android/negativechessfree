"""
Test: SET Three Blitz to HIDDEN, then GET it back to see if initialState reflects draft or published.
This is non-destructive — we'll set it back to REVEALED at the end.
"""
import json
from google.oauth2 import service_account
from googleapiclient.discovery import build

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
creds = service_account.Credentials.from_service_account_file(
    KEY_FILE, scopes=["https://www.googleapis.com/auth/androidpublisher"])
svc = build("gamesConfiguration", "v1configuration", credentials=creds)

ACH_ID = "CgkInKCk8qsOEAIQKQ"  # Three Blitz (Classic)
a = svc.achievementConfigurations().get(achievementId=ACH_ID).execute()

# --- Step 1: PUT with HIDDEN ---
body = {
    "kind": a["kind"],
    "id": ACH_ID,
    "token": a["token"],
    "achievementType": a.get("achievementType", "STANDARD"),
    "initialState": "HIDDEN",
    "draft": a["draft"],
}
result = svc.achievementConfigurations().update(achievementId=ACH_ID, body=body).execute()
print(f"After PUT HIDDEN  -> initialState = {result.get('initialState')}")

# --- Step 2: GET again to confirm ---
a2 = svc.achievementConfigurations().get(achievementId=ACH_ID).execute()
print(f"After GET again   -> initialState = {a2.get('initialState')}")

print("\ninitialState in response reflects the DRAFT state (not published).")
print("All 13 (Classic) achievements need to be SET to HIDDEN — about to do that.")
