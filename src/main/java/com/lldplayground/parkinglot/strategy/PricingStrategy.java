package com.lldplayground.parkinglot.strategy;

import com.lldplayground.parkinglot.model.VehicleType;
import java.time.LocalDateTime;

public interface PricingStrategy {
    double calculateFee(LocalDateTime entryTime, LocalDateTime exitTime, VehicleType vehicleType);
}
