"""
Play Console automation — delete draft achievements, bulk-import ZIP, create leaderboards.
Usage: python play_console_setup.py
"""

import os
import sys
import time

from selenium import webdriver
from selenium.webdriver.chrome.service import Service
from selenium.webdriver.common.by import By
from selenium.webdriver.common.keys import Keys
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.common.exceptions import (
    NoSuchElementException, TimeoutException, StaleElementReferenceException
)

# ChromeDriver 149 bundled alongside this script (matches Chrome 149)
_SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
_CHROMEDRIVER = os.path.join(_SCRIPT_DIR, "chromedriver.exe")

# ---------------------------------------------------------------------------
# Data
# ---------------------------------------------------------------------------

ACHIEVEMENTS = [
    {"id": "achievement_winner",                      "name": "Winner",                       "desc": "Win your first game of Negative Chess",                      "points": 5,   "state": "Revealed"},
    {"id": "achievement_three_blitz",                 "name": "Three Blitz",                  "desc": "Capture 3 pieces in a single forced capture chain",           "points": 10,  "state": "Revealed"},
    {"id": "achievement_five_blitz",                  "name": "Five Blitz",                   "desc": "Capture 5 pieces in a single forced capture chain",           "points": 15,  "state": "Revealed"},
    {"id": "achievement_seven_blitz",                 "name": "Seven Blitz",                  "desc": "Capture 7 pieces in a single forced capture chain",           "points": 25,  "state": "Revealed"},
    {"id": "achievement_nine_blitz",                  "name": "Nine Blitz",                   "desc": "Capture 9 pieces in a single forced capture chain",           "points": 50,  "state": "Revealed"},
    {"id": "achievement_hot_streak",                  "name": "Hot Streak",                   "desc": "Win 7 games in a row",                                        "points": 15,  "state": "Revealed"},
    {"id": "achievement_fiery_streak",                "name": "Fiery Streak",                 "desc": "Win 14 games in a row",                                       "points": 25,  "state": "Revealed"},
    {"id": "achievement_frenzy",                      "name": "Frenzy",                       "desc": "Win 21 games in a row",                                       "points": 50,  "state": "Revealed"},
    {"id": "achievement_in_the_know",                 "name": "In The Know",                  "desc": "Reach the top 200 on the vs Computer leaderboard",            "points": 10,  "state": "Revealed"},
    {"id": "achievement_trending",                    "name": "Trending",                     "desc": "Reach the top 100 on the vs Computer leaderboard",            "points": 15,  "state": "Revealed"},
    {"id": "achievement_striking_gold",               "name": "Striking Gold",                "desc": "Reach the top 50 on the vs Computer leaderboard",             "points": 25,  "state": "Revealed"},
    {"id": "achievement_league_of_the_extraordinary", "name": "League of the Extraordinary",  "desc": "Reach the top 10 on the vs Computer leaderboard",             "points": 50,  "state": "Revealed"},
    {"id": "achievement_top_of_the_world",            "name": "Top of the World",             "desc": "Reach #1 on the vs Computer leaderboard",                     "points": 100, "state": "Hidden"},
    {"id": "achievement_master_blaster",              "name": "Master Blaster",               "desc": "Beat a Master-rated opponent in an offline game",             "points": 50,  "state": "Hidden"},
]

LEADERBOARDS = [
    {"id": "leaderboard_rating_vs_computer", "name": "Rating vs Computer"},
    {"id": "leaderboard_online_rating",      "name": "Online Rating"},
    {"id": "leaderboard_coins_earned",       "name": "Coins Earned"},
]

ZIP_PATH = r"C:\Users\ketan\ketan-git\achievements_import.zip"

# ---------------------------------------------------------------------------
# Helpers
# ---------------------------------------------------------------------------

def wait(driver, by, selector, timeout=15):
    return WebDriverWait(driver, timeout).until(
        EC.presence_of_element_located((by, selector))
    )

def wait_click(driver, by, selector, timeout=15):
    el = WebDriverWait(driver, timeout).until(
        EC.element_to_be_clickable((by, selector))
    )
    driver.execute_script("arguments[0].scrollIntoView({block:'center'});", el)
    time.sleep(0.3)
    try:
        el.click()
    except Exception:
        driver.execute_script("arguments[0].click();", el)
    return el

def find_button_by_text(driver, text, timeout=15):
    xpath = f"//*[self::button or self::a or self::span][normalize-space()='{text}']"
    return WebDriverWait(driver, timeout).until(
        EC.element_to_be_clickable((By.XPATH, xpath))
    )

def click_button_by_text(driver, text, timeout=15):
    el = find_button_by_text(driver, text, timeout)
    driver.execute_script("arguments[0].scrollIntoView({block:'center'});", el)
    time.sleep(0.3)
    driver.execute_script("arguments[0].click();", el)
    return el

def type_into(driver, by, selector, text, clear=True, timeout=15):
    el = WebDriverWait(driver, timeout).until(
        EC.element_to_be_clickable((by, selector))
    )
    if clear:
        el.clear()
        el.send_keys(Keys.CONTROL + "a")
        el.send_keys(Keys.DELETE)
    el.send_keys(text)
    return el

def pause(msg=""):
    input(f"\n[PAUSE] {msg}\nPress Enter to continue...")

# ---------------------------------------------------------------------------
# Steps
# ---------------------------------------------------------------------------

def launch_browser():
    options = webdriver.ChromeOptions()
    options.add_argument(r"--user-data-dir=C:\temp\chrome-debug")
    options.add_argument("--profile-directory=Default")
    options.add_argument("--start-maximized")
    service = Service(executable_path=_CHROMEDRIVER)
    driver = webdriver.Chrome(service=service, options=options)
    return driver


def step_sign_in(driver):
    driver.get("https://play.google.com/console")
    print("\n[1/4] Sign in to Play Console in the browser.")
    print("      Then navigate to:  Your app -> Play Games Services -> Achievements")
    pause("Press Enter once you are on the Achievements page")


def step_delete_achievements(driver):
    print("\n[2/4] Deleting existing draft achievements...")
    deleted = 0
    while True:
        time.sleep(1)
        # Find all kebab/overflow menu buttons on the page
        menus = driver.find_elements(
            By.XPATH,
            "//button[@aria-label='More options' or @aria-label='more_vert' or contains(@class,'mat-icon-button')]"
            "[.//mat-icon[normalize-space()='more_vert'] or .//span[normalize-space()='more_vert']]"
        )
        if not menus:
            # Fallback: any button containing the ⋮ icon text
            menus = driver.find_elements(By.XPATH, "//button[.//mat-icon[contains(text(),'more_vert')]]")

        if not menus:
            print(f"  No more menu buttons found. Deleted {deleted} achievement(s).")
            break

        try:
            driver.execute_script("arguments[0].scrollIntoView({block:'center'});", menus[0])
            time.sleep(0.3)
            driver.execute_script("arguments[0].click();", menus[0])
            time.sleep(0.8)

            # Click "Delete" in the dropdown
            delete_item = WebDriverWait(driver, 5).until(
                EC.element_to_be_clickable((
                    By.XPATH,
                    "//button[normalize-space()='Delete'] | //span[normalize-space()='Delete']/ancestor::button"
                ))
            )
            driver.execute_script("arguments[0].click();", delete_item)
            time.sleep(0.8)

            # Confirm dialog if present
            try:
                confirm = WebDriverWait(driver, 4).until(
                    EC.element_to_be_clickable((
                        By.XPATH,
                        "//button[normalize-space()='Delete' or normalize-space()='Confirm' or normalize-space()='OK']"
                        "[ancestor::mat-dialog-container or ancestor::*[@role='dialog']]"
                    ))
                )
                driver.execute_script("arguments[0].click();", confirm)
                time.sleep(1)
            except TimeoutException:
                pass  # No confirmation dialog

            deleted += 1
            print(f"  Deleted achievement #{deleted}")

        except (StaleElementReferenceException, TimeoutException, NoSuchElementException) as e:
            print(f"  Could not delete via menu ({e.__class__.__name__}), stopping deletion loop.")
            break

    if deleted == 0:
        print("  NOTE: No achievements were auto-deleted.")
        pause("Delete any remaining draft achievements manually, then press Enter")


def step_import_zip(driver):
    print("\n[3/4] Importing achievements from ZIP...")
    print(f"      ZIP: {ZIP_PATH}")

    # Find the Import button (text varies: "Import", "Bulk import", "Import achievements")
    imported = False
    for label in ("Import", "Bulk import", "Import achievements"):
        try:
            btn = find_button_by_text(driver, label, timeout=5)
            driver.execute_script("arguments[0].click();", btn)
            imported = True
            print(f"  Clicked '{label}' button.")
            break
        except TimeoutException:
            continue

    if not imported:
        pause("Click the Import / Bulk import button manually, then press Enter")

    time.sleep(1.5)

    # Upload the ZIP via the file input
    try:
        file_input = WebDriverWait(driver, 10).until(
            EC.presence_of_element_located((By.XPATH, "//input[@type='file']"))
        )
        file_input.send_keys(ZIP_PATH)
        print("  ZIP file path sent to file input.")
        time.sleep(2)
    except TimeoutException:
        print("  Could not find file input automatically.")
        pause(f"Manually select the file:\n      {ZIP_PATH}\n  then press Enter after the upload completes")

    # Click Upload / Import / Save
    time.sleep(1)
    for label in ("Upload", "Import", "Save", "Confirm"):
        try:
            btn = find_button_by_text(driver, label, timeout=5)
            driver.execute_script("arguments[0].click();", btn)
            print(f"  Clicked '{label}' to confirm upload.")
            break
        except TimeoutException:
            continue

    time.sleep(2)
    print("  Import submitted. Verify the achievements list in the browser.")
    pause("Confirm achievements look correct, then press Enter to continue to leaderboards")


def step_create_leaderboards(driver):
    print("\n[4/4] Creating leaderboards...")
    print("      Navigate to:  Play Games Services -> Leaderboards")
    pause("Press Enter once you are on the Leaderboards page")

    for lb in LEADERBOARDS:
        print(f"\n  Creating: {lb['name']}  ({lb['id']})")

        # Click Add leaderboard
        for label in ("Add leaderboard", "Add", "New leaderboard", "Create leaderboard"):
            try:
                btn = find_button_by_text(driver, label, timeout=5)
                driver.execute_script("arguments[0].click();", btn)
                print(f"    Clicked '{label}'")
                break
            except TimeoutException:
                continue
        else:
            pause(f"Click 'Add leaderboard' manually for '{lb['name']}', then press Enter")

        time.sleep(1.5)

        # Fill in external leaderboard ID
        for placeholder in ("External leaderboard ID", "ID", "external_leaderboard_id"):
            try:
                field = driver.find_element(
                    By.XPATH,
                    f"//input[@placeholder='{placeholder}' or @aria-label='{placeholder}']"
                )
                field.clear()
                field.send_keys(lb["id"])
                print(f"    Set ID: {lb['id']}")
                break
            except NoSuchElementException:
                continue

        # Fill in name
        for placeholder in ("Name", "Leaderboard name", "Display name"):
            try:
                field = driver.find_element(
                    By.XPATH,
                    f"//input[@placeholder='{placeholder}' or @aria-label='{placeholder}']"
                )
                field.clear()
                field.send_keys(lb["name"])
                print(f"    Set name: {lb['name']}")
                break
            except NoSuchElementException:
                continue

        time.sleep(0.5)

        # Save
        for label in ("Save", "Create", "Add"):
            try:
                btn = find_button_by_text(driver, label, timeout=5)
                driver.execute_script("arguments[0].click();", btn)
                print(f"    Saved.")
                break
            except TimeoutException:
                continue
        else:
            pause(f"Save the leaderboard '{lb['name']}' manually, then press Enter")

        time.sleep(2)

    print("\n  All leaderboards submitted.")
    pause("Verify leaderboards in the browser, then press Enter to finish")


# ---------------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------------

if __name__ == "__main__":
    print("=" * 60)
    print("  Play Console Setup — Negative Chess")
    print("=" * 60)

    if not os.path.exists(ZIP_PATH):
        print(f"ERROR: ZIP not found at {ZIP_PATH}")
        sys.exit(1)

    driver = launch_browser()
    try:
        step_sign_in(driver)
        step_delete_achievements(driver)
        step_import_zip(driver)
        step_create_leaderboards(driver)
        print("\nDone! Remember to publish the Play Games Services changes in Play Console.")
    except KeyboardInterrupt:
        print("\nInterrupted.")
    finally:
        pause("Press Enter to close the browser")
        driver.quit()
