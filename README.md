# Ultraman Hayata (Forge 1.20.1)

Private fan project for Minecraft Java Edition **1.20.1** (Forge **47.4.0**, Java **17**, GeckoLib **4.7.1.3**).

## Requirements
- Minecraft Java Edition `1.20.1`
- Forge `47.4.0+`
- GeckoLib `4.4.0+` (built against `4.7.1.3`)

## Crafting Recipe — Beta Capsule
Shaped crafting recipe:
```
[   ] [Glass]          [   ]
[Iron][Redstone Block] [Iron]
[   ] [Diamond]        [   ]
```

## Controls (Transformed Only)
| Key | Action |
|-----|--------|
| Right-Click (Beta Capsule) | Transform into Ultraman Hayata / Revert |
| Left-Click | Punch combo (Left Punch -> Right Punch -> Kick) |
| Right-Click (Hold, empty/other hand) | Block |
| Double-Tap Jump (`Space`) | Toggle Flight |
| `R` (Hold) | **Spacium Beam** (breaks weak blocks) |
| `G` | **Ultra Slash** (returning energy disc) |
| `H` (Hold 2s, release) | **Yatsuzaki Kourin** (charged finisher beam) |
| `C` | **Ultra Chop** (melee light slash) |
| `X` | **Catch Rings** (trap and slow mob) |
| `B` | **Ultra Barrier** (shield wall blocks projectiles) |
| `V` | **Teleport** (forward blink with afterimages) |
| `N` | **Size Change** (3 blocks <-> 12 blocks giant; Color Timer drains 3x) |

## Color Timer
- Starts at **3:00** (3,600 ticks).
- Last **30 seconds**: blinks red on both HUD and chest model with faster beeps.
- Drains **3x faster** in Giant (12-block) mode.
- At **0:00**: automatically reverts to human form with brief Weakness & Slowness.

## Building from Source
```bash
./gradlew build
```
Compiled JAR output: `build/libs/hayata-1.0.0.jar`.
