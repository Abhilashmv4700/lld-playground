package com.lldplayground.parkinglot.strategy;

import com.lldplayground.parkinglot.model.VehicleType;
import java.time.LocalDateTime;

public class FlatRatePricingStrategy implements PricingStrategy {
    private final double flatRate;

    public FlatRatePricingStrategy(double flatRate) {
        this.flatRate = flatRate;
    }

    @Override
    public double calculateFee(LocalDateTime entryTime, LocalDateTime exitTime, VehicleType vehicleType) {
        return flatRate;
    }
}
