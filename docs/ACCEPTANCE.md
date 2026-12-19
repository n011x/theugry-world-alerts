# Acceptance (not run)
- One actual natural spawn → exactly one HUD and one sound for each connected compatible player; one payload per recipient, including across dimensions.
- No alerts on spawn failed, chunk reload, duplicate trigger, teleport, phase/rage, saved entity load, restart, late join, dev spawn by default.
- Session changes during display do not replay or leave overlay. Dedupe, bounded queue/TTL and rate limit; client spoof packets cannot trigger broadcast.
- Layout center X, about 40% Y, all GUI scales, 16:9/ultrawide, text ru/en, subtitle legible on light/dark scenes. No input interception, no chat clutter, F1 respected, inventory/GUI handling predictable, no obstruction of bossbar/other mods.
- Sound exactly once, quiet, no jumpscare, master/category/client mute respected; works on laptop speakers and headphone mix; reduced motion. Test without/with Iris & existing THEUGRY music. 
- Dedicated server starts without client classes; boss without optional alerts runs; paired profile sends correctly, unsupported/mismatched client behavior documented. No new world data in packets.
- Staging only; release artifacts and rollback per common. Test preview access denied normal player; operator preview scoped unless explicitly permitted.
- При добавлении второго тестового профиля обе карточки используют один общий SFX, но разные локальные иконки; при любом GUI scale текст не растягивается, контейнер симметрично раскрывается/сворачивается ровно 0.6/4/1 s. Reduced motion fade-only. Проверка прозрачности, контраста и читаемости 16–32px icon.
