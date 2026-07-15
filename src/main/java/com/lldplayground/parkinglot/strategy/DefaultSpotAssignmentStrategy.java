package com.lldplayground.parkinglot.strategy;

import com.lldplayground.parkinglot.model.ParkingFloor;
import com.lldplayground.parkinglot.model.ParkingSpot;
import com.lldplayground.parkinglot.model.ParkingSpotType;
import com.lldplayground.parkinglot.model.Vehicle;
import com.lldplayground.parkinglot.model.VehicleType;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class DefaultSpotAssignmentStrategy implements SpotAssignmentStrategy {

    @Override
    public Optional<ParkingSpot> findSpot(List<ParkingFloor> floors, Vehicle vehicle) {
        List<ParkingSpotType> preferredTypes = getPreferredSpotTypes(vehicle.getType());

        for (ParkingSpotType spotType : preferredTypes) {
            for (ParkingFloor floor : floors) {
                // Lock the floor to ensure atomic check-and-act booking
                floor.getLock().lock();
                try {
                    for (ParkingSpot spot : floor.getSpots()) {
                        if (spot.getSpotType() == spotType && !spot.isOccupied()) {
                            // Assign vehicle right away while holding lock
                            spot.assignVehicle(vehicle);
                            return Optional.of(spot);
                        }
                    }
                } finally {
                    floor.getLock().unlock();
                }
            }
        }
        return Optional.empty();
    }

    private List<ParkingSpotType> getPreferredSpotTypes(VehicleType vehicleType) {
        switch (vehicleType) {
            case MOTORCYCLE:
                return Arrays.asList(ParkingSpotType.MOTORCYCLE, ParkingSpotType.COMPACT, ParkingSpotType.LARGE);
            case CAR:
                return Arrays.asList(ParkingSpotType.COMPACT, ParkingSpotType.LARGE);
            case TRUCK:
                return Arrays.asList(ParkingSpotType.LARGE);
            default:
                return Arrays.asList(ParkingSpotType.COMPACT);
        }
    }
}
