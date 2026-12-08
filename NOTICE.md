# Third-party material and notices

The following material in this repository is not covered by [LICENSE.md](LICENSE.md). It remains under its own licence or belongs to its owner, and it is included only where its licence allows or for the purpose of analysis.

## Fonts

| File | Owner | Licence | Licence text |
|---|---|---|---|
| `reference-code/java-probe/fonts/Battambang-Regular.ttf`, `Battambang-Bold.ttf`, `reference-code/khmer-ttf-repro-pack/assets/minecraft/font/battambang-regular.ttf` | The Battambang Khmer Project Authors (Danh Hong), https://github.com/danhhong/Battambang | SIL Open Font License 1.1 | `reference-code/java-probe/fonts/OFL-Battambang.txt`, `reference-code/khmer-ttf-repro-pack/OFL-Battambang.txt` |
| `reference-code/java-probe/fonts/compare-only/KantumruyPro-Regular.ttf` | The Kantumruy Project Authors | SIL Open Font License 1.1 | `reference-code/java-probe/fonts/compare-only/OFL-KantumruyPro.txt` |
| `reference-code/java-probe/fonts/compare-only/KhmerOS_battambang.ttf` | Danh Hong and the Open Forum of Cambodia. "Khmer OS Battambang" is a trademark of Danh Hong. | GNU LGPL (the font's name table says 2.1 or later; the licence file shipped with it is version 3) | `reference-code/java-probe/fonts/compare-only/LGPL-KhmerOS.txt` |

The fonts are redistributed unmodified. Khmer OS Battambang and Kantumruy Pro are included only for the comparison in [docs/06](docs/06-font-selection-and-licensing.md).

## Minecraft material

- Minecraft's English text and the translation keys used in `translations/` belong to Mojang. The Khmer translations are offered to Mojang under section 3 of [LICENSE.md](LICENSE.md).
- `evidence/bedrock-1.26.65-glyph_17-rows-17B0-17DF-x3.png` is an excerpt of a Mojang asset, shown for analysis: `font/glyph_17.png` from `Content/data/resource_packs/vanilla/__brarchive/font.brarchive` of Bedrock Edition 1.26.65 for Windows, cropped to rows 11–13 of sixteen (U+17B0–17DF) and scaled three times with nearest-neighbour. Nothing else was changed.
- The four in-game screenshots in `evidence/` (`java-26.2-km_kh-*.png`, `bedrock-1.26.65-km_KH-*.png`) show Minecraft's screens, which belong to Mojang, with this repository's Khmer text. They are included for analysis only.
- The evidence images draw Khmer with GNU Unifont glyphs, read at run time from the copy Minecraft downloads; GNU Unifont is licensed under the SIL OFL 1.1 and the GNU GPL with the font embedding exception.
- No Minecraft program files, libraries or other assets are included. `reference-code/java-probe/Fetch.java` downloads the libraries it needs from Mojang's and Maven Central's public servers at run time and checks each file's SHA-1.

## Libraries used at run time (downloaded, not included)

| Library | Licence |
|---|---|
| LWJGL 3.4.1 (core, FreeType bindings, HarfBuzz bindings) | BSD 3-Clause |
| FreeType (inside Mojang's `lwjgl-freetype` natives) | FreeType Licence (FTL) |
| HarfBuzz 14.4.0 (inside the same natives) | Old MIT |
| ICU4J 78.3 | Unicode Licence v3 |

## Trademarks

Minecraft is a trademark of Mojang Synergies AB. Microsoft, Xbox, Windows and other names are trademarks of their owners. This repository is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft.
