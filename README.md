# Volunteer Shift Hub (Lab 02)

A directory of organizers (`OrganizerProfile`) and the volunteer shifts they list (`VolunteerShift`).
Spring Boot, Spring Data JPA, and a file-based H2 database (`./data/`), so records survive a restart.

Run it with `./mvnw spring-boot:run`. The API listens on `http://localhost:8080`.

## Endpoints

| Method | Path | Controller method |
|---|---|---|
| POST | `/api/profiles` | `create` |
| GET | `/api/profiles` | `findAll` |
| GET | `/api/profiles/{id}` | `findById` |
| PUT | `/api/profiles/{id}` | `replace` |
| PATCH | `/api/profiles/{id}` | `patch` |
| GET | `/api/profiles/search?tag=...` | `searchByTag` |
| POST | `/api/listings` | `create` |
| GET | `/api/listings` | `findAll` |
| GET | `/api/listings/{id}` | `findById` |
| PUT | `/api/listings/{id}` | `replace` |
| PATCH | `/api/listings/{id}` | `patch` |
| GET | `/api/listings/search?tag=...` | `searchByTag` |
| GET | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` |

Status codes: `201` for create, `200` for reads and updates, `400` for invalid input, `404` for a missing
record or owner, and `409` for a contact email that another profile already uses.
A search or list with no matches returns `[]`.

## Records

**OrganizerProfile:** `id` (generated), `organizationName`, `contactEmail` (unique), `mission`, `causes` (the profile's tags).

**VolunteerShift:** `id` (generated), `title`, `description` (assignment and meeting details), `causeTags`, `ownerId`
(the organizer profile that owns the listing; it must exist).

## Rules

- **Emails** are trimmed and stored in lower case, so `River-Team@Example.test` and `river-team@example.test`
  count as the same email (`409`).
- **Tag search** matches a whole tag and ignores case: `Environment` finds `environment`, but `envir` finds nothing.
  Each record appears at most once in the results.
- **Tags** are trimmed, and duplicates within one record are dropped.
- **PUT** supplies the full editable state. Profiles: `organizationName`, `contactEmail` and `causes` are required
  (`[]` clears the causes); a missing or `null` `mission` clears it. Listings: `title`, `description`, `causeTags`
  and `ownerId` are required. A different `ownerId` moves the listing to that profile. The generated `id` never changes.
- **PATCH** changes only the fields you supply.

### How PATCH handles explicit `null`

A field that is **missing** and a field that is **explicitly `null`** are treated the same way: **the stored value
is left unchanged**. So `{"mission": null}` does nothing. To clear a value on purpose:

| Field | To clear it with PATCH |
|---|---|
| `mission` | send `""` (it is stored as `null`) |
| `causes` / `causeTags` | send `[]` |
| `organizationName`, `contactEmail`, `title`, `description` | cannot be cleared; a blank value returns `400` |
| `ownerId` | cannot be cleared; it must refer to an existing profile (`404` otherwise) |

## Sample walkthrough

```bash
# 1. Create the profile  -> 201, id 1
curl -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' -d '{
  "organizationName": "River Cleanup Collective",
  "contactEmail": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]}'

# 2. Create the listing under that profile  -> 201
curl -X POST localhost:8080/api/listings -H 'Content-Type: application/json' -d '{
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "ownerId": 1}'

# 3. Find each record by tag (case does not matter)
curl 'localhost:8080/api/profiles/search?tag=Environment'
curl 'localhost:8080/api/listings/search?tag=CLEANUP'

# 4. Retrieve the listing through its owner
curl localhost:8080/api/listings/by-owner/1

# PATCH one field; the rest is preserved
curl -X PATCH localhost:8080/api/profiles/1 -H 'Content-Type: application/json' -d '{"mission": "Cleans rivers every weekend"}'
```
