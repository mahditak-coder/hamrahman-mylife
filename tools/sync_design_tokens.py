#!/usr/bin/env python3
"""تولید CSS tokenها از منبع Java تا Native و WebView همسان بمانند."""
import os, re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "java", "com", "hamrahman", "mylife", "core", "DesignTokens.java")
OUT = os.path.join(ROOT, "assets", "visual", "tokens.css")

text = open(SRC, encoding="utf-8").read()
tokens = dict(re.findall(r'public static final (?:String|int|float) (\w+)\s*=\s*("[^"]+"|[0-9.]+f?);', text))
colors = {k: v.strip('"') for k, v in tokens.items() if v.startswith('"')}
nums = {k: v for k, v in tokens.items() if not v.startswith('"')}

lines = [":root {"]
for k, v in colors.items():
    lines.append("  --hm-%s: %s;" % (k.lower().replace('_', '-'), v))
for k, v in nums.items():
    val = v[:-1] + "px" if v.endswith("f") else v
    lines.append("  --hm-%s: %s;" % (k.lower().replace('_', '-'), val))
lines.append("}")
open(OUT, "w", encoding="utf-8").write("\n".join(lines) + "\n")
print("synced", len(tokens), "tokens ->", OUT)
