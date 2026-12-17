# DevConnect API (Lab 01 — Group A)

Spring Boot REST API for **Developer**, **Project**, and **Skill** modules backed by PostgreSQL and Spring Data JPA.

## Setup & Running Locally

1. Start PostgreSQL on `localhost:5432` with database `devconnecta` and user `devconnect_a` (or update `src/main/resources/application.properties` locally without committing secrets):
   ```bash
   docker run --name devconnect-postgres \
     -e POSTGRES_DB=devconnecta \
     -e POSTGRES_USER=devconnect_a \
     -e POSTGRES_PASSWORD=scaler123 \
     -p 5432:5432 \
     -d postgres:16
   ```
2. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   The API listens on `http://localhost:8080`.

## Endpoints

### Skills (`/api/skills`)
| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/skills` | Create a skill (`201 Created`, `409 Conflict` if duplicate) |
| `GET` | `/api/skills` | List all skills |
| `GET` | `/api/skills/{id}` | Get skill by ID (`404 Not Found` if missing) |

### Developers (`/api/developers`)
| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/developers` | Create developer (`201 Created`, `409 Conflict` on duplicate email/phone) |
| `GET` | `/api/developers` | List all developers |
| `GET` | `/api/developers/{id}` | Get developer by ID (`404 Not Found` if missing) |
| `PUT` | `/api/developers/{id}` | Full update (replaces all fields; `name`, `email`, `phoneNumber` required) |
| `PATCH` | `/api/developers/{id}` | Partial update (omitted/`null` fields remain unchanged) |
| `GET` | `/api/developers/search?skill=` | Search developers by skill (case-insensitive, distinct) |
| `DELETE` | `/api/developers/{id}` | Delete developer (`204 No Content`) |

### Projects (`/api/projects`)
| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/projects` | Create project (`201 Created`; resolves `ownerDeveloperId` and `requiredSkillIds`) |
| `GET` | `/api/projects` | List all projects |
| `GET` | `/api/projects/{id}` | Get project by ID (`404 Not Found` if missing) |
| `PUT` | `/api/projects/{id}` | Full update (replaces all mutable fields; preserves `id`, `owner`, `members`, `createdAt`) |
| `PATCH` | `/api/projects/{id}` | Partial update (omitted/`null` fields remain unchanged) |
| `GET` | `/api/projects/search?skill=` | Search projects by skill (case-insensitive, distinct) |
| `GET` | `/api/projects/developers/{id}` | List projects owned by or joined by developer ID |
| `POST` | `/api/projects/{projectId}/apply` | Apply developer to an `OPEN` project (`202 Accepted`) |
| `DELETE` | `/api/projects/{id}` | Delete project (`204 No Content`) |

## Request & Response DTO Contracts
- **Developer**: `CreateDeveloperRequest` / `UpdateDeveloperRequest` (`name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUsername`, `linkedinUrl`, `skills`) → `DeveloperResponse` (`id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUsername`, `linkedinUrl`, `skills`, `createdAt`, `updatedAt`).
- **Project**: `CreateProjectRequest` (`title`, `description`, `ownerDeveloperId`, `maxTeamSize`, `deadline`, `repositoryUrl`, `requiredSkillIds`), `UpdateProjectRequest`, `PatchProjectRequest`, `ProjectApplicationRequest` (`applicantDeveloperId`, `applicationMessage`) → `ProjectResponse` (`id`, `title`, `description`, `owner` `{id, name}`, `maxTeamSize`, `currentMemberCount`, `deadline`, `repositoryUrl`, `status`, `members`, `skills`, `createdAt`, `updatedAt`).
- **Skill**: `CreateSkillRequest` (`name`, `category`, `description`) → `SkillResponse` (`id`, `name`, `category`, `description`).

> **PATCH `null` handling:** For both `/api/developers/{id}` and `/api/projects/{id}`, any omitted or explicitly `null` field in the `PATCH` payload is ignored and the existing stored value is preserved.

## Verification & Postman Collection

Import [`DevConnect.postman_collection.json`](./DevConnect.postman_collection.json) into Postman (with `baseUrl = http://localhost:8080`) to run the full API checklist:

- [x] Project compiles cleanly (`./mvnw test-compile`)
- [ ] Start PostgreSQL (`devconnecta`) and run `./mvnw spring-boot:run`
- [ ] Create, retrieve by ID, and list Skills, Developers, and Projects
- [ ] Full update (`PUT`) and partial update (`PATCH`, confirming untouched fields remain unchanged)
- [ ] Skill-based search (`GET .../search?skill=`) with matching and non-matching skills (returns distinct results)
- [ ] Projects by developer ID (`GET /api/projects/developers/{id}`)
- [ ] Error cases: unknown ID (`404 Not Found`), duplicate email/phone or duplicate project title for owner (`409 Conflict`), and project application rules (`POST /api/projects/{projectId}/apply`)
