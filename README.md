# FX Invisible Player Detector

Client-side Fabric mod for **Minecraft Java 26.3**. It highlights players who are
**invisible** and whose entity the server has already sent to your client.

## Features
- Detects invisible players (reads the invisible flag the server synced to you)
- Box outline with configurable color (Red, Green, Cyan, Yellow, Magenta, White, Orange)
- Username above the box, distance (metres) below it
- Settings GUI on **O** (rebindable in Controls): detection, outlines, names, distance,
  color, max distance, optional line-of-sight requirement
- Config saved to `config/fx_invisible_player_detector.json`

## What it does NOT do
No packet tricks, no entity-tracking hacks, nothing the server did not send you.
If the server never sends a player to your client (out of range, hidden by a plugin),
this mod can't see them. **Many servers ban ESP-style mods** - check the rules first.

## Performance
- Scans loaded players every 5 ticks (configurable `scanIntervalTicks`), not every frame
- Frame cost is only drawing a few rectangles for the cached targets
- Nothing is drawn or scanned when detection is off

## Requirements
- Minecraft 26.3, Fabric Loader >= 0.19.5, Fabric API 0.160.5+26.3, Java 25

## Build
```
gradle wrapper --gradle-version 9.6.0   # once, to create gradlew
./gradlew build
```
Jar: `build/libs/fx-invisible-player-detector-1.0.0.jar`.
Or push to GitHub: the **build** workflow produces the jar as an artifact.

## Known limits
- Overlay is a 2D projection from the local player's view and base FOV setting; it is
  exact in first person and approximate in third person or during sprint/effect FOV changes.
- Detection reflects the invisible flag only; players wearing armor are still "invisible"
  and will be highlighted.
