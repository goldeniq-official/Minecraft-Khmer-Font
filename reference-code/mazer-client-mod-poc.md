# Proof of concept: Khmer in Mazer Client Mod

Mazer Client Mod is a Fabric mod for Minecraft: Java Edition 1.21.9 to 26.3. Since 5 October 2026 it has drawn Khmer shaped in chat, signs, books, name tags and its own menus, and it ships a Khmer translation of its interface (1,408 strings). This page explains how it works, to show that shaped Khmer is possible inside Minecraft's renderer and what a player sees. It is not a design for Mojang: a mod cannot change the renderer's one-glyph-per-code-point model, so it works around it. The design proposed for Mojang is in [03](../docs/03-java-design-proposal.md). A small standalone mod for Java Edition 26.4, which keeps the idea of one glyph per syllable but shapes with the game's own HarfBuzz and breaks lines between words, is in [khmer-text-mod](khmer-text-mod/README.md).

## 1. The idea: one shaped glyph per syllable

Vanilla draws one glyph per code point. All of Khmer's reordering and stacking happens inside one orthographic syllable ([05 §3](../docs/05-khmer-script-primer.md)). So the mod:

1. cuts Khmer text into syllables;
2. gives each distinct syllable its own code point in the Supplementary Private Use Area (from U+F0000);
3. answers that code point with a glyph whose picture is the whole syllable, shaped.

Vanilla then draws, measures and caches these glyphs as usual: colour, shadow, bold and the glyph atlas all keep working.

## 2. Parts

| Class | Minecraft-free? | Job |
|---|---|---|
| `KhmerClusters` | yes | Finds syllable boundaries; maps each distinct syllable to a code (U+F0000 + n) and back. Open-addressing table; a known syllable is looked up without allocating. |
| `KhmerShaper` | yes | Lays a syllable or string out with Kantumruy Pro (OFL 1.1) through Java's own text layout (`java.awt.font.TextLayout`, which uses HarfBuzz in the JDK) and rasterizes it white on transparent. |
| `KhmerGlyph` | no | Wraps a shaped syllable as a Minecraft glyph: 9 units to the em, baseline 7 units down (the default font's metrics), 4 pixels per unit. |
| `FontStorageKhmerMixin` | no | Hooks `FontSet.computeGlyphInfo`: a syllable code gets its `KhmerGlyph`, in every font. |
| `TextRendererKhmerMixin` + `KhmerVisitor` | no | Hooks `Font` drawing and `prepareText`: Khmer characters are held until their syllable ends, then passed on as the syllable's code. Strings without Khmer take the original call. |
| `TextHandlerKhmerMixin`, `TextHandlerTrimKhmerMixin` + `KhmerMeasure` | no | Hook `StringSplitter`: widths count each syllable at its shaped width (on its first character, the others weigh 0), so wrapping, trimming and cursor positions match what is drawn and never cut a syllable. |
| `UtilKhmerCursorMixin` | no | Hooks `Util.offsetByCodepoints`: arrow keys, Backspace, Delete and Shift-select in text fields, signs and books step over a whole syllable. |
| `KhmerText` | no | For the mod's own menus: shapes a whole label once on a background thread at the exact screen pixel size and draws it as one texture (at most 256 cached, least recently used freed). |

About 830 lines of Khmer-specific code in total. Shaping and glyph creation catch every error and fall back to vanilla drawing, so a font or layout fault shows unshaped Khmer instead of crashing.

## 3. Safety limits (server text is untrusted)

Any server can send chat, so a hostile server could invent endless "syllables" to fill the glyph atlas. A security review (commit of 5 October 2026) added hard caps:

| Limit | Value | Past it |
|---|---|---|
| Distinct syllables that get a glyph | 8,192 (real Khmer uses a few thousand) | drawn as before (one code point at a time), never broken |
| Characters in one syllable | 12 | same |
| Cached menu textures (`KhmerText`) | 256 | least recently drawn freed between frames |

## 4. Tests

| Test class | Cases | Covers |
|---|---|---|
| `KhmerClustersTest` | 6 | syllable boundaries, stable codes in the PUA, no allocation on lookup, cursor steps, the hostile-text limits |
| `KhmerShaperTest` | 5 | only Khmer is shaped; pre-base vowel and COENG RO drawn before the base; COENG + consonant becomes a subscript; raster has ink |
| `KhmerMeasureTest` | 5 | English measured exactly as before; syllable widths; lines break where shaped text ends |
| `KhmerVisitorTest` | 4 | non-Khmer untouched; one glyph per syllable; style changes end a run; no allocation |
| `KhmerCutTest` | 2 | labels and text boxes never cut a Khmer letter |
| `KhmerShapingSpikeTest` | 1 | records that vanilla draws Khmer in typed order, unshaped |

Regression: the mod's English screens were compared pixel by pixel before and after the change: 0 pixels differed. The mod's in-game stress test (every feature on, particle storms, mobs, menus) covers its supported Minecraft versions.

## 5. What this proves, and its limits

What it shows: shaped Khmer works in Minecraft's own renderer, with vanilla styles (colour, shadow, bold), for real players, on versions 1.21.9 to 26.3.

Its limits, and why Mojang should not copy it:

| Limit | Why it does not matter in a mod, but matters for Mojang |
|---|---|
| Uses Private Use Area code points | A mod can claim them; the game itself should not, since players and other packs use the PUA. |
| One picture per syllable | Fine for Khmer (shaping is per syllable), but Indic scripts and Myanmar need shaping across larger units; real per-run shaping ([03](../docs/03-java-design-proposal.md)) handles all of them. |
| Uses Java's AWT text stack | AWT is available on desktop JDKs, but a game renderer should shape with the same FreeType face it rasterizes with (HarfBuzz from Minecraft's FreeType, as in [KhmerProbe](java-probe/KhmerProbe.java)). |
| Lines still break only at spaces (or, in a long spaceless line, at the width limit between syllables) | Correct word breaking needs ICU's dictionary ([03](../docs/03-java-design-proposal.md)); the [Khmer Text mod](khmer-text-mod/README.md) does this in 26.4. |
| One font (Kantumruy Pro) | Measured in the game, Kantumruy Pro fits Minecraft's 9-unit line and Battambang does not; Battambang suits a taller line ([06 §7](../docs/06-font-selection-and-licensing.md)). |

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
