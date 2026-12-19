# Правила World Alerts
- Читай README, docs и ROADMAP; соблюдай требования THEUGRY common/AGENTS.md, RELEASE_METHODOLOGY.md, актуальный stack. Не менять сервер/Guard/моды клиента без согласования. Прямой SSH запрещён.
- Мод независим от конкретных боссов; профиль события Maleficent — единственный активный MVP; расширяемость registry/profile, без лишних features. Spawn принадлежит боссу, HUD и звук принадлежат World Alerts, никакого дублирования.
- Сервер авторитетен: producer принимает только подтверждённое игровое событие; клиент не может инициировать global broadcast. Не сканировать все entity каждый тик, не читать чат для поиска босса, не использовать generic EntityJoin как самодостаточный триггер (chunk load).
- Не создавать alert до успешной регистрации естественного encounter; dedup по event ID, restart/load/teleport не новые встречи, одно сообщение и один звук на событие.
- Клиентские классы не загружать на dedicated; payload versioned, ограниченный, whitelisted; входящие данные валидировать. Текст локализовать, не принимать произвольные URL/команды/аудиофайлы.
- UI заметный, но ненавязчивый, без блокировки управления, без screen shake и flash. Уважать настройки громкости/доступности/скрытия HUD; никакой forced volume.
- Не раскрывать координаты, имена игроков, служебные данные или секреты. Не кастовать чужие моды или менять их конфиги по умолчанию.
- Исследовать лицензии и исходники перед заимствованием; при переиспользовании MIT кода сохранить notice; ARR — лишь функциональная референция, не копирование. Не приписывать себе чужое. Не брать чужие SFX, создать оригинальные.
- Сохранять версионность API/release. Файлы дизайна не являются runtime config. Публикация и установка по регламенту команды; сначала staging.
- Общий boss-awakening SFX для всех боссов; уникальная минимальная arcane иконка на профиль. Полупрозрачный округлый контейнер: раскрытие от центра 0.6s, hold 4s, сворачивание к центру 1s; glyphs не растягивать. Reduced motion: fade-only. Не менять архитектуру broadcast.

- v0.3: top-center compact HUD X .5 / Y .16, width 26–30% target, never animate down to crosshair; responsive GUI size. One chat system message on same confirmed event ID via existing THEUGRY chat's verified public route, no chat parser, no duplicate fallback/route, no fake player, no extra event/sound. Check actual deployed chat module before code; no browser Git operations; no server edits until authorized.
