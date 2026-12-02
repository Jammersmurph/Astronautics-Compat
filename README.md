# Astronautics

A Minecraft **1.21.1 / NeoForge** spaceflight addon for Create and
Aeronautics/Simulated: large-coordinate space, ship physics, planetary travel,
reentry, oxygen systems, and celestial rendering.

This fork builds on [encdata/Astronautics](https://github.com/encdata/Astronautics).
See [LICENSE.md](LICENSE.md) for the PolyForm Shield license and its restrictions.

## Releases

[Download builds](https://github.com/Jammersmurph/Astronautics/releases).

| Push to | Result after checks pass |
| --- | --- |
| `main` | New public, stable GitHub release |
| `dev` | New public **prerelease**, never marked latest |
| Other branches / pull requests | No releases |

Each release has a unique `<branch>-build-<run>-<commit>` tag and includes only
the distributable mod JAR and `SHA256SUMS`. Rerunning a workflow updates the same
release. Pull requests targeting `main` or `dev` run checks without publishing.
The workflow uses the repository's built-in `GITHUB_TOKEN`; no personal token
or manual version tag is required. GitHub Actions must be enabled.

Install the mod alongside compatible Create, Aeronautics/Simulated, and Sable;
Veil is required on the client. Panelworks, Dimensional Sable, and FancyTabSections
are embedded in the built JAR. Minecraft/modpack dependencies are **not** bundled
into release artifacts.

## Build and test

Requires **JDK 21** and **Python 3.11+** for local pack tooling. Gradle and the
NeoForge development libraries/sources are downloaded by the Gradle wrapper.

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk  # adjust for your machine
bash ./gradlew stageRelease
python3 -m unittest discover -s tools/tests -v
```

The distributable is staged in `build/release/`. `stageRelease` runs the full
build, JUnit regression tests, and JSON/block-loot validation first.

Import the repository as a Gradle project in your IDE to browse NeoForge/Minecraft
sources and debug. Basic dependency-only development runs are also available:

```sh
bash ./gradlew runClient
bash ./gradlew runServer
```

Dedicated-server use requires accepting Minecraft's EULA yourself.

## Test with your actual Prism modpack

The isolated pack run uses **the pack's JARs**, not extra copies of the Maven
development dependencies. This preserves the pack's actual Aeronautics, Create,
Sable, optimization mods, and nested dependencies. NeoForge is pinned to
**21.1.265** to match the local CreateVC development instance.

The default launcher uses **Prism and normal production-mode NeoForge**, with the
SDK-built JAR installed into a separate sandbox. This matters: some production
mods trigger extra Registrate assertions in SDK/development mode, which can leave
the client stuck behind a loading overlay after registry rollback.

1. Copy `dev.local.properties.example` to **`dev.local.properties`**.
2. Set `modpackDir` to your instance's **`minecraft`** directory (the directory
   containing `mods/`, not `mods/` itself).
3. Prepare or launch:

```sh
# Convenience launcher automatically selects an installed JDK 21 on Linux:
bash tools/dev-client.sh
# Or, using your existing Prism account for an online-mode server:
bash tools/dev-client.sh --auth

# Build and prepare without opening Minecraft:
bash ./gradlew installModpackBuild

# Prepare the separate Prism instance without launching:
bash ./gradlew preparePrismInstance

# Optional SDK-mode debugger run (not production-equivalent):
bash tools/dev-client.sh --sdk
```

Alternatively pass `-PmodpackDir="/path/to/minecraft"` or set
`ASTRONAUTICS_MODPACK_DIR`.

The sandbox is **`run/modpack-client/`**:

- Copies active `*.jar` files only; disabled/duplicate suffixes stay disabled.
- Excludes **all old Astronautics JARs by mod ID**, even renamed files.
- Excludes **PackUpdater by mod ID**: it is production-only and never copied
  into the development sandbox. Previously staged, managed copies are removed.
- Installs the current build, including its embedded dependencies.
- Seeds configs, default configs, KubeJS, coremods, global datapacks, resource
  packs, shader packs, FancyMenu assets, and client options.
- Preserves sandbox settings on subsequent launches. Newly added source config
  files are seeded, but existing sandbox configs are not overwritten.
- Refreshes changed pack JARs and removes only unchanged, previously managed
  stale JARs. Conflicting local modifications stop preparation rather than being
  overwritten.
- Does **not** copy worlds, server lists, launcher accounts, or updater state.
- Never edits the original Prism instance or its old Astronautics JAR.
- Also sets `packupdater.skip` as a defensive development-only JVM property.

The regular run uses Prism's offline development profile. Use `--auth` for an
online-mode server. No account files or tokens are copied: Prism manages login.
Do not run two clients simultaneously against the same sandbox.

`preparePrismInstance` creates a separate **Astronautics Local Development**
launcher entry: a symlink named `Astronautics-local-dev` alongside the source
Prism instance, pointing into `run/prism-instance/`. Its game directory points
only to `run/modpack-client/`. It copies component/version metadata, **not** the
production instance configuration or pre-launch commands. All actual sandbox
data remains under ignored `run/`.

For debugging compatible mods inside the SDK, `runModpackClient` and
`runModpackClientAuth` remain available (or use `--sdk` / `--sdk --auth`).
SDK mode changes the runtime environment and may expose third-party development
assertions; use the default Prism launcher to test real modpack behavior.

Create a disposable single-player world or connect to a compatible test server
using Multiplayer → Direct Connection. This is a **client modpack environment**,
not a copy of a remote server's world, plugins, or server-only configuration.
The dependency-only `runServer` is not a full modpack server.

The sandbox can contain private configuration, so `run/`, `build/`,
`dev.local.properties`, and tool caches are gitignored. Never commit or upload
the local pack. To reset a particular sandbox config, move that file out of
`run/modpack-client/config/` and prepare again.

## Re-entry damage

Re-entry heat damage is controlled by `disable_reentry_damage` in
`config/astronautics-server.toml`. It defaults to `false`; set it to `true` to
stop re-entry from destroying unshielded ship blocks. Heating effects, warning
messages, and ordinary fall damage remain active. The setting applies when the
world/server loads.

## Oxygen and Create compatibility

- **Oxygen Distributor:** feed oxygen directly through Create pipes (8,000 mB
  internal buffer). No portable tank slot is needed. Rotational power is still
  required to supply sealed rooms; existing breathing/room consumption is unchanged.
- **Oxygen Compressor:** pipe in oxygen and provide rotational power. Insert an
  empty/partially filled oxygen tank or a space-suit chestplate to refill it.
  It transfers **10 mB/tick**, with **1 mB = 1 item oxygen unit**, stopping when
  the item is full or the buffer runs out. It works in any dimension.
- **No oxygen generation:** the compressor no longer extracts oxygen from the
  atmosphere. Use **Create: Deep Seas' Electrolyzer** for survival oxygen production.
- Both Astronautics oxygen and **`create_submarine:oxygen`** are accepted directly,
  including topping up one with the other in either machine. Both belong to the
  shared **`c:oxygen`** fluid tag, also recognized by Deep Seas. Deep Seas remains
  optional at load time; compatibility requires no conversion recipe or extra JAR.
- Existing distributor tanks migrate their remaining oxygen into the fluid
  buffer and return the empty container beside the block. Compressor item contents
  persist, but old atmospheric-compression progress no longer creates free oxygen.
- **Wrench support:** all six functional block types support Create wrench
  interaction. Sneak-right-click picks them up with oxygen/fuel, compressor items,
  and ship-computer settings preserved. Claims/break protection events are honored.
  Kinetic networks and old world coordinates are deliberately not carried over.
- Both oxygen machines show a rotating Create shaft connector on their bottom
  power-input face.

For in-game testing, pipe the Electrolyzer into each machine, power the compressor,
and check an empty tank, a partial tank, and a partial suit chestplate. Verify that
water is rejected and that wrench pickup/replacement retains the stored contents
without dropping a second copy of the compressor item.

### Backpack jetpacks in space

The optional **Create: Storage (FXNT Storage) 1.3.9** compatibility keeps its
backpack jetpack usable without ground below it in Astronautics space dimensions.
It also prevents an idle jetpack from switching off existing zero gravity and
removes its artificial downward target while weightless. Fuel/air consumption,
upgrade requirements, hover controls, and normal planetary behavior remain
FXNT's responsibility. The compatibility mixin is disabled when FXNT is absent.

To use one with a sealed space suit, wear the backpack in its supported Curios
slot rather than replacing the suit chestplate. A jetpack is propulsion, not
vacuum life support.

### Propulsion and thruster fuels

Both Astronautics thrusters accept **lava**, including flowing lava, as a
low-efficiency fuel without requiring Propulsion.

With **Create Propulsion: Simulated 2.0** installed, its registered **liquid**
thruster fuels also work in Astronautics: turpentine, supported diesel/gasoline
variants, and other fuels enabled through Propulsion's configuration, datapacks,
or KubeJS. The optional bridge reads Propulsion's live public API rather than
maintaining a separate hardcoded list. Explicit Astronautics fuel definitions take
precedence. Propulsion multipliers are normalized against Astronautics kerosene;
the mods retain their own base thrust and consumption rates.

Reciprocal Propulsion fuel definitions allow Astronautics' five fuels and lava
in Propulsion liquid thrusters. Propulsion's existing Astronautics force-group
integration is retained and extended to dynamic space-grid dimensions; forces
are not applied a second time. Atmospheric pressure continues through Sable's
existing dimension-physics integration.

Solid fuel items still belong in Propulsion's solid-fuel thrusters, not in
Astronautics' pipe-fed fluid tanks. Neither optional compatibility requires
bundling FXNT Storage or Propulsion into the Astronautics JAR.

## Data packs and regression coverage

Galaxy definitions live under `data/<namespace>/astronautics/galaxies/`.
Patches apply by ascending priority; at equal priority, replacements run before
merges, then resource path provides a deterministic tie-breaker. Invalid merge
data is logged while retaining the previous catalog.

JUnit covers patch ordering/merging and coordinate precision/grid boundaries.
Python tests cover safe pack staging, old-mod exclusion, configuration
preservation, and development-JAR replacement.
