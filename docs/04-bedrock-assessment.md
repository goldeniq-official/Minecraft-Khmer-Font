# Bedrock Edition: assessment

| | |
|---|---|
| Build examined | Minecraft: Bedrock Edition for Windows (GDK), package 1.26.6501.0 (1.26.65), installed under `C:\XboxGames\Minecraft for Windows\Content` |
| Method | Reading the shipped data files and the symbol names in the shipped binaries. Bedrock's source code is not public, so this document separates [F] facts read from shipped files from [Q] questions only Mojang can answer. Android, iOS and consoles were not examined. Section 4 records an in-game test on Windows [T]. |
| Newer version | The file findings below were checked again in 1.26.71 on 17 December 2026 and still hold ([13 §4](13-update-java-26.4-bedrock-1.26.71.md)) |

## 1. Languages [F]

`data/resource_packs/vanilla/texts/languages.json` lists 29 languages:
`en_US en_GB de_DE es_ES es_MX fr_FR fr_CA it_IT ja_JP ko_KR pt_BR pt_PT ru_RU zh_CN zh_TW nl_NL bg_BG cs_CZ da_DK el_GR fi_FI hu_HU id_ID nb_NO pl_PL sk_SK sv_SE tr_TR uk_UA`.

Apart from Indonesian, no South or Southeast Asian language is present (no Thai, Vietnamese, Hindi or Khmer). Bedrock Edition is translated by professional localizers rather than Crowdin volunteers (Minecraft Wiki, *Crowdin*), so adding Khmer is a product decision for Mojang.

## 2. Fonts [F]

| File | Content | Khmer |
|---|---|---|
| `font/font_metadata.json` (inside `__brarchive/font.brarchive`) | Declares `MinecraftTen` (`ttf`), `OldSmoothFont` (`msdf`, pages `font/smooth/smooth_`) and aliases (`SmoothFontLatin`, `SmoothFontWithHangulFallback`, `SmoothWithEmoticons`, `MinecraftTenEmoticon`, `SmoothSmall`) that fall back to `UnicodeFont` for given code point ranges | – |
| `font/glyph_00.png` … `glyph_FF.png` | The bitmap "Unicode" font: 256 code points per page, 16 × 16 cells | `glyph_17.png` covers U+1700–17FF, including Khmer |
| `font/smooth/smooth_XX.fontdata` | Signed-distance-field pages for the smooth font | No page `17` (pages present: 00–04, 20–21, 2E–D7, F9–FF) |
| `font/minecraft-ten.ttf` (557 glyphs) | Title font | No Khmer code points |
| `data/fonts/Mojangles.ttf` (251 glyphs) | Pixel UI font | No Khmer code points |

![Three rows of Bedrock 1.26.65 glyph_17.png (U+17B0–17DF), enlarged three times: Khmer dependent vowels and signs, each drawn on a dotted circle](../evidence/bedrock-1.26.65-glyph_17-rows-17B0-17DF-x3.png)

*Excerpt of a Mojang asset, shown for analysis: three of the page's sixteen rows.*

In `glyph_17.png`, consonants, independent vowels and digits are 16-pixel bitmaps, and every dependent vowel and sign is drawn on a dotted circle (◌). A bitmap page is addressed one code point per cell. In game, the older screens draw Khmer from this page: a row of separate cells, with a dotted circle at every dependent vowel and a dotted box at every subscript (§4, in-game test).

## 3. Text engines in the client [F]

Bedrock draws its interface with two systems.

1. Legacy JSON UI (`ui/*.json`), drawn by the game's own text renderer from the bitmap and signed-distance-field pages above. `Minecraft.Windows.exe` contains the string `Khmer,Khmr`, the ISO 15924 entry of a script table; this does not indicate shaping.
2. Ore UI (newer screens), built on Coherent Labs Gameface (`cohtml.WindowsDesktop.dll`) with the Renoir renderer (`RenoirCore.WindowsDesktop.dll`) and its own ICU (`cohtml_icuuc.dll`, `data/icu/full.dat`). `RenoirCore.WindowsDesktop.dll` contains HarfBuzz symbols (`renoir::ThirdParty::hb_shape_plan_execute`, `hb_shape_plan_create_cached2`, `hb_shape_plan_plan`) and HarfBuzz's environment switches (`HB_OPTIONS`, `HB_SHAPER_LIST`). Coherent's public documentation says Gameface uses HarfBuzz when a font has a GPOS table. Whether Bedrock's Gameface build runs HarfBuzz's complex-script shapers for Khmer is not stated publicly [BQ1].

```mermaid
flowchart LR
    T["Khmer text"]:::base --> L["Legacy JSON UI<br/>bitmap / MSDF pages<br/>(glyph_17: one cell per code point)"]:::bad
    T --> O["Ore UI: Gameface + Renoir<br/>HarfBuzz inside"]:::good
    O --> R["Correct Khmer<br/>(seen in game, Windows)"]:::good
    classDef base fill:#e8edf3,color:#111,stroke-width:0px
    classDef bad fill:#f9dcdc,color:#111,stroke-width:0px
    classDef unknown fill:#fff1c7,color:#111,stroke-width:0px
    classDef good fill:#d9f0df,color:#111,stroke-width:0px
```

The in-game test (§4) shows that Gameface shapes Khmer on Windows. The legacy JSON UI and in-world text (signs, books, name tags, chat) would still need the work described for Java Edition in [03](03-java-design-proposal.md): run shaping, glyphs addressed by glyph id, and cluster-aware wrapping and cursor movement.

## 4. What a resource pack can do today [F][R]

| Approach | Expected result | Limit |
|---|---|---|
| Add `km_KH.lang` and a `languages.json` entry | Community packs use this method to add languages (documented on bedrock.dev) | Rendering is unchanged |
| Replace `glyph_17.png` | Can remove the dotted circles and adjust shapes | Still one cell per code point: no reordering, no subscripts |
| Map common syllables to Private Use Area code points drawn as pictures | Partial | The text is no longer real Khmer, so search, chat and copy and paste break; not a solution |

The Khmer `.lang` files in [translations/bedrock](../translations/README.md) follow the first approach.

### In-game test, 8 December 2026 [T]

The test pack in [translations/bedrock/resource-pack/](../translations/bedrock/resource-pack/) was applied as a global resource pack in Bedrock Edition 1.26.65 for Windows, with the language set to `km_KH`. Results:

| Where | What was seen |
|---|---|
| Language | The game loaded the Khmer strings from the pack. With the content log turned on, loading a world reported no pack errors. |
| Ore UI screens (Play, Create New World, Marketplace) | Khmer drawn correctly: vowels before the consonant, subscripts formed, long lines wrapped ([image](../evidence/bedrock-1.26.65-km_KH-ore-ui.png)); small and light beside English (below) |
| Older screens (title buttons, pause menu), chat and in-game messages | Khmer drawn from `glyph_17.png`, one cell per code point. Every dependent vowel sits on a dotted circle (`លេង`, "Play", appears as `ល◌េង`), and every COENG with its consonant is drawn inside a dotted box, often overlapping the next letter. Longer text cannot be read: the chat line `សួស្ដី ខ្ញុំចូលចិត្តលេង Minecraft` is shown in [this image](../evidence/bedrock-1.26.65-km_KH-chat-x3.png); see also the [title buttons](../evidence/bedrock-1.26.65-km_KH-legacy-ui-x2.png). |
| Typing in chat | Khmer characters from the Windows keyboard arrive and are drawn as above |

So Bedrock needs shaping only in its older text path, and a Khmer font there. In Ore UI the shaping is right, but the Khmer is too small and light (below). Android, iOS and consoles were not tested.

**What a pack cannot fix.** The pack mechanisms examined here (language files, tested in the game; the `glyph_17.png` page and the smooth font, which has no Khmer page, read from the shipped files) all map one code point to one picture. None of them offers a step where letters could be reordered or stacked, so none of them can make the older screens and chat read correctly. The third approach in the table above would only hide the problem: text stored as private code points is no longer Khmer, so copied text, search, typed input and screen readers would not work with it, and the Ore UI screens that already work would break. The fix has to be in the engine: R-B2 below, for example by sending legacy text through the shaping that Gameface already performs for Ore UI. This conclusion covers supported pack mechanisms; it does not rule out changes only Mojang can make.

### Text size in Ore UI, measured [F][T]

Ore UI shapes Khmer correctly, but the Khmer is small and light beside the English. The cause is the font Khmer falls back to.

- **Fonts [F].** Ore UI sets text in `"Minecraft Seven v2"`, followed by the list `--localeSpecificNotoSansFonts` (`data/gui/dist/hbui/index-*.css`). Minecraft Seven has no Khmer. The only font in `data/gui/dist/hbui/fonts/` that has Khmer is `NotoSansMerged-Regular-*.ttf` (Noto Sans, version 2.000, weight 400, 114 Khmer characters). Its Khmer base letters (ក ប ស ន ម) are 0.586 em tall. Minecraft Seven's lowercase x-height is 0.500 em and its capitals are 0.700 em.
- **Measured in the game [T].** Source: the Create New World screenshot of the test above (window 2560 × 1459, cropped in [this image](../evidence/bedrock-1.26.65-km_KH-ore-ui.png)). The screen is a 16-inch laptop panel of 2560 × 1600 pixels, 34 × 22 cm, so one pixel is 0.133 mm. The visual angle assumes a viewing distance of 50 cm.

| Text | Part | Pixels | mm | Visual angle at 50 cm |
|---|---|---|---|---|
| Button `បង្កើត Realm សាកល្បងឥតគិតថ្លៃ` | Latin capital R | 17 | 2.3 | 15.5′ |
| Same button | Latin x-height (e, a) | 12 | 1.6 | 11.0′ |
| Same button, and the Survival button `រស់រានមានជីវិត` | Khmer base letters | 13 | 1.7 | 11.9′ |
| Game mode and difficulty descriptions | Khmer base letters | 10 | 1.3 | 9.1′ |
| Same descriptions | Khmer subscripts (`្យ`, `្ល`) | about 5 | 0.7 | about 4.5′ |

In the mixed button, the Khmer base letters end 5 pixels above the baseline of `Realm`.

**What this shows.**

1. **The ratio is not wrong.** At the same font size, Noto's Khmer base letters (0.586 em) are 1.17 times the Latin x-height (0.500 em). On the button, after pixel rounding, they are 1.08 times. Fonts designed to set Khmer beside Latin use about the same ratio: Kantumruy Pro 1.19, Battambang 1.21 ([06 §7](06-font-selection-and-licensing.md)).
2. **The comparison the eye makes is with Minecraft Seven's capitals and heavy pixel strokes.** English labels begin with a 17-pixel capital. Khmer has no capitals, so a Khmer word in the same button stands about three-quarters as tall as an English word. Noto Sans Regular also has thinner strokes than Minecraft Seven.
3. **Khmer carries more detail in the same height.** A Khmer letter has loops, vowel signs above and subscripts below. In the descriptions, the subscripts are about 5 pixels tall, too small to tell apart.
4. **The descriptions are below a comfortable size, and the button labels are at its edge.** A study in *Ophthalmic & Physiological Optics* ([doi:10.1111/opo.13170](https://doi.org/10.1111/opo.13170)) found that a habitual text size of 14.3 arcminutes was too small compared with ISO 9241-303. It cites 16–20′ as the range that reduces discomfort. On this screen, Khmer measures 9′ in the descriptions and 12′ on the buttons; the English capitals measure 15.5′. The standard itself was not read; its figures come from that study.

![Bedrock 1.26.65 Ore UI, enlarged twice. Rows A: the game today. Rows B and C: Khmer drawn 15 % and 30 % larger in Noto Sans Khmer Medium, on the Latin baseline](../evidence/bedrock-1.26.65-km_KH-ore-ui-size-today-and-larger-x2.png)

*Rows A are from the game. Rows B and C were drawn with Java's text layout by [OreSize.java](../reference-code/java-probe/OreSize.java), using the game's Minecraft Seven for `Realm`, so they are a mock-up and not the game. Each row is centred in the same panel. The game spaces Khmer letters slightly wider, so the widths differ; the heights are as labelled.*

**Proposal (R-B7).**

- **Size.** Draw Khmer in Ore UI so that its base letters are as tall as Minecraft Seven's capitals (row C). This means a Khmer font size of 0.700 ÷ 0.586 ≈ 1.2 times the element's font size. On the measured screen this raises the base letters from 13 to 17 pixels on buttons and from 10 to 13 pixels in descriptions.
  - Row B (15 % larger) is the smallest change that still helps, for layouts that cannot grow by 30 %.
  - Long Khmer labels then need the wrapping that Ore UI already performs.
- **Weight.** Use Noto Sans Khmer Medium (weight 500). It is the same design with the same metrics (base letters 0.586 em), from the Noto family that Ore UI already ships. The heavier stroke is closer to Minecraft Seven's. It is under the SIL Open Font License 1.1 and is available as a variable font with weights 100–900 (google/fonts, `ofl/notosanskhmer`).
- **Baseline.** Set Khmer runs on the same baseline as the Latin runs beside them.

A resource pack cannot make any of these changes. Ore UI's fonts and style sheets are in `data/gui/dist/hbui`, outside `resource_packs`, so the change has to come from Mojang.

## 5. Requirements for Bedrock Edition (proposal)

| ID | Requirement |
|---|---|
| R-B1 | A Khmer TrueType font available to every text engine (Battambang, OFL; about 116 KB for the regular weight; or Kantumruy Pro, OFL, where lines are as tight as Java's, see [06 §7](06-font-selection-and-licensing.md)), registered in `font_metadata.json` as a fallback for U+1780–17FF and U+19E0–19FF before `UnicodeFont` ([06](06-font-selection-and-licensing.md)) |
| R-B2 | Run shaping with HarfBuzz in the legacy text renderer, with itemization by script and font ([03 §3](03-java-design-proposal.md)) |
| R-B3 | Line breaking with ICU (`km` locale). `data/icu/full.dat` contains `khmerdict.dict` (with `thaidict`, `laodict`, `burmesedict`, `cjdict`); the smaller `partial.dat` contains only `cjdict` and `thaidict`. Which file each platform loads is open [BQ3]. |
| R-B4 | Cursor and deletion by cluster in every text field. The operating system's keyboard supplies Khmer characters; the client must display and edit them correctly. |
| R-B5 | Ore UI: shaping already works on Windows (§4). Confirm on the other platforms [BQ1] and use the same Khmer font as the legacy path |
| R-B6 | `km_KH` in `languages.json`, with professional translation and Khmer community terminology review ([07](07-localization-plan.md)) |
| R-B7 | Ore UI: Khmer base letters as tall as Minecraft Seven's capitals (about 1.2 times the font size), Noto Sans Khmer Medium, and one baseline with Latin (§4, *Text size in Ore UI*) |

## 6. Questions for Mojang

| ID | Question |
|---|---|
| BQ1 | Gameface shapes Khmer on Windows (§4). Does it do so on every platform, and which font does it use for Khmer? |
| BQ2 | Do the legacy text renderer and Ore UI share a glyph cache or atlas, and is it keyed by code point? |
| BQ3 | `full.dat` includes the Khmer break dictionary and `partial.dat` does not. Which file do the text engines load on each platform, and is `full.dat` available on mobile and consoles? |
| BQ4 | Do console certification rules or memory budgets limit adding a TrueType font of about 116 KB per weight? |
| BQ5 | Would Mojang accept community terminology review alongside professional Khmer translation, as for other languages? |
| BQ6 | Can Ore UI give one script its own size and weight, for example with `size-adjust` in `@font-face`, or with a rule that applies only for `km_KH`? |

## 7. How to reproduce

1. Open `Content\data\resource_packs\vanilla\texts\languages.json`.
2. `Content\data\resource_packs\vanilla\__brarchive\font.brarchive` (layout observed): an 8-byte header, a `u32` entry count (235), a `u32` version (1), then 256-byte entries (`u8` name length, name, padding, `u32` offset and `u32` size at bytes 248–255), followed by the data. Extract `glyph_17.png` and `font_metadata.json`.
3. Search `RenoirCore.WindowsDesktop.dll` for `hb_shape` and `HB_OPTIONS` (for example with `strings`), and `data/icu/full.dat` for `dict.dict`.
4. Check `Mojangles.ttf` and `minecraft-ten.ttf` for Khmer coverage with any font tool.

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
