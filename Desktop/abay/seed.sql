-- ── Users ────────────────────────────────────────────────────────────────────
-- admin@blog.com     / admin1234
-- editor@blog.com    / editor123
-- alice@blog.com     / password123
-- bob@blog.com       / user1pass

INSERT INTO users (email, password_hash, role, request_count, request_limit, created_at)
VALUES
  ('admin@blog.com',  '$2b$10$/C7qCT37HzJykkJiyex3aeRhQwKB6LDCoP8YMOJmNZ46108dPFgjq', 'ADMIN',  0, 2147483647, NOW()),
  ('editor@blog.com', '$2b$10$q4FS6JKQisgnkxCYe276wO7LLi/SKaK2fhn4SPFhnJhQinFTegnwy', 'EDITOR', 0, 200,        NOW()),
  ('alice@blog.com',  '$2b$10$jV.Z.ZOWCewB0PNTpLW0juFYdo144.TXl7DVZ.tqQGiuaBFS4tzmC', 'USER',   0, 50,         NOW()),
  ('bob@blog.com',    '$2b$10$fXiW8VqvyKGN3pfGwA69SughQrwWW7ZJd4HwqSyqku723J5aV.Wiy', 'USER',   0, 50,         NOW())
ON CONFLICT (email) DO NOTHING;

-- ── Posts ────────────────────────────────────────────────────────────────────
-- All posts authored by editor (id resolved by sub-select)

INSERT INTO posts (title, body, category, status, author_id, created_at)
VALUES
  (
    'Getting Started with Spring Boot 3',
    E'Spring Boot 3 brings a host of improvements including native compilation via GraalVM, '
    'improved observability with Micrometer, and full Jakarta EE 10 support.\n\n'
    '## Why Upgrade?\n\n'
    'The move to Jakarta EE 10 namespace (javax → jakarta) is the most visible change. '
    'If you are running Spring Boot 2.x you will need to update your imports, but the migration '
    'tool handles most of it automatically.\n\n'
    '## Native Images\n\n'
    'GraalVM native compilation lets you package your app as a standalone binary that starts '
    'in milliseconds and uses a fraction of the heap. Run `./mvnw -Pnative native:compile` and '
    'you are done.\n\n'
    '## Observability\n\n'
    'Micrometer 1.10 ships auto-configured metrics, traces (via Brave/OpenTelemetry), and logs '
    'all wired together out of the box. Add `spring-boot-starter-actuator` and a compatible '
    'backend and you get full telemetry with zero boilerplate.',
    'Backend',
    'PUBLISHED',
    (SELECT id FROM users WHERE email = 'editor@blog.com'),
    NOW() - INTERVAL '10 days'
  ),
  (
    'Understanding JWT Authentication in Modern APIs',
    E'JSON Web Tokens have become the de-facto standard for stateless authentication in REST APIs. '
    'This post breaks down how they work and what you need to watch out for.\n\n'
    '## Anatomy of a JWT\n\n'
    'A JWT has three base64url-encoded parts separated by dots: **header**, **payload**, and **signature**. '
    'The signature is what prevents tampering — without the secret key you cannot produce a valid one.\n\n'
    '## Access vs Refresh Tokens\n\n'
    'Short-lived access tokens (15 min – 24 h) reduce the blast radius of a leak. '
    'Pair them with longer-lived refresh tokens stored server-side (Redis is a great fit) so '
    'you can invalidate sessions without asking users to log in again.\n\n'
    '## Common Pitfalls\n\n'
    '- Storing tokens in `localStorage` exposes them to XSS. Use `HttpOnly` cookies or `sessionStorage` '
    'with a strict CSP.\n'
    '- Never put sensitive data in the payload — it is only *signed*, not encrypted.\n'
    '- Always validate `exp`, `iss`, and `aud` claims.',
    'Security',
    'PUBLISHED',
    (SELECT id FROM users WHERE email = 'editor@blog.com'),
    NOW() - INTERVAL '7 days'
  ),
  (
    'Redis Beyond Caching: Rate Limiting and Session Management',
    E'Redis is often introduced as a cache, but its data structures make it ideal for a much '
    'wider range of use cases.\n\n'
    '## Rate Limiting with Atomic Counters\n\n'
    'Use `INCR` + `EXPIRE` to implement a sliding window rate limiter in two commands. '
    'Because `INCR` is atomic, there are no race conditions even under high concurrency.\n\n'
    '```\nINCR rate:user:42:day:2024-11-01\nEXPIRE rate:user:42:day:2024-11-01 86400\n```\n\n'
    '## Distributed Session Storage\n\n'
    'Spring Session + Redis lets you share session state across multiple backend instances '
    'with no sticky sessions needed on your load balancer. Horizontal scaling becomes trivial.\n\n'
    '## Pub/Sub for Real-Time Events\n\n'
    'Redis Pub/Sub is great for lightweight event fan-out — think live notifications or '
    'invalidating caches across pods. For durability, use Redis Streams instead.',
    'Infrastructure',
    'PUBLISHED',
    (SELECT id FROM users WHERE email = 'editor@blog.com'),
    NOW() - INTERVAL '5 days'
  ),
  (
    'Kafka for the Impatient: Core Concepts in 5 Minutes',
    E'Apache Kafka is a distributed commit log. Everything else follows from that.\n\n'
    '## Topics and Partitions\n\n'
    'A **topic** is a named stream. Each topic is split into **partitions** — ordered, '
    'append-only logs that live on disk. Partitions are the unit of parallelism: more '
    'partitions → more consumers can read in parallel.\n\n'
    '## Producers and Consumers\n\n'
    'Producers write records; consumers read them at their own pace using offsets. '
    'Kafka never pushes — consumers pull, so a slow consumer never puts back-pressure on a producer.\n\n'
    '## Consumer Groups\n\n'
    'Group multiple consumers under one `group.id` and Kafka assigns each partition to exactly '
    'one member. This gives you competing-consumer load balancing for free.\n\n'
    '## At-Least-Once vs Exactly-Once\n\n'
    'Default delivery is at-least-once. Enable idempotent producers (`enable.idempotence=true`) '
    'and transactions for exactly-once semantics — at a modest throughput cost.',
    'Infrastructure',
    'PUBLISHED',
    (SELECT id FROM users WHERE email = 'editor@blog.com'),
    NOW() - INTERVAL '3 days'
  ),
  (
    'Building AI-Powered Features with OpenAI and Spring Boot',
    E'Large language models are now accessible via simple HTTP APIs. '
    'Here is how to integrate them responsibly into a production Spring Boot service.\n\n'
    '## The Adapter Pattern\n\n'
    'Wrap each LLM provider behind a common interface so you can swap OpenAI for Ollama '
    '(or any other provider) without touching business logic. Define `LlmAdapter` with a '
    'single `query(prompt, config)` method and write one implementation per provider.\n\n'
    '## Caching is Essential\n\n'
    'LLM calls are slow and expensive. Cache responses keyed on a SHA-256 hash of '
    '`(prompt, model, role)` in Redis. A cache hit costs microseconds instead of seconds '
    'and saves real money at scale.\n\n'
    '## Rate Limiting\n\n'
    'Expose LLM features to users but protect yourself with per-user daily limits. '
    'Redis atomic counters with a midnight TTL are a clean implementation that resets '
    'automatically without cron jobs.\n\n'
    '## Async via Kafka\n\n'
    'For non-blocking tasks (auto-tagging, summarisation on save) push a message to Kafka '
    'instead of calling the LLM in the request path. Users get an instant response; '
    'the AI work happens in the background.',
    'AI',
    'PUBLISHED',
    (SELECT id FROM users WHERE email = 'editor@blog.com'),
    NOW() - INTERVAL '1 day'
  ),
  (
    'Next.js 14 App Router: What You Need to Know',
    E'The App Router introduced in Next.js 13 and stabilised in 14 changes how you think '
    'about data fetching and rendering in React.\n\n'
    '## Server Components by Default\n\n'
    'Every component in the `app/` directory is a React Server Component unless you add '
    '`"use client"` at the top. Server Components fetch data, render HTML on the server, '
    'and send zero JS to the browser — perfect for content-heavy pages.\n\n'
    '## Layouts and Nested Routing\n\n'
    'Wrap shared UI (nav, sidebar) in `layout.tsx` files that persist across navigations '
    'without re-mounting. Deeply nested routes compose layouts automatically.\n\n'
    '## Data Fetching\n\n'
    'Fetch directly in Server Components using the extended `fetch` with built-in '
    'deduplication and optional caching (`{ next: { revalidate: 60 } }`). '
    'No more `getServerSideProps`.\n\n'
    '## When to Use `"use client"`\n\n'
    'Add it only when you need interactivity: event listeners, browser APIs, or React '
    'state/effects. Push the boundary as far down the tree as possible.',
    'Frontend',
    'PUBLISHED',
    (SELECT id FROM users WHERE email = 'editor@blog.com'),
    NOW() - INTERVAL '2 days'
  ),
  (
    'Draft: Microservices vs Monolith — Choosing the Right Architecture',
    E'This is a draft exploring when to pick microservices and when a well-structured '
    'monolith is the better choice. Content coming soon.',
    'Architecture',
    'DRAFT',
    (SELECT id FROM users WHERE email = 'editor@blog.com'),
    NOW()
  );

-- ── Tags ─────────────────────────────────────────────────────────────────────
INSERT INTO post_tags (post_id, tag)
SELECT p.id, t.tag
FROM posts p
CROSS JOIN (VALUES
  ('Getting Started with Spring Boot 3',           'spring-boot'),
  ('Getting Started with Spring Boot 3',           'java'),
  ('Getting Started with Spring Boot 3',           'graalvm'),
  ('Getting Started with Spring Boot 3',           'backend'),
  ('Understanding JWT Authentication in Modern APIs', 'jwt'),
  ('Understanding JWT Authentication in Modern APIs', 'security'),
  ('Understanding JWT Authentication in Modern APIs', 'authentication'),
  ('Understanding JWT Authentication in Modern APIs', 'rest-api'),
  ('Redis Beyond Caching: Rate Limiting and Session Management', 'redis'),
  ('Redis Beyond Caching: Rate Limiting and Session Management', 'caching'),
  ('Redis Beyond Caching: Rate Limiting and Session Management', 'rate-limiting'),
  ('Redis Beyond Caching: Rate Limiting and Session Management', 'backend'),
  ('Kafka for the Impatient: Core Concepts in 5 Minutes', 'kafka'),
  ('Kafka for the Impatient: Core Concepts in 5 Minutes', 'messaging'),
  ('Kafka for the Impatient: Core Concepts in 5 Minutes', 'distributed-systems'),
  ('Building AI-Powered Features with OpenAI and Spring Boot', 'ai'),
  ('Building AI-Powered Features with OpenAI and Spring Boot', 'openai'),
  ('Building AI-Powered Features with OpenAI and Spring Boot', 'spring-boot'),
  ('Building AI-Powered Features with OpenAI and Spring Boot', 'llm'),
  ('Next.js 14 App Router: What You Need to Know', 'nextjs'),
  ('Next.js 14 App Router: What You Need to Know', 'react'),
  ('Next.js 14 App Router: What You Need to Know', 'frontend'),
  ('Next.js 14 App Router: What You Need to Know', 'javascript')
) AS t(title, tag)
WHERE p.title = t.title
ON CONFLICT DO NOTHING;
