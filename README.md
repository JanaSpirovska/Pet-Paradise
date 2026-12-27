# PetParadise — Adoption, Care & Supply Studio (Backend API)

A Spring Boot REST API powering **PetParadise**, a full-stack pet adoption, veterinary/grooming appointment scheduling, and pet supply e-commerce platform. Built with Java, Spring Boot, JWT authentication, Spring Data JPA, and Swagger/OpenAPI.

- **Backend Repository:** [JanaSpirovska/Pet-Paradise](https://github.com/JanaSpirovska/Pet-Paradise)
- **Live API Base URL (Render):** https://pet-paradise-api-x59z.onrender.com
- **Swagger UI Documentation:** https://pet-paradise-api-x59z.onrender.com/swagger-ui/index.html

---

## Key Features

- **JWT Authentication & Role-Based Access Control (RBAC):**
  - Stateless authentication via `/api/auth/register` and `/api/auth/login` issuing `Bearer` JWT tokens.
  - Passwords are stored as BCrypt hashes. Older plain-text passwords are hashed when the server starts.
  - Distinct **`ADOPTER`** and **`STAFF`** roles enforced across endpoints.
- **Pet Catalog & Adoption Management (`/animals` & `/api/adoptions`):**
  - Paginated animal browsing (`GET /animals/animals`), profile lookups (`GET /animals/{id}`), staff pet creation (`POST /animals/animals`), status updates (`PUT /animals/{id}`), and soft deletion (`DELETE /animals/{id}`).
  - **Lifestyle Pet Matcher (`POST /api/adoptions/matches`):** Matches adopters with compatible pets based on housing (`hasYard`), family (`hasKids`), activity level (`LOW` / `MEDIUM` / `HIGH`), and preferred species. Supported preferences include cats, dogs, rabbits, hamsters, guinea pigs, chinchillas, parrots, ferrets, hedgehogs, rats, mice, turtles, lizards, snakes, and fish.
- **Conflict-Free Appointment Calendar (`/appointments`):**
  - Supports `VET` (45-minute), `GROOMING` (90-minute), and `MEET_AND_GREET` (30-minute) appointments with server-side interval overlap validation (`409 Conflict` on double-booked slots).
  - Appointments must be in the future and fit between 09:00 and 17:00 (`400 Bad Request` otherwise).
  - Adopters book meet-and-greets for a specific available animal.
  - Adopters can view and reschedule their own appointments; staff can view and reschedule all appointments. Appointments can also be cancelled.
- **Pet Health Records (`/animals/{animalId}/health-records`):**
  - Authenticated users can view an animal's care history. Staff can add vaccination, checkup, treatment, medication, or other records, with an optional next-due date.
- **Pet Supply Store & Order Processing (`/products` & `/orders`):**
  - Inventory management (`GET /products/products`, `POST /products/products`, `PUT /products/{id}`) with automatic stock tracking.
  - Transactional customer checkout (`POST /orders?customerId={id}`), customer order history (`GET /orders/customer/{customerId}`), and staff shipping status updates (`PUT /orders/{id}/ship`).
- **Audit Logging & Global Exception Handling:**
  - Tracks create, update, adoption, purchase, shipping, and delete actions via `AuditLogService`.
  - Standardized JSON error responses (`400 Bad Request`, `401/403 Unauthorized/Forbidden`, `404 Not Found`, `409 Conflict`).

---

## Tech Stack

- **Language & Framework:** Java 17+, Spring Boot 3.x
- **Security:** JSON Web Tokens (JWT) with a custom filter, BCrypt password hashing (`spring-security-crypto`)
- **Persistence:** Spring Data JPA / Hibernate, PostgreSQL (Production on Neon) / H2 (Local/Test)
- **Documentation & Validation:** Springdoc OpenAPI (Swagger UI), Jakarta Bean Validation
- **Deployment:** Docker & Render Web Service

---

## API Overview

| Domain | Method & Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| **Auth** | `POST /api/auth/register` | Public | Register a new `ADOPTER` account |
| **Auth** | `POST /api/auth/login` | Public | Authenticate and receive JWT + `customerId` |
| **Animals** | `GET /animals/animals` | Authenticated | Paginated list of available and adopted pets |
| **Animals** | `GET /animals/{id}` | Authenticated | Retrieve detailed profile for a single pet |
| **Animals** | `POST /animals/animals` | `STAFF` | Add a new pet to the shelter catalog |
| **Animals** | `PUT /animals/{id}` | Authenticated | Update pet details or mark status as `ADOPTED` |
| **Matcher** | `POST /api/adoptions/matches` | Authenticated | Match customer lifestyle profile to compatible pets |
| **Calendar** | `GET /appointments/my` | `ADOPTER` | Fetch the signed-in adopter's appointments |
| **Calendar** | `GET /appointments/appointments` | `STAFF` | Fetch paginated shelter appointments |
| **Calendar** | `POST /appointments/appointments` | Authenticated | Book an appointment; meet-and-greet requests include `animalId` and require an available animal |
| **Calendar** | `PUT /appointments/{id}` | Authenticated | Reschedule an appointment (returns `409` on conflict) |
| **Calendar** | `DELETE /appointments/{id}` | Authenticated | Cancel an appointment |
| **Health records** | `GET /animals/{animalId}/health-records` | Authenticated | List an animal's care records |
| **Health records** | `POST /animals/{animalId}/health-records` | `STAFF` | Add a care record (`recordType`, `recordDate`, `description`, optional `nextDueDate`) |
| **Store** | `GET /products/products` | Authenticated | Paginated list of pet supply products |
| **Store** | `POST /products/products` | `STAFF` | Create a new store product |
| **Store** | `PUT /products/{id}` | `STAFF` | Update product details or stock quantity |
| **Orders** | `POST /orders?customerId={id}` | `ADOPTER` | Place a new order from cart item quantities |
| **Orders** | `GET /orders/customer/{id}` | Authenticated | Retrieve paginated order history for a customer |
| **Orders** | `PUT /orders/{id}/ship` | `STAFF` | Mark an order as `SHIPPED` |

---

## PostgreSQL Upgrade

When upgrading an existing PostgreSQL database for the expanded species and appointment types, run these scripts against the backend's database before deploying the corresponding application version:

1. `PetParadise/PetParadise/src/main/resources/db/manual/expand_preferred_species.sql`
2. `PetParadise/PetParadise/src/main/resources/db/manual/expand_appointment_types.sql`

They remove the existing check constraints on `customer.preferred_species` and `appointment.appointment_type` that would reject the newly supported values. Back up the database first. These are manual PostgreSQL scripts; they are not run automatically by Spring Boot and should not be run against the local H2 database.

---

## Local Setup & Running

### 1. Prerequisites
- **Java 17** or higher
- **Maven 3.8+** (or use the included `./mvnw` wrapper)
- **PostgreSQL** (or configure H2 in `application.properties` for local development)

### 2. Clone the Repository
```powershell
git clone https://github.com/JanaSpirovska/Pet-Paradise.git
cd Pet-Paradise/PetParadise/PetParadise
```


```properties
JWT_SECRET=your_256_bit_secret_key
FRONTEND_URL=http://localhost:4200
```

### 4. Run the Application
```powershell
.\mvnw.cmd spring-boot:run
```
The API will start on `http://localhost:8080`, with Swagger UI available at `http://localhost:8080/swagger-ui/index.html`.
