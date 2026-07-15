---
name: lld-design
description: Custom skill for designing and implementing new Low-Level Design (LLD) systems using SOLID principles and Design Patterns in Java/OOP.
---

# Low-Level Design (LLD) Skill

This skill acts as a comprehensive reference guide for creating and refactoring object-oriented systems. It provides detailed strategies on utilizing **SOLID Principles**, **Design Patterns**, and **Concurrency Best Practices** to build robust, scalable, and maintainable systems.

---

## 1. SOLID Properties & Application Guidelines

To ensure code readability, extensibility, and maintainability, always structure codebases to strictly adhere to the five SOLID principles:

### S - Single Responsibility Principle (SRP)
- **Definition**: A class should have one, and only one, reason to change.
- **Application**:
  - Keep models (data containers like `ParkingSpot`, `ParkingTicket`) separate from business logic services (`ParkingLotService`).
  - Separate printing, serialization, persistence, and external messaging from the core domain entities.
  - *Example*: Do not put billing fee calculations inside the `ParkingTicket` or `Vehicle` classes. Use a dedicated `PricingStrategy` or `BillingService`.

### O - Open/Closed Principle (OCP)
- **Definition**: Software entities (classes, modules, functions) should be open for extension, but closed for modification.
- **Application**:
  - Rely on interfaces or abstract base classes to allow introducing new behaviors without changing existing code.
  - Use the **Strategy Pattern** for configurable behaviors.
  - *Example*: Adding a new vehicle type (e.g., `ElectricCar`) should only require extending `Vehicle` and adding a new spot type, without altering existing booking code.

### L - Liskov Substitution Principle (LSP)
- **Definition**: Objects of a superclass should be replaceable with objects of its subclasses without breaking the application.
- **Application**:
  - Derived classes must not weaken preconditions or strengthen postconditions of the superclass.
  - Avoid throwing `UnsupportedOperationException` in subclasses for methods defined in the parent class.
  - *Example*: If `Vehicle` has a method `getLicensePlate()`, any subclass (e.g., `Bicycle`, which might not have a license plate) should not throw an exception; if it does not fit the contract, it should not inherit from `Vehicle`.

### I - Interface Segregation Principle (ISP)
- **Definition**: No client should be forced to depend on methods it does not use.
- **Application**:
  - Design small, focused interfaces rather than single fat interfaces.
  - *Example*: Instead of a large `GateConsole` interface containing both `printTicket()`, `scanTicket()`, `acceptPayment()`, and `openBarrier()`, split it into `TicketDispenser`, `TicketScanner`, `PaymentProcessor`, and `BarrierController`.

### D - Dependency Inversion Principle (DIP)
- **Definition**: High-level modules should not depend on low-level modules. Both should depend on abstractions. Abstractions should not depend on details. Details should depend on abstractions.
- **Application**:
  - Inject dependencies via constructors using interfaces instead of instantiating concrete types directly.
  - *Example*: `ParkingLot` depends on the `SpotAssignmentStrategy` interface, not the concrete `DefaultSpotAssignmentStrategy`.

---

## 2. Core LLD Design Patterns

When designing a new system, map the requirements to the appropriate design patterns:

### A. Creational Patterns
*   **Singleton Pattern**:
    *   *Purpose*: Restrict the instantiation of a class to one single instance.
    *   *Use Cases*: Database Connection Pool, Logger, Configuration Manager.
    *   *Pattern*: Use a double-checked locking mechanism or an inner static class (Bill Pugh Singleton) to ensure thread-safety.
*   **Factory Method & Abstract Factory**:
    *   *Purpose*: Interface for creating objects, letting subclasses decide which class to instantiate.
    *   *Use Cases*: Instantiating different types of vehicles, payment methods, or gate machines.
*   **Builder Pattern**:
    *   *Purpose*: Separate the construction of a complex object from its representation.
    *   *Use Cases*: Configuring a `ParkingLot` containing varying counts of floors, spots, and gates.

### B. Structural Patterns
*   **Decorator Pattern**:
    *   *Purpose*: Attach additional responsibilities to an object dynamically.
    *   *Use Cases*: Adding extra features to a base spot (e.g., `ChargingStationSpotDecorator` wrapping a basic `ParkingSpot`).
*   **Adapter Pattern**:
    *   *Purpose*: Allow incompatible interfaces to work together.
    *   *Use Cases*: Connecting to multiple external payment gateways (e.g., PayPal, Stripe) by adapting their APIs to a common `PaymentProcessor` interface.
*   **Composite Pattern**:
    *   *Purpose*: Treat individual objects and compositions of objects uniformly.
    *   *Use Cases*: Designing directory structures or menus.

### C. Behavioral Patterns
*   **Strategy Pattern**:
    *   *Purpose*: Define a family of algorithms, encapsulate each one, and make them interchangeable.
    *   *Use Cases*: Choosing spot allocation algorithms (`NearestFirst`, `FIFO`, `Random`) and fee pricing calculations (`Hourly`, `FlatRate`, `DynamicWeekendRate`).
*   **Observer Pattern**:
    *   *Purpose*: Define a one-to-many dependency so that when one object changes state, all its dependents are notified.
    *   *Use Cases*: Notifying parking dashboard monitors, display screens, or reservation systems when a spot status transitions from vacant to occupied.
*   **State Pattern**:
    *   *Purpose*: Allow an object to alter its behavior when its internal state changes.
    *   *Use Cases*: Representing parking spot states (`Available`, `Occupied`, `Reserved`, `Out of Service`) or ticket states (`Active`, `Paid`, `Expired`).

---

## 3. Concurrency and Thread-Safety in LLD

Real-world LLD systems must handle concurrent access gracefully. Follow these rules for thread safety:

1.  **Thread-Safe Containers**:
    *   Use `ConcurrentHashMap` for high-concurrency read/write operations (e.g., tracking active tickets, active user sessions).
    *   Use `CopyOnWriteArrayList` only when reads heavily dominate writes.
2.  **Fine-Grained Locking**:
    *   Avoid using `synchronized` on global service methods, which serializes all calls and creates a major performance bottleneck.
    *   Instead, lock at a granular entity level (e.g., locking a specific `ParkingFloor` or `ParkingSpot` instance using `ReentrantLock` during assignment).
3.  **Atomic Check-and-Act**:
    *   Always perform the check of availability and the marking of reservation under the *same lock execution block* to prevent race conditions.
    *   *Anti-pattern*: Checking `isOccupied()` in a non-synchronized block, and then calling `assignVehicle()` in a synchronized block.

---

## 4. Steps for Creating a New LLD System

When given a new LLD problem, execute the following steps sequentially:

1.  **Clarify Requirements**:
    *   Identify Actors (e.g., User, Admin, Operator).
    *   Define Use Cases (e.g., Park Vehicle, Pay Ticket, Add Floor).
    *   Establish Constraints (e.g., thread-safety, capacity limits).
2.  **Define Domain Models & Enums**:
    *   Keep models clean, containing only properties directly describing the entity.
    *   Define core state enums (e.g., `VehicleType`, `TicketStatus`, `SpotStatus`).
3.  **Establish Interfaces & Implementations (Strategy & DIP)**:
    *   Define behaviors as interfaces (e.g., `PaymentService`, `SpotAssignmentStrategy`).
    *   Code concrete implementations separately.
4.  **Inject Concurrency Controls**:
    *   Locate critical sections (e.g., spot booking, checkout counters) and implement `Lock` or atomic operations.
5.  **Expose Controller/API Layer**:
    *   Create clean REST API endpoints using DTOs (`Data Transfer Objects`) for request inputs and responses.
6.  **Write Comprehensive Unit Tests**:
    *   Test concurrency using multi-threaded execution tests (e.g., `ExecutorService` and `CountDownLatch`) to guarantee race conditions do not occur.
