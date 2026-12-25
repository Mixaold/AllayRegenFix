# Allay Regen Fix — для выкладки на Modrinth / CurseForge

---

# ЧАСТЬ 1. Поля формы (не часть описания)

| Поле | Значение |
|---|---|
| **Name** | Allay Regen Fix |
| **Slug** | `allay-regen-fix` |
| **Summary** | Fixes MC-278599: Allays no longer die on campfires or underwater after chunk unload/reload cycles — without breaking Infestation farms. |
| **Type / Loaders** | Mod / Fabric, Quilt, Forge, NeoForge |
| **Game versions** | 1.19.2–26.4.1 (Allay was added in 1.19) |
| **Client side** | **Optional** (Only needed for Singleplayer / LAN) |
| **Server side** | **Required** (Server-only on multiplayer; vanilla clients join freely) |
| **License** | MIT |
| **Categories** | Game Mechanics, Mobs, Utility |

**Зависимости:** Нет (0 сторонних библиотек — **Fabric API / QSL / Architectury не требуются**).
- Для **Quilt** (`1.19.2–26.4.1`) подходят сборки `-fabric.jar`.
- Для **NeoForge 1.20.1** подходит сборка `+1.20.1-forge.jar` (проверено на живом сервере NeoForge `47.1.106`). Для `1.20.4–26.4.1` есть отдельные сборки `-neoforge.jar`.

**Ссылки в форме:** Source code — `https://github.com/Mixaold/AllayRegenFix`, Issue tracker — `https://github.com/Mixaold/AllayRegenFix/issues`. Donation — Lava.top (`https://app.lava.top/en/mixaold1337?tabId=donate`) через «Other».

---
---

# ЧАСТЬ 2. Описание (English)

## Allay Regen Fix

In vanilla Minecraft, Allays trapped on a lit campfire or submerged in water randomly lose health and die whenever their chunk unloads and reloads ([MC-278599](https://bugs.mojang.com/browse/MC-278599), [MC-274139](https://bugs.mojang.com/browse/MC-274139)) — wiping out Infestation / silverfish XP farms and water-based contraptions every time someone walks away or the server restarts.

### Why it happens in vanilla

A regular campfire deals **1.0 HP every 10 ticks (2.0 HP/s)**, drowning deals **2.0 HP every 20 ticks (2.0 HP/s)**, and an Allay regenerates **1.0 HP every 10 ticks (2.0 HP/s)**. Because damage and healing are exactly equal, there is zero margin:

* `Health` and `Air` are saved to chunk NBT.
* `Entity.tickCount` (used by `Allay.aiStep()` for `tickCount % 10 == 0`) and the hurt invulnerability cooldown (`invulnerableTime` / `damageCooldownTime` + `lastHurt`) are **not** saved to NBT.
* Every time the chunk reloads, the regen timer resets back to 10 ticks while the campfire (or low `Air`) hits immediately on tick 1. Each unload/reload silently shaves off 1–2 HP that can never be healed back until the Allay dies.

### What this mod fixes

| Behavior | Vanilla | With Allay Regen Fix |
|---|---|---|
| Campfire + chunk unload/reload | Loses ~1 HP per reload cycle until death | **0 HP drift** across unload/reload cycles |
| Underwater / drowning + chunk unload/reload | Loses 1–2 HP per reload cycle until death | **0 HP drift** across unload/reload cycles |
| Infestation (silverfish) XP farms | Allays die whenever you leave the chunk | **Works 100% as intended** — campfire hits still land every 10 ticks |
| Soul campfires, lava, combat | Allay takes full damage and can still die | **Unchanged** — no artificial immortality |

* Persists the Allay's 10-tick regeneration phase (`allay_regen_fix:regen_ticks`) in NBT instead of relying on unpersisted `Entity.tickCount`.
* Persists the hurt invulnerability cooldown (`allay_regen_fix:damage_cooldown`) and `lastHurt` across chunk unloads.
* Adds a gentle recovery margin (`+0.25 HP` per regen tick) **only** when a damaged Allay is taking regular campfire (`1.0 HP`) or drowning (`2.0 HP`) ticks with no other damage source for 3+ seconds — so pre-existing damage or brief silverfish cramming spikes slowly heal back to 20 HP while combat, soul campfires, lava, and continuous cramming stay strictly vanilla (`2.0 HP/s`).
* Safely recovers pre-existing damaged Allays when first loaded on an existing world.

### Client vs Server

* **Dedicated Server only (recommended for multiplayer):** drop the `.jar` into the server's `mods/` folder. Vanilla clients can join without installing anything.
* **Singleplayer / LAN:** drop the `.jar` into your client's `mods/` folder — works automatically on the integrated server (and friends joining LAN don't need it).
* **Safe on unmodded servers:** if installed on your client while joining a server without this mod, it does nothing client-side and never causes kicks or crashes.

Fabric · Quilt · Forge · NeoForge · Minecraft 1.19.2–26.4.1 · **Zero dependencies (no Fabric API required)**

MIT — use it, fork it, put it in your modpack.

---
---

# ЧАСТЬ 3. Описание (Русский)

## Allay Regen Fix

В ванильном Minecraft эллаи на горящем костре или под водой со временем теряют HP и умирают при выгрузке/загрузке чанков ([MC-278599](https://bugs.mojang.com/browse/MC-278599), [MC-274139](https://bugs.mojang.com/browse/MC-274139)) — из-за чего постоянно дохнут фермы опыта на зелье заражения (чешуйницах) и водные механизмы, стоит игрокам отойти или перезапустить сервер.

### Почему это происходит в ванилле

Обычный костёр наносит **1.0 HP раз в 10 тиков (2.0 HP/с)**, утопление — **2.0 HP раз в 20 тиков (2.0 HP/с)**, а пассивный реген эллая — ровно **1.0 HP раз в 10 тиков (2.0 HP/с)**. Запас прочности равен нулю:

* `Health` и `Air` сохраняются в NBT чанка.
* `Entity.tickCount` (по которому `Allay.aiStep()` считает `tickCount % 10 == 0`) и таймер неуязвимости после удара (`invulnerableTime` / `damageCooldownTime` + `lastHurt`) **не** сохраняются в NBT.
* При каждой загрузке чанка таймер регена сбрасывается на 10 тиков, а костёр (или `Air`) сразу бьёт на 1-м тике. За каждый цикл выгрузки/загрузки эллай безвозвратно теряет 1–2 HP, пока не умрёт.

### Что исправляет мод

* Сохраняет фазу 10-тикового регена эллая в NBT вместо сбрасываемого `Entity.tickCount`.
* Сохраняет `invulnerableTime` / `damageCooldownTime` и `lastHurt` при выгрузке чанка.
* Добавляет мягкий дохил (`+0.25 HP` за тик регена) **только** когда подбитый эллай спокойно сидит на обычном костре (`1.0 HP`) или под водой (`2.0 HP`) без другого урона 3+ секунды — благодаря этому старые раны или кратковременный cramming при спавне чешуйниц постепенно отхиливаются обратно до 20 HP, а бой, костры душ, лава и постоянный cramming остаются строго ванильными (`2.0 HP/с`).
* **Фермы на зелье заражения (Infestation) работают на 100% без изменений** — эллай продолжает получать урон от костра каждые 10 тиков, никакого искусственного бессмертия.
* Костры душ, лава и урон от мобов/игроков работают полностью по-ванильному.

### Клиент и сервер

* **Только сервер (мультиплеер):** просто закинь `.jar` в `mods/` сервера — ванильные клиенты заходят без установки мода.
* **Одиночная игра / LAN:** закинь `.jar` в `mods/` клиента — работает автоматически на встроенном сервере.

Fabric · Quilt · Forge · NeoForge · Minecraft 1.19.2–26.4.1 · **Без зависимостей (Fabric API не требуется)**

Лицензия MIT — пользуйтесь, форкайте, кладите в сборки.
