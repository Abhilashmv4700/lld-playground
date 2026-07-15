# Parking Lot System - Low-Level Design Analysis

This document provides a comprehensive overview of the existing **Parking Lot System** implementation, details of its architectural design, concurrency mechanisms, and highlights areas for future improvements and optimization.

---

## 1. System Architecture & Components

The parking lot system is structured as a Spring Boot application. It is designed to model a multi-floor parking lot capable of accommodating various vehicle types with flexible spot allocation and pricing strategies.

### Core Class Model Directory

- **`ParkingLot`**: The root aggregate root representing the parking lot itself. It contains the list of floors and the active spot assignment strategy.
  - See [ParkingLot.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/model/ParkingLot.java)
- **`ParkingFloor`**: Models a single floor containing multiple parking spots. It is the primary synchronization boundary, managing its own spots and floor-level concurrency locks.
  - See [ParkingFloor.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/model/ParkingFloor.java)
- **`ParkingSpot`**: Models a single parking slot. Holds status properties (`isOccupied`) and references to any occupying `Vehicle`.
  - See [ParkingSpot.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/model/ParkingSpot.java)
- **`Vehicle` / Subclasses**: Hierarchical classes for vehicles.
  - Abstract Base: [Vehicle.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/model/Vehicle.java)
  - Concrete Classes: [Car.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/model/Car.java), [Motorcycle.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/model/Motorcycle.java), [Truck.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/model/Truck.java)
  - Vehicle Type Enum: [VehicleType.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/model/VehicleType.java)
- **`ParkingTicket`**: Captures parking records (entry/exit times, calculated fee, assigned spot, vehicle, and floor info).
  - See [ParkingTicket.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/model/ParkingTicket.java)

---

## 2. Design Patterns Applied

### A. Strategy Pattern (Spot Assignment & Pricing)
1. **`SpotAssignmentStrategy`**:
   - Enables dynamically switching how spots are located and assigned to incoming vehicles.
   - Interface: [SpotAssignmentStrategy.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/strategy/SpotAssignmentStrategy.java)
   - Concrete: [DefaultSpotAssignmentStrategy.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/strategy/DefaultSpotAssignmentStrategy.java) assigns spots according to size preference:
     - **Motorcycle**: prefers `MOTORCYCLE` spot $\rightarrow$ `COMPACT` $\rightarrow$ `LARGE`.
     - **Car**: prefers `COMPACT` spot $\rightarrow$ `LARGE`.
     - **Truck**: prefers `LARGE` spot.
2. **`PricingStrategy`**:
   - Allows applying different models of billing (e.g., hourly rate, flat rate).
   - Interface: [PricingStrategy.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/strategy/PricingStrategy.java)
   - Concrete: [HourlyPricingStrategy.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/strategy/HourlyPricingStrategy.java) (charges per rounded-up hour depending on vehicle type) and [FlatRatePricingStrategy.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/strategy/FlatRatePricingStrategy.java) (charges a flat rate).

### B. Polymorphism (Vehicle & Spot Classification)
- Customizes behaviors and billing based on vehicle class dynamically (`Car`, `Motorcycle`, `Truck`).

---

## 3. Concurrency Control and Thread Safety

To ensure that multiple vehicles can park and exit concurrently without encountering race conditions (such as double-booking the same spot), the system employs two tiers of locking:
1. **Floor-Level Locks (`ReentrantLock`)**:
   - Each `ParkingFloor` owns a `ReentrantLock`.
   - When searching for a spot in `DefaultSpotAssignmentStrategy`, the thread locks the target floor, inspects/updates the spot status, and unlocks the floor. This provides atomic *check-and-act* booking.
2. **Synchronized Spot Methods**:
   - `ParkingSpot` uses `synchronized` on `assignVehicle` and `vacate` to safeguard spot status updates.
3. **Concurrent Storage**:
   - `ParkingLotService` uses `ConcurrentHashMap` for `activeTickets` to enable thread-safe reads and writes of active parking tickets.

---

## 4. REST API Documentation

The controller exposes the following entry points:
- **Park Vehicle**: `POST /api/v1/parking/park`
  - Accepts a `ParkRequest` (e.g., license plate and vehicle type) and returns a generated `ParkingTicket`.
- **Exit Vehicle**: `POST /api/v1/parking/exit/{ticketId}`
  - Calculates fees, releases the reserved spot, marks the ticket status to `PAID`, and returns details.
- **Availability Summary**: `GET /api/v1/parking/summary`
  - Summarizes the number of vacant spots on each floor for every spot type.

See [ParkingLotController.java](file:///Users/abhilash/Projects/lld-playground/src/main/java/com/lldplayground/parkinglot/controller/ParkingLotController.java).

---

## 5. Potential Enhancements & Improvements

While the current system implements solid basic LLD principles, several improvements can be introduced to make it production-ready:

### 1. Robust Concurrency Handling on Exit
- **Race Condition in `exit`**: Currently, in `ParkingLotService.exit(String ticketId)`, the ticket is checked and processed, but `activeTickets.remove(ticketId)` is only executed at the *end* of the method. Two threads exiting the same ticket concurrently could both pass the status check and execute the vacating logic twice.
- **Fix**: Remove the ticket from `activeTickets` atomically up front using `activeTickets.remove(ticketId)` and handle the returned ticket, or synchronize ticket-level actions.

### 2. Elimination of Hardcoded Initialization
- **Problem**: `ParkingLotService` hardcodes the creation of a 2-floor, 18-spot parking lot directly in its constructor.
- **Fix**: Implement a **Builder Pattern** (`ParkingLotBuilder`) or a **Factory Pattern** (`ParkingLotFactory`) to dynamically configure the parking lot from configuration files, database data, or external API parameters.

### 3. Database Persistence
- **Problem**: All data (floors, spots, active tickets) is stored in-memory. If the application restarts, all tracking data is lost.
- **Fix**: Integrate Spring Data JPA/Hibernate with an SQL database (e.g., PostgreSQL or H2) and define database entities with proper constraints and indexes.

### 4. Expansion of the Billing & Payment Model
- **Problem**: Payments are simulated immediately upon calling `/exit`.
- **Fix**: Introduce a dedicated `PaymentService` and `Payment` class mapping payment modes (Credit Card, Cash, UPI, Mobile Wallet) and payment statuses (`PENDING`, `COMPLETED`, `FAILED`).

### 5. Multi-Parking Lot Support
- **Problem**: The system is locked to a single parking lot instance.
- **Fix**: Add a `parkingLotId` parameter to allow managing multiple locations across different regions under the same service.

### 6. Additional Spot Properties & Types
- **Improvement**: Support special parking spot attributes, such as:
  - **Electric Vehicle (EV)** charging spots.
  - **Handicapped / Accessible** parking spots.
  - **Reserved / VIP** spots.
- The `SpotAssignmentStrategy` would then match these specific criteria (e.g., EV vehicle type matches to EV spots).
