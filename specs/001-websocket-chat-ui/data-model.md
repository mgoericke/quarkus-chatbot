# Data Model: WebSocket Chat UI

**Feature**: 001-websocket-chat-ui
**Date**: 2026-02-08

## Entities

### ChatMessage

Represents a single message in a conversation turn.

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| sender | enum(USER, ASSISTANT) | Required | Who sent the message |
| content | String | Required, max 4000 chars for USER | Message text content |
| timestamp | Instant | Required, auto-set | When the message was created |
| status | enum(SENDING, STREAMING, COMPLETE, ERROR) | Required | Current lifecycle state |

**State transitions**:

```text
USER messages:    SENDING → COMPLETE
                  SENDING → ERROR

ASSISTANT messages: STREAMING → COMPLETE
                    STREAMING → ERROR
```

**Validation rules**:
- USER messages: content MUST NOT be empty, MUST NOT exceed
  4,000 characters.
- ASSISTANT messages: content grows incrementally during STREAMING
  as tokens arrive.
- Timestamp MUST be set at creation time and MUST NOT change.

### ChatSession

Represents an active WebSocket conversation. Exists in memory
only — no persistence.

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| sessionId | String | Required, unique | WebSocket connection identifier |
| messages | List\<ChatMessage\> | Ordered by timestamp | Conversation history |
| connectionStatus | enum(CONNECTED, DISCONNECTED) | Required | Current WebSocket state |
| createdAt | Instant | Required, auto-set | When the session was established |

**Lifecycle**:
- Created when WebSocket `@OnOpen` fires.
- Messages appended during conversation.
- Destroyed when WebSocket `@OnClose` fires (or connection lost).
- No cross-session persistence — closing the connection discards
  all state.

## Relationships

```text
ChatSession 1 ──── * ChatMessage
```

A ChatSession contains an ordered list of ChatMessages.
A ChatMessage belongs to exactly one ChatSession.

## Notes

- LangChain4j manages its own `MessageWindowChatMemory` internally
  (scoped to the WebSocket session via `@SessionScoped`). The
  ChatMessage/ChatSession model above is for the UI/WebSocket
  protocol layer, not for LangChain4j's internal memory.
- No database persistence — all state is in-memory and ephemeral.
