# Khmer localization plan

How the Khmer translation was produced, how it is checked, and how it could reach the game for each edition.

## 1. What exists today

```mermaid
flowchart TD
    EN["English source<br/>Java en_us.json<br/>Bedrock en_US.lang (13 files)"]:::base --> U["Deduplicated units<br/>one per distinct English text"]:::base
    U --> G["Glossary + names termbase<br/>(fixed before sentences)"]:::new
    G --> D["Machine-assisted draft<br/>by batch"]:::new
    D --> C["Mechanical checks<br/>placeholders, codes, script"]:::good
    C --> O["km_kh.json (Java)<br/>km_KH.lang (Bedrock)"]:::good
    O --> R["Native review<br/>per string"]:::open
    R --> I["In-game check"]:::open
    classDef base fill:#e8edf3,color:#111,stroke-width:0px
    classDef new fill:#fff1c7,color:#111,stroke-width:0px
    classDef good fill:#d9f0df,color:#111,stroke-width:0px
    classDef open fill:#f9dcdc,color:#111,stroke-width:0px
```

| Item | Where | State |
|---|---|---|
| Java Edition translation, every key of 26.4's `en_us.json` | [translations/java/](../translations/java/) | Draft, mechanically checked |
| Bedrock Edition translation, every key of the thirteen 1.26.71 `en_US.lang` files (eight resource packs, the chemistry behaviour pack, four emote packs) | [translations/bedrock/](../translations/bedrock/) | Draft, mechanically checked |
| Glossary and names termbase | [translations/glossary/](../translations/glossary/) | Proposal for review |
| Style guide | [translations/style-guide.md](../translations/style-guide.md) | Proposal for review |
| Review status per string | [translations/review/](../translations/review/) | Tracking file |
| Locale data (plurals, numbers, dates, sorting) | [translations/locale-data.md](../translations/locale-data.md) | Reference |

The current counts are in [translations/README.md](../translations/README.md).

## 2. How each edition is translated

| Edition | Who translates | Route proposed |
|---|---|---|
| Java Edition | Community volunteers on Crowdin. A language ships when Mojang approves it. | Mojang adds Khmer (Crowdin code `km`) as a target language. The draft in this repository can be imported as suggestions for volunteers to accept, change or reject. Proofreaders approve. |
| Bedrock Edition | Professional localizers contracted by Mojang and Microsoft. | The draft, glossary and style guide are offered as reference material for the vendor, with native review by the community. |

Language identity: code `km_kh` (Java) and `km_KH` (Bedrock), name ខ្មែរ, region កម្ពុជា. This follows the CLDR autonym and the pattern of `th_th` "ไทย" in Java Edition.

## 3. Method

1. Source. The English text was read from the shipped files of Java Edition 26.2 and Bedrock Edition 1.26.65, and for version 2.0 from those of 26.4 and 1.26.71. Identical English texts were translated once and reused for every key that has them, so that the same text reads the same everywhere.
2. Terms first. A base glossary of about 230 terms (colours, materials, block shapes, tools, animals, interface words) was fixed first; with the terms aligned later, the published glossary has 305. Then every block, item, mob, biome, effect and enchantment name (now 2,843 names) was translated by composition from the glossary, for example ក្ដារឈើអុក for Oak Planks. Sentences were translated last, using those names.
3. Draft. Sentences were drafted by Chhit Sungchhay with machine assistance, batch by batch, under the glossary and the style guide.
4. Checks. Each batch was checked mechanically: placeholders, formatting codes, line breaks, icons, typed zero-width spaces, broken subscripts, marks without a base. A batch was accepted only with no errors.
5. Consistency. Terms coined in different batches were compared and aligned.

The draft is a starting point for native review and does not replace it. Chhit Sungchhay reviews every string first and corrects it where needed; other native reviewers then check it.

## 4. Review status per string

Each string carries one status in the review file. A string moves forward only.

| Status | Meaning | Who sets it |
|---|---|---|
| `draft` | Machine-assisted draft that passed the mechanical checks | Tooling |
| `terms-checked` | Game terms match the glossary | Terminology reviewer |
| `native-reviewed` | Read and corrected by a native Khmer speaker | Native reviewer |
| `in-game-checked` | Seen in the game: fits, wraps and reads correctly | Tester |
| `approved` | Final | Proofreader |

On Crowdin these map to the platform's own states: a suggestion (`draft` to `native-reviewed`) and an approved translation (`approved`).

## 5. Style rules (summary)

The full guide is [translations/style-guide.md](../translations/style-guide.md).

1. Register. Polite and neutral. "You" is អ្នក. No gendered particles (បាទ, ចាស); "Yes" and "OK" are យល់ព្រម.
2. Spelling. Standard orthography: the Chuon Nath dictionary as updated in the Royal Academy of Cambodia's Khmer Dictionary 2022. Syllables in Unicode's recommended typing order.
3. Spaces. No spaces between words. A space only between phrases, around Latin words and numbers, and where the English layout needs one. Never U+200B ZERO WIDTH SPACE: line breaking is the engine's job.
4. Placeholders and codes are kept exactly. Word order may change by using positional forms (`%1$s`, `%2$s`).
5. Digits. Western digits (0–9), as the game formats numbers.
6. Punctuation. Sentences end with ។. A colon between a label and a value stays ":"; ៖ is used before a list or a quotation in running text.
7. Names. Brand and product names stay in Latin letters (Minecraft, Realms, Marketplace, Xbox). Common nouns are translated (Diamond ពេជ្រ, Sword ដាវ). Invented names stay in Latin letters (Creeper, Enderman, Nether, Redstone), with Khmer for the ordinary words around them (Iron Golem → Golem ដែក).
8. Length. Khmer is taller and often longer than English. Buttons and tabs use the shortest correct wording.

## 6. Terminology authority

The glossary is a proposal. Before release it should be checked against:

- the terms approved by the National Council of Khmer Language at the Royal Academy of Cambodia, which reviews and publishes official Khmer terminology;
- the conventions of Microsoft's localization vendor for Khmer, if Bedrock is localised professionally. Microsoft's public list of localization style guides did not include Khmer when checked on 8 December 2026.

Points where players may prefer a loanword or the English form are marked in the glossary for a community decision.

## 7. Team

| Role | Number | Requirement |
|---|---|---|
| Coordinator | 1 | Chhit Sungchhay (GoldenIQ), proposed: contact point for Mojang, schedule, glossary |
| Proofreaders | 2–3 | Native Khmer, strong English, long-time players; rights granted by Mojang on Crowdin |
| Native reviewers and translators | 10–20 | Khmer players recruited from Cambodian Minecraft communities |
| Terminology reviewer | 1–2 | A Khmer language teacher or linguist |
| Chat moderation reviewers | 2 | Native speakers who build the Khmer moderation word list ([11 §3](11-open-questions-and-risks.md)) |

## 8. Quality assurance

1. Mechanical checks with [check_km_lang.py](../translations/tools/check_km_lang.py) against the English files, for Java JSON and Bedrock `.lang`. Results: [translations/qa-report.md](../translations/qa-report.md).
2. In-game screenshots of representative screens (main menu, options, world creation, chat, signs, books, inventory, advancements) at GUI scales 2 and 4. These need text shaping in the game, or the [Khmer Text mod](../reference-code/khmer-text-mod/README.md) for an early review.
3. A consistency pass against the glossary before each release.
4. A feedback route for players: translation errors go to the Khmer proofreaders on Crowdin, not to the bug tracker.

## 9. Keeping up with new versions

Every snapshot adds and changes strings. The tooling compares a new `en_us.json` or `en_US.lang` with the last translated one and lists new, changed and removed keys, so only those need translating and reviewing.

## 10. Timeline (estimate)

Months are counted from a decision by Mojang to add Khmer. Every step that depends on Mojang is Mojang's to schedule.

| Step | When | Depends on |
|---|---|---|
| Native review of the most visible strings (menus, options, death screen, chat) | Month 1 | Reviewers |
| Khmer enabled on Crowdin for Java Edition | Month 1–3 | Mojang |
| Import of the draft as suggestions; proofreading | 1–2 months after enablement | Team |
| Khmer visible in a snapshot | When text shaping ships ([03](03-java-design-proposal.md)) | Mojang |
| Bedrock reference material handed to the vendor | On request | Mojang, Microsoft |

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
