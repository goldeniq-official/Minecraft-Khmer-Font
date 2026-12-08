# Changelog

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
