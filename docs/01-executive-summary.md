# Executive summary

| | |
|---|---|
| Title | Khmer language support for Minecraft: an independent study with a tested approach and draft translations |
| Author | Chhit Sungchhay (GoldenIQ), Cambodia · Minecraft: Golden_IQ ([about the author](12-about-the-author.md)) |
| Intended readers | Mojang Studios: Java Edition and Bedrock Edition engineering; localization |
| Version and date | 2.0.0, 17 December 2026 |
| Builds examined | Minecraft: Java Edition 26.2 (released 16 June 2026), Windows 11 x64 · Minecraft: Bedrock Edition 1.26.65 for Windows (package 1.26.6501.0). Checked again on Java Edition 26.4 and Bedrock Edition 1.26.71 ([13](13-update-java-26.4-bedrock-1.26.71.md)) |

## 1. The problem

![Eight Khmer words drawn by the probe the way Java Edition 26.2 draws them (yellow: default font; red: a Khmer TrueType font) and as HarfBuzz, already inside the game's FreeType library, shapes them (green)](../evidence/java-26.2-khmer-before-after.png)

Khmer (ខ្មែរ) is the national language of Cambodia and has about 17 million speakers. Neither edition of Minecraft offers Khmer as a language, and Java Edition cannot draw Khmer text correctly.

Khmer is a complex script. A written syllable is not a row of separate letters: some vowels are typed after a consonant but drawn before it, above it or around it, and a consonant that follows the COENG sign (U+17D2) is drawn as a small subscript under the previous consonant. Java Edition places one glyph per code point, left to right, so every Khmer word that uses these forms is drawn wrongly. The yellow and red rows in the image show the result.

Hindi (`hi_in`, 84 % translated), Kannada (`kn_in`, 69 %) and Tamil (`ta_in`, 74 %), which Minecraft already offers, also depend on OpenType shaping. Bug reports MC-87751 and MC-157148 describe the same class of problem.

```mermaid
flowchart LR
    A["Khmer text<br/>ខ្មែរ"]:::base --> B["Today: one glyph per code point"]:::bad --> C["Letters in typed order,<br/>no subscripts: unreadable"]:::bad
    A --> D["Proposed: shape each run<br/>with HarfBuzz"]:::good --> E["Correct Khmer syllables"]:::good
    classDef base fill:#e8edf3,color:#111,stroke-width:0px
    classDef bad fill:#f9dcdc,color:#111,stroke-width:0px
    classDef good fill:#d9f0df,color:#111,stroke-width:0px
```

## 2. Findings

Each finding can be reproduced with the material in this repository ([claims and evidence](10-claims-and-evidence.md)).

| # | Finding | Method |
|---|---|---|
| 1 | Java Edition advances the pen once per code point (`Font.PreparedTextBuilder.accept`). It never reorders, positions marks or forms ligatures. | Reading the 26.2 client with Mojang's official names |
| 2 | `TrueTypeGlyphProvider` reaches glyphs only through the font's `cmap` table. In Battambang, 152 of the font's 360 glyphs (subscript forms, ligatures, contextual forms) exist only as OpenType substitution results, so Java Edition can never draw them, whatever resource pack is used. | Bytecode reading; font measurement with the probe and fontTools |
| 3 | The FreeType natives that Java Edition 26.2 downloads (`lwjgl-freetype 3.4.1-mojang-2.15.0.3`) contain HarfBuzz 14.4.0 and export its API (`hb_shape`, `hb_ft_font_create` and others) on Windows, Linux and macOS. This native code shaped every test word correctly on Windows x64. 26.4 ships the same HarfBuzz version. | Probe program using the files from `libraries.minecraft.net`; the [Khmer Text mod](../reference-code/khmer-text-mod/README.md) uses it inside the running game |
| 4 | Java Edition already bundles ICU4J 78.3, including a Khmer word dictionary. In a test sentence, ICU finds 17 places where a line may break; Minecraft's own rule (spaces only) finds 1, because Khmer does not put spaces between words. | Probe program |
| 5 | Java Edition's existing handling for Arabic and Hebrew (ICU `Bidi` and `ArabicShaping`) cannot be extended to Khmer, because Unicode has no presentation forms for Khmer subscripts. | Bytecode reading |
| 6 | Bedrock Edition 1.26.65 has two text paths, and they treat Khmer differently. The newer Ore UI screens (Gameface, whose `RenoirCore` contains HarfBuzz) draw Khmer correctly, but small and light: in Noto Sans Regular, with base letters shorter than the English capitals beside them ([04 §4](04-bedrock-assessment.md)). The older screens, chat and in-game messages draw it from the bitmap page `font/glyph_17.png`, one cell per code point, with vowels on dotted circles and subscripts in dotted boxes. | In-game test on Windows with this repository's language pack, 8 December 2026; inspection of the installed files |
| 7 | Neither edition lists Khmer: Java Edition has 144 language files, Bedrock Edition 29. | Asset index; `texts/languages.json` |

## 3. Requests

The two requests are independent.

### A. Complex-script text shaping (engine work)

Shape each run of text with HarfBuzz before it is measured, drawn, wrapped or edited: split text into runs by script, style and font; break lines with ICU; move the cursor by grapheme cluster. For Java Edition everything needed is already shipped: the native library, ICU, and the LWJGL core classes that can call it. No new dependency is required; LWJGL's HarfBuzz bindings (about 0.75 MB of Java classes) would be a convenience ([13 §2](13-update-java-26.4-bedrock-1.26.71.md)). The cost of integration, testing and regressions is for Mojang to judge. Other scripts that need shaping, such as Hindi, Kannada, Tamil and Thai, may also benefit; each needs its own testing. A design for discussion is in [03](03-java-design-proposal.md).

### B. Khmer as a language (`km_kh`, `km_KH`)

- Java Edition: enable Khmer on the Minecraft Crowdin project. A machine-assisted draft of every string is available for evaluation, for example as suggestions; Khmer volunteers would review and proofread it ([07](07-localization-plan.md)).
- Bedrock Edition: consider Khmer for professional localization. The draft, glossary and style guide are available to the vendor as reference, with community terminology review.
- Font: Battambang by Danh Hong (SIL Open Font License 1.1, public design sources). Its design comes from the same designer as Khmer OS Battambang, a Khmer text face widely used in Cambodia. Tested in the game, Battambang needs a taller line than Minecraft's 9 units; while the line stays at 9 units, Kantumruy Pro Medium at 8 units to the em (also SIL OFL 1.1) fits and is recommended ([06 §7](06-font-selection-and-licensing.md)).

## 4. Contents of this repository

| Material | Where |
|---|---|
| Root-cause analysis of the Java text pipeline | [02](02-java-root-cause.md) |
| A design for discussion: shaping, line breaking, cursor, caching, rollout | [03](03-java-design-proposal.md) |
| Bedrock Edition assessment and open questions | [04](04-bedrock-assessment.md) |
| Khmer script primer for engineers | [05](05-khmer-script-primer.md) |
| Font selection and licensing | [06](06-font-selection-and-licensing.md) |
| Localization plan, style guide, team | [07](07-localization-plan.md) |
| Test corpus and acceptance criteria | [08](08-test-plan.md) |
| Readiness checklist for a new language | [09](09-readiness-checklist.md) |
| Every claim with its evidence and limits | [10](10-claims-and-evidence.md) |
| Open questions and risks (moderation, narrator, Education, platforms) | [11](11-open-questions-and-risks.md) |
| Khmer translations of Java and Bedrock strings, with status per string | [translations/](../translations/README.md) |
| Runnable probe programs and test resource packs | [reference-code/](../reference-code/README.md) |
| A mod for Java Edition 26.4 that draws Khmer correctly with the game's own HarfBuzz, FreeType and ICU, with its source and tests | [reference-code/khmer-text-mod/](../reference-code/khmer-text-mod/README.md) |
| What changed in Java Edition 26.4 and Bedrock Edition 1.26.71 | [13](13-update-java-26.4-bedrock-1.26.71.md) |
| Working implementation in a released mod (Mazer Client Mod) | [reference-code/mazer-client-mod-poc.md](../reference-code/mazer-client-mod-poc.md) |

## 5. Translation status in brief

| Edition | Keys | Mechanical checks | Native review |
|---|---|---|---|
| Java Edition 26.4 | 8,805 of 8,805 | 0 errors | Not started |
| Bedrock Edition 1.26.71 (13 language files) | 23,458 of 23,458 | 0 errors | Not started |

The translations are a machine-assisted draft made under a fixed glossary (305 terms), a termbase of 2,843 game names and a style guide. Each string carries a review status, from `draft` to `approved`. Test resource packs for both editions are included. Details: [translations/](../translations/README.md) and the [QA report](../translations/qa-report.md).

## 6. Position of this material

Mojang would build its own implementation and has no obligation to use any of this material. It is offered so that a decision about Khmer can rest on evidence, and Mojang and Microsoft may use and change it without asking, with credit to the author, under [LICENSE.md](../LICENSE.md) §3. The author is available to test pre-release builds with Khmer-speaking players.

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
