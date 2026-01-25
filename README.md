# 🎟️ TicketFlow - Microservices Ticket Management System

TicketFlow is a SaaS platform designed for ticket and event management, built on a robust and scalable microservices architecture. The system allows users to register, authenticate, purchase tickets, and manage payments through a secure integration with Stripe.

---

## 🏗️ System Architecture

The project follows a microservices architecture, where each service has a unique responsibility and communicates with others via REST APIs and Feign clients.

### 🧩 Main Components

1.  **Discovery Service (Eureka Server)**:
    *   Acts as the service registry, allowing microservices to discover each other dynamically.
    *   Port: `8761`

2.  **API Gateway**:
    *   Single entry point for all external requests.
    *   Handles routing, load balancing, and security filters (authentication).
    *   Port: `8080`

3.  **Auth Service**:
    *   Manages user registration and authentication.
    *   Issues JWT tokens for secure sessions.
    *   Persistence: PostgreSQL (`auth_db`).
    *   Port: `8081`

4.  **Ticket Service**:
    *   Manages creation, listing, and purchasing of event tickets.
    *   Validates ticket availability and ownership.
    *   Persistence: PostgreSQL (`ticket_db`).
    *   Port: `8082`

5.  **Payment Service**:
    *   Manages payment processing and subscriptions.
    *   Integration with Stripe for secure transactions.
    *   Handles webhooks to confirm payments and update statuses.
    *   Port: `8083`

---

## 🛠️ Technologies Used

*   **Language**: Java 21
*   **Framework**: Spring Boot 3.4.1
*   **Microservices**: Spring Cloud (Eureka, Gateway, OpenFeign)
*   **Database**: PostgreSQL 15 (Containerized)
*   **Payments**: Stripe Java SDK (v25.10.0)
*   **Containers**: Docker & Docker Compose
*   **Build Tools**: Maven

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

---

## 💳 Payment Module Details (Payment Service)

This module transforms the system into a SaaS model, enabling secure payments and real-time status updates.

### Payment Flow
1.  **Session Creation**: The `payment-service` generates a Stripe Checkout Session.
2.  **User Interaction**: The customer completes the payment on Stripe's secure gateway.
3.  **Notification (Webhook)**: Stripe notifies the `payment-service` about the payment success via a Webhook.
4.  **State Propagation**: The `payment-service` notifies the `auth-service` via OpenFeign to update the user's role (e.g., to `ROLE_PREMIUM`).

### Troubleshooting and Implemented Solutions

During development, the following technical challenges were faced and resolved:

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
