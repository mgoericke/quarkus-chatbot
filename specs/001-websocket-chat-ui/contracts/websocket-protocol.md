# WebSocket Protocol Contract: Chat

**Endpoint**: `ws://{host}:{port}/chat`
**Transport**: WebSocket (RFC 6455)
**Encoding**: UTF-8 text frames

## Connection Lifecycle

### Open

Client connects to `ws://{host}:{port}/chat`. Server accepts and
creates a session-scoped AI service instance with conversation
memory.

### Message Exchange

**Client → Server** (user message):

```json
{
  "type": "user_message",
  "content": "Hello, how can you help me?"
}
```

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| type | string | Required, literal `"user_message"` | Message type discriminator |
| content | string | Required, 1–4000 chars | User's message text |

**Server → Client** (streaming token):

```json
{
  "type": "token",
  "content": "Hello"
}
```

| Field | Type | Description |
|-------|------|-------------|
| type | string | `"token"` — a partial response chunk |
| content | string | One or more tokens of the LLM response |

**Server → Client** (stream complete):

```json
{
  "type": "done"
}
```

| Field | Type | Description |
|-------|------|-------------|
| type | string | `"done"` — signals the assistant response is complete |

**Server → Client** (error):

```json
{
  "type": "error",
  "content": "The assistant is temporarily unavailable. Please try again."
}
```

| Field | Type | Description |
|-------|------|-------------|
| type | string | `"error"` — an error occurred during generation |
| content | string | User-friendly error message |

### Close

Either side may close the WebSocket. On server-side close or
connection loss:
- Session-scoped AI service is destroyed.
- Conversation memory is released.
- No orphan resources remain.

## Sequence Diagram

```text
Client                          Server
  |                                |
  |--- WebSocket CONNECT -------->|  @OnOpen: create session
  |<-- 101 Switching Protocols ---|
  |                                |
  |--- {"type":"user_message"} -->|  @OnTextMessage: parse, validate
  |                                |  → AI Service.chat(content)
  |<-- {"type":"token"} ----------|  Multi<String> emits token
  |<-- {"type":"token"} ----------|  ...more tokens...
  |<-- {"type":"done"} -----------|  Multi completes
  |                                |
  |--- {"type":"user_message"} -->|  Next turn (memory retained)
  |<-- {"type":"token"} ----------|
  |<-- {"type":"done"} -----------|
  |                                |
  |--- WebSocket CLOSE ---------->|  @OnClose: destroy session
  |<-- WebSocket CLOSE -----------|
```

## Validation Rules

- Empty `content` → reject with error frame, do not forward to LLM.
- `content` exceeding 4,000 characters → reject with error frame.
- Message received while a response is still streaming → reject
  with error frame (one request at a time).

## Health Endpoints (REST)

In addition to the WebSocket endpoint, the following REST
endpoints are exposed for operational monitoring:

| Method | Path | Description |
|--------|------|-------------|
| GET | `/q/health/live` | Liveness probe |
| GET | `/q/health/ready` | Readiness probe (includes LLM connectivity) |
| GET | `/q/metrics` | Prometheus metrics (chat request count, latency) |
