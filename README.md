# THEUGRY World Alerts

Статус: **v0.1.0 — standalone NeoForge 1.21.1 мод реализован, собран (`./gradlew clean build`), проверен юнит-тестами и запуском dedicated server; готов к передаче на staging и подключению producer hook в `theugry-maleficent`.**

Независимый мод атмосферных мировых оповещений для RPG-экосистемы THEUGRY. Когда мировой босс действительно пробуждается, игрок видит компактный анимированный HUD-баннер, слышит узнаваемый магический сигнал и получает одну системную строку в существующем чате. Не отвлекает от боя, не блокирует обзор и помогает игрокам вовремя объединиться для PvE. Первый профиль — естественное появление Малифисенты; следующие боссы получают свои пиктограммы, но используют общий стиль и звук.

![Утверждённый статичный HUD](art/references/world-alert-approved.webp)

**[Финальный видео-референс (MP4, 8 с, со звуком)](art/references/world-alert-approved.mp4)** · [Приоритет референсов и контрольные точки](art/references/README.md)

## Начало работы с агентом

1. Прочитай [AGENTS.md](AGENTS.md) и [CODEX_HANDOFF.md](CODEX_HANDOFF.md) — самодостаточное задание.
2. Изучи [финальную спецификацию v0.4](docs/APPROVED_SPEC.md), [архитектуру](docs/ARCHITECTURE.md), [интеграцию](docs/INTEGRATION.md), [HUD и звук](docs/ART_AUDIO.md).
3. Сверь фактический стек сервера, манифест и THEUGRY custom chat. Используй [инструкции сборки](docs/BUILD.md), [критерии готовности](docs/ACCEPTANCE.md) и [roadmap](ROADMAP.md).
4. Реализуй мод и проверь локально/на staging; рабочую инфраструктуру не меняй без разрешения.

## Scope

- Первый producer: [THEUGRY Maleficent](https://github.com/n011x/theugry-maleficent), при доступе к нему; его жизненный цикл не принадлежит World Alerts.
- Стек по имеющейся документации: Minecraft Java 1.21.1, NeoForge 21.1.268, Java 21, клиент + dedicated server; Sodium/Iris. Сверить с действующим манифестом перед кодом. GeckoLib не требуется для HUD.
- Один подтверждённый естественный spawn → один event ID → один HUD, один общий SFX, одна системная строка на получателя. Без координат, повторов при reload/reconnect, новых функций спавна и замены чата.
- Материалы art/references — демонстрационные, не runtime. Готовые PNG/OGG и mod JAR ещё надо подготовить; новые концепт-генерации не обязательны.

Дополнительно: [продукт](docs/PRODUCT.md) · [исследование](docs/RESEARCH.md) · [история Flow-промптов](docs/FLOW_PROMPTS.md) · [дизайн-профиль JSON](design/maleficent_spawn.draft.json) · [changelog](CHANGELOG.md).
