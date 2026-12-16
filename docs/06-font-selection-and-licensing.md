# Khmer font: selection and licensing

Recommendation: Battambang by Danh Hong (version 8.001), under the SIL Open Font License 1.1.

Battambang belongs to the same design family as *Khmer OS Battambang*, a body-text face widely used in Cambodia. It is by the same designer, its sources are public, it comes in five weights, and it has no Reserved Font Name.

One condition, found in the game (§7): Battambang needs more height than Minecraft's 9-unit line gives. If the line stays at 9 units ([03 §10](03-java-design-proposal.md), option B), Kantumruy Pro, also under the SIL Open Font License 1.1, fitted on every Java Edition 26.2 screen tested and is the better choice. Battambang stays the recommendation for a taller line (option C) and as the base of a pixel face (option D).

> This document records facts read from the font files and their licence texts on 8 December 2026. It is not legal advice; Mojang's and Microsoft's legal review decides.

## 1. Candidates

| | Battambang (recommended) | Khmer OS Battambang | Kantumruy Pro (reference) |
|---|---|---|---|
| Designer | Danh Hong | Danh Hong | Tep Sovichet and Wei Huang |
| Version / date | 8.001 (copyright 2019) | 1.10 (2007) | 2022 |
| Licence | SIL OFL 1.1, no Reserved Font Name | LGPL 2.1 or later (name table). The project repository LICENSE file is LGPL-3.0. | SIL OFL 1.1 |
| Copyright holder (verbatim) | "Copyright 2019 The Battambang Khmer Project Authors (https://github.com/danhhong/Battambang)" | "Copyright 2007 Danh Hong" (name table); "Danh Hong and Open Forum of Cambodia" (project README) | "Copyright 2022 The Kantumruy Project Authors (https://www.github.com/sovichet/kantumruy-pro)" |
| Trademark | none declared | "Khmer OS Battambang is a trademark of Danh Hong." (name ID 7) | none declared |
| Design sources | `Source/Battambang.glyphs` (public) | none: binary TTF only | public |
| Weights | Thin, Light, Regular, Bold, Black | Regular (Bold in a separate macOS build) | several (Google Fonts) |
| Where | github.com/danhhong/Battambang · Google Fonts | github.com/KhmerSoftwareInitiative/khmer-unicode-fonts | Google Fonts |
| Glyphs | 360 | 730 | 531 |
| Khmer U+1780–17FF (114 assigned) | 104: lacks only U+17F0–17F9 (Lek Attak divination numerals, very rare) | 114 | 100 |
| Khmer Symbols U+19E0–19FF (lunar dates) | 0 | 32 | 0 |
| Basic Latin | complete | complete | complete |
| General punctuation | lacks U+2013, U+2014, U+2026, U+201C/D | complete | complete |
| `fsType` (embedding) | 0 (installable) | 0 (installable) | 0 |
| Shapes correctly with Minecraft's HarfBuzz (probe) | yes | yes | yes |

![The three candidates shaped by Minecraft 26.2's own HarfBuzz](../evidence/font-candidates-shaped.png)

*(The box in the Battambang line is U+2014 EM DASH, which Battambang lacks. In Minecraft that character would come from the next provider in the font stack, see [03 §3](03-java-design-proposal.md).)*

## 2. Why Battambang (OFL), not Khmer OS Battambang (LGPL)

1. Mojang already ships an OFL font. GNU Unifont in `minecraft:font/unifont.zip` is licensed to Mojang under "the SIL Open Font License version 1.1 and … the GPL with the GNU font embedding exception" (its bundled `LICENSE.txt`). An OFL Khmer font follows a licensing path Mojang already uses.
2. The OFL is written for fonts bundled with software. It permits use, bundling, embedding and redistribution with any software, including commercial software. The obligations are to include the copyright notice and licence, not to sell the font by itself, and to keep modified versions under the OFL without using any Reserved Font Name (Battambang declares none).
3. The LGPL is written for software libraries. Shipping an LGPL font inside a proprietary game is generally possible, since Minecraft already ships LGPL code such as OpenAL Soft inside LWJGL. But it raises questions that the OFL avoids: what counts as the "source" of a font that exists only as a TTF, the obligation to let users replace or modify it, and whether a derived pixel version must also be LGPL.
4. The name "Khmer OS Battambang" is a declared trademark. The font file itself says so. Showing that name in Minecraft (for example in a credits or font menu) would need the holder's permission. "Battambang" under the OFL carries no such statement.
5. Public design sources. A pixel-art derivative ([03 §10](03-java-design-proposal.md), option D) can be built from `Battambang.glyphs` under the OFL. There is nothing to start from for Khmer OS Battambang except a binary.
6. Same designer, same family look. Players who know Khmer OS Battambang will recognise Battambang.

### What Battambang lacks, and why it does not matter
- U+17F0–17F9 (Lek Attak numerals used in divination) and U+19E0–19FF (lunar-date symbols): very rare in game text. Unifont, already in the stack, still provides a fallback glyph.
- Dashes, ellipsis and curly quotes: Minecraft's default bitmap font already provides these, and the run itemizer simply takes them from there.

## 3. If Mojang prefers Khmer OS Battambang

That is possible, with three steps:
1. Ship the TTF unmodified, as a separate file, with the LGPL text and the copyright notices of Danh Hong and the Open Forum of Cambodia (the README asks distributors to acknowledge both).
2. Do not use the name "Khmer OS Battambang" in the product UI without permission from Danh Hong (trademark).
3. Preferably, ask the copyright holders to relicense the font under the OFL. A request to add the Khmer OS fonts to Google Fonts, which requires the OFL, was opened on 31 October 2026 (google/fonts issue #11203). Its automated triage notes that the repository has no design sources, and the relicence question is still open.

## 4. Licence obligations checklist for Battambang (OFL 1.1)

- [ ] Ship `OFL.txt` (copyright line + licence) with the font, or in Minecraft's third-party notices, as is done for Unifont.
- [ ] Keep the font's internal copyright and licence name records unchanged.
- [ ] If the font is modified (subset, hinting, pixel version), the result stays OFL 1.1. The family name may stay "Battambang" because there is no Reserved Font Name, but a clearly distinct name for a pixel version (for example "Minecraft Khmer") is good practice.
- [ ] Do not sell the font file on its own (shipping it inside Minecraft is fine).

## 5. A Minecraft-style Khmer face (optional follow-up)

[03 §10](03-java-design-proposal.md) explains why a 9-unit pixel line is too small for stacked Khmer. A dedicated pixel face would be:
- drawn on a 12–16 px grid, with consonants about 7 px tall to match Latin capitals, and subscripts and above-vowels in the space above and below;
- built as an OpenType font (pixel squares as outlines) with GSUB/GPOS copied from Battambang's sources, so HarfBuzz shapes it exactly like Battambang;
- licensed OFL 1.1 as a Battambang derivative.

The author can coordinate Cambodian type designers and native reviewers for this if Mojang wants it.

## 6. The font in Mazer Client Mod

Mazer Client Mod (the proof of concept) ships Kantumruy Pro (OFL 1.1) with its licence in `mazerclient/font-licenses/OFL-KantumruyPro.txt`. The Khmer Text mod in this repository ([khmer-text-mod](../reference-code/khmer-text-mod/README.md)) uses the same font, in the Medium weight, for the reason measured in §7; its licence travels inside the jar.

## 7. Fit in Minecraft's 9-unit line

Minecraft lays text out on lines 9 units apart, with the baseline 7 units down. Khmer stacks vowels above and subscripts below the base letter, so what matters is how far the ink reaches above and below the baseline. Measured by [LineFit](../reference-code/java-probe/LineFit.java) with Java's text layout, which shapes Khmer: each of the 7,428 distinct Khmer words (runs without spaces) in the Java translation is laid out on its own, and the table gives the 95th percentile over words, in ems. The base consonant height is the ink height of ក alone. Fonts: the files in `reference-code/java-probe/fonts/`.

| Font | Ink above baseline | Ink below baseline | Base consonant height |
|---|---|---|---|
| Battambang 8.001 | 1.048 | 0.511 | 0.639 |
| Kantumruy Pro | 0.910 | 0.468 | 0.594 |

Kantumruy Pro is about 12 % shorter from top to bottom for a base letter of nearly the same size. In the game, with the demonstration mod:

- Battambang at 9 units to the em: in the world list, subscripts and the line below run into each other.
- Kantumruy Pro at 8 units to the em: the lines stay apart on every screen tested, and base letters are about 5 units tall, which reads clearly at GUI scale 2 and above.

![The world list drawn with Battambang at 9 units to the em and with Kantumruy Pro at 8](../evidence/java-26.2-line-fit-battambang-vs-kantumruy-x3.png)

Size, measured over the 2,403 Khmer strings of the Java translation, each wrapped at 150 units and drawn line under line 9 units apart; a pair of lines "overlaps" when ink from both covers at least one square unit:

| Kantumruy Pro, units to the em | Base letter height (units) | Line pairs that touch | Line pairs that overlap |
|---|---|---|---|
| 7.5 | 4.5 | 2 % | 0 % |
| 8 | 4.8 | 9 % | 0.2 % |
| 8.5 | 5.0 | 30 % | 2.9 % |
| 9 | 5.4 | 38 % | 8.9 % |
| 10 | 5.9 | 45 % | 20.8 % |

At 8 units to the em the Khmer base letter (4.8 units) is about as tall as Minecraft's lowercase x (5 units), and lines almost never meet. A larger size makes lines run into each other; a smaller one makes Khmer smaller than the Latin text beside it. 8 is the balance.

Weight and shadow. At the same size, the Regular weight looked lighter than Minecraft's letters, whose strokes are a whole unit wide. Ink per unit of line length: Minecraft's Latin 2.16, Kantumruy Pro Regular 1.54, Medium 2.13, Bold 3.07 (same measurement at GUI scales 2 and 3). Medium matches Minecraft's letters and costs little room: line pairs that overlap go from 0.2 % to 0.5 %. Minecraft also draws every glyph's shadow one unit down and right: right for its pixel letters, but behind thin, smooth Khmer strokes it showed as a blurred second image. The demonstration mod therefore uses Kantumruy Pro Medium at 8 units to the em with a half-unit shadow (and a half-unit bold offset, as before):

![Chat at GUI scale 3, before and after: Kantumruy Pro Regular with a 1-unit shadow, then Kantumruy Pro Medium with a half-unit shadow](../evidence/java-26.2-khmer-weight-and-shadow-x2.png)

Coverage: Kantumruy Pro lacks U+17A3 and U+17A4, two independent vowels that Unicode deprecates, and the Lek Attak numerals U+17F0–17F9, which Battambang also lacks. Unifont, already in the font stack, still provides fallback glyphs for them. Its licence obligations are the same as Battambang's (§4), with the copyright line "Copyright 2022 The Kantumruy Project Authors (https://www.github.com/sovichet/kantumruy-pro)".

## Sources
- Kantumruy Pro: https://github.com/google/fonts/tree/main/ofl/kantumruypro
- Battambang repository and licence: https://github.com/danhhong/Battambang (`OFL.txt`, `Release/ttf/*`, `Source/Battambang.glyphs`)
- Google Fonts metadata: https://github.com/google/fonts/blob/main/ofl/battambang/METADATA.pb
- Khmer OS fonts: https://github.com/KhmerSoftwareInitiative/khmer-unicode-fonts (README, LICENSE, `fonts/v5.0/KhmerOS_battambang.ttf`; the repository's v5.0 folder holds font version 1.10)
- Google Fonts request "Khmer OS": https://github.com/google/fonts/issues/11203
- SIL Open Font License 1.1 and FAQ: https://openfontlicense.org
- GNU Unifont licence as shipped by Minecraft: `font/unifont.zip` → `LICENSE.txt` (asset hash `ccd5ac4767ce0a9c71d1dd62f2dc25449789b5dd`)

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
