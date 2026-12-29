"""Makes the release files in dist/: the mod, both language packs, SHA256SUMS and the release notes.

python -X utf8 .github/package.py [v2.0.0]     after ./gradlew build in reference-code/khmer-text-mod

The version is mod_version in gradle.properties. The run stops if any other file, or the given tag, disagrees.
The zips are the same byte for byte on every run.

Copyright (c) 2026 Chhit Sungchhay (GoldenIQ). All rights reserved; see LICENSE.md in the repository root.
"""
import hashlib
import json
import pathlib
import re
import shutil
import sys
import zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
MOD = ROOT / "reference-code/khmer-text-mod"
OUT = ROOT / "dist"


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


def same(what, found):
    if found != version:
        sys.exit(f"{what} says {found}, gradle.properties says {version}")


def pack(name, folder):
    files = {p.relative_to(ROOT / folder).as_posix(): p for p in sorted((ROOT / folder).rglob("*")) if p.is_file()}
    files |= {n: ROOT / n for n in ("LICENSE.md", "NOTICE.md")}
    with zipfile.ZipFile(OUT / name, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for inside, path in files.items():
            data = path.read_bytes()
            if path.suffix in (".json", ".mcmeta"):
                json.loads(data)
            info = zipfile.ZipInfo(inside, (2026, 1, 1, 0, 0, 0))
            info.compress_type, info.create_system, info.external_attr = zipfile.ZIP_DEFLATED, 3, 0o644 << 16
            z.writestr(info, data)


props = dict(line.split("=", 1) for line in (MOD / "gradle.properties").read_text().split("\n") if "=" in line)
version, game = props["mod_version"].strip(), props["minecraft_version"].strip()
if len(sys.argv) > 1:
    same("the tag", sys.argv[1].removeprefix("v"))
same("CITATION.cff", re.search(r'^version: "(.+)"', read("CITATION.cff"), re.M)[1])
bedrock = json.loads(read("translations/bedrock/resource-pack/manifest.json"))
for part in (bedrock["header"], *bedrock["modules"]):
    same("the Bedrock manifest", ".".join(map(str, part["version"])))
news = re.search(r"^## (\S+) \(.*?\)\n(.*?)(?=^## |\Z)", read("CHANGELOG.md"), re.M | re.S)
same("CHANGELOG.md", news[1])

shutil.rmtree(OUT, ignore_errors=True)
OUT.mkdir()
shutil.copy(MOD / f"build/libs/khmer-text-{version}-mc{game}.jar", OUT)
pack(f"khmer-language-java-{version}.zip", "translations/java/resource-pack")
pack(f"khmer-language-bedrock-{version}.mcpack", "translations/bedrock/resource-pack")
sums = "".join(f"{hashlib.sha256(p.read_bytes()).hexdigest()}  {p.name}\n" for p in sorted(OUT.iterdir()))
(OUT / "SHA256SUMS").write_text(sums, newline="\n")

# links in the changelog are relative to the repository; on the release page they must be whole
home = "https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/v" + version + "/"
changes = re.sub(r"\]\((?!https?:)", "](" + home, news[2].strip())
notes = read(".github/release-notes.md").replace("{version}", version).replace("{game}", game).replace("{home}", home)
(ROOT / "dist-notes.md").write_text(notes.replace("{changes}", changes), encoding="utf-8", newline="\n")
print(sums, end="")
