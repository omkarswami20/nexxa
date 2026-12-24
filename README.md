# NexaShop

A multi-role shop: customers buy, sellers list products, and admins verify sellers.

| Part | Stack |
|---|---|
| Backend (`server/`) | Java 21, Spring Boot 3.4, Spring Security (JWT), Spring Data JPA, MySQL, Redis, Java Mail, springdoc OpenAPI |
| Frontend (`nexafront/`) | React 19, Vite, Redux Toolkit / RTK Query, MUI, React Router |

## Structure

```
server/       Spring Boot API (controller, service, repository, entity, dto, security, config)
  swagger/    openapi.json, rewritten by the tests
nexafront/    React storefront
docs/         Guides and reference (start at docs/README.md)
```

## Quick start

Backend (needs JDK 21, Maven, MySQL and Redis):

```bash
cd server
cp application-local.properties.example application-local.properties   # fill in the values
mvn spring-boot:run
```

Frontend:

```bash
cd nexafront
npm install
npm run dev
```

The API runs on http://localhost:8080 (Swagger UI: `/swagger-ui/index.html`), the storefront on http://localhost:5173.
