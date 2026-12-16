# Sources

Primary evidence (the game files themselves) comes first. Web sources back the market, policy and licence statements.

## Game files examined (primary)

| What | Version | Where |
|---|---|---|
| Minecraft: Java Edition client and libraries | 26.2 (2026-06-16) | version manifest and `libraries.minecraft.net` (jars pinned by SHA-1 in `reference-code/java-probe/Fetch.java`) |
| `lwjgl-freetype` natives with HarfBuzz 14.4.0 | 3.4.1-mojang-2.15.0.3 | https://libraries.minecraft.net/org/lwjgl/lwjgl-freetype/3.4.1-mojang-2.15.0.3/ |
| `lwjgl-harfbuzz` Java bindings | 3.4.1 | https://repo1.maven.org/maven2/org/lwjgl/lwjgl-harfbuzz/3.4.1/lwjgl-harfbuzz-3.4.1.jar |
| Minecraft: Java Edition client and libraries | 26.4 (2026-12-08), 26.4.1-rc-4 | version manifest, https://piston-meta.mojang.com/mc/game/version_manifest_v2.json |
| `lwjgl-freetype` natives with HarfBuzz 14.4.0 | 3.4.3-mojang-2.15.0 | https://libraries.minecraft.net/org/lwjgl/lwjgl-freetype/3.4.3-mojang-2.15.0/ |
| GNU Unifont asset | as shipped with 26.2 (asset hash `ccd5ac4767ce0a9c71d1dd62f2dc25449789b5dd`) | `.minecraft/assets/objects/cc/` |
| Minecraft: Bedrock Edition for Windows | 1.26.65 (package 1.26.6501.0), 1.26.71 (package 1.26.7101.0) | `C:\XboxGames\Minecraft for Windows\Content` |

## Market and language

| Statement | Source |
|---|---|
| Cambodia: 17.9 million people (Oct 2025), 12.0 million internet users at the end of 2025 (67.3 %) | DataReportal, *Digital 2026: Cambodia*, https://datareportal.com/reports/digital-2026-cambodia |
| About 17 million first-language Khmer speakers | Wikipedia, *Khmer language*, https://en.wikipedia.org/wiki/Khmer_language (citing Ethnologue) |

## Minecraft channels and terms

| Statement | Source |
|---|---|
| Feedback posting rules (English, one idea per post, no outside links, search first) | https://feedback.minecraft.net/hc/en-us/articles/360003401232-Posting-Guidelines |
| Feedback site terms (use of suggestions) | https://feedback.minecraft.net/hc/en-us/articles/360004305512-Terms-of-Service |
| Existing Khmer request | https://feedback.minecraft.net/hc/en-us/community/posts/47563395337613-Minecraft-not-support-khmer-language |
| Minecraft EULA | https://www.minecraft.net/en-us/eula |
| Bug reports on complex scripts | https://bugs.mojang.com/browse/MC/issues/MC-87751, https://bugs.mojang.com/browse/MC/issues/MC-157148, https://bugs.mojang.com/browse/MC/issues/MC-279756 |
| Java translation on Crowdin and how new languages are added | https://crowdin.com/project/minecraft, https://minecraft.wiki/w/Crowdin |
| Resource pack format and font providers | https://minecraft.wiki/w/Resource_pack |
| Bedrock text and fonts | https://wiki.bedrock.dev/text/text-intro, https://learn.microsoft.com/en-us/minecraft/creator/documents/comprehensivepackcontents |
| Bedrock UI engine fonts (Coherent Gameface) | https://docs.coherent-labs.com/cpp-gameface/content_development/fonts_frontend/ |

## Legal, naming and terminology

| Statement | Source |
|---|---|
| Use of the Minecraft name: a Minecraft name must not be the dominant part of a title; a disclaimer that the work is not official; no redistribution of game files | Minecraft Usage Guidelines, https://www.minecraft.net/en-us/usage-guidelines |
| Microsoft's general policy of not accepting unsolicited ideas | Microsoft archived blog, *Unsolicited business proposals to Microsoft*, https://learn.microsoft.com/en-us/archive/blogs/mthree/unsolicited-business-proposals-to-microsoft-there-is-a-way |
| What other GitHub users may do with a public repository (view, fork) | GitHub Terms of Service, section D, https://docs.github.com/en/site-policy/github-terms/github-terms-of-service |
| Microsoft localization style guides (list of languages) | https://learn.microsoft.com/en-us/globalization/reference/microsoft-style-guides |
| National Council of Khmer Language: review and publication of terminology | Lexicon KH (Royal Academy of Cambodia), https://apps.apple.com/app/id1582381888; Phnom Penh Post, *RAC: consult institutions before coining new words*, https://phnompenhpost.com/national/rac-consult-institutions-coining-new-words |
| Khmer Dictionary 2022, the update of the Chuon Nath dictionary | Asia News Network, https://asianews.network/royal-academy-of-cambodia-announces-launch-of-modernised-khmer-dictionary |

## Fonts and licences

| Statement | Source |
|---|---|
| Battambang: sources, OFL 1.1, authors | https://github.com/danhhong/Battambang, https://github.com/google/fonts/blob/main/ofl/battambang/METADATA.pb |
| Kantumruy Pro: designers (Tep Sovichet, Wei Huang), OFL 1.1 | https://github.com/google/fonts/blob/main/ofl/kantumruypro/METADATA.pb, https://github.com/googlefonts/kantumruy-pro |
| Khmer OS fonts (LGPL, trademark notice in the font) | http://www.khmeros.info, https://github.com/KhmerSoftwareInitiative/khmer-unicode-fonts, and the font's own `name` table |
| Request to add Khmer OS to Google Fonts (open; no sources) | https://github.com/google/fonts/issues/11203 |
| SIL Open Font License 1.1 | https://openfontlicense.org |
| Noto Sans Khmer (variable, weights 100–900, OFL 1.1) | https://github.com/google/fonts/tree/main/ofl/notosanskhmer |
| Comfortable text size on displays: habitual 14.3′ too small against ISO 9241-303; 16–20′ cited | *Ophthalmic & Physiological Optics*, https://doi.org/10.1111/opo.13170 |

## Script and text processing

| Topic | Source |
|---|---|
| Khmer script rules | The Unicode Standard 17.0, §16.4 *Khmer*; code charts U+1780 and U+19E0 (https://www.unicode.org/charts/) |
| OpenType Khmer features | Microsoft Typography, *Developing OpenType Fonts for Khmer Script* |
| Khmer shaping engine | HarfBuzz source, `src/hb-ot-shaper-khmer.cc` (https://github.com/harfbuzz/harfbuzz) |
| Locale data, breaking, collation | ICU4J 78.3 / CLDR 48, run locally (see [translations/locale-data.md](translations/locale-data.md) §9) |

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](LICENSE.md).
