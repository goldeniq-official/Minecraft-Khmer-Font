# Java Edition: why Khmer is drawn incorrectly

| | |
|---|---|
| Build examined | Minecraft: Java Edition 26.2 (`version.json`: released 2026-06-16, protocol 776, resource pack format 88), Windows 11 x64 |
| Why 26.2 | Every measurement in this repository was made on one build so that the results agree. The same causes were found again in 26.4 and 26.4.1-rc-4 on 17 December 2026; the differences are in [13](13-update-java-26.4-bedrock-1.26.71.md). |
| Method | The client was read with Mojang's official mappings, for analysis only. This document quotes class and method names and short constants; it reproduces no Mojang source code. |
| Evidence labels | [B] read in the 26.2 client bytecode · [P] measured by the probe in [reference-code/java-probe](../reference-code/README.md) · [A] read in the 26.2 asset index or library manifest · [R] reported by others, not re-tested |

## 1. The text pipeline

```mermaid
flowchart TD
    A["Component or String"]:::base --> B["StringDecomposer.iterateFormatted<br/>one call per code point"]:::base
    B --> C["FormattedCharSequence<br/>(bidi reordering for RTL languages only)"]:::base
    C --> D["Font.prepareText → PreparedTextBuilder.accept<br/>glyph = FontSet.getGlyph(code point)<br/>x += advance"]:::bad
    C --> E["StringSplitter<br/>width = sum of advances<br/>break only after a space or at a newline"]:::bad
    C --> F["EditBox / TextFieldHelper: one code point<br/>MultilineTextField: one UTF-16 unit"]:::bad
    classDef base fill:#e8edf3,color:#111,stroke-width:0px
    classDef bad fill:#f9dcdc,color:#111,stroke-width:0px
```

At every stage the unit of text is a single Unicode code point [B]. Nothing in the pipeline represents a syllable, a grapheme cluster or a shaped glyph. The red steps are where Khmer fails; sections 2.1 to 2.5 explain each one.

## 2. Five root causes

### 2.1 One glyph per code point, no shaping [B]

`Font.PreparedTextBuilder.accept(int position, Style style, int c)` looks up the glyph for `c` and advances the pen by its width. There is no reordering, no mark attachment (OpenType GPOS), no substitution (GSUB) and no kerning. For Khmer this has four visible effects:

- Pre-base vowels appear on the wrong side. In `កេ` (U+1780 U+17C1) the vowel belongs to the left of the consonant; Minecraft draws it on the right.
- Subscripts never form. In `ក្ក` (KA, COENG, KA) the second KA should become a small form under the first; Minecraft draws the COENG sign as its own glyph followed by a full-size KA.
- Split vowels and above or below marks take their own advance and sit beside the consonant.
- COENG RO (`្រ`) belongs before the base consonant (`ក្រ`); Minecraft draws it after.

Mazer Client Mod's `KhmerShapingSpikeTest` (5 October 2026) recorded that `StringDecomposer` passes `កេ` to the renderer as `[U+1780, U+17C1]` and `ក្ក` as `[U+1780, U+17D2, U+1780]`, in typed order.

### 2.2 Only glyphs listed in the `cmap` can be drawn [B][P]

`com.mojang.blaze3d.font.TrueTypeGlyphProvider` builds its code point → glyph index map by walking the font's character map (`FT_Get_First_Char`, `FT_Get_Next_Char`) and loads glyphs with `FT_Load_Glyph(face, index, …)`. A glyph that has no code point of its own can never be drawn. In a Khmer OpenType font those are the glyphs Khmer needs most: subscript consonants, ligatures and contextual vowel forms, which a shaper reaches through the font's GSUB table.

| Font | Glyphs | In the `cmap` (drawable by Minecraft) | Not in the `cmap` | Of those, produced by GSUB |
|---|---|---|---|---|
| Battambang 8.001 (OFL) | 360 | 203 | 157 | 152 |
| Kantumruy Pro (OFL) | 531 | 363 | 168 | 163 |

GSUB outputs were counted with fontTools over single, multiple, alternate and ligature lookups; the remainder are `.notdef` and a few forms no lookup produces. Each of the probe's eight test words needs between 1 and 12 of these glyphs (`ព្រះរាជាណាចក្រកម្ពុជា`, "Kingdom of Cambodia", needs 12). A resource pack therefore cannot fix Khmer by supplying a better font. [khmer-ttf-repro-pack](../reference-code/khmer-ttf-repro-pack/) reproduces this in game; it was run on 8 December 2026 and the Khmer stayed unshaped ([image](../evidence/java-26.2-km_kh-with-ttf-pack-x3.png)).

### 2.3 The default font has Khmer only as Unifont cells [A][P]

`assets/minecraft/font/default.json` includes `space`, then `default` (bitmap, `uniform: false`), then `unifont`. The `unifont` definition loads GNU Unifont 17.0.01 (`font/unifont.zip`, 114,432 code points) through the `unihex` provider. The Khmer and Khmer Symbols blocks are covered with 16 × 16 bitmaps. `UnihexProvider` trims empty columns and gives each glyph an advance of `width / 2 + 1` GUI units, so every dependent vowel and every COENG occupies its own cell. This is the yellow row in [the evidence image](../evidence/java-26.2-khmer-before-after.png).

### 2.4 Lines break only at spaces [B][P]

`StringSplitter.LineBreakFinder.accept` records a break opportunity only at a space and forces one at a newline. When a line has no space, it breaks at whichever code point overflows. Khmer separates phrases with spaces but writes the words of a phrase together. As a result:

- a long Khmer phrase breaks at an arbitrary code point, often inside a syllable, so a COENG can end one line and its consonant begin the next;
- the width used for wrapping is the sum of unshaped advances, which is wrong (2.1).

ICU4J 78.3 is already on the 26.2 classpath (`com.ibm.icu:icu4j:78.3`) and contains `brkitr/khmerdict.dict`. In the probe's test sentence it finds 17 break opportunities; `LineBreakFinder` finds 1.

### 2.5 The cursor moves by code point or code unit [B]

`EditBox` (chat, anvil, command block, search fields) and `TextFieldHelper` (signs) move the cursor with `Util.offsetByCodepoints(text, cursor, delta)`. `MultilineTextField` (books) adds or subtracts one UTF-16 unit. In Khmer the cursor can stop inside a syllable, for example between COENG and the consonant it subscripts. Backspace then deletes half a syllable and leaves an orphan COENG. Selection highlighting and hit-testing (`Font.width` of a substring) inherit the same error.

## 3. What is not the problem

| Area | Status |
|---|---|
| Encoding | Khmer is in the Basic Multilingual Plane (U+1780–17FF, U+19E0–19FF). Chat, signs, books and commands carry it unchanged. |
| Network protocol | No change needed. Length limits count UTF-16 units, and a Khmer word uses 2–3 times as many code units as it has visible syllables, so players fit less text on a sign or a book page. It does not block Khmer. |
| Text direction | Khmer is left to right; `bidirectional` stays `false`. |
| Language registration | `pack.mcmeta` (`language` map) → `LanguageInfo(region, name, bidirectional)` → `LanguageManager`. A resource pack can already add `km_kh`, so Khmer strings can be loaded today. Only their rendering is wrong. |

## 4. Precedent inside the game

`FormattedBidiReorder.reorder` and `Font.bidirectionalShaping` already run ICU4J's `Bidi` and `ArabicShaping` for right-to-left languages [B]. That works because Unicode encodes Arabic contextual forms as presentation forms (U+FB50–FEFF), which can be drawn one code point at a time. Khmer has no presentation forms: its subscripts, reordered vowels and ligatures exist only as glyphs inside OpenType fonts. The same is true of Devanagari, Kannada, Tamil, Myanmar and Sinhala. These scripts need a shaping engine.

The font system also supports language-specific glyph choices (`FontOption.JAPANESE_VARIANTS`, filter `"jp"`, with the option `japaneseGlyphVariants`). The same mechanism could serve a Khmer font option later if one were needed.

## 5. The shaping engine is already in the game [A][P]

The 26.2 version manifest lists `org.lwjgl:lwjgl-freetype:3.4.1-mojang-2.15.0.3`. Its native libraries export the HarfBuzz API next to FreeType:

| Platform | Library | Exported `hb_*` symbols | `hb_shape` | `hb_ft_font_create` | Tool used |
|---|---|---|---|---|---|
| Windows x64 | `freetype.dll` | 563 | yes | yes | PE export names |
| Linux x64 | `libfreetype.so` | 551 | yes | yes | `llvm-nm -D --defined-only` |
| macOS arm64 | `libfreetype.dylib` | 558 | yes | yes | `llvm-objdump --macho --exports-trie` |

`hb_version_string()` returns `14.4.0` when called through these natives (Windows x64).

The game does not ship Java classes for this API, but they are not needed: LWJGL's core can call the functions by address, which is how the [Khmer Text mod](../reference-code/khmer-text-mod/README.md) shapes inside the game. The probe uses the ready-made bindings instead. LWJGL publishes them as `org.lwjgl:lwjgl-harfbuzz` (version 3.4.1 matches the game's LWJGL; Java classes only; BSD-3-Clause). With `Configuration.HARFBUZZ_LIBRARY_NAME` set to `"freetype"`, the bindings use the FreeType library the game has already loaded, so no new native code is needed. [KhmerProbe.java](../reference-code/java-probe/KhmerProbe.java) opens the font the way `TrueTypeGlyphProvider` does (`FT_New_Memory_Face`), wraps the `FT_Face` with `hb_ft_font_create_referenced`, and shapes all eight test words correctly.

```mermaid
flowchart LR
    M["Minecraft 26.2 manifest"]:::base --> N["lwjgl-freetype 3.4.1-mojang<br/>natives: FreeType + HarfBuzz 14.4.0"]:::good
    J["Called by address with LWJGL core (the mod)<br/>or with lwjgl-harfbuzz (the probe)"]:::new --> N
    N --> S["hb_shape on the game's own FT_Face"]:::good
    I["ICU4J 78.3 (already shipped)<br/>line breaks, grapheme clusters"]:::good
    classDef base fill:#e8edf3,color:#111,stroke-width:0px
    classDef good fill:#d9f0df,color:#111,stroke-width:0px
    classDef new fill:#fff1c7,color:#111,stroke-width:0px
```

### Limits of this finding

- It shows that the shipped binaries can be used this way. It does not show that Mojang's build configuration guarantees the HarfBuzz exports in future builds, or that this is the integration Mojang should choose. Mojang controls that build.
- `TrueTypeGlyphProvider` serialises glyph loading with `synchronized (face)`, which only coordinates Java callers using the same monitor. A HarfBuzz font that shares the `FT_Face` must follow the same lock (or use its own face) and must be destroyed before `FT_Done_Face`. See [03 §6](03-java-design-proposal.md).
- Shaping was run on Windows x64 only. On Linux and macOS the exports were listed, not called.
- HarfBuzz (Old MIT licence), FreeType (FTL) and ICU (Unicode licence) are already shipped with the game. `lwjgl-harfbuzz` is BSD-3-Clause, like the other LWJGL modules.

## 6. How to reproduce

1. In [reference-code/java-probe](../reference-code/README.md), run `java Fetch.java`, then `java -Dstdout.encoding=UTF-8 -cp "lib/*" KhmerProbe.java` (JDK 21 or newer). `Fetch` downloads the libraries from `libraries.minecraft.net` and checks each file against the SHA-1 in the 26.2 manifest.
2. Install the [Khmer language pack](../translations/java/resource-pack/) as a resource pack and choose ខ្មែរ (កម្ពុជា) under Options › Language. Result: the language appears in the list and the menus, chat, tooltips, toasts and the death screen appear in unshaped Unifont Khmer ([image](../evidence/java-26.2-km_kh-pack-in-game.png)). The text is small, and each COENG (U+17D2) is drawn as a separate comma-like mark: `ម្នាក់` ("alone") appears as `ម,នាក់`.
3. Add [khmer-ttf-repro-pack](../reference-code/khmer-ttf-repro-pack/) on top. Result: Khmer now comes from Battambang through a `ttf` provider and is still unshaped (2.2) ([image](../evidence/java-26.2-km_kh-with-ttf-pack-x3.png)). This changes how words read, not only how they look:

| Text in the file | Code points | What the player sees |
|---|---|---|
| `លេងម្នាក់ឯង` (Singleplayer) | … 1798 17D2 1793 … | The COENG is drawn as a small mark under `ម` that looks like the vowel `ុ`, and `ន` stays full size: the word reads as `មុនាក់` |
| `ចាកចេញពីហ្គេម` (Quit Game) | … 17A0 17D2 1782 17C1 1798 | The COENG again looks like `ុ`, and the vowel `េ` is drawn after `ម` instead of before it: `ហ្គេម` reads as `ហុគមេ` |

The strings in the file are correct; the fault is in drawing.
4. Type `ស្ត្រី` or `ក្រុមហ៊ុន` in chat or on a sign, move the cursor with the arrow keys and press Backspace (2.5).

5. To see the same screens drawn correctly, remove `khmer-ttf-repro-pack`, install Fabric Loader and put the [Khmer Text mod](../reference-code/khmer-text-mod/README.md) in `mods`. The current mod is for Java Edition 26.4; version 1.0.0, for 26.2, is in this repository's history (commit `1c1d7c6`). Result: menus, chat, signs and books are shaped, the cursor and Backspace step over whole syllables, and lines no longer cut a syllable ([image](../evidence/java-26.2-khmer-text-mod-in-game.png)). The mod changes only how text is drawn, measured and edited, and with the five causes above removed, every screen tested shows correct Khmer.

Steps 2 to 4 were run on Java Edition 26.2 without mods, and step 5 with Fabric Loader 0.19.5, on Windows 11 on 8 December 2026. Khmer typed in chat arrives as ordinary characters and is drawn unshaped until step 5.

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
