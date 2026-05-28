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
- Data storage: in-memory list

No Spring Boot, Maven, React, or database is needed for this version.

## Planned File Structure

```text
frontend/
  index.html
  style.css
  script.js

backend/
  User.java
  UserStore.java
  UserApiServer.java
```

## Planned APIs

```text
POST /users       Create user
GET  /users       List users
PUT  /users/{id}  Update user
```

## Goal

Keep the project small and easy to understand. The main goal is to learn the basic REST API flow between a plain JavaScript frontend and a Java backend.
