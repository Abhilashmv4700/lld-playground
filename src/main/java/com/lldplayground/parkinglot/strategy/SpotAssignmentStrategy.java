package com.lldplayground.parkinglot.strategy;

import com.lldplayground.parkinglot.model.ParkingFloor;
import com.lldplayground.parkinglot.model.ParkingSpot;
import com.lldplayground.parkinglot.model.Vehicle;
import java.util.List;
import java.util.Optional;

public interface SpotAssignmentStrategy {
    Optional<ParkingSpot> findSpot(List<ParkingFloor> floors, Vehicle vehicle);
}
