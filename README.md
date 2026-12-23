# StudySync Backend

Spring Boot REST API for StudySync, a collaborative study community. The backend uses Java 17, Spring Data JPA, Spring Security/JWT, and MySQL.

## Run locally

1. Configure a MySQL database and update `spring.datasource` in `src/main/resources/application.yml` (or provide environment-specific settings).
2. Set `DB_EMAIL` and `DB_PASSWORD` for the configured mail provider.
3. Run the application:
   ```sh
   bash ./mvnw spring-boot:run
   ```

The API is rooted at `/api/v1`. Authenticated requests use `Authorization: Bearer <token>`. Set the frontend's API base URL to `http://localhost:8080/api/v1` for local development.

## Study workspace API

All study workspace routes require authentication. Group sessions and resources are visible only to members of the associated group.

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/subGroup/mine` | List the signed-in user's groups |
| `GET` | `/study/sessions?groupId=&page=0&size=20` | Page upcoming sessions across joined groups |
| `POST` | `/study/sessions` | Schedule a session for a joined group |
| `POST` | `/study/sessions/{id}/join` | Join a session |
| `DELETE` | `/study/sessions/{id}/join` | Leave a session |
| `DELETE` | `/study/sessions/{id}` | Cancel a session as its organizer |
| `POST` | `/study/focus` | Save a completed focus block (1–240 minutes) |
| `GET` | `/study/focus` | Page personal focus history |
| `GET` | `/study/focus/summary` | Get today's, this week's, and lifetime focus totals |
| `GET` | `/study/resources?groupId=&page=0&size=20` | Browse resources from joined groups |
| `POST` | `/study/resources` | Share a resource link with a group |
| `POST` | `/study/resources/{id}/save` | Save a resource |
| `DELETE` | `/study/resources/{id}/save` | Remove a saved resource |
| `GET` | `/study/resources/saved` | Browse the signed-in user's saved resources |

Requests that include a date/time use ISO-8601 timestamps. Pagination sizes are limited to 100. Session and resource URLs must use HTTP or HTTPS.

## Verify

```sh
bash ./mvnw test
```
