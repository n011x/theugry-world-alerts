# Changelog

## 0.1.0 — 2026-12-19
- Реализован независимый client+server мод `theugry_world_alerts` (`com.theugry.worldalerts`) под подтверждённый стек THEUGRY: Minecraft `1.21.1`, NeoForge `21.1.268`, Java `21`, `net.neoforged.moddev 2.0.78`.
- Серверная часть: публичный API v1 (`WorldAlertsApi`), allowlist-реестр (`WorldAlertRegistry` с профилем `maleficent_spawn`), персистентный дедуп в `SavedData` (`WorldAlertDedupData`, 10 игровых дней / лимит записей), rate limiting, операторская команда `/worldalerts preview|status` и проверенный маршрут доставки в THEUGRY chat (`TheugryChatAdapter` через `ServerPlayer.sendSystemMessage(Component, false)`, сверено с `theugry/guard/Chat.java` и `ChatDelivery.java`).
- Сетевой протокол: версионированный ограниченный S2C payload `theugry_world_alerts:world_alert` (v1, `optional`), без координат, произвольного текста и C2S-рассылки.
- Клиентская часть (`Dist.CLIENT`): верхний HUD-баннер (`WorldAlertHudLayer`) с симметричным раскрытием/сворачиванием (`0.6s / 4.0s / 1.0s`), scissor-клиппингом без растяжения шрифта, `reducedMotion`, отсрочкой в открытых меню (до 8 с), очередью (до 3, TTL 10 с), уважением F1 и `WorldAlertSoundPlayer` (`SoundSource.MASTER`, non-positional, не конфликтует с `theugry_music`).
- Созданы оригинальные runtime-ассеты: `maleficent.png` (64×64 RGBA), `boss_awaken.ogg` (2.65 с, 48 кГц стерео Vorbis), `sounds.json`, локализации `ru_ru.json` и `en_us.json`.
- Проверки: `./gradlew clean build` (JUnit 5 тесты ядра — pass), аудит содержимого `theugry_world_alerts-0.1.0.jar` (отсутствуют reference MP4/WEBP), smoke-тест dedicated server (`Done (0.377s)`, 0 ошибок client classloading).

## 0.4-design — 2026-12-19
- Зафиксированы утверждённые финальные WEBP и MP4 (с аудиодорожкой), added reference provenance/checksums, приоритет статичного кадра для layout и видео для motion/audio.
- Введён APPROVED_SPEC с запретом двойного уведомления; обновлены продукт, HUD, chat acceptance и design profile. Добавлены BUILD и полный CODEX_HANDOFF. Код, JAR, runtime PNG/OGG и staging пока не выполнены.

## 0.3-design — 2026-12-19
- First Flow still reviewed; compact upper-center HUD about half previous width/height, fixed anchor and readable text; preserved 0.6/4/1 s.
- Required existing THEUGRY chat adapter: exactly one localized server system message per event, no duplicate delivery or sound, audit actual chat pre-code. Updated Flow prompts, config and acceptance. Integration not implemented/tested.

## 0.2-design — 2026-12-19
- Зафиксированы единый SFX всех боссов, уникальные arcane icons, translucent rounded unfolding HUD и Flow prompts. Код и готовые ассеты ещё не созданы.

## 0.1-design — 2026-12-19
- World Alerts concept, source research, rules, HUD/audio, integration contract, rollout and acceptance.
- Mod code, sound, build, install and tests remain pending.
