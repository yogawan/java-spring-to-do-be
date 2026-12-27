Summary PRD — Spring CRUD API

Scope: MVP
Single resource

Nama project: spring-crud-api

Tujuan: Membangun REST API CRUD sederhana menggunakan Java dan Spring Boot sebagai latihan backend enterprise.
1. Tech stack
Komponen	Teknologi
Language	Java 25
Framework	Spring Boot
Build tool	Maven
ORM	Spring Data JPA / Hibernate
Database	PostgreSQL
Validation	Jakarta Bean Validation
API specification	OpenAPI
API documentation UI	Scalar
Testing	JUnit 5, Mockito
2. Entity: Product
Field	Tipe
id	Long
name	String
description	String
price	BigDecimal
createdAt	LocalDateTime
updatedAt	LocalDateTime
3. REST API endpoints
Method	Endpoint	Fungsi
POST	/api/products	Create
GET	/api/products	Get all
GET	/api/products/{id}	Get detail
PUT	/api/products/{id}	Update
DELETE	/api/products/{id}	Delete
4. Architecture
```plaintext
src/main/java/com/yogawan/crudapi/
├── controller/
├── service/
├── repository/
├── entity/
├── dto/
│   ├── request/
│   └── response/
├── exception/
└── config/
```
5. Skills yang digunakan
Tambahkan ini ke daftar skill agent:
Skill	Tanggung jawab
spring-boot	Spring Boot development
java-code-review	Java code quality
spring-data-jpa	ORM dan persistence
scalar-api-reference	API documentation
rest-api-design	REST conventions
api-error-handling	Standardized error responses
postgresql	Database development
unit-testing	Unit testing
integration-testing	Integration testing
Instalasi Scalar menggunakan command resmi:
```bash
npx skills add scalar/scalar --skill scalar-api-reference
```
Sumber: [Scalar – Getting Started](https://scalar.com/products/api-references/getting-started?utm_source=chatgpt.com).

Catatan kompatibilitas penting: dokumentasi integrasi Java Scalar yang ditemukan saat ini menyebut dukungan Spring Boot 3.x. Karena project lu menggunakan Spring Boot 4.x, minta agent memverifikasi kompatibilitas dependency sebelum memasangnya. 
Scalar+1

6. Target akhir project
- Spring Boot REST API berjalan.
- PostgreSQL terkoneksi.
- Product CRUD berfungsi.
- Request validation berjalan.
- Global exception handling.
- OpenAPI specification tersedia.
- Scalar API Reference tersedia.
- Unit dan integration test.
- README dan dokumentasi setup.
