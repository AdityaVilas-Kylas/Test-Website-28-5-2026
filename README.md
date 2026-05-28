# Basic User Management Website

Beginner internship task for learning how a simple frontend talks to a Java REST backend.

## Scope

Build only these three features:

1. Create a user
2. List all users
3. Update an existing user

Do not add login, authentication, roles, delete user, search, filters, pagination, database integration, external APIs, dashboards, frameworks, or advanced UI styling.

## Tech Stack

- Frontend: HTML, CSS, JavaScript
- Backend: Java
- API style: REST
- Data storage: in-memory list inside the Java backend
- External API: GoREST is called only by the Java backend when creating or updating users

No Spring Boot, Maven, React, or database is needed for this version.

## Planned File Structure

```text
frontend/
  index.html
  style.css
  script.js

backend/
  UserApiServer.java
```

## Planned APIs

Frontend calls the local Java backend:

```text
POST /users       Create user
GET  /users       List users
PUT  /users/{id}  Update user
```

The Java backend calls GoREST internally for create and update operations. The frontend does not contain the GoREST API URLs or access token.

The users table starts empty and shows only users created through this app during the current backend session.

## Goal

Keep the project small and easy to understand. The main goal is to learn the basic REST API flow between a plain JavaScript frontend, a Java backend, and an external REST API.
