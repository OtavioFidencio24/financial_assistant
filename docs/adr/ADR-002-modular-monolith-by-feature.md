# ADR-002: Modular Monolith Organized by Feature

- **Project:** Financial Assistant
- **Status:** Accepted
- **Date:** 2026-12-07
- **Category:** Architecture / Code Organization
- **Related:** [ADR-001: Server-First Architecture](ADR-001-server-first-architecture.md), [Data Model](../data-model.md)

## 1. Context

ADR-001 defined a Server-First architecture with a Java and Spring Boot backend. The backend will be built as a **modular monolith**: a single deployable application, divided internally into well-separated modules.

The project has two stages. The first application receives bank statements uploaded by the user. The second, more advanced application will receive transactions directly from the banks (Open Finance) and add AI features. For the second stage to reuse most of the first, the way transactions enter the system must be separated from the way they are stored, categorized, and analyzed.

The code also needs an internal organization that makes the boundaries between modules visible and hard to break, since the project is developed by one person with limited time and will grow over several stages.

Two ways of organizing the Java code were evaluated:

- **Package by layer:** one package for controllers, one for services, one for repositories, and so on, shared by the whole application.
- **Package by feature:** one package per feature or module (for example, transactions), and the layers (controller, service, repository, domain) live inside each module.

## 2. Decision

Organize the backend **by feature**, as a modular monolith, with the following modules:

| Module | Responsibility |
|---|---|
| Ingestion | Receives the raw statement file, identifies its format by content, reads each bank and format, converts the data to the canonical transaction model, applies data reduction (ADR-001), verifies the import against the statement balance or bill total, avoids duplicates, and delivers clean transactions. |
| Categorization | Defines the category of a transaction from the bank's category, when it exists, and from the normalized description. It is a single module, used by every source of transactions. |
| Transactions | Central module. Stores and serves transactions, including internal transfer pairing, manual category corrections, and transfer status. |
| Analysis | Reads transactions to produce reports (income and expenses, spending by category, comparisons between months). |
| Accounts and Users | Base module: users, authentication, and accounts. Other modules use it wherever ownership of data must be checked. |

### 2.1. Dependency Rules

1. **Each module has a small public entry point**, and everything else is internal. Other modules may use only the entry point, never the internal classes.
2. **Dependencies go in one direction only, with no cycles.** If A depends on B, B must not depend on A, directly or indirectly.
3. A module depends on another only when it **really needs to know** that it exists.

### 2.2. Dependency Map

```
Ingestion ──▶ Categorization
Ingestion ──▶ Transactions ◀── Analysis
```

- **Ingestion** knows Categorization (it asks for the category of each transaction) and Transactions (it delivers the clean transactions). It does not know Analysis.
- **Analysis** knows Transactions (it reads them when a report is requested). It does not know Ingestion, so it does not depend on how the data entered the system.
- **Categorization** does not know Ingestion. It receives a description and returns a category, regardless of who asked. Transactions also uses it when the user corrects a category.
- **Transactions** is the meeting point: Ingestion writes to it and Analysis reads from it.

### 2.3. Single Categorization

There is **one** categorization module for all sources. Ingestion (statement files today, Open Finance in the second application) delivers transactions in the canonical model, and categorization does not need to know the origin. Having one categorization per source was considered and rejected (section 3.3).

## 3. Alternatives Considered

### 3.1. Package by Layer

**Strengths:**

- Familiar to the author.
- Simple for small projects.
- Common in tutorials and in many existing systems.

**Weaknesses:**

- All services of the system live in the same package (import, categorization, reports, users), and nothing prevents any of them from calling any other.
- Over time, dependencies become tangled, and it becomes hard to tell what belongs to what.
- Extracting or replacing a module later (such as replacing statement import by Open Finance) becomes harder.
- The folder structure does not help to protect the module boundaries, which depend only on discipline.

**Reason for not choosing it:** it does not reinforce the modular monolith decision.

### 3.2. Microservices

**Strengths:** independent deployment and scaling of each part.

**Weaknesses:** high operational complexity, network communication between parts, distributed data and failures, and much more infrastructure to maintain.

**Reason for not choosing it:** the complexity is not justified for the current stage, one developer, and an initial audience of a few users. A well-separated modular monolith can be split later if there is a real need.

### 3.3. One Categorization per Source

A separate categorization for statement files and another for Open Finance.

**Weaknesses:** duplicated rules, a correction made in one and forgotten in the other, and the same expense categorized differently depending on its origin. It also increases the chance of calling the wrong service.

**Reason for not choosing it:** the canonical transaction model exists precisely so that everything after ingestion is independent of the source.

## 4. Decision Rationale

1. **Visible boundaries:** with one package per module, the structure itself shows what belongs to each module and what depends on what.
2. **Replaceable source of data:** because Analysis and Categorization do not know Ingestion, the Open Finance integration in the second application can take the place of statement import without changes to them.
3. **Testability:** each module can be tested on its own, with the hand-calculated test set defined in the MVP scope.
4. **Learning goal:** the project aims to build professional-level backend skills, and organizing by feature with explicit boundaries is a practice used in real systems.

## 5. Consequences

**Positive:**

- Clear separation of responsibilities (high cohesion inside each module, low coupling between them).
- Easier to evolve and to replace modules.
- A new module (for example, AI assistance) can be added with clearly defined dependencies.

**Negative and risks:**

- The project owner has less experience with feature-based organization than with layered organization, which implies a learning curve. This is mitigated by deciding module boundaries explicitly in this ADR and by keeping layers inside each module.
- It requires discipline to use only the public entry point of each module. Tools that check module boundaries automatically may be evaluated later.
- Some code may be needed by more than one module, and a decision on where such shared code lives will be needed.
- Layers still exist inside each module, so there is some repetition of structure between modules.

## 6. Open Points

- Which module owns the Category entity, and how Analysis accesses the category kind and the account ownership without breaking the module boundaries.
- Where shared code lives (for example, common types).
- Whether to adopt automatic verification of module boundaries.

## 7. Conditions for Reconsidering This Decision

This decision may be revisited if:

- Module boundaries prove too rigid or too costly for the size of the project.
- A real need appears to deploy or scale a module independently.
- The number of modules grows enough to require a different structure.
