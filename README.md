# ContactList API

A Java 21 / Spring Boot REST API for a personal contact directory. It stores people and their related contact methods and powers the [Angular client](https://github.com/Sanluis94/ContactList-Front-end).

## Run locally

Requirements: JDK 21 and Maven 3.9+. From the repository root:

```sh
cd ContactList
mvn spring-boot:run
```

The API runs on `http://localhost:8080`. Open `/swagger-ui.html` for interactive API documentation, or read `/v3/api-docs`. The default H2 database is in-memory; restarting the service resets records. For an opt-in persistent local demo, run:

```sh
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

This stores an H2 file under `ContactList/data/` when started from the Maven project directory. This app has no authentication or authorization; keep it local and use fictitious records only.

## Request contract

| Method | People | Contacts | Successful response |
| --- | --- | --- | --- |
| GET | `/api/people` | `/api/contacts` | 200 JSON array |
| GET | `/api/people/{id}` | `/api/contacts/{id}` | 200 JSON object |
| POST | `/api/people` | `/api/contacts` | 201 JSON + Location for people; 200 text for standalone contacts |
| PUT | `/api/people/{id}` | `/api/contacts/{id}` | 200 text |
| DELETE | `/api/people/{id}` | `/api/contacts/{id}` | 200 text |

People are ordered by name and ID. Name, email and phone are required. For person updates, omitting `contacts` leaves the collection untouched; supplying an array replaces it, and an empty array clears it. Standalone contact creation requires a valid existing `personId`. Invalid inputs return 400, and missing records return 404, both as JSON problem details.

## Verify

From the Maven project directory, run `mvn test`. To check the actual running HTTP app, run `python scripts/smoke.py` from the repository root after starting the API. Pass `http://localhost:4200` as the argument to check the same flow through the Angular development proxy. The check creates and cleans up one fictitious contact record.
