# IC2 Modern Adapter

**Classic IndustrialCraft 2 Experimental gameplay on modern Minecraft.**

IC2 Modern Adapter (IC2MA) is an unofficial adapter that aims to preserve IC2's machinery, EU power network, equipment and industrial progression through a separately maintained modern gameplay implementation.

The original **IndustrialCraft 2 Experimental 2.8.222-ex112 JAR is required** as a local resource archive. IC2MA reads and converts its resources, recipe definitions and chest loot tables at runtime; the inspected archive importer does not load or execute the original Java classes. The original is obtained separately, not installed as a modern mod.

**Development status:** alpha / pre-release. The table below lists configured build targets, not a claim that every target or original mechanic has passed release testing.

## Installation

1. Install the IC2MA build for your exact game version and loader. Fabric also requires Fabric API.
2. Obtain the unmodified main [IndustrialCraft 2 Experimental 2.8.222-ex112 JAR](https://www.curseforge.com/minecraft/mc-mods/industrial-craft/files/3838713) from its official file page. Do not use a development, API or repacked archive.
3. Create `ic2-original/` in your Minecraft instance, alongside `mods/`. If you start the client without the required archive, the installation screen can open this folder and link to the exact release on CurseForge and Modrinth. Restart the game after adding the JAR.
4. Place the original JAR in `ic2-original/` and start Minecraft. **Never place the original IC2 JAR in `mods/`.**

```text
Minecraft instance/
  mods/IC2-Modern-Adapter-<target>.jar
  ic2-original/industrialcraft-2-2.8.222-ex112.jar
```

Provide the required archive separately on the client and dedicated server for multiplayer. The importer pins the original file's exact size and SHA-256; changing its name is fine, changing its bytes is not. Do not bundle the original JAR or generated packs into distributed modpacks without a separate legal basis. The external-file installation workflow is still subject to platform review.

Optional read-only preflight (requires Python 3.11+): `python scripts/check-installation.py --instance /path/to/instance`. This checks the supported original archive and its placement, not loader or gameplay compatibility.

## Machine controls

Place a machine with its front or output toward you. Its allowed directions vary by machine; wall-mounted equipment instead uses the supporting face. The classic and electric wrenches select the clicked face, or the opposite face while sneaking. Hold Left Alt (the configurable alternate key) to turn around the clicked axis instead.

With the new wrench, use the attack key to harvest a machine intact. Use the aim grid to set its front without picking it up: the center selects the near face, an edge selects the adjacent face, and a corner selects the far face.

### Blast Furnace

Face a heat generator's output and the Blast Furnace's heat input toward each other. Insert iron or apply redstone to start heating. Compress empty fluid cells in the Compressor, then load the air cells into the furnace (or pipe compressed air into its tank). Once hot, the furnace uses 6,000 mB of air over five minutes at 20 TPS to turn one iron input into steel and slag.

The Personal Safe has 54 slots and is claimed when first opened. Only the owner and server operators can access it. Empty it before removing it with an ordinary or electric wrench; hoppers cannot move its contents.

See the [liquid reactor setup](docs/LIQUID_REACTOR.md) for a closed coolant loop and both ways to turn its heat into EU.

## Configured targets

| Minecraft | Mod loaders | Java |
|---|---|---|
| 1.20.1 | Forge, Fabric | 17 |
| 1.21.1 | NeoForge, Fabric | 21 |

## Publication review

**[Compliance — legal basis, source and asset provenance, archive security, and platform rules](COMPLIANCE.md)** is the single reviewer-facing document. Start with its executive summary; detailed evidence, legal authorities, counterarguments and remaining release gates are in the same file. It distinguishes verified technical results from open legal and release questions.

For development, see [Source families](SOURCE_FAMILIES.md). Build using `./build-all.sh` or `./build-all.ps1` from the repository root. Run `python scripts/check-compliance.py` for local checks (JDK 21, Python 3.11+); add `--reference /path/to/original.jar` for the private reference comparison. See the release checklist for final artifact checks. The [maintainer release checklist](docs/RELEASE.md) is not part of the reviewer briefing. GitHub Release publication is configured in `build-config/publication.properties` and requires the protected `release-publication` environment and maintainer approval described in that checklist.

## Attribution and licence

IndustrialCraft 2 Experimental was created by the IC² Development Team and its contributors. IC2MA is unofficial and is not affiliated with or endorsed by them. IC2MA's own eligible implementation is licensed under [MPL-2.0](LICENSE); original IC2 materials and other third-party components remain subject to their own terms. No rights in the original project are claimed. See [NOTICE](NOTICE) for third-party attribution.

The bundled radiation effect icon is AI-generated. Generative AI was used substantially in code implementation, refactoring, testing, research, documentation and project text, including this README. Actual human contribution and public-platform eligibility remain under review.
