# ADR-001: Adoption of a Server-First Architecture

- **Project:** Financial Assistant
- **Status:** Accepted
- **Date:** 2026-12-03
- **Last updated:** 2026-12-04
- **Category:** Architecture / Infrastructure
- **Supersedes:** Previous ADR-001 — Local-First Architecture

## 1. Context

Financial Assistant is a personal finance management application initially intended for individual use, personal validation, and testing with friends.

The application aims to provide an accessible and straightforward financial management experience, including for users with limited familiarity with technology and financial applications.

The initial scope includes:

- Income and expense management.
- Financial accounts.
- Transaction categories.
- Monthly financial summaries.
- Financial reports.
- Personal financial insights.

Each user will have an individual account and access only to their own financial information.

Family sharing and collaborative financial management are outside the initial MVP scope and may be considered in future versions.

The project also has an educational and professional development objective: to strengthen practical knowledge of Java, Spring Boot, backend development, software architecture, database management, and application security.

Considering these requirements, two primary architectural approaches were evaluated:

- **Local-First:** Data is primarily stored and processed on the user's device.
- **Server-First:** Data is primarily stored and processed on a centralized server.

## 2. Decision

Adopt a **Server-First architecture** as the primary architecture for Financial Assistant.

The application will use the following technology stack:

### Frontend

- React Native.
- TypeScript.
- Mobile support for Android and iOS.

### Backend

- Java.
- Spring Boot.
- REST API.
- Spring Security for authentication and authorization.

### Database

- PostgreSQL.
- Spring Data JPA.
- Hibernate.
- Flyway for database migrations.

### Infrastructure

- A real hosted backend server.
- HTTPS communication.
- Environment-based configuration.
- Database backups.
- Containerization with Docker.

The backend will be responsible for business rules, authentication, authorization, financial calculations, and data persistence.

The frontend will communicate with the backend through a REST API.

PostgreSQL will serve as the centralized source of truth for financial information.

## 3. Alternatives Considered

### 3.1. Local-First Architecture

In this approach, data storage and processing take place primarily on the user's device.

A centralized server is not mandatory for basic application functionality.

**Strengths:**

- Offline functionality.
- Greater independence from external infrastructure.
- Fast local operations.
- Greater user control over locally stored data.
- Reduced initial infrastructure costs.
- Improved privacy when information remains exclusively on the device.
- Well suited for individual usage.
- Reduced dependency on external services.

**Weaknesses:**

- More complex synchronization across multiple devices.
- Requires dedicated backup and restoration mechanisms.
- Risk of data loss if the device is lost or damaged without an available backup.
- More complex multi-user functionality.
- Open Finance integrations require external communication.
- Remote AI services require an internet connection.
- Additional architectural considerations when evolving into a centralized commercial product.

**Reason for not choosing this approach:**

Although Local-First offers important benefits regarding offline availability and local data control, it does not align as closely with the project's current educational and technical objectives.

The project prioritizes practical Java and Spring Boot development, centralized persistence, backend security, and future multi-device access.

### 3.2. Server-First Architecture

In this approach, financial data is stored centrally on a server. The mobile application communicates with a backend API responsible for processing and persisting information.

**Strengths:**

- Centralized data management.
- Easier synchronization across multiple devices.
- Simplified account management.
- Centralized authentication and authorization.
- Easier implementation of automated backups.
- More straightforward multi-user functionality.
- Better foundation for Open Finance integrations.
- Easier integration of backend-based AI services.
- Centralized business rules and validation.
- Direct practical experience with Java and Spring Boot.
- Better alignment with conventional commercial SaaS architectures.

**Weaknesses:**

- Requires an internet connection for normal server-dependent operations.
- Hosting and database infrastructure costs.
- Greater operational complexity.
- Continuous backend maintenance.
- Data is transmitted and stored outside the user's device.
- Potential service interruptions.
- Greater responsibility for authentication, authorization, security, and data protection.
- Additional complexity when implementing offline functionality.

**Reason for choosing this approach:**

Server-First provides the strongest alignment with the project's technical learning objectives and future commercial ambitions.

It also establishes a foundation for centralized data management and multi-device access from the beginning.

## 4. Decision Rationale

The Server-First architecture was selected based on the following factors:

### 4.1. Professional Development

A major objective of Financial Assistant is to provide practical experience with Java and Spring Boot.

A real backend environment allows the implementation of:

- RESTful APIs.
- Object-oriented design.
- Layered architecture.
- Dependency injection.
- Spring Security.
- JWT authentication.
- Database relationships.
- Transaction management.
- Automated testing.
- Exception handling.
- Application deployment.

These technologies and concepts are directly relevant to professional Java Backend development.

### 4.2. Multi-Device Accessibility

Centralized data storage allows users to access their financial information from multiple devices using the same account.

This capability will be part of the architectural foundation, even if the initial testing focuses on individual users and their own mobile devices.

### 4.3. Future Commercial Potential

Server-First provides a more direct path toward a commercial application with user accounts, centralized data management, subscriptions, and additional services.

### 4.4. Individual Usage Model

The application will initially follow an individual usage model.

Each user will have a separate account and isolated financial information.

Family sharing, shared accounts, and collaborative financial management will not be implemented in the MVP.

### 4.5. User Experience

Although Server-First requires network connectivity for server-dependent operations, the application must prioritize an accessible and straightforward interface.

The architecture must not compromise the elderly-friendly design principles established for the project.

## 5. Architectural Consequences

Adopting Server-First introduces the following architectural requirements:

### Backend

- Use Java as the primary backend programming language.
- Use Spring Boot to develop the REST API.
- Implement layered architecture.
- Separate Controllers, Services, Repositories, and domain entities.
- Use DTOs to control API input and output.
- Implement validation and centralized exception handling.
- Apply transaction management where appropriate.
- Implement automated unit and integration tests.

### Database

- Use PostgreSQL as the primary database.
- Use Spring Data JPA and Hibernate.
- Manage database schema changes with Flyway.
- Define appropriate relationships and constraints.
- Implement database indexes where necessary.

### Security

- Implement authentication and authorization using Spring Security.
- Use JWT-based authentication.
- Protect endpoints against unauthorized access.
- Ensure users can only access their own financial information.
- Never expose passwords or sensitive credentials.
- Use environment variables for sensitive configuration.
- Enforce HTTPS in production.

### Frontend

- Use React Native and TypeScript.
- Support Android and iOS.
- Communicate with the backend through REST endpoints.
- Implement loading states, error handling, and network failure feedback.
- Maintain an accessible and elderly-friendly interface.
- Avoid exposing backend implementation details to the user.

### Infrastructure

- Deploy the backend to a real hosting environment.
- Configure PostgreSQL in a production environment.
- Use Docker for consistent deployment.
- Configure automated database backups.
- Separate development and production configurations.

## 6. Sensitive Data and Statement Files

Because Server-First means financial data is stored outside the user's device, the application must reduce the amount of sensitive information it retains. This section defines how statement files and personal data are handled.

### 6.1. Statement Files

- Original bank statement files (PDF, CSV, or other formats) will be processed temporarily and discarded after successful data extraction. They will not be permanently stored on the server.
- Any temporary files created during statement processing must be securely handled and deleted when they are no longer needed.

### 6.2. Data Retained

- The application will retain only the financial information required for its features, such as transaction dates, descriptions, amounts, transaction types, categories, and account information.
- User account information required for authentication and account management will also be stored securely. Passwords must never be stored in plain text.

### 6.3. Person-to-Person Transfers

Descriptions of PIX payments and transfers between people often contain the full name and partial identification numbers (such as CPF) of the other party, who is not a user of the application and has not consented to the processing of their data.

Therefore:

- For transfers between people, the application will store only a **reduced description** (for example, "PIX sent" or "PIX received"), together with the date, type, and amount. The name and any identification data of the other party will not be stored.
- This reduction will be applied during statement processing, before the data is persisted.
- For purchases at **establishments** (supermarkets, gas stations, restaurants, and similar), the establishment name will be kept, as it is necessary to analyze where the user's money is being spent.

Rationale: the application's features (categorization, totals, and spending analysis) do not require knowing who the other person is, and the user's bank and original statement already contain that information.

### 6.4. Data Not Collected

The application should avoid collecting or retaining unnecessary sensitive information, including:

- Bank login credentials.
- Passwords from other services.
- Card security codes (CVV).
- PINs.
- Full card numbers.

### 6.5. Data Minimization Principle

Data collection and retention must follow the principle of data minimization: store only what is necessary for the application's functionality, and do not keep data on the basis of hypothetical future usefulness.

This approach aims to reduce the amount of sensitive information retained by the server while preserving the financial records required by the application.

## 7. Offline Functionality

Offline-first operation is not a primary requirement of the initial architecture.

The application will depend on the backend for normal financial data persistence and synchronization.

However, the frontend should be designed to support future improvements such as:

- Local caching.
- Temporary storage of pending operations.
- Offline access to previously loaded information.
- Automatic synchronization when connectivity is restored.

These capabilities may be introduced incrementally without changing the primary Server-First architecture.

## 8. Future Evolution

The architecture should support future implementation of:

- Multi-device access.
- Open Finance integrations.
- AI-powered financial assistance.
- Advanced financial reports.
- Automated transaction categorization.
- Notifications and financial alerts.
- Premium subscriptions.
- Optional family financial sharing.
- Advanced backup and recovery mechanisms.

These features are not mandatory for the initial MVP.

Implementation should be driven by actual product requirements rather than unnecessary architectural complexity.

## 9. Conditions for Reconsidering This Decision

This decision may be revisited if:

- Offline functionality becomes a primary product requirement.
- Server infrastructure costs become unsustainable.
- Data privacy requirements demand a different storage strategy.
- User feedback demonstrates a strong preference for local data ownership.
- A hybrid architecture provides significant benefits without introducing disproportionate complexity.

## 10. Decision Summary

| Criterion | Decision |
|---|---|
| Primary architecture | Server-First |
| Usage model | Individual |
| Frontend | React Native + TypeScript |
| Backend | Java + Spring Boot |
| API | REST |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Database migrations | Flyway |
| Authentication | Spring Security + JWT |
| Hosting | Real cloud server |
| Multi-device access | Supported by architecture |
| Offline-first functionality | Not required for MVP |
| Family sharing | Out of MVP scope |
| Local caching | Future enhancement |
| Original statement files | Processed temporarily and discarded |
| Person-to-person transfers | Reduced description (no personal data of the other party) |
| Establishment purchases | Establishment name kept |
| Data retention principle | Data minimization |

## 11. Final Decision

Adopt Server-First as the primary architecture for Financial Assistant.

The application will use React Native and TypeScript for the mobile frontend, Java and Spring Boot for the backend, and PostgreSQL for centralized data persistence.

This decision prioritizes practical backend development experience, centralized data management, security, multi-device accessibility, and future commercial scalability.

Because financial data will be stored on the server, the application will follow data minimization: original statement files are discarded after processing, and personal data of third parties in person-to-person transfers is not stored.

The initial product will maintain an individual user model and an accessible interface, with family sharing and advanced offline capabilities deferred to future iterations.
