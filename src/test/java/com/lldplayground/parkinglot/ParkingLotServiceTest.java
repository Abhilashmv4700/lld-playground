package com.lldplayground.parkinglot;

import com.lldplayground.parkinglot.exception.InvalidTicketException;
import com.lldplayground.parkinglot.exception.NoAvailableSpotException;
import com.lldplayground.parkinglot.model.*;
import com.lldplayground.parkinglot.service.ParkingLotService;
import com.lldplayground.parkinglot.strategy.FlatRatePricingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

public class ParkingLotServiceTest {

    private ParkingLotService service;

    @BeforeEach
    public void setUp() {
        service = new ParkingLotService();
    }

    @Test
    public void testParkCarSuccess() {
        Car car = new Car("KA-01-HH-1234");
        ParkingTicket ticket = service.park(car);

        assertNotNull(ticket);
        assertEquals("KA-01-HH-1234", ticket.getLicensePlate());
        assertEquals(VehicleType.CAR, ticket.getVehicleType());
        assertEquals(ParkingSpotType.COMPACT, ticket.getAssignedSpot().getSpotType());
        assertTrue(ticket.getAssignedSpot().isOccupied());
        assertEquals("Floor-0", ticket.getFloorId());
    }

    @Test
    public void testParkMotorcycleSuccess() {
        Motorcycle mc = new Motorcycle("KA-01-HH-9999");
        ParkingTicket ticket = service.park(mc);

        assertNotNull(ticket);
        assertEquals("KA-01-HH-9999", ticket.getLicensePlate());
        assertEquals(VehicleType.MOTORCYCLE, ticket.getVehicleType());
        assertEquals(ParkingSpotType.MOTORCYCLE, ticket.getAssignedSpot().getSpotType());
        assertTrue(ticket.getAssignedSpot().isOccupied());
    }

    @Test
    public void testParkTruckSuccess() {
        Truck truck = new Truck("KA-01-HH-8888");
        ParkingTicket ticket = service.park(truck);

        assertNotNull(ticket);
        assertEquals(ParkingSpotType.LARGE, ticket.getAssignedSpot().getSpotType());
        assertTrue(ticket.getAssignedSpot().isOccupied());
    }

    @Test
    public void testSpotFallbackForMotorcycle() {
        // Floor 0 and Floor 1 have 3 motorcycle spots each = 6 total
        // Let's park 6 motorcycles. They should all get MOTORCYCLE spots.
        for (int i = 0; i < 6; i++) {
            ParkingTicket t = service.park(new Motorcycle("MC-" + i));
            assertEquals(ParkingSpotType.MOTORCYCLE, t.getAssignedSpot().getSpotType());
        }

        // The 7th motorcycle should fall back to COMPACT spots.
        ParkingTicket fallbackTicket = service.park(new Motorcycle("MC-FALLBACK"));
        assertEquals(ParkingSpotType.COMPACT, fallbackTicket.getAssignedSpot().getSpotType());
    }

    @Test
    public void testParkingLotFull() {
        // Fill all Large spots (3 on Floor-0, 3 on Floor-1 = 6 total)
        for (int i = 0; i < 6; i++) {
            service.park(new Truck("TRUCK-" + i));
        }

        // The 7th truck should fail to park because trucks can ONLY park in LARGE spots.
        assertThrows(NoAvailableSpotException.class, () -> {
            service.park(new Truck("TRUCK-FAIL"));
        });
    }

    @Test
    public void testExitAndFeeCalculation() {
        service.setPricingStrategy(new FlatRatePricingStrategy(10.0));
        Car car = new Car("KA-01-CAR");
        ParkingTicket ticket = service.park(car);

        assertNotNull(ticket.getAssignedSpot().getCurrentVehicle());

        ParkingTicket exitTicket = service.exit(ticket.getTicketId());

        assertNotNull(exitTicket);
        assertEquals(TicketStatus.PAID, exitTicket.getStatus());
        assertEquals(10.0, exitTicket.getFee());
        assertFalse(ticket.getAssignedSpot().isOccupied());
        assertNull(ticket.getAssignedSpot().getCurrentVehicle());
    }

    @Test
    public void testExitWithInvalidTicket() {
        assertThrows(InvalidTicketException.class, () -> {
            service.exit("NON-EXISTENT-TICKET");
        });
    }

    @Test
    public void testGetAvailableSpotsSummary() {
        Map<String, Map<String, Integer>> summaryBefore = service.getAvailableSpotsSummary();
        assertEquals(3, summaryBefore.get("Floor-0").get("COMPACT"));

        service.park(new Car("KA-01-CAR"));

        Map<String, Map<String, Integer>> summaryAfter = service.getAvailableSpotsSummary();
        assertEquals(2, summaryAfter.get("Floor-0").get("COMPACT"));
    }

    @Test
    public void testConcurrentParkingRequests() throws InterruptedException, ExecutionException {
        int numberOfThreads = 15;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        List<Callable<ParkingTicket>> tasks = new ArrayList<>();

        // We have 6 COMPACT spots and 6 LARGE spots (total 12 spots that can fit a CAR)
        // We will try to park 15 cars concurrently. 12 should succeed, 3 should fail.
        for (int i = 0; i < numberOfThreads; i++) {
            final String plate = "CAR-" + i;
            tasks.add(() -> service.park(new Car(plate)));
        }

        List<Future<ParkingTicket>> results = executor.invokeAll(tasks);
        executor.shutdown();

        int successCount = 0;
        int failureCount = 0;

        for (Future<ParkingTicket> result : results) {
            try {
                ParkingTicket ticket = result.get();
                if (ticket != null) {
                    successCount++;
                }
            } catch (ExecutionException e) {
                if (e.getCause() instanceof NoAvailableSpotException) {
                    failureCount++;
                } else {
                    throw e;
                }
            }
        }

        assertEquals(12, successCount);
        assertEquals(3, failureCount);

        // Verify that exactly 12 spots are indeed occupied
        int occupiedCount = 0;
        for (ParkingFloor floor : service.getParkingLot().getFloors()) {
            for (ParkingSpot spot : floor.getSpots()) {
                if (spot.isOccupied()) {
                    occupiedCount++;
                }
            }
        }
        assertEquals(12, occupiedCount);
    }
}
