# THEUGRY World Alerts

Статус: **v0.1.0 — standalone NeoForge 1.21.1 мод реализован, собран (`./gradlew clean build`), проверен юнит-тестами и запуском dedicated server; готов к передаче на staging и подключению producer hook в `theugry-maleficent`.**

Независимый мод атмосферных мировых оповещений для RPG-экосистемы THEUGRY. Когда мировой босс действительно пробуждается, игрок видит компактный анимированный HUD-баннер, слышит узнаваемый магический сигнал и получает одну системную строку в существующем чате. Не отвлекает от боя, не блокирует обзор и помогает игрокам вовремя объединиться для PvE. Первый профиль — естественное появление Малифисенты; следующие боссы получают свои пиктограммы, но используют общий стиль и звук.

![Утверждённый статичный HUD](art/references/world-alert-approved.webp)

**[Финальный видео-референс (MP4, 8 с, со звуком)](art/references/world-alert-approved.mp4)** · [Приоритет референсов и контрольные точки](art/references/README.md)

## Сборка и установка в THEUGRY (для релиз-агента)

Мод **уже реализован** (переписывать с нуля не нужно).

- **Стек:** Minecraft `1.21.1`, NeoForge `21.1.268`, Java `21`, `net.neoforged.moddev 2.0.78`.
- **Сторона установки:** `BOTH` (**клиент + dedicated server**). Не требует GeckoLib и не добавляет новых назначений клавиш (controls).
- **Команда сборки:**
  ```bash
  ./gradlew clean build
  ```
  Артефакт: `build/libs/theugry_world_alerts-0.1.0.jar` (проверенный SHA-256: `b86dd693229c324c283067c25d463f9121d8b25cc2d7222ad4c4065032397b83`).
- **Проверка на staging (с THEUGRY Guard и клиентом):**
  - `/worldalerts status` — статус реестра, дедупа и чата (`theugry_system_message`).
  - `/worldalerts preview` — безопасный предпросмотр HUD, звука `boss_awaken` и системной строки чата **только для вызвавшего оператора** (босса не спавнит).
- **Установка и откат:** включать JAR в оба профиля (клиент + сервер) строго через штатный release pipeline `theugry/theugry` (`common/RELEASE_METHODOLOGY.md`, staging first, без прямого SSH). Для отката достаточно убрать JAR из обоих профилей — мир, чат и боссы не затрагиваются.
- **Интеграция с `theugry-maleficent`:** опциональный вызов со стороны босса через `WorldAlertsApi.publishNaturalBossSpawn(server, WorldAlertRegistry.MALEFICENT_SPAWN_ID, encounterId)`. Подробнее — [docs/BUILD.md](docs/BUILD.md).

## Scope

- Первый producer: [THEUGRY Maleficent](https://github.com/n011x/theugry-maleficent); жизненный цикл босса не принадлежит World Alerts.
- Один подтверждённый естественный spawn → один event ID → один HUD, один общий SFX, одна системная строка в существующем чате THEUGRY (`ServerPlayer.sendSystemMessage(Component, false)`, сверено с `guard/Chat.java`). Без координат, повторов при reload/reconnect, новых функций спавна и замены чата.
- Runtime-ассеты (`maleficent.png`, `boss_awaken.ogg`, `sounds.json`, `ru_ru.json`, `en_us.json`) уже лежат в `src/main/resources/assets/theugry_world_alerts/`. Материалы `art/references/` — только документационные и в JAR не попадают.

Дополнительно: [продукт](docs/PRODUCT.md) · [исследование](docs/RESEARCH.md) · [история Flow-промптов](docs/FLOW_PROMPTS.md) · [дизайн-профиль JSON](design/maleficent_spawn.draft.json) · [changelog](CHANGELOG.md).
