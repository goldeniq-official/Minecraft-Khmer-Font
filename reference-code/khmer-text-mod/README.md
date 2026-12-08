# Khmer Text: a working demonstration for Java Edition 26.2

A small client mod (Fabric) that makes Minecraft: Java Edition 26.2 draw Khmer correctly in its own text renderer: menus, chat, signs, books, tooltips, the boss bar and the scoreboard. It exists so that anyone reviewing this proposal can see and test shaped Khmer in the real game today. It is a demonstration, not the design proposed for Mojang ([docs/03](../../docs/03-java-design-proposal.md)).

![The demonstration mod in Java Edition 26.2: Video Settings, chat with bold and italic, a sign and a written book](../../evidence/java-26.2-khmer-text-mod-in-game.png)

## Try it

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.19.5 or later for Minecraft 26.2.
2. Put `dist/khmer-text-1.0.0-mc26.2.jar` in the game's `mods` folder. It needs no other mod.
3. Copy [`translations/java/resource-pack/`](../../translations/java/resource-pack/) into `resourcepacks`, enable it, and choose ខ្មែរ (កម្ពុជា) in Options › Language.
4. Use GUI scale 2 or more (see Limits).

The prebuilt jar's SHA-256 is in [dist/SHA256SUMS](dist/SHA256SUMS). To build it yourself: JDK 25, then `./gradlew build` (Windows: `gradlew.bat build`). The build downloads Minecraft 26.2 and Fabric Loom; the jar appears in `build/libs/` and the 11 unit tests run.

## How it works

Minecraft draws one glyph per code point. Khmer reorders and stacks letters only inside one syllable, so the mod hands Minecraft whole syllables:

1. While text is drawn or measured, Khmer is cut into syllables (a base letter with its subscripts, vowels and signs).
2. Each distinct syllable gets a code point of its own in the Supplementary Private Use Area (from U+F0000), used only inside the drawing and measuring calls.
3. When Minecraft asks its fonts for that code, the mod answers with a glyph whose picture is the whole syllable, shaped by Java's own text layout (HarfBuzz in the JDK since JDK 9, [JEP 258](https://openjdk.org/jeps/258)) with Kantumruy Pro Medium.

Colour, shadow, bold, italic and the glyph atlas keep working because Minecraft treats these glyphs like any other. The text itself is never changed: chat, signs, books and commands keep the real Khmer characters.

| Class | Job |
|---|---|
| `KhmerClusters` | Finds syllable boundaries; maps each syllable to its code and back. No Minecraft imports. |
| `KhmerShaper` | Lays out and rasterizes a syllable with Kantumruy Pro Medium. No Minecraft imports. |
| `KhmerGlyph` | The syllable as a Minecraft glyph: 8 units to the em, baseline 7 units down, drawn at the screen's real pixel size (the font atlas is sampled nearest-neighbour, so a larger picture shrunk on screen would lose strokes). Shadow and bold are offset by half a unit, not vanilla's one, so thin strokes get a tight shadow instead of a blurred second image ([06 §7](../../docs/06-font-selection-and-licensing.md)). |
| `FontMixin`, `KhmerVisitor` | Pass Khmer to the renderer one syllable at a time. Strings without Khmer take the original path. |
| `StringSplitterMixin`, `StringSplitterTrimMixin`, `KhmerMeasure` | Widths, wrapping and trimming by shaped syllable, so a line never cuts a syllable. |
| `UtilCursorMixin` | Arrow keys, Backspace, Delete and selection step over a whole syllable. |
| `FontSetMixin` | Answers a syllable code with its `KhmerGlyph`, in every font. |
| `WindowMixin`, `MinecraftMixin` | When the GUI scale changes, the fonts drop their cached glyphs and the syllables are drawn again at the new size. |

About 770 lines of Java. Every hook falls back to vanilla drawing if shaping fails, so a fault shows unshaped Khmer instead of a crash.

## Tested in the game

Minecraft 26.2 with Fabric Loader 0.19.5, Windows 11, 8 December 2026. The jar in `dist/` differs from the build used for the table in three ways: it logs its first error, it uses Kantumruy Pro Medium instead of Regular, and its shadow is offset by half a unit. It was checked again in the game at GUI scales 2 and 3 (title screen, Multiplayer and world list, chat with bold, italic and colour, sign, boss bar, scoreboard) with no warnings in the log. Unit tests: 11 of 11 pass.

| Area | Result |
|---|---|
| Title screen, Options, Video Settings, Language, Create World (all three tabs), Experiments, world list, pause menu, death screen | Correct |
| Chat: messages, history, `/tellraw` bold, italic and colour; command feedback (`/give`, `/time set`) | Correct; bold thickens without doubling the strokes |
| Boss bar, scoreboard sidebar, advancement message, item tooltip with lore | Correct |
| Sign: display, editing, Backspace by syllable, cursor stops between syllables | Correct |
| Written book: display and wrapping between words; chat input cursor | Correct |
| Language switched to English and Lojban and back; resource reload (F3+T) | No leftover Khmer glyphs or private-use codes |
| GUI scale changed live between 1, 2 and 3 | Glyphs redrawn at the new size |
| GUI scale 1 | Shaped correctly but too small to read well (see Limits) |

Not tested: macOS and Linux, multiplayer servers, input methods (IME), clipboard copy and paste, accessibility narration. Copy, paste and narration use the real text by design, because the private-use codes exist only inside the drawing and measuring calls.

## Limits

| Limit | Detail |
|---|---|
| GUI scale 1 | One unit is one pixel, so the em is 8 pixels and Khmer base letters about 5 pixels tall: too small for any renderer to draw clearly ([evidence](../../evidence/java-26.2-khmer-text-mod-gui-scale-1-x4.png)). Khmer needs GUI scale 2 or more, or a taller line ([03 §10](../../docs/03-java-design-proposal.md)). |
| Distinct syllables | At most 8,192 get a shaped glyph per session, and a syllable longer than 12 characters gets none: text from a server cannot grow the atlas without end. Past either limit, Khmer is drawn as vanilla draws it. |
| Line breaks | Only at spaces, or between syllables in a long line without spaces. Khmer word breaking needs a dictionary (ICU), as [03 §8](../../docs/03-java-design-proposal.md) proposes. |
| Private Use Area | A mod may use it inside its own calls; the game itself should not, since players and packs use the PUA. This is one reason the proposal for Mojang is per-run shaping instead. |
| One version | Built for Minecraft 26.2 only. |

## Licences

The code is covered by the repository's [LICENSE.md](../../LICENSE.md). The bundled font, Kantumruy Pro Medium (version 1.002, unmodified from [googlefonts/kantumruy-pro](https://github.com/googlefonts/kantumruy-pro) at commit `dfca20d`, `fonts/ttf/`), is under the SIL Open Font License 1.1 (`src/main/resources/assets/khmertext/font/OFL-KantumruyPro.txt`). The Gradle wrapper is under the Apache License 2.0. See [NOTICE.md](../../NOTICE.md).

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../../LICENSE.md).
