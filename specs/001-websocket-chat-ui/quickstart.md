# Quickstart: WebSocket Chat UI

**Feature**: 001-websocket-chat-ui
**Date**: 2026-02-08

## Prerequisites

- Java 21+ (JDK installed and on `PATH`)
- Maven 3.9+ (or use the Maven wrapper `./mvnw`)
- Docker (required for Quarkus Dev Services to auto-provision Ollama)

**No manual Ollama installation required** — Quarkus Dev Services
handles it automatically.

## Run in Dev Mode

```bash
./mvnw quarkus:dev
```

This will:
1. Start an Ollama container automatically (first run pulls the
   model image — may take a few minutes).
2. Start the Quarkus application with live reload.
3. Serve the chat UI at `http://localhost:8080/`.

Open `http://localhost:8080/` in a browser to start chatting.

## Run Tests

```bash
./mvnw verify
```

Tests use `@QuarkusTest` with Dev Services, so an Ollama container
will be provisioned automatically during the test run.

## Build Container Image

```bash
./mvnw package -Dquarkus.container-image.build=true
```

Produces an OCI-compliant container image via Jib.

## Run as Container

```bash
docker run -i --rm \
  -p 8080:8080 \
  -e QUARKUS_LANGCHAIN4J_OPENAI_API_KEY=your-api-key \
  -e QUARKUS_LANGCHAIN4J_OPENAI_BASE_URL=https://api.openai.com/v1 \
  your-image-name:latest
```

## Configuration

Key configuration properties in `application.properties`:

| Property | Default | Description |
|----------|---------|-------------|
| `quarkus.langchain4j.ollama.devservices.model` | `tinyllama` | Model for Dev Services |
| `quarkus.langchain4j.openai.api-key` | — | OpenAI API key (prod) |
| `quarkus.langchain4j.openai.base-url` | — | OpenAI-compatible URL (prod) |
| `quarkus.langchain4j.openai.chat-model.model-name` | `gpt-4o` | Production model |

## Verify It Works

1. Open `http://localhost:8080/` in a browser.
2. Type a message (e.g., "What is Quarkus?") and press Send.
3. Observe the response streaming in token-by-token.
4. Send a follow-up question referencing the previous answer to
   verify multi-turn context.
5. Check health: `curl http://localhost:8080/q/health`.
6. Check metrics: `curl http://localhost:8080/q/metrics`.
