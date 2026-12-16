# Update: Java Edition 26.4 and Bedrock Edition 1.26.71

The measurements in [02](02-java-root-cause.md), [04](04-bedrock-assessment.md) and [06](06-font-selection-and-licensing.md) were made on Java Edition 26.2 and Bedrock Edition 1.26.65 on 8 December 2026. On 17 December 2026 the findings were checked again on the newest versions. This page lists what is the same, what changed, and what was added.

| Edition | Version | Date |
|---|---|---|
| Java Edition, release | 26.4 (protocol 778, resource pack format 104.0, Java 25) | 8 December 2026 |
| Java Edition, newest test version | 26.4.1-rc-4 | newest on 17 December 2026 |
| Bedrock Edition for Windows | 1.26.71 (package 1.26.7101.0) | installed on 17 December 2026 |

Evidence labels are those of [00 §4](00-review-guide.md).

## 1. Java Edition: the five causes are unchanged

| Cause ([02 §2](02-java-root-cause.md)) | 26.4 and 26.4.1-rc-4 |
|---|---|
| One glyph per code point, no shaping | Same. No class in the client refers to HarfBuzz [B]. Seen in the game: Khmer is still drawn in typed order ([image](../evidence/java-26.4-without-and-with-mod.png), top) [T] |
| Only glyphs in the `cmap` | Same. `TrueTypeGlyphProvider` still walks the character map with `FT_Get_First_Char` and `FT_Get_Next_Char` [B] |
| Khmer only as Unifont cells | Same: seen in the game [T] |
| Lines break only at spaces | Same. `StringSplitter.LineBreakFinder` still tests only for a space and a newline [B]. Text with styles is now wrapped in `StringSplitter.FlatComponents.findNextLineBreak`, which needs the same change. |
| Cursor by code point | Same in one-line fields. Books use `MultilineTextField`, which moves and deletes by one UTF-16 unit (in 26.2 as well) [B]. Signs use an `EditBox` in 26.4; `TextFieldHelper`, which 26.2 used for signs, is gone. |

There are 144 languages and still no Khmer [A]. `en_us.json` has 8,805 keys (26.2: 8,123; 26.3: 8,559).

## 2. Java Edition: the shaping engine is still there, and no new library is needed

26.4 ships `lwjgl-freetype 3.4.3-mojang-2.15.0`. Its natives still contain HarfBuzz 14.4.0: 563 exported `hb_*` symbols in the Windows x64 library and 550 in the Linux x64 one [P].

Version 1 of this report said that LWJGL's HarfBuzz bindings (about 0.75 MB of Java classes) would be a new dependency. **They are convenient but not necessary.** LWJGL's core, which the game ships, can call any function of a loaded library by its address (`org.lwjgl.system.JNI`). [`KhmerFont`](../reference-code/khmer-text-mod/src/main/java/com/goldeniq/khmertext/KhmerFont.java) shapes and draws Khmer in this way with fifteen HarfBuzz functions, and it runs in the game [T]. Khmer shaping in Java Edition therefore needs no new library at all, neither native nor Java.

## 3. Java Edition: the mod, rebuilt

The [Khmer Text mod](../reference-code/khmer-text-mod/README.md) was rewritten for 26.4:

| | Version 1.0.0 (26.2) | Version 2.0.0 (26.4) |
|---|---|---|
| Shaping and drawing | Java's own text layout (AWT) | HarfBuzz and FreeType from the game's own native |
| Line breaks | At spaces, or between syllables | Between words, with the ICU dictionary the game ships |
| Cursor in books | Not by syllable | By syllable |
| Tests | 11 unit tests, checks by hand | 17 unit tests, and a test that runs the real game and takes screenshots |

Results on Windows 11 x64:

- All 17 unit tests pass. The in-game test passes on 26.4, with the default Vulkan renderer and with OpenGL, and on 26.4.1-rc-4.
- A Khmer paragraph was wrapped at every width from 40 to 300 units: no letter is lost, and every line ends where a word ends. Test case L01 of [08](08-test-plan.md), not met by version 1.0.0, is now met.
- English is unchanged (case G01, for English): the Options screen has 0 differing pixels with and without the mod; the title screen differs only in its random splash text. The comparison was made twice.
- Wrapping 150 Khmer letters takes about 25 microseconds.

Not tested: Linux and macOS.

One observation for the engine team: on the test PC, changing the window size while 26.4 runs with its default Vulkan renderer ended the game with `VK_ERROR_DEVICE_LOST`. It was reproduced three times, and again with the mod's changes taken out. The cause, in the game or in the driver, was not found.

## 4. Bedrock Edition: the same findings

Read from the installed files of 1.26.71 [F]; this version was not tested in the game.

| Finding ([04](04-bedrock-assessment.md)) | 1.26.71 |
|---|---|
| 29 languages, no Khmer | Same |
| `glyph_17.png`: Khmer vowels on dotted circles | Same picture in the rows compared (U+17B0–17DF) |
| No smooth-font page for Khmer | Same |
| HarfBuzz inside `RenoirCore.WindowsDesktop.dll` | Same |
| `khmerdict.dict` in `full.dat`, not in `partial.dat` | Same |
| In Ore UI, Khmer exists only in Noto Sans Regular (`NotoSansMerged-Regular`, 114 characters, weight 400) | Same. New fonts were added (Minecraft Seven Pixel Perfect, Minecraft Five V3, Noto Sans Bold and others); none has Khmer |
| Chat word list: no Khmer entry | Same. The list now has 771 entries (811 in 1.26.65) |

The text packs changed: `experimental_poi` and `experimental_y_2026_drop_4` are gone (their texts are in `vanilla`), and `editor-annotations` is new. There are now 23,458 keys in thirteen files.

## 5. Translations

Both translations were brought up to the new versions: 8,805 of 8,805 Java Edition keys and 23,458 of 23,458 Bedrock Edition keys, with 0 errors in the mechanical checks ([QA report](../translations/qa-report.md)). They are still a machine-assisted draft without native review.

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
