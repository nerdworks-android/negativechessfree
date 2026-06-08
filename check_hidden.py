"""Print full JSON for Three Blitz (Classic) to see where HIDDEN is stored."""
import json
from google.oauth2 import service_account
from googleapiclient.discovery import build

KEY_FILE = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
creds = service_account.Credentials.from_service_account_file(
    KEY_FILE, scopes=["https://www.googleapis.com/auth/androidpublisher"])
svc = build("gamesConfiguration", "v1configuration", credentials=creds)

# Three Blitz (Classic)
a = svc.achievementConfigurations().get(achievementId="CgkInKCk8qsOEAIQKQ").execute()
print(json.dumps(a, indent=2))
