# Khmer language support for Minecraft

An independent study, with a tested approach and draft translations, for adding Khmer (ខ្មែរ) to Minecraft: Java Edition and Bedrock Edition.

| | |
|---|---|
| Author | Chhit Sungchhay (GoldenIQ), Cambodia · Minecraft name Golden_IQ |
| Version | 1.2, 8 December 2026 ([changelog](CHANGELOG.md)) |
| Builds examined | Java Edition 26.2 · Bedrock Edition 1.26.65 for Windows |
| Licence | All rights reserved, with permission for Mojang and Microsoft ([LICENSE.md](LICENSE.md)) |

![Eight Khmer words drawn by the probe the way Java Edition 26.2 draws them (yellow and red rows) and as HarfBuzz, already inside the game's FreeType library, shapes them (green rows)](evidence/java-26.2-khmer-before-after.png)

## Summary

Khmer is the national language of Cambodia, with about 17 million speakers. Neither edition of Minecraft offers it, and Java Edition cannot draw Khmer text correctly: it places one glyph per character, while Khmer needs letters reordered, stacked and joined.

This repository shows the cause in the game's code and tests an approach. It also offers material a localization team can evaluate:

- The text shaping library HarfBuzz is already inside the FreeType library that Java Edition 26.2 ships. Through it, Khmer shapes correctly (green rows above).
- A design for discussion covers shaping, line breaking without spaces, and cursor movement by syllable. Other scripts that need shaping, such as Hindi, Kannada, Tamil and Thai, may also benefit; each needs its own testing.
- A font is recommended: Battambang, under the SIL Open Font License 1.1, for a taller line; Kantumruy Pro, under the same licence, while Minecraft's line stays at 9 units, as measured in the game.
- A small demonstration mod makes Java Edition 26.2 draw Khmer correctly today, so reviewers can install it and test ([reference-code/khmer-text-mod](reference-code/khmer-text-mod/README.md)).
- Draft Khmer translations cover every string of Java Edition 26.2 and Bedrock Edition 1.26.65, with a glossary, a style guide and a review status for each string. They are machine-assisted and have not yet had native review.

Start with the [executive summary](docs/01-executive-summary.md) (5 minutes), or use the [review guide](docs/00-review-guide.md) to find the path for your role.

## Review map

```mermaid
flowchart LR
    R["README"]:::start --> S["01 Summary"]:::doc
    S --> J["Java engineering<br/>02 · 03 · 08"]:::doc
    S --> B["Bedrock engineering<br/>04"]:::doc
    S --> L["Localization<br/>09 · 07 · translations/"]:::doc
    S --> G["Legal<br/>LICENSE · NOTICE · 06"]:::doc
    J --> V["Verify<br/>reference-code/ · evidence/"]:::act
    L --> V2["Verify<br/>QA report · review status"]:::act
    classDef start fill:#d9e6f5,color:#111,stroke-width:0px
    classDef doc fill:#e8edf3,color:#111,stroke-width:0px
    classDef act fill:#d9f0df,color:#111,stroke-width:0px
```

## Contents

| # | Document | For |
|---|---|---|
| 00 | [Review guide](docs/00-review-guide.md) | Reading paths by role, with maps |
| 01 | [Executive summary](docs/01-executive-summary.md) | Everyone: the problem, findings and requests |
| 02 | [Java Edition root cause](docs/02-java-root-cause.md) | Java engineers: the text pipeline and how to reproduce |
| 03 | [Java Edition design for discussion](docs/03-java-design-proposal.md) | Java engineers: runs, HarfBuzz, ICU line breaking, cursor, caching, rollout |
| 04 | [Bedrock Edition assessment](docs/04-bedrock-assessment.md) | Bedrock engineers: what 1.26.65 contains; questions |
| 05 | [Khmer script primer](docs/05-khmer-script-primer.md) | Anyone new to Khmer |
| 06 | [Font selection and licensing](docs/06-font-selection-and-licensing.md) | Engineering and legal |
| 07 | [Localization plan](docs/07-localization-plan.md) | Localization: method, review states, team |
| 08 | [Test plan](docs/08-test-plan.md) | QA: test cases and acceptance criteria |
| 09 | [Readiness checklist](docs/09-readiness-checklist.md) | Localization, product and legal: the questions asked before adding a language |
| 10 | [Claims and evidence](docs/10-claims-and-evidence.md) | Every claim, its evidence and its limits |
| 11 | [Open questions and risks](docs/11-open-questions-and-risks.md) | Product: what is not settled |
| 12 | [About the author](docs/12-about-the-author.md) | Who made this, and contact |
| – | [submission/](submission/REPORT.md) | The report for Mojang in one document ([PDF](submission/REPORT.pdf)), with screenshots and direct links |
| – | [translations/](translations/README.md) | Khmer files for Java and Bedrock, glossary, style guide, QA |
| – | [reference-code/](reference-code/README.md) | Probe programs on Minecraft's own libraries; test packs |
| – | [evidence/](evidence/README.md) | Images, how each was made, SHA-256 |
| – | [test/test-corpus.txt](test/test-corpus.txt) | Khmer test text |
| – | [SOURCES.md](SOURCES.md) | Every external source |
| – | [MANIFEST.sha256](MANIFEST.sha256) | SHA-256 of every file in this version; check with `sha256sum -c MANIFEST.sha256` |

## Contact

Questions, corrections and requests for permission: Chhit Sungchhay (GoldenIQ), yr.goldeniq@gmail.com. The repository does not accept pull requests or issues ([LICENSE.md](LICENSE.md) §4). This material is published openly and is not offered in confidence; nothing in it asks Mojang or Microsoft to review an unsolicited idea under any confidentiality.

## What is verified and what is not

Verified by running code:

- HarfBuzz 14.4.0 is inside Java Edition 26.2's FreeType natives. It was called on Windows x64; the Linux and macOS export tables were listed.
- Shaping through it draws the eight test words correctly.
- 152 of Battambang's 360 glyphs can only be produced by OpenType substitution, which the game never applies.
- ICU 78.3 finds 17 line breaks in a test sentence where the game's rule finds 1.
- The translation files pass the mechanical checks against the English files.
- The main evidence image was regenerated from the probe on 8 December 2026 and was byte-identical.
- Both language packs load in the real games on Windows (8 December 2026). Java Edition 26.2 shows every tested screen in Khmer, but drawn wrongly: subscripts look like vowels, so `ម្នាក់` reads as `មុនាក់`. Bedrock Edition 1.26.65 draws Khmer correctly in its newer Ore UI screens, but small and light beside the English (measured: 13-pixel Khmer letters beside 17-pixel English capitals); its older screens and chat cannot be read, and the supported resource pack mechanisms cannot fix that: it needs an engine change ([evidence](evidence/README.md), [04 §4](docs/04-bedrock-assessment.md)).
- With the demonstration mod, Java Edition 26.2 draws Khmer correctly in menus, chat (including bold and italic), signs, books, tooltips, the boss bar and the scoreboard, and the cursor and Backspace work by syllable. Tested at GUI scales 1 to 3; at GUI scale 1 the text is correct but too small to read well ([mod README](reference-code/khmer-text-mod/README.md)).
- After the in-game test, 300 translated strings were revised (42 Java, 258 Bedrock), mostly the spelling ឲ្យ → ឱ្យ and clearer wording; the checks still pass with 0 errors.

Not verified:

- The Java design (per-run shaping) has not been built inside Minecraft. The demonstration mod and the author's Mazer Client Mod use a different, mod-only method (one glyph per syllable).
- Bedrock was examined and tested on Windows only. Android, iOS and consoles were not tested.
- The translations are a machine-assisted draft. Native review is tracked per string and has not started.

Details are in [10 Claims and evidence](docs/10-claims-and-evidence.md).

## Rights

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved.

- The public may view this repository and quote it briefly with attribution. Any other use needs the author's written permission.
- Mojang, Microsoft and their affiliates may use the material and incorporate it into Minecraft, royalty-free and without obligation.
- Third-party fonts, Minecraft's English text and other material keep their own owners and licences.

The terms are in [LICENSE.md](LICENSE.md) and [NOTICE.md](NOTICE.md). To cite this work, see [CITATION.cff](CITATION.cff).

Minecraft is a trademark of Mojang Synergies AB. This repository is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft.
