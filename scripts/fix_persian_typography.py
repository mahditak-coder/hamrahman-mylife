#!/usr/bin/env python3
"""اصلاح واقعی نگارش فارسی: نیمفاصله، کلمات چسبیده و واژگان یکسان."""
import os, re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
Z = "\u200c"
COMPOUNDS = {
    "جستوجو": "جستجو",
    "عادتها": "عادت" + Z + "ها", "عادتهای": "عادت" + Z + "های",
    "یادداشتها": "یادداشت" + Z + "ها", "یادداشتهای": "یادداشت" + Z + "های",
    "مهمترین": "مهم" + Z + "ترین", "برنامهریزی": "برنامه" + Z + "ریزی",
    "برنامهریز": "برنامه" + Z + "ریز", "کممصرف": "کم" + Z + "مصرف",
    "بهروزرسانی": "به" + Z + "روزرسانی", "پشتیبانگیری": "پشتیبان" + Z + "گیری",
    "زمانبندی": "زمان" + Z + "بندی", "زمانبند": "زمان" + Z + "بند",
    "پسزمینه": "پس" + Z + "زمینه", "پیشفرض": "پیش" + Z + "فرض",
    "غیرفعال": "غیر" + Z + "فعال", "غیرمجاز": "غیر" + Z + "مجاز",
    "همزمان": "هم" + Z + "زمان", "بازنویسی": "باز" + Z + "نویسی",
    "تکمیلشده": "تکمیل" + Z + "شده", "تبدیلشده": "تبدیل" + Z + "شده",
    "ثبتشده": "ثبت" + Z + "شده", "ذخیرهشده": "ذخیره" + Z + "شده",
    "انجامشده": "انجام" + Z + "شده", "عقبافتاده": "عقب" + Z + "افتاده",
    "بیشازحد": "بیش از حد", "پرداختنشده": "پرداخت نشده",
}
PLURALS = ["ها", "های"]
EXT = (".java", ".js", ".html", ".css", ".md")

def fix(text):
    for a, b in COMPOUNDS.items():
        text = text.replace(a, b)
    for suf in PLURALS:
        pattern = r'([\u0600-\u06FF])(' + suf + r')(\b)'
        text = re.sub(pattern, lambda m: m.group(1) + Z + m.group(2) + m.group(3), text)
    return text

changed = 0
for dp, _, fs in os.walk(ROOT):
    if any(p in dp for p in (".git", "build", "artifacts", "tests/jvm/out")):
        continue
    for f in fs:
        if not f.endswith(EXT):
            continue
        p = os.path.join(dp, f)
        s = open(p, encoding="utf-8").read()
        n = fix(s)
        if n != s:
            open(p, "w", encoding="utf-8").write(n)
            changed += 1
print("files fixed:", changed)
