# THEUGRY World Alerts
Статус: проектная спецификация v0.1. Кода/JAR/звука ещё нет.
Независимый NeoForge мод для атмосферных глобальных оповещений о фактических событиях мира. Первый producer — [Малифисента](https://github.com/n011x/theugry-maleficent), первое событие — её естественное появление. Не менеджер спавна и не мод чата. Для DEVELOPMENT предусмотрен только операторский preview без создания босса.
Target: Minecraft Java 1.21.1, NeoForge 21.1.268, Java 21, клиент и выделенный сервер. Sodium/Iris совместимость; не требует GeckoLib. Фактический манифест THEUGRY сверить до кода.

## Уведомление
«Малифисента пробудилась»
«Искажение пространства в магическом лесу.»
В верхней части экрана по горизонтальному центру, компактный размер ~26–30% ширины, мягкий фиолетово-серебряный акцент, полупрозрачный округлый контейнер (раскрытие 0.6s / показ 4s / сворачивание 1s), уникальная арканная иконка босса и единый тихий низкочастотный синтовый сигнал для всех боссов. Один раз на фактическое естественное появление, всем онлайн-игрокам; координаты не передавать. Одновременно одна системная строка в действующем THEUGRY чате, совместимость ещё проверить по реальному модулю. Предложенная формулировка и тайминги — draft.

## Документы
- [RULES / AGENTS](AGENTS.md)
- [PRODUCT](docs/PRODUCT.md)
- [Research](docs/RESEARCH.md)
- [Architecture / protocol](docs/ARCHITECTURE.md)
- [HUD / audio](docs/ART_AUDIO.md)
- [Google Flow prompts](docs/FLOW_PROMPTS.md)
- [Integration](docs/INTEGRATION.md)
- [Acceptance](docs/ACCEPTANCE.md)
- [Roadmap / task](ROADMAP.md)
- [Draft event profile](design/maleficent_spawn.draft.json)
- [Codex handoff](CODEX_HANDOFF.md)

Источник правды для THEUGRY — GitLab common, studio, основной проект; репо отдельный, не производственный деплой.

[Первый UI reference](art/references/notification-flow-v1.webp) — крупный дизайн до правок, не целевой размер. [Flow prompt v0.3](docs/FLOW_PROMPTS.md) — уменьшение и верхний anchor.
