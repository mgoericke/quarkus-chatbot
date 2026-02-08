# Implementation Plan: WebSocket Chat UI

**Branch**: `001-websocket-chat-ui` | **Date**: 2026-02-08 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/001-websocket-chat-ui/spec.md`

## Summary

Build a real-time browser-based chat interface that communicates
with an LLM via WebSockets. User messages are sent over a
WebSocket connection; the LLM response streams back token-by-token
so the user sees progressive output. Multi-turn conversation
context is maintained per session. The implementation uses Quarkus
WebSockets Next for the transport layer and Quarkus LangChain4j
for LLM integration with streaming via `Multi<String>`.

## Technical Context

**Language/Version**: Java 21+
**Primary Dependencies**: Quarkus 3.x, quarkus-websockets-next,
quarkus-langchain4j-ollama (dev), quarkus-langchain4j-openai (prod)
**Storage**: N/A (in-memory conversation per session)
**Testing**: JUnit 5 with `@QuarkusTest`, REST Assured,
Quarkus WebSocket test client
**Target Platform**: Linux server (containerized)
**Project Type**: Single project
**Performance Goals**: First token within 2s of message send;
smooth progressive rendering of streamed tokens
**Constraints**: Must use Quarkus Dev Services for local dev;
must produce OCI container image
**Scale/Scope**: Single-user per session; no persistence;
no authentication

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after
Phase 1 design.*

| # | Principle | Status | Notes |
|---|-----------|--------|-------|
| I | Test-First | PASS | TDD enforced: tests written before implementation per user story. `@QuarkusTest` for CDI/WebSocket tests. |
| II | Simplicity | PASS | No abstraction layers. Direct `Multi<String>` piping from AI service to WebSocket. Static HTML/JS UI — no SPA framework. Quarkus built-in extensions only. |
| III | API-First | PASS | WebSocket contract defined in `contracts/`. AI service contract uses `@SystemMessage`/`@UserMessage` annotations. |
| IV | Observability | PASS | SmallRye Health for readiness/liveness. Micrometer metrics for chat requests. Structured logging for LLM interactions at DEBUG. |
| V | Security & Data Privacy | PASS | API keys via env vars, not in repo. Input length validation (4,000 chars). TLS for external LLM calls. No persistent storage of conversations. |
| — | Dev Services | PASS | Ollama auto-provisioned via LangChain4j Dev Services. |
| — | Container-First | PASS | `quarkus-container-image-jib` for OCI images. |

**Gate result**: ALL PASS — no violations.

## Project Structure

### Documentation (this feature)

```text
specs/001-websocket-chat-ui/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── websocket-protocol.md
├── checklists/
│   └── requirements.md
└── tasks.md                    # Created by /speckit.tasks
```

### Source Code (repository root)

```text
src/main/java/de/javamark/chatbot/
├── entity/                         # BCE: Entity — domain objects
│   ├── ChatMessage.java            # Message record (sender, content, timestamp, status)
│   ├── MessageSender.java          # Enum: USER, ASSISTANT
│   └── MessageStatus.java          # Enum: SENDING, STREAMING, COMPLETE, ERROR
├── control/                        # BCE: Control — business logic / orchestration
│   └── ChatBotAiService.java       # @RegisterAiService with @SystemMessage, Multi<String>
└── boundary/                       # BCE: Boundary — external-facing interfaces
    └── ChatWebSocket.java          # @WebSocket("/chat") endpoint

src/main/resources/
├── META-INF/resources/
│   ├── index.html                  # Chat UI page
│   ├── css/chat.css                # Chat styles
│   └── js/chat.js                  # WebSocket client + DOM logic
└── application.properties          # Quarkus config (LLM, dev services, health)

src/test/java/de/javamark/chatbot/
├── boundary/
│   └── ChatWebSocketTest.java      # @QuarkusTest WebSocket integration tests
└── control/
    └── ChatBotAiServiceTest.java   # AI service contract tests
```

**Structure Decision**: Single project layout following BCE
(Boundary-Control-Entity) architecture. GroupId `de.javamark`,
base package `de.javamark.chatbot`. Boundary for WebSocket
endpoints, Control for AI service orchestration, Entity for
domain objects. Static UI assets in `META-INF/resources/`.
Tests mirror the BCE package structure under `src/test/java/`.

## Complexity Tracking

> No constitution violations — this section is intentionally empty.

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| — | — | — |
