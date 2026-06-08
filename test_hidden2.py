"""Use same raw HTTP as hide script, then GET to see if HIDDEN sticks."""
import json
from google.oauth2 import service_account
from google.auth.transport.requests import AuthorizedSession

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
SCOPES   = ["https://www.googleapis.com/auth/androidpublisher"]
BASE     = "https://www.googleapis.com/games/v1configuration"
ACH_ID   = "CgkInKCk8qsOEAIQKQ"  # Three Blitz (Classic)

creds   = service_account.Credentials.from_service_account_file(KEY_FILE, scopes=SCOPES)
session = AuthorizedSession(creds)

# GET current state
a = session.get(f"{BASE}/achievements/{ACH_ID}").json()
print(f"BEFORE initialState: {a.get('initialState')}")

# PUT with HIDDEN (same as hide script)
body = {
    "kind":            "gamesConfiguration#achievementConfiguration",
    "id":              ACH_ID,
    "token":           a.get("token", ""),
    "achievementType": a.get("achievementType", "STANDARD"),
    "initialState":    "HIDDEN",
    "draft":           a.get("draft", {}),
}
r = session.put(f"{BASE}/achievements/{ACH_ID}", json=body)
result = r.json()
print(f"PUT response initialState: {result.get('initialState')}")

# GET again
a2 = session.get(f"{BASE}/achievements/{ACH_ID}").json()
print(f"AFTER  initialState: {a2.get('initialState')}")
print()
print("Full response after PUT:")
print(json.dumps(result, indent=2))
