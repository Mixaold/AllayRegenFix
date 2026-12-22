# Allay Regen Fix

Fixes [MC-278599](https://bugs.mojang.com/browse/MC-278599) / [MC-274139](https://bugs.mojang.com/browse/MC-274139): Allays no longer die on lit campfires or underwater after chunk unload/reload cycles, while keeping Infestation (silverfish) farms 100% vanilla-compatible.

* **Loader:** Fabric (`fabricloader` only — no Fabric API required)
* **Supported versions:** Minecraft `1.21` – `26.4.1` (7 builds in `dist/`, verified on 12 live headless dedicated servers)
* **Environment:** Server-side (`*` — works server-only in multiplayer and out of the box in Singleplayer / LAN)
* **License:** MIT

See [MODRINTH.md](MODRINTH.md) for full details and technical breakdown.
