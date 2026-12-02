# Runtime acceptance checklist

Use official Astronautics 0.3 plus the addon, never the fork JAR.
All unchecked items require in-game confirmation.

- [x] Full-pack client and integrated server reach a world with official 0.3
      and addon 0.1.0 loaded; no addon mixin errors observed.
- [ ] Dedicated server startup.
- [ ] New world: no welcome toast/chat; other advancements still work.
- [ ] Both oxygen models retain intact bottoms; shaft stubs rotate, including
      powered distributor, with Flywheel enabled and disabled.
- [ ] Pipes fill both buffers with Astronautics and Create Submarine oxygen.
- [ ] Powered compressor consumes exactly the oxygen added to tanks/chestplates.
      Full items, missing power, and empty buffers stop filling.
- [ ] Distributor supplies sealed rooms without an installed tank.
- [ ] Menus synchronize on a remote client; shift-click works.
- [ ] Save/reload and wrench pickup/replacement preserve fluids/items/settings.
- [ ] Legacy distributor tank is migrated/refunded once, not duplicated.
- [ ] Ordinary breaking drops items once; claims veto pickup; wrench rotates.
- [ ] Space: ordinary blocks cannot be grabbed; simulated handles can.
- [ ] `/ragdoll @s 1200 0 ~ ~ ~` in space stays assembled/seated with valid mass
      and physical behavior; planetary ragdolls still work.
- [ ] FXNT jetpack controls/fuel work in space and on a planet.
- [ ] Propulsion fuels/lava work in Astronautics and vice versa; forces work in grids.
- [ ] Addon starts without FXNT Storage or Propulsion.
- [ ] Galaxy reload handles equal-priority merges and malformed patches.
- [ ] Re-entry destruction config works in both settings.

Back up worlds before switching from the fork. Oxygen NBT keys intentionally
match the fork, but world migration still needs testing. Never commit worlds,
local configuration, accounts, logs, or modpack JARs.
