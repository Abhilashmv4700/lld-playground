package com.lldplayground.parkinglot.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ParkingFloor {
    private final String floorId;
    private final List<ParkingSpot> spots;
    private final Lock lock = new ReentrantLock();

    public ParkingFloor(String floorId) {
        this.floorId = floorId;
        this.spots = new ArrayList<>();
    }

    public String getFloorId() {
        return floorId;
    }

    public List<ParkingSpot> getSpots() {
        return spots;
    }

    public void addParkingSpot(ParkingSpot spot) {
        spots.add(spot);
    }

    public Lock getLock() {
        return lock;
    }

    public Optional<ParkingSpot> findAvailableSpot(ParkingSpotType type) {
        lock.lock();
        try {
            return spots.stream()
                    .filter(spot -> spot.getSpotType() == type && !spot.isOccupied())
                    .findFirst();
        } finally {
            lock.unlock();
        }
    }

    public int getAvailableCount(ParkingSpotType type) {
        lock.lock();
        try {
            return (int) spots.stream()
                    .filter(spot -> spot.getSpotType() == type && !spot.isOccupied())
                    .count();
        } finally {
            lock.unlock();
        }
    }
}
