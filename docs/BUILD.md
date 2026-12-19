# Инструкции по сборке и внедрению (v0.1.0)

Модуль `theugry_world_alerts` собран и проверен под подтверждённый стек THEUGRY (`theugry/theugry` `pack.lock.json`, `theugry/studio`):
- **Minecraft:** `1.21.1`
- **NeoForge:** `21.1.268`
- **ModDevGradle:** `net.neoforged.moddev 2.0.78`
- **Java:** `21` (Eclipse Temurin 21 LTS)
- **Mod ID / Group:** `theugry_world_alerts` / `com.theugry.worldalerts`
- **Артефакт сборки:** `build/libs/theugry_world_alerts-0.1.0.jar` (не коммитится в Git; собирается на CI/staging командой `./gradlew clean build`)
- **Проверенный SHA-256 (19.12.2026):** `b86dd693229c324c283067c25d463f9121d8b25cc2d7222ad4c4065032397b83`

### Команды сборки и проверки
```bash
./gradlew clean build        # компиляция, JUnit 5 тесты, сборка JAR (build/libs/theugry_world_alerts-0.1.0.jar)
./gradlew runServer          # локальный dedicated server (mod загружается без client-классов)
./gradlew runClient          # локальный клиент (проверка HUD через /worldalerts preview)
```

### Контракт интеграции для `theugry-maleficent` (API v1)
После подтверждённого естественного спавна и сохранения `encounterId`:
```java
WorldAlertsApi.publishNaturalBossSpawn(
    server,
    WorldAlertRegistry.MALEFICENT_SPAWN_ID,
    encounterId
);
```

### Аудит THEUGRY custom chat
По исходникам `theugry/guard/Chat.java` и `ChatDelivery.java`: `ChatDelivery` перехватывает только пользовательский чат (`PlayerList.broadcastChatMessage`). Системные уведомления THEUGRY доставляются через `ServerPlayer.sendSystemMessage(Component, false)`. `TheugryChatAdapter` использует ровно этот проверенный маршрут — без дублирования, без имитации игрока и без второго звука.

---

## Регламент проверки и выкладки (staging / release)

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
