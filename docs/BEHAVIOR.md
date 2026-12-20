# Behavior contract

This is the contract every variant of No Hostile Mobs must satisfy.

## What is blocked

- An entity id listed in `blockedMobs` is rejected at the game's **spawn placement check**
  (`SpawnPlacements.checkSpawnRules` / its loader event equivalent) on the logical server.
- The check runs for natural spawning, mob spawners and trial spawners. It does not run for
  entities created by commands, spawn eggs or mods that add entities directly - those are allowed,
  exactly like the original 1.12.2 mod, whose `LivingSpawnEvent.CheckSpawn` also did not cover them.
- Spawners that use `CustomSpawnRules` bypass spawn placements entirely (a documented limitation of
  `SpawnPlacementCheck`). The original 1.12.2 `CheckSpawn` event did fire for ordinary spawners.

## What is never touched

- Existing mobs are not removed, even after a config change.
- Entities loaded from disk are not affected (the hook only runs for new spawns).
- Players, animals and other non-blocked entities are not affected.

## Defaults

The original 24 ids from the 1.12.2 mod, plus `minecraft:zombified_piglin` (the modern id of the
mob that was `minecraft:zombie_pigman`). Unknown ids are kept in the list and simply never match.

## Config file

- Path: `config/nohostilemobs.json` (loader config directory).
- Missing file: defaults are written and used.
- Valid file: `{"blockedMobs": ["id", ...]}`; ids are trimmed and lowercased.
- Empty array: nothing is blocked (intentional off-switch).
- Malformed JSON / missing key / non-string entries: the file is rejected, the last good rules
  stay active, and the problem is logged to stderr.
- Reload: the file mtime is checked at most once per second on the spawn path. Saving the file
  applies the new rules within about a second; no restart needed.

## Per-variant hooks

| Family | Hook | Deny mechanism |
|---|---|---|
| 1.12.2 Forge | `LivingSpawnEvent.CheckSpawn` | `setResult(DENY)` |
| Forge 1.20.1 - 26.4 | `MobSpawnEvent.SpawnPlacementCheck` | `Event.Result.DENY` (26.x: `net.minecraftforge.common.util.Result.DENY`) |
| NeoForge 1.21.1 - 26.4 | `MobSpawnEvent.SpawnPlacementCheck` | `SpawnPlacementCheck.Result.FAIL` |
| Fabric 1.20.1 - 26.4 | Mixin `SpawnPlacements.checkSpawnRules` HEAD | returns `false` |
