# Students Manager

Spring Boot 4.1 CRUD app (Java 25, H2 in-memory, Spring Data JPA) with a vanilla-JS single-page UI.

Run: `mvn spring-boot:run`, then open http://localhost:8080

## API
| Method | Path | Description |
|---|---|---|
| GET | `/api/students` | List students |
| GET | `/api/students/{id}` | Get one |
| POST | `/api/students` | Create (201) |
| PUT | `/api/students/{id}` | Update |
| DELETE | `/api/students/{id}` | Delete (204) |

Body: `{"name": "Alice", "age": 12, "studentClass": "7A"}`. Errors use RFC 7807 `ProblemDetail`.
(`class` is a Java keyword, so the field is named `studentClass`.)

Tests: `mvn test`
