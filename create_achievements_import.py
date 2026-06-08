import csv, zipfile, shutil, os

OUT_DIR = "achievements_import_tmp"
ZIP_NAME = "achievements_import.zip"
ICON_SRC = r"NegativeChessFree\src\main\res\drawable-nodpi\icon2.png"
ICON_FILE = "achievement_icon.png"

ACHIEVEMENTS = [
    # (dev_id, display_name, description, type, initial_state, xp, sort)
    ("winner",                         "First Blood",                   "Win your first game of Negative Chess",          "STANDARD",     "REVEALED", 5,  1),
    ("three_blitz",                    "Triple Strike",                  "Capture 3 pieces in a row",                      "STANDARD",     "REVEALED", 5,  2),
    ("five_blitz",                     "Frenzy Five",                    "Capture 5 pieces in a row",                      "STANDARD",     "HIDDEN",   10, 3),
    ("seven_blitz",                    "Lucky Seven",                    "Capture 7 pieces in a row",                      "STANDARD",     "HIDDEN",   15, 4),
    ("nine_blitz",                     "Nine Lives",                     "Capture 9 pieces in a row",                      "STANDARD",     "HIDDEN",   20, 5),
    ("hot_streak",                     "Hot Streak",                     "Win 3 games in a row",                           "STANDARD",     "HIDDEN",   10, 6),
    ("fiery_streak",                   "Fiery Streak",                   "Win 5 games in a row",                           "STANDARD",     "HIDDEN",   15, 7),
    ("frenzy",                         "Frenzy",                         "Win 7 games in a row",                           "STANDARD",     "HIDDEN",   20, 8),
    ("in_the_know",                    "In The Know",                    "Play your first online game",                    "STANDARD",     "HIDDEN",   5,  9),
    ("trending",                       "Trending",                       "Win an online game",                             "STANDARD",     "HIDDEN",   10, 10),
    ("striking_gold",                  "Striking Gold",                  "Earn 10,000 coins",                              "STANDARD",     "HIDDEN",   15, 11),
    ("league_of_the_extraordinary",    "League of the Extraordinary",    "Reach Expert rating",                            "STANDARD",     "HIDDEN",   20, 12),
    ("top_of_the_world",              "Top of the World",               "Reach Master rating",                            "STANDARD",     "HIDDEN",   30, 13),
    ("master_blaster",                "Master Blaster",                 "Win 100 games total",                            "STANDARD",     "HIDDEN",   50, 14),
]

os.makedirs(OUT_DIR, exist_ok=True)

# AchievementsMetadata.csv — 7 columns, Name included
with open(f"{OUT_DIR}/AchievementsMetadata.csv", "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["Achievement ID (Developer)", "Name", "Type", "Initial State",
                "Total Steps Required", "Experience Points", "Sort Order"])
    for dev_id, name, desc, typ, state, xp, sort in ACHIEVEMENTS:
        steps = ""  # blank for STANDARD
        w.writerow([dev_id, name, typ, state, steps, xp, sort])

# AchievementsLocalizations.csv — locale "en" (Play Games doesn't support "en-US")
with open(f"{OUT_DIR}/AchievementsLocalizations.csv", "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["Achievement ID (Developer)", "Language Code", "Name", "Description"])
    for dev_id, name, desc, *_ in ACHIEVEMENTS:
        w.writerow([dev_id, "en", name, desc])

# AchievementsIconsMappings.csv — 2 columns only
with open(f"{OUT_DIR}/AchievementsIconsMappings.csv", "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["Achievement ID (Developer)", "Icon Filename"])
    for dev_id, *_ in ACHIEVEMENTS:
        w.writerow([dev_id, ICON_FILE])

# Copy icon
shutil.copy(ICON_SRC, f"{OUT_DIR}/{ICON_FILE}")

# Create ZIP
with zipfile.ZipFile(ZIP_NAME, "w") as zf:
    for fname in ["AchievementsMetadata.csv", "AchievementsLocalizations.csv",
                  "AchievementsIconsMappings.csv", ICON_FILE]:
        zf.write(f"{OUT_DIR}/{fname}", fname)

shutil.rmtree(OUT_DIR)
print(f"Created {ZIP_NAME}")
