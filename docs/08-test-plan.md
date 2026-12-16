# Test corpus and acceptance criteria

The plain-text corpus (UTF-8, one case per line, `#` = comment) is [test-corpus.txt](../test/test-corpus.txt). Copy and paste it into chat, signs, books, anvils and command blocks, or load it in automated golden-image tests.

## 1. Rendering cases

| ID | Text | Shows | Correct result |
|---|---|---|---|
| R01 | កេ | pre-base vowel | េ drawn left of ក |
| R02 | ក្ក | subscript | small ក under ក, one advance |
| R03 | ក្រុមហ៊ុន | COENG RO + register shifter + below vowel | ្រ bracket left of ក; ៊ in its alternate form with ុ |
| R04 | ស្ត្រី | two subscripts + above vowel | ត subscript, រ bracket, ី above, all one syllable |
| R05 | ខ្មែរ | subscript + pre-base vowel | ែ left of the whole cluster ខ្ម |
| R06 | កោ កៅ កើ កឿ កៀ | split vowels | each drawn in two parts around the base |
| R07 | ព្រះរាជាណាចក្រកម្ពុជា | long word, 12 GSUB-only glyphs in Battambang | matches the green row in `evidence/java-26.2-khmer-before-after.png` |
| R08 | ភាសាខ្មែរ | the language name | |
| R09 | ០១២៣៤៥៦៧៨៩ ៛ ។ ៕ ៖ ៗ | digits and punctuation | standalone glyphs |
| R10 | Minecraft ១២៣ ខ្ញុំចូលចិត្តសាងសង់ផ្ទះ | mixed Latin + Khmer in one line | Khmer shaped (itemization, see `evidence/mixed-script-line-shaped-as-one-run-WRONG.png` for the failure mode) |
| R11 | §cក្រុម§aហ៊ុន | style change inside a word | both parts shaped and coloured; a colour change may split a syllable, which must still not crash |
| R12 | ា ្ក ៊ | marks without a base | dotted circle ◌ + mark (standard behaviour) |
| R13 | ក្ក្ក្ក្ក្ក្ក្ក | over-long COENG chain | renders without a crash, within the run length cap |
| R14 | ក​ខ (U+200B between) | zero-width space | invisible, break opportunity |
| R15 | ក‌ខ (U+200C) / ក‍ខ (U+200D) | ZWNJ / ZWJ | invisible, no extra advance |
| R16 | bold, *shadow*, underline, strikethrough, `§k` obfuscated on R03 | effects | effects span the shaped advance; `§k` scrambles whole syllables |

## 2. Layout and editing cases

| ID | Surface | Steps | Correct result |
|---|---|---|---|
| L01 | Chat (width 320) | paste the long sentence from test-corpus.txt (no spaces inside words) | wraps at word boundaries (ICU), never inside a syllable |
| L02 | Sign | type ស្ត្រី, press ← once | cursor jumps to before ស (one stop for the syllable) |
| L03 | Sign / book | cursor after ស្ត្រី, Backspace | removes ី only (or the whole syllable, per Mojang's decision); never leaves an orphan ្ |
| L04 | EditBox (anvil) | shift+← to select ក្រុ in ក្រុមហ៊ុន | highlight covers exactly ក្រុ |
| L05 | Book | write a full page of Khmer prose | page breaks between words; page counter correct |
| L06 | Name tag / scoreboard | name an entity ព្រះរាជាណាចក្រ | centred correctly (width = shaped width) |
| L07 | Tooltip / item name | rename an item via anvil to R07 | tooltip box fits the text |
| L08 | GUI scale 1, 2, 3, 4 | all of the above | no clipping of subscripts or above-vowels; lines do not overlap at default Chat Line Spacing (or the overlap is accepted and documented); glyphs sharp after changing the GUI scale without a restart. At GUI scale 1 Khmer is expected to be shaped but small ([03 §10](03-java-design-proposal.md)) |
| L09 | Force Unicode Font ON | menus in km_kh | Khmer still shaped (Khmer provider before Unifont) |

## 3. Robustness cases (server-sent text)

| ID | Input | Correct result |
|---|---|---|
| S01 | 10,000 random code points from U+1780–17FF + U+200B–200D | no crash; frame time stays under budget; memory bounded |
| S02 | 32 KB book page of COENG + consonant pairs | as S01 |
| S03 | 1,000 distinct Khmer syllables in chat within 1 second | atlas growth bounded by the font's glyph count (glyph-id caching) |
| S04 | Khmer in a `/tellraw` JSON with nested styles and `translate` arguments | same rendering as plain text |

## 4. Regression (must not change)

| ID | Check |
|---|---|
| G01 | Every vanilla menu in `en_us`, `ja_jp`, `zh_cn`, `ko_kr`, `ru_ru`, `ar_sa` is pixel-identical before and after (Mazer Client Mod measured 0 differing pixels on its English pages after adding Khmer shaping) |
| G02 | Frame time of a chat-heavy scene in `en_us` is unchanged within noise |
| G03 | Arabic and Hebrew bidi behaviour is unchanged |

## 5. Acceptance criteria

1. All R and L cases match the "correct result" column with the chosen Khmer font ([03 §10](03-java-design-proposal.md)), at GUI scales 2–4, and are shaped at GUI scale 1.
2. All S cases: no crash, no disconnect, no unbounded memory, worst frame within the agreed budget.
3. All G cases pass.
4. A native Khmer reviewer signs off on R01–R10 screenshots.
5. The same corpus, with Hindi, Kannada, Tamil, Thai and Lao samples added by their own reviewers, passes for those languages.

## 6. Results with the Khmer Text mod

The [Khmer Text mod](../reference-code/khmer-text-mod/README.md) was run against these cases on Windows 11: version 1.0.0 by hand on Java Edition 26.2 (8 December 2026), version 2.0.0 with an automatic in-game test on 26.4 and 26.4.1-rc-4 (17 December 2026). It is not Mojang's implementation, so this is evidence that the cases can pass, not a sign-off.

| Cases | Result |
|---|---|
| R01–R10 in chat, signs and books | 1.0.0: shaped correctly at GUI scales 2 and 3. 2.0.0: samples of the same kinds read in screenshots, correct |
| L02, L03 (arrow and Backspace) | Pass: the cursor stops between syllables; Backspace removes one syllable (1.0.0: signs by hand; 2.0.0: one-line fields and books, automatic) |
| L05 (book) | Pass: lines break between words (page breaks not tested) |
| L01 (wrapping without spaces) | Pass in 2.0.0: at every width from 40 to 300 units, each line ends at an ICU word boundary and no letter is lost. Not met by 1.0.0 |
| L08 | Pass at GUI scales 2 to 4, including a live change of scale; at GUI scale 1 shaped but small |
| L09 | Pass in 1.0.0, not repeated (the Khmer glyphs are answered before any font provider) |
| S01, S03 | Partly: 20,000 random syllables are shaped in the unit tests without a fault; the limits on syllables are tested. Not run as a server attack in the game |
| G01 | English only: 0 differing pixels on the Options screen of 26.4 with and without the mod; the title screen differs only in its random splash text. Other languages not measured |

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
