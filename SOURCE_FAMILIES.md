# Source families

IC2MA has two independent Stonecutter build roots:

| Build root | Targets | Gradle | Fabric Loom |
| --- | --- | --- | --- |
| `builds/old` | `1.20.1-forge`, `1.20.1-fabric` | 8.10.2 | 1.8.13 |
| `builds/1.21.X` | `1.21.1-neoforge`, `1.21.1-fabric` | 9.5.1 | 1.17.19 |

`build-config/common.properties` contains shared mod metadata;
`build-config/targets.properties` is the canonical target registry;
`build-config/generations.properties` locates the build roots.
Each build root selects its targets from the registry and assigns a loader-specific
Gradle build script. The old Gradle daemon uses JDK 17; the modern build retains the
launcher requirements of the previous Fabric build. The compiler toolchains remain
Java 17 (old) and Java 21 (1.21.X). Do not edit generated `builds/*/versions` sources.

Each target reads `src/main/java`, `src/main/resources`, and the corresponding test
roots from these layers:

- `source-shared`: all supported versions and loaders.
- `source-families/<family>`: Minecraft version-family-specific, loader-neutral code.
- `source-platforms/<loader>`: loader-specific code shared within a platform.
- `source-family-platforms/<family>/<loader>`: code specific to both axes.
- `version-src/<target>`: target-only exceptions.

The layers are additive and must be disjoint by relative source/resource path for a
particular target. Move variants into narrower layers instead of declaring the same
class twice. No external source-generation scripts are required. The existing
runtime resource loader still reads the user's separately supplied IC2 archive.

Build all four release JARs with `./build-all.ps1` or `./build-all.sh`. Use the
`assemble` argument to skip unit tests. Both commands collect only the production
JARs in `build/libs`. Open either build root in the IDE, or execute a particular
Stonecutter node with e.g. `./gradlew :1.20.1-fabric:assemble` from `builds/old`.
The migration preserves existing Java and resource contents; only the source
layout and Gradle integration changed. A full multi-loader build is still required
to validate toolchain compatibility. Stage 5 replaces the earlier BRRP integration
with loader-native in-memory pack views; verify both Fabric repository domains. Server data conversion now consumes eleven recipe inputs and twelve legacy chest-table inputs; the generated loot tables use the target-specific directory and are never bundled in the source resources. Verify in-game injection and reload.

## Development clients (IntelliJ IDEA / Windows)

Open the repository root in IntelliJ IDEA with its Shell Script plugin enabled.
Select one of the checked-in `Run Client <version> (<loader>)` configurations in
`.run/` and press Run. They call `run-client.ps1`, just as the BCCE launcher
uses a version/loader-specific Gradle run task instead of the global IDEA SDK.
The Gradle roots may also be linked individually for code navigation.

From PowerShell in the repository root:

```powershell
./run-client.ps1 1.20.1 -Loader forge
./run-client.ps1 1.20.1 -Loader fabric
./run-client.ps1 1.21.1 -Loader neoforge
./run-client.ps1 1.21.1 -Loader fabric
```

Without `-Loader`, Forge/NeoForge is preferred. The launcher selects JDK 17 for
1.20.1 and JDK 21 for 1.21.1; the modern Gradle daemon prefers JDK 25 if present.
Set `JAVA_HOME_17_X64`, `JAVA_HOME_21_X64`, and optionally `JAVA_HOME_25_X64`
if your installations are outside the standard discovery paths. The game uses
its own Java toolchain even when the Gradle daemon runs on Java 25.

Each target has an independent, ignored `run/<generation>/<target>/` game directory.
Before launch, put your separately obtained, unmodified original IC2 Experimental
`industrialcraft-2-2.8.222-ex112.jar` in that folder's `ic2-original/` subdirectory,
not in `mods/`. The launcher creates the subdirectory and reports its path if the
archive is missing. The runtime validates the exact size and SHA-256 before
parsing the archive; renaming the JAR is supported, but extracting/repacking it,
using a development build, or changing the archive contents is not. Import is
limited to immediate regular files in that instance's import directory; redirected
import directories and symbolic-link candidates are rejected. The launcher does
not copy, download or package any IC2 files. Existing pinned JEI dependencies are
also available at development runtime, without being bundled into the release JARs.
See [COMPLIANCE.md, technical evidence](COMPLIANCE.md#5-technical-evidence) for the
pinned reference and local regression-test commands.

## Internal platform boundary

The shared `platform/` package holds registry descriptors and the common menu,
event, permission and transfer contracts. Loader implementations live in
`source-platforms/<loader>/.../platform`. They are selected by the source set;
there is no runtime loader detection or optional loader-class loading.

- `RegistryBinder` binds `DeferredRegistry` descriptors to native Forge/NeoForge
  deferred registers or Fabric's immediate registry. Fabric content preserves its
  initialization order. Native block/item factories remain in their version/loader
  layers. `MenuRegistrar` and `MenuScreenCatalog` define the 17 menu/screen
  pairs once. Only the client bootstrap invokes screen registration.
- `PlatformEvents` exposes menu interaction, level-tick completion and tool/break
  callbacks. `PlatformPermissions` delegates real-player break permission to the
  native event rather than inventing an ACL or a fake-player identity.
- `PlatformServices.items/fluids` provides fresh sided lookups. The internal item
  contract is resource-based (no fake slot indices for unslotted Fabric storage).
  `FluidStorage.moveTo` moves native stacks/variants and measures whole mB.
  Fabric commits one transaction or rolls it back; Forge/NeoForge simulate and
  then execute with best-effort compensation for a handler which changes its mind.
  Reactor ports are the first fluid-transfer caller. Existing inventory exposure
  and hopper behavior have not been replaced by new capabilities.
- `PlatformServices.eu` resolves the existing `IEuEnergyStorage` contract; the
  EU packet network, tiers, cable loss and energy balance remain independent of
  FE/RF and Fabric energy APIs. `PlatformFuel` bridges native fuel and remainder
  resolution without changing IC2 fuel rules.

No new runtime dependencies, automation actors, tests, validation scripts or
original IC2 assets are required. The remaining platform-specific factories,
network payloads, rendering details and specialized worldgen/creative-tab
registration are deliberately still owned by their current layers.


## Native content identities

The mod ID is `ic2ma`. Each finite item or block has a separate registry path
listed in `ContentIds` (for example `ic2ma:macerator`, `ic2ma:tin_ore`,
`ic2ma:copper_dust`). Original IC2 assets and recipe INI files are read only at
runtime. Recipe import resolves old root IDs, metadata and named variants to
native IDs, and the resource compiler splits the old multiplexed models and
blockstates into native model entries. Vanilla copper and basalt remain vanilla.

Legacy descriptors still exist in some shared behavior classes as a transitional
mapping from native IDs; they are not stored as item identity NBT or blockstate
properties. This is a breaking registry migration: existing worlds, inventories,
external datapacks and mod dependencies targeting the previous mod ID are not
converted automatically. Do not use the updated build on an existing save without
an independent backup and a dedicated migration.
