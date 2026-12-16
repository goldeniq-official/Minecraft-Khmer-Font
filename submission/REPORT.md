# Khmer in Minecraft: report for Mojang Studios

| | |
|---|---|
| Author | Chhit Sungchhay (GoldenIQ), Cambodia · Minecraft: Golden_IQ |
| Version and date | 2.0.0, 17 December 2026 |
| Builds examined | Minecraft: Java Edition 26.2 and 26.4 · Minecraft: Bedrock Edition 1.26.65 and 1.26.71 for Windows |
| Full material | https://github.com/goldeniq-official/Minecraft-Khmer-Font |
| For | Java Edition and Bedrock Edition engineering; localization |

## 1. Summary

Khmer (ខ្មែរ) is the national language of Cambodia, with about 17 million speakers. Neither edition of Minecraft offers it. Java Edition cannot draw Khmer text correctly anywhere, and Bedrock Edition draws it correctly only on its newer Ore UI screens, where it is smaller and lighter than the English beside it.

The cause in Java Edition is that text is not shaped: the game draws one glyph per character, while Khmer reorders vowels and stacks consonants inside each syllable. The library that fixes this, HarfBuzz, is already inside the FreeType natives that Java Edition downloads, in 26.2 and in 26.4. A small mod uses it to draw Khmer correctly in Java Edition 26.4 today, without any new library, and anyone can install it to check.

Four requests, independent of each other:

1. **Text shaping** in Java Edition, and in Bedrock's older screens, chat and in-world text. It would also help Hindi, Kannada and Tamil, which the game already offers and which need shaping too (MC-87751, MC-157148).
2. **Khmer as a language**: on Crowdin for Java Edition, and for professional localization in Bedrock Edition.
3. **A Khmer font** with a clean licence: Kantumruy Pro Medium (SIL OFL 1.1) for Minecraft's 9-unit line, or Battambang (SIL OFL 1.1) if the line is made taller.
4. **Larger, heavier Khmer in Bedrock's Ore UI**: base letters as tall as Minecraft Seven's capitals, in Noto Sans Khmer Medium.

## 2. What players see today

![Khmer in Minecraft, today (left) and shaped (right): Java Edition 26.2 title screen with the Khmer pack, and with the demonstration mod; Bedrock Edition 1.26.65 older screens, and an Ore UI screen in the same game](../evidence/overview-khmer-today-and-shaped.png)

| Where | Today | Seen in |
|---|---|---|
| Java Edition 26.2: every screen, chat, signs, books | Letters in typed order: vowels after the consonant instead of before or around it, subscripts beside the letter instead of under it | Game, 8 December 2026, with the Khmer pack from this repository |
| Bedrock 1.26.65: older screens, chat, in-game messages | One bitmap cell per character from `font/glyph_17.png`, with a dotted circle at every vowel sign and a dotted box at every subscript | Game, 8 December 2026 |
| Bedrock 1.26.65: Ore UI screens (for example Create New World) | Correct: vowels reordered, subscripts formed. But small and light: Khmer base letters 13 pixels on buttons and 10 in descriptions, beside English capitals of 17 | Game, 8 December 2026 |

The word ខ្មែរ (Khmer) shows the problem in miniature. It is typed as ខ, COENG, ម, ែ, រ. Correctly drawn, the vowel ែ comes first on the left and ម becomes a small subscript under ខ. Java Edition draws five separate glyphs side by side in typed order.

The newest versions behave the same: Java Edition 26.4 was seen in the game on 17 December 2026, and the files of Bedrock Edition 1.26.71 were checked again ([13](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/13-update-java-26.4-bedrock-1.26.71.md)).

## 3. Why it happens

**Java Edition** (read from the 26.2 client with Mojang's official names):

- The text renderer advances once per code point and never reorders, positions marks or forms ligatures.
- `TrueTypeGlyphProvider` finds glyphs only through a font's `cmap` table. In Battambang, 152 of the 360 glyphs (subscripts, ligatures, contextual vowel forms) exist only as results of OpenType substitution, so no resource pack can make the game draw them.
- Lines break only at spaces. Khmer puts no spaces between words. ICU4J 78.3, already bundled with the game, finds 17 break points in a test sentence where the game finds 1.
- The existing Arabic handling (ICU `ArabicShaping` to presentation forms) cannot be reused, because Unicode has no presentation forms for Khmer subscripts.

**Bedrock Edition** (read from the shipped files and the in-game test; the source is not public):

- Older screens use the game's own text renderer with bitmap pages, one cell per code point.
- Ore UI uses Coherent Gameface with the Renoir renderer, which contains HarfBuzz. This path shapes Khmer correctly on Windows. Its text font, Minecraft Seven, has no Khmer, so Khmer falls back to Noto Sans Regular (weight 400).
- A resource pack cannot add shaping to the older path: it can redraw `glyph_17.png`, but each character still gets its own cell.

## 4. What was tested

**HarfBuzz is already in Java Edition.** The natives `lwjgl-freetype 3.4.1-mojang-2.15.0.3` export HarfBuzz 14.4.0 (`hb_shape`, `hb_ft_font_create` and others) on Windows, Linux and macOS. 26.4 ships the same HarfBuzz version. Called on Windows x64, it shaped every test word correctly ([image of eight words](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/evidence/java-26.2-khmer-before-after.png): the game's way in yellow and red, HarfBuzz in green). No new dependency is needed: LWJGL's core, already in the game, can call these functions.

**A mod works in the game.** The Khmer Text mod, a Fabric mod for Java Edition 26.4 (about 990 lines), shapes with the game's own HarfBuzz, draws with the game's own FreeType and breaks lines with the game's own ICU. Its 17 unit tests pass, and a test that runs the real game passes on 26.4 and on 26.4.1-rc-4:

- Khmer is correct in menus, tooltips, chat with bold, italic and colour, signs, books, the boss bar and the scoreboard.
- At every width from 40 to 300 units, each line ends between words and no letter is lost.
- The cursor and Backspace move by syllable, in one-line fields and in books.
- English is unchanged: 0 differing pixels on the Options screen with and without the mod.

Mojang may reuse the code, with credit. The part that calls HarfBuzz and FreeType ([KhmerFont.java](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/reference-code/khmer-text-mod/src/main/java/com/goldeniq/khmertext/KhmerFont.java)) has no Minecraft imports. The way the mod hands its result to the game is not the design proposed for the game: it maps syllables to private-use code points inside its own calls, which the game itself should not do.

![Video Settings of Java Edition 26.4 in Khmer, without the mod (top) and with it (bottom)](../evidence/java-26.4-without-and-with-mod.png)

**Size, weight and line fit.** These were measured over the 2,403 Khmer strings of the Java translation, wrapped and drawn on Minecraft's 9-unit line:

| Kantumruy Pro, units to the em | Base letter height (units) | Wrapped line pairs that overlap |
|---|---|---|
| 8 | 4.8 (Minecraft's lowercase x: 5) | 0.2 % |
| 8.5 | 5.0 | 2.9 % |
| 9 | 5.4 | 8.9 % |
| 10 | 5.9 | 20.8 % |

Kantumruy Pro at 8 units to the em fits the line; Battambang at 9 units makes lines run into each other. The Medium weight matches the visual weight of Minecraft's letters (ink per unit of line: Minecraft 2.16, Medium 2.13, Regular 1.54). Two settings also matter:

- **A half-unit shadow.** The default one-unit shadow shows as a blurred second image behind thin, smooth strokes.
- **Rasterizing at the screen's pixel size.** The font atlas is sampled nearest-neighbour, so a glyph drawn larger and shrunk on screen loses strokes.

At GUI scale 1 shaped Khmer is still too small to read well; GUI scale 2 or more, or a taller line, is needed.

![Chat at GUI scale 3: Kantumruy Pro Regular with a 1-unit shadow, then Kantumruy Pro Medium with a half-unit shadow](../evidence/java-26.2-khmer-weight-and-shadow-x2.png)

**Size of Khmer in Bedrock's Ore UI.** This was measured in the Create New World screen on a 16-inch laptop panel of 2560 × 1600 pixels (0.133 mm per pixel), with a viewing distance of 50 cm:

| Text | Height | Visual angle |
|---|---|---|
| English capital R, on a button | 17 px, 2.3 mm | 15.5′ |
| Khmer base letters, on the same button | 13 px, 1.7 mm | 11.9′ |
| Khmer base letters, in descriptions | 10 px, 1.3 mm | 9.1′ |
| Khmer subscripts, in descriptions | about 5 px, 0.7 mm | about 4.5′ |

By its design, Noto's Khmer is not too small for its font size: its base letters are about 1.1–1.2 times the Latin x-height, as in fonts made to set Khmer beside Latin. It looks small for two reasons:

- English labels start with Minecraft Seven's heavy 17-pixel capitals, and Khmer has no capitals.
- Each Khmer letter carries more detail (loops, signs above, subscripts below), and here it is drawn in thin Regular strokes.

A study cites 16–20 arcminutes for comfortable reading, in line with ISO 9241-303 ([doi:10.1111/opo.13170](https://doi.org/10.1111/opo.13170)). Khmer descriptions are at 9′, and labels at 12′.

![Bedrock 1.26.65 Ore UI, enlarged twice. Rows A: the game today. Rows B and C: Khmer drawn 15 % and 30 % larger in Noto Sans Khmer Medium, on the Latin baseline (a mock-up, not the game)](../evidence/bedrock-1.26.65-km_KH-ore-ui-size-today-and-larger-x2.png)

## 5. The requests in detail

**A. Text shaping.** For each piece of text:

- Split it into runs by script, style and font.
- Shape each run with HarfBuzz.
- Measure, draw, wrap and edit by the shaped result.
- Break lines with ICU.
- Move the cursor by grapheme cluster.

For Java Edition, a design for discussion, with caching and a rollout plan, is in [03](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/03-java-design-proposal.md). For Bedrock, the older screens and in-world text would need the same; Ore UI already shapes ([04](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/04-bedrock-assessment.md)).

**B. Khmer as a language** (`km_kh` for Java Edition, `km_KH` for Bedrock Edition).

- Java Edition: enable Khmer on the Minecraft Crowdin project. A draft of every string can be imported as suggestions, for Khmer volunteers to review and approve.
- Bedrock Edition: consider Khmer for professional localization. The draft, glossary and style guide can serve as reference.

**C. Font.** Kantumruy Pro Medium while the line stays at 9 units; Battambang by Danh Hong if the line becomes taller. Both are under the SIL Open Font License 1.1 with no Reserved Font Name ([06](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/06-font-selection-and-licensing.md)).

**D. Khmer size in Bedrock's Ore UI** (row C in the image above).

- **Size.** Draw Khmer so that its base letters are as tall as Minecraft Seven's capitals: a Khmer font size of about 1.2 times the element's font size (0.700 ÷ 0.586 em). On the measured screen this means 17 pixels instead of 13 on buttons, and 13 instead of 10 in descriptions. Making Khmer 15 % larger (row B) is the smallest step that helps.
- **Weight.** Use Noto Sans Khmer Medium (weight 500). It has the same design and metrics as the Noto font Ore UI already ships, a stroke closer to Minecraft Seven's, and the SIL OFL 1.1 licence.
- **Baseline.** Set Khmer on the same baseline as the Latin beside it. Today it sits 5 pixels higher in a mixed button.

A resource pack cannot make these changes: Ore UI's fonts and style sheets are outside `resource_packs` ([04](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/04-bedrock-assessment.md)).

## 6. What is ready

| Material | State |
|---|---|
| Java Edition 26.4 translation | 8,805 of 8,805 strings; 0 errors in the mechanical checks |
| Bedrock Edition 1.26.71 translation | 23,458 of 23,458 strings in 13 language files; 0 errors in the mechanical checks |
| Glossary, termbase, style guide | 305 terms; 2,843 game names; one style guide |
| Review status | One per string, from `draft` to `approved` |
| Language packs to install | For both editions |
| Mod for Java Edition 26.4 | Source, unit tests, in-game test |
| Test corpus and acceptance criteria | [08](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/08-test-plan.md) |
| Readiness checklist for a new language | [09](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/09-readiness-checklist.md) |

The translations are a machine-assisted draft and have **not yet had native review**. Their purpose is to show coverage and to speed up review, not to be shipped as they are.

## 7. Limits of this work

- Tested on Windows 11 only. Bedrock 1.26.71 was checked through its files, not in the game. Bedrock on Android, iOS and consoles was not examined.
- Bedrock's source is not public. The statements about it come from shipped files and an in-game test, and its open questions are listed in [04](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/04-bedrock-assessment.md).
- Font size and weight were judged against Minecraft's default font at one window size (1280 × 720) for Java, and on one Windows laptop screen for Bedrock.
- Every claim, with its evidence and its limits, is listed in [10](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/10-claims-and-evidence.md).

## 8. Related reports

All checked on 8 December 2026.

| Report | State |
|---|---|
| [MC-87751](https://bugs.mojang.com/browse/MC/issues/MC-87751) Unicode characters for some languages aren't displayed correctly (Thai, Tamil, Hindi, Kannada, ...) | Confirmed, unresolved, 9 votes |
| [MC-157148](https://bugs.mojang.com/browse/MC/issues/MC-157148) Combining characters do not render correctly, making some languages unusable | Confirmed, unresolved, 6 votes |
| [Minecraft Not Support Khmer Language](https://feedback.minecraft.net/hc/en-us/community/posts/47563395337613-Minecraft-not-support-khmer-language) (feedback) | 30 votes |
| [Rebuild Language](https://feedback.minecraft.net/hc/en-us/community/posts/11055735913101-Rebuild-Language) (feedback, about Khmer) | 10 votes |
| [Add Khmer Language and Text Shaping Support to Minecraft Bedrock](https://feedback.minecraft.net/hc/en-us/community/posts/50565329752589-Add-Khmer-Language-and-Text-Shaping-Support-to-Minecraft-Bedrock) (feedback) | 3 votes |

The feedback site lists six posts asking for Khmer.

## 9. Direct links

| What | Link |
|---|---|
| Everything (start here) | https://github.com/goldeniq-official/Minecraft-Khmer-Font |
| Executive summary (5 minutes) | https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/01-executive-summary.md |
| Java Edition root cause, with steps to reproduce | https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/02-java-root-cause.md |
| Java Edition design for discussion | https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/03-java-design-proposal.md |
| Bedrock Edition assessment | https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/04-bedrock-assessment.md |
| Font selection, licences, size and weight | https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/06-font-selection-and-licensing.md |
| Khmer Text mod: how to install, what was tested | https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/reference-code/khmer-text-mod/README.md |
| Downloads: the mod and the language packs | https://github.com/goldeniq-official/Minecraft-Khmer-Font/releases |
| What changed in Java Edition 26.4 and Bedrock Edition 1.26.71 | https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/13-update-java-26.4-bedrock-1.26.71.md |
| Translations, glossary, style guide, QA | https://github.com/goldeniq-official/Minecraft-Khmer-Font/tree/main/translations |
| Probe programs on the game's own libraries | https://github.com/goldeniq-official/Minecraft-Khmer-Font/tree/main/reference-code |
| Screenshots, how each was made, SHA-256 | https://github.com/goldeniq-official/Minecraft-Khmer-Font/tree/main/evidence |
| Every claim and its evidence | https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/docs/10-claims-and-evidence.md |

## 10. Terms and contact

Mojang and Microsoft may use, change and build in the author's material, royalty-free and without asking, under [LICENSE.md](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/LICENSE.md) §3. The one condition is that the credit "Chhit Sungchhay (GoldenIQ)" is kept. The fonts belong to their makers (Kantumruy Pro: Tep Sovichet and Wei Huang; Battambang: Danh Hong) and come under the SIL Open Font License 1.1 ([NOTICE.md](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/NOTICE.md)). Mojang would build its own implementation and is under no obligation to use any of it. The author is glad to test pre-release builds with Khmer-speaking players and to organise Khmer reviewers on Crowdin.

Chhit Sungchhay (GoldenIQ) · Minecraft: Golden_IQ · yr.goldeniq@gmail.com · Cambodia

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](https://github.com/goldeniq-official/Minecraft-Khmer-Font/blob/main/LICENSE.md).
