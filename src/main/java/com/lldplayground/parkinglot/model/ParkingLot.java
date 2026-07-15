package com.lldplayground.parkinglot.model;

import com.lldplayground.parkinglot.strategy.DefaultSpotAssignmentStrategy;
import com.lldplayground.parkinglot.strategy.SpotAssignmentStrategy;

import java.util.ArrayList;
import java.util.List;

public class ParkingLot {
    private final String name;
    private final List<ParkingFloor> floors;
    private SpotAssignmentStrategy spotAssignmentStrategy;

    public ParkingLot(String name) {
        this.name = name;
        this.floors = new ArrayList<>();
        this.spotAssignmentStrategy = new DefaultSpotAssignmentStrategy();
    }

    public String getName() {
        return name;
    }

    public List<ParkingFloor> getFloors() {
        return floors;
    }

    public void addFloor(ParkingFloor floor) {
        floors.add(floor);
    }

    public SpotAssignmentStrategy getSpotAssignmentStrategy() {
        return spotAssignmentStrategy;
    }

    public void setSpotAssignmentStrategy(SpotAssignmentStrategy spotAssignmentStrategy) {
        this.spotAssignmentStrategy = spotAssignmentStrategy;
    }
}
