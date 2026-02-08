<!--
  Sync Impact Report
  =====================================================================
  Version change: N/A → 1.0.0 (initial ratification)
  Modified principles: N/A (initial creation)
  Added sections:
    - Core Principles (5): Test-First, Simplicity, API-First,
      Observability, Security & Data Privacy
    - Technical Constraints
    - Development Workflow
    - Governance
  Removed sections: N/A
  Templates requiring updates:
    - .specify/templates/plan-template.md           ✅ compatible
    - .specify/templates/spec-template.md            ✅ compatible
    - .specify/templates/tasks-template.md           ✅ compatible
    - .specify/templates/checklist-template.md       ✅ compatible
    - .specify/templates/agent-file-template.md      ✅ compatible
  Follow-up TODOs: None
  =====================================================================
-->

# Quarkus Chatbot Constitution

## Core Principles

### I. Test-First (NON-NEGOTIABLE)

TDD is mandatory for all feature work in this project:

- Tests MUST be written before implementation code.
- The Red-Green-Refactor cycle MUST be strictly followed:
  write failing test, make it pass, refactor.
- Every user story MUST have at least one integration test
  verifying its acceptance scenarios end-to-end.
- Quarkus `@QuarkusTest` and `@QuarkusIntegrationTest` MUST
  be used for testing CDI beans and REST endpoints.
- Test coverage MUST NOT decrease with any commit.

**Rationale**: Early defect detection reduces rework cost;
tests serve as living documentation of expected behavior.

### II. Simplicity

Every design decision MUST favor the simplest viable solution:

- YAGNI: features MUST NOT be built speculatively.
- No abstraction layers unless justified by a concrete,
  current requirement (not a hypothetical future need).
- Prefer Quarkus built-in extensions over third-party
  libraries when functionality overlaps.
- Configuration MUST use `application.properties` /
  `application.yaml` with Quarkus config profiles; avoid
  custom config frameworks.

**Rationale**: A chatbot project benefits from rapid iteration;
unnecessary complexity slows development and increases bugs.

### III. API-First

All service boundaries MUST be defined by explicit contracts:

- REST endpoints MUST be documented with OpenAPI annotations
  (`@Operation`, `@APIResponse`, etc.) on resource classes.
- LLM integration contracts (prompts, tool definitions) MUST
  be declared via Quarkus LangChain4j `@SystemMessage` /
  `@UserMessage` annotations or dedicated prompt template files.
- RAG pipeline stages (ingestion, embedding, retrieval) MUST
  expose clear interfaces so components can be tested and
  replaced independently.
- Breaking contract changes MUST be versioned and documented
  before implementation.

**Rationale**: Explicit contracts enable parallel development,
independent testing, and safe evolution of the chatbot's
capabilities.

### IV. Observability

The system MUST be observable in every environment:

- Structured logging MUST be used via Quarkus logging
  (JBoss Log Manager / SLF4J); no `System.out.println`.
- Health checks MUST be exposed via SmallRye Health
  (`/q/health/ready`, `/q/health/live`).
- LLM interactions (prompts sent, tokens consumed, latency)
  MUST be logged at DEBUG level for troubleshooting.
- Metrics for key operations (chat requests, RAG retrievals,
  embedding calls) MUST be exposed via Micrometer.

**Rationale**: AI/LLM applications have non-deterministic
behavior; observability is essential for debugging, cost
tracking, and quality monitoring.

### V. Security & Data Privacy

User data and LLM interactions MUST be handled securely:

- API keys and secrets MUST NOT be committed to the repository;
  MUST be injected via environment variables or secret stores.
- User input MUST be sanitized before being passed to LLM
  prompts to mitigate prompt injection attacks.
- Chat history persistence (if any) MUST respect data
  minimization: store only what is necessary, with clear
  retention policies.
- All external service calls (LLM APIs, vector databases)
  MUST use TLS.

**Rationale**: Chatbots handle user conversations that may
contain sensitive information; security failures erode trust.

## Technical Constraints

- **Runtime**: Quarkus 3.x with Java 21+.
- **LLM Integration**: Quarkus LangChain4j extension for
  LLM provider abstraction and RAG support.
- **Local Development**: MUST use Quarkus Dev Services for
  all infrastructure dependencies (databases, vector stores,
  message brokers). Developers MUST NOT need to install
  external services manually.
- **Deployment**: MUST produce OCI-compliant container images
  via `quarkus-container-image-jib` or
  `quarkus-container-image-docker`. Every merged feature MUST
  be deployable as a container.
- **Build Tool**: Maven with the Quarkus Maven plugin.
- **Dependency Injection**: CDI (Jakarta Contexts and
  Dependency Injection) as provided by Quarkus; no Spring DI.

## Development Workflow

- Feature branches MUST follow the naming convention
  `###-feature-name` (issue number prefix).
- Every feature MUST go through the Specify workflow:
  spec → plan → tasks → implement.
- Code reviews MUST verify compliance with this constitution
  before merging.
- Commits MUST be atomic: one logical change per commit with
  a descriptive message.
- `quarkus dev` (dev mode) MUST be the primary development
  feedback loop; live reload MUST remain functional at all
  times.

## Governance

- This constitution supersedes all other development practices
  for this project.
- Amendments MUST be proposed via a pull request modifying this
  file, reviewed by at least one other contributor, and merged
  only after approval.
- Every amendment MUST include a version bump following
  semantic versioning:
  - **MAJOR**: Backward-incompatible principle removal or
    redefinition.
  - **MINOR**: New principle or materially expanded guidance.
  - **PATCH**: Clarifications, wording, or non-semantic fixes.
- Compliance review: all PRs and code reviews MUST verify
  adherence to the principles defined above.
- Runtime development guidance (IDE settings, common commands)
  belongs in the agent file or project README, not in this
  constitution.

**Version**: 1.0.0 | **Ratified**: 2026-02-08 | **Last Amended**: 2026-02-08
