# Allay Regen Fix

Fixes [MC-278599](https://bugs.mojang.com/browse/MC-278599) / [MC-274139](https://bugs.mojang.com/browse/MC-274139): Allays no longer die on lit campfires or underwater after chunk unload/reload cycles, while keeping Infestation (silverfish) farms 100% vanilla-compatible.

* **Loaders:** Fabric, Quilt (uses Fabric JARs), Forge, NeoForge (`1.20.1` uses the `1.20.1-forge` JAR; `1.20.4+` has dedicated NeoForge JARs) — **zero external dependencies** (no Fabric API required)
* **Supported versions:** Minecraft `1.19.2` – `26.4.1` (28 builds in `dist/`, verified across 44 live production servers covering all 4 loaders)
* **Environment:** Server-side (`*` — works server-only in multiplayer and out of the box in Singleplayer / LAN)
* **License:** MIT
* **Support / Donate:** [Lava.top](https://app.lava.top/en/mixaold1337?tabId=donate)

See [MODRINTH.md](MODRINTH.md) for full details, build matrix, and technical breakdown.
