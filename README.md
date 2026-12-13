# PetParadise — Adoption, Care & Supply Studio (Backend API)

A Spring Boot REST API powering **PetParadise**, a full-stack pet adoption, veterinary/grooming appointment scheduling, and pet supply e-commerce platform. Built with Java, Spring Boot, Spring Security (JWT), Spring Data JPA, and Swagger/OpenAPI.

- **Backend Repository:** [JanaSpirovska/Pet-Paradise](https://github.com)
- **Live API Base URL (Render):** `https://<your-render-service>.onrender.com`
- **Swagger UI Documentation:** `https://<your-render-service>about:sanitized`

---

## Key Features

- **JWT Authentication & Role-Based Access Control (RBAC):**
    - Stateless authentication via `/api/auth/register` and `/api/auth/login` issuing `Bearer` JWT tokens.
    - Distinct **`ADOPTER`** and **`STAFF`** roles enforced across endpoints.
- **Pet Catalog & Adoption Management (`/animals` & `/api/adoptions`):**
    - Paginated animal browsing (`GET /animals/animals`), profile lookups (`GET /animals/{id}`), staff pet creation (`POST /animals/animals`), status updates (`PUT /animals/{id}`), and soft deletion (`DELETE /animals/{id}`).
    - **Lifestyle Pet Matcher (`POST /api/adoptions/matches`):** Matches adopters with compatible pets based on housing (`hasYard`), family (`hasKids`), activity level (`LOW` / `MEDIUM` / `HIGH`), and preferred species.
- **Conflict-Free Appointment Calendar (`/appointments`):**
    - Supports `VET` (45-minute) and `GROOMING` (90-minute) appointments with server-side interval overlap validation (`409 Conflict` on double-booked slots).
    - Full scheduling lifecycle: create, reschedule/drag-and-drop updates, and cancellation.
- **Pet Supply Store & Order Processing (`/products` & `/orders`):**
    - Inventory management (`GET /products/products`, `POST /products/products`, `PUT /products/{id}`) with automatic stock tracking.
    - Transactional customer checkout (`POST /orders?customerId={id}`), customer order history (`GET /orders/customer/{customerId}`), and staff shipping status updates (`PUT /orders/{id}/ship`).
- **Audit Logging & Global Exception Handling:**
    - Tracks create, update, adoption, purchase, shipping, and delete actions via `AuditLogService`.
    - Standardized JSON error responses (`400 Bad Request`, `401/403 Unauthorized/Forbidden`, `404 Not Found`, `409 Conflict`).

---

## Tech Stack

- **Language & Framework:** Java 17+, Spring Boot 3.x
- **Security:** Spring Security, JSON Web Tokens (JWT)
- **Persistence:** Spring Data JPA / Hibernate, PostgreSQL (Production on Render) / H2 (Local/Test)
- **Documentation & Validation:** Springdoc OpenAPI (Swagger UI), Jakarta Bean Validation
- **Deployment:** Docker & Render Web Service

---

## API Overview

| Domain | Method & Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| **Auth** | `POST /api/auth/register` | Public | Register a new `ADOPTER` or `STAFF` account |
| **Auth** | `POST /api/auth/login` | Public | Authenticate and receive JWT + `customerId` |
| **Animals** | `GET /animals/animals` | Authenticated | Paginated list of available and adopted pets |
| **Animals** | `GET /animals/{id}` | Authenticated | Retrieve detailed profile for a single pet |
| **Animals** | `POST /animals/animals` | `STAFF` | Add a new pet to the shelter catalog |
| **Animals** | `PUT /animals/{id}` | Authenticated | Update pet details or mark status as `ADOPTED` |
| **Matcher** | `POST /api/adoptions/matches` | Authenticated | Match customer lifestyle profile to compatible pets |
| **Calendar** | `GET /appointments` | Authenticated | Fetch scheduled veterinary and grooming appointments |
| **Calendar** | `POST /appointments` | Authenticated | Book a new appointment (validates time overlaps) |
| **Calendar** | `PUT /appointments/{id}` | Authenticated | Reschedule an appointment (returns `409` on conflict) |
| **Calendar** | `DELETE /appointments/{id}` | Authenticated | Cancel an appointment |
| **Store** | `GET /products/products` | Authenticated | Paginated list of pet supply products |
| **Store** | `POST /products/products` | `STAFF` | Create a new store product |
| **Store** | `PUT /products/{id}` | `STAFF` | Update product details or stock quantity |
| **Orders** | `POST /orders?customerId={id}` | `ADOPTER` | Place a new order from cart item quantities |
| **Orders** | `GET /orders/customer/{id}` | Authenticated | Retrieve paginated order history for a customer |
| **Orders** | `PUT /orders/{id}/ship` | `STAFF` | Mark an order as `SHIPPED` |

---

## Local Setup & Running

### 1. Prerequisites
- **Java 17** or higher
- **Maven 3.8+** (or use the included `./mvnw` wrapper)
- **PostgreSQL** (or configure H2 in `application.properties` for local development)

### 2. Clone the Repository
```bash
git clone https://github.com
cd Pet-Paradise/PetParadise
```

### 3. Configure Environment Variables
Set the following properties in `src/main/resources/application.properties` or as environment variables:

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/petparadise
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_password
JWT_SECRET=your_256_bit_secret_key
FRONTEND_URL=http://localhost:4200
```

### 4. Run the Application
```bash
./mvnw spring-boot:run
```
The API will start on `http://localhost:8080`, with Swagger UI available at `http://localhost:8080/swagger-ui/index.html`.

## Render Production Database

The default configuration uses an in-memory H2 database for local development. It is not persistent and should not be used for production orders. Create a PostgreSQL database on Render, then configure the backend web service with:

- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<database>`
- `SPRING_DATASOURCE_USERNAME=<database-user>`
- `SPRING_DATASOURCE_PASSWORD=<database-password>`

Use the host, database name, username, and password from the Render PostgreSQL connection details. The production profile disables `data.sql` seeding and uses Hibernate `update` rather than recreating the schema, so existing production records are retained across restarts. This does not migrate past orders from an in-memory H2 database; those records cannot be recovered if that database has already restarted.

After redeploying, verify checkout and then call `GET /orders/customer/{customerId}?page=0&size=20` with a valid bearer token. A successful response is a Spring page whose `content` array contains the customer's orders.
