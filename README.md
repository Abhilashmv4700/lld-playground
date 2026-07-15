# LLD Playground

A well-structured Java playground containing implementations of commonly asked Low-Level Design (LLD) interview problems. Build, test, and debug designs directly locally.

## Project Prerequisites
*   **Java**: JDK 21 (Homebrew openjdk@21 used)
*   **Maven**: 3.9+
*   **IDE**: IntelliJ IDEA (Community or Ultimate)

---

## Running and Testing the Application

### Running from Terminal
To start the Spring Boot application locally:
```bash
# Set JAVA_HOME to JDK 21 if it is not default
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
mvn spring-boot:run
```

### Running Tests
To run the Maven test suite:
```bash
mvn clean test
```

### Importing into IntelliJ IDEA
1. Open IntelliJ IDEA.
2. Select **Open** and choose the `lld-playground` root directory.
3. Configure the Project SDK:
    * Go to **File > Project Structure > Project**.
    * Set SDK to **Java 21** (pointing to your Homebrew OpenJDK 21 path).
4. Run or debug via `src/main/java/com/lldplayground/LldPlaygroundApplication.java`.

---

## 1. Parking Lot System LLD

### Problem Statement & Requirements
*   **Multi-floor Layout**: Multiple floors containing a set of parking spots.
*   **Vehicle & Spot Variety**: Supports vehicles (`CAR`, `MOTORCYCLE`, `TRUCK`) matching corresponding spot sizes (`COMPACT`, `LARGE`, `MOTORCYCLE`).
*   **Atomicity & Concurrency**: Multiple vehicles entering/exiting concurrently will never book the same spot (guaranteed using floor-level `ReentrantLock`s).
*   **Flexible Assignment**: Falls back to larger spots if preferred ones are full (e.g. Motorcycle -> MOTORCYCLE spot -> COMPACT spot -> LARGE spot).
*   **Flexible Pricing**: Pricing model calculates charges dynamically based on duration and vehicle type (e.g. Hourly Strategy, Flat Rate Strategy).

### Architecture & Design Patterns
*   **Strategy Pattern (Pricing)**: `PricingStrategy` interface with `HourlyPricingStrategy` and `FlatRatePricingStrategy` implementations to isolate the pricing calculations.
*   **Strategy Pattern (Spot Assignment)**: `SpotAssignmentStrategy` determines how to locate and reserve the best available spot.
*   **Locking & Thread Safety**: Solves concurrent race-conditions cleanly by locking at the `ParkingFloor` level during search-and-booking.
*   **Domain Isolation**: Independent domain model (`com.lldplayground.parkinglot.model`) completely separated from REST controllers.

---

## Example Curl Commands for Testing

### 1. Get Parking Spot Availability Summary
```bash
curl -X GET http://localhost:8080/api/v1/parking/summary | json_pp
```

### 2. Park a Vehicle
```bash
curl -X POST http://localhost:8080/api/v1/parking/park \
  -H "Content-Type: application/json" \
  -d '{"licensePlate": "KA-01-AB-1234", "vehicleType": "CAR"}' | json_pp
```
*Response contains `ticketId` and assigned `spotId` (e.g. `F0-C-1`).*

### 3. Exit and Calculate Fees
```bash
# Replace ticketId with the UUID returned from the park request
curl -X POST http://localhost:8080/api/v1/parking/exit/YOUR-TICKET-UUID | json_pp
```
*Calculates hourly fee based on vehicle type and releases the spot.*
