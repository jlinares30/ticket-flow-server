# 🎟️ TicketFlow - Microservices Ticket Management System

TicketFlow is a SaaS platform designed for ticket and event management, built on a robust and scalable microservices architecture. The system allows users to register, authenticate, purchase tickets, and manage payments through a secure integration with Stripe.

*Update (Jan 2026):* The platform now offers a Premium experience with real-time notifications after payment processing.

---

## 🏗️ System Architecture

The project follows a microservices architecture, where each service has a unique responsibility and communicates with others via REST APIs, Feign clients, and WebSockets.

### 🧩 Main Components

1.  **Discovery Service (Eureka Server)**:
    *   Acts as the service registry, allowing microservices to discover each other dynamically.
    *   Port: `8761`

2.  **API Gateway**:
    *   Single entry point for all external requests.
    *   Handles routing, load balancing, and security filters (authentication).
    *   **CORS Management**: Centralized configuration with `DedupeResponseHeader` to prevent header duplication in complex proxy scenarios.
    *   Port: `8080`

3.  **Auth Service**:
    *   Manages user registration and authentication.
    *   Issues JWT tokens for secure sessions.
    *   **Security**: Implements `GatewayInterceptor` to ensure requests originate from the API Gateway, with specific exclusions for public endpoints (`/register`, `/login`).
    *   Persistence: PostgreSQL (`auth_db`).
    *   Port: `8081`

4.  **Ticket Service**:
    *   Manages creation, listing, and purchasing of event tickets.
    *   Validates ticket availability and ownership.
    *   Persistence: PostgreSQL (`ticket_db`).
    *   Port: `8082`

5.  **Payment Service** (Updated):
    *   Orchestrates the payment success flow.
    *   Coordinates role updates in Auth Service and triggers alerts in Notification Service.
    *   Integration with Stripe for secure transactions.
    *   Port: `8083`

6.  **Notification Service** (New):
    *   Manages real-time communication with clients using WebSockets.
    *   Implements the STOMP protocol for message passing.
    *   **Configuration**: Uses `SockJS` fallback and `setAllowedOriginPatterns("*")` to handle WebSocket connections behind the Gateway.
    *   Port: `8084`

---

## 📊 Architecture Diagram

*(Place your architecture diagram here)*

---

## 🛠️ Technologies Used

*   **Core**: Java 21, Spring Boot 3.4.1
*   **Microservices**: Spring Cloud (Eureka, Gateway, OpenFeign)
*   **Real-Time**: Spring WebSocket & STOMP
*   **Database**: PostgreSQL 15 (Containerized)
*   **Payments**: Stripe Java SDK (v25.10.0)
*   **Security**: JWT, Internal Shared Secrets, Gateway Interceptors, CORS Deduping
*   **DevOps**: Docker & Docker Compose, Maven

---

## 🚀 Setup and Execution

### Prerequisites
*   Java 21 installed.
*   Docker and Docker Compose installed.
*   Maven installed.
*   Stripe account (to obtain API Keys).

### Steps to Run

1.  **Clone the repository**:
    ```bash
    git clone <repo-url>
    cd ticket-flow-server
    ```

2.  **Start the Database**:
    Use Docker Compose to start the PostgreSQL instance.
    ```bash
    docker-compose up -d
    ```

3.  **Configure Environment Variables**:
    Ensure you configure the necessary variables, especially for the payment service.
    *   `STRIPE_API_KEY`: Your Stripe secret key (sk_test_...).

4.  **Build and Run Services**:
    It is recommended to start the services in the following order:
    1.  Discovery Service
    2.  API Gateway
    3.  Auth Service
    4.  Ticket Service
    5.  Payment Service
    6.  Notification Service

---

## 💳 Payment & Notification Module

This module transforms the system into a SaaS model, enabling secure payments and real-time status updates.

### Reactive Flow
1.  **Checkout**: The user initiates payment on the Stripe gateway.
2.  **Webhook Propagation**: Upon successful payment, Stripe notifies the `payment-service`.
3.  **Cross-Service Update**: The `payment-service` updates the user to `PREMIUM` in the `auth-service` using a secure channel.
4.  **Real-Time Alert**: The `notification-service` receives the order and sends an instant notification to the specific user's frontend via WebSockets.

---

## 🛠️ Technical Challenges and Solutions

### Phase 2: Integration & Real-Time (Jan 2026)
During the final integration phase for the summer portfolio, the following critical challenges were resolved:

1.  **CORS & Header Duplication**
    *   *Issue*: `Access-Control-Allow-Origin` header containing multiple values due to both Gateway and downstream services adding them.
    *   *Solution*: Implemented `DedupeResponseHeader` filter in API Gateway to sanitize response headers.

2.  **WebSocket Handshake & Gateway Routing**
    *   *Issue*: `IllegalArgumentException` when using `allowCredentials(true)` with `*` origins, and 404 errors on WebSocket endpoints.
    *   *Solution*: Migrated to `setAllowedOriginPatterns("*")` in `NotificationService` and configured specific `lb:ws://` routing predicates in the Gateway.

3.  **Internal Security Interceptors**
    *   *Issue*: Public endpoints (`/login`, `/register`) being blocked by internal `GatewayInterceptor`.
    *   *Solution*: Refined `WebConfig` in `AuthService` to explicitly exclude public paths from the interceptor registry.

4.  **Internal Communication Security (403 Forbidden)**
    *   *Issue*: The `auth-service` rejected requests from `payment-service` due to missing JWT token and CSRF protection.
    *   *Solution*: Implemented a Shared Secret system (`X-Internal-Secret`) and a bypass in the JWT filter using `shouldNotFilter()`. This allows services to trust each other without requiring the Stripe webhook to possess a user token.

5.  **Data Integrity and Roles (Check Constraint)**
    *   *Issue*: Error 400 in database when attempting to assign the `PREMIUM` role.
    *   *Solution*: Updated the table constraint (`users_role_check`) in PostgreSQL via an SQL migration to allow new SaaS subscription levels.

6.  **Stripe Metadata Persistence**
    *   *Issue*: Loss of user identifier (`username`) in the webhook return.
    *   *Solution*: Injected custom metadata into Stripe's `SessionCreateParams` object, ensuring the backend can identify the user even in asynchronous sessions.

### Phase 1: Initial Development
1.  **Version Incompatibility (Spring Boot 4.0 vs Spring Cloud)**
    *   *Issue*: Context failures due to missing classes (`WebMvcAutoConfiguration`).
    *   *Solution*: Controlled downgrade to Spring Boot 3.4.1 and Spring Cloud 2024.0.0 to ensure stability.

2.  **Stripe Credentials Confusion**
    *   *Issue*: `AuthenticationException` due to incorrect key usage.
    *   *Solution*: Strict segregation of `STRIPE_API_KEY` (write operations) and `STRIPE_WEBHOOK_SECRET` (signature validation).

3.  **Webhook Deserialization**
    *   *Issue*: `NoSuchElementException` when processing generic events from Stripe CLI.
    *   *Solution*: Robust logic implementation using `event.getData().getObject()` and `isPresent()` checks.

4.  **Gateway Header Propagation**
    *   *Issue*: Loss of `X-User-Name` header in downstream services.
    *   *Solution*: Correction in the authentication filter to ensure the filter chain receives the modified `exchange` object.

---

## 📂 Database Structure

The project uses a PostgreSQL instance with multiple logical databases to maintain data isolation between microservices:
*   `auth_db`: Users, roles, and credentials.
*   `ticket_db`: Events, tickets, and orders.

---

## 🔮 Future Steps

*   Implementation of Circuit Breakers (Resilience4j) for better fault tolerance.
*   Centralized logging and distributed tracing (Zipkin/Sleuth).
*   Deployment on Kubernetes.

---

## 👨‍💻 Author

Developed by **Jorge Linares**
