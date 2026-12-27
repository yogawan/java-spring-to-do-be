# Java Code Review

## Scope

Review tanggal 28 Desember 2026 terhadap seluruh kode Java dan konfigurasi yang dibuat untuk memenuhi `PRD.md` (MVP Product CRUD API):

- `pom.xml`, `src/main/resources/application.properties`, `src/test/resources/application.properties`, `compose.yaml`
- `src/main/java/com/yogawan/crudapi/**` (12 file: application, controller, service, repository, entity, DTO request/response, exception handler, config)
- `src/test/java/com/yogawan/crudapi/**` (6 file: unit, slice, integration test)

Validasi: `./mvnw clean verify` (23 test lulus, repackage jar berhasil).

## Summary

Implementasi sesuai PRD dan pola skill `java-springboot` / `spring-data-jpa` / `scalar-api-reference`: layered architecture, DTO records, Bean Validation, `ProblemDetail` RFC 9457, JPA auditing, OpenAPI + Scalar, serta unit/slice/integration test. Tidak ditemukan Blocker atau High finding. Terdapat 2 finding Medium (keduanya terkait ekspektasi produksi/migrasi di luar ruang lingkup MVP) dan 2 Low.

## Findings

### [Medium] `ddl-auto=update` untuk koneksi PostgreSQL tanpa migrasi versi

- **Location:** `src/main/resources/application.properties:10`
- **Category:** Improvement
- **Confidence:** High

**Problem**
`spring.jpa.hibernate.ddl-auto=update` membuat/mengubah skema secara implisit saat startup. Untuk MVP ini memudahkan setup, tetapi pada deployment produksi perubahan entity dapat menghasilkan migrasi skema yang tidak terdokumentasi dan tidak dapat di-rollback, serta tidak ada `validate` yang gagal cepat saat entity dan database drift.

**Suggested fix**
Saat naik ke produksi, tambahkan Flyway (`spring-boot-starter-flyway` + `flyway-database-postgresql`) dengan `V1__init.sql` berisi tabel `products`, set `spring.jpa.hibernate.ddl-auto=validate`, dan pertahankan `update` hanya pada profil `dev`/lokal. Tambahkan integration test terhadap PostgreSQL sungguhan (Testcontainers) untuk memastikan DDLFlyway cocok dengan mapping entity.

### [Medium] Tidak ada batas ukuran request body dan konfigurasi timeouts koneksi

- **Location:** `src/main/resources/application.properties`, `src/main/java/com/yogawan/crudapi/dto/request/ProductRequest.java`
- **Category:** Improvement
- **Confidence:** Medium

**Problem**
Field `name`/`description` sudah dibatasi `@Size`, tetapi tanpa batas ukuran body HTTP, payload JSON besar dengan field tak dikenal tetap dibaca sepenuhnya sebelum validasi; demikian pula koneksi PostgreSQL tidak memiliki timeout koneksi/socket, sehingga koneksi yang menggantung dapat memblokir thread Tomcat. Skill `java-springboot` (`references/rest-api.md`) secara eksplisit mengingatkan untuk membatasi ukuran body dan tidak menerima input tak terbatas.

**Suggested fix**
Tambahkan `server.tomcat.max-http-form-post-size` / batas di reverse proxy untuk `application/json`, dan set properti HikariCP (`spring.datasource.hikari.connection-timeout`, `validation-timeout`) di `application.properties`. Uji dengan payload melebihi batas untuk memastikan respons 4xx yang jelas.

### [Low] `ProductServiceTest.create` memakai reflection untuk menset `id`

- **Location:** `src/test/java/com/yogawan/crudapi/service/ProductServiceTest.java:39-48`
- **Category:** Improvement
- **Confidence:** High

**Problem**
Stub `productRepository.save` memanipulasi field `private Long id` lewat reflection agar `ProductResponse.id()` terisi. Ini mengikat test pada detail internal entity; jika field diubah menjadi `final` atau renamed, test gagal meski perilaku service benar.

**Suggested fix**
Mock `ProductRepository.save` untuk mengembalikan instance `Product` yang dibangun melalui factory/test helper (atau gunakan `@DataJpaTest` untuk menguji persistensi dan id generation), lalu pastikan service mengembalikan nilai dari hasil `save()` bukan dari argumen input.

### [Low] `ScalarConfig` meng-override `scalar.url` secara hardcoded

- **Location:** `src/main/java/com/yogawan/crudapi/config/ScalarConfig.java:11`
- **Category:** Improvement
- **Confidence:** Medium

**Problem**
`configureProperties` selalu memanggil `properties.setUrl("/v3/api-docs")`, mengabaikan `scalar.url` jika pengguna meng-override lewat environment variable pada deployment dengan context path atau gateway berbeda. Ini diperlukan karena binding `scalar.url` pada `scalar-webmvc` 0.14.0 tidak terapan ke `SpringBootScalarProperties` (default galaxy URL tetap tampil), tetapi hardcoded value menghilangkan fleksibilitas konfigurasi.

**Suggested fix**
Ganti `springdoc.api-docs.path` / properti kustom aplikasi (mis. `app.openapi-path`, default `/v3/api-docs`) dan baca nilai tersebut di `ScalarConfig` melalui `@ConfigurationProperties` atau `@Value`, sehingga tetap bisa di-override tanpa mengubah kode.

## Positive observations

- Pemisahan lapisan bersih: controller hanya menerima/mengembalikan DTO record, entity tidak pernah terekspos lewat API; `ProductService` memegang `@Transactional` dan `spring.jpa.open-in-view=false`.
- `@RestControllerAdvice extends ResponseEntityExceptionHandler` menghasilkan `application/problem+json` konsisten baik untuk exception aplikasi maupun validation/malformed JSON bawaan Spring MVC.
- `@EnableJpaAuditing` diletakkan pada `@Configuration` terpisah (`JpaAuditingConfig`) sesuai catatan slice-test pada skill `java-springboot`, dan `@DataJpaTest` meng-importnya secara eksplisit.
- Konfigurasi Scalar menggunakan `scalar-webmvc` 0.14.0 yang kompatibel dengan Spring Boot 4.x (diverifikasi lewat POM dependensi `spring-boot-starter-web` 4.2.0 `provided` dan integration test `/scalar` mengembalikan HTML dengan `/v3/api-docs` serta bundle JS lokal).
- Test mencakup unit, `@WebMvcTest`, `@DataJpaTest`, dan `@SpringBootTest` integration dengan alur CRUD lengkap.

## Validation

- `./mvnw clean verify` → **BUILD SUCCESS**, 23 tests, 0 failures, 0 errors.
- Endpoint `/v3/api-docs` dan `/scalar` diverifikasi melalui `ProductIntegrationTest.openApiDanScalarTersedia`.
- Verifikasi live terhadap PostgreSQL 17 (`postgres:17-alpine` via Docker): tabel `products` terbuat dengan kolom/tipe sesuai entity; alur `POST` (201 + `Location`), `GET` all/detail, `PUT`, `DELETE` (204), validasi 400 `application/problem+json`, 404 `PRODUCT_NOT_FOUND`, `/scalar` memuat `"url":"/v3/api-docs"`, dan `/scalar/scalar.js` mengembalikan 200.
