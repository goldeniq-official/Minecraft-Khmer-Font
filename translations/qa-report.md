# Translation QA report

Generated on 8 December 2026 by the checks in [tools/check_km_lang.py](tools/check_km_lang.py), against the English files of Java Edition 26.2 and Bedrock Edition 1.26.65.

These checks are mechanical. They catch broken placeholders, formatting codes and Khmer encoding errors. They do not judge whether a translation is correct or natural; that is the job of native review ([docs/07 §4](../docs/07-localization-plan.md)).

## 1. Mechanical checks

| File | Keys translated | Errors | Warnings |
|---|---|---|---|
| Java Edition 26.2 | 8,123 of 8,123 | 0 | 454 (W1 404, W5 50) |
| Bedrock `resource_packs/vanilla/texts` | 13,413 of 13,413 | 0 | 488 (W1 398, W5 90) |
| Bedrock `resource_packs/oreui/texts` | 6,072 of 6,072 | 0 | 200 (W1 196, W5 4) |
| Bedrock `resource_packs/persona/texts` | 80 of 80 | 0 | 27 (W1 27) |
| Bedrock `resource_packs/chemistry/texts` | 294 of 294 | 0 | 37 (W1 37) |
| Bedrock `resource_packs/beta/texts` | 25 of 25 | 0 | 0 (–) |
| Bedrock `resource_packs/experimental_y_2026_drop_4/texts` | 18 of 18 | 0 | 1 (W1 1) |
| Bedrock `resource_packs/experimental_poi/texts` | 3 of 3 | 0 | 0 (–) |
| Bedrock `resource_packs/platform_gdk_pc/texts` | 6 of 6 | 0 | 0 (–) |
| Bedrock `resource_packs/editor/texts` | 2,714 of 2,714 | 0 | 39 (W1 31, W5 8) |
| Bedrock `behavior_packs/chemistry/texts` | 2 of 2 | 0 | 0 (–) |
| Bedrock `resource_packs/persona/pieces/emote_followMe/texts` | 3 of 3 | 0 | 0 (–) |
| Bedrock `resource_packs/persona/pieces/emote_overThere/texts` | 3 of 3 | 0 | 0 (–) |
| Bedrock `resource_packs/persona/pieces/emote_simpleClap/texts` | 3 of 3 | 0 | 0 (–) |
| Bedrock `resource_packs/persona/pieces/emote_wave/texts` | 3 of 3 | 0 | 0 (–) |

Total: 30,762 keys, 0 errors.

Warning codes: W1 identical to English (names, brands, codes and key names kept on purpose); W2 COENG without a following consonant; W3 mark without a base; W4 typed zero-width space; W5 Khmer sentence ending in ASCII punctuation. The W1 cases were reviewed batch by batch. They are product names, song and painting titles, invented creature names kept in Latin letters, key names, chemical formulas, formats such as `<%s> %s`, and Roman numerals.

## 2. Name consistency

Sentences that mention a block, item or mob by a multi-word name were checked for the Khmer name from the termbase. 444 sentences were checked; in 1 the termbase form was not found verbatim, usually because the sentence uses a grammatical variant. These are listed for review:

| English name | Sentences without the exact termbase form |
|---|---|
| Slow Falling | 1 |

## 3. Terms aligned across batches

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

- Meaning, tone and naturalness: native review.
- Text length in buttons and tooltips: in-game check.
- Strings whose English text is shared by keys with different meanings: listed in the `note` column of the [review file](review/review-status.tsv) where found.

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
