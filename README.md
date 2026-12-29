# Allay Regen Fix

**[v1.1.0 · Download by Minecraft version / Скачать под свою версию](VERSIONS.md)** · [Install](#install) · [Установка](#установка) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/allay-regen-fix)

[Русский](#русский)

## About

An Allay on a regular campfire or underwater can lose a little health each time you leave the area and come back. After enough trips, you may find the Allay gone.

The mod keeps healing and damage in sync when the chunk reloads. Campfires still deal damage, so Infestation farms keep producing silverfish. Soul campfires, lava and attacks can still kill the Allay.

**Multiplayer:** install on the server. Players can join without the mod. For singleplayer or LAN, install it on the computer hosting the world. No configuration or Fabric API required.

## Install

[Download one JAR](VERSIONS.md) for your Minecraft version and loader. Put it in `mods`. Quilt uses the Fabric file. On NeoForge 1.20.1 use the Forge file.

---

## Русский

Если тихоня стоит на обычном костре или под водой, он может терять понемногу здоровья каждый раз, когда ты уходишь далеко и возвращаешься. Так со временем можно потерять всех тихонь на ферме.

Мод сохраняет ритм лечения и урона при повторной загрузке чанка. Костёр по-прежнему наносит урон, поэтому на ферме с эффектом «Заражение» продолжают появляться чешуйницы. Костёр душ, лава и удары всё ещё могут убить тихоню.

**На сервере** мод нужен только хосту. В одиночной игре или по локальной сети поставь его туда, где открыт мир. Настраивать ничего не нужно. Fabric API не требуется.

### Установка

[Выбери один файл](VERSIONS.md) под свою версию Minecraft и загрузчик. Положи его в папку `mods`. Для Quilt бери файл Fabric, для NeoForge 1.20.1 — файл Forge.

---

[MC-278599](https://bugs.mojang.com/browse/MC-278599) · [MC-274139](https://bugs.mojang.com/browse/MC-274139) · [Tests](test/)

Support / Поддержать · [Lava.top](https://app.lava.top/en/mixaold1337?tabId=donate)

[MIT](LICENSE)

All supported versions share `main`. [Build targets](settings.gradle.kts) · [Version ranges](stonecutter.properties.toml)
