#!/usr/bin/env python3
"""استخراج تمام رشتههای فارسی قابل مشاهده از سورس Android."""
import os, re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "docs", "PERSIAN_STRINGS.md")
JAVA = os.path.join(ROOT, "java")
PERSIAN = re.compile(r'[\u0600-\u06FF]')
LITERAL = re.compile(r'"((?:[^"\\]|\\.)*)"')

rows = []
for dp, _, fs in os.walk(JAVA):
    for f in sorted(fs):
        if not f.endswith(".java"):
            continue
        p = os.path.join(dp, f)
        rel = os.path.relpath(p, ROOT)
        for n, line in enumerate(open(p, encoding="utf-8").read().splitlines(), 1):
            for m in LITERAL.finditer(line):
                s = m.group(1)
                if PERSIAN.search(s):
                    rows.append((rel, n, s))

os.makedirs(os.path.dirname(OUT), exist_ok=True)
with open(OUT, "w", encoding="utf-8") as f:
    f.write("# فهرست متنهای فارسی قابل مشاهده\n\n")
    f.write("تعداد رشتهها: **%d**\n\n" % len(rows))
    f.write("| فایل | خط | متن |\n|---|---:|---|\n")
    for rel, n, s in rows:
        safe = s.replace("|", "\\|").replace("\n", " ")
        f.write("| `%s` | %d | `%s` |\n" % (rel, n, safe))
print("extracted", len(rows), "strings ->", OUT)
