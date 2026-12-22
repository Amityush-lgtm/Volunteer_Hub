# Request checklist

Requests for all 13 endpoints, with the expected results.

1. Start with an **empty database**, because the requests use IDs 1 and 2. If you have run the app before, see
   "Reset" in the [README](README.md#database); it permanently removes existing records.
2. Start the app with `./mvnw spring-boot:run`.
3. Run the requests **in order** in a Bash-compatible shell. `curl -i` prints the status code first. The comment above each command is
   the status to expect.

## Create

- [ ] **1. Create the sample profile**

  Expect: `201` with a generated `id` of 1

  ```bash
  # 201
  curl -i -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' -d '{"organizationName": "River Cleanup Collective", "contactEmail": "river-team@example.test", "mission": "Organizes riverside cleanups", "causes": ["environment"]}'
  ```

- [ ] **2. Create the sample listing**

  Expect: `201` with `ownerId` 1

  ```bash
  # 201
  curl -i -X POST localhost:8080/api/listings -H 'Content-Type: application/json' -d '{"title": "Riverside sorting shift", "description": "Saturday 09:00 at the east entrance", "causeTags": ["cleanup"], "ownerId": 1}'
  ```

## Read and search

- [ ] **3. List all records**

  Expect: `200`; each array holds one record, with DTO fields only

  ```bash
  # 200
  curl -i localhost:8080/api/profiles
  
  # 200
  curl -i localhost:8080/api/listings
  ```

- [ ] **4. Get each record by ID**

  Expect: `200` with the sample data

  ```bash
  # 200
  curl -i localhost:8080/api/profiles/1
  
  # 200
  curl -i localhost:8080/api/listings/1
  ```

- [ ] **5. Search profiles by tag, in a different case**

  Expect: `200`; the profile appears once

  ```bash
  # 200
  curl -i 'localhost:8080/api/profiles/search?tag=EnViRonMent'
  ```

- [ ] **6. Search listings by tag, in a different case**

  Expect: `200`; the listing appears once

  ```bash
  # 200
  curl -i 'localhost:8080/api/listings/search?tag=CLEANUP'
  ```

- [ ] **7. Search with part of a tag**

  Expect: `200` with `[]`

  ```bash
  # 200
  curl -i 'localhost:8080/api/profiles/search?tag=envir'
  
  # 200
  curl -i 'localhost:8080/api/listings/search?tag=clean'
  ```

- [ ] **8. Search with an unknown tag**

  Expect: `200` with `[]`

  ```bash
  # 200
  curl -i 'localhost:8080/api/profiles/search?tag=unknown'
  
  # 200
  curl -i 'localhost:8080/api/listings/search?tag=unknown'
  ```

- [ ] **9. Find listings by owner**

  Expect: `200` with the sample listing

  ```bash
  # 200
  curl -i localhost:8080/api/listings/by-owner/1
  ```

- [ ] **10. Find listings for an owner who has none**

  Expect: the new profile gets `id` 2, then `200` with `[]`

  ```bash
  # 201
  curl -i -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' -d '{"organizationName": "Park Friends", "contactEmail": "park@example.test", "causes": ["parks"]}'
  
  # 200
  curl -i localhost:8080/api/listings/by-owner/2
  ```

- [ ] **11. Find listings for an unknown owner**

  Expect: `404`

  ```bash
  # 404
  curl -i localhost:8080/api/listings/by-owner/999999
  ```

## Update

- [ ] **12. Replace each record (PUT)**

  Expect: `200`; every field has the new value and `id` is still 1

  ```bash
  # 200
  curl -i -X PUT localhost:8080/api/profiles/1 -H 'Content-Type: application/json' -d '{"organizationName": "River Collective", "contactEmail": "river-team@example.test", "mission": "Protects local rivers", "causes": ["water"]}'
  
  # 200
  curl -i -X PUT localhost:8080/api/listings/1 -H 'Content-Type: application/json' -d '{"title": "Riverside planting shift", "description": "Sunday 10:00 at the west entrance", "causeTags": ["planting"], "ownerId": 1}'
  ```

- [ ] **13. PUT with a required field missing**

  Expect: `400`

  ```bash
  # 400: no contactEmail or causes
  curl -i -X PUT localhost:8080/api/profiles/1 -H 'Content-Type: application/json' -d '{"organizationName": "River Collective"}'
  
  # 400: no ownerId
  curl -i -X PUT localhost:8080/api/listings/1 -H 'Content-Type: application/json' -d '{"title": "Riverside planting shift", "description": "Sunday 10:00", "causeTags": []}'
  ```

- [ ] **14. Change one field (PATCH)**

  Expect: `200`; only the supplied field changes

  ```bash
  # 200
  curl -i -X PATCH localhost:8080/api/profiles/1 -H 'Content-Type: application/json' -d '{"mission": "Cleans rivers every weekend"}'
  
  # 200
  curl -i -X PATCH localhost:8080/api/listings/1 -H 'Content-Type: application/json' -d '{"title": "Morning planting shift"}'
  ```

- [ ] **15. PATCH with an explicit `null`**

  Expect: `200`; nothing changes, because `null` means "not supplied"

  ```bash
  # 200
  curl -i -X PATCH localhost:8080/api/profiles/1 -H 'Content-Type: application/json' -d '{"mission": null, "causes": null}'
  
  # 200
  curl -i -X PATCH localhost:8080/api/listings/1 -H 'Content-Type: application/json' -d '{"description": null, "ownerId": null}'
  ```

## Errors

- [ ] **16. Blank required field or malformed email**

  Expect: `400`

  ```bash
  # 400: blank name
  curl -i -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' -d '{"organizationName": " ", "contactEmail": "new@example.test", "causes": ["parks"]}'
  
  # 400: malformed email
  curl -i -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' -d '{"organizationName": "Park Friends", "contactEmail": "not-an-email", "causes": ["parks"]}'
  
  # 400: blank title
  curl -i -X POST localhost:8080/api/listings -H 'Content-Type: application/json' -d '{"title": "", "description": "Saturday 09:00 at the east entrance", "causeTags": ["cleanup"], "ownerId": 1}'
  ```

- [ ] **17. Malformed JSON**

  Expect: `400`

  ```bash
  # 400
  curl -i -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' -d '{"organizationName": '
  
  # 400
  curl -i -X POST localhost:8080/api/listings -H 'Content-Type: application/json' -d '{"title": '
  ```

- [ ] **18. Unknown ID**

  Expect: `404`

  ```bash
  # 404
  curl -i localhost:8080/api/profiles/999999
  
  # 404
  curl -i -X PUT localhost:8080/api/profiles/999999 -H 'Content-Type: application/json' -d '{"organizationName": "River Cleanup Collective", "contactEmail": "new@example.test", "mission": "Organizes riverside cleanups", "causes": ["environment"]}'
  
  # 404
  curl -i -X PATCH localhost:8080/api/profiles/999999 -H 'Content-Type: application/json' -d '{"mission": "Any"}'
  
  # 404
  curl -i localhost:8080/api/listings/999999
  
  # 404
  curl -i -X PUT localhost:8080/api/listings/999999 -H 'Content-Type: application/json' -d '{"title": "Riverside sorting shift", "description": "Saturday 09:00 at the east entrance", "causeTags": ["cleanup"], "ownerId": 1}'
  
  # 404
  curl -i -X PATCH localhost:8080/api/listings/999999 -H 'Content-Type: application/json' -d '{"title": "Any"}'
  ```

- [ ] **19. Listing with an unknown owner**

  Expect: `404`

  ```bash
  # 404
  curl -i -X POST localhost:8080/api/listings -H 'Content-Type: application/json' -d '{"title": "Riverside sorting shift", "description": "Saturday 09:00 at the east entrance", "causeTags": ["cleanup"], "ownerId": 999999}'
  
  # 404
  curl -i -X PATCH localhost:8080/api/listings/1 -H 'Content-Type: application/json' -d '{"ownerId": 999999}'
  ```

- [ ] **20. Create a profile with an email already in use**

  Expect: `409`, even though the case differs

  ```bash
  # 409
  curl -i -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' -d '{"organizationName": "Copycat", "contactEmail": "RIVER-TEAM@example.test"}'
  ```

- [ ] **21. Change the second profile's email to the first one's**

  Expect: `409`

  ```bash
  # 409
  curl -i -X PUT localhost:8080/api/profiles/2 -H 'Content-Type: application/json' -d '{"organizationName": "Park Friends", "contactEmail": "river-team@example.test", "causes": ["parks"]}'
  
  # 409
  curl -i -X PATCH localhost:8080/api/profiles/2 -H 'Content-Type: application/json' -d '{"contactEmail": "river-team@example.test"}'
  ```

- [ ] **22. PUT a profile with its own current email**

  Expect: `200`, not `409`

  ```bash
  # 200
  curl -i -X PUT localhost:8080/api/profiles/1 -H 'Content-Type: application/json' -d '{"organizationName": "River Cleanup Collective", "contactEmail": "river-team@example.test", "mission": "Organizes riverside cleanups", "causes": ["environment"]}'
  ```

## Restart

- [ ] **23. Records survive a restart**

  Expect: stop the app, start it again, then `200` with the same records as before (two profiles, one listing)

  ```bash
  # 200
  curl -i localhost:8080/api/profiles
  
  # 200
  curl -i localhost:8080/api/listings
  
  # 200
  curl -i localhost:8080/api/listings/by-owner/1
  ```
