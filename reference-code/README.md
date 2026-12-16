# Reference code

Small, standalone programs that reproduce the findings in [02](../docs/02-java-root-cause.md) and [06](../docs/06-font-selection-and-licensing.md) with Minecraft's own libraries, a resource pack, and a mod that draws Khmer correctly in the game. Mojang may use any of it under [LICENSE.md](../LICENSE.md) §3; the part written to be reused is the mod's `KhmerFont`, `KhmerClusters` and `KhmerLines`, which have no Minecraft imports.

| Folder | What it is |
|---|---|
| `java-probe/` | Five single-file Java programs: `Fetch`, `KhmerProbe`, `FontCompare`, `LineFit`, `OreSize` |
| `khmer-ttf-repro-pack/` | Resource pack that adds Battambang as a TTF provider, to see that even a proper Khmer font is drawn unshaped |
| [khmer-text-mod/](khmer-text-mod/README.md) | A small Fabric mod for Java Edition 26.4 that draws Khmer correctly in the game today, with the game's own HarfBuzz, FreeType and ICU: source, unit tests and an in-game test |
| [mazer-client-mod-poc.md](mazer-client-mod-poc.md) | How the author's Mazer Client Mod renders Khmer today (a working proof, not a design proposal) |

## Requirements of the probe

The probe stays on the libraries of Java Edition 26.2, so that its output can be compared with the published evidence. Java Edition 26.4 is covered by the mod's tests.

- A JDK, version 21 or newer (tested with OpenJDK 21.0.12 and run with `java File.java`, no build tool).
- Internet access once, for `Fetch`.
- Tested on Windows x64. `Fetch` detects the operating system and also has pinned natives for Windows ARM64, Linux x64, macOS x64 and macOS ARM64, taken from Minecraft's version manifest (not run on those systems for this repository).

## Run

```
cd java-probe
java Fetch.java
java -Dstdout.encoding=UTF-8 -cp "lib/*" KhmerProbe.java [path/to/unifont.zip]
java -Dstdout.encoding=UTF-8 -cp "lib/*" FontCompare.java
```

1. `Fetch` downloads into `lib/`, from `libraries.minecraft.net` and Maven Central, exactly the jars Minecraft 26.2 lists (ICU4J 78.3, LWJGL 3.4.1 core, Mojang's `lwjgl-freetype 3.4.1-mojang-2.15.0.3` and its natives), plus `lwjgl-harfbuzz 3.4.1` (Java classes only). Every file is checked against a pinned SHA-1, and the run stops on any mismatch. Nothing from Minecraft is included in this repository.
2. `KhmerProbe` binds LWJGL's HarfBuzz classes to the FreeType library from Minecraft's natives (`Configuration.HARFBUZZ_LIBRARY_NAME.set("freetype")`), prints the HarfBuzz version (14.4.0), and shapes eight Khmer samples with Battambang. It writes:
   - `output/khmer-before-after.png`: per sample, the Unifont row (what vanilla draws by default; pass the path to Minecraft's `unifont.zip` asset if it is not at the default `.minecraft` location), the one-glyph-per-code-point row (what vanilla does with any TTF font), and the HarfBuzz row (correct);
   - `output/shaping-report.md`: glyph ids, clusters and positions for each sample; the count of glyphs reachable through the cmap (203 of 360); and line breaks found by vanilla's rule (1) versus ICU (17) in a test sentence.
3. `FontCompare` shapes the same text with the three candidate fonts (itemized by script, so mixed Latin and Khmer lines are shaped correctly) and writes `output/font-compare.png` and `.md`: coverage, missing characters and ink height for each font.
4. `java -Dstdout.encoding=UTF-8 LineFit.java ../../translations/java/km_kh.json fonts/Battambang-Regular.ttf fonts/compare-only/KantumruyPro-Regular.ttf` needs no libraries. It measures how far each font's Khmer reaches above and below the baseline over every Khmer word of the Java translation ([06 §7](../docs/06-font-selection-and-licensing.md)).
5. `java OreSize.java <screenshot> <Minecraft-Seven .otf> <Noto Sans Khmer Medium .ttf> <out.png>` draws Bedrock's Ore UI text today and with Khmer 15 % and 30 % larger ([04 §4](../docs/04-bedrock-assessment.md)). It needs the original 2560 × 1459 Create New World screenshot, which is not included, and Bedrock's `data/gui/dist/hbui/fonts/Minecraft-Seven-*.otf`.

Expected console output of `KhmerProbe`:

```
HarfBuzz 14.4.0 (from Minecraft's FreeType native)
glyphs: 360, reachable via cmap: 203
line breaks: vanilla 1, ICU 17
wrote output/khmer-before-after.png and output/shaping-report.md
```

## The resource packs

Two Java Edition packs, for pack formats 88 to 104 (Java Edition 26.2 to 26.4). The Bedrock test pack is in [translations/bedrock/resource-pack/](../translations/bedrock/resource-pack/).

- `khmer-ttf-repro-pack/` adds Battambang as a TrueType font provider, to show that even a complete Khmer text font is drawn unshaped.
- [`translations/java/resource-pack/`](../translations/java/resource-pack/) adds the Khmer language with every string translated.

Copy a pack folder into `.minecraft/resourcepacks/`, enable it, and for the language pack choose ខ្មែរ (កម្ពុជា) in Options › Language. Both packs were loaded in Java Edition 26.2 on 8 December 2026 ([02 §6](../docs/02-java-root-cause.md)), and the language pack in 26.4 on 17 December 2026. To see Khmer drawn correctly, add the [Khmer Text mod](khmer-text-mod/README.md).

## Third-party files

The fonts and the libraries that `Fetch` downloads keep their own licences. They are listed in [NOTICE.md](../NOTICE.md). The programs in `java-probe/` are covered by [LICENSE.md](../LICENSE.md).

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
