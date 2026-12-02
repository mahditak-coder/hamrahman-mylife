#!/usr/bin/env python3
"""تولید گزارش ممیزی صفحات از سورس واقعی —طراحی فقط با شواهد سورس."""
import os, re, xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MANIFEST = os.path.join(ROOT, "AndroidManifest.xml")
OUT = os.path.join(ROOT, "docs", "PAGE_AUDIT.md")

tree = ET.parse(MANIFEST)
acts = [e.attrib['{http://schemas.android.com/apk/res/android}name']
        for e in tree.findall('.//activity')]
java_root = os.path.join(ROOT, "java", "com", "hamrahman", "mylife", "ui")

rows = []
for name in acts:
    short = name.split('.')[-1]
    p = os.path.join(java_root, short + '.java')
    if not os.path.exists(p):
        rows.append((short, "NOT_FOUND", "", "", ""))
        continue
    s = open(p, encoding="utf-8").read()
    themed = "YES" if "setThemedPage(" in s or "setContentView(" in s else "NO"
    ui_card = "YES" if ("Ui.card(" in s or "Ui.glass(" in s) else "NO"
    visual = "YES" if "new VisualView(" in s else "NO — جایگزین Native"
    readable = "NO" if re.search(r'Ui\.(?:tv|text)\([^\n]*?,\s*(?:9|10|11)(?:\.5)?f?,', s) else "YES"
    rows.append((short, themed, ui_card, visual, readable))

with open(OUT, "w", encoding="utf-8") as f:
    f.write("# ممیزی واقعی صفحات — 2.5.0\n\n")
    f.write("| Activity | صفحهٔ مشترک | کارت مرکزی | VisualView | متنها ≥12sp |\n|---|---|---|---|---|\n")
    for r in rows:
        f.write("| `%s` | %s | %s | %s | %s |\n" % r)
    f.write("\nجمع صفحات: **%d**\n" % len(rows))
print("audited", len(rows), "activities ->", OUT)
