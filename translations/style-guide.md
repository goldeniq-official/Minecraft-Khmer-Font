# Khmer style guide for Minecraft

For translators and reviewers of Minecraft: Java Edition and Bedrock Edition in Khmer (`km_kh`, `km_KH`). Where this guide and the [glossary](glossary/) disagree, the glossary wins for terms and this guide wins for everything else.

## 1. Audience and voice

Many players are children and teenagers. Write plain, friendly and correct Khmer that a 12-year-old Cambodian player understands at once.

| Rule | Example |
|---|---|
| "You" is អ្នក | You died! → អ្នកបានស្លាប់! |
| No gendered politeness particles (បាទ, ចាស) | Yes → យល់ព្រម |
| No royal or religious register for ordinary actions | Eat → ញ៉ាំ, not សោយ or ឆាន់ |
| Instructions are polite and direct; សូម only where English says "please" or the tone needs it | Press %s to jump → ចុច %s ដើម្បីលោត |
| Error messages say what happened and what to do, without blame | Could not connect to the server → មិនអាចភ្ជាប់ទៅ Server បានទេ |

## 2. Spelling and typing

- Spelling follows the Chuon Nath dictionary, as updated in the Royal Academy of Cambodia's Khmer Dictionary 2022.
- Characters are typed in Unicode's recommended order inside each syllable: consonant, subscripts (្ + consonant), register sign (៉ or ៊), dependent vowel, then other signs. The wrong order may look right in one font and break in another.
- Use the subscript ្ដ (da) or ្ត (ta) as the dictionary spells the word.
- Never type U+200B ZERO WIDTH SPACE. Line breaking is the game's job.

## 3. Spaces and punctuation

| Rule | Example |
|---|---|
| No spaces between words | បង្កើតពិភពថ្មី |
| A space between phrases or clauses, as in normal Khmer prose | |
| A space around Latin words, numbers and placeholders | ប្រអប់ Shulker; កម្រិត %s |
| Sentence end: ។ | Game saved. → បានរក្សាទុកហ្គេម។ |
| Label and value: keep ":" | Seed: %s → គ្រាប់ពូជ: %s |
| Before a list in running text: ៖ | |
| Keep "..." where the English has it | Loading... → កំពុងផ្ទុក... |
| Question and exclamation marks as in English | |
| Western digits (0–9); the game formats numbers | |

## 4. Placeholders and codes (never change)

| Kind | Examples | Rule |
|---|---|---|
| Java placeholders | `%s`, `%d`, `%1$s`, `%2$s`, `%%` | Same number and types. To change word order, use positional forms: `%s %s` may become `%2$s ... %1$s`. |
| Bedrock placeholders | `%1`, `%2`, `%s`, `%d`, `%1$s` | Same rule |
| Formatting codes | `§a`, `§l`, `§r` | Same codes, same number; place them around the matching Khmer words |
| Icons | `:_gamepad_face_button_down:` | Copy exactly |
| Line breaks | `\n` | Same number |
| Bedrock emote markers | `@`, `&word&` | `@` is the player name; `&...&` marks the emphasised words, which are translated |
| JSON examples, commands, file names, key names | `/give @p`, `F3`, `{"text":"..."}` | Copy exactly |

## 5. Names

| Kind | Rule | Examples |
|---|---|---|
| Brands and products | Latin letters | Minecraft, Realms, Marketplace, Minecoins, Xbox, Java Edition, Bedrock Edition |
| Invented creatures, materials and places | Latin letters; translate the ordinary words around them | Creeper; Golem ដែក (Iron Golem); ប្រអប់ Shulker (Shulker Box); ថ្ម End (End Stone) |
| Ordinary things | Translate | Diamond ពេជ្រ, Sword ដាវ, Oak Planks ក្ដារឈើអុក |
| Song, painting and people's names | Leave as they are | |

Compound names put the noun first, then the material, then colour or modifier, as Khmer does:

| English | Khmer |
|---|---|
| Red Wool | រោមចៀមក្រហម |
| Iron Sword | ដាវដែក |
| Polished Andesite Stairs | ជណ្ដើរថ្មអង់ដេស៊ីតខាត់រលោង |
| Waxed Exposed Copper Door | ទ្វារស្ពាន់ប៉ះខ្យល់លាបក្រមួន |
| Deepslate Iron Ore | រ៉ែដែកក្នុងថ្មស្លេតជ្រៅ |
| Potted Cactus | ដើមដំបងយក្សក្នុងផើង |

## 6. Length

Khmer is taller than Latin text and often longer. Buttons, tabs and toggles take the shortest correct wording. When a label is clearly too long, shorten it rather than abbreviate words.

## 7. Words with two meanings

Decide from the key, which says where the text appears. Examples:

- "Log" in a block key is a wooden log (កំណាត់ឈើ). In a test-block or debug key it is a record (កំណត់ហេតុ).
- "Board" may mean getting on a boat (ឡើងជិះ) or a board (ក្ដារ).
- "Light" may be light (ពន្លឺ), light-coloured (ខ្ចី) or not heavy (ស្រាល).

When a single English text is used by several keys with different meanings, the review file flags it so that each key can get its own Khmer.

## 8. Terminology decisions

- The glossary is a proposal until reviewed. A term changes only through the review process in [docs/07](../docs/07-localization-plan.md), so that it changes everywhere at once.
- Where players already use an English word in daily speech (Server, Skin), the glossary may keep it. The National Council of Khmer Language's approved terms are preferred where they exist and are understood by players.

## 9. Before submitting

1. Run `python -X utf8 tools/check_km_lang.py <Khmer file> <English file>` and fix every error.
2. Read the string where it appears in the game, when possible.
3. Set the string's status in the review file ([docs/07 §4](../docs/07-localization-plan.md)).

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
