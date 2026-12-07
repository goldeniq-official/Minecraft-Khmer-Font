# Khmer font: selection and licensing

Recommendation: Battambang by Danh Hong (version 8.001), under the SIL Open Font License 1.1.

Battambang belongs to the same design family as *Khmer OS Battambang*, a body-text face widely used in Cambodia. It is by the same designer, its sources are public, it comes in five weights, and it has no Reserved Font Name.

> This document records facts read from the font files and their licence texts on 8 December 2026. It is not legal advice; Mojang's and Microsoft's legal review decides.

## 1. Candidates

| | Battambang (recommended) | Khmer OS Battambang | Kantumruy Pro (reference) |
|---|---|---|---|
| Designer | Danh Hong | Danh Hong | Kantumruy Project Authors (sovichet) |
| Version / date | 8.001 (copyright 2019) | 1.10 (2007) | 2022 |
| Licence | SIL OFL 1.1, no Reserved Font Name | LGPL 2.1 or later (name table). The project repository LICENSE file is LGPL-3.0. | SIL OFL 1.1 |
| Copyright holder (verbatim) | "Copyright 2019 The Battambang Khmer Project Authors (https://github.com/danhhong/Battambang)" | "Copyright 2007 Danh Hong" (name table); "Danh Hong and Open Forum of Cambodia" (project README) | "Copyright 2022 The Kantumruy Project Authors" |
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

Mazer Client Mod (the proof of concept) ships Kantumruy Pro (OFL 1.1) with its licence in `mazerclient/font-licenses/OFL-KantumruyPro.txt`. Nothing in this report depends on that choice; Battambang is the recommendation for Minecraft.

## Sources
- Battambang repository and licence: https://github.com/danhhong/Battambang (`OFL.txt`, `Release/ttf/*`, `Source/Battambang.glyphs`)
- Google Fonts metadata: https://github.com/google/fonts/blob/main/ofl/battambang/METADATA.pb
- Khmer OS fonts: https://github.com/KhmerSoftwareInitiative/khmer-unicode-fonts (README, LICENSE, `fonts/v5.0/KhmerOS_battambang.ttf`; the repository's v5.0 folder holds font version 1.10)
- Google Fonts request "Khmer OS": https://github.com/google/fonts/issues/11203
- SIL Open Font License 1.1 and FAQ: https://openfontlicense.org
- GNU Unifont licence as shipped by Minecraft: `font/unifont.zip` → `LICENSE.txt` (asset hash `ccd5ac4767ce0a9c71d1dd62f2dc25449789b5dd`)

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
