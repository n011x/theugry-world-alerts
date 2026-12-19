# Инструкции по сборке и внедрению (проект, не выполнено)

В текущем состоянии в репозитории нет Gradle wrapper, src, JAR или установленного dev-сервера. Команды ниже — последовательность для агента после создания и сверки проекта, не утверждение успешной сборки. Не добавлять фиктивную build system или запускать случайный шаблон.

## A. Preflight
- Клонировать репозиторий обычным Git, проверить branch/status, прочитать AGENTS и CODEX_HANDOFF.
- Сверить Java toolchain, NeoForge loader / Minecraft / mappings, совместимость модпака, Gradle/JDK с фактическими манифестами. Зафиксировать версии и source revision/атрибуцию. При доступе прочитать существующие THEUGRY common/studio/team release rules.
- Убедиться, что companion boss и custom chat доступны; запросить конкретный недостающий доступ, если нет. Не хранить токены в репозитории.

## B. Standalone dev build
1. Инициализировать независимый module по уже проверенному шаблону точного стека (указанный target: 1.21.1 / 21.1.268 / Java 21). Добавить Gradle wrapper с проверенным происхождением, Gradle config, metadata mod, разделение common/client. Предложенный mod ID/namespace: theugry_world_alerts (подтвердить соглашения команды).
2. Реализовать минимальную registry, operator-only preview, bounded validated S2C transport, dedup, UI animation controller, audio, localization. Создать production assets; dev-placeholder пометить и заменить перед release.
3. Подключить actual chat adapter и producer через явный контракт. Не добавлять зависимости без необходимости.
4. С wrapper и JDK 21: `./gradlew --version`, `./gradlew tasks`, `./gradlew clean build` (Windows: gradlew.bat). Использовать реальные dev-задачи из tasks; `runClient` / `runServer` — примеры типовых названий, подтвердить их в созданном билде. Не придумывать готовые API/команды и пути.
5. Проверить JAR в фактическом build output (обычно build/libs), состав и отсутствие reference media, hash через sha256sum / platform equivalent; зафиксировать точный filename, версия, SHA-256, mod dependencies. Проверить клиент и dedicated server, отсутствие client classloading на dedicated.

## C. Test / staging gate
- Operator preview одному согласованному игроку, без entity spawn и глобального оповещения обычным игроком. Сверить layout/motion/SFX с обоими референсами; 16:9, ultrawide, GUI scale, hud hidden, bossbar, chat.
- Тестовое окружение с matching client + server profiles, фактическим custom chat и Maleficent. Подтвердить natural encounter event, 2+ игрока в разных измерениях, дубли producer, chunk reload, restart, late join, mute, menu, disconnect. Проверить отсутствие повторов, rate limits, валидность входящего payload.
- Зафиксировать мини-запись UI и лог результатов по ACCEPTANCE. Выполнить минимально необходимые проверки, без тестового разрастания. Нагрузку сравнить на том же staging: отсутствие постоянного сканирования/пакетов и существенного регресса TPS/MSPT/FPS.
- Установку/обновление профилей выполнять через командный release process с резервным копированием, release manifest и rollback. Не менять production, не SSH. При несовместимости отключить producer/profile и откатить мод с клиента/сервера согласованно. Босс и мир должны продолжить работать.

## D. Релиз
Сообщить точные команды и результаты, hash артефакта, версии/совместимость, список runtime ресурсов и происхождение. Если чего-то нет — статус not run/blocked, а не «готово». Все media референсы уже в Git; дополнительная генерация концепт-видео не блокирует разработку.
