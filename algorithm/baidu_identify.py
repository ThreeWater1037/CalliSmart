import base64
import os

import requests


API_KEY = os.getenv("BAIDU_OCR_API_KEY")
SECRET_KEY = os.getenv("BAIDU_OCR_SECRET_KEY")


# 获取token
def fetch_token():
    if not API_KEY or not SECRET_KEY:
        raise RuntimeError("Missing BAIDU_OCR_API_KEY or BAIDU_OCR_SECRET_KEY")

    host = (
        "https://aip.baidubce.com/oauth/2.0/token"
        "?grant_type=client_credentials"
        f"&client_id={API_KEY}"
        f"&client_secret={SECRET_KEY}"
    )
    response = requests.get(host, timeout=10)
    response.raise_for_status()
    result = response.json()
    if "access_token" not in result:
        raise RuntimeError("Baidu OCR token response did not include access_token")
    return result["access_token"]


# 读取文件
def read_file(image_path):
    with open(image_path, "rb") as file:
        return file.read()


# 识别图片
def ocr(token, picture_file):
    img = base64.b64encode(picture_file)
    params = {"image": img, "recognize_granularity": "big", "detect_direction": "true"}
    request_url = "https://aip.baidubce.com/rest/2.0/ocr/v1/handwriting"
    headers = {"content-type": "application/x-www-form-urlencoded"}

    response = requests.post(
        f"{request_url}?access_token={token}",
        data=params,
        headers=headers,
        timeout=20,
    )
    response.raise_for_status()
    return response.json()


# 识别图片中的文字
def character_identification(file_path):
    token = fetch_token()
    picture_file = read_file(file_path)
    result_json = ocr(token, picture_file)

    words = result_json.get("words_result", [])
    text = "".join(item.get("words", "") for item in words)
    if not text:
        raise RuntimeError("Baidu OCR did not recognize text")
    return text
