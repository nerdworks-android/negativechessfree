"""Print achievement names and descriptions from Play Console."""
from google.oauth2 import service_account
from googleapiclient.discovery import build

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
creds = service_account.Credentials.from_service_account_file(
    KEY_FILE, scopes=["https://www.googleapis.com/auth/androidpublisher"])
svc = build("gamesConfiguration", "v1configuration", credentials=creds)

ach = svc.achievementConfigurations().list(applicationId="492818731036").execute()
for a in sorted(ach.get("items", []), key=lambda x: x.get("draft",{}).get("sortRank",99)):
    pub = a.get("published", {})
    name = (pub.get("name", {}).get("translations") or [{}])[0].get("value", "?")
    desc = (pub.get("description", {}).get("translations") or [{}])[0].get("value", "")
    print(f"{name:40s}  {desc}")
