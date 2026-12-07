# Evidence images

Each image was made by a program in this repository, by an earlier version of one, or cut from a public game release, as the table says. The SHA-256 hashes identify each file; for images made by a current program, a rerun can be compared with them.

| File | Size (px) | What it shows | How it was made | SHA-256 |
|---|---|---|---|---|
| `java-26.2-khmer-before-after.png` | 1500 × 2502 | Eight Khmer words three ways: Java 26.2's default font (Unifont, yellow); any Khmer TrueType font drawn one glyph per code point, as the game does (red); the same font shaped by HarfBuzz from Minecraft's own FreeType natives (green). | `java -cp "lib/*" KhmerProbe.java <path to Minecraft's unifont.zip>` ([reference code](../reference-code/README.md)). A rerun on 8 December 2026 gave a byte-identical file. | `28ca245f734d59bf7afbae401982e06b8a7264564e40e91a537a530d4f7dc4fc` |
| `font-candidates-shaped.png` | 1500 × 846 | Battambang (recommended), Khmer OS Battambang and Kantumruy Pro shaping the same lines, including mixed Latin and Khmer split into runs by script | `java -cp "lib/*" FontCompare.java` (identical to `output/font-compare.png`; two reruns on 8 December 2026 gave the same file) | `e3448ea12188ce740786582dca023d387ec101442b2d4ed335fb70bed8d66c36` |
| `mixed-script-line-shaped-as-one-run-WRONG.png` | 1500 × 846 | The failure to avoid: a line with Latin first and then Khmer, passed to HarfBuzz as one run. HarfBuzz takes the script from the first letters (Latin), so the Khmer stays unshaped. Text must be split by script before shaping ([03](../docs/03-java-design-proposal.md)). | An earlier version of `FontCompare` that shaped each line as one buffer with `hb_buffer_guess_segment_properties` | `63f1a0c0c3b98032a3769aee91aed6e001136c3bbfea6f278e4d774faaffdcc7` |
| `bedrock-1.26.65-glyph_17-rows-17B0-17DF-x3.png` | 768 × 144 | Three of the sixteen rows (U+17B0–17DF) of Bedrock's bitmap page `glyph_17.png`, enlarged three times. Dependent vowels and signs are drawn on dotted circles, the usual look for marks without a base. | Extracted from `Content/data/resource_packs/vanilla/__brarchive/font.brarchive` of Bedrock 1.26.65 for Windows (format in [04](../docs/04-bedrock-assessment.md)); rows 11–13 cropped and scaled 3× with nearest-neighbour. Only this excerpt is included. | `e1681e58343163b935a4702981ee78a539749049a7823170efaef444e8c942c4` |

Versions behind the Java images: Minecraft: Java Edition 26.2 libraries, LWJGL 3.4.1, `lwjgl-freetype 3.4.1-mojang-2.15.0.3` (HarfBuzz 14.4.0 inside), `lwjgl-harfbuzz 3.4.1`, ICU4J 78.3; Battambang 8.001, Khmer OS Battambang 1.10, Kantumruy Pro (Google Fonts). JDK: OpenJDK 21.0.12 on Windows 11 x64.

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
