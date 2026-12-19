# Исследование решений — 19.12.2026
Цель: спроектировать минимум, который совместим с NeoForge 21.1.268 и не дублирует существующие модули THEUGRY. Репозитории/страницы проверены веб-поиском; исходники целиком не импортированы, интеграционный тест не сделан.

| Кандидат | Подтверждено | Решение |
|---|---|---|
| [HowToGuide](https://www.curseforge.com/minecraft/mc-mods/howtoguide) / [исходник ветки 1.21.1](https://github.com/KevzCz/How-To-Guide/blob/1.21.1-arch/gradle.properties) | MIT по CurseForge, NeoForge/Fabric 1.21.1; клиент-сервер, настраиваемые анимированные уведомления; ветка указывает Architectury, NeoForge 21.1.215 | лучший reusable reference; изучить LICENSE и конкретный snapshot, использовать только нужные небольшие MIT-паттерны с attribution, если это экономит работу. Не тянуть весь Framework/Architectury ради 1 типа |
| [AlertMod wiki](https://github-wiki-see.page/m/Ribeiro-73/alertmod/wiki/Getting-Started) | 1.21.1, NeoForge 21.1.235+, Java 21, client/server, пакеты, центральный баннер и звук, операторский запуск | близкое UX/transport решение, но license/source не подтверждены; не копировать до проверки |
| [Announce Message](https://www.curseforge.com/minecraft/mc-mods/announce-message) | NeoForge 1.21.1, command/title/sound; All Rights Reserved | референс функциональности, не код. Нет подтверждённого автоматического spawn hook и нужного кастомного звука |
| [Bubble Anyway](https://www.curseforge.com/minecraft/mc-mods/bubble-anyway) | API уведомлений из других модов, заявлен NeoForge 1.21.1 | проверить API/лицензию и зависимость, если всплывёт необходимость. Не импортировать по умолчанию |
| [ADVERSARY FELLED](https://modrinth.com/mod/adversary-felled) | уведомления о победе над боссом, 1.21/1.21.1 | визуальная идея, не spawn events |
| [Fancy Notify](https://modrinth.com/mod/UTX2b9kL) | клиентский overhaul toasts, 1.21.1 NeoForge, заявлена MIT | не заменять весь toast pipeline THEUGRY ради one-shot центра |

## Выбор
Небольшой native NeoForge мод, HUD + sound локально, server event → versioned payload. Адаптировать подтверждённые полезные паттерны HowToGuide после проверки лицензии/точной ветки, не подключать лишних зависимостей. Не обещать уже портированный код. Простой title/sound fallback — только при осознанном решении, vanilla title не даёт точного размещения и оформления. Не использовать произвольный чат и повторное создание entity.

## Источники нужной версии
- [NeoForge networking 1.21.1](https://github.com/neoforged/Documentation/blob/main/versioned_docs/version-1.21.1/networking/index.md): RegisterPayloadHandlersEvent.
- [NeoForge 1.21.1 RegisterGuiLayersEvent javadoc](https://lexxie.dev/neoforge/1.21.1/net/neoforged/neoforge/client/event/RegisterGuiLayersEvent.html): registration на логическом клиенте, LayeredDraw.Layer; сверить exact build.
- [NeoForge sounds 1.21.1](https://github.com/neoforged/Documentation/blob/main/versioned_docs/version-1.21.1/resources/client/sounds.md): SoundEvent/resource .ogg / sounds.json.
- Реальный target THEUGRY: [studio](https://gitlab.zvenir.tech/theugry/studio), [main](https://gitlab.zvenir.tech/theugry/theugry), [common](https://gitlab.zvenir.tech/theugry/common).

Перед реализацией сверить exact NeoForge artifacts/mappings, source/attribution HowToGuide, реальный THEUGRY modlist, возможные конфликтующие HUD/music mods, лицензии и зависимости. Не копировать готовые визуальные или аудио материалы других проектов.