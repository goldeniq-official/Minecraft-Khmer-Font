# Review guide

Each path below leads to the documents for one role and ends with a decision the reviewer can make.

## 1. Reading paths

```mermaid
flowchart TD
    S["Start: README"]:::start --> E["01 Executive summary<br/>(5 minutes)"]:::doc
    E --> Q{"Your role"}:::choice
    Q -->|"Java engineering"| J1["02 Root cause"]:::doc --> J2["Run the probe<br/>reference-code/java-probe"]:::act --> J3["03 Design for discussion"]:::doc --> J4["08 Test plan"]:::doc
    Q -->|"Bedrock engineering"| B1["04 Bedrock assessment"]:::doc --> B2["Questions BQ1–BQ6"]:::act
    Q -->|"Localization"| L1["09 Readiness checklist"]:::doc --> L2["07 Localization plan"]:::doc --> L3["translations/<br/>files, glossary, QA report"]:::act
    Q -->|"Legal / licensing"| G1["LICENSE.md + NOTICE.md"]:::doc --> G2["06 Font licensing"]:::doc
    Q -->|"Product / management"| P1["09 Readiness checklist"]:::doc --> P2["11 Open questions and risks"]:::doc
    classDef start fill:#d9e6f5,color:#111,stroke-width:0px
    classDef doc fill:#e8edf3,color:#111,stroke-width:0px
    classDef act fill:#d9f0df,color:#111,stroke-width:0px
    classDef choice fill:#fff1c7,color:#111,stroke-width:0px
```

| Role | Read | Time | Decision this supports |
|---|---|---|---|
| Anyone | [01 Executive summary](01-executive-summary.md) | 5 min | Whether the problem is real and worth a closer look |
| Java Edition engineer | [02](02-java-root-cause.md), then run [the probe](../reference-code/README.md), then [03](03-java-design-proposal.md), [08](08-test-plan.md) and [13](13-update-java-26.4-bedrock-1.26.71.md) | 50 min | Whether shaping with the bundled HarfBuzz is a viable direction |
| Bedrock Edition engineer | [04](04-bedrock-assessment.md), [13 §4](13-update-java-26.4-bedrock-1.26.71.md) | 15 min | Answers to BQ1–BQ6; which text paths need work |
| Localization | [09](09-readiness-checklist.md), [07](07-localization-plan.md), [translations/](../translations/README.md) | 30 min | Whether to enable Khmer on Crowdin; what the Bedrock vendor would need |
| Legal | [LICENSE.md](../LICENSE.md), [NOTICE.md](../NOTICE.md), [06](06-font-selection-and-licensing.md) | 15 min | Font licence acceptability; terms for using this material |
| Product | [09](09-readiness-checklist.md), [11](11-open-questions-and-risks.md) | 20 min | Priority and open risks |

## 2. How the pieces fit together

```mermaid
flowchart LR
    subgraph Evidence
        P["Probe programs"]:::act
        I["Evidence images"]:::act
        F["Font measurements"]:::act
    end
    subgraph Analysis
        A2["02 Java root cause"]:::doc
        A4["04 Bedrock assessment"]:::doc
        A6["06 Font choice"]:::doc
    end
    subgraph Proposal
        D3["03 Design"]:::doc
        D7["07 Localization plan"]:::doc
        D8["08 Test plan"]:::doc
    end
    subgraph Delivery
        T["translations/<br/>Java + Bedrock"]:::good
        C["09 Readiness checklist"]:::good
    end
    P --> A2
    I --> A2
    I --> A4
    F --> A6
    A2 --> D3
    A4 --> D3
    A6 --> D3
    D3 --> D8
    D7 --> T
    D8 --> C
    T --> C
    classDef doc fill:#e8edf3,color:#111,stroke-width:0px
    classDef act fill:#d9f0df,color:#111,stroke-width:0px
    classDef good fill:#d9e6f5,color:#111,stroke-width:0px
    style Evidence fill:#f6f8fa,stroke-width:0px
    style Analysis fill:#f6f8fa,stroke-width:0px
    style Proposal fill:#f6f8fa,stroke-width:0px
    style Delivery fill:#f6f8fa,stroke-width:0px
```

## 3. Path to Khmer in the game

The steps below are a proposal; each step's owner decides its timing.

```mermaid
flowchart LR
    S1["1. Review this report"]:::mojang --> S2["2. Enable Khmer on Crowdin<br/>(Java)"]:::mojang
    S2 --> S3["3. Community translation<br/>and proofreading"]:::community
    S1 --> S4["4. Text shaping<br/>behind a hidden option"]:::mojang
    S4 --> S5["5. Snapshot: Khmer and other<br/>complex scripts shaped"]:::mojang
    S3 --> S6["6. km_kh in a release<br/>with a Khmer font"]:::mojang
    S5 --> S6
    S5 --> S7["7. Native-speaker testing"]:::community
    S7 --> S6
    classDef mojang fill:#d9e6f5,color:#111,stroke-width:0px
    classDef community fill:#d9f0df,color:#111,stroke-width:0px
```

Blue steps would be decisions or work for Mojang; green steps can be done by the Khmer community, coordinated by the author.

## 4. Conventions in this repository

- Evidence labels: [B] read in the client bytecode, [P] measured by the probe, [A] read in the asset index or library manifest, [F] read in Bedrock's shipped files, [R] reported by others, [T] seen in an in-game test, [Q] question for Mojang.
- "Tested" means a program was run and its output inspected. Anything only inferred is stated as expected or open.
- Builds: Java Edition 26.2 and Bedrock Edition 1.26.65 for Windows, as installed on 8 December 2026. The findings were checked again on Java Edition 26.4 and Bedrock Edition 1.26.71 on 17 December 2026 ([13](13-update-java-26.4-bedrock-1.26.71.md)).
- Every claim, its evidence and its limits are listed in [10 Claims and evidence](10-claims-and-evidence.md).

---

Copyright © 2026 Chhit Sungchhay (GoldenIQ). All rights reserved. Terms: [LICENSE.md](../LICENSE.md).
