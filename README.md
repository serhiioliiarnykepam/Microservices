# MP3 microservices

The **Resource Service** (`/resources`, port `8080`) stores MP3 bytes. Its `audio` package validates uploads and extracts tags, and `ResourceService` coordinates persistence and metadata changes. The `client` package defines the Spring Cloud OpenFeign calls that create metadata on upload and remove it when resources are deleted.

The **Song Service** (`/songs`, port `8081`) validates and stores metadata using the resource ID as the song ID. It has no dependency on the Resource Service. In both applications, controllers handle HTTP, services coordinate the operation, and repositories handle persistence.

## Run locally

With Java 21 and Docker Compose, start both PostgreSQL databases from the repository root:

```sh
docker compose up -d --wait
```

In separate terminals, start Song Service first, then Resource Service:

```sh
cd song-service && ./mvnw spring-boot:run
```

```sh
cd resource-service && ./mvnw spring-boot:run
```

The Feign client defaults to `http://localhost:8081`. Set `SONG_SERVICE_URL` on Resource Service if Song Service runs elsewhere.
