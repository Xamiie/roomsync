# RoomSync

## 1. Project Overview
RoomSync is a highly scalable Roommate Matching Platform. Built on Java 21 and Spring Boot 3.5.x, it employs a strict Spring Modulith Clean Architecture. The platform targets users seeking shared living arrangements, offering features such as AI-driven compatibility matching, listing management, real-time messaging, secure payments for subscriptions and boosts, and real-time push notifications.

## 2. Architecture Diagram

```text
+-----------------------------------------------------------------------------------+
|                                 RoomSync Application                              |
|                                                                                   |
|  +--------+      +-----------+     +-----------+     +--------------+             |
|  |  User  |----->|   Search  |<----|  Listing  |<----| Subscription |             |
|  +--------+      +-----------+     +-----------+     +--------------+             |
|      |                 ^                 ^                   |                    |
|      v                 |                 |                   v                    |
|  +--------+      +-----------+     +-----------+     +--------------+             |
|  | Shared |      | Messaging |     | Matching  |     | Notification |             |
|  +--------+      +-----------+     +-----------+     +--------------+             |
|                                                                                   |
+-----------------------------------------------------------------------------------+
       |                 |                 |                   |
       v                 v                 v                   v
+------------+    +-------------+   +---------------+   +--------------+
| PostgreSQL |    |    Redis    |   | Elasticsearch |   |  Cloudinary  |
+------------+    +-------------+   +---------------+   +--------------+
       |                 |                 |                   |
+------------+    +-------------+   +---------------+   +--------------+
|  Paystack  |    | Resend API  |   |    Sentry     |   |  Prometheus  |
+------------+    +-------------+   +---------------+   +--------------+
```

## 3. Module Dependency Graph

| Event | Publisher | Consumer(s) |
|---|---|---|
| `UserCreatedEvent` | `user` | `search` |
| `UserProfileUpdatedEvent` | `user`, `matching` | `matching`, `search` |
| `ListingCreatedEvent` | `listing` | `search` |
| `ListingUpdatedEvent` | `listing` | `search` |
| `ListingDeletedEvent` | `listing` | `search` |
| `ListingStatusChangedEvent` | `listing` | `notification`, `search` |
| `SubscriptionActivatedEvent`| `subscription` | `listing` |
| `SubscriptionExpiredEvent` | `subscription` | `listing`, `notification` |
| `SubscriptionRenewalEvent` | `subscription` | `listing` |
| `MessageReceivedEvent` | `messaging` | `notification` |

*Note: The `shared` module is the base layer and depends on no other modules.*

## 4. Prerequisites
* **Java:** 21 (LTS)
* **Maven:** 3.9+
* **Docker:** Engine and Docker Compose

## 5. Local Setup
1. Copy the example environment file and fill in all values:
   ```bash
   cp .env.example .env
   # Edit .env with your actual values
   ```
2. Start the external services using Docker Compose:
   ```bash
   docker-compose up -d
   ```
3. Run the application with the local development profile:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=dev
   ```

## 6. Running Tests
Run the standard unit and integration tests:
```bash
mvn test
```
Run all tests including Modularity tests, ArchUnit checks, and JaCoCo coverage:
```bash
mvn verify
```
JaCoCo HTML report will be available at: `target/site/jacoco/index.html`

## 7. API Documentation
* **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) (enabled in `dev` profile only)
* **OpenAPI JSON:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## 8. Environment Variables
All configuration secrets and specific environment variables must be managed through `.env` files.
Please refer to the `.env.example` file in the repository root for all required environment variables.
**Note: Real values must never be committed to version control.**

## 9. Docker Services
| Service | Image | Port | Purpose |
|---|---|---|---|
| `roomsync-app` | `roomsync:latest` | `8080` | Spring Boot application |
| `postgres` | `postgres:16` | `5432` | Primary relational database |
| `redis` | `redis:7` | `6379` | Caching, session management, and rate limiting |
| `elasticsearch` | `elasticsearch:8.11.1` | `9200` | Full-text search engine |
| `kibana` | `kibana:8.11.1` | `5601` | Log/index visualization for Elasticsearch |
| `prometheus` | `prom/prometheus` | `9090` | Metrics collection |
| `grafana` | `grafana/grafana` | `3000` | Metrics dashboard |
| `adminer` | `adminer` | `8081` | Database GUI for local development |
