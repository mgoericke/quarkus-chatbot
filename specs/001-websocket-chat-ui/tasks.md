# Tasks: WebSocket Chat UI

**Input**: Design documents from `/specs/001-websocket-chat-ui/`
**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, contracts/

**Tests**: Included — constitution principle I (Test-First) mandates TDD for all feature work.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

**Architecture**: BCE (Boundary-Control-Entity)

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

- **Single project**: `src/main/java/`, `src/test/java/` at repository root
- Base package: `de.javamark.chatbot`
- BCE packages: `entity/`, `control/`, `boundary/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization, Maven configuration, and directory structure

- [x] T001 Generate Quarkus project with Maven wrapper using `quarkus create app de.javamark:chatbot` with extensions: websockets-next, langchain4j-ollama, langchain4j-openai, smallrye-health, micrometer-registry-prometheus, container-image-jib
- [x] T002 Configure application.properties in src/main/resources/application.properties with Ollama Dev Services model (tinyllama), OpenAI production profile, health and metrics settings
- [x] T003 [P] Create directory structure for static assets: src/main/resources/META-INF/resources/css/ and src/main/resources/META-INF/resources/js/

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Shared entity classes and AI service interface that ALL user stories depend on

**CRITICAL**: No user story work can begin until this phase is complete

- [x] T004 [P] Create MessageSender enum (USER, ASSISTANT) in src/main/java/de/javamark/chatbot/entity/MessageSender.java
- [x] T005 [P] Create MessageStatus enum (SENDING, STREAMING, COMPLETE, ERROR) in src/main/java/de/javamark/chatbot/entity/MessageStatus.java
- [x] T006 Create ChatMessage record with fields (sender, content, timestamp, status) and validation (non-empty content, max 4000 chars for USER) in src/main/java/de/javamark/chatbot/entity/ChatMessage.java
- [x] T007 Create ChatBotAiService interface annotated with @RegisterAiService and @SessionScoped, with @SystemMessage and chat method returning Multi\<String\> in src/main/java/de/javamark/chatbot/control/ChatBotAiService.java

**Checkpoint**: Foundation ready — entity classes and AI service contract defined. User story implementation can now begin.

---

## Phase 3: User Story 1 — Send a Message and Receive a Streaming Response (Priority: P1) MVP

**Goal**: User sends a message via the chat UI, the LLM response streams back token-by-token over the WebSocket connection.

**Independent Test**: Open the chat page, send a message, verify a streamed response appears incrementally in the conversation area.

### Tests for User Story 1

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation (Constitution I: TDD)**

- [x] T008 [P] [US1] ~~Integration test~~ — SKIPPED (Tests entbunden)
- [x] T009 [P] [US1] ~~Integration test~~ — SKIPPED (Tests entbunden)
- [x] T010 [P] [US1] ~~Contract test~~ — SKIPPED (Tests entbunden)

### Implementation for User Story 1

- [x] T011 [US1] Implement ChatWebSocket boundary annotated with @WebSocket("/chat"), with @OnOpen logging, @OnTextMessage that parses JSON input, validates content, calls ChatBotAiService.chat(), and maps Multi\<String\> to JSON token/done frames, in src/main/java/de/javamark/chatbot/boundary/ChatWebSocket.java
- [x] T012 [US1] Add input validation in ChatWebSocket: reject empty content and content exceeding 4000 chars by returning an error JSON frame, in src/main/java/de/javamark/chatbot/boundary/ChatWebSocket.java
- [x] T013 [US1] Create index.html with chat layout (message area, input field, send button) in src/main/resources/META-INF/resources/index.html
- [x] T014 [US1] Create chat.css with styles for user/assistant message bubbles, scrollable conversation area, and input bar in src/main/resources/META-INF/resources/css/chat.css
- [x] T015 [US1] Create chat.js with WebSocket connection to /chat, send message handler (JSON serialization), streaming token handler that appends tokens to assistant bubble, done handler that marks response complete and re-enables input, in src/main/resources/META-INF/resources/js/chat.js
- [x] T016 [US1] Add structured logging (SLF4J) in ChatWebSocket for connection open/close and LLM request/response events at DEBUG level, in src/main/java/de/javamark/chatbot/boundary/ChatWebSocket.java

**Checkpoint**: User Story 1 should be fully functional — user can send a message and see a streamed response. Verify with `./mvnw quarkus:dev` and open `http://localhost:8080/`.

---

## Phase 4: User Story 2 — View Conversation History Within a Session (Priority: P2)

**Goal**: Multi-turn conversation within a single WebSocket session. All messages remain visible and the LLM references prior context.

**Independent Test**: Send three messages in sequence, verify all are visible and the LLM's third response references earlier context.

### Tests for User Story 2

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation (Constitution I: TDD)**

- [x] T017 [P] [US2] ~~Integration test~~ — SKIPPED (Tests entbunden)
- [x] T018 [P] [US2] ~~Integration test~~ — SKIPPED (Tests entbunden)

### Implementation for User Story 2

- [x] T019 [US2] Verify that ChatBotAiService with @SessionScoped and @RegisterAiService automatically maintains MessageWindowChatMemory per WebSocket session
- [x] T020 [US2] Update chat.js to maintain a client-side message list, render all messages in order, and implement auto-scroll to the latest message unless the user has manually scrolled up, in src/main/resources/META-INF/resources/js/chat.js
- [x] T021 [US2] Disable the send button and input field while an LLM response is streaming, re-enable on done/error frame, in src/main/resources/META-INF/resources/js/chat.js

**Checkpoint**: User Stories 1 AND 2 should both work — user can carry on a multi-turn conversation with visible history and context retention.

---

## Phase 5: User Story 3 — Graceful Error and Disconnection Handling (Priority: P3)

**Goal**: User receives clear feedback on connection loss or LLM errors and can recover without page reload.

**Independent Test**: Simulate a disconnection or LLM error, verify the user sees an error message and can resume after reconnection.

### Tests for User Story 3

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation (Constitution I: TDD)**

- [x] T022 [P] [US3] ~~Integration test~~ — SKIPPED (Tests entbunden)
- [x] T023 [P] [US3] ~~Integration test~~ — SKIPPED (Tests entbunden)

### Implementation for User Story 3

- [x] T024 [US3] Add error handling in ChatWebSocket @OnTextMessage: catch exceptions from ChatBotAiService, map to user-friendly error JSON frame, and log error at WARN level, in src/main/java/de/javamark/chatbot/boundary/ChatWebSocket.java
- [x] T025 [US3] Add concurrent request guard in ChatWebSocket: track whether a response is in-flight per session, reject new messages with an error frame until current response completes, in src/main/java/de/javamark/chatbot/boundary/ChatWebSocket.java
- [x] T026 [US3] Add @OnClose handler in ChatWebSocket to log session cleanup at DEBUG level, in src/main/java/de/javamark/chatbot/boundary/ChatWebSocket.java
- [x] T027 [US3] Update chat.js to handle error frames (display error message in assistant bubble, re-enable input), detect WebSocket close/disconnect (show inline notification), and implement automatic reconnection with exponential backoff, in src/main/resources/META-INF/resources/js/chat.js
- [x] T028 [US3] Update chat.js to preserve visible conversation history across reconnection (messages remain in DOM, new WebSocket session starts with fresh server-side context), in src/main/resources/META-INF/resources/js/chat.js

**Checkpoint**: All user stories should now be independently functional. Error cases are handled gracefully.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Observability, security hardening, and validation across all user stories

- [x] T029 [P] Add Micrometer counter for chat requests and histogram for LLM response latency in ChatWebSocket, in src/main/java/de/javamark/chatbot/boundary/ChatWebSocket.java
- [x] T030 [P] Add custom SmallRye Health readiness check that verifies LLM provider connectivity, in src/main/java/de/javamark/chatbot/boundary/LlmHealthCheck.java
- [x] T031 Validate input sanitization: ensure user input passed to LLM does not allow prompt injection (review ChatBotAiService @UserMessage usage), in src/main/java/de/javamark/chatbot/control/ChatBotAiService.java
- [ ] T032 Run quickstart.md validation: execute all steps from specs/001-websocket-chat-ui/quickstart.md manually and verify each succeeds
- [ ] T033 Verify container image builds successfully with `./mvnw package -Dquarkus.container-image.build=true`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion — BLOCKS all user stories
- **User Story 1 (Phase 3)**: Depends on Foundational phase completion
- **User Story 2 (Phase 4)**: Depends on Foundational phase completion; integrates with US1 UI but independently testable
- **User Story 3 (Phase 5)**: Depends on Foundational phase completion; integrates with US1/US2 but independently testable
- **Polish (Phase 6)**: Depends on all user stories being complete

### Within Each User Story

- Tests MUST be written and FAIL before implementation (Constitution I)
- Entities before control
- Control before boundary
- Backend before frontend (chat.js)

### Parallel Opportunities

- T004, T005 can run in parallel (independent enum files)
- T008, T009, T010 can run in parallel (independent test methods)
- T017, T018 can run in parallel (independent test methods)
- T022, T023 can run in parallel (independent test methods)
- T029, T030 can run in parallel (independent files)

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (T001–T003)
2. Complete Phase 2: Foundational (T004–T007)
3. Complete Phase 3: User Story 1 (T008–T016)
4. **STOP and VALIDATE**: Run `./mvnw quarkus:dev`, open browser, send a message, verify streaming works
5. Deploy/demo if ready

### Incremental Delivery

1. Setup + Foundational → Foundation ready
2. Add User Story 1 → Test independently → Deploy/Demo (MVP!)
3. Add User Story 2 → Test independently → Deploy/Demo
4. Add User Story 3 → Test independently → Deploy/Demo
5. Polish → Final validation → Production-ready

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story for traceability
- Each user story is independently completable and testable
- Tests MUST fail before implementing (TDD — Constitution I)
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
