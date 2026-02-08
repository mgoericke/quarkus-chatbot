# Research: WebSocket Chat UI

**Feature**: 001-websocket-chat-ui
**Date**: 2026-02-08

## R1: WebSocket Extension Choice

**Decision**: Use `quarkus-websockets-next`

**Rationale**: Stable since Quarkus 3.31, modern annotation-driven
API (`@WebSocket`, `@OnTextMessage`, `@OnOpen`), reactive-first
design with native `Multi<String>` support, recommended for all
new projects.

**Alternatives considered**:

| Option | Pros | Cons |
|--------|------|------|
| `quarkus-websockets-next` | Modern API, reactive, stable, active dev | No JSR 356 compat |
| `quarkus-websockets` (legacy) | JSR 356 compliant, mature | Undertow-based, more boilerplate, less reactive |

## R2: LLM Streaming with LangChain4j

**Decision**: Use `@RegisterAiService` with `Multi<String>` return
type for streaming token output.

**Rationale**: AI service methods returning `Multi<String>`
automatically stream tokens. Combined with `@SystemMessage` /
`@UserMessage` annotations, this provides a declarative,
zero-boilerplate approach.

**Key details**:
- `Multi<String>` emits one item per token chunk.
- `@SessionScoped` on the AI service ties memory lifecycle to
  the WebSocket session.
- `@MemoryId` is automatically set to the WebSocket session ID
  when using `quarkus-websockets-next` — no explicit parameter
  needed.
- Default `MessageWindowChatMemory` (10-message window) provides
  multi-turn context out of the box.

## R3: Integration Pattern (WebSocket ↔ LLM)

**Decision**: Direct `Multi<String>` piping — return the AI
service's `Multi` from `@OnTextMessage`.

**Rationale**: Quarkus automatically subscribes to the returned
`Multi` and writes each emitted item as a WebSocket text frame.
No manual subscription, no thread management, no buffering.

**Data flow**:
```
Browser → WebSocket frame → @OnTextMessage → AI Service
AI Service → Multi<String> → Quarkus auto-subscribe → WebSocket frames → Browser
```

## R4: Dev Services for LLM

**Decision**: Use Quarkus LangChain4j Ollama Dev Services.

**Rationale**: When running `quarkus dev`, Quarkus auto-provisions
an Ollama container via Testcontainers and pulls a lightweight
model (e.g., `tinyllama`). Zero manual setup required.

**Configuration**:
- Dev: automatic Ollama via Dev Services.
- Production: explicit `quarkus.langchain4j.openai.base-url` for
  any OpenAI-compatible provider.

## R5: Chat UI Serving

**Decision**: Static HTML/CSS/JS in `src/main/resources/META-INF/resources/`.

**Rationale**: The chat UI is entirely JavaScript-driven with
WebSocket communication. No server-side data injection is needed
at page load. Static resources are the simplest approach — Quarkus
serves them automatically at the application root.

**Alternatives considered**:

| Option | Use case | Complexity |
|--------|----------|------------|
| Static resources (`META-INF/resources/`) | JS-driven WebSocket UI | Simple |
| Qute templates (`templates/`) | Server-rendered with dynamic data | Moderate |

**Chosen structure**:
```
src/main/resources/META-INF/resources/
├── index.html       # Chat UI page
├── css/chat.css     # Styles
└── js/chat.js       # WebSocket client logic
```

## R6: Maven Dependencies

**Decision**: Minimal dependency set aligned with constitution
(prefer Quarkus built-in extensions).

**Required extensions**:
- `quarkus-websockets-next` — WebSocket endpoint
- `quarkus-langchain4j-ollama` — LLM integration + Dev Services
- `quarkus-langchain4j-openai` — production LLM provider
- `quarkus-smallrye-health` — health checks (constitution IV)
- `quarkus-micrometer-registry-prometheus` — metrics (constitution IV)
- `quarkus-container-image-jib` — container image build (constitution constraint)

**Test dependencies**:
- `quarkus-junit5` — `@QuarkusTest` support
- `rest-assured` — HTTP/WebSocket test assertions
- `quarkus-test-vertx` — WebSocket test client
