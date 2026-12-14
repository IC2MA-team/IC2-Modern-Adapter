# IC2 Modern Adapter — publication compliance

**Reviewer briefing and supporting evidence · 13 December 2026**  
**Project:** IC2 Modern Adapter (`ic2ma`) · **Maintainer:** ShipovskijKorp  
**Reference:** IndustrialCraft 2 Experimental 2.8.222-ex112 ([official file 3838713](https://www.curseforge.com/minecraft/mc-mods/industrial-craft/files/3838713))  
**Status:** Pre-release review; no final rights clearance, platform approval or all-target release validation is claimed.

> **AI disclosure:** Generative AI was used substantially in development, including code, architecture, tests, research and preparation of this legal and technical document. The bundled radiation icon is AI-generated. The references and evidence below are intended to be verifiable; this is not professional legal advice or a claim of public-platform AI eligibility.

## 1. Reviewer summary

IC2 Modern Adapter (IC2MA) is an unofficial modern implementation of the gameplay systems of IndustrialCraft 2 Experimental. It aims to reproduce functional mechanics, including the EU network, machinery and industrial progression, without distributing the legacy IC2 executable. It is not presented as an authorized fork, an official update or a relicensed edition of IC2.

The original IC2 JAR is mandatory. The user obtains it separately and places it in `ic2-original/`, outside `mods/`. IC2MA reads the archive as data, converts resources, recipe definitions and chest loot tables at runtime, and provides its own gameplay implementation. The inspected import path does not load or execute original IC2 Java classes. Original creative assets are genuinely used at runtime; they are not claimed to be unprotected or covered by IC2MA's own MPL-2.0 licence.

**Principal legal position.** All Rights Reserved (ARR) reserves rights in protected expression; it does not, by itself, give the original author exclusive rights over program functionality. The idea/expression distinction is established by [Directive 2009/24/EC, Art. 1(2)](https://eur-lex.europa.eu/eli/dir/2009/24/oj/eng), [SAS Institute v WPL, C-406/10](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62010CJ0406), and [17 U.S.C. § 102(b)](https://www.copyright.gov/title17/92chap1.html). A separately expressed implementation is not prohibited merely because its functional behaviour matches IC2. This argument depends on evidence of the implementation's provenance and does not resolve separate rights in original artwork, expressive data or local copying.

| Review question | Evidence / present status |
|---|---|
| Is the submission an original IC2 reupload? | The source snapshot contains no original IC2 JAR or loose class file; the original is a required external input. The final four built JARs have not yet been audited. See §§ 2, 5. |
| Is original IC2 Java code executed? | The inspected runtime boundary is a bounded, SHA-256-verified ZIP reader that exposes resource bytes, not Java classes. All four loader paths use this reader. See § 5. |
| Does similar gameplay violate ARR? | Not by itself: functional rules must be distinguished from protected implementation. Historical source comparison and its limitations are disclosed in § 4. |
| Are the original visuals distributed? | The intended distribution excludes the original JAR and generated resource pack. The 231 inspected source resources have no exact file or canonical JSON matches to the supplied reference; all nine PNGs also differ in decoded pixels from its 2,079 PNGs. Previously bundled transformed chest tables have been moved to local conversion; other derived data and rights remain under review. See §§ 3, 4. |
| Is local conversion itself authorized? | Open. Historical IC2 terms and statutory limitations must be assessed for the actual copying and use. No express permission is established. See § 3. |
| Are platform requirements satisfied? | External archive metadata, final descriptions, media, AI eligibility and other release gates remain open. See §§ 6–7. |

**Requested review:** distinguish the separately distributed implementation from the original archive and its local conversion. If a concern is identified, specify the relevant protected expression, operation or policy clause so that the project can provide evidence, correct the defect or obtain the necessary authorization. This position does not seek an exemption from valid platform requirements.

For details: [Legal basis](#2-legal-basis-independent-implementation) · [Original resources and licence](#3-original-ic2-licence-and-local-resource-use) · [Provenance](#4-source-and-asset-provenance) · [Technical evidence](#5-technical-evidence) · [Platform rules](#6-platform-rule-matrix) · [Release gates](#7-release-decision) · [History](#8-rights-contact-history).

## 2. Legal basis: independent implementation

### 2.1 Scope of ARR and software copyright

The [original CurseForge project](https://www.curseforge.com/minecraft/mc-mods/industrial-craft) is marked All Rights Reserved. Its file 3838713, uploaded on 19 June 2022, is the supported reference. IC2MA acknowledges that designation. It does not assert that IC2 is open source, public domain, abandoned into the public domain or available under MPL-2.0. ARR is not a licence for IC2MA, but neither does it expand the statutory scope of copyright.

| Authority | Application and limit |
|---|---|
| [Directive 2009/24/EC](https://eur-lex.europa.eu/eli/dir/2009/24/oj/eng), Arts. 1(2), 4 | Program expression is protected; underlying ideas and principles, including interface principles, are not. Functional energy calculations, machine state transitions and equipment capabilities can be independently implemented. Copying their protected code remains a separate issue. |
| [SAS Institute v World Programming, C-406/10](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62010CJ0406), paras. 39–45, 50–61, 63–70; operative points 1–3 | Program functionality, programming languages and functional data formats are not protected as software expression. The Court distinguishes actual code reproduction and protected documentation. SAS had no access to the original source or decompilation (para. 44); IC2MA cannot claim those same facts. |
| [Sony Computer Entertainment Europe v Datel, C-159/23](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62023CJ0159), paras. 48–51, operative part | Variable data incapable of reproducing program expression are distinguished from protected software. This supports separating functional values and expression; it is not an exemption for all data copied in RAM. |
| [17 U.S.C. §§ 101, 102(b), 103, 106](https://www.copyright.gov/title17/92chap1.html); [US Copyright Office: Games](https://www.copyright.gov/register/tx-games.html) | Methods of operation, systems and ideas are not copyrightable as such. Actual copying, adaptation of protected expression, distribution and public display may implicate exclusive rights. The game's literary and pictorial elements are not exempt. |
| [German UrhG §§ 69a–69g](https://www.gesetze-im-internet.de/englisch_urhg/englisch_urhg.html) | Example of national implementation of EU software law. The German text and applicable national law govern where relevant; this document does not establish a universal choice of law. |

**Application:** reproducing voltage tiers, functional input/output requirements, numerical formulas or machine behaviour is not itself proof of copying protected code. Similar names and interfaces can be necessary for compatibility. Their particular expressive arrangement, implementation, documentation or data compilation can still be protected. A new namespace, loader, version number, source language or rewritten formatting does not establish independence.

### 2.2 Development and interoperability

[Directive 2009/24/EC](https://eur-lex.europa.eu/eli/dir/2009/24/oj/eng), Art. 5(3), permits an entitled user to observe, study or test the functioning of a program while performing permitted acts. Art. 6 permits certain indispensable decompilation for interoperability of an independently created program, with conditions on access, availability, scope and subsequent use. It does not authorize distribution of substantially similar protected expression. Art. 5(1) has separate necessary-use and intended-purpose conditions; Art. 8 renders contractual terms contrary to Art. 6 or Art. 5(2)–(3) ineffective within its scope, not every use restriction.

[Sony v Connectix, 203 F.3d 596 (9th Cir. 2000)](https://law.justia.com/cases/federal/appellate-courts/F3/203/596/474793/) supports a case-specific US fair-use argument for intermediate reverse-engineering copies. It is not blanket permission to reproduce code or artwork in a final product. The actual history of access to reference materials and any copying must be reviewed; a clean-room development process is not asserted here. See § 4.

Where copied or derived protected expression is identified, the project must establish applicable permission or replace it through a genuinely independent implementation based on lawful functional specifications, and re-audit. Renaming, refactoring or AI paraphrasing is not sufficient. Copyright scope, contractual restrictions, patents, trademarks, trade secrets and database rights are distinct; jurisdiction and the applicable terms must be established for the actual acts.

## 3. Original IC2 licence and local resource use

### 3.1 Separate objects and acts

| Object | Distribution and handling |
|---|---|
| IC2MA release | Published by IC2MA; own eligible implementation under MPL-2.0, with other components under their own terms. All embedded data must be checked. |
| Original IC2 JAR | Separately acquired by the user from the official source. Original rights and terms remain applicable. No original executable is intended to be supplied by IC2MA. |
| Runtime pack | Created locally from the required input; contains original expression and converted data. Its reproduction, persistence, export, transmission and public presentation must be assessed separately. |

Developing the implementation, distributing it, obtaining the original, copying/converting it locally and displaying or transferring the results are different acts. Absence of the original binary from an upload does not prove that every act performed by the distributed tool is authorized.

### 3.2 IMS-License 2.0: clause-by-clause position

The [historical forum discussion, post #3](https://forum.industrial-craft.net/thread/16093-make-ic2-open-source/) reproduces IMS 2.0 terms on 12 February 2021, attributed to an [older IC2 publication](https://forum.industrial-craft.net/thread/9843-mc-1-7-ic%C2%B2-v-2-1-x-2-2-x-experimental/?postID=131008). The previous review could not retrieve that original post. The quoted conditions are relevant but have not been established as the complete operative terms of the exact 2.8.222-ex112 release; obtain the actual applicable terms and referenced conditions before relying on them. The following is an interpretation conditional on their applicability.

| Historical term (paraphrase) | IC2MA response and remaining issue |
|---|---|
| Rights reserved in original materials | Acknowledged. Independent expression of functional ideas is a different object; verify source and data provenance. |
| Files intended for playing IndustrialCraft 2 | The original is separately required, not mirrored. Using it as resources for another implementation may be argued to be outside the stated purpose; this is a genuine unresolved contractual issue. |
| Private modification permitted | Supports a possible basis for personal, non-exported transformations of a lawfully obtained copy. The original JAR is read-only. Whether this permission covers extraction into IC2MA, distribution of the tool, servers or commercial use is not established. |
| Publication of original or modified IC2 source prohibited | IC2MA does not intend to publish those sources; audit the current tree, historical public commits, and nonliteral reuse. |
| Publication of modified compiled IC2 conditional | IC2MA does not intend to publish a modified original executable. Confirm final JARs and absence of exported converted packs; derivative-expression analysis remains separate. |
| Redistribution of original files conditional | Link the authorized original file, not a mirror; do not bundle it into a release, installer, CI artifact or modpack without a separate basis. |
| Express permission may remove limitations | None is established for IC2MA. Permission is relevant where reserved rights or applicable terms cover an act; a lawful independent act or valid statutory limitation can be a different basis. Silence is not permission. |
| Screenshot/video addendum | Potentially relevant subject to authentic terms, required visible credit/link and scope. A showcase of IC2MA using original artwork is not automatically a showcase of the original mod within that clause. |

### 3.3 Local copying and conversion

IC2MA is not merely checking whether a user owns an old file. The compiler copies original resources and converts legacy blockstates, models, textures, language data and recipes; some original bytes remain unchanged in the runtime pack. See the source and tests in § 5. This must not be described as "no use of original assets" or "no copying because it is in memory."

**EU:** [Directive 2001/29/EC](https://eur-lex.europa.eu/eli/dir/2001/29/oj/eng), Arts. 2–4, protects creative works independently of software functionality. [Nintendo v PC Box, C-355/12](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62012CJ0355), para. 23, recognizes the separate creative value of game graphics and sound. [BSA, C-393/09](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62009CJ0393), paras. 41–51, distinguishes GUI expression from program code.

InfoSoc Art. 5(1) exempts certain temporary copies only if the cumulative conditions are met, including transient or incidental nature, integral and essential technological process, qualifying transmission or lawful use and no independent economic significance. A converted pack may last for the game session and may not be merely incidental. Lawful underlying use is itself a condition. Art. 5(2)(b) private copying is an optional national exception with conditions including noncommercial ends and compensation; it is not universally available and does not automatically authorize distribution of a conversion tool. Art. 5(5) further limits exceptions.

**US:** [17 U.S.C. § 117](https://uscode.house.gov/us/usc/119-124/t17/s117/) is limited to qualifying owners of computer program copies and essential-use or archival copies. It is not a general artwork licence. [§ 107](https://www.law.cornell.edu/uscode/text/17/107) requires a case-specific fair-use assessment:

| Factor | Arguments and counterarguments |
|---|---|
| Purpose and character | Compatibility and a separately supplied original support the position; recreating the same entertainment experience with identical art and potential rewards complicates the claim. |
| Nature | Functional mechanics favour independent implementation; original graphics, audio and creative models are different. |
| Amount | A narrow, necessary import is more defensible than a broad resource-tree copy. Memory-only processing does not reduce the amount reproduced. |
| Market | Authorized separate acquisition and no bundled copies can reduce substitution of original downloads, but a modern replacement can affect a possible licensed port or asset market. |

The stronger position for the local workflow is an identified applicable permission or legal limitation, a lawful source copy, minimized necessary conversion, and no unauthorized publication of the resulting protected assets. This document does not conclude that the use is fair use or that the historical private-use clause settles the issue.

**Adverse analogies:** [Micro Star v FormGen, 154 F.3d 1107 (9th Cir. 1998)](https://law.justia.com/cases/federal/appellate-courts/F3/154/1107/625110/) demonstrates that referencing separately held game artwork can still support a derivative-work claim in some circumstances. IC2MA's proposed distinction is its independent systems implementation rather than fixed new levels embodying a protected story. [Tetris Holding v Xio, 863 F. Supp. 2d 394 (D.N.J. 2012)](https://tortwell.com/cases/863-f-supp-2d-394) shows that independent code and identical rules do not excuse copying expressive visual choices. These cases are fact-specific and do not determine IC2MA's outcome; they are reasons to audit visual expression and shipped mappings as well as code.

User/publisher separation is relevant to direct distribution, not a complete defence against inducement or secondary liability. A user responsibility disclaimer does not confer rights. The inspected reader uses ordinary ZIP access; it does not establish that all rights or contractual restrictions are satisfied. If technical protection measures are involved, assess [InfoSoc Art. 6](https://eur-lex.europa.eu/eli/dir/2001/29/oj/eng) and [17 U.S.C. § 1201](https://www.law.cornell.edu/uscode/text/17/1201) separately; do not introduce authorization or encryption bypass.

### 3.4 Data, branding, media and revenue

- **Data:** functional identifiers, facts and data formats must be distinguished from expressive translations, model arrangements, or original selection/combination. [Directive 96/9/EC, Arts. 1, 3, 7–9](https://eur-lex.europa.eu/eli/dir/1996/9/oj/eng), [Football Dataco, C-604/10](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62010CA0604), and [BHB v William Hill, C-203/02](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62002CJ0203) provide separate conditions for protection of arrangement and qualifying database investment. Do not assume the reference data qualifies or does not qualify. Audit the bundled catalogue, mappings, recipes and loot independently.
- **Name:** IC2 identifies the compatibility target. [Regulation (EU) 2017/1001, Art. 14(1)(c), (2)](https://eur-lex.europa.eu/eli/reg/2017/1001/2025-12-01/eng) addresses honest referential use of EU marks; [15 U.S.C. § 1125(a)](https://www.law.cornell.edu/uscode/text/15/1125) addresses misleading origin and affiliation. No trademark clearance or registration status is asserted. Preserve distinct branding, avoid official logos and claims of endorsement. The current version number needs a non-misleading presentation (§ 6).
- **Media/modpacks:** local resource use does not automatically authorize public screenshots, raw icons, converted packs or inclusion of the original JAR in a distributed modpack. Review media and archive distribution separately.
- **Licence and revenue:** MPL-2.0 applies to eligible IC2MA files; original and third-party material retain their terms. Noncommercial distribution does not establish non-infringement. Keep project rewards disabled until the relevant legal and platform conditions are resolved.

## 4. Source and asset provenance

### 4.1 Snapshot and historical source review

The source snapshot inspected for this consolidation is `IC2-Modern-Adapter-main (6).zip`, SHA-256 `bca40c38be979aa02848939472fdd40e1ca6c5cff3787824b181bf480b51486b`. It contains 654 production Java files, 62 Java test files, four Gradle wrapper JARs, no loose `.class` files and no original IC2 JAR by file inventory. This is not a complete similarity or final artifact audit.

**Historical finding (preserved from the previous PROVENANCE.md):** a token-level comparison of 649 production Java files in an earlier assembled development snapshot against a supplied reference source archive (excluding comments and whitespace, retaining identifiers/literals) found one substantial contiguous implementation match: `energy/util/OriginalEnergyFormat.java`, corresponding to `ic2.core.util.Util.toSiString`. The old formatter was replaced in full by a decimal-arithmetic implementation based on the display contract, using standard Java APIs. The historical class name and output conventions remain for compatibility. The other three matches at the selected 35-token threshold consisted of import declarations. This was a targeted exact-token scan, not proof of independent authorship, a semantic clone audit or a clean-room process. The comparison has not been rerun on this snapshot; the current formatter uses `BigDecimal` and standard arithmetic.

`content/item/tool/PaintBlockSupport.java` retains BuildCraft attribution, copyright notice, commit reference and MPL-2.0 identification. The repository `LICENSE` is MPL-2.0. The licence file in the earlier supplied reference source archive identified Forge/MCP and other libraries; it did not itself establish rights to all IC2 code or assets. The previous Fabric build included BRRP. Stage 5 removes that dependency and uses native read-only pack views instead; inspect the actual final JARs to confirm its absence. Remaining embedded dependencies and notice/source obligations must be audited by actual version. Source availability and different namespaces are not evidence of full independent authorship.

**Subsequent architecture work (Stage 6A, prepared against archive (6) plus the documentation cleanup and power-session update):** the machine processing layer now separates the EU buffer (`MachineEnergyBuffer`), operation clock (`ProcessingClock`) and repeat budget (`ProcessingBatch`). The solid-fuel generator uses `CombustionState`; the semifluid generator uses `LiquidFuelLedger`. The reactor uses `ReactorLattice` for component-local state and heat transfer, and `ReactorPulseBudget` for nonpersistent energy offers. These are AI-assisted refactorings of the existing IC2MA source, not a clean-room reimplementation or a new comparison with proprietary source. The tests below check preservation of IC2MA behavior and do not establish non-infringement. Original compatibility references, historical findings and third-party notices remain recorded. Human review, a current source-origin audit and the four target builds remain necessary.

**Follow-up (Stage 6A.5–6A.7):** equipment integration delegates protection allocation to `ProtectionAllocator`, transient control state to `WearableControlSession`, motion arithmetic to `QuantumMotionProfile`, and leg/boot actions to `QuantumLocomotion`. Tool block classification and saber energy actions are separated into `ToolBlockProfile` and `SaberEnergyAction`. Machine upgrades separate modifier aggregation (`UpgradeModifiers`) and per-face item transfer execution/accounting (`UpgradeItemTransfer`, `ItemTransferBudget`). Fluid propagation separates read-only route selection (`FlowRouting`), amount rules (`FlowLevels`), and thermal transitions (`FluidThermalTransitions`) from world mutation. These are AI-assisted changes to existing IC2MA source. Existing gameplay IDs, item data keys, balance inputs and compatibility/provenance notes are retained; they are not evidence of copyright clearance. Equipment effects outside these paths, loader integration, fluid cell/storage behavior and the remaining generator policies were not comprehensively refactored.

**Follow-up (Stage 6A.8–6A.9):** `PlayerInventoryLayout` defines the ordered player-slot geometry, `TransferRoutes` distinguishes first-eligible from first-successful destinations, and `MenuTransfer` owns the shift-click completion sequence. Twenty-four menu source files use the common layout; twenty-three transfer methods use the lifecycle while retaining the menu-specific checks, target order, special slots, and callbacks. The generator now explicitly rejects out-of-range shift-click indices. Ghost/filter slots, the bound containment box, reactor chamber accessibility, and alias-slot restrictions retain their existing handling. `GuiAtlasGeometry` defines reusable atlas regions, panel layout, progress styles and gauge clipping; `CommonGuiAtlas` translates these commands to Minecraft drawing calls. Twenty-three screen source files reuse this architecture across the two Minecraft families. These are AI-assisted refactorings of IC2MA's own preceding source, not a clean-room authorship claim. Atlas coordinates deliberately remain compatible with the original user-provided resource archive; no new original material, texture or binary is included. This does not resolve any pending legal question about use of the original GUI assets.

**Follow-up (Stage 6A.10):** `WaterMillFuelState` separates the water generator's conversion time, output rate and passive accumulator from inventory/world access. `MillActivityWindow` owns the staggered activity reporting state. `WindProfile` separates the wind evolution and height-dependent calculation from the per-level cache. The existing NBT keys, slot handling, formulas, random draws and weather query order are retained. The changes are based on the preceding IC2MA source; they do not cure any unexamined third-party derivation.

**Historical declaration and bundled-file audit (6A.10, before Stage 5 and the subsequent data cleanup).** Reproduce locally with JDK 21 and Python:

```text
python scripts/provenance/test_source_provenance.py
python scripts/check-source-provenance.py --reference /path/to/industrialcraft-2-2.8.222-ex112.jar
```

The second command accepts the exact supported reference SHA-256. It parses IC2MA declarations using the JDK compiler's syntax trees without type resolution, reads the original class-file declaration metadata without loading its classes, and checks file-byte hashes. The local optional `--report` JSON must be written outside the checkout or under an ignored compliance output directory; it contains review candidates, not a copyright verdict.

| Current audit scope | Result |
|---|---|
| Java production / test files | 684 / 77; syntax parsing completed. Named production declarations: 791 across source families. |
| Reference class metadata | 1,791 classes under `ic2/`, including 1,162 top-level classes. |
| Exact top-level simple-name intersections | 0. Naming is not an authorship test. |
| Direct `ic2.*` imports and explicit `ic2.api` / `ic2.core` qualified reference candidates | 0 detected by the syntax check; reflective names and resolved types require separate review. |
| Source resources, checked-in archives | 255 resources (including test resources and nine PNGs); four wrapper JARs inspected. No loose classes, original-namespace classes inside those archives or nested archives detected. |
| Exact reference entry or complete original archive byte matches | 0 among the inspected resources and archive contents. Transformed/derived content, generated resources and final release JARs are outside this result. |
| Audit input fingerprint | `ccffedaedf3f642a5116d1f1251853cb47a9b14ae5bd4fbd2f66c022c99dc1d4` (sorted input paths and file hashes; not a Git commit or release artifact hash). |

The declaration heuristic identified **60 review pairs** sharing at least three method-name/arity or field-name features, each appearing in at most eight reference classes. Forty pairs concern JEI category callbacks; five involve the electric-item manager's compatibility vocabulary and signatures; fifteen concern other declarations, including energy storage, furnace processing, laser state, fluid handlers, cable properties and utility/kinetic equipment. These are review groups, not adjudicated findings of copying or clearance. The source-side context gives plausible functional/API explanations for many shared declarations; comparison of implementation expression and development history remains necessary. The project retains meaningful API names and provenance notes instead of manipulating the metric. Some armor rules, world-generation settings and the electric-machine/processing split carry forward work from the maintainer's earlier unpublished prototype; their substantive provenance remains subject to the same review as the rest of the implementation. The earlier substantial formatter match remains disclosed. No original method body or decompiled source was compared by this new checker.

Next evidence needed: current commit-level source and history audit, lawful reference-source/token/body/semantic review where applicable, manual disposition of substantive matches, and per-file origin/licence evidence. Preserve third-party attribution; do not publish proprietary reference source or treat this declaration scan as legal clearance.

**Follow-up candidate review (13 December 2026).** The current declaration scan parsed 691 production and 81 test Java files (801 production declarations) against 1,791 reference classes. It again identified 60 pairs, no exact top-level simple-name intersections, no direct original imports and no original qualified-reference candidates. The 231 resources and four checked-in wrapper archives have no exact original entry matches. Audited source/resource input fingerprint: `580e4709cf72fa6e5e42817ab228de92f9dd5dd6aa74c5b6e2f5dea056a57e24`. A targeted review of source-side implementations and original class bytecode metadata/instructions (read using `javap`, never executed) examined the non-JEI compatibility groups. The following are observations rather than findings of independent authorship:

| Group | Observed distinction and unresolved question |
|---|---|
| 40 JEI callback pairs | Shared integration vocabulary reflects the external JEI API. Confirm actual resolved JEI version and licence; callback bodies are not cleared by the names. |
| 5 electric-item manager pairs | The modern code uses integer EU budgets and its own `EuChargeMath` transfer policy; the original manager uses doubles and the legacy IC2 API. Functional charge/discharge and use sequencing still needs origin evidence. |
| Storage and energy contracts | Modern storage uses local energy state and numerical redstone mode access; original code uses legacy energy components and translated mode descriptions. Threshold formulas and API compatibility are retained; source origin remains to be verified. |
| Furnace and induction processing | Modern indexed inventory and `FurnaceInventoryUtil` differ from the original slot-processing hierarchy. Thermal and timing behaviour is intentionally compatible. |
| Canner and fluid integration | Modern recipe records/runtime registries and loader fluid adapters differ from original recipe-input interfaces and legacy cell handlers. The remaining conversion rules and special effects still require provenance. |
| Laser, cable, teleporter, steam, fluid and model declarations | Shared names/fields can describe persistent state, rendering inputs, balance and public compatibility. Neither the declaration score nor an architectural distinction clears the bodies or data. |

No artificial renaming was performed in this review. A complete method-body and actual development-history audit has not been achieved; the available checkout is a reconstruction from supplied archives and patches, not the maintainer's full history. Preserve the earlier formatter finding and BuildCraft attribution. Actual substantive derivation, if found, requires a valid licence or independently expressed replacement rather than concealment.

### 4.2 Bundled assets

All nine PNGs are located in `source-shared/src/main/resources/assets/ic2ma/`. The maintainer (ShipovskijKorp) declares authorship of eight bundled textures, created during earlier unpublished development and reused as IC2MA project assets. The ninth texture, the radiation icon, is declared AI-generated (13 December 2026). These are declarations of origin, not independently verified authorship or clearance of any underlying materials. The dimensions and SHA-256 values were checked against this snapshot. A comparison against all 2,079 `.png` entries in the supplied reference JAR found **zero exact file-byte matches**. This does not exclude visual derivation, changes in encoding or use of underlying third-party materials.

| Relative resource | Dimensions | SHA-256 | Declared origin |
|---|---|---|---|
| `textures/block/deepslate_lead_ore.png` | 16 x 16 | `3c9839e626db2513cdebe843337de957be55c247bb2c47b305457e800b959659` | Maintainer-authored project asset |
| `textures/block/deepslate_silver_ore.png` | 16 x 16 | `1eee103ff62416583f1cbe62108398f2f2512ac45a0fedfa8fa7c9ffd515df7a` | Maintainer-authored project asset |
| `textures/block/deepslate_tin_ore.png` | 16 x 16 | `4441ffdd16db000922ff59eea35440daf09c2987e99836c749927201abca5b6f` | Maintainer-authored project asset |
| `textures/block/deepslate_uranium_ore.png` | 16 x 16 | `6f4ce36d2c40dcb393d7c08de6cca87241223ac72a3fd116fc76cd68a427e5e1` | Maintainer-authored project asset |
| `textures/block/silver_ore.png` | 16 x 16 | `13f3037d2ec8234bf810b0b94870edd814afdeb7bfa31b4718d1c1a369cf4cb6` | Maintainer-authored project asset |
| `textures/gui/button.png` | 20 x 20 | `c7ca9e7a589a95eaa48aeef61d62776306df56d4f54c7b78c960484001e117cb` | Maintainer-authored project asset |
| `textures/gui/button_enabled.png` | 20 x 20 | `01038be425996e4a87d2afc1d9a618c9ac287a659fde14ce3e4abab1cbac4ff6` | Maintainer-authored project asset |
| `textures/mob_effect/radiation.png` | 18 x 18 | `b6bec5609dbbfece9c1f6a9718233ce1b21580b2e7d1af645fd928de0f2ff6c7` | AI-generated |
| `textures/particle/chargepad.png` | 8 x 8 | `9c936619dd1a1692163c86ea2f11227dea8504a97a4a5e273ebdd3f7b1425425` | Maintainer-authored project asset |

The eight maintainer-authored files are retained as IC2MA assets. Preserve their creation records and confirm rights in any underlying materials; reuse of the maintainer's own work does not by itself require a separate third-party licence. Record the AI asset's generation provenance and applicable terms. The radiation icon is an in-game asset, not a project-page icon; disclose it where required. No claim is made that all nine files are human-authored.

### 4.3 Bundled data and AI audit

**Current resource review and remediation.** Twenty-four previously bundled chest loot JSON files (twelve logical tables in two Minecraft layouts) contained converted reference data. They have been removed from the shipped source resources, not merely renamed. `LegacyChestLootCompiler` converts the twelve required original tables from the verified local archive in memory using a bounded strict JSON schema. The modern item IDs, table IDs, ordered entries, weights, functions and counts are preserved; the existing vanilla loot-injection integration is retained. The source stores fingerprints of the previous converted tables, not copies of their contents. The runtime use of these protected or potentially protected data still requires the separate legal analysis in § 3.

Eight English localization values duplicated from the original runtime input have been removed from the static locale; the existing runtime localization compiler supplies these keys. Ten remaining exact localized values are short compatibility/interface labels (six English and four Russian), not proof of independently authored texts. Actual translation fallback and resource-pack precedence require game testing. The 410 stack-variant catalogue and technical tables `OriginalContentManifest`, `OriginalCreativeTabLayout`, `OriginalItemModels`, `OriginalTranslationKeys`, `OriginalVisualColors` and `OriginalChestLoot` remain explicitly reference-derived where applicable. Their technical purpose and potential protected selection or arrangement must be considered separately; similarity tests are not a licence determination.

Run `python scripts/check-data-provenance.py --reference /path/to/original.jar --report build/compliance/data.json` locally. The current inventory classifies all 231 resource files (including test resources); SHA-256, canonical JSON and decoded-pixel comparisons identify **zero exact candidates** among the retained source resources. All 2,079 reference PNGs decoded successfully. The nine image origins are registered in `scripts/provenance/asset-origins.json`; source-history evidence and any underlying artwork rights remain open. The reference-derived catalogue contains 410 stack variants, 33 blocks, 169 items, 32 block items, 18 fluids, one mob effect, ten entities and 113 block entities. No claim is made that the catalogue is legally unprotected or authored independently of the reference. The audit does not detect every partial copy, derivative image, translated text, expressive arrangement or semantic similarity.

**AI audit.** Substantial generative AI assistance includes implementation, refactoring, automated tests, technical/legal research, documentation and public text. The radiation icon is generated. The maintainer declares authorship of the eight other images from earlier unpublished development; independent creation records have not been reviewed. Accurately disclose code, text and generated assets as applicable. Real human creative contribution and Modrinth public eligibility remain unverified; no percentage or clean-room claim is made. Do not treat visual compression, edits to wording or testing as a way to make an AI-derived project/page graphic eligible. Verify there is no AI functionality in the actual game release. See § 6 for the separate platform restriction.

## 5. Technical evidence

### 5.1 Verified original archive boundary

The supplied local reference `industrialcraft-2-2.8.222-ex112(2).jar` was measured and used to reproduce the archive tests. Independently confirm the digest from a freshly obtained official copy before release. SHA-256 identifies the bytes, not permission or a digital signature.

| Reference field | Value |
|---|---|
| Exact version | 2.8.222-ex112 |
| Exact size | 8,698,102 bytes |
| SHA-256 | `f96b1886b6d060b308fb811029d5c5cc76deb17b835aa368dcb6071f2de290d4` |
| ZIP entries / total expanded bytes | 5,469 / 13,296,497 |
| Full reference resource inventory (audit only) | 2,772 / 3,243,760 bytes |
| Client input snapshot | 2,650 / 3,086,029 bytes |
| Server recipe and loot input snapshot | 23 / 93,975 bytes |

All four loader adapters use `RuntimePackCache` with separate `IC2RuntimeResourceCompiler.compileClient(...)` and `RuntimeRecipeImport.compile(...)` factories. The production locator requires an explicit `RuntimePackDomain`. The reader verifies the exact size and hash of a bounded read-only snapshot before ZIP parsing, and decodes those same bytes. It accepts a renamed byte-identical JAR/ZIP, rejects repacked or altered archives, and exposes only validated resource arrays. Non-resource entries, including class entries, are drained through a scratch buffer for integrity checks, not retained as assets, interpreted or executed. No class-loader, process execution or downloading is part of the inspected input path.

```text
Loader game directory -> OriginalIc2Locator -> OriginalIc2Archive
 -> verify exact SHA-256 / same-byte snapshot
 -> ArchiveResourceReader / ArchiveResourceValidation
 -> RuntimeResourceManifest -> CLIENT or SERVER_DATA snapshot
 -> client resource compiler OR server recipe compiler
 -> immutable CompiledIc2ResourcePack (one domain only)
 -> loader-native read-only PackResources view
```

Discovery is nonrecursive and limited to immediate regular files under the trusted instance's `ic2-original/`. The locator creates the directory if absent, checks real paths and rejects symlinks/redirected directories, then opens with `READ` and `NOFOLLOW_LINKS`. At most 256 immediate directory entries and 16 archive candidates are considered. No archive entry is extracted to a filesystem pathname. Returned asset arrays are copies. These are importer controls, not an OS sandbox, hard-link/mount defence or general guarantee against privileged concurrent filesystem changes. Real Windows/junction and launcher sandbox behaviour remains to be tested.

| Limit | Reference | Enforced maximum |
|---|---:|---:|
| ZIP entries | 5,469 | 8,192 |
| Expanded data / full audit inventory | 12.68 / 3.09 MiB | 24 / 8 MiB retained per read |
| Largest general entry | 633,281 B | 1 MiB |
| Largest text / PNG file | 98,006 / 37,784 B | 256 KiB each |
| Path length | 110 characters | 256 characters |
| Largest PNG dimension / pixels | 1,024 / 65,536 | 2,048 / 262,144 |
| JSON nesting | 8 container levels observed | Depth 32; 32,768 value/key tokens |

Actual decompressed stream and cumulative budgets are checked; CRC, length, duplicate names, case collisions, unsafe path components and invalid paths are rejected. The full-tree size/type policy recognizes these legacy categories: textures and PNG metadata; models, blockstates, loot tables and language JSON; `sounds.json`; `lang_ic2/` properties; `config/` INI; `guidef/` XML as opaque data; and OGG under `sounds/`. Selected inputs are validated for UTF-8/JSON syntax and complexity and PNG structure/dimensions; unselected ZIP entries are still drained and checked for path, CRC and expansion limits. The legacy `textures/blocks/storage_box.png` has an ancillary iCCP chunk CRC anomaly: the original bytes are preserved, and full PNG decoder validity is not claimed. No OGG files are present under the supplied `assets/ic2/` root. The production consumer policy is narrower than the full audit inventory. There is no total JVM heap guarantee for Minecraft or generated packs.

**Stage 5 domain and publication controls.** `RuntimeResourceManifest` is an explicit input/output policy. The client accepts compatible model and texture families, legacy blockstates used by conversion, language properties and supported audio paths/aliases. It does not expose raw INI, GUI XML or legacy loot tables. Compatible texture/model families are conservatively retained because renderers can construct resource IDs dynamically; an exhaustive proof of per-file necessity is still open. The server now imports eleven recipe INI inputs and twelve chest loot JSON inputs. It publishes the target's recipe and loot directories (`recipes/` and `loot_tables/` for 1.20.1; `recipe/` and `loot_table/` for 1.21.1), not the raw definitions or the client pack. The full ZIP must still be read and bounded for authenticity/integrity; this is a restriction on retention, interpretation and publication, not a claim that other bytes are never read.

| Domain | Input/output handling | Evidence and limitations |
|---|---|---|
| Client | Local read, conversion, immutable resource snapshot; native `PackResources` serves only client resource requests. | Shared compiler comparison below; full game rendering and user-pack override precedence untested. |
| Server | Eleven local INI files and twelve local chest-table JSON files parsed without invoking the client compiler. Target-format workstation recipes, generated chest tables and internal machine recipe records. | Preparation stages diagnostics, then publishes recipe tables after successful preparation. This is not a transaction spanning Minecraft's entire resource reload. |
| Cache and PNG conversion | One successfully compiled snapshot per domain; defensive copies for construction and every opened stream. Explicit RAM-backed PNG streams. | No dump/export API in the new pack classes; BRRP removed from Fabric's build. Cache survives pack rediscovery until process restart. No global ImageIO cache setting is changed. |

Fabric now registers required native in-memory packs through `RuntimePackSourceMixin` rather than BRRP; Forge and NeoForge retain their native registration paths. Both resource views and namespaces are gated by pack type. Fabric uses native TOP default insertion instead of BRRP's former BEFORE_USER hook; enabled state, ordering on fresh and existing installations, user override behavior and both repository lifecycles must be checked in real Minecraft. The pack ID is preserved. These changes remove specific project-controlled export/cache paths, not all possible persistence or transmission by Minecraft, other mods, the JVM or users. Existing operator recipe diagnostics and normal recipe synchronization are not a raw-asset export API. The controls do not establish authorization to reproduce the original resources.

### 5.2 Reproducible checks and results

Run from the repository root using Python 3 and JDK 17+ (or `JAVA_HOME`):

```sh
python scripts/check-archive-security.py
python scripts/check-archive-security.py --reference /path/to/industrialcraft-2-2.8.222-ex112.jar
```

The script compiles the archive boundary and tests with `javac --release 17`, runs with a 64 MiB JVM heap and cleans its temporary files. No Gradle, external libraries, original bytecode execution or network access are required. The optional reference test compares the full audit inventory with the old ZIP reader and the production client scope with that inventory. The same checks are available to Gradle via shared JUnit tests, with `IC2MA_REFERENCE_JAR` supplying the optional local reference.

**Reproduced against the current source snapshot and supplied reference:** all 11 groups passed on Linux: exact size/hash; data-only boundary; unsafe paths/duplicates; per-entry and cumulative expansion/retention bounds; entry count; resource syntax/dimensions; CRC/required entries; discovery/candidate limits; directory/file symlinks; reference parity, immutable snapshot and candidate selection. All 2,772 resources in the full audit inventory (3,243,760 bytes) matched the old reader byte-for-byte. The reference test includes renamed identical files, same-length mutation rejection, exclusion of `mods/` and nested candidates, and replacement after open. This is input-reader parity, not full compiled-pack parity or gameplay verification. The previous full Gradle attempt failed to retrieve its distribution; full builds, Minecraft startup and sandbox tests are not established.

**Stage 5 runtime isolation checks:**

```sh
python scripts/check-runtime-isolation.py --reference /path/to/industrialcraft-2-2.8.222-ex112.jar
python scripts/compare-runtime-resources.py --baseline <pre-stage-5-commit> --reference /path/to/industrialcraft-2-2.8.222-ex112.jar --gson /path/to/local-gson.jar
```

The isolation checks passed 7/7 groups with the supplied reference: disjoint input scopes, forbidden output rejection, defensive copies, concurrent cache reuse and retry after failure, staged recipe diagnostics, PNG round-trip without file creation in the watched ImageIO cache directory, and exact reference scope bytes. The differential harness compiles the actual shared before/after compilers using a local Gson library and fail-fast Minecraft type stubs. It uses synthetic vanilla bucket sprites for the Fabric conversion profile and hashes generated bytes in memory; no original code is executed or extracted, and no protected resource output is included in this repository. Historical Stage 5 results on the supplied reference (before the chest-table migration):

| Output profile | Before | After | Changed retained outputs |
|---|---:|---:|---:|
| Forge client | 3,888 | 3,806 | 0 |
| NeoForge client | 3,888 | 3,806 | 0 |
| Fabric client (synthetic vanilla bucket inputs) | 3,906 | 3,824 | 0 |
| Workstation recipes, both target formats counted together | 920 | 920 (460 per target) | 0 |
| Machine recipe records | 217 | 217 | 0 |

Each client profile removes exactly 82 non-client entries: 17 INI configs, 53 legacy GUI XML files and 12 legacy loot-table JSON files. All 12,573 common client/recipe/record hashes match; no new output entries were added. The historical comparison proves shared compiler output parity for the retained entries at that revision, not loader registration, actual vanilla texture access, resource/data pack precedence or in-world behavior. Keep the pre-Stage-5 revision for reproduction. Full Gradle builds, real pack reloads, clean and existing client/server installations, sandbox and disk/network tracing remain required.

**Subsequent data conversion and local verification:** `python scripts/check-data-conversion.py --reference /path/to/original.jar` passed bounded-schema rejection checks and all 24 pre-conversion normalized JSON fingerprints. The server input inventory is now 23 files / 93,975 bytes; the client remains 2,650 inputs / 3,086,029 bytes. The 11 archive and seven isolation check groups were rerun successfully. The historical full compiler/Gson comparison was not rerun here; the current chest converter was compiled and compared independently. In-game loot injection, resource reload and language fallback remain untested.

**Subsequent shared architecture checks:** `python scripts/check-power-session.py` passed 31 existing contracts. `python scripts/check-processing-architecture.py` compiles the new dependency-free state components with `javac --release 17` and runs the existing reactor contracts and new JUnit-compatible checks. Results: 5,000 machine-buffer operations, 5,000 clock operations, 1,000 repeat-budget scenarios plus limit and exception tests; 8,000 solid-fuel generator operations; 5,000 liquid-fuel cycles; 5,000 reactor offer ticks with six draw attempts each; 72 reactor regression checks; 70 endurance checks over 200,079 simulated cycles. A seeded snapshot of 2,000 reactor layouts (16,000 cycles) matched the pre-refactor IC2MA implementation exactly (SHA-256 of recorded simulation results and component states: `27aaa711a0f934dc0a45ca3c01935088cc63559fd7af64df3196c94b76743c16`). No original IC2 code was compiled or executed by these tests. The NBT key access sequences in all ten changed persistence adapters were unchanged (86 accesses); game integration, save loading and real multiplayer still require full tests. The archive checks were rerun with the supplied reference: 11/11 groups and 2,772-resource input parity passed.

**Equipment, transfer and fluid policy checks:** `python scripts/check-equipment-transfer-architecture.py` compiles the dependency-free shared policy components with `javac --release 17`; the same checks are exposed as JUnit tests. Compared to the preceding IC2MA behavior: 12,000 armor allocation scenarios plus a redistribution edge case (including ordered payment calls); 10,000 motion calculations with bit-identical float/double results; 20,000 input/cooldown events; 10,000 upgrade scans and 160,000 transfer-budget steps; 5,000 fluid layouts (255,345 ordered traversal reads) and 162 amount-transition cases. A separate local comparison of the actual item-transfer adapter against the prior IC2MA loop using stubbed inventories passed 10,000 scenarios (identical inventory state and operation trace). The stub comparison is a local supplemental check, not a Minecraft integration test. The existing power, processing/reactor and archive checks also passed again. Java parser: 750 files, zero syntax errors; parsing is not complete type checking against Minecraft. No exact simple-name intersection was found between the current Java filenames and top-level class names under `ic2/` in the supplied reference JAR; that naming result is not a substantive source-similarity audit. Full target builds, loader-specific integration, in-world fluid behavior, combat callbacks, GUI, save and multiplayer tests are still required.

**Inventory and GUI compatibility checks:** `python scripts/check-inventory-ui-architecture.py` compiled shared policies with `javac --release 17` and passed 2,000 inventory grids (72,000 slot registrations, with matching frame positions), 20,000 priority/fallback transfers, 10,000 player-section routes, 3,000 panel dimensions and 100,000 ordered gauge/progress draw traces. The separate `scripts/compare-menu-transfers.py --baseline <revision>` extracts the actual old/new IC2MA shift-click methods and runs them against synthetic slots. Results for the pre-6A.8/6A.9 IC2MA baseline: 45,806 identical results, inventory states and callback traces across 23 menu source files; 194 additional invalid generator indices were rejected by the new guard (the old method could index out of bounds). `scripts/compare-gui-draws.py --baseline <revision>` compared 10,000 complete `renderBg` traces for the standard machine, generator and three furnace screens across both source families. These are method-level stub comparisons, not Minecraft's actual inventory implementation or a visual/GPU test. The previous power, processing, reactor, equipment, upgrade, fluid and archive checks passed again. Java parser: 757 files, zero syntax errors. No exact simple-name intersection between the current Java filenames and the supplied reference's top-level `ic2/` classes was found. Type checking against all Minecraft targets, UI integration, saved-world compatibility, multiplayer and substantive provenance review remain open.

**Environmental generation and final 6A regression pass:** `python scripts/check-processing-architecture.py` now also compares 200,000 water-generation state transitions, 100,000 activity reporting ticks, 10,000 wind evolution steps (including the random stream) and 20,000 wind output cases (bit-level output and ordered weather queries) with the preceding IC2MA rules. All passed. The power, processing/reactor, equipment/transfer, inventory/GUI and reference archive checks were rerun successfully; the 45,806 comparable menu operations and 10,000 full screen traces matched again. The new declaration-audit tool passed four synthetic tests, including recognition of original-namespace metadata and exact asset/archive matches. The full Minecraft build and runtime tests remain open.

**Comment and credential review:** 734 Java files (1,048 comment blocks) were scanned; source/build/document text was checked with `python scripts/check-source-credentials.py` (1,020 text files; no matches for the selected credential patterns). This is a heuristic snapshot review, not a security guarantee, Git history scan or a review of every possible secret format. Stale registry-namespace comments were corrected, descriptions of the processing architecture updated, and the resource compiler's no-disk/no-class-loading statement scoped to the compiler itself. Accurate reference notes, the BuildCraft notice and the historical formatter provenance were not removed. A follow-up scan after the equipment/transfer changes examined 1,037 text files and found no selected credential-pattern candidates. A further current-source scan after the inventory and UI changes examined 1,047 text files and found no selected credential-pattern candidates. The latest cumulative snapshot scan examined 1,054 text files and found no selected credential-pattern candidates. The compatibility atlas comments were consolidated with the shared geometry; original-resource references and third-party attribution remain recorded. Comments and naming are not evidence of independent authorship by themselves.

### 5.3 Code evidence and remaining boundaries

Shared Java paths below are relative to `source-shared/src/main/java/com/shipovskijkorp/ic2modernadapter/`; the loader paths are repository-relative. Use the actual release commit when citing these files.

| Claim / issue | Source and what remains |
|---|---|
| Verified local file; same-byte read | `resource/OriginalIc2Locator.java`, `OriginalIc2Archive.java` — implemented and regression-tested; official independent digest and OS tests pending. |
| Bounded, data-only retention and validation | `resource/ArchiveResourceReader.java`, `ArchiveResourceValidation.java` — implemented; no original-class loading on this path. |
| Actual local copying and transformation | `resource/IC2RuntimeResourceCompiler.java`, `RuntimeResourceManifest.java`, `CompiledIc2ResourcePack.java`, `MemoryPngCodec.java` — scoped input and output, immutable snapshots and RAM PNG conversion tested; audit per-file necessity and actual runtime effects. |
| Recipe data | `resource/RuntimeRecipeImport.java`, `recipe/LegacyRecipeCompiler.java`, `machine/LegacyMachineRecipeCompiler.java` — separate preparation and target-specific publication tested; audit data rights and actual game reload/registry consistency. |
| Four loader adapters and runtime output | `source-family-platforms/old/{forge,fabric}/.../resource/IC2RuntimeResources.java`, `source-family-platforms/1.21.X/{neoforge,fabric}/.../resource/IC2RuntimeResources.java` — native side-gated pack views implemented; BRRP removed from Fabric source/build. Verify final JARs, class origin, priority/reload, disk/network effects and dedicated-server handling. |
| Tests | `scripts/check-archive-security.py`, `scripts/check-runtime-isolation.py`, `scripts/compare-runtime-resources.py` and shared JUnit tests — input and shared compiler checks; full game integration pending. |
| Bundled code/data and dependencies | § 4; `.gitignore`, `build-logic/common-target.gradle`, `build-logic/fabric-target.gradle`, `LICENSE` — ignored local originals are not a packaging guarantee; inspect nested JARs and licenses. |
| Final uploaded binaries | NOT YET VERIFIED. Build and recursively inspect each of the four production artifacts, hash them and review substantive similarities. |

### 5.4 Release-artifact and dependency controls

`NOTICE` preserves the known BuildCraft-derived fragment attribution, reference/AI notices and source availability. It and `LICENSE` are included by the shared JAR task. The source declares Minecraft/loader APIs as external prerequisites; JEI is a development/runtime integration dependency, not an approved embedded library; Gson and JUnit are test dependencies. BRRP is no longer declared by the active Fabric builds. The actual component graph must be obtained using each target's `complianceDependencyInventory` Gradle task. `scripts/check-dependencies.py` records configured and, where available, resolved classpath components and per-target CycloneDX component inventories. They are inventories, not a licence verdict; unresolved or unidentified modules and transitive terms require review. The configured dependency inventory is available; actual Gradle resolution and SBOMs are NOT RUN in this environment. Consult upstream [Fabric Loader licence](https://github.com/FabricMC/fabric-loader/blob/master/LICENSE), [Fabric API licence](https://github.com/FabricMC/fabric/blob/1.21.1/LICENSE), [Forge](https://github.com/MinecraftForge/MinecraftForge), [NeoForge](https://github.com/neoforged/NeoForge), [JEI](https://github.com/mezz/JustEnoughItems), [Gson](https://github.com/google/gson), [JUnit](https://github.com/junit-team/junit5) and the resolved version's actual notices before release. Dependency licences do not grant rights to the original IC2 assets.

`python scripts/check-compliance.py --reference /path/to/original.jar --artifact-dir build/libs --require-resolved` runs the source, archive, data, architecture and distribution checks and records PASS/FAIL/NOT RUN in `build/compliance/summary.json`. A CI workflow runs the synthetic/source checks, four real builds, dependency inventory and final JAR inspection without fetching, caching or uploading the proprietary reference, and without publishing any release during ordinary verification. A separate opt-in publication workflow reuses the technical checks, then requires the configured release environment and human review before distribution; see the internal release checklist. The final-artifact checker recursively rejects unapproved embedded archives, unexpected executable namespaces, class-name/path mismatches, reference byte matches when the local reference is supplied, untracked resources, old bundled chest tables and stale BRRP entries. It checks generated loader metadata, Java class version and required notices. Synthetic fixtures passed for all four configured target formats, with negative cases for nested archives, original namespaces, malformed paths, metadata, notices, class identities and unapproved entries. Real remapped/reobfuscated JARs have not been built or checked; legitimate loader-generated entries must be reviewed if the strict check rejects them. This is not a full executable-code origin or malware audit.

The local read-only installation preflight is `python scripts/check-installation.py --instance /path/to/game-instance`. It checks actual archive bytes, placement and local paths, including a renamed correct archive, a misplaced original in `mods/` and invalid or missing files. It does not start the game. The Java diagnostic includes the expected hash and official source link.

## 6. Platform rule matrix

The rule references below are consolidated from the previous research dated 13 December 2026; no fresh live-policy or case-law verification was performed in this documentation cleanup. The earlier review encountered older cached rules. Recheck the live wording and exact applicable terms at release. A valid copyright argument does not compel a platform to host a project.

### 6.1 Modrinth

Sources: [Content Rules](https://modrinth.com/legal/rules), [Terms of Use](https://modrinth.com/legal/terms), [AI guidance](https://support.modrinth.com/en/articles/16551575-disclosure-and-usage-of-ai), [content disclosures](https://support.modrinth.com/en/articles/16567675-content-disclosures), [Copyright Policy](https://modrinth.com/legal/copyright/).

| Rule | Position and release obligation |
|---|---|
| § 1(3)–(5) — IP, other liability, legal compliance | Independent functionality is not per se infringement (§ 2). Address actual code, data, local assets, applicable original terms and other rights (§§ 3–4), not merely uploaded files. Open. |
| § 1(7)–(9) — misleading statements, affiliation | Unofficial adapter, not endorsed or authorized fork. Apply accurate full description and review branding/version; no clean-room or permission claim. Open. |
| § 1(11) — undisclosed remote data upload | Local importer has no download mechanism. Audit whole application, included libraries and actual network/file traces; normal Minecraft network traffic is not ruled out. Open. |
| § 2 / §§ 2.1–2.2 — clear, honest, accessible description | Describe actual features, required external JAR, exact placement, and limitations in English. The maintainer reports applying the short summaries and updated full description; verify the live pages and actual release claims. Open. |
| § 3 — cheats/hacks | Electric tools and jetpacks are intended server-supported gameplay. Verify server authority and absence of unauthorized client advantages. Open. |
| § 4 — rights to uploaded content, reuploads, forks, attribution | If independently authored and rights-cleared, the IC2MA artifact is not prohibited solely by ARR. Prove what is embodied in JAR, media and source; no reliance on a licensed-fork exception. Cite third-party notices. Runtime use separately under § 1. Open. |
| § 5(1)–(5) — metadata, title, summary, links, media | Verify actual builds, licence scope, title, icon and page. Current configured version `2.8.223` can resemble an official successor; clearly distinguish IC2MA's release and reference version or adopt independent numbering. Open. |
| § 5(6) — dependencies | The required original is local data, not a compatible executable mod. Ask how to represent it without auto-installation into `mods/`; do not mislabel it as optional. Open. |
| § 5(7)–(8) — files and version continuity | Verify four correct production JARs, loader/version tags, no original archive or exported pack in additional files. Open. |
| § 5(9), § 6.1 — disclosures | Disclose actual applicable AI use (radiation asset, generated/assisted page text and substantial AI-assisted code), other required disclosures, and verify any AI functionality. Open. |
| § 6.2(1) — page images | Independently human-created icon and permissible real screenshots; no AI-generated/derived page graphics. Rights review separate. Open. |
| § 6.2(2) — primarily AI-derived projects | Public eligibility requires actual human contribution meeting the rule; disclosure does not override the restriction. Audit and obtain clarification if needed. Open. |

### 6.2 CurseForge and Minecraft

Sources: [CurseForge Moderation Policies](https://support.curseforge.com/support/solutions/articles/9000197279-moderation-policies), [Submission Guide](https://support.curseforge.com/support/solutions/articles/9000199552-project-submission-guide-and-tips), [file relations](https://support.curseforge.com/support/solutions/articles/9000197241-creating-and-submitting-a-project), [Minecraft Usage Guidelines](https://www.minecraft.net/en-us/usage-guidelines).

| Policy | Position and release obligation |
|---|---|
| Content Copyright | Independent implementation does not require the original licence merely for matching functionality. Policy also concerns *use* of others' copyrighted content; disclose and justify the mandatory asset import, obtain any necessary permission or change/hold unsupported use. |
| General Guidelines / distinct project | Distinct implementation and branding, not a disguised reupload. Verify source/data/media and no misleading affiliation. |
| Clear and Informative Description / Clear Summary / English | Explain actual gameplay, required manual archive placement, and tested versions. Updated full description reported applied; verify the live page. |
| Third Party Downloads / dependencies | Official original file is already on CurseForge; use its file page, not an unauthorized mirror. Required Dependency may auto-install an incompatible legacy mod; obtain platform instructions for a mandatory external data file and modpacks. |
| Media and AI presentation | Accurate screenshots and required disclosure of misleading AI-modified showcases; no assumption that Modrinth's entire AI policy is a CurseForge rule. |
| Minecraft guidelines | Publish an original mod, not modified Minecraft. Required archive provides actual resource data, not a purchase/account entitlement gate. Review the external-content verification restriction and any bundled Minecraft material; hash checks remain integrity/format checks, not ownership verification. |
| Appeal / fair play | Use the actual review/appeal channel, not duplicate uploads, repurposed projects or hiding requirements. |

### 6.3 Specific objections and review response

| Objection | Evidence-based response |
|---|---|
| "It is 1:1, an illegal fork, or only an official member can port it." | Functional similarity and affiliation are different from copying; use § 2 plus the release-specific source/JAR audit. No permission-based fork claim. |
| "Reference code was used; you relicensed it as MPL." | Disclose historical formatter match and replacement (§ 4). Audit current expression and development acts, resolve matches; own licence cannot relicense original expression. |
| "Identical recipes, names, GUI and formulas prove copying." | Separate functional facts and technical identities from protected expression and arrangement (§§ 2–4). Audit shipped data and visuals. |
| "The required JAR is part of your mod; RAM copying is harmless." | Separate upload, input and runtime pack (§ 3). Local copies are real and their legal basis must be established; evidence in § 5. |
| "The licence only permits playing IC2; you create a derivative work or induce infringement." | Address actual IMS terms, local rights, derivative and secondary-liability analysis in § 3; do not rely solely on no bundled file, a disclaimer or private use. |
| "You circumvent protection." | Ordinary verified ZIP input is distinguishable from defeating a technical measure; confirm actual reference and operations, apply relevant law. |
| "IC2 is dead, nobody replied, or an earlier prototype used original assets." | None of these establishes authorization. Preserve accurate history and audit any carried-over protected material and past publications. |
| "Missing dependency or misleading branding/screenshots." | Correct full page, external-file metadata and media/branding; these are separate from legality of gameplay. |
| "AI-generated project or free mod." | Follow separate platform AI eligibility/disclosure; free distribution is not an IP exemption. |
| "The reporter is not the owner, or the law says you must be accepted." | Ordinary platform reports and rights-holder notices differ. Platform rules and discretion remain; request the specific concern, do not claim immunity. |
| "Just upload again under a new name." | Do not bypass review; remedy the defect or appeal through the same project's process. |

For an actual ARR-only objection, explain that the original rights are acknowledged and identify whether the issue is the independently expressed gameplay, particular protected material in the upload, or the separate runtime resource use. Refer to § 2 and attach release-specific evidence for the relevant claim. For a runtime resource objection, address § 3 rather than restating the software-functionality argument. A formal copyright notice is not ordinary moderation: see [17 U.S.C. § 512](https://uscode.house.gov/us/usc/t17/s512/) and the platform's copyright policy. Obtain legal advice before sworn counter-notice statements, which can involve identification, jurisdiction/service consent and disclosure to the claimant. The conditional statutory restoration process is not a universal appeal or guaranteed reinstatement.

## 7. Release decision

The following are distinct prerequisites, not declarations of completed clearance. For the actual release, record the commit, target, artifact SHA-256, reference hash, tool versions, evidence, reviewer/date and PASS/FAIL/NOT RUN for each check.

| Required evidence | Status in this snapshot |
|---|---|
| Exact official reference and governing terms; lawful basis for all necessary uses, including local conversion | Supplied bytes measured; independent official hash/terms, operation-specific legal determination open. |
| Archive input boundary | Implemented; 11 archive test groups passed; real loader/OS/sandbox validation pending. |
| Scoped output, client/server split, project-controlled export/cache | Stage 5 implemented; 7/7 isolation checks and retained compiler parity passed. Per-file necessity, final artifact inspection, real loader ordering/reload, filesystem/network tracing and broader runtime effects remain open. Current 24 chest-table conversion fingerprints also passed. |
| Current source, all asset/data/history provenance | Declaration and targeted candidate review; classified resources, PNG and canonical JSON checks; static chest-table migration verified. Full method-body/history provenance and data rights remain open. |
| Dependencies, SBOM, licences/notices | NOTICE and resolved-inventory task implemented; actual resolution and transitive licence review NOT RUN. |
| Final JARs, nested dependencies, code/resource comparison | Validator implemented and synthetic fixtures passed; actual four production JARs and final reference comparison NOT RUN. |
| Page metadata, AI eligibility/disclosures, naming/media rights, dependency handling | Summaries and updated full description reported applied by the maintainer; live page verification, AI eligibility/disclosure, media and dependency decisions remain open. |
| All four full builds and client/server tests | Maintainer reports that the mod launches and appears to work after the compile fixes (13 December 2026); exact target(s), build logs and test coverage not supplied. Four-target and dedicated-server verification remains open; NOT RUN here. |
| Rights and platform review decision | No express rights grant or platform approval established. |

The local release record template `scripts/provenance/release-approval.template.json` defaults to PENDING for every human decision. `check-release-approval.py` requires the actual clean commit, four final artifact hashes, exact reference comparison and documented decisions; it checks completeness, not legal truth. Do not submit while mandatory decisions remain unresolved.

Technical development can continue. Before public submission, resolve the legal basis, applicable platform requirements and actual release evidence independently. A use outside exclusive rights need not be licensed merely because ARR exists; for acts within rights, establish permission or a valid limitation, otherwise change or hold the use. This document is a reasoned publication position, not a lawyer's opinion or guaranteed approval. Internal implementation and submission tasks are maintained in [docs/RELEASE.md](docs/RELEASE.md).

## 8. Rights contact history

Historical context only, not a licence or principal legal defence. Public forum dates/content come from maintainer-supplied extracts and screenshots; prior review could not independently reopen all linked pages. Private messages are described, not reproduced; keep originals privately. No refusal or grant by an authorized rights holder is established in the supplied record.

| Date | Event and evidence |
|---|---|
| 24 Jan 2026 | [Early development concept](https://forum.industrial-craft.net/thread/16999-ic2-1-12-2/?postID=220589#post220589): stated intent to rebuild mechanics and assets, preserving functional names/formulas as appropriate. Not an authorship audit. |
| 6 Jun 2026 | [IC2Classic issue #1344](https://github.com/TinyModularThings/IC2Classic/issues/1344): request for permission to use selected original IC2 assets in an earlier unpublished prototype. The request described the earlier use of temporary original textures; it is not evidence that these textures are bundled with IC2MA. [Speiger's response](https://github.com/TinyModularThings/IC2Classic/issues/1344#issuecomment-4640412136) said he lacked authority over the request, referred the maintainer to PlayerSF, and offered to forward it; forwarding outcome unknown. A private sfPlayer1 request is reported unanswered. |
| 16 Jun 2026 | modmuss privately suggested the official forum. [Public request](https://forum.industrial-craft.net/thread/17198-permission-for-porting-ic2-exp/?postID=220811#post220811) offered an authorized port, contribution or selected asset use. [Duplicate post](https://forum.industrial-craft.net/thread/17197-permission-for-porting-ic2-exp/?postID=220810#post220810) and [duplicate post](https://forum.industrial-craft.net/thread/17196-permission-for-porting-ic2-exp/?postID=220809#post220809) are one outreach event, not three responses. |
| 20–26 Jun 2026 | Private conversation with imer (IC2 server hoster/tester): on 22 June he reported Alblaka was unavailable and offered to contact others. Read indication 26 June; actual referrals/receipt not established. |
| 23 Aug 2026 | [IC2MA concept](https://forum.industrial-craft.net/thread/17234-ic2-modern-adapter/?postID=220858#post220858): described the separately obtained original and in-memory resource conversion. Historical implementation statement, not legal determination. |
| 7 Sep–11 Oct 2026 | Supplied community discussion reports contact difficulties and interest in modern ports/patch-style approaches. Exact post URLs not supplied. |
| 2020–2026 | [Make IC2 open source](https://forum.industrial-craft.net/thread/16093-make-ic2-open-source/): ongoing discussion and historical licensing quotation, not a current grant. |
| 1 Dec 2026 | Supplied profile screenshot showed last activity of sfPlayer1 on this date; does not establish readership, availability or authority. |
| 13 Dec 2026 | [Public IC2MA-specific follow-up](https://forum.industrial-craft.net/thread/16093-make-ic2-open-source/?postID=220927#post220927) described the new architecture and sought clarification. No response established. Private follow-up sending not confirmed. |

Earlier outreach principally concerned an unpublished prototype or an authorized port, not the current runtime model. The absence of a reply is not consent; the project does not claim that anyone's unavailability extinguishes copyright. Log subsequent permissions and platform replies with actual scope and authority.
