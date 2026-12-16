# Changelog

## 2.0.0 (17 December 2026)

- **The Khmer Text mod, rewritten for Java Edition 26.4** ([README](reference-code/khmer-text-mod/README.md)). It now shapes with the HarfBuzz and FreeType inside the game and breaks lines between words with the game's own ICU, so it needs no new library. The cursor and Backspace also work by syllable in books. 17 unit tests, and a test that runs the real game (26.4 and 26.4.1-rc-4). English screens are pixel-identical with and without it. The jar of version 1.0.0 was removed from the source tree.
- **Findings checked again** on Java Edition 26.4 and Bedrock Edition 1.26.71 ([13](docs/13-update-java-26.4-bedrock-1.26.71.md)): the causes are unchanged. Corrected: LWJGL's HarfBuzz bindings are not a necessary dependency; books move the cursor by UTF-16 unit, and `TextFieldHelper` served only signs in 26.2.
- **Translations for the new versions**: 8,805 Java Edition strings (26.4) and 23,458 Bedrock Edition strings (1.26.71), 0 errors in the mechanical checks. Wrong Khmer corrected for the items "Sign" and "Repeater"; three names aligned.
- **Licence 2.0** ([LICENSE.md](LICENSE.md)): everyone may download, install and try the release files; Mojang and Microsoft may use and change the author's work without asking, and must keep the credit "Chhit Sungchhay (GoldenIQ)".
- **Owners of the fonts named** ([NOTICE.md](NOTICE.md)): Kantumruy Pro by Tep Sovichet and Wei Huang; Battambang and Khmer OS Battambang by Danh Hong.
- Personal details removed from the README.
- Evidence: five new images from Java Edition 26.4 ([evidence/README.md](evidence/README.md)).

## 1.2 (8 December 2026)

- Text size and weight checked for Java ([06 §7](docs/06-font-selection-and-licensing.md)): 8 units to the em stays, since larger sizes make wrapped lines run into each other and smaller ones make Khmer smaller than the Latin beside it. The demonstration mod now uses Kantumruy Pro Medium, which matches the weight of Minecraft's letters, and draws its shadow half a unit away instead of one, which removes a blurred second image behind the text. Checked in the game at GUI scales 2 and 3.
- [03 §10](docs/03-java-design-proposal.md): recommends Kantumruy Pro Medium and half-unit shadow and bold offsets for smooth Khmer glyphs.
- Bedrock text size measured ([04 §4](docs/04-bedrock-assessment.md)): Ore UI shapes Khmer correctly but draws it small and light, in Noto Sans Regular, with base letters of 13 pixels on buttons and 10 in descriptions beside 17-pixel English capitals. New request R-B7: Khmer base letters as tall as those capitals, Noto Sans Khmer Medium, one baseline with Latin. A resource pack cannot change Ore UI's fonts. Bedrock's older screens and chat still cannot be fixed from a resource pack.
- Evidence: three new images, the weight and shadow before and after, an overview of Khmer today and shaped in both editions, and Bedrock's Ore UI text today and larger ([evidence/README.md](evidence/README.md)); [OreSize.java](reference-code/java-probe/OreSize.java) draws the last one.
- [submission/REPORT.md](submission/REPORT.md) and its PDF: the whole case for Mojang in one document, with screenshots, the related bug reports and feedback posts, and direct links.

## 1.1 (8 December 2026)

- A demonstration mod for Java Edition 26.2 ([reference-code/khmer-text-mod](reference-code/khmer-text-mod/README.md)): source, 11 unit tests and a prebuilt jar. Tested in the game: menus, chat, bold and italic, signs, books, tooltips, boss bar, scoreboard, cursor and Backspace by syllable, language switching and GUI scales 1–3.
- Font: measured in the game, Battambang needs a taller line than Minecraft's 9 units; Kantumruy Pro fits and is recommended while the line stays at 9 units ([06 §7](docs/06-font-selection-and-licensing.md)).
- Design ([03 §10](docs/03-java-design-proposal.md)): Khmer glyphs must be rasterized at the screen's pixel size; GUI scale 1 is too small for Khmer.
- Bedrock ([04 §4](docs/04-bedrock-assessment.md)): states plainly that the supported resource pack mechanisms cannot fix the older screens and chat, and why.
- Translations revised after the in-game audit: 42 Java strings (Options titles, Experiments, `/give` word order, and others) and 258 Bedrock strings (mostly ឲ្យ → ឱ្យ). Mechanical checks: 0 errors.
- Evidence: three new images from the game, with SHA-256 in [evidence/README.md](evidence/README.md), and [LineFit.java](reference-code/java-probe/LineFit.java), which reproduces the font measurements.

## 1.0 (8 December 2026)

First public version.

- Root-cause analysis of Khmer text in Minecraft: Java Edition 26.2 and Bedrock Edition 1.26.65.
- Shaping probe on the HarfBuzz library inside Java Edition's FreeType natives, with evidence images.
- Design for discussion, font recommendation (Battambang, SIL OFL 1.1), test plan and readiness checklist.
- Khmer translation draft of every Java Edition 26.2 string and every Bedrock Edition 1.26.65 string, with glossary, names termbase, style guide, review status per string and QA report.
- In-game test of the language packs on Windows: Java Edition 26.2 and Bedrock Edition 1.26.65, with screenshots in `evidence/`.
