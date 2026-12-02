# Astronautics Compat

**Unofficial addon, not a replacement Astronautics build.**
Install on both client and server alongside **official Astronautics 0.3**
([Modrinth yUKgdR5V](https://modrinth.com/mod/astronautics/version/yUKgdR5V)),
Minecraft 1.21.1, NeoForge 21.1.265+, and Astronautics' normal dependencies.
Remove the custom Astronautics 0.4.x fork JAR before using this addon.

## Patches

- Piped oxygen buffers (8,000 mB) for both machines; accepts Astronautics,
  Create Submarine, and tagged `c:oxygen`.
- Powered compressor refills tanks/chestplates at 10 mB/tick using piped oxygen.
- Fluid-only distributor with one-time migration/refund of installed tanks.
- Addon-owned machine menus with synchronized oxygen amounts.
- Create wrench rotation and sneak-pickup preserving contents/settings.
- Rotating bottom shaft stubs using official intact machine models.
- Space grabbing restricted to simulated handles.
- Sable grid plot chunks remain visible to mass tracking (ragdoll fix).
- Optional FXNT jetpack space support, retaining planetary behavior.
- Optional Propulsion fuel bridge, flowing-fluid normalization, lava support,
  and Astronautics fuel definitions for Propulsion.
- Galaxy base definitions load before equal-priority merges; malformed patches
  retain the previous catalog.
- Welcome advancement disabled; its parent definition remains intact.
- Existing official `disable_reentry_damage` configuration remains available.

## Status

Replaces the former mod-fork codebase on `main`; there is no separate addon branch.
The former mod work is preserved on `archive/fork-dev` and `archive/fork-main`.
Compilation is **not** full in-game
validation; see `TESTING.md`. Missing required mixin hooks fail loudly.
Only official Astronautics 0.3 is supported.

## Build

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk bash ./gradlew --no-daemon stageRelease
python3 -m unittest discover -s tools/tests -v
```

Output: `build/release/astronautics-compat-0.1.0.jar`. No dependency JARs,
upstream classes, or upstream assets are embedded. `main` publishes stable
releases; `dev` publishes prereleases with JAR + `SHA256SUMS`.

## Isolated full-pack test

```sh
python3 tools/sandbox.py --source "/path/to/Prism/instances/YourPack/minecraft"
prismlauncher --launch Astronautics-compat-dev --offline Dev
```

The script checks the official JAR's published SHA-1, copies the pack into
ignored `run/`, excludes PackUpdater, and installs the addon. It does not copy
worlds or modify the source pack.

## License

PolyForm Shield License 1.0.0; `LICENSE.md` and `NOTICE.md` are included in the
JAR. This is not an official release, endorsement, or guarantee of license
clearance for a particular use. Separate dependencies retain their own licenses.
