"""Checks a Khmer Minecraft language file against the game's English file.

Usage:
  python -X utf8 check_km_lang.py KHMER ENGLISH          check a translation
  python -X utf8 check_km_lang.py --diff OLD_EN NEW_EN    list keys added, changed or removed between two English files

KHMER and ENGLISH are Java Edition JSON files (km_kh.json, en_us.json) or Bedrock Edition .lang files
(km_KH.lang, en_US.lang). en_us.json is in the Java Edition client jar at assets/minecraft/lang/;
en_US.lang is in each Bedrock resource pack's texts/ folder.

Errors (exit code 1):
  E1  key not in the English file (typo or removed key)
  E2  placeholders differ: %s %d %f %1$s %% and Bedrock %1 %2 (the game would crash or show the wrong value)
  E3  value is empty
  E4  formatting codes (§a, §l ...), icons (:_gamepad_..:), line breaks (\\n) or ~ differ in number
Warnings:
  W1  value identical to English (fine for names, brands and codes)
  W2  COENG (U+17D2) not followed by a consonant (broken subscript)
  W3  dependent vowel or sign with no base consonant (shows a dotted circle)
  W4  U+200B ZERO WIDTH SPACE typed by the translator (line breaking is the engine's job)
  W5  Khmer sentence ending with ASCII ':' or '.' ("..." is allowed)
Info:
  keys of the English file that have no Khmer value

Copyright (c) 2026 Chhit Sungchhay (GoldenIQ). All rights reserved; see LICENSE.md in the repository root.
"""
import collections
import json
import re
import sys

PLACEHOLDER = re.compile(r"%(?:\d+\$)?[sdf]|%%|%\d+(?![\d$])")
TOKEN = re.compile(r"§.|:_[A-Za-z0-9_]+:|\\n|\n|~")
KEEP = {"Minecraft Realms", "VSync", "%s", "Wither"}


def load(path):
    if path.endswith(".json"):
        return json.load(open(path, encoding="utf-8-sig"))
    data = {}
    for line in open(path, encoding="utf-8-sig"):
        line = line.rstrip("\r\n")
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        data[key.strip()] = value.split("\t#", 1)[0].rstrip("\t")
    return data


def is_khmer(c):
    return "ក" <= c <= "៿" or "᧠" <= c <= "᧿"


def is_consonant(c):
    return "ក" <= c <= "អ"


def is_dependent(c):
    return "ា" <= c <= "៑" or c in "៓៝"


def placeholders(s):
    # A plain %s may become %1$s when the word order changes; compare types and count.
    return sorted(re.sub(r"\d+\$", "", p) if p != "%%" else p for p in PLACEHOLDER.findall(s))


def check(km_path, en_path):
    km, en = load(km_path), load(en_path)
    errors = warnings = 0
    for key, value in km.items():
        if key.startswith("language."):
            continue
        problems = []
        if key not in en:
            problems.append(("E1", "key not in the English file"))
        else:
            if placeholders(value) != placeholders(en[key]):
                problems.append(("E2", f"placeholders {PLACEHOLDER.findall(value)} != English {PLACEHOLDER.findall(en[key])}"))
            if collections.Counter(TOKEN.findall(value)) != collections.Counter(TOKEN.findall(en[key])):
                problems.append(("E4", "formatting codes, icons or line breaks differ from English"))
            if value == en[key] and value not in KEEP and any(c.isalpha() for c in value):
                problems.append(("W1", "identical to English"))
        if not value.strip() and en.get(key, "x").strip():
            problems.append(("E3", "empty"))
        for i, c in enumerate(value):
            if c == "្" and (i + 1 >= len(value) or not is_consonant(value[i + 1])):
                problems.append(("W2", f"COENG at {i} not followed by a consonant"))
            if is_dependent(c) and (i == 0 or not is_khmer(value[i - 1])):
                problems.append(("W3", f"mark U+{ord(c):04X} at {i} has no base"))
        if "​" in value:
            problems.append(("W4", "contains U+200B ZERO WIDTH SPACE"))
        stripped = value.rstrip()
        if (stripped and stripped[-1] in ":." and not stripped.endswith("...")
                and any(is_khmer(c) for c in stripped[-4:-1])):
            problems.append(("W5", f"ends with ASCII '{stripped[-1]}' after Khmer"))
        for code, msg in problems:
            print(f"{code}  {key}: {msg}")
            if code.startswith("E"):
                errors += 1
            else:
                warnings += 1
    missing = [k for k in en if k not in km and not k.startswith("language.")]
    print(f"\n{len(km)} keys checked: {errors} error(s), {warnings} warning(s); "
          f"{len(missing)} English key(s) without Khmer")
    return 1 if errors else 0


def diff(old_path, new_path):
    old, new = load(old_path), load(new_path)
    for key in new:
        if key not in old:
            print(f"added    {key}")
        elif old[key] != new[key]:
            print(f"changed  {key}")
    for key in old:
        if key not in new:
            print(f"removed  {key}")
    return 0


def _self_test():
    assert placeholders("%1$s ក %2$s") == placeholders("%s and %s")
    assert placeholders("%1 ក") == ["%1"]
    assert placeholders("ក %d") != placeholders("%s")
    assert collections.Counter(TOKEN.findall("§aក§r\\n")) == collections.Counter(TOKEN.findall("§aA\\n§r"))
    assert is_dependent("ា") and not is_dependent("ក")


if __name__ == "__main__":
    _self_test()
    if len(sys.argv) == 4 and sys.argv[1] == "--diff":
        sys.exit(diff(sys.argv[2], sys.argv[3]))
    if len(sys.argv) != 3:
        print(__doc__)
        sys.exit(2)
    sys.exit(check(sys.argv[1], sys.argv[2]))
