package com.lldplayground.parkinglot.strategy;

import com.lldplayground.parkinglot.model.VehicleType;
import java.time.Duration;
import java.time.LocalDateTime;

public class HourlyPricingStrategy implements PricingStrategy {
    @Override
    public double calculateFee(LocalDateTime entryTime, LocalDateTime exitTime, VehicleType vehicleType) {
        if (exitTime == null || exitTime.isBefore(entryTime)) {
            return 0.0;
        }
        Duration duration = Duration.between(entryTime, exitTime);
        long minutes = duration.toMinutes();
        if (minutes <= 0) {
            minutes = 1; // Minimum charge of 1 minute
        }

        // Charge per hour, rounded up
        long hours = (long) Math.ceil(minutes / 60.0);

        double hourlyRate;
        switch (vehicleType) {
            case MOTORCYCLE:
                hourlyRate = 1.0;
                break;
            case CAR:
                hourlyRate = 2.0;
                break;
            case TRUCK:
                hourlyRate = 5.0;
                break;
            default:
                hourlyRate = 2.0;
        }

        return hours * hourlyRate;
    }
}
