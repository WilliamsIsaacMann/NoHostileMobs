# No Hostile Mobs

Stops configured hostile mobs from spawning. Server-side mod: no client install needed.

- CurseForge project: https://www.curseforge.com/projects/1637027
- Config: `config/nohostilemobs.json`
- All builds and tests run on GitHub Actions only (never on the owner's machine).

## Variants

| Variant | MC | Loader | Java |
|---|---|---|---|
| `1.12.2-forge` | 1.12.2 | Forge | 8 |
| `1.20.1-fabric` / `1.20.1-forge` | 1.20.1 | Fabric / Forge | 17-21 |
| `1.21.1-fabric` / `1.21.1-forge` / `1.21.1-neoforge` | 1.21.1 | Fabric / Forge / NeoForge | 21 |
| `1.21.4-fabric` / `1.21.4-neoforge` | 1.21.4 | Fabric / NeoForge | 21 |
| `1.21.8-fabric` / `1.21.8-neoforge` | 1.21.8 | Fabric / NeoForge | 21 |
| `1.21.11-fabric` / `1.21.11-neoforge` | 1.21.11 | Fabric / NeoForge | 21 |
| `26.1.2-fabric` / `26.1.2-forge` / `26.1.2-neoforge` | 26.1.2 | Fabric / Forge / NeoForge | 25 |
| `26.3-fabric` / `26.3-forge` / `26.3-neoforge` | 26.3 | Fabric / Forge / NeoForge | 25 |
| `26.4-fabric` / `26.4-forge` / `26.4-neoforge` | 26.4 | Fabric / Forge / NeoForge | 25 |

Every variant is an independent Gradle project; the small shared core is copied into each one.

## Config

`config/nohostilemobs.json` is created with the defaults on first run:

```json
{
  "blockedMobs": [
    "minecraft:zombie",
    "minecraft:skeleton",
    "minecraft:creeper"
  ]
}
```

- Entity ids are `namespace:path` registry ids (the same ids the game uses, e.g. `minecraft:zombie`).
- Matching is case-insensitive and whitespace-trimmed.
- An empty list blocks nothing.
- The file is re-read within about a second of being saved; a malformed file keeps the last good rules.

## How it works

The mod rejects the game's spawn placement check (`SpawnPlacements.checkSpawnRules`) for blocked
entity ids, which covers natural spawning, mob spawners and trial spawners:

- Fabric: a Mixin on `SpawnPlacements.checkSpawnRules`.
- Forge: `MobSpawnEvent.SpawnPlacementCheck` (result `DENY`).
- NeoForge: `MobSpawnEvent.SpawnPlacementCheck` (result `FAIL`).
- 1.12.2 Forge: `LivingSpawnEvent.CheckSpawn` (result `DENY`), as in the original mod.

Already-spawned mobs are never removed. See [docs/BEHAVIOR.md](docs/BEHAVIOR.md) for the full contract.

## Builds

CI: `.github/workflows/build.yml` builds every variant on GitHub Actions and uploads one jar per
variant (`nohostilemobs-<variant>-1.0.0.jar`).

## Tests

- Unit tests (`./gradlew test` in each variant) cover the config parser.
- `.github/workflows/behavior.yml` launches the real game (mc-runtime-test; a dedicated Forge
  server for 1.12.2) with a CI-only probe mod and asserts that the spawn placement gate rejects a
  zombie with the mod installed, plus negative controls without the mod that must observe an
  allowed spawn. See [docs/verification.md](docs/verification.md).
