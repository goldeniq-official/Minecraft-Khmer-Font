# Khmer translations

Khmer (`km_kh`, `km_KH`) translations of every string in Minecraft: Java Edition 26.2 and Minecraft: Bedrock Edition 1.26.65, with the glossary, style guide and checks used to make them.

State: machine-assisted draft that passes the mechanical checks. Native review has not started. Every string is tracked from `draft` to `approved` ([docs/07 §4](../docs/07-localization-plan.md)).

## Contents

| Path | What it is | Size |
|---|---|---|
| [java/km_kh.json](java/km_kh.json) | Java Edition language file, every key of 26.2's `en_us.json` | 8,123 keys |
| [java/resource-pack/](java/resource-pack/) | The same file as a resource pack (pack format 88) that adds ខ្មែរ (កម្ពុជា) to the language list | – |
| [bedrock/](bedrock/) | Bedrock Edition `km_KH.lang` files, in the same folder layout as the game's `data/` folder, for the nine resource packs with text, the chemistry behaviour pack and four emote packs | 22,639 keys |
| [bedrock/languages.json](bedrock/languages.json) | The game's language list with `km_KH` added | – |
| [bedrock/resource-pack/](bedrock/resource-pack/) | A global resource pack that adds Khmer as a custom language, for testing | 19,896 keys |
| [glossary/glossary.csv](glossary/glossary.csv) | Interface and game terms; status `proposal`, `keep` (do not translate) or `avoid` | 305 terms |
| [glossary/names-termbase.csv](glossary/names-termbase.csv) | Every block, item, mob, biome, effect and enchantment name | 2,775 names |
| [style-guide.md](style-guide.md) | Rules for voice, spelling, spacing, placeholders and names | – |
| [review/review-status.tsv](review/review-status.tsv) | One row per distinct English text: its Khmer, the keys that use it, review status, reviewer and notes | 21,263 rows |
| [qa-report.md](qa-report.md) | Results of the mechanical checks | – |
| [locale-data.md](locale-data.md) | Plural rules, number and date formats, sorting, input | – |
| [tools/check_km_lang.py](tools/check_km_lang.py) | Checks a Khmer file against the English file; compares two English versions | – |

Java Edition and Bedrock Edition share many texts. The same English text has the same Khmer in both editions.

## The review file

`review/review-status.tsv` is tab-separated UTF-8 and opens in a spreadsheet. Columns:

| Column | Meaning |
|---|---|
| `id` | Unit number |
| `status` | `draft`, `terms-checked`, `native-reviewed`, `in-game-checked` or `approved` |
| `khmer` | The Khmer text |
| `keys` | Every key that uses this text. `J:` is Java Edition; `B:<pack>:` is a Bedrock pack. |
| `reviewer` | Name of the person who set the status |
| `note` | Remarks, for example a key that needs its own Khmer because its meaning differs |

The English text is not repeated here. It belongs to Mojang and is in every copy of the game: `assets/minecraft/lang/en_us.json` in the Java Edition client jar and `texts/en_US.lang` in each Bedrock pack.

## Checking a file

```
python -X utf8 tools/check_km_lang.py java/km_kh.json <path to en_us.json>
python -X utf8 tools/check_km_lang.py bedrock/resource_packs/vanilla/texts/km_KH.lang <path to en_US.lang>
python -X utf8 tools/check_km_lang.py --diff <old en_us.json> <new en_us.json>
```

The third command lists keys added, changed or removed between two versions, so that only those need translating.

## Trying the Java pack

Copy `java/resource-pack/` into `.minecraft/resourcepacks/`, enable it, and choose ខ្មែរ (កម្ពុជា) in Options › Language. Tested on Java Edition 26.2 on 8 December 2026: the language and its strings load, and the text is drawn unshaped, as explained in [docs/02](../docs/02-java-root-cause.md). That is the problem this repository describes, not a fault in the translation. With the [demonstration mod](../reference-code/khmer-text-mod/README.md) installed, the same strings are drawn correctly.

## Trying the Bedrock pack

[bedrock/resource-pack/](bedrock/resource-pack/) is a resource pack that adds Khmer as a custom language. It holds the strings of the eight game resource packs in one `km_KH.lang` (all but the `editor` pack, which serves Bedrock Editor), plus `languages.json` and `language_names.json`, the files the Bedrock Wiki documents for custom languages ([Bedrock Wiki, *Intro to Text & Localization*](https://wiki.bedrock.dev/text/text-intro)).

1. Copy the folder into Bedrock's `resource_packs` folder, or zip it and rename the zip to `.mcpack`.
2. Apply it as a global resource pack (Settings › Global Resources).
3. Choose ខ្មែរ (កម្ពុជា) in Settings › Language.
4. Before removing the pack, switch back to another language first. The Bedrock Wiki warns that the game crashes otherwise.

Tested on Bedrock Edition 1.26.65 for Windows on 8 December 2026: the strings load, Ore UI screens draw them correctly, and older screens and chat draw them unshaped ([docs/04 §4](../docs/04-bedrock-assessment.md)).

The per-pack files under `bedrock/resource_packs/` and `bedrock/behavior_packs/` keep the game's own folder layout and are reference material for Mojang's localization process.

## Licence

The Khmer text is © 2026 Chhit Sungchhay (GoldenIQ), under [LICENSE.md](../LICENSE.md). The keys and the English text they translate belong to Mojang ([NOTICE.md](../NOTICE.md)).

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
