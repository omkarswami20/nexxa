# Backend setup

## Requirements
JDK 21, Maven 3.9+, MySQL 8 (or a compatible service such as TiDB) and Redis on `localhost:6379`.

## Configuration
No secrets are stored in git. Put them in `server/application-local.properties` (ignored by git), or set the environment variables.

| Property | Environment variable | Notes |
|---|---|---|
| `spring.datasource.url` | `DB_URL` | JDBC URL |
| `spring.datasource.username` | `DB_USERNAME` | |
| `spring.datasource.password` | `DB_PASSWORD` | |
| `spring.mail.username` | `MAIL_USERNAME` | |
| `spring.mail.password` | `MAIL_PASSWORD` | For Gmail, an app password |
| `app.sms.api.key` | `SMS_API_KEY` | Leave empty to skip SMS |
| `app.jwt.secret` | `JWT_SECRET` | At least 32 characters |
| `app.admin.password` | `ADMIN_PASSWORD` | Creates the first admin; empty creates none |

Run Maven from `server/`, so the local file is found.

## Tests
`mvn test` uses an in-memory H2 database and mocks Redis and mail. It also rewrites `swagger/openapi.json`.
