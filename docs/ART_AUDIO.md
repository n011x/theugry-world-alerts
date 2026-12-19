# HUD, пиктограммы и звук — v0.4

Главный контракт — [APPROVED_SPEC](APPROVED_SPEC.md). Дизайн изображения и анимационная подача видео согласованы. PNG/OGG runtime resources ещё не готовы; генерация нового концепта не требуется.

## Подготовка runtime ассетов
| Ассет | Формат | Задача |
|---|---|---|
| Рамка/фон | нативный GUI renderer или прозрачный PNG с 9-slice | тонкая пиксельная рамка, угловые акценты, translucent charcoal-plum; не растягивать углы при раскрытии |
| Emblem Maleficent | PNG RGBA, чистый 32×32 / 64×64 master | симметричный лунный нимб и ромб ядра; читаемость при реальных малых размерах; no background |
| Emblem glow (опционально) | PNG RGBA или alpha tint | мягкая фиолетовая подсветка только в reveal; не blur всего HUD |
| Текст | Minecraft font/текущая совместимая THEUGRY font, locale keys | параметры из APPROVED_SPEC, не растрировать |
| Shared boss awaken | чистый оригинальный OGG Vorbis, local resource | one-shot, non-positional, без loop, ambience/шагов/чата; точные настройки по подтверждённому API |

Пути: по фактическому namespace и resource structure; предлагаемый `assets/theugry_world_alerts/textures/gui/bosses/maleficent.png`, `assets/theugry_world_alerts/sounds/boss_awaken.ogg`, `sounds.json`, `lang/ru_ru.json`, `lang/en_us.json`. Не копировать WEBP/MP4 как ресурсы, не «запекать» изображение. Рендер должен использовать real GUI scale, метрики шрифта, scissor/clipping, фиксированный anchor, easing без overshoot. Никаких fullscreen VFX, новых world particles, screen-shake и input intercept. Уважать existing shaders/UI/accessibility.

## Аудио
Финальный ролик содержит одобренный звуковой ориентир. Прослушать отдельно, отметить границы события и шумы. Сначала проверить, можно ли аккуратно выделить чистый cue из исходной дорожки и есть ли право использовать его как распространяемый ассет. Если нет — синтезировать/сгенерировать оригинальный short one-shot по тому же характеру; не переносить всю дорожку игры. Один общий звук на все boss spawn profiles, не уникальный для Малефисенты. Предложенная стартовая настройка из v0.3: 2–3 s, мягкая атака 150–250 ms, фундамент ~55–90 Hz и слышимые гармоники, gain 0.35; это ориентиры, не измерения approved audio. Сверить слухом, без форсирования громкости и клиппинга. Учесть master/category и client mute, без ducking. Старт ровно один раз при открытии, отсутствует второй звук при chat delivery/close/reconnect.

## Если нужно сгенерировать чистые ассеты (не новые видео)
**Icon prompt (English):** Create an original isolated 64x64 RGBA pixel-art arcane emblem for THEUGRY, closely following the approved still's visual language: four lunar crescents evenly placed around a thin segmented circular halo, a central diamond, restrained silver lavender highlights. Crisp readable silhouette at 16–32 pixels, transparent background, no text, no forest, no UI panel, no extra ornament. Keep geometry symmetrical and use consistent pixel line weight.
**Audio brief (English):** Create a clean original non-positional fantasy RPG world-boss awakening notification cue, matching the mood and rhythm of the approved video reference, a single controlled ominous magical synth hit with subtle harmonics and smooth decay, audible on small speakers, no ambience, dialogue, footsteps, melody from any existing work, repeated hit or loop. Render a dry high-quality isolated master and convert to OGG Vorbis for validated Minecraft resources.
Рамку предпочтительно воспроизвести программно/9-slice из чистой оригинальной геометрии; генерация изображения не обязательна. До релиза проверить лицензии, атрибуцию, права распространения, качество и соответствие референсам; записать происхождение ассетов.
