![build](../../actions/workflows/build.yml/badge.svg)

# Telly (Fabric, Minecraft 1.21.11, Mojang mappings)

Client-side telly bridging. Hold W with a block in your main hand: the mod sprint-jumps and, while airborne,
places the block under your predicted feet position. Rotation is silent: only the movement packets carry it,
your camera and movement direction stay put.

Keybind: "Toggle Telly" in Options > Controls (default G, rebindable). Commands: `/telly` (toggle), `/telly speed <deg/tick>`, `/telly tolerance <deg>`, `/telly airdelay <ticks>`.

## Build
1. `gradle.properties` ships with Loom 1.14-SNAPSHOT, Loader 0.18.3, Fabric API 0.140.2+1.21.11 (taken from another 1.21.11 mod, not confirmed newest). Update from https://fabricmc.net/develop/template/ if needed.
2. Add a Gradle wrapper (`gradle wrapper`, or copy it from the Fabric template), then `./gradlew build`.
3. Jar lands in `build/libs/`.

## Unverified (never compiled or run by the author)
- Keybind API on 1.21.11: `KeyMapping.Category.register`, `Identifier.fromNamespaceAndPath` (1.21.11 renamed ResourceLocation, not confirmed), `KeyMapping.consumeClick`.
- Mojang-mapped names against 1.21.11: `LocalPlayer.sendPosition`, `MultiPlayerGameMode.useItemOn`, `InteractionResult.consumesAction`, `Direction.getStepX/Y/Z`.
- Tuning defaults in `TellyConfig` are uncalibrated.

## Publishing to GitHub
```
git init -b main
git add .
git commit -m "Initial commit"
git remote add origin https://github.com/<you>/telly.git
git push -u origin main
# release: git tag v0.1.0 && git push origin v0.1.0  (release.yml attaches the jar)
```
Before pushing: put your name in `LICENSE`, and commit a Gradle wrapper
(`gradle wrapper`) so CI uses a pinned Gradle instead of the runner's.
