# Khmer Text: shaped Khmer in Minecraft: Java Edition 26.4

A small client mod (Fabric) that makes Minecraft: Java Edition 26.4 draw Khmer correctly in its own text renderer: menus, chat, signs, books, tooltips, the boss bar and the scoreboard. It shapes with the HarfBuzz and FreeType that the game already contains and breaks lines with the ICU the game already contains, so it adds no library.

It has two uses. Players can install it and read Khmer today. Engineers can read `KhmerFont`, which shows every call needed to shape Khmer with the game's own files.

![Video Settings of Java Edition 26.4 in Khmer, without the mod (top) and with it (bottom)](../../evidence/java-26.4-without-and-with-mod.png)

## Try it

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or later for Minecraft 26.4.
2. Put `khmer-text-2.0.0-mc26.4.jar` from the [releases page](https://github.com/goldeniq-official/Minecraft-Khmer-Font/releases) in the game's `mods` folder, or build it (below). It needs no other mod.
3. Put the Khmer language pack in `resourcepacks` ([how](../../translations/README.md)), enable it, and choose ខ្មែរ (កម្ពុជា) in Options › Language.
4. Use GUI scale 2 or more (see Limits).

To build it: JDK 25, then `./gradlew build` (Windows: `gradlew.bat build`; on Linux and macOS, `sh gradlew build`). The build downloads Minecraft 26.4 and Fabric Loom, runs the 17 unit tests, and puts the jar in `build/libs/`. `./gradlew runClientGameTest` starts the real game, checks the text in it and saves screenshots in `build/run/clientGameTest/screenshots/`.

## How it works

Minecraft draws one glyph per code point. Khmer reorders and stacks letters only inside one syllable, so the mod hands Minecraft whole syllables:

1. While text is drawn or measured, Khmer is cut into syllables (a base letter with its subscripts, vowels and signs).
2. Each distinct syllable gets a code point of its own in the Supplementary Private Use Area (from U+F0000), used only inside the drawing and measuring calls.
3. When Minecraft asks its fonts for that code, the mod answers with a glyph whose picture is the whole syllable: shaped by HarfBuzz and drawn by FreeType, both from the game's own `lwjgl-freetype` native, with Kantumruy Pro Medium.
4. Lines break where ICU4J's Khmer dictionary finds the end of a word.

Colour, shadow, bold, italic and the glyph atlas keep working because Minecraft treats these glyphs like any other. The text itself is never changed: chat, signs, books and commands keep the real Khmer characters.

**No new library.** The game's FreeType native exports the HarfBuzz functions, but the game does not ship LWJGL's Java classes for them. `KhmerFont` finds each function by name in the library the game has loaded and calls it through LWJGL's own `org.lwjgl.system.JNI`.

| Class | Job |
|---|---|
| `KhmerFont` | Opens the font; shapes text into glyph ids, clusters and positions; draws it into a picture. No Minecraft imports. |
| `KhmerClusters` | Finds syllable boundaries; maps each syllable to its code and back. No Minecraft imports. |
| `KhmerLines` | Finds where a line may break, with ICU4J; never inside a syllable. No Minecraft imports. |
| `KhmerGlyph` | The syllable as a Minecraft glyph: 8 units to the em, baseline 7 units down, drawn at the screen's real pixel size (the font atlas is sampled nearest-neighbour, so a larger picture shrunk on screen would lose strokes). Shadow and bold are offset by half a unit, not the game's one, so thin strokes get a tight shadow instead of a blurred second image ([06 §7](../../docs/06-font-selection-and-licensing.md)). |
| `FontMixin`, `KhmerVisitor` | Pass Khmer to the renderer one syllable at a time. Strings without Khmer take the original path. |
| `StringSplitterMixin`, `StringSplitterTrimMixin`, `LineBreakFinderMixin`, `FlatComponentsMixin`, `KhmerMeasure` | Widths, wrapping and trimming by shaped syllable, with line breaks between words. |
| `UtilCursorMixin`, `MultilineTextFieldMixin` | Arrow keys, Backspace, Delete and selection step over a whole syllable, in one-line fields, signs and books. |
| `FontSetMixin` | Answers a syllable code with its `KhmerGlyph`, in every font. |
| `WindowMixin`, `MinecraftMixin` | When the GUI scale changes, the fonts drop their cached glyphs and the syllables are drawn again at the new size. |

About 990 lines of Java. If the library or the font cannot be opened, or shaping a syllable fails, the mod logs it once and the game's own drawing is used, so a fault shows unshaped Khmer instead of a crash.

## Tested

17 December 2026, Windows 11 x64, Fabric Loader 0.20.1.

| Check | Result |
|---|---|
| Unit tests: shaping, positions, clusters, line breaks, measuring, 20,000 random syllables | 17 of 17 pass; HarfBuzz reports 14.4.0 |
| In the running game, Java Edition 26.4: wrapping at every width from 40 to 300 units (no letter lost, every line ends at a word), cursor and Backspace in one-line fields and books | Pass, with the Vulkan renderer (the default) and with OpenGL |
| The same in 26.4.1-rc-4 (release candidate) | Pass |
| Screenshots read by eye: title screen at GUI scales 1 to 4, Options, Video Settings with a tooltip, chat (gold, bold, italic, underline, strikethrough), boss bar, scoreboard, a glowing sign, a book | Khmer correct ([title](../../evidence/java-26.4-khmer-text-mod-title.png), [chat](../../evidence/java-26.4-khmer-text-mod-chat.png), [sign](../../evidence/java-26.4-khmer-text-mod-sign.png), [book](../../evidence/java-26.4-khmer-text-mod-book.png)) |
| English unchanged: the same screens in English with and without the mod | Options screen: 0 differing pixels. Title screen: differs only in the random splash text |
| Cost of wrapping 150 Khmer letters | about 25 microseconds |

Not tested: macOS and Linux, multiplayer servers, input methods (IME), clipboard copy and paste, accessibility narration. Copy, paste and narration use the real text by design, because the private-use codes exist only inside the drawing and measuring calls.

Version 1.0.0 of this mod (for Java Edition 26.2, shaped by Java's own text layout) was tested by hand on 8 December 2026 on more screens; its [screenshots](../../evidence/README.md) and notes are in the repository's history.

**A crash that is not from this mod.** On the test PC, changing the window size while the game runs ended it with `VK_ERROR_DEVICE_LOST`. It happened in the same way with the mod's changes taken out, so the fault is in the game or the graphics driver. The in-game test therefore starts the window at its final size.

## Limits

| Limit | Detail |
|---|---|
| GUI scale 1 | One unit is one pixel, so the em is 8 pixels and Khmer base letters about 5 pixels tall: too small for any renderer to draw clearly ([evidence](../../evidence/java-26.2-khmer-text-mod-gui-scale-1-x4.png)). Khmer needs GUI scale 2 or more, or a taller line ([03 §10](../../docs/03-java-design-proposal.md)). |
| Distinct syllables | At most 8,192 get a shaped glyph per session, and a syllable longer than 12 characters gets none: text from a server cannot grow the atlas without end. Past either limit, Khmer is drawn as the game draws it. |
| Words | ICU's dictionary decides where words end. Names and new words it does not know may break between syllables. |
| Private Use Area | A mod may use it inside its own calls; the game itself should not, since players and packs use it. This is one reason the proposal for Mojang is per-run shaping instead ([03](../../docs/03-java-design-proposal.md)). |
| Versions | Built for Minecraft 26.4; also run in 26.4.1-rc-4. |

## Licences

The code is covered by the repository's [LICENSE.md](../../LICENSE.md): everyone may download, install and try the mod; Mojang and Microsoft may use and change the code, with credit. The bundled font is **Kantumruy Pro Medium** 1.002, designed by Tep Sovichet and Wei Huang, Copyright 2022 The Kantumruy Project Authors, unmodified from [googlefonts/kantumruy-pro](https://github.com/googlefonts/kantumruy-pro) at commit `dfca20d`, under the SIL Open Font License 1.1 ([licence text](src/main/resources/assets/khmertext/font/ofl-kantumruypro.txt), also inside the jar). The Gradle wrapper is under the Apache License 2.0. See [NOTICE.md](../../NOTICE.md).

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../../LICENSE.md).
