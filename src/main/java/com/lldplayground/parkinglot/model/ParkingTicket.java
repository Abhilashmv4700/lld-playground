package com.lldplayground.parkinglot.model;

import java.time.LocalDateTime;

public class ParkingTicket {
    private final String ticketId;
    private final String licensePlate;
    private final VehicleType vehicleType;
    private final ParkingSpot assignedSpot;
    private final String floorId;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double fee;
    private TicketStatus status;

    public ParkingTicket(String ticketId, String licensePlate, VehicleType vehicleType, ParkingSpot assignedSpot, String floorId) {
        this.ticketId = ticketId;
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
        this.assignedSpot = assignedSpot;
        this.floorId = floorId;
        this.entryTime = LocalDateTime.now();
        this.status = TicketStatus.ACTIVE;
        this.fee = 0.0;
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public ParkingSpot getAssignedSpot() {
        return assignedSpot;
    }

    public String getFloorId() {
        return floorId;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }
}
