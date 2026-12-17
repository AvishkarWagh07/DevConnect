# DevConnect API - Lab 01

Group A starter: github.com/ayushsharmasst/DevConnect-2

This repo completes the Developer and Project modules end to end. Request and response DTOs
are used at every controller boundary, the service layer does the mapping, and the queries
live in the repositories. Nothing returns a JPA entity straight out of a controller anymore.

## What was done

- Developer module: create, list all, get by id, skill search, full update (PUT), partial update (PATCH)
- Project module: create, list all, get by id, skill search, projects by developer id, full update (PUT), partial update (PATCH)
- Request DTOs for create/PUT and separate DTOs for PATCH, response DTOs for single and list results
- Service layer builds entities from the DTOs and maps saved/loaded entities back to response DTOs
- Repository queries: derived methods plus JPQL for the two skill searches and projects-by-developer

## Setting up the database

Local postgres was used. Create the db and user once:

```sql
CREATE DATABASE devconnecta;
CREATE USER devconnect_a WITH PASSWORD 'yourpassword';
GRANT ALL PRIVILEGES ON DATABASE devconnecta TO devconnect_a;
```

The connection details are in `src/main/resources/application.properties`. The username and
password come from the `DB_USERNAME` and `DB_PASSWORD` environment variables, so the real
password is not committed. Set them before running:

```
export DB_USERNAME=devconnect_a
export DB_PASSWORD=yourpassword
```

`ddl-auto=update` means the tables get created/updated on startup, so no manual schema work
is needed. Change the url/username in the properties file to match your machine.

## Running

```
./mvnw spring-boot:run
```

App comes up on http://localhost:8080. The `/health` endpoint is a quick way to check it's alive.

## Endpoints

Base path for developers is `/api/v1/developers`, for projects `/api/v1/projects`.

### Developer

| Method | Path | Body / Query | Returns |
|--------|------|--------------|---------|
| POST | `/api/v1/developers` | `CreateDeveloperRequestDTO` | 201 + `DeveloperResponseDTO`, 409 if email/phone taken |
| GET | `/api/v1/developers` | - | 200 + list of `DeveloperResponseDTO` (empty list if none) |
| GET | `/api/v1/developers/{id}` | - | 200 + `DeveloperResponseDTO`, 404 if unknown |
| GET | `/api/v1/developers/search` | `?skill=java` | 200 + list, empty if nothing matches |
| PUT | `/api/v1/developers/{id}` | `CreateDeveloperRequestDTO` | 200 + updated, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | `PatchDeveloperRequestDTO` | 200 + updated, 404, 409 |

CreateDeveloperRequestDTO / PUT body fields:
- name, email, phoneNumber, bio, githubUrl, linkedInUrl, yearsOfExperience, skills

PatchDeveloperRequestDTO fields (all optional):
- name, email, phoneNumber, bio, githubUrl, linkedInUrl, yearsOfExperience, skills

DeveloperResponseDTO fields:
- id, name, email, bio, yearsOfExperience, githubUrl, linkedinUrl, skills, activeProjectCount, createdAt, updatedAt

### Project

| Method | Path | Body / Query | Returns |
|--------|------|--------------|---------|
| POST | `/api/v1/projects` | `CreateProjectRequestDTO` | 201 + `ProjectResponseDTO`, 409 on duplicate title for the same owner, 404 if owner missing |
| GET | `/api/v1/projects` | - | 200 + list |
| GET | `/api/v1/projects/{id}` | - | 200 + one, 404 if unknown |
| GET | `/api/v1/projects/search` | `?skill=java` | 200 + list, empty if nothing matches |
| GET | `/api/v1/projects/developers/{id}` | - | 200 + list of that developer's projects, 404 if developer unknown |
| PUT | `/api/v1/projects/{id}` | `CreateProjectRequestDTO` | 200 + updated, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | `PatchProjectRequestDTO` | 200 + updated, 404, 409 |

CreateProjectRequestDTO / PUT body fields:
- projectTitle, description, githubUrl, ownerId, techStack

PatchProjectRequestDTO fields (all optional):
- projectTitle, description, githubUrl, techStack

ProjectResponseDTO fields:
- id, projectTitle, description, githubUrl, ownerId, ownerName, techStack, createdAt

## How PATCH behaves

PATCH only touches the fields that are actually present in the JSON. A field that is left out
stays exactly as it was in the database. Related records are sent as plain values: `skills` /
`techStack` as a list of names, and a project's owner as `ownerId`.

Explicit `null` is treated the same as "not sent", so it leaves the field unchanged. There is no
way to blank a field out through PATCH on purpose. If that is needed later, the DTO fields would
have to be wrapped in `Optional`.

## Checks that were run

- Create a developer, then read it back, then list all
- Full update via PUT and confirm every field changed
- Partial update via PATCH and confirm the fields that were not sent did not move
- Skill search with a matching name, and with a name that matches nothing
- Projects for a developer, plus an unknown developer id (404)
- Unknown id on get (404), duplicate email/phone on create (409), duplicate project title for the
  same owner (409)
- Data survives a restart because it is written to postgres, not kept in memory

Statuses are set in the controllers. The service throws `ResourceNotFoundException` or
`DuplicateResourceException`, and the controller catches them and answers 404 or 409. No global
exception handler was added (out of scope for Lab 01).

## Notes / not done

- Bean Validation annotations are on the create and PUT DTOs only. PATCH DTOs are intentionally
  left unvalidated because their fields are optional. Validation is not required for this lab.
- No global exception handler (out of scope for Lab 01).
- No authentication or pagination (out of scope).
- `ProjectMember` had `@ManyToMany` on top of `@JoinColumn`, which stops Hibernate from starting.
  It was changed to `@ManyToOne` (a membership row belongs to one developer and one project).
  Membership endpoints are not part of this lab.
