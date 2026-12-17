# Spring Boot + SeaweedFS

A small REST API that uploads and downloads files, storing them in [SeaweedFS](https://github.com/seaweedfs/seaweedfs) through its S3-compatible API.

SeaweedFS is a self-hosted object store. Because it speaks the same protocol as Amazon S3, this project uses the official AWS SDK for Java and only changes the endpoint.

## How it works

```mermaid
flowchart LR
    Client -->|multipart file| API[Spring Boot API]
    API -->|AWS SDK v2, S3 protocol| SeaweedFS[(SeaweedFS)]
    API -->|object key| Client
```

1. The client sends a file to the API.
2. The API generates a unique key, `<uuid>-<original name>`, and stores the file in a bucket.
3. The API returns the key, which the client uses to download the file later.

The bucket is created at startup if it does not exist.

## Tech stack

- Java 21
- Spring Boot 4.2
- AWS SDK for Java 2.x (S3 client)
- SeaweedFS
- Docker Compose

## Getting started

You need Java 21 and Docker.

**1. Start SeaweedFS**

```bash
docker compose -f docker/docker-compose.yaml up -d
```

Wait about 20 seconds. The API checks the bucket when it starts, so SeaweedFS must be ready first.

**2. Start the API**

```bash
./mvnw spring-boot:run
```

The API runs on http://localhost:8095.

## API

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/fichiers/envoyer` | Upload a file (form field `file`, 10 MB max). Returns its key. |
| `GET` | `/fichiers/telecharger/{key}` | Download the file stored under this key. |

**Upload**

```bash
curl -F file=@cv.pdf http://localhost:8095/fichiers/envoyer
```

```
18834491-efc7-4d97-aec2-460140916f1e-cv.pdf
```

**Download**

```bash
curl -o cv.pdf http://localhost:8095/fichiers/telecharger/18834491-efc7-4d97-aec2-460140916f1e-cv.pdf
```

You can also browse the stored files at http://localhost:8890/buckets/mes-documents/.

## Configuration

The settings are in `src/main/resources/application.yaml`.

| Property | Default | Description |
|---|---|---|
| `s3.endpoint` | `http://localhost:8334` | SeaweedFS S3 address |
| `s3.access-key` | `demo` | Access key, declared in `docker/seaweedfs/s3.json` |
| `s3.secret-key` | `demo12345` | Secret key, declared in the same file |
| `s3.bucket` | `mes-documents` | Bucket where files are stored |

> The credentials are demo values for local use, and the file browser on port 8890 has no authentication. Do not expose this setup as is.

## Project structure

```
├── docker/
│   ├── docker-compose.yaml        SeaweedFS service
│   └── seaweedfs/s3.json          S3 credentials and permissions
└── src/main/
    ├── java/com/ayoub/mini_seaweedfs/
    │   ├── config/S3Config.java                 S3 client setup
    │   └── controller/FichierController.java    Upload and download endpoints
    └── resources/application.yaml
```

## Possible improvements

- List and delete files
- Return `404` when a key does not exist
- Stream large files instead of loading them in memory
- Store file metadata (name, type, size) in PostgreSQL
- Add integration tests with Testcontainers

## License

[MIT](LICENSE)
