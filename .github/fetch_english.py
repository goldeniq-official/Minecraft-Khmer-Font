"""Saves a Java Edition version's en_us.json, read from the client jar on Mojang's own server (SHA-1 checked).

python .github/fetch_english.py 26.4 en_us.json

Copyright (c) 2026 Chhit Sungchhay (GoldenIQ). All rights reserved; see LICENSE.md in the repository root.
"""
import hashlib
import io
import json
import pathlib
import sys
import urllib.request
import zipfile


def get(url, sha1=None):
    data = urllib.request.urlopen(url, timeout=120).read()
    if sha1 and hashlib.sha1(data).hexdigest() != sha1:
        sys.exit("wrong SHA-1: " + url)
    return data


wanted, out = sys.argv[1:]
index = json.loads(get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
entry = next(v for v in index["versions"] if v["id"] == wanted)
client = json.loads(get(entry["url"], entry["sha1"]))["downloads"]["client"]
jar = zipfile.ZipFile(io.BytesIO(get(client["url"], client["sha1"])))
pathlib.Path(out).write_bytes(jar.read("assets/minecraft/lang/en_us.json"))
