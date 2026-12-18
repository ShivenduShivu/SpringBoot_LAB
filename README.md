# DevConnect API – Lab 01

**Group:** A (starter: github.com/ayushsharmasst/DevConnect-2)

## Setup
1. Install PostgreSQL and create the database and user:
   ```sql
   CREATE DATABASE devconnecta;
   CREATE USER devconnect_a WITH PASSWORD '<your-password>';
   GRANT ALL PRIVILEGES ON DATABASE devconnecta TO devconnect_a;
   ```
2. Credentials are read from environment variables (no password is committed):
   `DB_URL` (default `jdbc:postgresql://localhost:5432/devconnecta`), `DB_USERNAME` (default `devconnect_a`), `DB_PASSWORD` (required).
3. Run: `./mvnw spring-boot:run` (port 8080). Tables are created by `ddl-auto=update`.
4. Skills have no endpoint in this lab; insert some to reference by ID:
   ```sql
   INSERT INTO skills (name, category) VALUES ('Java','Backend'), ('React','Frontend');
   ```

## Endpoints
| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | /api/v1/developers | CreateDeveloperRequestDTO | 201 | 409 duplicate email/phone, 404 unknown skill ID |
| GET | /api/v1/developers | – | 200 (list, may be empty) | |
| GET | /api/v1/developers/{id} | – | 200 | 404 |
| GET | /api/v1/developers/search?skill=Java | – | 200 (list, may be empty) | |
| PUT | /api/v1/developers/{id} | UpdateDeveloperRequestDTO | 200 | 404, 409 |
| PATCH | /api/v1/developers/{id} | PatchDeveloperRequestDTO | 200 | 404, 409 |
| POST | /api/v1/projects | CreateProjectRequestDTO | 201 | 404 unknown owner/skill, 409 duplicate title for owner |
| GET | /api/v1/projects | – | 200 | |
| GET | /api/v1/projects/{id} | – | 200 | 404 |
| GET | /api/v1/projects/search?skill=Java | – | 200 | |
| GET | /api/v1/projects/developers/{developerId} | – | 200 (projects owned or joined) | 404 unknown developer |
| PUT | /api/v1/projects/{id} | UpdateProjectRequestDTO | 200 | 404, 409 |
| PATCH | /api/v1/projects/{id} | PatchProjectRequestDTO | 200 | 404, 409 |

## Request / response fields
**Developer requests** (create / PUT / PATCH): `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skillIds` (list of existing skill IDs).
Create uses Bean Validation annotations from the starter (`@Valid`).

**DeveloperResponse:** `developerId`, `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills` ([`{id, name, category}`]), `createdAt`, `updatedAt`.

**Project requests:** create = `projectTitle`, `description`, `githubUrl`, `ownerId`, `techStackSkillIds`. PUT / PATCH = same without `ownerId` (owner is fixed after creation).

**ProjectResponse:** `projectId`, `projectTitle`, `description`, `githubUrl`, `owner` (`{developerId, name, email}`), `techStack` ([`{id, name, category}`]), `createdAt`.

IDs, `createdAt` and `updatedAt` are server-controlled and never read from requests. Related records are returned as summary DTOs (no nested entity graphs).

### PUT vs PATCH
- **PUT** replaces every editable field. Optional fields that are omitted (`githubUrl`, `linkedInUrl`, skill lists) are cleared.
- **PATCH** applies only non-null fields. Omitted fields **and explicit `null` values** are both treated as "no change", so a field cannot be cleared via PATCH (use PUT). Sending `skillIds: []` clears skills.

## Duplicate / relationship rules
- Developer email and phone number must be unique (409 on create/update).
- A developer cannot own two projects with the same title (case-insensitive, 409).
- Owner and skill IDs are resolved through repositories; unknown IDs return 404.
- Skill searches use `SELECT DISTINCT` JPQL joins so results contain no duplicates.

## Checks
Postman collection: `DevConnect.postman_collection.json` (create, retrieve, list, PUT, PATCH, search match/no-match, projects by developer, unknown ID, duplicate conflict).

- Verified: project compiles (`./mvnw compile`).
- **Not yet verified:** the Postman checks against a running PostgreSQL instance, and persistence across restart. Run the collection in order after setting up the DB.

## Fixes made to the starter
- `ProjectMember.developer/project` changed from `@ManyToMany` to `@ManyToOne` (the original mapping was invalid with a single join column).
- Added `yearsOfExperience` to `Developer` (it was already in the create DTO).
- Removed a broken native query and the invalid `LOWER(s)` JPQL in `DeveloperRepository`.
