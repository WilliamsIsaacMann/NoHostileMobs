# In-game verification - how this project proves the mod works

This document describes exactly how No Hostile Mobs is verified inside a running game, and how to
read the evidence. It is the authoritative description of the `behavior` workflow
(`.github/workflows/behavior.yml`). If that workflow changes, update this file in the same commit.

The behavior contract itself lives in [BEHAVIOR.md](BEHAVIOR.md).

## What "verified in-game" means here

The claim the runtime leg proves is precise:

> With the product installed, the game's spawn placement gate rejects a zombie at a dark position
> near the player; without the product, the same gate accepts it.

It does not claim that the whole natural-spawning pipeline was exercised end to end - the probe
calls the exact gate the product hooks, not the entire spawning algorithm. A leg counts as verified
only when a real Minecraft client (or, for 1.12.2, a real dedicated server) ran the mods, a probe
mod evaluated the gate, and the log contains exactly one machine-readable marker:

```text
NOHOSTILEMOBS_TEST_RESULT: PASS blocked=true zombie_allowed=0 attempts=20 allowed_by_offset=0,0,0,0 origin=0,64,0 reasons=
```

Product legs must match `PASS blocked=true zombie_allowed=0 attempts=20`. Negative-control legs
(product jar absent) must match `FAIL blocked=false zombie_allowed=[1-9][0-9]* attempts=20`.
Anything else fails the leg.

## The pieces

| Piece | Path | Role |
|---|---|---|
| Product mod | `itamio.nohostilemobs.*` | Rejects blocked mob ids at the spawn placement gate |
| Probe mod (test-only) | `itamio.nohostilemobs_test.*` | Calls the same gate and emits the marker |
| Behavior workflow | `.github/workflows/behavior.yml` | Builds both jars, launches the game, asserts the marker |
| Build workflow | `.github/workflows/build.yml` | Compiles every variant and publishes the jars as artifacts |

The probe references no product classes, config or resources. That is deliberate: the negative
control runs the same probe jar without the product jar, so the probe must load and run either way.
The probe jar is never shipped; the product `jar` task excludes `itamio/nohostilemobs_test/**`.

## The probe, step by step

One copy per API family (Java sources are duplicated per variant, like the shared core):

1. **Wait.** On the server tick it waits for a `ServerPlayer` and 40 ticks of world time.
2. **Prepare.** It sets the difficulty to `NORMAL` (26.x has an explicit `PEACEFUL` early return in
   `SpawnPlacements.checkSpawnRules`) and fills `player.blockPosition()` offsets `-1..-5` with
   stone, then waits 10 ticks for the light engine. The four checked positions (`-1..-4`) are
   therefore opaque and dark (sky and block light 0) with a solid floor below, so the zombie's
   light and ground predicates are deterministic no matter where the player spawned.
3. **Evaluate.** Five times per position (20 attempts total) it calls the vanilla gate:
   - 1.20.1 / 1.21.1: `SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, pos, random)`
   - 1.21.4+: the same with `EntitySpawnReason.NATURAL`
   - 1.12.2: `ForgeEventFactory.canEntitySpawn(zombie, world, x, y, z, false)` and counts results
     that are not `DENY`
4. **Emit.** It writes exactly one marker line to `nhm-result.txt`, `run/nhm-result.txt` and the log
   (`[NHM_PROBE] ...` prefix in the log). A `finished` flag makes a second emission impossible.

The per-position counts (`allowed_by_offset`) are the diagnostic: a negative leg that reports
`allowed_by_offset=0,0,0,0` means the chosen position, not the mod, is what rejects the spawn.

## The launcher

For every variant except `1.12.2-forge`, the workflow uses `headlesshq/mc-runtime-test@5.0.0`:
HeadlessMC installs and launches the real client with the given loader, under Xvfb, with
`-DMcRuntimeGameTest=false`. Java, Gradle and Fabric API versions come from the matrix.

`1.12.2-forge` is different: CI downloads the Forge 14.23.5.2847 installer, boots a real dedicated
server with the staged jars, and reads the marker from `server/server.log` / `server/nhm-result.txt`.
No bot is needed because the probe only needs the overworld and the event bus, not a player.

## Negative controls

Nine legs - one per distinct probe copy - run the same probe without the product jar (1.12.2-forge,
1.20.1-forge, 1.21.1-neoforge, 1.21.4-fabric, 1.21.8-neoforge, 1.21.11-fabric, 26.1.2-forge,
26.3-fabric, 26.4-neoforge). They must observe an allowed spawn. If a negative control "passes" as
blocked, the test - not the mod - is broken, and everything stops.

## Workflow-level assertions

After the game exits, the `Assert behavior marker` step:

1. Locates the game log (or `server/server.log` for 1.12.2) and counts marker lines: exactly one.
2. Counts marker lines in every result file that exists: exactly one each.
3. Fails when no marker exists - except `mc == 26.4`, which prints a `NOTE` (see limitations).
4. Requires all copies (log and files) to carry the same marker text.
5. Product leg: the anchored `PASS blocked=true zombie_allowed=0 attempts=20` record.
6. Negative leg: the anchored `FAIL blocked=false zombie_allowed=[1-9][0-9]* attempts=20` record.

## Launcher-leg error policy

`continue-on-error` is set for negative-control legs (the marker assertions decide) and for 26.4 legs.
The assertion step, not the launcher's exit code, decides whether a leg is green.

## Known limitation: 26.4

`mc-runtime-test` has no 26.4 assets yet, so a 26.4 leg without a marker is reported as SKIPPED
(provisional). It is never counted as verified behavior.
