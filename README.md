# TaskBoard API

Spring Boot API written in Kotlin. It exposes a small task board with create, list, update status, and delete operations using in-memory storage.

## Stack

- Spring Boot
- Kotlin
- Maven
- Bean Validation

## Run

```bash
mvn spring-boot:run
```

## Endpoints

```http
GET /api/tasks
POST /api/tasks
PATCH /api/tasks/{id}
DELETE /api/tasks/{id}
```

Example body for creating a task:

```json
{
  "title": "Publish the first release"
}
```

Example body for updating status:

```json
{
  "status": "DONE"
}
```
