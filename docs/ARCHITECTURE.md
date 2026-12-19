# Architecture / contract (proposal, v0.4)
Визуальные параметры и приоритет медиа: [APPROVED_SPEC](APPROVED_SPEC.md).
Mod ID proposed: theugry_world_alerts; independent build/client+server. Stack 1.21.1, NeoForge 21.1.268, Java 21. No GeckoLib or Architectury needed by default.

## Ownership
Boss mod owns lifecycle, verified spawn and encounter UUID; World Alerts owns event catalog, delivery, HUD and audio. One-direction optional integration boss → alerts, no classloading link from alerts to boss. If alerts absent, boss runs normally, one bounded diagnostic (no crash; no coordinate leak); required together in THEUGRY profile after approval. Avoid hard dependency unless team decides otherwise. Choose explicit server API or an InterModComms/public event adapter after inspecting exact NeoForge. API signature is design contract, not Java ready-to-use.

## Logical API v1
publishWorldEvent(eventId: UUID, eventType: resource key, encounterId: UUID, origin: confirmed natural spawn).
For MVP eventType theugry_world_alerts:maleficent_spawn. Deterministic stable event ID derived from encounter + type, producer persists announcement marker/encounter and transaction after successful registration. If server restarts at send boundary, prefer suppression over replay; no false claim of exactly-once delivery. Consumer keeps bounded/persisted event dedup across restart (e.g. 10 game days + bounded max IDs with expiry; producer guard is source of truth). Do not depend on EntityJoin because chunk load/restart may create duplicate. No packets from client authorizing notifications. Dedupe on client per event ID + short TTL, clear transient UI on disconnect, do not replay for late joins.

## Pipeline
1. Successful spawn and durable encounter identity (natural, approved region).
2. Safe producer invoke only once — persist announced marker; crash in tiny window can miss alert, never duplicate on reload. Server publish validates allowlisted type, active/authorized producer, event freshness, duplicate/rate limit. Does not spawn entities.
3. Send one bounded play-to-client payload to each online connected compatible player across dimensions; no position/dimension coordinate needed. Schema: protocol=1, eventId, eventType, time/TTL, approved theme ID optional; text, sound, style selected by client catalog and locale. No unbounded text, code, URL, or raw audio. Enforce limits at codec + handler.
4. Client registration via verified RegisterPayloadHandlersEvent, dispatch onto proper client executor; queue state (3 entries max + TTL), renderer via RegisterGuiLayersEvent, local sound on same start, no distance attenuation. Actual method/class names verify against exact 21.1.268. Dedicated server must not reference client class at initialization.
5. HUD fade, clear on expiry or disconnect. Packet once per event; no tick packets, no world/entity scan. Rate limit per profile natural events plus admin preview separate permissions/throttle.

## Structure (future)
src/main/java/.../worldalerts/{registry,server,api,network,config,client/{hud,audio}}
src/main/resources/assets/theugry_world_alerts/{lang, textures/gui, sounds, sounds.json}
design/ is NOT runtime assets. Theme catalog allowlist, no remote assets or scripting. Local language keys, bounded dimensions/title width, title and subtitle.
Client preference persists, master volume respected, sound channel selected with music mod compatibility. Standard vanilla GUI scale. No keys/critical data or release artifact inside repo. No implementation yet.
## v0.2 visual catalog
Профиль boss spawn содержит уникальный локальный icon key и локализованные строки; все boss spawn profiles используют один shared cue boss_awaken. HUD renderer раскрывает/сворачивает rounded translucent clip по нормализованному времени, текст и icon неизменного размера; reduced motion fade-only. Никаких новых сетевых полей, звукового файла в payload или отдельных звуков на каждого босса.

## v0.4 compact HUD + existing chat adapter
Server event fanout: validate/dedup once → bounded HUD/SFX payload to compatible online players AND same eventId to existing THEUGRY chat's supported system/world-event API (one system message per eligible connected player, no coords). No chat polling/parsing, no client injection, no separate boss rebroadcast. No duplicated native fallback + chat adapter; only choose one verified delivery path. Fallback via vanilla system message only if team verifies compatible with actual custom chat/visibility and permissions; otherwise disable chat route with bounded diagnostic and keep HUD/SFX. Chat integration must be reviewed with actual chat repository and its public API, no invented types or mixins. Upper HUD center X=.5, top inset usually ~2.5–4% viewport height, width ~38–40% and height ~10–11% as visual target, responsive bounds from actual GUI scale / safe area; video supports lower upper-screen slot when crowded. No animating Y, no stretch text, one visual instance only. Shared cue exactly once on HUD start, chat route not a sound trigger. Distinct delivery status metrics; bounded dedup keyed event id, chat failures do not retry/broadcast repeatedly. No extra per-tick scans; localized key with approved arguments, server-side route, respect chat visibility filters. Chat adapter remains optional at compile/runtime until verified.
