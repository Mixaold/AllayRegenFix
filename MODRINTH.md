# Allay Regen Fix — для выкладки на Modrinth / CurseForge

**v1.1.0 · 28 JAR в `dist/`.** [Матрица сборок](stonecutter.properties.toml) · [Установка](README.md). Поля формы не копировать в описание.

---

Это шаблон для v1.1.0. [Выбор файла](VERSIONS.md) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/allay-regen-fix). Указывай только загрузчики и версии фактически загруженных файлов.

# ЧАСТЬ 1. Поля формы (не часть описания)

| Поле | Значение |
|---|---|
| **Name** | Allay Regen Fix |
| **Slug** | `allay-regen-fix` |
| **Summary** | Keeps Allays from losing health each time their chunk reloads on a regular campfire or underwater. Infestation farms still work. |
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

An Allay on a regular campfire or underwater can lose a little health each time you leave the area and come back. After enough trips, you may find the Allay gone.

The mod keeps healing and damage in sync when the chunk reloads. Campfires still deal damage, so Infestation farms keep producing silverfish. Soul campfires, lava and attacks can still kill the Allay.

**Multiplayer:** install on the server. Players can join without the mod. For singleplayer or LAN, install it on the computer hosting the world. No configuration or Fabric API required.

Download one JAR for your Minecraft version and loader. Put it in `mods`. Quilt uses the Fabric file. On NeoForge 1.20.1 use the Forge file.

# ЧАСТЬ 3. Описание (Русский)

Если тихоня стоит на обычном костре или под водой, он может терять понемногу здоровья каждый раз, когда ты уходишь далеко и возвращаешься. Так со временем можно потерять всех тихонь на ферме.

Мод сохраняет ритм лечения и урона при повторной загрузке чанка. Костёр по-прежнему наносит урон, поэтому на ферме с эффектом «Заражение» продолжают появляться чешуйницы. Костёр душ, лава и удары всё ещё могут убить тихоню.

**На сервере** мод нужен только хосту. В одиночной игре или по локальной сети поставь его туда, где открыт мир. Настраивать ничего не нужно. Fabric API не требуется.

Выбери один файл под свою версию Minecraft и загрузчик. Положи его в папку `mods`. Для Quilt бери файл Fabric, для NeoForge 1.20.1 — файл Forge.

Support / Поддержать · [Lava.top](https://app.lava.top/en/mixaold1337?tabId=donate)
