# Language readiness checklist: Khmer (km_KH)

When a company adds a language to a product, questions like the ones below may arise for its localization, engineering and legal teams. Each row gives the answer, the evidence and the state.

States:

- Measured: verified by running code or by reading the game files.
- Provided: the material is in this repository.
- Proposed: a suggestion for Mojang to accept or change.
- Author: a step for the author.
- Mojang: a decision only Mojang or Microsoft can take.

## A. Business case

| # | Question | Answer | Evidence | State |
|---|---|---|---|---|
| A1 | Who are the users and how many? | Cambodia had 17.9 million people (October 2025) and 12.0 million internet users at the end of 2025 (67.3 %). There are about 17 million first-language Khmer speakers worldwide. | [SOURCES](../SOURCES.md), Market | Provided |
| A2 | Is there demand? | Players have asked on the Minecraft Feedback site ("Minecraft not support khmer language"). The bug tracker has open reports for other complex scripts (MC-87751, MC-157148). The author's Mazer Client Mod ships a Khmer interface. | [SOURCES](../SOURCES.md), [Mazer Client Mod](../reference-code/mazer-client-mod-poc.md) | Provided; a wider survey is listed under [11 §7](11-open-questions-and-risks.md) |
| A3 | Does the work help other languages? | Likely. Hindi, Kannada, Tamil, Thai, Lao and Burmese also need OpenType shaping. Wrong drawing of Thai, Tamil, Hindi and Kannada is reported in MC-87751, and of Burmese in MC-279756, closed as its duplicate. Shaping removes the shared cause; each script still needs its own testing. | [01](01-executive-summary.md), [02](02-java-root-cause.md) | Provided |
| A4 | What does it cost? | Engineering: a shaping step on the existing FreeType path, whose library already contains HarfBuzz. Translation: a full draft exists; review by the community (Java) and the vendor (Bedrock). Font: free under the OFL 1.1. | [03](03-java-design-proposal.md), [06](06-font-selection-and-licensing.md), [07](07-localization-plan.md) | Provided |

## B. Locale definition

| # | Question | Answer | Evidence | State |
|---|---|---|---|---|
| B1 | Locale codes | `km_kh` (Java), `km_KH` (Bedrock), `km` (Crowdin) | [locale data](../translations/locale-data.md) §1 | Provided |
| B2 | Name in the language list | ខ្មែរ (កម្ពុជា), the CLDR autonym | same, §1 | Provided |
| B3 | Direction | Left to right | same, §1 | Provided |
| B4 | Plural rules | One form ("other") | same, §2 | Measured |
| B5 | Numbers, currency, dates, first day of the week | From ICU 78.3 and CLDR 48, already in Java Edition | same, §3–4 | Measured |
| B6 | Sorting | ICU collator for `km` | same, §5 | Measured |

## C. Technical readiness

| # | Question | Answer | Evidence | State |
|---|---|---|---|---|
| C1 | Can the product draw the script? | Not fully. Java Edition draws one glyph per code point, so Khmer is unreadable. Bedrock draws Khmer correctly but small in its Ore UI screens and unshaped in its older screens and chat (tested on Windows). | [02](02-java-root-cause.md), [04](04-bedrock-assessment.md) | Measured |
| C2 | Is there a tested approach? | Yes. HarfBuzz 14.4.0 inside the game's own FreeType natives shapes Khmer correctly, in a standalone probe and inside the running game through the Khmer Text mod, without any new library. | [reference code](../reference-code/README.md), [13 §2–3](13-update-java-26.4-bedrock-1.26.71.md), [evidence](../evidence/README.md) | Measured |
| C3 | A font with the needed coverage and a clear licence | Battambang (OFL 1.1, no Reserved Font Name) covers the Khmer letters, signs and digits used in text; it lacks the rare divination numerals U+17F0–17F9 and the Khmer Symbols block. Khmer OS Battambang is compared and explained. | [06](06-font-selection-and-licensing.md) | Provided |
| C4 | Line breaking | ICU dictionary breaking. `khmerdict.dict` ships with Java Edition (ICU4J) and in Bedrock's `full.dat`. | [03](03-java-design-proposal.md), [05](05-khmer-script-primer.md) §5 | Measured |
| C5 | Cursor, selection, deletion | ICU grapheme clusters as the editing unit: a candidate, checked on the words listed in 05 §4. Full coverage is part of the test plan. | [05](05-khmer-script-primer.md) §4, [08](08-test-plan.md) | Measured (sample) |
| C6 | Input | On Windows, Khmer typed into chat arrives as ordinary characters in both editions. macOS, Linux and mobile are not yet tested. | [02 §6](02-java-root-cause.md), [04 §4](04-bedrock-assessment.md) | Measured (Windows) |
| C7 | Test cases and acceptance criteria | A 27-line corpus; rendering, editing, robustness and regression cases | [08](08-test-plan.md), [test corpus](../test/test-corpus.txt) | Provided |
| C8 | No harm to other languages | In the Khmer Text mod and in Mazer Client Mod, adding Khmer shaping left English screens pixel-identical (0 changed pixels). Cases G01–G03 define the same check for Mojang's implementation. | [08](08-test-plan.md) §4 | Measured in the mods |
| C9 | Untrusted text: security and performance | Run length cap, cache limits, glyph-id cache; robustness cases S01–S04 | [03](03-java-design-proposal.md), [08](08-test-plan.md) §3 | Provided |
| C10 | Narrator | The narrator uses the operating system's voices. Khmer voice support must be checked per platform. | [11](11-open-questions-and-risks.md) | Mojang |
| C11 | Chat moderation | Bedrock's word list has no Khmer entries. A Khmer list should be written by native moderators. | [11 §3](11-open-questions-and-risks.md) | Proposed |

## D. Linguistic assets

| # | Question | Answer | Evidence | State |
|---|---|---|---|---|
| D1 | Style guide | Register, spelling authority, spacing, placeholders, digits, punctuation, names, length | [style guide](../translations/style-guide.md) | Provided |
| D2 | Glossary and termbase | A base glossary of interface and game terms, and a termbase of every block, item, mob, biome, effect and enchantment name; CSV for import | [glossary](../translations/glossary/) | Provided (proposal) |
| D3 | Do-not-translate list | Brand and product names, and invented names kept in Latin letters, marked `keep` in the glossary | [glossary](../translations/glossary/) | Provided |
| D4 | Translation | Every Java Edition 26.4 key and every key of the thirteen Bedrock 1.26.71 language files, as a machine-assisted draft that passes the mechanical checks | [translations/](../translations/README.md), [QA report](../translations/qa-report.md) | Provided (draft) |
| D5 | Automated checks | Unknown keys, placeholder mismatch, empty values, broken subscripts, marks without a base, typed zero-width spaces, formatting codes | [check_km_lang.py](../translations/tools/check_km_lang.py) | Measured |
| D6 | Native review | Tracked per string with five states, from `draft` to `approved` | [07 §4](07-localization-plan.md), [review file](../translations/review/) | Not started |
| D7 | Terminology authority | Alignment with terms approved by the National Council of Khmer Language, and with the Bedrock vendor's conventions | [07 §6](07-localization-plan.md) | Author |

## E. People and process

| # | Question | Answer | Evidence | State |
|---|---|---|---|---|
| E1 | A named, accountable lead | Chhit Sungchhay (GoldenIQ), proposed coordinator | [12](12-about-the-author.md) | Proposed |
| E2 | Translators and reviewers | Plan: 2–3 proofreaders, 10–20 reviewers, 1–2 linguists, 2 moderation reviewers. Proofreaders settle terminology by majority; the coordinator breaks ties. | [07 §7](07-localization-plan.md) | Author (recruitment) |
| E3 | Linguistic quality review | Suggested target, not a Mojang or Crowdin rule: minor error 1 point, major 5, critical 10; a batch passes at 10 points or fewer per 1,000 words with no critical error | This page | Proposed |
| E4 | In-context review | Screenshots of representative screens at GUI scales 2 and 4, once shaping is available | [07 §8](07-localization-plan.md) | Proposed |
| E5 | Maintenance | New strings compared and translated each release cycle; players report errors to the Khmer proofreaders | [07 §9](07-localization-plan.md) | Author (commitment) |
| E6 | Timeline | Estimate only, in [07 §10](07-localization-plan.md) | – | Proposed |

## F. Legal and policy

| # | Question | Answer | Evidence | State |
|---|---|---|---|---|
| F1 | Who owns this repository's material? | Chhit Sungchhay (GoldenIQ). All rights reserved, with a worldwide, royalty-free, perpetual permission for Mojang, Microsoft and their affiliates to use, change and incorporate it without asking. The one condition is the credit "Chhit Sungchhay (GoldenIQ)". The public may download, install and try the release files. | [LICENSE.md](../LICENSE.md) | Provided |
| F2 | Third-party material | Fonts under their own licences; Minecraft's English text and keys belong to Mojang; no Minecraft program files or assets are included apart from one enlarged excerpt and screenshots shown for analysis. | [NOTICE.md](../NOTICE.md) | Provided |
| F3 | Translations made later on Crowdin | Covered by the terms of the Minecraft Crowdin project, which Mojang sets | Minecraft channels | Mojang |
| F4 | Confidential material | None. Everything comes from public releases and public sources, and nothing is offered in confidence. | [SOURCES](../SOURCES.md), [LICENSE.md](../LICENSE.md) §3 | Provided |
| F5 | Contributor agreement, NDA or payment | Not assumed. Any formal arrangement needs a written agreement first. | – | Mojang |

## G. Cultural review

| # | Question | Answer | State |
|---|---|---|---|
| G1 | Neutral, respectful register | No gendered particles (បាទ, ចាស) in the interface; អ្នក for "you" | Provided |
| G2 | Sensitive terms | The country name follows the official forms (ព្រះរាជាណាចក្រកម្ពុជា, កម្ពុជា). Words with religious weight are checked by the linguist reviewers before a term is confirmed. | Proposed |
| G3 | Proposed text face | Battambang, by Danh Hong, the designer of the Khmer OS fonts widely used in Cambodian documents, for a taller line; Kantumruy Pro while the line stays at 9 units, as measured in the game ([06 §7](06-font-selection-and-licensing.md)). Their suitability is for native reviewers to confirm. | Proposed |

## Author's declaration

The author's material in this repository, as defined in [LICENSE.md](../LICENSE.md) §1, was prepared by Chhit Sungchhay (GoldenIQ). The Khmer translations are a machine-assisted draft made and checked under the author's direction; they translate Minecraft's English text, which belongs to Mojang. To the author's knowledge, nothing here is confidential or unreleased Mojang or Microsoft material: everything comes from public releases and public sources. Third-party material is listed in [NOTICE.md](../NOTICE.md).

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
