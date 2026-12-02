#!/usr/bin/env python3
"""محاسبهٔ واقعی WCAG contrast بر اساس Design Tokenهای سینکشده."""
import os, re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CSS = os.path.join(ROOT, "assets", "visual", "tokens.css")
OUT = os.path.join(ROOT, "docs", "CONTRAST.md")
tokens = dict(re.findall(r'--hm-([\w-]+):\s*(#[0-9A-Fa-f]{6})\s*;', open(CSS).read()))

def rgb(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i+2], 16) / 255 for i in (0, 2, 4))

def lum(h):
    def lin(c):
        return c / 12.92 if c <= 0.03928 else ((c + 0.055) / 1.055) ** 2.4
    r, g, b = rgb(h)
    return 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b)

def ratio(a, b):
    x, y = lum(a), lum(b)
    return (max(x, y) + 0.05) / (min(x, y) + 0.05)

pairs = [
    ("light", "متن عادی", "light-text", "light-bg", 4.5),
    ("light", "متن کمرنگ", "light-muted", "light-bg", 4.5),
    ("light", "متن روی کارت", "light-text", "light-card", 4.5),
    ("light", "توضیح روی کارت", "light-muted", "light-card", 4.5),
    ("light", "رنگ تأکیدی", "light-accent", "light-card", 4.5),
    ("light", "متن سفید روی تأکیدی", "light-card", "light-accent", 4.5),
    ("light", "موفقیت", "light-ok", "light-card", 4.5),
    ("light", "هشدار", "light-warn", "light-card", 4.5),
    ("light", "خطا", "light-danger", "light-card", 4.5),
    ("light", "تأکیدی روی Chip", "light-accent", "light-chip", 4.5),
    ("dark", "متن عادی", "dark-text", "dark-bg", 4.5),
    ("dark", "متن کمرنگ", "dark-muted", "dark-bg", 4.5),
    ("dark", "متن روی کارت", "dark-text", "dark-card", 4.5),
    ("dark", "توضیح روی کارت", "dark-muted", "dark-card", 4.5),
    ("dark", "رنگ تأکیدی", "dark-accent", "dark-card", 4.5),
    ("dark", "موفقیت", "dark-ok", "dark-card", 4.5),
    ("dark", "هشدار", "dark-warn", "dark-card", 4.5),
    ("dark", "خطا", "dark-danger", "dark-card", 4.5),
]

rows, fails = [], 0
for theme, label, fg, bg, need in pairs:
    a, b = tokens[fg], tokens[bg]
    r = ratio(a, b)
    ok = r >= need
    if not ok: fails += 1
    rows.append((theme, label, a, b, r, ok, need))

os.makedirs(os.path.dirname(OUT), exist_ok=True)
with open(OUT, "w", encoding="utf-8") as f:
    f.write("# نتایج واقعی کنتراست WCAG\n\n")
    f.write("| تم | مورد | رنگ متن | رنگ زمینه | نسبت | حد | نتیجه |\n|---|---|---|---|---:|---:|---|\n")
    for th, label, a, b, r, ok, need in rows:
        f.write("| %s | %s | `%s` | `%s` | %.2f:1 | %.1f:1 | %s |\n" %
                (th, label, a, b, r, need, "PASS" if ok else "FAIL"))
    f.write("\nجمع: **%d PASS / %d FAIL**\n" % (len(rows) - fails, fails))
print("contrast", len(rows) - fails, "PASS /", fails, "FAIL ->", OUT)
if fails:
    raise SystemExit(1)
