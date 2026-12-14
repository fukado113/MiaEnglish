#!/usr/bin/env python3
"""
Extends app/src/main/assets/lessons.json from 200 items (20 topics)
to 230 items (23 topics) by adding 3 easy English phrase topics for 4-5 year olds.
"""
import json
from pathlib import Path

LESSONS_PATH = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "assets" / "lessons.json"

NEW_TOPICS = [
    {"id": "daily_phrases", "titleVi": "Cụm từ hằng ngày", "titleEn": "Daily Phrases", "iconEmoji": "🌟", "bgColor": "#FFF8E1"},
    {"id": "love_phrases", "titleVi": "Yêu thương & Vui vẻ", "titleEn": "Sweet Phrases", "iconEmoji": "💖", "bgColor": "#FCE4EC"},
    {"id": "fun_phrases", "titleVi": "Cụm từ vui nhộn", "titleEn": "Fun Phrases", "iconEmoji": "🎈", "bgColor": "#E3F2FD"},
]

NEW_ITEMS = [
    # Topic 21: daily_phrases (10)
    {"id": "good_job", "topicId": "daily_phrases", "en": "Good job", "vi": "Giỏi lắm", "phonics": "good - job", "sentence": "Good job, you did it!", "bgColor": "#FFFDE7", "iconEmoji": "👍"},
    {"id": "lets_play", "topicId": "daily_phrases", "en": "Let's play", "vi": "Chơi thôi nào", "phonics": "let's - play", "sentence": "Let's play together with Sunny Bear!", "bgColor": "#E8F5E9", "iconEmoji": "🎮"},
    {"id": "come_here", "topicId": "daily_phrases", "en": "Come here", "vi": "Lại đây nào", "phonics": "come - here", "sentence": "Come here and give me a hug!", "bgColor": "#FFF3E0", "iconEmoji": "🤗"},
    {"id": "sit_down", "topicId": "daily_phrases", "en": "Sit down", "vi": "Ngồi xuống", "phonics": "sit - down", "sentence": "Please sit down on the little chair.", "bgColor": "#EFEBE9", "iconEmoji": "🪑"},
    {"id": "stand_up", "topicId": "daily_phrases", "en": "Stand up", "vi": "Đứng lên", "phonics": "stand - up", "sentence": "Stand up and stretch your arms!", "bgColor": "#E1F5FE", "iconEmoji": "🧍"},
    {"id": "wash_hands", "topicId": "daily_phrases", "en": "Wash hands", "vi": "Rửa tay", "phonics": "wash - hands", "sentence": "Wash hands with soap before eating.", "bgColor": "#E0F7FA", "iconEmoji": "🧼"},
    {"id": "drink_water", "topicId": "daily_phrases", "en": "Drink water", "vi": "Uống nước", "phonics": "drink - wa-ter", "sentence": "Drink water to stay strong and happy!", "bgColor": "#E3F2FD", "iconEmoji": "💧"},
    {"id": "wake_up", "topicId": "daily_phrases", "en": "Wake up", "vi": "Thức dậy", "phonics": "wake - up", "sentence": "Wake up, it is a sunny morning!", "bgColor": "#FFF8E1", "iconEmoji": "⏰"},
    {"id": "time_to_sleep", "topicId": "daily_phrases", "en": "Time to sleep", "vi": "Đến giờ ngủ", "phonics": "time - to - sleep", "sentence": "Time to sleep, sweet dreams!", "bgColor": "#E8EAF6", "iconEmoji": "🌙"},
    {"id": "see_you_soon", "topicId": "daily_phrases", "en": "See you soon", "vi": "Hẹn gặp lại", "phonics": "see - you - soon", "sentence": "Bye bye, see you soon!", "bgColor": "#FCE4EC", "iconEmoji": "👋"},

    # Topic 22: love_phrases (10)
    {"id": "i_am_happy", "topicId": "love_phrases", "en": "I am happy", "vi": "Con rất vui", "phonics": "I - am - hap-py", "sentence": "I am happy every single day!", "bgColor": "#FFFDE7", "iconEmoji": "😄"},
    {"id": "i_love_mom", "topicId": "love_phrases", "en": "I love Mom", "vi": "Con yêu mẹ", "phonics": "I - love - Mom", "sentence": "I love Mom so very much!", "bgColor": "#FCE4EC", "iconEmoji": "👩‍👧"},
    {"id": "i_love_dad", "topicId": "love_phrases", "en": "I love Dad", "vi": "Con yêu bố", "phonics": "I - love - Dad", "sentence": "I love Dad to the moon and back!", "bgColor": "#E3F2FD", "iconEmoji": "👨‍👧"},
    {"id": "hug_me", "topicId": "love_phrases", "en": "Hug me please", "vi": "Ôm con đi", "phonics": "hug - me - please", "sentence": "Hug me please, Sunny Bear!", "bgColor": "#FFEBEE", "iconEmoji": "🧸"},
    {"id": "you_are_cute", "topicId": "love_phrases", "en": "You are cute", "vi": "Dễ thương quá", "phonics": "you - are - cute", "sentence": "You are cute like a little bunny!", "bgColor": "#FFF0F5", "iconEmoji": "🐰"},
    {"id": "i_can_do_it", "topicId": "love_phrases", "en": "I can do it", "vi": "Con làm được", "phonics": "I - can - do - it", "sentence": "I can do it, watch me try!", "bgColor": "#FFF8E1", "iconEmoji": "💪"},
    {"id": "so_yummy", "topicId": "love_phrases", "en": "So yummy", "vi": "Ngon quá đi", "phonics": "so - yum-my", "sentence": "This sweet fruit is so yummy!", "bgColor": "#FFF3E0", "iconEmoji": "😋"},
    {"id": "so_fun", "topicId": "love_phrases", "en": "So fun", "vi": "Vui quá đi", "phonics": "so - fun", "sentence": "Learning English is so fun!", "bgColor": "#F3E5F5", "iconEmoji": "🎉"},
    {"id": "big_smile", "topicId": "love_phrases", "en": "Big smile", "vi": "Cười thật tươi", "phonics": "big - smile", "sentence": "Show me your big smile today!", "bgColor": "#FFFDE7", "iconEmoji": "😁"},
    {"id": "be_careful", "topicId": "love_phrases", "en": "Be careful", "vi": "Cẩn thận nhé", "phonics": "be - care-ful", "sentence": "Be careful when you walk!", "bgColor": "#E8F5E9", "iconEmoji": "🛡️"},

    # Topic 23: fun_phrases (10)
    {"id": "red_apple", "topicId": "fun_phrases", "en": "Red apple", "vi": "Táo đỏ", "phonics": "red - ap-ple", "sentence": "I want a crunchy red apple.", "bgColor": "#FFEBEE", "iconEmoji": "🍎"},
    {"id": "yellow_sun", "topicId": "fun_phrases", "en": "Yellow sun", "vi": "Mặt trời vàng", "phonics": "yel-low - sun", "sentence": "The yellow sun is shining bright.", "bgColor": "#FFFDE7", "iconEmoji": "☀️"},
    {"id": "blue_sky", "topicId": "fun_phrases", "en": "Blue sky", "vi": "Bầu trời xanh", "phonics": "blue - sky", "sentence": "Look up at the pretty blue sky!", "bgColor": "#E1F5FE", "iconEmoji": "🌤️"},
    {"id": "cute_cat", "topicId": "fun_phrases", "en": "Cute cat", "vi": "Mèo dễ thương", "phonics": "cute - cat", "sentence": "The cute cat loves to nap.", "bgColor": "#FFF3E0", "iconEmoji": "🐱"},
    {"id": "happy_dog", "topicId": "fun_phrases", "en": "Happy dog", "vi": "Chó vui vẻ", "phonics": "hap-py - dog", "sentence": "The happy dog runs in the park.", "bgColor": "#FFF8E1", "iconEmoji": "🐶"},
    {"id": "big_bear", "topicId": "fun_phrases", "en": "Big bear", "vi": "Gấu to", "phonics": "big - bear", "sentence": "The big bear gives warm hugs.", "bgColor": "#EFEBE9", "iconEmoji": "🐻"},
    {"id": "little_bird", "topicId": "fun_phrases", "en": "Little bird", "vi": "Chim nhỏ", "phonics": "lit-tle - bird", "sentence": "A little bird sings in the tree.", "bgColor": "#E3F2FD", "iconEmoji": "🐦"},
    {"id": "pink_flower", "topicId": "fun_phrases", "en": "Pink flower", "vi": "Hoa hồng xinh", "phonics": "pink - flow-er", "sentence": "A pink flower blooms for MiA!", "bgColor": "#FCE4EC", "iconEmoji": "🌸"},
    {"id": "sweet_cake", "topicId": "fun_phrases", "en": "Sweet cake", "vi": "Bánh ngọt", "phonics": "sweet - cake", "sentence": "We share a sweet cake together.", "bgColor": "#FFF0F5", "iconEmoji": "🎂"},
    {"id": "fast_car", "topicId": "fun_phrases", "en": "Fast car", "vi": "Xe chạy nhanh", "phonics": "fast - car", "sentence": "Zoom zoom goes the fast car!", "bgColor": "#FFEBEE", "iconEmoji": "🏎️"},
]


def main() -> None:
    with open(LESSONS_PATH, "r", encoding="utf-8") as f:
        data = json.load(f)

    existing_topics = {t["id"] for t in data["topics"]}
    for t in NEW_TOPICS:
        if t["id"] not in existing_topics:
            data["topics"].append(t)

    existing_items = {i["id"] for i in data["items"]}
    for item in NEW_ITEMS:
        if item["id"] not in existing_items:
            item["audioEn"] = f"audio/en/{item['id']}.ogg"
            item["localImage"] = f"images/{item['id']}.webp"
            data["items"].append(item)

    with open(LESSONS_PATH, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)

    print(f"Updated lessons.json: {len(data['topics'])} topics, {len(data['items'])} items.")


if __name__ == "__main__":
    main()
