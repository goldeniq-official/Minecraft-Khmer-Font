# Khmer script primer for engineers

What an engineer needs to know to render and edit Khmer correctly. Code points refer to Unicode 17.

## 1. Facts at a glance

| | |
|---|---|
| Language | Khmer (ភាសាខ្មែរ), national language of Cambodia. Also spoken in neighbouring regions of Thailand and Vietnam. |
| Locale code | `km_KH` (CLDR `km`). Minecraft style: `km_kh`. |
| Autonym (for the language list) | name ខ្មែរ, region កម្ពុជា (CLDR; same pattern as vanilla `th_th` "ไทย" / "ประเทศไทย") |
| Direction | left to right (`bidirectional: false`) |
| Unicode blocks | Khmer U+1780–17FF (114 assigned), Khmer Symbols U+19E0–19FF (lunar dates, rare) |
| Type of script | Brahmic abugida, complex: needs shaping (reordering, subscripts, contextual forms) |
| Word separation | No spaces between words. A space separates phrases or clauses. U+200B ZERO WIDTH SPACE is optional and rarely typed. |
| Digits | Khmer digits ០១២៣៤៥៦៧៨៩ (U+17E0–17E9) and Western digits are both common |
| Sentence end | ។ (KHAN, U+17D4), ៕ (BARIYOOSAN, end of section) |
| Repetition sign | ៗ (LEK TOO, U+17D7): "repeat the previous word" |
| Currency | ៛ (RIEL, U+17DB) |

## 2. The parts of the block

| Range | Class | Examples |
|---|---|---|
| U+1780–17A2 | Consonants (35) | ក ខ គ ឃ ង … អ |
| U+17A3–17A4 | Deprecated independent vowels (do not use) | |
| U+17A5–17B3 | Independent vowels | ឥ ឦ ឧ ឪ ឫ ឬ ឭ ឮ ឯ ឰ ឱ ឲ ឳ |
| U+17B4–17B5 | Invisible inherent vowels (deprecated, should be ignored) | |
| U+17B6–17C5 | Dependent vowels | ា ិ ី ឹ ឺ ុ ូ ួ ើ ឿ ៀ េ ែ ៃ ោ ៅ |
| U+17C6–17D1, 17D3, 17DD | Signs (nasalization, aspiration, diacritics) | ំ ះ ៈ ៉ ៊ ់ ៌ ៍ ៎ ៏ ័ |
| U+17D2 | COENG: makes the *next* consonant a subscript | ្ |
| U+17D4–17DA | Punctuation | ។ ៕ ៖ ៗ ៙ ៚ |
| U+17DB | Riel sign | ៛ |
| U+17E0–17E9 | Digits | ០ … ៩ |
| U+17F0–17F9 | Lek Attak numerals (divination, rare) | |

## 3. The orthographic syllable

All the visual rearrangement happens inside one syllable, never across syllables. A syllable is:

```
Base  ( COENG Consonant ){0,2}  [Register shifter ៉ or ៊]  [Dependent vowel]  [Signs…]
Base = consonant | independent vowel
```

Examples (typed order → what the reader sees):

| Typed (code points) | Drawn | What happened |
|---|---|---|
| ក + េ (U+1780 U+17C1) | កេ | Pre-base vowel: េ is typed after ក but drawn to its left. |
| ក + ្ + ក | ក្ក | Subscript: the second ក becomes a small form under the first. |
| ក + ្ + រ + ុ | ក្រុ | COENG RO (្រ) is drawn as a bracket on the left of the base, even though typed after it. |
| ស + ្ + ត + ្ + រ + ី | ស្ត្រី | Two subscripts (ត and រ) plus an above-vowel: one syllable, 6 code points. |
| ក + ោ | កោ | Split vowel: one code point drawn in two parts, left and right of the base. Same for ើ ឿ ៀ ៅ. |
| ហ + ៊ + ុ + ន | ហ៊ុន | Register shifter ៊ takes a different shape because a vowel above or below interacts with it. The font's GSUB chooses the form. |
| ខ + ្ + ម + ែ + រ | ខ្មែរ | Subscript ម + pre-base vowel ែ: the vowel goes left of the whole cluster ខ្ម. |

These forms exist only as glyphs inside OpenType fonts (GSUB `pref`, `blwf`, `abvf`, `pstf`, `cfar` features and so on; see Microsoft's *Developing OpenType Fonts for Khmer Script*). Unicode has no precomposed or presentation-form code points for them. That is why one-glyph-per-code-point rendering cannot work ([02 §2.1–2.2](02-java-root-cause.md)) and why a shaping engine (HarfBuzz's Khmer shaper) is needed.

## 4. Editing behaviour users expect

- Cursor stops between syllables, never inside one. On the words tested, ICU 78 grapheme clusters give the expected stops: `ស្ត្រី` = 1 stop, `ក្រុមហ៊ុន` = `ក្រុ | ម | ហ៊ុ | ន` (verified with the ICU4J shipped in Java 26.2).
- Backspace: one option removes only the last typed code point of the syllable before the cursor, so a typist can fix a vowel without retyping the consonant, while the arrow keys move by whole syllables. The other removes the whole syllable. Native-speaker testing should decide.
- Selection extends by syllables.
- Input comes from the OS keyboard (Khmer NiDA layout on Windows, Gboard and others on mobile). The game only receives Unicode text through `charTyped`, so no input-method work is needed in the game.

## 5. Line breaking

Khmer needs dictionary-based word segmentation to find break opportunities. ICU does this with `khmerdict.dict`, which is present in Java 26.2's ICU4J 78.3 and in Bedrock 1.26.65's `data/icu/full.dat`. Rules:
- never break inside a syllable;
- prefer breaking at the spaces between phrases, then at dictionary word boundaries;
- U+200B is a break opportunity, and U+2060 WORD JOINER prevents one.

## 6. Pitfalls

1. Two typing orders, one look. Some sequences can be typed in more than one order and look identical (for example, the position of COENG RO relative to another subscript, or a register shifter before or after a vowel). Rendering handles both. Search, chat filters and name comparisons should normalize (NFC does not fully solve this for Khmer; the Unicode Standard's Khmer section, §16.4, describes the recommended order).
2. Invisible characters (U+17B4, U+17B5, ZWSP, ZWNJ, ZWJ) must stay zero-width and invisible. HarfBuzz handles this when it is used. Chat moderation should treat them like other default-ignorable characters.
3. Dotted circles. A dependent vowel without a base (for example at the start of a chat message) is drawn by HarfBuzz with a dotted circle ◌. That is the correct, standard behaviour.
4. Width. A Khmer word has 2–3× more UTF-16 code units than visible syllables. Character limits on signs, books, names and chat count code units, so Khmer players fit less text per line than English players. Testers should check these limits.
5. Height. Stacked syllables need about 2.2× the height of a Latin capital ([03 §10](03-java-design-proposal.md)).

## 7. Sources
- The Unicode Standard 17.0, Chapter 16.4 *Khmer*; Unicode code charts U+1780 and U+19E0.
- Microsoft Typography, *Developing OpenType Fonts for Khmer Script*.
- HarfBuzz, Khmer shaper (`hb-ot-shaper-khmer`).
- CLDR, locale `km`.
- ICU, `BreakIterator` and dictionary-based break iteration.

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
