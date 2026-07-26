# Payment Intelligence Agent

Enterprise-grade payment domain AI assistant project skeleton.

## Modules

- `agent-core`: Spring Boot startup module and application orchestration entry.
- `rag-service`: RAG retrieval and vector search module.
- `knowledge-service`: Knowledge base document management module.
- `tool-service`: Agent tool calling module.
- `user-service`: User, role, and permission module.
- `common`: Shared kernel, common DTOs, exceptions, constants, and utilities.

## Local Infrastructure

```bash
docker compose up -d
```

## Build

```bash
mvn clean package
```

## Run

```bash
mvn -pl agent-core spring-boot:run
```
