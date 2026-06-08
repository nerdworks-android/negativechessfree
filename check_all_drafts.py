"""Show draft name and initialState for all 14 achievements."""
from google.oauth2 import service_account
from googleapiclient.discovery import build

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
SCOPES   = ["https://www.googleapis.com/auth/androidpublisher"]

creds = service_account.Credentials.from_service_account_file(KEY_FILE, scopes=SCOPES)
svc   = build("gamesConfiguration", "v1configuration", credentials=creds)

APP_ID = "492818731036"
ach = svc.achievementConfigurations().list(applicationId=APP_ID).execute()

for a in ach.get("items", []):
    draft_name = (a.get("draft", {}).get("name", {}).get("translations") or [{}])[0].get("value", "?")
    pub_name   = (a.get("published", {}).get("name", {}).get("translations") or [{}])[0].get("value", "?")
    state      = a.get("initialState", "?")
    icon       = "Y" if a.get("draft", {}).get("iconUrl") else "N"
    match      = "SAME" if draft_name == pub_name else "CHANGED"
    print(f"[{state:8s}] icon={icon}  {match:7s}  draft='{draft_name}'")
