# Claims and evidence

Every factual claim in this report, how it was established, where the evidence is, and what it does not show. Builds: Minecraft: Java Edition 26.2 and Bedrock Edition 1.26.65 (package 1.26.6501.0) on Windows 11 x64, examined between 5 October and 8 December 2026.

| # | Claim | Method | Evidence | Limits |
|---|---|---|---|---|
| C1 | Java Edition draws one glyph per code point and advances the pen per code point. | Reading `Font.PreparedTextBuilder.accept` in the 26.2 client bytecode | [02 §2.1](02-java-root-cause.md); [evidence image](../evidence/java-26.2-khmer-before-after.png), yellow and red rows | Behaviour read from code; the red row is drawn by the probe in the same way, not captured from the game |
| C2 | 152 of Battambang's 360 glyphs are produced only by OpenType substitution and cannot be drawn by `TrueTypeGlyphProvider`. | `cmap` walk in `KhmerProbe`; GSUB outputs counted with fontTools | [shaping-report.md](../reference-code/java-probe/output/shaping-report.md); [02 §2.2](02-java-root-cause.md) | Counts are for Battambang 8.001 and Kantumruy Pro only |
| C3 | The 26.2 FreeType natives contain HarfBuzz 14.4.0 and export its API. | `hb_version_string()` called through the natives (Windows x64); export tables listed for Linux x64 and macOS arm64 | [02 §5](02-java-root-cause.md); `KhmerProbe` console output | Called on Windows x64 only; Mojang's build configuration may change |
| C4 | Shaping through these natives renders the eight test words correctly. | `KhmerProbe` with `lwjgl-harfbuzz` 3.4.1 bound to the natives; output inspected by a native Khmer reader | [evidence image](../evidence/java-26.2-khmer-before-after.png), green rows; rerun gives a byte-identical file (SHA-256 in [evidence/README.md](../evidence/README.md)) | Eight words, one font, one size, outside the game |
| C5 | A mixed Latin and Khmer line shaped as a single run leaves the Khmer unshaped. | Earlier `FontCompare` version | [evidence image](../evidence/mixed-script-line-shaped-as-one-run-WRONG.png) | Shows why runs must be split by script |
| C6 | ICU4J 78.3 in Java 26.2 finds 17 line-break opportunities in the test sentence; Minecraft's rule finds 1. | `KhmerProbe` line-break section | [shaping-report.md](../reference-code/java-probe/output/shaping-report.md) | One sentence |
| C7 | ICU grapheme clusters equal Khmer syllables (for example ស្ត្រី is one cluster). | ICU4J 78.3 `BreakIterator.getCharacterInstance` | [05 §4](05-khmer-script-primer.md) | Checked on the listed words |
| C8 | Java Edition 26.2 has 144 languages and no `km_kh`; Bedrock 1.26.65 has 29 and no `km_KH`. | Asset index; `texts/languages.json` | [01 §2](01-executive-summary.md), [04 §1](04-bedrock-assessment.md) | – |
| C9 | Java Edition 26.2's `en_us.json` has 8,123 keys; Thai is 95.5 % translated, Hindi 84.4 %, Tamil 73.6 %, Kannada 68.8 %. | Counting keys in the language files shipped with 26.2 | `assets/minecraft/lang/*.json` of 26.2 | Percentages of keys, not of words |
| C10 | Bedrock contains a Khmer bitmap page with dependent vowels drawn on dotted circles. | Extraction from `font.brarchive` | [evidence excerpt](../evidence/bedrock-1.26.65-glyph_17-rows-17B0-17DF-x3.png) | How the game uses the page was not tested |
| C11 | Bedrock's `RenoirCore` contains HarfBuzz symbols; `data/icu/full.dat` contains the Khmer break dictionary. | Symbol and string search | [04 §3](04-bedrock-assessment.md), [04 §5](04-bedrock-assessment.md) | Presence only; use for Khmer unknown |
| C12 | Battambang is under the SIL OFL 1.1 with no Reserved Font Name; Khmer OS Battambang is LGPL and its name is a declared trademark. | Font `name` tables and licence files | [06](06-font-selection-and-licensing.md) | Not legal advice |
| C13 | Mazer Client Mod renders shaped Khmer in game (1.21.9–26.3) and left its English screens pixel-identical (0 differing pixels). | The mod's tests and pixel comparison | [mazer-client-mod-poc.md](../reference-code/mazer-client-mod-poc.md) | Applies to the mod's own implementation, not to a Mojang implementation |
| C14 | The Khmer translation files cover every key (8,123 Java, 22,639 Bedrock) and pass the mechanical checks against the English files with 0 errors (placeholders, formatting codes, broken subscripts). | `check_km_lang.py` and the per-batch checker | [translations/qa-report.md](../translations/qa-report.md) | Mechanical checks do not establish translation quality; see the review status per string |
| C15 | Cambodia: 17.9 million people (October 2025); 12.0 million internet users at the end of 2025. About 17 million first-language Khmer speakers. | Published statistics | [SOURCES.md](../SOURCES.md) | Third-party figures |
| C16 | The test resource packs load in the game and show the expected result. | Not yet established | [reference-code/](../reference-code/README.md), [translations/](../translations/README.md) | The Java packs follow the 26.2 formats and the Bedrock pack follows the documented custom-language files, but none has been loaded in the game yet |

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
