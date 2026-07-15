package com.lldplayground.parkinglot.model;

public class ParkingSpot {
    private final String spotId;
    private final ParkingSpotType spotType;
    private boolean isOccupied;
    private Vehicle currentVehicle;

    public ParkingSpot(String spotId, ParkingSpotType spotType) {
        this.spotId = spotId;
        this.spotType = spotType;
        this.isOccupied = false;
        this.currentVehicle = null;
    }

    public String getSpotId() {
        return spotId;
    }

    public ParkingSpotType getSpotType() {
        return spotType;
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public Vehicle getCurrentVehicle() {
        return currentVehicle;
    }

    public synchronized void assignVehicle(Vehicle vehicle) {
        this.isOccupied = true;
        this.currentVehicle = vehicle;
    }

    public synchronized void vacate() {
        this.isOccupied = false;
        this.currentVehicle = null;
    }
}
