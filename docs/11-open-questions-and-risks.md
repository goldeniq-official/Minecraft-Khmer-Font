# Open questions and risks

This page lists what the report does not settle, and the risks a team adding Khmer would carry. Each item names who can resolve it.

## 1. Questions for Mojang

| # | Question | Why it matters | Who can answer |
|---|---|---|---|
| Q1 | Is the HarfBuzz API in the `lwjgl-freetype` natives a supported dependency, or a by-product of the FreeType build? | The Java design in [03](03-java-design-proposal.md) relies on it. 26.4 still exports it ([13 §2](13-update-java-26.4-bedrock-1.26.71.md)). If it is a by-product, Mojang would need to keep it on purpose or ship HarfBuzz separately. | Java Edition engine team |
| Q2 | Gameface shapes Khmer on Windows ([04 §4](04-bedrock-assessment.md)). Does it on every platform? | Decides how much of Bedrock needs new shaping work. | Bedrock UI team |
| Q3 | The older screens and chat bypass that layer ([04 §4](04-bedrock-assessment.md)). Which other paths do (signs, books, name tags)? | Each such path shows unshaped Khmer. | Bedrock rendering team |
| Q4 | The older text path uses the Khmer bitmap page ([04 §4](04-bedrock-assessment.md)). Should it be replaced by a TrueType font with shaping? | It draws vowels on dotted circles and subscripts in dotted boxes. | Bedrock rendering team |
| Q5 | Which ICU data file does Bedrock load on each platform? | Only `full.dat` contains the Khmer line-break dictionary. | Bedrock platform team |
| Q6 | Would Khmer be opened on Crowdin for Java Edition first, with Bedrock following through the vendor process? | The two editions are localised differently. | Localization team |

## 2. Risks for a Khmer release

| Risk | Effect | Mitigation proposed | Status |
|---|---|---|---|
| Text shaping changes layout code used by every language | Regressions in other languages | Pixel comparison of every shipped language before and after ([08](08-test-plan.md)); in the Khmer Text mod and in Mazer Client Mod, English screens were pixel-identical | Method tested with the mods, in English only |
| Wider and taller Khmer text | Clipped buttons and tooltips; lines running into each other | Short labels in the translation; a font that fits the 9-unit line (Kantumruy Pro, measured in the game, [06 §7](06-font-selection-and-licensing.md)); font size tested in the snapshot ([08](08-test-plan.md)) | Tested with the demonstration mod |
| GUI scale 1 | Khmer shaped but too small to read well (8-pixel em) | A taller line for complex scripts, or suggesting GUI scale 2 or more when Khmer is chosen ([03 §10](03-java-design-proposal.md)) | Open |
| Line breaking without spaces | Long lines overflow | ICU word breaks, already bundled with Java Edition ([02 §2.4](02-java-root-cause.md)) | Tested in the game with the Khmer Text mod |
| Text input and cursor | Cursor inside a syllable; deleting half a syllable | Move the cursor by grapheme cluster ([03](03-java-design-proposal.md)) | Tested with the Khmer Text mod (chat, signs, books) |
| Chat moderation | Khmer chat is not covered by the profanity filter | A Khmer word list built by native moderators, not machine-translated (section 3) | Open |
| Narrator | Khmer menus may be read in the wrong voice or not at all | Check platform text-to-speech support for Khmer per platform | Open |
| Font licence | Licence terms unsuitable for the game | Battambang and Kantumruy Pro are both under the SIL OFL 1.1 with no Reserved Font Name ([06](06-font-selection-and-licensing.md)) | Settled for both fonts |
| Translation quality | Wrong or inconsistent terms | Native review per string; agreed glossary; style guide ([07](07-localization-plan.md)) | Not started |
| Terminology disputes | Players prefer English or Latin names for game words | Glossary keeps invented names in Latin letters and asks players during review | Open |

## 3. Moderation

Bedrock ships a profanity word list for chat (`data/profanity_filter.wlist`, Base64-encoded text). In 1.26.65 it has 811 entries, in 1.26.71 it has 771, and neither has a character from the Khmer block (U+1780–U+17FF). [F] The list is likely only one layer of moderation; server-side filtering was not examined. A Khmer list should be written by native moderators who know current slang. A machine translation of the English list would block ordinary words and miss real abuse, so this repository does not provide one. The author can help recruit reviewers from Khmer Minecraft communities.

## 4. Product boundaries

This report covers:

- Minecraft: Java Edition 26.2 and 26.4;
- Minecraft: Bedrock Edition 1.26.65 and 1.26.71 for Windows, examined through their installed files.

It does not cover:

- Bedrock Edition on consoles and mobile;
- Minecraft Education;
- Minecraft Legends, Dungeons and spin-offs;
- the Minecraft website, store and Marketplace content;
- the launcher;
- Realms web pages;
- the help centre.

Each of these has its own text and localisation process. Bedrock's other platforms are expected to share its text engine, but that was not checked.

## 5. Translation provenance

The Khmer files were drafted with machine assistance under a fixed glossary and style guide, then checked mechanically. Native review is tracked per string in [translations/](../translations/README.md). A string is not considered final until a native reviewer has approved it and it has been seen in the game. 

## 6. Terminology authority

- Cambodia's National Council of Khmer Language, at the Royal Academy of Cambodia, reviews and publishes official terminology. The Academy's Khmer Dictionary 2022 updates the Chuon Nath dictionary.
- A professional localization vendor for Bedrock would bring its own Khmer conventions. Microsoft's public list of localization style guides did not include Khmer when checked on 8 December 2026.

The glossary in this repository uses plain words, standard spelling and no gendered particles. It has not yet been reviewed against the Council's approved terms. Alignment is part of the plan in [07](07-localization-plan.md).

## 7. Matters for the author, not for Mojang

- Gathering evidence of player demand (community surveys, letters of support).
- Recruiting native reviewers and moderators.
- Keeping the repository current with new Minecraft versions.

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
