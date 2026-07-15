package com.lldplayground.parkinglot.controller;

import com.lldplayground.parkinglot.dto.ParkRequest;
import com.lldplayground.parkinglot.exception.InvalidTicketException;
import com.lldplayground.parkinglot.exception.NoAvailableSpotException;
import com.lldplayground.parkinglot.model.*;
import com.lldplayground.parkinglot.service.ParkingLotService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/parking")
public class ParkingLotController {

    private final ParkingLotService parkingLotService;

    public ParkingLotController(ParkingLotService parkingLotService) {
        this.parkingLotService = parkingLotService;
    }

    @PostMapping("/park")
    public ResponseEntity<?> parkVehicle(@RequestBody ParkRequest request) {
        try {
            Vehicle vehicle;
            switch (request.getVehicleType()) {
                case MOTORCYCLE:
                    vehicle = new Motorcycle(request.getLicensePlate());
                    break;
                case CAR:
                    vehicle = new Car(request.getLicensePlate());
                    break;
                case TRUCK:
                    vehicle = new Truck(request.getLicensePlate());
                    break;
                default:
                    return ResponseEntity.badRequest().body("Unsupported vehicle type");
            }
            ParkingTicket ticket = parkingLotService.park(vehicle);
            return ResponseEntity.ok(ticket);
        } catch (NoAvailableSpotException e) {
            return ResponseEntity.status(503).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/exit/{ticketId}")
    public ResponseEntity<?> exitVehicle(@PathVariable String ticketId) {
        try {
            ParkingTicket ticket = parkingLotService.exit(ticketId);
            return ResponseEntity.ok(ticket);
        } catch (InvalidTicketException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getSummary() {
        return ResponseEntity.ok(parkingLotService.getAvailableSpotsSummary());
    }
}
