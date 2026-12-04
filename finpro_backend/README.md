# Finpro Backend (Spring Boot)

Backend untuk game Finpro OOP: **autentikasi** (register/login, password di-hash BCrypt, token JWT)
dan **penyimpanan score** (nama pemain + goal + assist). Database H2 berbasis file, jadi tidak perlu install apa pun.

## Menjalankan (localhost)

Butuh JDK 17+ dan Maven (atau buka folder ini di IntelliJ lalu jalankan `BackendApplication`).

    mvn spring-boot:run

Server jalan di `http://localhost:8080`. Data tersimpan di folder `./data`.
Jalankan test: `mvn test`

## Endpoint

| Method | URL | Auth | Body / Keterangan |
|---|---|---|---|
| POST | /api/auth/register | - | `{"username":"kelvin","password":"rahasia123"}` -> `{token, username}` |
| POST | /api/auth/login | - | sama seperti register -> `{token, username}` |
| POST | /api/scores | Bearer | `{"playerName":"Kelvin FC","goals":7,"assists":3}` |
| GET | /api/scores/me | Bearer | riwayat score milik sendiri |
| GET | /api/scores/leaderboard?limit=10 | - | urut dari (goal + assist) terbesar |

Header untuk endpoint ber-Bearer: `Authorization: Bearer <token>`.
Error selalu berbentuk `{"error":"..."}` (validasi: ada tambahan `fields`).

## Coba pakai curl

    curl -X POST localhost:8080/api/auth/register -H "Content-Type: application/json" \
         -d '{"username":"kelvin","password":"rahasia123"}'

    curl -X POST localhost:8080/api/scores -H "Content-Type: application/json" \
         -H "Authorization: Bearer TOKEN_DARI_ATAS" \
         -d '{"playerName":"Kelvin FC","goals":7,"assists":3}'

    curl localhost:8080/api/scores/leaderboard

## Deploy ke cloud

Set environment variable `JWT_SECRET` (minimal 32 karakter acak) dan `PORT` kalau platformnya meminta.
Build jar: `mvn package` -> `java -jar target/finpro-backend-1.0.0.jar`.
Catatan: di platform cloud gratis, disk sering reset, jadi data H2 bisa hilang. Kalau mau awet,
ganti `spring.datasource.*` di `application.properties` ke PostgreSQL dan tambah driver-nya di `pom.xml`.
