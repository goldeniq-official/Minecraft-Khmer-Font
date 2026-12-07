# Khmer (km_KH) locale data sheet

The values an engineer needs to add Khmer as a locale. Every value below was read from the ICU4J 78.3 library that Minecraft: Java Edition 26.2 already ships (ICU 78 = Unicode 17 + CLDR 48), using `ULocale("km_KH")`, not typed from memory. Anyone can reproduce them with the same jar.

## 1. Identity

| Field | Value | Use in Minecraft |
|---|---|---|
| Language code (ISO 639-1) | `km` | |
| Region | `KH` (Cambodia) | |
| Java Edition locale code | `km_kh` | `assets/minecraft/lang/km_kh.json` |
| Bedrock locale code | `km_KH` | `texts/km_KH.lang`, `languages.json` |
| Crowdin language code | `km` | |
| Autonym (language name) | ខ្មែរ | `language.name` |
| Region name | កម្ពុជា | `language.region` |
| Shown in the language list | ខ្មែរ (កម្ពុជា) | |
| Script | Khmer (`Khmr`, ISO 15924 355) | |
| Direction | left to right | `bidirectional: false` |

## 2. Plurals

| Rule set | Categories |
|---|---|
| Cardinal | other only |
| Ordinal | other only |

Khmer nouns do not change for number, so one string serves every count. Minecraft's string format has no plural handling anyway. Translators write the sentence once, with the number placeholder in place.

## 3. Numbers

| Field | Value |
|---|---|
| Decimal separator | `.` |
| Grouping separator | `,` |
| Example 1234567.891 | `1,234,567.891` |
| Default numbering system | `latn` (Western digits 0–9) |
| Native numbering system | `khmr` (០ ១ ២ ៣ ៤ ៥ ៦ ៧ ៨ ៩, U+17E0–17E9) |
| Currency (KHR) | `12,345.50៛` (riel sign U+17DB after the number) |

Recommendation: keep `%d` and other format output in Western digits (the CLDR default). Khmer digits may appear in fixed text written by translators.

## 4. Dates and times

| Style | Example (8 December 2026, 14:30) |
|---|---|
| Full date | អង្គារ 8 ធ្នូ 2026 |
| Long date | 8 ធ្នូ 2026 |
| Short date | 8/12/26 |
| Short time | 2:30 PM |
| First day of the week | Sunday (ICU `getFirstDayOfWeek()` = 1) |
| Minimal days in first week | 1 |

Note: ICU's long time format for `km` contains U+200B ZERO WIDTH SPACE (in "ម៉ោង​សកល +7"). That character must render as zero width (see [05 §6](../docs/05-khmer-script-primer.md)).

Minecraft shows dates in a few places. In Java 26.2, the world list's "last played" date uses `DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)` without `withLocale` (checked in the `WorldSelectionList` bytecode). It therefore follows the computer's locale (the JDK's own CLDR data), not the language chosen in Minecraft. This is the same for every language, so Khmer needs no special work here (the short style is digits only: `8/12/26 2:30 PM`).

## 5. Sorting (collation)

ICU's `RuleBasedCollator` for `km` orders words in Khmer dictionary order. Sample sorted by ICU 78.3:

`ក` · `កា` · `ក្ក` · `ខ` · `ខ្មែរ` · `គ` · `ឃ` · `អ` · `ឥ`

Minecraft sorts the language list with its own order (by code). This matters only if Mojang sorts translated names (for example, sound or key names) for display.

## 6. Punctuation and lists

| Field | Value |
|---|---|
| Quotation marks | “…” (U+201C / U+201D) |
| List of three | ក, ខ និង គ |
| Sentence end | ។ (KHAN, U+17D4) |
| Colon | ":" between a label and a value in the interface; ៖ (CAMNUC PII KUUH, U+17D6) before a list or a quotation in running text |
| Ellipsis | `...` or … as in English UI |

## 7. Text processing

| Need | Khmer answer | ICU 78.3 API (already in Minecraft) |
|---|---|---|
| Cursor and selection steps | grapheme clusters = Khmer syllables | `BreakIterator.getCharacterInstance()` |
| Line breaking | dictionary word segmentation (`khmerdict.dict`) | `BreakIterator.getLineInstance(new ULocale("km"))` |
| Case mapping | none (Khmer has no case) | |
| Normalization | NFC is safe but does not unify every typing order (see [05 §6](../docs/05-khmer-script-primer.md)) | `Normalizer2.getNFCInstance()` |

## 8. Input

Khmer players type with the operating system's keyboard (Khmer NiDA layout on Windows, macOS and Linux; Gboard and Samsung Keyboard on Android; the built-in Khmer keyboard on iOS). These keyboards type characters directly (no composition window), so the game receives ordinary Unicode characters. This should be confirmed on each platform during testing.

## 9. How to reproduce these values

```java
ULocale km = new ULocale("km_KH");
km.getDisplayName(km);                                  // ខ្មែរ (កម្ពុជា)
PluralRules.forLocale(km).getKeywords();                // [other]
NumberFormat.getInstance(km).format(1234567.891);       // 1,234,567.891
NumberingSystem.getInstance(km).getName();              // latn
DateFormat.getDateInstance(DateFormat.FULL, km);        // អង្គារ 8 ធ្នូ 2026
Calendar.getInstance(km).getFirstDayOfWeek();           // 1 (Sunday)
```

Run with `icu4j-78.3.jar` (the copy in the Minecraft libraries folder, or the one `reference-code/java-probe/Fetch.java` downloads).

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
