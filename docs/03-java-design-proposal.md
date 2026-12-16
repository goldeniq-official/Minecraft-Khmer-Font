# Java Edition: a design for complex-script text (for discussion)

> This document describes one way to address the root causes in [02](02-java-root-cause.md), so that the size of the work can be judged. Mojang owns its engine and will choose its own design; nothing here is offered as code to merge. Class names refer to Minecraft: Java Edition 26.2 with Mojang's official names. New names are marked *(new)*. In 26.4 the same classes do the same work, with three differences listed in [13 §1](13-update-java-26.4-bedrock-1.26.71.md).

## 1. Goals and non-goals

### Goals

1. Khmer (and Devanagari, Kannada, Tamil, Thai, Lao, Myanmar, Sinhala…) render correctly wherever vanilla draws text: menus, chat, signs, books, name tags, scoreboards, titles, advancements, tooltips, item names, command feedback.
2. Width, wrapping, trimming, cursor movement, selection and hit-testing agree with what is drawn.
3. Latin, Cyrillic, CJK, Hangul and the other existing scripts look exactly as they do today, pixel for pixel, and cost no more frame time.
4. Untrusted text from servers cannot exhaust memory or the glyph atlas.

### Non-goals for a first release

- Vertical text, justification, hyphenation.
- Changing the bitmap `default` font or Unifont: they stay code-point based.

## 2. Where shaping fits

Today the unit of text is the code point ([02 §1](02-java-root-cause.md)). The proposal adds one stage, run shaping, between `FormattedCharSequence` and every consumer that measures or draws:

```mermaid
flowchart TD
    A["FormattedCharSequence"]:::base --> B["ShapingItemizer (new)<br/>runs of one style, one script, one font provider"]:::new
    B -->|"simple scripts"| C["Today's path, unchanged"]:::base
    B -->|"complex scripts<br/>(Khmer, Devanagari, Thai…)"| D["TextShaper (new)<br/>hb_shape on the run's FT_Face"]:::new
    D --> E["ShapedRun<br/>glyph ids, clusters, advances, offsets"]:::new
    E --> F["PreparedTextBuilder<br/>draws by (provider, glyph id)"]:::good
    E --> G["StringSplitter<br/>widths per cluster, ICU line breaks"]:::good
    E --> H["EditBox / MultilineTextField<br/>cursor stops at grapheme clusters"]:::good
    classDef base fill:#e8edf3,color:#111,stroke-width:0px
    classDef new fill:#fff1c7,color:#111,stroke-width:0px
    classDef good fill:#d9f0df,color:#111,stroke-width:0px
```

Almost all text in a session is simple-script text. The itemizer decides per run whether shaping is needed, much as `Font.isBidirectional()` gates bidi today, so simple text never touches HarfBuzz and keeps today's exact output.

## 3. Itemization: three boundaries, not one

[This image](../evidence/mixed-script-line-shaped-as-one-run-WRONG.png) shapes the line `Minecraft ១២៣… ខ្ញុំចូលចិត្ត…` as one HarfBuzz buffer. `hb_buffer_guess_segment_properties` then takes the script from the first letter (Latin), and all the Khmer after it is left unshaped. Runs must be split by:

1. Style: already the case (`FormattedCharSink` reports a `Style` per code point).
2. Script: ICU4J `UScript.getScript(cp)`. Common and Inherited characters (spaces, digits, punctuation, ZWJ/ZWNJ, combining marks) join the surrounding run, as UAX #24 recommends.
3. Font provider: `FontSet` already picks the first provider that has a code point. Consecutive code points served by the same `TrueTypeGlyphProvider` form one run. A character the Khmer font lacks (for example U+2014 EM DASH in Battambang) ends the run and is drawn by the next provider, exactly as today.

## 4. Glyph identity: from code point to (provider, glyph id)

Today `FontSet.glyphCache` and the atlas (`FontTexture`, `GlyphStitcher`) are keyed by code point (`CodepointMap<SelectedGlyphs>`). Shaped output is glyph ids, many of them without any code point ([02 §2.2](02-java-root-cause.md)). Proposal:

- Add a second cache in each `TrueTypeGlyphProvider`, keyed by glyph index: `getGlyphByIndex(int glyphIndex)` *(new)*, which reuses the existing `loadGlyph(…, face, index)` (it already loads by index).
- Bake into the same atlas through the same `UnbakedGlyph.Stitcher`. Nothing changes for bitmap or Unihex providers.
- The existing code-point path stays as the simple-script fast path.

`TextRenderable.Styled` / `BakedGlyph` already take a position from the caller, so drawing a shaped run is "for each glyph: bake-or-get by index, emit at `pen + x_offset`, `y - y_offset`, advance by `x_advance`". Colour, shadow, bold (`getBoldOffset`), obfuscation (`§k` should pick random *clusters*, not code points), underline and strikethrough (`EffectGlyph` over the run's advance) work as today.

## 5. Shaping engine: HarfBuzz, already in the game

| Option | Pros | Cons |
|---|---|---|
| HarfBuzz through the shipped FreeType native | No new native code: the natives already export HarfBuzz 14.4.0 on all three desktop platforms ([02 §5](02-java-root-cause.md)). Same `FT_Face` as `TrueTypeGlyphProvider`. Industry standard (Chrome, Android, Firefox, LibreOffice). | Needs Java access to the functions: either `lwjgl-harfbuzz` (about 0.75 MB of Java classes) or fifteen calls by address through LWJGL's core, as [`KhmerFont`](../reference-code/khmer-text-mod/src/main/java/com/goldeniq/khmertext/KhmerFont.java) does inside the game. Relies on Mojang's LWJGL FreeType build keeping HarfBuzz enabled; Mojang owns that build. |
| `java.awt.font.TextLayout` (the JDK's internal HarfBuzz) | No dependency at all. Mazer Client Mod uses it. | AWT in a GLFW game: headless and main-thread issues on macOS. Rasterizes through Java2D instead of FreeType, so the result differs from the game's TTF pipeline. Not a design for vanilla. |
| ICU4J | Already shipped. | ICU4J has no OpenType layout engine (ICU4C's old LayoutEngine was deprecated years ago in favour of HarfBuzz), so it cannot shape. Still the right tool for itemization, line breaking and grapheme clusters. |

Recommendation: HarfBuzz through the shipped natives. Feature set: the default features of HarfBuzz's Khmer/USE shapers. No custom features are needed.

## 6. Thread safety and lifetime

- `TrueTypeGlyphProvider` guards glyph loading with `synchronized (face)`. `hb_shape` with an `hb_ft` font reads the same `FT_Face` (size, GSUB/GPOS tables), so shaping must hold the same monitor, or each provider must own a second `FT_Face` opened on the same `fontMemory` buffer for shaping only (FreeType faces are not thread-safe, but separate faces on one shared read-only buffer are fine).
- The `hb_font_t` must be destroyed in `TrueTypeGlyphProvider.close()` before `FT_Done_Face`.
- `hb_buffer_t` objects are cheap: keep one per thread and `hb_buffer_clear_contents` between runs.
- Shaping happens on the thread that prepares text (render thread or the chat/tooltip preparation thread), so no new threads are needed.

## 7. Caching and limits (untrusted text)

Chat, signs, books, scoreboards and entity names come from servers, so shaping must be bounded:

- Shape cache: an LRU keyed by `(run text, provider, size, bold)` → `ShapedRun`. Most UI strings repeat every frame, so a few thousand entries cover a session.
- Atlas: glyph-id glyphs are bounded by the font's glyph count (Battambang: 360), so they cannot grow without bound. This is a clear advantage over caching whole syllables as bitmaps, which is what a mod has to do ([mazer-client-mod-poc.md](../reference-code/mazer-client-mod-poc.md)).
- Run length cap: shape at most N code points per run (for example 256) and split longer runs at an ICU line-break opportunity. HarfBuzz is linear, but a cap keeps worst-case frame time predictable when a server sends a 32 KB book page of combining marks.
- Malformed input: HarfBuzz inserts a dotted circle (U+25CC) for marks without a base, which is the correct, visible and safe behaviour.

## 8. Line breaking

Replace `StringSplitter.LineBreakFinder`'s space test with an ICU `BreakIterator.getLineInstance(locale)` for runs that contain dictionary scripts (Khmer, Thai, Lao, Myanmar), and keep today's logic otherwise. ICU4J 78.3 already contains `khmerdict.dict`, `thaidict.dict`, `laodict.dict` and `burmesedict.dict`. Widths come from shaped advances per cluster, so a break never falls inside a cluster. The [Khmer Text mod](../reference-code/khmer-text-mod/README.md) breaks lines in this way in 26.4; its in-game test finds every line ending at a word. `findLineBreak`, `splitLines` (both overloads), `plainIndexAtWidth`, `plainTailByWidth` and the `trimToWidth` visitor all need the cluster-aware width. That is the same set of methods Mazer Client Mod had to wrap.

## 9. Cursor, selection, deletion

- Cursor stops = grapheme cluster boundaries: `BreakIterator.getCharacterInstance()`. Verified with the ICU4J 78.3 already in the game (Unicode 17): `ស្ត្រី` is one cluster, `ក្រុមហ៊ុន` → `ក្រុ | ម | ហ៊ុ | ន`, `កម្ពុជា` → `ក | ម្ពុ | ជា`. On these words they match the Khmer orthographic syllables; the full test corpus should confirm this. For shaped runs, HarfBuzz's output `cluster` values give the same boundaries and the x-position of each.
- `Util.offsetByCodepoints` stays for non-complex text. `EditBox`, `MultilineTextField` and 26.2's `TextFieldHelper` switch to cluster stepping when the text contains a complex script.
- Backspace deletes the last *code point* of the cluster before the cursor (typists expect to correct one vowel), while arrow keys move by whole clusters. This is a product decision for native-speaker testers to confirm. (Mazer Client Mod currently deletes a whole syllable.)
- Caret x-position = the shaped advance up to the cluster boundary.

## 10. Fonts and the pixel-art question

The Minecraft look is a pixel font (`default` bitmap, Unifont). Khmer cannot be drawn well at the default font's size. Measured ink extents of the test lines in Battambang reach about 1.05 em above the baseline and 0.51 em below (measured with FontCompare), while the same font's Latin capital `H` is 0.71 em tall. A fully stacked Khmer line is therefore roughly 2.2 times the height of a Latin capital. With `Font.lineHeight = 9` and the Latin cap 7 px tall, the choices are:

| Option | Result |
|---|---|
| A. Shrink Khmer to fit 9 units | Base consonants about 3–4 px tall: unreadable at GUI scale 2. |
| B. Allow ink outside the line box (TrueType at about 8–9 units/em, as `uniform`/Unifont already overflow slightly) | Readable. Measured in the game with the demonstration mod ([06 §7](06-font-selection-and-licensing.md)): Kantumruy Pro at 8 units/em keeps lines apart on every screen tested; Battambang at 9 units/em makes lines run into each other. In dense chat the existing *Chat Line Spacing* accessibility option adds room. |
| C. Language-dependent line height (`lineHeight` 9 → 12 while a complex-script language is selected) | Cleanest look, but `lineHeight` is a public constant used across all screens. Larger change. |
| D. A commissioned pixel Khmer font (OpenType with pixel-grid outlines, GSUB/GPOS) on a 12–16 px grid | Most "Minecraft". Needs a type designer. Battambang's OFL licence allows a pixel derivative under the OFL ([06](06-font-selection-and-licensing.md)). |

Recommendation: ship B first, with Kantumruy Pro Medium at 8 units to the em (it works with the existing TTF pipeline plus shaping, and fitted the 9-unit line on every screen tested); use Battambang if the line is made taller (C), and consider D as a follow-up art task. `options.forceUnicodeFont` should keep its meaning (Unifont), with the shaped TrueType Khmer provider placed before Unifont for Khmer code points.

Three findings from running the demonstration mod ([khmer-text-mod](../reference-code/khmer-text-mod/README.md)) apply to any TrueType Khmer provider:

- **Rasterize at the physical pixel size.** The font atlas is sampled nearest-neighbour (`FilterMode.NEAREST` in 26.2's `FontTexture`). A Khmer glyph rasterized at a fixed oversample and shrunk on screen loses strokes: the mod's first build drew 4 pixels per unit; at GUI scale 1 parts of letters dropped out, and at GUI scale 3 stroke widths became uneven. Rasterize at em × GUI scale and rasterize again when the GUI scale changes, as vanilla already does for the whole font stack when *Force Unicode Font* is switched.
- **Half-unit shadow and bold offsets for smooth glyphs.** `GlyphInfo.getShadowOffset()` and `getBoldOffset()` default to 1 unit, which suits the pixel font, and 26.2's `TrueTypeGlyphProvider` keeps both defaults. Behind thin Khmer strokes a 1-unit shadow shows as a blurred second image; at half a unit it stays a shadow, and bold thickens the strokes instead of doubling them ([06 §7](06-font-selection-and-licensing.md)).
- **GUI scale 1 is too small for Khmer.** One unit is one pixel, so the em is 8 pixels and base letters are about 5 pixels tall: shaped correctly but hard to read with any renderer ([evidence](../evidence/java-26.2-khmer-text-mod-gui-scale-1-x4.png)). Option C, or a note suggesting GUI scale 2 or more when Khmer is chosen, would address it.

## 11. Rollout

| Phase | Content | Risk control |
|---|---|---|
| 0 | Land a `TextShaper` behind a hidden option. Shape only Khmer. | Golden-image tests: all simple-script screens pixel-identical (the Khmer Text mod and Mazer Client Mod were checked in this way: 0 differing pixels in English menus). |
| 1 | Snapshot: shaping on for Khmer, Devanagari, Kannada, Tamil, Thai, Lao. Itemization, glyph-id cache, ICU line breaking. | Test corpus ([08](08-test-plan.md)), frame-time budget (§12), fuzzed server text. |
| 2 | Cursor and selection by cluster, edit boxes, books, signs. | Native-speaker testers (the author can organise them). |
| 3 | `km_kh` language enabled (Crowdin), the Khmer font chosen in §10 added to the default font stack. | Crowdin approval threshold. |

## 12. Performance budget (suggested acceptance)

- Simple-script text: no measurable change (itemizer cost only: one script lookup per code point, the same order of cost as today's `StringDecomposer` pass).
- Complex text, cache hit: no more than 1.2× the per-character cost of today's path.
- Complex text, cache miss: HarfBuzz shapes on the order of microseconds per short run. A full chat screen of new Khmer lines (100 lines × 60 clusters) should shape within one frame budget at 60 FPS on the minimum-spec PC. Measure before committing to a number.

## 13. Test plan (summary)

1. Unit tests on the itemizer (script, style and font boundaries; Common/Inherited attachment).
2. Golden images for every string in [08](08-test-plan.md), at GUI scales 1–4, with shadow, bold and colours.
3. Pixel-identical regression for all existing languages' menus.
4. Fuzzing: random sequences of Khmer marks, COENG chains, ZWJ/ZWNJ and over-long runs from a server. Expect no crash and bounded time and memory.
5. Editing: cursor, selection and Backspace scenarios in chat, sign, book, anvil and command block.

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
