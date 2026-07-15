package com.lldplayground.parkinglot.service;

import com.lldplayground.parkinglot.exception.InvalidTicketException;
import com.lldplayground.parkinglot.exception.NoAvailableSpotException;
import com.lldplayground.parkinglot.model.*;
import com.lldplayground.parkinglot.strategy.HourlyPricingStrategy;
import com.lldplayground.parkinglot.strategy.PricingStrategy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;

@Service
public class ParkingLotService {

    private final ParkingLot parkingLot;
    private final Map<String, ParkingTicket> activeTickets;
    private PricingStrategy pricingStrategy;

    public ParkingLotService() {
        // Initialize a default parking lot
        this.parkingLot = new ParkingLot("LLD Playground Parking Lot");
        this.activeTickets = new ConcurrentHashMap<>();
        this.pricingStrategy = new HourlyPricingStrategy();

        // Set up default structure: 2 floors
        // Floor 0
        ParkingFloor floor0 = new ParkingFloor("Floor-0");
        for (int i = 1; i <= 3; i++) {
            floor0.addParkingSpot(new ParkingSpot("F0-M-" + i, ParkingSpotType.MOTORCYCLE));
            floor0.addParkingSpot(new ParkingSpot("F0-C-" + i, ParkingSpotType.COMPACT));
            floor0.addParkingSpot(new ParkingSpot("F0-L-" + i, ParkingSpotType.LARGE));
        }
        // Floor 1
        ParkingFloor floor1 = new ParkingFloor("Floor-1");
        for (int i = 1; i <= 3; i++) {
            floor1.addParkingSpot(new ParkingSpot("F1-M-" + i, ParkingSpotType.MOTORCYCLE));
            floor1.addParkingSpot(new ParkingSpot("F1-C-" + i, ParkingSpotType.COMPACT));
            floor1.addParkingSpot(new ParkingSpot("F1-L-" + i, ParkingSpotType.LARGE));
        }

        parkingLot.addFloor(floor0);
        parkingLot.addFloor(floor1);
    }

    public ParkingTicket park(Vehicle vehicle) {
        // Locate floor and spot using assignment strategy
        Optional<ParkingSpot> spotOpt = parkingLot.getSpotAssignmentStrategy().findSpot(parkingLot.getFloors(), vehicle);
        
        if (spotOpt.isEmpty()) {
            throw new NoAvailableSpotException("No available spot matching vehicle type: " + vehicle.getType());
        }

        ParkingSpot spot = spotOpt.get();
        
        // Find which floor the spot belongs to
        String floorId = "";
        for (ParkingFloor floor : parkingLot.getFloors()) {
            if (floor.getSpots().contains(spot)) {
                floorId = floor.getFloorId();
                break;
            }
        }

        String ticketId = UUID.randomUUID().toString();
        ParkingTicket ticket = new ParkingTicket(ticketId, vehicle.getLicensePlate(), vehicle.getType(), spot, floorId);
        
        activeTickets.put(ticketId, ticket);
        return ticket;
    }

    public ParkingTicket exit(String ticketId) {
        ParkingTicket ticket = activeTickets.get(ticketId);
        if (ticket == null || ticket.getStatus() == TicketStatus.PAID) {
            throw new InvalidTicketException("Invalid or already paid ticket: " + ticketId);
        }

        // Lock the floor containing the spot to release it safely
        ParkingFloor ticketFloor = null;
        for (ParkingFloor floor : parkingLot.getFloors()) {
            if (floor.getFloorId().equals(ticket.getFloorId())) {
                ticketFloor = floor;
                break;
            }
        }

        if (ticketFloor != null) {
            ticketFloor.getLock().lock();
            try {
                ParkingSpot spot = ticket.getAssignedSpot();
                spot.vacate();
            } finally {
                ticketFloor.getLock().unlock();
            }
        } else {
            // Fallback spot release
            ticket.getAssignedSpot().vacate();
        }

        ticket.setExitTime(LocalDateTime.now());
        double fee = pricingStrategy.calculateFee(ticket.getEntryTime(), ticket.getExitTime(), ticket.getVehicleType());
        ticket.setFee(fee);
        ticket.setStatus(TicketStatus.PAID);

        activeTickets.remove(ticketId);
        return ticket;
    }

    public Map<String, Map<String, Integer>> getAvailableSpotsSummary() {
        Map<String, Map<String, Integer>> summary = new ConcurrentHashMap<>();
        for (ParkingFloor floor : parkingLot.getFloors()) {
            Map<String, Integer> floorSummary = new ConcurrentHashMap<>();
            for (ParkingSpotType type : ParkingSpotType.values()) {
                floorSummary.put(type.name(), floor.getAvailableCount(type));
            }
            summary.put(floor.getFloorId(), floorSummary);
        }
        return summary;
    }

    public ParkingLot getParkingLot() {
        return parkingLot;
    }

    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }
}
