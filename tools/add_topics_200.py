#!/usr/bin/env python3
"""
Extends app/src/main/assets/lessons.json from 130 words (13 topics) to 200 words (20 topics)
with localImage paths pointing to assets/images/<id>.webp.
"""
import json
from pathlib import Path

LESSONS_PATH = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "assets" / "lessons.json"

NEW_TOPICS = [
    {"id": "school", "titleVi": "Đồ dùng học tập", "titleEn": "School Things", "iconEmoji": "✏️", "bgColor": "#FFF8E1"},
    {"id": "weather", "titleVi": "Thời tiết & Mùa", "titleEn": "Weather", "iconEmoji": "⛅", "bgColor": "#E1F5FE"},
    {"id": "music", "titleVi": "Nhạc cụ vui", "titleEn": "Music", "iconEmoji": "🎵", "bgColor": "#F3E5F5"},
    {"id": "vegetables", "titleVi": "Rau củ ngon", "titleEn": "Vegetables", "iconEmoji": "🥕", "bgColor": "#E8F5E9"},
    {"id": "feelings", "titleVi": "Cảm xúc của bé", "titleEn": "Feelings", "iconEmoji": "😊", "bgColor": "#FCE4EC"},
    {"id": "numbers", "titleVi": "Số đếm 1–10", "titleEn": "Numbers", "iconEmoji": "🔢", "bgColor": "#E3F2FD"},
    {"id": "jobs", "titleVi": "Nghề nghiệp", "titleEn": "Jobs", "iconEmoji": "👩‍⚕️", "bgColor": "#FFF3E0"},
]

NEW_ITEMS = [
    # school (10)
    {"id": "pencil", "topicId": "school", "en": "Pencil", "vi": "Bút chì", "phonics": "pen - cil", "sentence": "I draw a bear with my pencil.", "bgColor": "#FFF8E1", "iconEmoji": "✏️"},
    {"id": "crayon", "topicId": "school", "en": "Crayon", "vi": "Bút sáp màu", "phonics": "cray - on", "sentence": "I color the sun with a yellow crayon.", "bgColor": "#FCE4EC", "iconEmoji": "🖍️"},
    {"id": "notebook", "topicId": "school", "en": "Notebook", "vi": "Quyển vở", "phonics": "note - book", "sentence": "My notebook has cute stickers.", "bgColor": "#E3F2FD", "iconEmoji": "📓"},
    {"id": "ruler", "topicId": "school", "en": "Ruler", "vi": "Thước kẻ", "phonics": "ru - ler", "sentence": "Use a ruler to draw a straight line.", "bgColor": "#FFFDE7", "iconEmoji": "📏"},
    {"id": "scissors", "topicId": "school", "en": "Scissors", "vi": "Cái kéo", "phonics": "scis - sors", "sentence": "Be careful with paper scissors.", "bgColor": "#FFEBEE", "iconEmoji": "✂️"},
    {"id": "paintbrush", "topicId": "school", "en": "Paintbrush", "vi": "Cọ vẽ", "phonics": "paint - brush", "sentence": "I paint a rainbow with my brush.", "bgColor": "#F3E5F5", "iconEmoji": "🖌️"},
    {"id": "backpack", "topicId": "school", "en": "Backpack", "vi": "Ba lô", "phonics": "back - pack", "sentence": "My pink backpack is ready for school.", "bgColor": "#FCE4EC", "iconEmoji": "🎒"},
    {"id": "desk", "topicId": "school", "en": "Desk", "vi": "Bàn học", "phonics": "d - e - sk", "sentence": "I sit neatly at my little desk.", "bgColor": "#EFEBE9", "iconEmoji": "🪑"},
    {"id": "globe", "topicId": "school", "en": "Globe", "vi": "Quả địa cầu", "phonics": "gl - o - be", "sentence": "Look at the blue ocean on the globe.", "bgColor": "E0F7FA", "iconEmoji": "🌍"},
    {"id": "bell", "topicId": "school", "en": "Bell", "vi": "Cái chuông", "phonics": "b - e - ll", "sentence": "The school bell goes ring ring!", "bgColor": "#FFF3E0", "iconEmoji": "🔔"},

    # weather (10)
    {"id": "sunny", "topicId": "weather", "en": "Sunny", "vi": "Trời nắng", "phonics": "sun - ny", "sentence": "Today is a bright sunny day!", "bgColor": "#FFFDE7", "iconEmoji": "🌞"},
    {"id": "rainy", "topicId": "weather", "en": "Rainy", "vi": "Trời mưa", "phonics": "rain - y", "sentence": "Take an umbrella on a rainy day.", "bgColor": "#E0F7FA", "iconEmoji": "☔"},
    {"id": "windy", "topicId": "weather", "en": "Windy", "vi": "Trời gió", "phonics": "win - dy", "sentence": "It is windy, let us fly a kite!", "bgColor": "#E1F5FE", "iconEmoji": "🌬️"},
    {"id": "snowy", "topicId": "weather", "en": "Snowy", "vi": "Trời tuyết", "phonics": "snow - y", "sentence": "We can build a cute snowman.", "bgColor": "#ECEFF1", "iconEmoji": "❄️"},
    {"id": "cloudy", "topicId": "weather", "en": "Cloudy", "vi": "Nhiều mây", "phonics": "clou - dy", "sentence": "The sky is soft and cloudy today.", "bgColor": "#E3F2FD", "iconEmoji": "☁️"},
    {"id": "thunder", "topicId": "weather", "en": "Thunder", "vi": "Sấm chớp", "phonics": "thun - der", "sentence": "Stay cozy inside during thunder.", "bgColor": "#EDE7F6", "iconEmoji": "⚡"},
    {"id": "spring", "topicId": "weather", "en": "Spring", "vi": "Mùa xuân", "phonics": "spr - ing", "sentence": "Pretty flowers bloom in spring.", "bgColor": "#FCE4EC", "iconEmoji": "🌷"},
    {"id": "summer", "topicId": "weather", "en": "Summer", "vi": "Mùa hè", "phonics": "sum - mer", "sentence": "I eat ice cream in summer.", "bgColor": "#FFF3E0", "iconEmoji": "🏖️"},
    {"id": "autumn", "topicId": "weather", "en": "Autumn", "vi": "Mùa thu", "phonics": "au - tumn", "sentence": "Orange leaves fall in autumn.", "bgColor": "#FBE9E7", "iconEmoji": "🍁"},
    {"id": "winter", "topicId": "weather", "en": "Winter", "vi": "Mùa đông", "phonics": "win - ter", "sentence": "Wear a warm scarf in winter.", "bgColor": "#E8EAF6", "iconEmoji": "⛄"},

    # music (10)
    {"id": "piano", "topicId": "music", "en": "Piano", "vi": "Đàn piano", "phonics": "pi - a - no", "sentence": "I play a sweet song on the piano.", "bgColor": "#F3E5F5", "iconEmoji": "🎹"},
    {"id": "guitar", "topicId": "music", "en": "Guitar", "vi": "Đàn ghi-ta", "phonics": "gui - tar", "sentence": "Dad plays the guitar for me.", "bgColor": "#FFF3E0", "iconEmoji": "🎸"},
    {"id": "violin", "topicId": "music", "en": "Violin", "vi": "Đàn vi-ô-lông", "phonics": "vi - o - lin", "sentence": "The violin sounds gentle and sweet.", "bgColor": "#EFEBE9", "iconEmoji": "🎻"},
    {"id": "trumpet", "topicId": "music", "en": "Trumpet", "vi": "Kèn đồng", "phonics": "trum - pet", "sentence": "The shiny trumpet goes toot toot!", "bgColor": "#FFFDE7", "iconEmoji": "🎺"},
    {"id": "saxophone", "topicId": "music", "en": "Saxophone", "vi": "Kèn saxophone", "phonics": "sax - o - phone", "sentence": "Jazz music plays on the saxophone.", "bgColor": "#FFF8E1", "iconEmoji": "🎷"},
    {"id": "microphone", "topicId": "music", "en": "Microphone", "vi": "Mi-crô", "phonics": "mi - cro - phone", "sentence": "Sing into the microphone!", "bgColor": "#FCE4EC", "iconEmoji": "🎤"},
    {"id": "headphones", "topicId": "music", "en": "Headphones", "vi": "Tai nghe", "phonics": "head - phones", "sentence": "I listen to stories on headphones.", "bgColor": "#E3F2FD", "iconEmoji": "🎧"},
    {"id": "radio", "topicId": "music", "en": "Radio", "vi": "Đài phát nhạc", "phonics": "ra - di - o", "sentence": "Happy songs play on the radio.", "bgColor": "#E0F7FA", "iconEmoji": "📻"},
    {"id": "note", "topicId": "music", "en": "Music note", "vi": "Nốt nhạc", "phonics": "mu - sic  note", "sentence": "Little music notes dance in the air.", "bgColor": "#F3E5F5", "iconEmoji": "🎶"},
    {"id": "maracas", "topicId": "music", "en": "Maracas", "vi": "Xúc xắc nhạc", "phonics": "ma - ra - cas", "sentence": "Shake the maracas to the beat!", "bgColor": "#E8F5E9", "iconEmoji": "🪇"},

    # vegetables (10)
    {"id": "carrot", "topicId": "vegetables", "en": "Carrot", "vi": "Cà rốt", "phonics": "car - rot", "sentence": "Rabbits love crunchy orange carrots.", "bgColor": "#FFF3E0", "iconEmoji": "🥕"},
    {"id": "tomato", "topicId": "vegetables", "en": "Tomato", "vi": "Cà chua", "phonics": "to - ma - to", "sentence": "The red tomato is round and juicy.", "bgColor": "#FFEBEE", "iconEmoji": "🍅"},
    {"id": "corn", "topicId": "vegetables", "en": "Corn", "vi": "Bắp ngô", "phonics": "c - or - n", "sentence": "Sweet yellow corn is yummy!", "bgColor": "#FFFDE7", "iconEmoji": "🌽"},
    {"id": "broccoli", "topicId": "vegetables", "en": "Broccoli", "vi": "Súp lơ xanh", "phonics": "broc - co - li", "sentence": "Broccoli looks like a tiny green tree.", "bgColor": "#E8F5E9", "iconEmoji": "🥦"},
    {"id": "potato", "topicId": "vegetables", "en": "Potato", "vi": "Khoai tây", "phonics": "po - ta - to", "sentence": "Warm mashed potato is delicious.", "bgColor": "#EFEBE9", "iconEmoji": "🥔"},
    {"id": "cucumber", "topicId": "vegetables", "en": "Cucumber", "vi": "Dưa chuột", "phonics": "cu - cum - ber", "sentence": "Fresh green cucumber is cool.", "bgColor": "#F1F8E9", "iconEmoji": "🥒"},
    {"id": "eggplant", "topicId": "vegetables", "en": "Eggplant", "vi": "Cà tím", "phonics": "egg - plant", "sentence": "The shiny eggplant is purple.", "bgColor": "#F3E5F5", "iconEmoji": "🍆"},
    {"id": "mushroom", "topicId": "vegetables", "en": "Mushroom", "vi": "Cây nấm", "phonics": "mush - room", "sentence": "A cute mushroom grows in the forest.", "bgColor": "#FFF8E1", "iconEmoji": "🍄"},
    {"id": "onion", "topicId": "vegetables", "en": "Onion", "vi": "Củ hành", "phonics": "on - ion", "sentence": "Mom cooks soup with an onion.", "bgColor": "#FCE4EC", "iconEmoji": "🧅"},
    {"id": "pumpkin", "topicId": "vegetables", "en": "Pumpkin", "vi": "Bí ngô", "phonics": "pump - kin", "sentence": "The big orange pumpkin is round.", "bgColor": "#FFF3E0", "iconEmoji": "🎃"},

    # feelings (10)
    {"id": "happy", "topicId": "feelings", "en": "Happy", "vi": "Vui vẻ", "phonics": "hap - py", "sentence": "I feel so happy when I play!", "bgColor": "#FFFDE7", "iconEmoji": "😄"},
    {"id": "sad", "topicId": "feelings", "en": "Sad", "vi": "Buồn", "phonics": "s - a - d", "sentence": "A big hug helps when you feel sad.", "bgColor": "#E3F2FD", "iconEmoji": "😢"},
    {"id": "sleepy", "topicId": "feelings", "en": "Sleepy", "vi": "Buồn ngủ", "phonics": "slee - py", "sentence": "Little bear is sleepy at bedtime.", "bgColor": "#E8EAF6", "iconEmoji": "😴"},
    {"id": "excited", "topicId": "feelings", "en": "Excited", "vi": "Hào hứng", "phonics": "ex - ci - ted", "sentence": "I am excited for my birthday!", "bgColor": "#FCE4EC", "iconEmoji": "🤩"},
    {"id": "shy", "topicId": "feelings", "en": "Shy", "vi": "Ngại ngùng", "phonics": "sh - y", "sentence": "The little bunny feels a bit shy.", "bgColor": "#FFF0F5", "iconEmoji": "😳"},
    {"id": "proud", "topicId": "feelings", "en": "Proud", "vi": "Tự hào", "phonics": "pr - ou - d", "sentence": "Mom and Dad are proud of MiA!", "bgColor": "#FFF8E1", "iconEmoji": "🥰"},
    {"id": "surprised", "topicId": "feelings", "en": "Surprised", "vi": "Ngạc nhiên", "phonics": "sur - prised", "sentence": "What a surprised happy face!", "bgColor": "#E0F7FA", "iconEmoji": "😮"},
    {"id": "calm", "topicId": "feelings", "en": "Calm", "vi": "Bình tĩnh", "phonics": "c - al - m", "sentence": "Take a deep breath and feel calm.", "bgColor": "#E8F5E9", "iconEmoji": "😌"},
    {"id": "brave", "topicId": "feelings", "en": "Brave", "vi": "Dũng cảm", "phonics": "br - a - ve", "sentence": "You are a brave little superhero!", "bgColor": "#FFF3E0", "iconEmoji": "🦸"},
    {"id": "silly", "topicId": "feelings", "en": "Silly", "vi": "Tinh nghịch", "phonics": "sil - ly", "sentence": "Making a silly face makes us laugh!", "bgColor": "#F3E5F5", "iconEmoji": "😜"},

    # numbers (10)
    {"id": "one", "topicId": "numbers", "en": "One", "vi": "Số một", "phonics": "o - ne", "sentence": "I have one bright sun.", "bgColor": "#E3F2FD", "iconEmoji": "1️⃣"},
    {"id": "two", "topicId": "numbers", "en": "Two", "vi": "Số hai", "phonics": "t - wo", "sentence": "I have two little hands.", "bgColor": "#E8F5E9", "iconEmoji": "2️⃣"},
    {"id": "three", "topicId": "numbers", "en": "Three", "vi": "Số ba", "phonics": "th - ree", "sentence": "There are three cute ducks.", "bgColor": "#FFFDE7", "iconEmoji": "3️⃣"},
    {"id": "four", "topicId": "numbers", "en": "Four", "vi": "Số bốn", "phonics": "f - our", "sentence": "A car has four wheels.", "bgColor": "#FFF3E0", "iconEmoji": "4️⃣"},
    {"id": "five", "topicId": "numbers", "en": "Five", "vi": "Số năm", "phonics": "f - i - ve", "sentence": "Give me a high five!", "bgColor": "#FCE4EC", "iconEmoji": "5️⃣"},
    {"id": "six", "topicId": "numbers", "en": "Six", "vi": "Số sáu", "phonics": "s - i - x", "sentence": "I count six colorful balloons.", "bgColor": "#F3E5F5", "iconEmoji": "6️⃣"},
    {"id": "seven", "topicId": "numbers", "en": "Seven", "vi": "Số bảy", "phonics": "se - ven", "sentence": "A rainbow has seven colors.", "bgColor": "#E0F7FA", "iconEmoji": "7️⃣"},
    {"id": "eight", "topicId": "numbers", "en": "Eight", "vi": "Số tám", "phonics": "eigh - t", "sentence": "Eight little stars shine bright.", "bgColor": "#FFF8E1", "iconEmoji": "8️⃣"},
    {"id": "nine", "topicId": "numbers", "en": "Nine", "vi": "Số chín", "phonics": "n - i - ne", "sentence": "Nine pink flowers in the garden.", "bgColor": "#FCE4EC", "iconEmoji": "9️⃣"},
    {"id": "ten", "topicId": "numbers", "en": "Ten", "vi": "Số mười", "phonics": "t - e - n", "sentence": "I have ten little fingers!", "bgColor": "#E8EAF6", "iconEmoji": "🔟"},

    # jobs (10)
    {"id": "doctor", "topicId": "jobs", "en": "Doctor", "vi": "Bác sĩ", "phonics": "doc - tor", "sentence": "The kind doctor helps us stay well.", "bgColor": "#E3F2FD", "iconEmoji": "👩‍⚕️"},
    {"id": "chef", "topicId": "jobs", "en": "Chef", "vi": "Đầu bếp", "phonics": "ch - ef", "sentence": "The chef cooks yummy food.", "bgColor": "#FFF3E0", "iconEmoji": "👩‍🍳"},
    {"id": "police", "topicId": "jobs", "en": "Police", "vi": "Chú công an", "phonics": "po - lice", "sentence": "The police officer keeps us safe.", "bgColor": "#E8EAF6", "iconEmoji": "👮"},
    {"id": "firefighter", "topicId": "jobs", "en": "Firefighter", "vi": "Lính cứu hỏa", "phonics": "fire - figh - ter", "sentence": "The brave firefighter drives a red truck.", "bgColor": "#FFEBEE", "iconEmoji": "👩‍🚒"},
    {"id": "astronaut", "topicId": "jobs", "en": "Astronaut", "vi": "Phi hành gia", "phonics": "as - tro - naut", "sentence": "The astronaut flies to the moon!", "bgColor": "#EDE7F6", "iconEmoji": "👩‍🚀"},
    {"id": "artist", "topicId": "jobs", "en": "Artist", "vi": "Họa sĩ", "phonics": "ar - tist", "sentence": "The artist paints colorful pictures.", "bgColor": "#FCE4EC", "iconEmoji": "👩‍🎨"},
    {"id": "farmer", "topicId": "jobs", "en": "Farmer", "vi": "Bác nông dân", "phonics": "far - mer", "sentence": "The farmer grows fresh fruits.", "bgColor": "#E8F5E9", "iconEmoji": "👩‍🌾"},
    {"id": "pilot", "topicId": "jobs", "en": "Pilot", "vi": "Phi công", "phonics": "pi - lot", "sentence": "The pilot flies a big airplane.", "bgColor": "#E0F7FA", "iconEmoji": "👩‍✈️"},
    {"id": "singer", "topicId": "jobs", "en": "Singer", "vi": "Ca sĩ", "phonics": "sing - er", "sentence": "The happy singer sings a sweet song.", "bgColor": "#F3E5F5", "iconEmoji": "👩‍🎤"},
    {"id": "baker", "topicId": "jobs", "en": "Baker", "vi": "Thợ làm bánh", "phonics": "ba - ker", "sentence": "The baker makes warm birthday cakes.", "bgColor": "#FFF8E1", "iconEmoji": "🥐"},
]


def main() -> None:
    with open(LESSONS_PATH, "r", encoding="utf-8") as f:
        data = json.load(f)

    existing_topic_ids = {t["id"] for t in data["topics"]}
    for t in NEW_TOPICS:
        if t["id"] not in existing_topic_ids:
            data["topics"].append(t)

    existing_item_ids = {i["id"] for i in data["items"]}
    for item in NEW_ITEMS:
        if item["id"] not in existing_item_ids:
            item["audioEn"] = f"audio/en/{item['id']}.ogg"
            if not item["bgColor"].startswith("#"):
                item["bgColor"] = "#" + item["bgColor"]
            data["items"].append(item)

    for item in data["items"]:
        item["localImage"] = f"images/{item['id']}.webp"

    with open(LESSONS_PATH, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)

    print(f"Updated lessons.json: {len(data['topics'])} topics, {len(data['items'])} items.")


if __name__ == "__main__":
    main()
