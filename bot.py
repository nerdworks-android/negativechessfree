"""
bot.py — connect to the running Chrome session and expose helpers.
Run snippets by: python -c "from bot import *; <action>"
"""
import time
from selenium import webdriver
from selenium.webdriver.chrome.service import Service
from selenium.webdriver.common.by import By
from selenium.webdriver.common.keys import Keys
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.common.exceptions import NoSuchElementException, TimeoutException, StaleElementReferenceException

_DRIVER_PATH = r"C:\Users\ketan\ketan-git\chromedriver.exe"

def connect():
    opts = webdriver.ChromeOptions()
    opts.add_experimental_option("debuggerAddress", "localhost:9222")
    svc = Service(executable_path=_DRIVER_PATH)
    return webdriver.Chrome(service=svc, options=opts)

def elements(driver, css):
    return driver.find_elements(By.CSS_SELECTOR, css)

def xpath_all(driver, xp):
    return driver.find_elements(By.XPATH, xp)

def text_of(els):
    return [e.text.strip() for e in els]

def attr_of(els, attr):
    return [e.get_attribute(attr) for e in els]

def jsclick(driver, el):
    driver.execute_script("arguments[0].scrollIntoView({block:'center'});", el)
    time.sleep(0.2)
    driver.execute_script("arguments[0].click();", el)

def wait_for(driver, css, timeout=10):
    return WebDriverWait(driver, timeout).until(
        EC.presence_of_element_located((By.CSS_SELECTOR, css))
    )

def dump_page(driver, max_len=4000):
    src = driver.page_source
    print(src[:max_len])

def dump_url(driver):
    print(driver.current_url)

def dump_buttons(driver):
    btns = driver.find_elements(By.XPATH, "//button | //a[@role='button']")
    for b in btns:
        t = b.text.strip()
        if t:
            print(repr(t), b.get_attribute("class") or "")

def dump_inputs(driver):
    for el in driver.find_elements(By.XPATH, "//input | //textarea"):
        print(el.get_attribute("placeholder"), el.get_attribute("aria-label"),
              el.get_attribute("name"), el.get_attribute("type"))
