# P13 — Service-boundary scorecard

## Scoring method and planning assumptions

Score each option from 1 (poor fit) to 5 (strong fit). Every score includes a reason. The score is a design judgement against the stated scenario, not a measured production result.

Planning baseline used to count cost: retain one Spring Boot deployment, one hotel database, one payments database and Redis. Keeping the modular monolith adds no new deployable service. Extracting Notifications would add one service deployment, service health/alerting, network credentials, event-contract compatibility and a separate release process. Extracting Payments would add a separately deployed payment service plus database/network operations and reconciliation. These are relative planning costs, not vendor prices or measured person-day estimates.

## Scorecard

| Quality scenario | Stay one app | Take Payments out | Take Notifications out |
|---|---|---|---|
| S1 Performance | **4** — avoids a network hop for booking orchestration; one process can share memory and connection pools. | **3** — payment call adds a network hop, although payment load can scale separately. | **4** — notification work can scale separately, but current email path is asynchronous already. |
| S2 Availability | **3** — one process failure affects every module, while Redis cache fallback remains available. | **3** — payment outage is isolated but booking completion still depends on payment availability. | **4** — email service outage need not block booking once outbox intent is committed. |
| S3 Consistency | **5** — reservation and outbox writes share one hotel database transaction. | **2** — payment and hotel state cross a service/database boundary and require saga/2PC recovery. | **4** — booking/outbox remains atomic; email delivery is explicitly eventual and deduplicated. |
| S4 Reliability | **4** — existing outbox and Redis stream retry path works without a new deployment boundary. | **3** — durable payment participant helps, but adds distributed recovery and reconciliation. | **5** — notification consumer can be independently restarted/scaled while the outbox remains durable. |
| S5 Modifiability | **4** — explicit module contracts and ownership tests localise email changes. | **3** — payment code is isolated but a remote API/event contract must be versioned. | **5** — independent notification implementation and release become possible after the boundary is exercised. |
| S6 Security / integrity | **4** — one app identity is simpler; module/schema permissions still need least privilege. | **4** — payment data can receive a separate service identity and tighter network access. | **4** — email credentials and notification schema can be isolated; service-to-service identity is additional work. |
| S7 Release independence | **2** — every release ships all modules together, even with clean internal boundaries. | **5** — Payments can be deployed independently after its API and migration contracts are stable. | **5** — Notifications can be deployed independently after the event contract and schema boundary are stable. |

## Decision

Keep the application as a modular monolith for this practice. P14 makes Notifications a genuinely enforceable module and prepares a low-risk future extraction. Do not pay the runtime and operational cost of a separate Notifications service until independent releases, independent scaling, or blast-radius reduction is a demonstrated need. ADR-009 records this decision and its reversal conditions.
