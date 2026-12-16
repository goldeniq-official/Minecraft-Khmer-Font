# Translation QA report

Generated on 17 December 2026 by the checks in [tools/check_km_lang.py](tools/check_km_lang.py), against the English files of Java Edition 26.4 and Bedrock Edition 1.26.71.

These checks are mechanical. They catch broken placeholders, formatting codes and Khmer encoding errors. They do not judge whether a translation is correct or natural; that is the job of native review ([docs/07 §4](../docs/07-localization-plan.md)).

## 1. Mechanical checks

| File | Keys translated | Errors | Warnings |
|---|---|---|---|
| Java Edition 26.4 | 8,805 of 8,805 | 0 | 494 (W1 440, W5 54) |
| Bedrock `resource_packs/vanilla/texts` | 13,554 of 13,554 | 0 | 493 (W1 401, W5 92) |
| Bedrock `resource_packs/oreui/texts` | 6,280 of 6,280 | 0 | 206 (W1 202, W5 4) |
| Bedrock `resource_packs/persona/texts` | 80 of 80 | 0 | 27 (W1 27) |
| Bedrock `resource_packs/chemistry/texts` | 294 of 294 | 0 | 37 (W1 37) |
| Bedrock `resource_packs/beta/texts` | 25 of 25 | 0 | 0 (–) |
| Bedrock `resource_packs/platform_gdk_pc/texts` | 6 of 6 | 0 | 0 (–) |
| Bedrock `resource_packs/editor/texts` | 3,145 of 3,145 | 0 | 46 (W1 38, W5 8) |
| Bedrock `resource_packs/editor-annotations/texts` | 60 of 60 | 0 | 8 (W5 8) |
| Bedrock `behavior_packs/chemistry/texts` | 2 of 2 | 0 | 0 (–) |
| Bedrock `resource_packs/persona/pieces/emote_followMe/texts` | 3 of 3 | 0 | 0 (–) |
| Bedrock `resource_packs/persona/pieces/emote_overThere/texts` | 3 of 3 | 0 | 0 (–) |
| Bedrock `resource_packs/persona/pieces/emote_simpleClap/texts` | 3 of 3 | 0 | 0 (–) |
| Bedrock `resource_packs/persona/pieces/emote_wave/texts` | 3 of 3 | 0 | 0 (–) |

Total: 32,263 keys, 0 errors. The review file was compared with every language file: 32,256 keys, no difference (7 keys are blank in the English file and have no row).

Warning codes: W1 identical to English (names, brands, codes and key names kept on purpose); W2 COENG without a following consonant; W3 mark without a base; W4 typed zero-width space; W5 Khmer sentence ending in ASCII punctuation. The W1 cases were reviewed batch by batch. They are product names, song and painting titles, invented creature names kept in Latin letters, key names, chemical formulas, formats such as `<%s> %s`, and Roman numerals.

## 2. Name consistency

Sentences that mention a block, item or mob by a multi-word name were checked for the Khmer name from the termbase. 336 distinct sentences were checked on 17 December 2026. Three names that had a second Khmer form (Brewing Stand, Ice Ball, Poplar Leaves) were aligned. One remains, where the Khmer uses a grammatical variant:

| English name | Sentences without the exact termbase form |
|---|---|
| Slow Falling | 1 |

English names that are also ordinary words were listed and read. Two had the wrong Khmer and were corrected: the item "Sign" had the verb "to sign", and the item "Repeater" had the Khmer for "repeat".

## 3. Terms aligned across batches (version 1.0)

The draft was made in batches. Terms that different batches had translated differently were aligned to one form. Number of strings changed per term:

| Term | Strings changed |
|---|---|
| chunk | 68 |
| party | 47 |
| structure | 35 |
| host | 34 |
| slot | 34 |
| teleport | 24 |
| multiplayer | 23 |
| entity | 23 |
| operator | 21 |
| cheats | 20 |
| joystick | 20 |
| biome | 17 |
| story feed | 10 |
| backup | 9 |
| namespace | 8 |
| vibrant visuals | 8 |
| crosshair | 6 |
| text to speech | 6 |
| beacon | 3 |
| thumbnail | 3 |
| experiments | 2 |
| social drawer | 2 |
| stronghold | 2 |
| sneak | 2 |
| cape | 2 |
| accessibility | 2 |
| narrator | 2 |
| woodland mansion | 1 |
| bastion remnant | 1 |

The chosen forms are in the [glossary](glossary/glossary.csv) with status `proposal`.

## 4. Not covered by these checks

- Changed English in the `oreui` and `editor` packs between 1.26.65 and 1.26.71. New and removed keys were found by comparing key names, and changed English in the `vanilla` pack by comparing Mojang's published samples. The old English of the other packs was not kept, so a text whose wording changed under the same key would not be noticed unless its placeholders changed too.
- Meaning, tone and naturalness: native review.
- Text length in buttons and tooltips: in-game check.
- Strings whose English text is shared by keys with different meanings: listed in the `note` column of the [review file](review/review-status.tsv) where found.

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
