# IC2MA — release checklist and publication handoff

Internal working document for the maintainer, not a second legal dossier. The single reviewer-facing document is [COMPLIANCE.md](../COMPLIANCE.md). Do not send this checklist unless relevant. Updated from source archive (6), 13 December 2026. Preserve actual replies, audit outputs and release evidence; do not mark unchecked items as passed.

## 1. Current status and remaining work

| Stage | Status | Action / acceptance criterion |
|---|---|---|
| 1. Metadata | Central metadata retained; artifact validator implemented | Configured version is 2.8.223. No ID/version change was made. Verify generated manifests and distinguish the unofficial release; choose independent numbering if desired. |
| 2. Project pages | Copy-ready text prepared | Maintainer reports applying the short summaries and full description. Verify live pages, actual feature claims, human-created page icon and rights-supported media. |
| 3. Legal position | Dossier prepared; decisions pending | COMPLIANCE.md records legal basis, counterarguments and history. Determine applicable terms, local use and platform handling; no consent/approval inferred. |
| 4. Secure archive | Implemented; local checks passed | 11/11 groups and 2,772-entry input parity. Official-source verification and in-game/OS/sandbox startup still required. |
| 5. Runtime isolation | Implemented; local checks passed | Native in-memory packs, no BRRP; 7/7 checks. Server scope includes twelve chest tables in addition to eleven INIs. Real loader ordering/reload remains open. |
| 6. Source provenance | Candidate review and tooling implemented; history/body audit open | 60 declaration pairs, targeted comparison of implementation structures and reference class instructions. Retain origin notices; establish actual source history and full substantive provenance before release. |
| 6A. Shared architecture | Main refactoring completed | Retain tested component boundaries; further refactoring only for engineering or substantiated provenance reasons. Full gameplay tests pending. |
| 7. Asset/data provenance | Inventory and remediation implemented; rights open | 231 retained resources, nine PNG origins, no exact byte/canonical JSON/pixel matches. Twenty-four bundled loot files removed in favour of scoped local conversion; 24 fingerprints pass. Review reference-derived catalogue, earlier development provenance and rights. Eight bundled textures are declared maintainer-authored IC2MA assets; one is declared AI-generated. |
| 8. Third-party notices | NOTICE and inventory task implemented | Resolve all four classpaths, inspect per-target SBOM, verify transitive licences and actual final JAR contents. No resolution result is assumed. |
| 9. AI eligibility | Honest disclosures prepared; public eligibility open | Disclose substantial code/text assistance and generated radiation asset. Establish actual human creative contribution; use independently human-created page images. Do not submit publicly to Modrinth if ineligible. |
| 10. Installation | Preflight and diagnostics implemented | Read-only check of placement/bytes; missing/incorrect and misplaced archives covered. Maintainer reports successful startup and apparent operation after compile fixes (13 December 2026); targets and test coverage not specified. Actual four-loader clean startup, multiplayer, sandbox and failure UX remain open. |
| 11. CI and distribution | Implemented; synthetic verification passed | Aggregate checks, four-target CI, dependency inventory, strict final artifact validation, manual release-record completeness check and an opt-in publication workflow. CI and real build artifacts still require execution. |
| 12. Reviewer dossier | Consolidated and updated | COMPLIANCE.md remains the sole reviewer briefing; fill actual release evidence and rights decisions, without creating per-stage Markdown files. |
| 13. Release candidate | Open | Full builds, client/server, gameplay, resource/loot parity, multiplayer, reload, sandbox and final JAR audits. |
| 14. Submission | Open | Submit only supported, rights-cleared files, with true disclosures and required platform handling. |

### Stage 5 verification requirements

Run `python scripts/check-archive-security.py --reference /path/to/original.jar` and `python scripts/check-runtime-isolation.py --reference /path/to/original.jar`. Retain the commit immediately before applying Stage 5 and run:

```text
python scripts/compare-runtime-resources.py --baseline <pre-stage-5-commit> --reference /path/to/original.jar --gson /path/to/local-gson.jar
```

The reference must be the exact supported JAR. The comparison uses the real shared compilers with stubbed game types and synthetic vanilla bucket sprites, not a complete loader build. It verifies 12,573 unchanged output/record hashes, removing only 82 obsolete raw entries from each client profile; target packs each have 460 workstation recipes and the registry has 217 machine recipe records. That historical comparison used eleven INI files. The current server scope retains eleven INIs and twelve chest JSON inputs (93,975 bytes) without client decoding. `python scripts/check-data-conversion.py --reference /path/to/original.jar` verifies the 24 previous compact JSON fingerprints. The full compiler/Gson comparison was not rerun in the latest local audit. See COMPLIANCE.md § 5.

- Build and run all four targets, including dedicated servers without client resources and clean/previously configured clients. Check both pack repositories, missing/invalid reference handling, pack IDs, enabled state, default ordering and custom pack overrides. Fabric now uses a native TOP insertion instead of BRRP BEFORE_USER; verify its precedence explicitly. Compare real rendered resources and runtime recipes, including reload and multiplayer.
- Confirm that no BRRP binary, export API or original archive is shipped. Trace file writes and network behavior in game, including Windows and launcher sandbox environments. Stage 5 does not claim that arbitrary process memory extraction, other mods or JVM/OS persistence is impossible.
- Audit the necessity and legal basis of retained resource families and all generated data (Stage 7); a scope allowlist alone is not rights clearance. Record actual test results and update the existing consolidated documents only.

### Architecture checks (Stage 6A)

Run `python scripts/check-power-session.py`, `python scripts/check-processing-architecture.py`, `python scripts/check-equipment-transfer-architecture.py`, `python scripts/check-inventory-ui-architecture.py` and `python scripts/check-source-credentials.py`. For the actual menu and screen method comparisons, run `python scripts/compare-menu-transfers.py --baseline <pre-refactor-revision>` and `python scripts/compare-gui-draws.py --baseline <pre-refactor-revision>` from the updated repository. The baseline must contain the preceding menu/screen implementation (before 6A.8–6A.9); the Processing Architecture baseline is also valid because the relevant menu/screen files did not change during 6A.5–6A.7; these scripts use synthetic slots and recording graphics, not the actual Minecraft engine. The equipment/transfer script covers shared protection allocation, motion arithmetic, control state, upgrade modifiers and budgets, and fluid routing/amount transitions. The processing script includes environmental generator state/random-stream and numerical comparisons, the existing reactor regression and endurance checks, and deterministic pre-refactor IC2MA behavior fingerprints. Do not update the expected fingerprint just to silence a regression; investigate and document any intended change. The credential scan is a heuristic of current tracked/non-ignored source text, not a replacement for a history and release-artifact scan. Review AI-assisted changes, preserve licenses and accurate origin notices. No new Markdown dossier is required.

### Source declaration and distribution triage (Stage 6A.10)

```text
python scripts/provenance/test_source_provenance.py
python scripts/check-source-provenance.py --reference /path/to/industrialcraft-2-2.8.222-ex112.jar
```

Requires JDK 21 and the exact supported original JAR for the second command. For a detailed local candidate register, supply `--report build/compliance/source.json` or an external private path. Do not commit the reference JAR or publish an unreviewed candidate register. The script compares source declaration features to class-file metadata and hashes resources and checked-in archives. It is not a method-body comparison, a final-artifact verifier, a history scan or a legal pass/fail decision. Review the current 60 candidate pairs and source provenance under Stage 6; do not rename identifiers merely to reduce a score. The synthetic fixtures test the audit mechanics, not the legal status of the project. See COMPLIANCE.md § 4.1.

### Release evidence and CI

Use `build-all.sh` / `build-all.ps1` without skipping tests. The ordinary compliance workflow runs synthetic/source checks, all four builds, dependency inventory and final artifact verification; it does not fetch the original archive or publish releases. The separate `publish.yml` workflow reuses these checks on the exact GitHub Release commit, then stages audited candidates for approval before distribution.

```text
python scripts/check-compliance.py --reference /path/to/original.jar
python scripts/check-installation.py --instance /path/to/instance
```

After building, run these Gradle tasks from the corresponding build roots:

```text
# builds/old
./gradlew :1.20.1-forge:complianceDependencyInventory :1.20.1-fabric:complianceDependencyInventory --no-daemon
# builds/1.21.X
./gradlew :1.21.1-neoforge:complianceDependencyInventory :1.21.1-fabric:complianceDependencyInventory --no-daemon
```

From the repository root:

```text
python scripts/check-compliance.py --reference /path/to/original.jar --artifact-dir build/libs --require-resolved
```

The ignored `build/compliance/` directory contains the local summary, detailed data/source comparison, dependency inventory, resolved SBOMs (if available) and actual artifact hashes. No report is a licence or public eligibility determination. Missing original/reference comparisons and final JARs are explicitly NOT RUN. A strict artifact rejection requires investigation and a substantiated policy change if a legitimate loader-generated entry is missing from the allowlist. Do not loosen the rules just to pass.

Copy `scripts/provenance/release-approval.template.json` to an ignored local directory such as `compliance-local/approval.json`. Fill real evidence for each decision, commit, artifact hashes and intended platform only when verified. Run `python scripts/check-release-approval.py --approval compliance-local/approval.json` on the clean reviewed commit after actual artifact inspection with the reference. The script checks record completeness, not truth. The publication workflow automates distribution only after the maintainer's release review; it does not determine legal clearance or platform eligibility.

### Automated publication (GitHub Actions)

One-time repository setup:

1. In **Settings → Environments**, create `release-publication`. Configure **Required reviewers** and restrict deployments to trusted release tags/branches as appropriate. Prevent self-review if another qualified reviewer is available. If required reviewers are unavailable on the repository's plan, keep publication disabled until an equivalent human approval process is established.
2. Add `MODRINTH_TOKEN` (token with permission to create versions on the IC2MA project) and `CURSEFORGE_TOKEN` (CurseForge API token) as Actions secrets, preferably scoped to that environment. `GITHUB_TOKEN` is supplied by GitHub Actions. Never commit tokens.
3. Set the environment variable `IC2MA_PUBLICATION_ENABLED` to `true` only after configuring the reviewer protection. Missing opt-in or credentials fails closed. This flag is not an approval record.

For each release:

- Ensure the workflow changes are present on the default branch and the exact release commit. Set `common.mod.version` in `build-config/common.properties` and confirm `publication.version_type` in `build-config/publication.properties` (`alpha` initially). Create and publish a GitHub Release using the exact tag `2.8.223` for the currently configured version, without a `v` prefix. Its body is the Modrinth/CurseForge changelog. Use GitHub's pre-release flag for alpha/beta releases.
- The release event runs the existing full compliance/build workflow on that commit. It verifies all four JARs, resolves dependency inventories and stages `ic2ma-release-candidates` (JARs, technical audit and SBOMs). Ordinary branch CI does not publish; pushing a tag alone does not publish. Actions artifacts may be accessible to users with repository read access; keep the original archive and restricted evidence local.
- Before approving the `release-publication` environment, download those exact candidates, check out their commit in a clean local tree, put the candidate JARs in `build/libs`, and run `python scripts/check-release-artifacts.py --reference /path/to/original.jar`. Complete the local release approval record for **each** platform and run `check-release-approval.py --approval compliance-local/<platform>-approval.json`. Review the other required evidence in this checklist. Reject the deployment if any decision is unresolved. The original JAR and local approval records must not be uploaded. Environment approval is the human gate; the CI workflow cannot check private local evidence.
- After approval, the publishing job revalidates the commit, exact file set, SHA-256 hashes and artifact structure. It generates a sequential `mc-publish` action from `build-config/targets.properties` and `build-config/publication.properties`. Each target is uploaded to Modrinth (`L5AU8w7i`), CurseForge (`1664974`) and the existing GitHub Release. The configured order matches BCCE: Forge, NeoForge, Fabric, with 300 seconds between loader groups and 60 seconds between targets in one group. Only the Fabric variants require Fabric API. Do not list the original IC2 JAR as an executable dependency or claim Quilt compatibility without testing.
- On success, the job verifies the GitHub JAR asset list and attaches `ic2ma-release-manifest.json` (source commit, version, channel, targets and candidate hashes). It does not certify external platform moderation or legal status. Publication is not transactional across platforms: if a request fails mid-release, inspect all three platforms before rerunning, and resolve any partial uploads first. No upload is performed on ordinary CI runs.

Keep the original JAR, private messages, restricted reference source and imported protected bytes outside public repository, CI cache, artifacts and logs. Publish only necessary result summaries, hashes and cleared evidence.

Per-release record (fill with actual values):

```text
IC2MA version / git commit:
Reference SHA-256 and authorized source:
Target / final artifact SHA-256:
Build/test commands and tool versions:
Source/data/asset audit result:
Recursive archive comparison:
Runtime file/class/network trace:
Dependency notices / SBOM:
AI eligibility/disclosures:
Page, media, external archive/platform decision:
Applicable rights basis and remaining issues:
Reviewer/date / release decision:
```

Test all four targets for build, unit tests, client/dedicated server startup, missing/corrupt/wrong archive, import, full compiled-resource and recipe parity, gameplay progression, reload, multiplayer, saved-world safety, sandbox where available, and final JAR audit. Record actual OS and Java versions; a Linux archive-reader test is not a Windows or launcher sandbox test.

## 2. Publication metadata

Use existing project listings, not duplicate projects. Project name **IC2 Modern Adapter**, slug `ic2-modern-adapter` if available, author `ShipovskijKorp`, category Technology, environment client and server after verification, first release channel Alpha. MPL-2.0 covers eligible IC2MA implementation only. Use actual repository/issues/wiki URLs; do not invent links. Keep projects unsubmitted pending gates.

Configured base version in `build-config/common.properties`: `2.8.223`. Use the version emitted by the actual build, not the superseded documentation proposal `0.1.0-alpha.1`. The supported original dataset remains `2.8.222-ex112` regardless of IC2MA's version.

| Target | Java | Configured loader / API | Runtime mod dependencies |
|---|---:|---|---|
| 1.20.1-forge | 17 | Forge 47.4.11 | No additional required mod declared by current mods.toml; verify final. |
| 1.20.1-fabric | 17 | Fabric Loader 0.19.3; API 0.92.11+1.20.1 | Fabric API required; native runtime pack (BRRP removed). |
| 1.21.1-neoforge | 21 | NeoForge 21.1.244 | No additional required mod declared by current neoforge.mods.toml; verify final. |
| 1.21.1-fabric | 21 | Fabric Loader 0.19.3; API 0.116.15+1.21.1 | Fabric API required; native runtime pack (BRRP removed). |

Use a separate version/file per actual target. Do not label one JAR for another loader/version. JEI integration is optional only after testing; verify resolved dependencies, embedded metadata, licence and source obligations; confirm BRRP is absent from the final Fabric JARs. Do not require BRRP installation. No dev/source JAR as primary download.

The original archive is mandatory external data (CurseForge project 242638, file 3838713, MC 1.12.2); never a compatible executable dependency. Ask platforms how to encode that mandatory requirement without putting it into `mods/` automatically. Do not mark it optional to avoid a rule. No unauthorized binary mirror or bundled original. Links: [official file](https://www.curseforge.com/minecraft/mc-mods/industrial-craft/files/3838713), [Modrinth rules](https://modrinth.com/legal/rules), [CurseForge policy](https://support.curseforge.com/support/solutions/articles/9000197279-moderation-policies), [submission guide](https://support.curseforge.com/support/solutions/articles/9000199552-project-submission-guide-and-tips), [file relations](https://support.curseforge.com/support/solutions/articles/9000197241-creating-and-submitting-a-project), [Modrinth sandbox](https://support.modrinth.com/en/articles/18689719-sandboxing-technical-details).

**AI and media:** disclose substantial code, tests, text and other AI use, including the generated radiation icon. Verify actual human contribution, page media and actual AI functionality. Public eligibility is not established by disclosures. Use an independently human-created square icon (400 × 400 PNG recommended for both), retain editable source/history, no original IC2/Minecraft logos or AI-derived page imagery. Capture real, verified gameplay only: machinery, EU network, machine GUI, tools/equipment, optionally installation layout with private paths removed. Check rights to original imagery and how page-image rules apply to in-game AI assets. Do not use generated mockups or misleading AI enhancements.

## 3. Copy-ready page updates

Maintainer reports the short descriptions are already applied. The existing full feature list and compatibility table need not be rewritten from scratch. Use the minimal replacements below, retaining only demonstrated feature claims and adding the actual development status. These are draft public texts, not a record of dashboard edits. Do not claim final JAR clearance until verified. AI-assisted text must be disclosed where required.

**Modrinth summary (existing prepared version)**

> Unofficial adapter for IC2 Experimental gameplay on modern Minecraft. Requires the original 2.8.222-ex112 JAR as a local resource archive.

**CurseForge summary (existing prepared version)**

> Classic IC2 Experimental machinery and EU energy for modern Minecraft, using the original 2.8.222-ex112 JAR as a required local archive.

**Replace the introduction and mandatory-dependency statement:**

> **IC2 Modern Adapter (IC2MA)** is an unofficial adapter for IndustrialCraft 2 Experimental, bringing its classic industrial gameplay and technology to modern Minecraft through a separately maintained implementation.
>
> The project aims to preserve the original IC2 mechanics, progression, recipes and balance while adapting gameplay systems to modern game versions and mod loaders. IC2MA is in alpha development; complete parity is not claimed.
>
> **IC2MA requires the original IndustrialCraft 2 Experimental 2.8.222-ex112 JAR as a local resource archive. It cannot be used without this archive.**

Keep the verified existing features and supported-version table. Replace the Required Dependency section with:

> ## Required Original Archive
>
> IC2MA requires the original **IndustrialCraft 2 Experimental 2.8.222-ex112** JAR, obtained separately from its [official file page](https://www.curseforge.com/minecraft/mc-mods/industrial-craft/files/3838713). The original JAR is used as a local resource archive, not as an executable dependency of modern Minecraft. IC2MA reads and converts original assets, recipe definitions and chest loot tables at runtime. The inspected importer does not load or execute original IC2 Java classes; modern gameplay is provided by IC2MA's own implementation.
>
> ### Installation
>
> 1. Install IC2MA for your exact Minecraft version and loader. Fabric requires Fabric API.
> 2. Obtain the original unmodified main IC2 JAR, not the API/development or a repacked archive.
> 3. Create `ic2-original/` inside your game instance, alongside `mods/`.
> 4. Put the original JAR in `ic2-original/` and start Minecraft.
>
> **Never install the original IC2 JAR in `mods/`.** It targets Minecraft 1.12.2. Both the client and dedicated server require the appropriate separately supplied archive for multiplayer. Do not include the original in distributed modpack exports without a separate legal basis.

Replace the License section with:

> ## Attribution and Licence
>
> IndustrialCraft 2 Experimental was created by the IC² Development Team and its contributors. IC2MA is unofficial and is not affiliated with or endorsed by the original developers.
>
> IC2MA's own implementation is licensed under MPL-2.0. Original IC2 materials and third-party components remain subject to their respective terms. The original archive is obtained separately; it is not intended to be included in IC2MA releases.
>
> Generative AI was used substantially in code implementation, refactoring, automated tests, research, documentation and this description. The bundled radiation effect icon is AI-generated. See the applicable project disclosures and COMPLIANCE.md for details.

**AI disclosure field (copy only if accurate for the actual release):**

> Generative AI was used substantially in development, including code implementation, refactoring, debugging, automated testing, technical and legal research, documentation and project text. The bundled radiation icon is AI-generated.

For Modrinth, select the applicable code, text and asset disclosure categories. Establish public eligibility separately; do not make unsupported claims of predominantly human-authored code. Use independently human-created page images. The README provides a complete short English description suitable for adaptation to either page; remove repository-only instructions where inappropriate.

## 4. Contact and moderation handoff

The history and legal position are in COMPLIANCE.md §§ 2–3, 8. No need to send private correspondence or a long list of earlier attempts by default. Previous requests are not authorization. A new private follow-up to PlayerSF is optional; the December 13 public follow-up is reported posted. No further unsolicited repeated messages are recommended.

**Support inquiry — send separately to each platform when appropriate, fill actual links.**

> Hello, I am preparing IC2 Modern Adapter (IC2MA), an unofficial Minecraft mod, for publication. It provides a separately maintained gameplay implementation and requires an unmodified IndustrialCraft 2 Experimental 2.8.222-ex112 JAR obtained separately from the official distribution. The original archive is placed in instance-local `ic2-original/`, outside `mods/`; its original Java classes are not executed by the archive importer. Original assets and recipe definitions are converted locally at runtime.
>
> Could you clarify whether this mandatory external-data model is acceptable subject to applicable rights, how it should be represented in version dependency metadata without auto-installing the old mod, and what rights/provenance, media, modpack and sandbox evidence you require? We are auditing the relevant source/data and final artifacts and do not claim that the rights review is complete.
>
> Repository: [actual link]  
> Draft project: [actual link]  
> Legal and technical evidence: [link to COMPLIANCE.md at reviewed commit]

For Modrinth, add a question about § 6 eligibility/disclosures if unresolved; for CurseForge, ask specifically about Content Copyright, Third Party Downloads and required file relations. Contact through official support: [Modrinth](https://support.modrinth.com/), [CurseForge](https://support.curseforge.com/). Do not send the proprietary reference binary.

**Optional rights-holder clarification:** request the scope of any authority and permission for local extraction/conversion of original textures, models, translations, audio and recipe/data; distribution of the adapter without bundling the original; necessary compatibility identifiers; referential branding and public screenshots/video; modpack workflow and creator rewards. Ask for explicit conditions and whether other contributors' authorization is needed. Use the existing conversation rather than opening duplicate threads.

| Recipient / decision | Current record | Update when available |
|---|---|---|
| IC2 team | No grant or authorized refusal established; public follow-up posted as reported. | Date, scope, authority, permission/conditions or unresolved question. |
| Modrinth | No support response established. | Ticket ID, dependency/AI/media requirements, decision. |
| CurseForge | No support response established. | Ticket ID, external-file and copyright policy decision. |
| Legal review | Not obtained / open. | Applicable law, supported operations and conditions. |

If a moderation notice arrives, preserve exact clause, reason, project/version ID and artifact hash. Respond with the relevant COMPLIANCE.md section and evidence from that artifact, or fix the identified issue. Ask which protected material or operation is disputed if the reason is generic. Do not claim that similarity alone proves infringement or that an ARR label alone prohibits the independent implementation; equally, do not claim the external asset workflow is automatically authorized. Ordinary appeals are not formal DMCA counter-notices. Hold unsupported uses/releases rather than evade a rejection.
