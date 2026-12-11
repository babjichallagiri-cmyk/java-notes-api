# java-notes-api

A minimal REST API built with only the JDK's built-in `HttpServer` (Java 17). Notes are stored in memory.

## Run
```bash
java src/Main.java
```

## Endpoints
| Method | Path | Description |
|--------|------|-------------|
| GET | /notes | List all notes |
| POST | /notes | Create a note (plain text body) |
| DELETE | /notes/{id} | Delete a note |

## Try it
```bash
curl -X POST -d "Learn AWS Lambda" localhost:8080/notes
curl localhost:8080/notes
curl -X DELETE localhost:8080/notes/1
```

## Ideas for next steps
- Persist to a database (PostgreSQL / DynamoDB)
- Add an OpenAPI spec and JUnit tests
- Deploy to AWS (Lambda or Elastic Beanstalk)
