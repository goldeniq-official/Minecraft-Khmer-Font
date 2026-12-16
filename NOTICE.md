# Third-party material and notices

The following material in this repository and its releases was **not** made by the author and is not covered by [LICENSE.md](LICENSE.md). It belongs to the owners named here and remains under its own licence. It is included only where its licence allows or for the purpose of analysis.

## Fonts

| Font | Who made it | Copyright notice in the font | Licence |
|---|---|---|---|
| **Kantumruy Pro** (Medium 1.002 and Regular) | Designed by **Tep Sovichet** and **Wei Huang** | Copyright 2022 The Kantumruy Project Authors (https://www.github.com/sovichet/kantumruy-pro) | SIL Open Font License 1.1 |
| **Battambang** (Regular and Bold 8.001) | Designed by **Danh Hong** | Copyright 2019 The Battambang Khmer Project Authors (https://github.com/danhhong/Battambang) | SIL Open Font License 1.1 |
| **Khmer OS Battambang** (1.10) | Designed by **Danh Hong**, with the Open Forum of Cambodia. "Khmer OS Battambang" is a trademark of Danh Hong. | Copyright 2007 Danh Hong | GNU LGPL (the font's name table says 2.1 or later; the licence file shipped with it is version 3) |

Where the files are:

| File | Licence text |
|---|---|
| `reference-code/khmer-text-mod/src/main/resources/assets/khmertext/font/kantumruypro-medium.ttf` (from github.com/googlefonts/kantumruy-pro at commit `dfca20d`; **also inside the released mod**, `khmer-text-<version>-mc26.4.jar`) | `ofl-kantumruypro.txt` beside it, also inside the jar |
| `reference-code/java-probe/fonts/compare-only/KantumruyPro-Regular.ttf` | `OFL-KantumruyPro.txt` beside it |
| `reference-code/java-probe/fonts/Battambang-Regular.ttf`, `Battambang-Bold.ttf` | `OFL-Battambang.txt` beside them |
| `reference-code/khmer-ttf-repro-pack/assets/minecraft/font/battambang-regular.ttf` | `reference-code/khmer-ttf-repro-pack/OFL-Battambang.txt` |
| `reference-code/java-probe/fonts/compare-only/KhmerOS_battambang.ttf` | `LGPL-KhmerOS.txt` beside it |

The fonts are redistributed unmodified. Khmer OS Battambang is included only for the comparison in [docs/06](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/06-font-selection-and-licensing.md) and is in no release file. The released language packs contain no font.

Anyone who uses one of these fonts, Mojang and Microsoft included, does so under the font's own licence. For the two fonts under the SIL Open Font License that means: they may be used, bundled and changed free of charge; the copyright notice and the licence text stay with them; and the font is not sold by itself.

## Minecraft material

- Minecraft's English text and the translation keys used in `translations/` and in the released language packs belong to Mojang. The Khmer text is the author's translation of it ([LICENSE.md](LICENSE.md)).
- `evidence/bedrock-1.26.65-glyph_17-rows-17B0-17DF-x3.png` is an excerpt of a Mojang asset, shown for analysis: `font/glyph_17.png` from `Content/data/resource_packs/vanilla/__brarchive/font.brarchive` of Bedrock Edition 1.26.65 for Windows, cropped to rows 11–13 of sixteen (U+17B0–17DF) and scaled three times with nearest-neighbour. Nothing else was changed.
- The in-game screenshots in `evidence/` (file names starting with `java-26.2-km_kh`, `java-26.2-khmer-`, `java-26.2-line-fit`, `java-26.4-`, `bedrock-1.26.65-km_KH` and `overview-`) show Minecraft's screens and world, which belong to Mojang, with this repository's Khmer text. They are included for analysis only.
- The released mod contains only the author's code, the Kantumruy Pro font with its licence, and these notices. It contains no Minecraft code; it changes the game's behaviour at run time through Fabric's Mixin system.
- The evidence image `java-26.2-khmer-before-after.png` draws Khmer with GNU Unifont glyphs, read at run time from the copy Minecraft downloads. GNU Unifont, by Roman Czyborra, Paul Hardy and contributors, is licensed under the SIL OFL 1.1 and the GNU GPL with the font embedding exception.
- No Minecraft program files, libraries or other assets are included. `reference-code/java-probe/Fetch.java` downloads the libraries it needs from Mojang's and Maven Central's public servers at run time and checks each file's SHA-1.

## Libraries used at run time (not included)

The mod adds no library of its own: it calls the ones Minecraft: Java Edition 26.4 ships. The probe programs download the versions of Java Edition 26.2.

| Library | Version in 26.4 | Version used by the probe (26.2) | Licence |
|---|---|---|---|
| LWJGL (core and FreeType bindings) | 3.4.3 (Mojang's build) | 3.4.1 | BSD 3-Clause |
| LWJGL HarfBuzz bindings | not used | 3.4.1 | BSD 3-Clause |
| FreeType (inside Mojang's `lwjgl-freetype` natives) | 3.4.3-mojang-2.15.0 | 3.4.1-mojang-2.15.0.3 | FreeType Licence (FTL) |
| HarfBuzz (inside the same natives) | 14.4.0 | 14.4.0 | Old MIT |
| ICU4J | 78.3 | 78.3 | Unicode Licence v3 |

## Build tools (not included, except the Gradle wrapper)

| Tool | Licence |
|---|---|
| Gradle wrapper 9.9.4 (`reference-code/khmer-text-mod/gradlew`, `gradlew.bat`, `gradle/wrapper/`) | Apache License 2.0 |
| Fabric Loader 0.20.1 (downloaded by the build; players install it) | Apache License 2.0 |
| Fabric Loom 1.20.2 (Gradle plugin, downloaded by the build) | MIT |
| Fabric API 0.169.4 (in-game test only) | Apache License 2.0 |
| Sponge Mixin and MixinExtras (provided by Fabric Loader at run time) | MIT |
| JUnit Jupiter 6.1.3 (unit tests only) | Eclipse Public License 2.0 |

## Trademarks

Minecraft is a trademark of Mojang Synergies AB. Microsoft, Xbox, Windows and other names are trademarks of their owners. This repository is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft.
