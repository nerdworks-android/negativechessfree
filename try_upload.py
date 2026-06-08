"""Try uploading Winner icon using every plausible URL variant."""
from google.oauth2 import service_account
from google.auth.transport.requests import AuthorizedSession

KEY_FILE  = r"C:\Users\ketan\Downloads\api-project-492818731036-6ae429f5c75f.json"
ICON_FILE = r"achievement_icons_512\Winner.png"
ACH_ID    = "CgkInKCk8qsOEAIQKA"
IMG_TYPE  = "ACHIEVEMENT_ICON"

creds   = service_account.Credentials.from_service_account_file(
    KEY_FILE, scopes=["https://www.googleapis.com/auth/androidpublisher"])
session = AuthorizedSession(creds)

with open(ICON_FILE, "rb") as f:
    img = f.read()

candidates = [
    f"https://gamesconfiguration.googleapis.com/upload/games/v1configuration/images/{ACH_ID}/imageType/{IMG_TYPE}",
    f"https://gamesconfiguration.googleapis.com/upload/v1configuration/images/{ACH_ID}/imageType/{IMG_TYPE}",
    f"https://www.googleapis.com/upload/games/v1configuration/images/{ACH_ID}/imageType/{IMG_TYPE}",
    f"https://gamesconfiguration.googleapis.com/games/v1configuration/images/{ACH_ID}/imageType/{IMG_TYPE}",
]

for url in candidates:
    for upload_type in ["media", "multipart"]:
        r = session.post(url,
                         params={"uploadType": upload_type},
                         data=img,
                         headers={"Content-Type": "image/png"})
        print(f"{r.status_code}  uploadType={upload_type}  {url[:80]}")
        if r.ok:
            print("  SUCCESS:", r.text[:200])
            break
