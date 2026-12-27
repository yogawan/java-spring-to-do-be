# Spring CRUD API — Product

REST API CRUD sederhana untuk resource `Product` menggunakan **Java 25**, **Spring Boot 4.1.4**, **Spring Data JPA / Hibernate**, dan **PostgreSQL**.

## Tech Stack

| Komponen | Teknologi |
| --- | --- |
| Language | Java 25 |
| Framework | Spring Boot 4.1.4 (Spring Framework 7) |
| Build tool | Maven (wrapper `./mvnw`) |
| ORM | Spring Data JPA / Hibernate 7 |
| Database | PostgreSQL 17 |
| Validation | Jakarta Bean Validation |
| API specification | OpenAPI 3.1 (`springdoc-openapi` 3.3.1) |
| API documentation UI | Scalar API Reference (`scalar-webmvc` 0.14.0) |
| Testing | JUnit 5, Mockito, MockMvc, H2 |

> **Catatan kompatibilitas Scalar:** Integrasi Java resmi Scalar (`com.scalar.maven:scalar-webmvc`)semula mendukung Spring Boot 3.x, namun versi `0.12.3+` / `0.14.0` sudah menggunakan `spring-boot-starter-web` 4.2.0 sebagai `provided` dan terverifikasi berjalan di project Spring Boot 4.1.4 ini. `springdoc-openapi` 3.3.1 adalah jalur rilis untuk Spring Boot 4.x (2.x untuk Boot 3.x).

## Arsitektur

```plaintext
src/main/java/com/yogawan/crudapi/
├── SpringCrudApiApplication.java
├── controller/   ProductController (REST endpoints)
├── service/      ProductService (transaction boundary, mapping DTO)
├── repository/   ProductRepository (JpaRepository)
├── entity/       Product (JPA entity + auditing)
├── dto/
│   ├── request/  ProductRequest (record + Bean Validation)
│   └── response/ ProductResponse (record)
├── exception/    ApiExceptionHandler (RFC 9457 ProblemDetail), ProductNotFoundException
└── config/       JpaAuditingConfig, OpenApiConfig, ScalarConfig
```

## Entity: Product

| Field | Tipe | Keterangan |
| --- | --- | --- |
| `id` | `Long` | Primary key, auto-generated (`IDENTITY`) |
| `name` | `String` | Wajib, maks. 150 karakter |
| `description` | `String` | Opsional, maks. 1000 karakter |
| `price` | `BigDecimal` | Wajib, > 0, `NUMERIC(19,2)` |
| `createdAt` | `LocalDateTime` | Audit `@CreatedDate` |
| `updatedAt` | `LocalDateTime` | Audit `@LastModifiedDate` |

## Endpoints

| Method | Endpoint | Fungsi | Response |
| --- | --- | --- | --- |
| `POST` | `/api/products` | Create product | `201 Created` + header `Location`, body `ProductResponse` |
| `GET` | `/api/products` | Get all products | `200 OK`, array `ProductResponse` |
| `GET` | `/api/products/{id}` | Get detail product | `200 OK` / `404` |
| `PUT` | `/api/products/{id}` | Update product | `200 OK` / `404` |
| `DELETE` | `/api/products/{id}` | Delete product | `204 No Content` / `404` |

Error response menggunakan format [RFC 9457 `application/problem+json`](https://www.rfc-editor.org/rfc/rfc9457) dengan field `status`, `title`, `detail`, dan `code` (mis. `PRODUCT_NOT_FOUND`, `VALIDATION_ERROR`).

### Contoh request

```bash
curl -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Keyboard","description":"Mechanical","price":"250.00"}'

curl http://localhost:8080/api/products
curl http://localhost:8080/api/products/1
curl -X PUT http://localhost:8080/api/products/1 \
  -H 'Content-Type: application/json' \
  -d '{"name":"Keyboard Pro","description":"Mechanical","price":"299.99"}'
curl -X DELETE http://localhost:8080/api/products/1
```

## Setup & Menjalankan

### Prasyarat
- Java 25
- Docker (untuk PostgreSQL lokal) atau PostgreSQL 17 yang sudah berjalan

### 1. Jalankan PostgreSQL

```bash
docker compose up -d
```

### 2. Konfigurasi koneksi (opsional)

Nilai default di `src/main/resources/application.properties`:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/productdb}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
```

Override lewat environment variable (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) atau Spring Boot properties standar (`SPRING_DATASOURCE_URL`, dll.). Jangan commit kredensial produksi.

### 3. Jalankan aplikasi

```bash
./mvnw spring-boot:run
```

Atau build dan jalankan jar:

```bash
./mvnw clean verify
java -jar target/spring-crud-api-0.0.1-SNAPSHOT.jar
```

Schema tabel `products` dibuat otomatis oleh Hibernate (`spring.jpa.hibernate.ddl-auto=update`) untuk MVP. Untuk produksi, ganti ke migrasi versi (Flyway/Liquibase) + `ddl-auto=validate`.

## Dokumentasi API

| URL | Keterangan |
| --- | --- |
| `/v3/api-docs` | OpenAPI 3.1 specification (JSON); `/v3/api-docs.yaml` untuk YAML |
| `/scalar` | Scalar API Reference UI (memuat spesifikasi dari `/v3/api-docs`, bundle JS disajikan lokal dari WebJar) |

## Testing

```bash
./mvnw verify
```

- **Unit test** (`ProductServiceTest`): Mockito, 8 skenario service.
- **Web slice test** (`ProductControllerTest`): `@WebMvcTest` + `@MockitoBean`, validasi, status code, dan `ProblemDetail`.
- **Repository slice test** (`ProductRepositoryTest`): `@DataJpaTest` + `@Import(JpaAuditingConfig.class)` untuk memverifikasi auditing.
- **Integration test** (`ProductIntegrationTest`): `@SpringBootTest` + `@AutoConfigureMockMvc` dengan H2 in-memory (`MODE=PostgreSQL`), mencakup alur CRUD lengkap, validasi, error handling, OpenAPI, dan halaman Scalar.

## Skills yang Digunakan

Sesuai PRD, implementasi mengikuti skill yang terpasang di direktori ini: `java-springboot` (`references/rest-api.md`, `references/data.md`, `references/configuration.md`), `spring-data-jpa`, `scalar-api-reference`, dan `java-code-review` (laporan di [`review.md`](review.md)).
