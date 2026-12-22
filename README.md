# Volunteer Shift Hub (Lab 02)

A REST API for a directory of organizers (`OrganizerProfile`) and the volunteer shifts they list (`VolunteerShift`).
Built with Spring Boot, Spring Data JPA and a file-based H2 database.

- [Setup](#setup)
- [Database](#database)
- [Endpoints](#endpoints)
- [Examples](#examples)
- [DTO decisions](#dto-decisions)
- [Verification results](#verification-results)

## Setup

You need **Java 21**. Maven and the database need no separate installation: the Maven wrapper is included, and H2 runs
inside the application.

```bash
git clone https://github.com/Amityush-lgtm/Volunteer_Hub.git
cd Volunteer_Hub
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080`. If that port is taken, choose another:

```bash
SERVER_PORT=8081 ./mvnw spring-boot:run
```

## Database

The database is created on first start. Its settings are in `src/main/resources/application.properties`:

| Setting | Value |
|---|---|
| URL | `jdbc:h2:file:./data/volunteershifthub;AUTO_SERVER=TRUE` |
| Username | `sa` |
| Password | empty (local development only) |
| Schema | created and updated from the entities (`ddl-auto=update`) |

- **Location:** data is stored in `./data/`, relative to the directory you start the app from. Git ignores this folder.
- **Restarts:** records are kept when the application restarts.
- **Reset:** stop the application and delete the `data/` folder. This permanently removes all records.

## Endpoints

### Profiles

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/profiles` | Create a profile |
| GET | `/api/profiles` | List all profiles |
| GET | `/api/profiles/{id}` | Get one profile |
| PUT | `/api/profiles/{id}` | Replace a profile |
| PATCH | `/api/profiles/{id}` | Change some fields of a profile |
| GET | `/api/profiles/search?tag=...` | Find profiles by cause |

### Listings

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/listings` | Create a listing for an existing profile |
| GET | `/api/listings` | List all listings |
| GET | `/api/listings/{id}` | Get one listing |
| PUT | `/api/listings/{id}` | Replace a listing |
| PATCH | `/api/listings/{id}` | Change some fields of a listing |
| GET | `/api/listings/search?tag=...` | Find listings by cause tag |
| GET | `/api/listings/by-owner/{ownerId}` | List one profile's listings |

### Status codes

| Status | When |
|---|---|
| 200 | Successful read or update; a list or search with no matches returns `[]` |
| 201 | Successful create |
| 400 | Invalid input, such as a blank title, malformed email or malformed JSON |
| 404 | The record or the owner does not exist |
| 409 | Another profile already uses the contact email |

## Examples

These assume an empty database, so the first profile and the first listing both get ID 1.

**Create a profile**

```bash
curl -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' -d '{
  "organizationName": "River Cleanup Collective",
  "contactEmail": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]}'
```

Response, `201 Created`:

```json
{
  "id": 1,
  "organizationName": "River Cleanup Collective",
  "contactEmail": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```

**Create a listing for that profile**

```bash
curl -X POST localhost:8080/api/listings -H 'Content-Type: application/json' -d '{
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "ownerId": 1}'
```

Response, `201 Created`:

```json
{
  "id": 1,
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "ownerId": 1
}
```

**Read and search**

```bash
curl localhost:8080/api/profiles
curl localhost:8080/api/listings/1
curl 'localhost:8080/api/profiles/search?tag=Environment'
curl 'localhost:8080/api/listings/search?tag=CLEANUP'
curl localhost:8080/api/listings/by-owner/1
```

**Replace a listing (PUT)**

```bash
curl -X PUT localhost:8080/api/listings/1 -H 'Content-Type: application/json' -d '{
  "title": "Riverside planting shift",
  "description": "Sunday 10:00 at the west entrance",
  "causeTags": ["planting"],
  "ownerId": 1}'
```

**Change one field (PATCH)**

```bash
curl -X PATCH localhost:8080/api/profiles/1 -H 'Content-Type: application/json' -d '{
  "mission": "Cleans rivers every weekend"}'
```

[REQUESTS.md](REQUESTS.md) has a full request checklist covering every endpoint and error case.

## DTO decisions

Each resource has separate create, replace, patch and response DTOs. Controllers never accept or return entities.
IDs are generated: they appear only in responses, and no update can change them. A listing returns its `ownerId`
rather than the whole profile.

### Fields

| Profile field | Create | PUT | Limits |
|---|---|---|---|
| `organizationName` | required | required | 200 characters |
| `contactEmail` | required | required | valid email, 254 characters, unique |
| `mission` | optional | optional; leaving it out clears it | 2000 characters |
| `causes` | optional | required; `[]` clears it | 100 characters each |

| Listing field | Create | PUT | Limits |
|---|---|---|---|
| `title` | required | required | 200 characters |
| `description` | required | required | 4000 characters |
| `causeTags` | optional | required; `[]` clears it | 100 characters each |
| `ownerId` | required | required; a different ID moves the listing | must be an existing profile |

In PATCH every field is optional, and supplied values must meet the same limits.

### How PATCH handles explicit `null`

An explicit `null` means the same as leaving the field out: **the stored value is unchanged**. So `{"mission": null}`
does nothing. To clear a value on purpose:

| Field | To clear it with PATCH |
|---|---|
| `mission` | send `""` (stored as `null`) |
| `causes`, `causeTags` | send `[]` |
| `organizationName`, `contactEmail`, `title`, `description` | cannot be cleared; a blank value returns `400` |
| `ownerId` | cannot be cleared; an unknown ID returns `404` |

### Emails and tags

- **Emails** are stored in lower case, so `River-Team@Example.test` and `river-team@example.test` conflict (`409`).
- **Tags** are trimmed, and exact duplicates within a record are dropped.
- **Tag search** ignores case but matches the whole tag: `Environment` finds `environment`, while `envir` finds nothing.
  Each matching record is returned once.

## Verification results

Run on 22 December 2026 with Java 21, against the live application (commit `c5337e0`) and a new, empty H2 file database.
All checks passed.

| # | Check | Observed |
|---|---|---|
| 1 | Create the sample profile | 201, generated ID |
| 2 | Create the sample listing | 201, linked to the profile |
| 3 | List profiles and listings | 200, DTO fields only |
| 4 | Get each record by ID | 200 |
| 5 | Search profiles for `EnViRonMent` | 200, profile returned once |
| 6 | Search listings for `CLEANUP` | 200, listing returned once |
| 7 | Search with part of a tag | 200 `[]` |
| 8 | Search with an unknown tag | 200 `[]` |
| 9 | List the profile's listings by owner | 200, sample listing |
| 10 | Owner with no listings | 200 `[]` |
| 11 | Unknown owner | 404 |
| 12 | PUT a full body to each resource | 200, all fields replaced, same ID |
| 13 | PUT with a required field missing | 400 for each required field |
| 14 | PATCH one field on each resource | 200, other fields unchanged |
| 15 | PATCH with explicit `null` | 200, nothing changed |
| 16 | Blank required field or malformed email | 400 |
| 17 | Malformed JSON | 400 |
| 18 | GET, PUT and PATCH an unknown ID on both resources | 404 |
| 19 | Create a listing with an unknown owner | 404 (also on PUT and PATCH) |
| 20 | Create a profile with the same email in different case | 409 |
| 21 | PUT and PATCH a second profile to the first one's email | 409 |
| 22 | PUT a profile with its own current email | 200 |
| 23 | Restart the application and read the records again | Same records returned |
