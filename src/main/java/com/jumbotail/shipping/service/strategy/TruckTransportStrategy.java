package com.jumbotail.shipping.service.strategy;

import com.jumbotail.shipping.model.enums.TransportMode;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Transport strategy for truck freight.
 * Applicable for distances between 100 km (inclusive) and 500 km (exclusive)
 * at a rate of 2 Rs/km/kg.
 */
@Component
@Order(2)
public class TruckTransportStrategy implements TransportStrategy {

    private static final double RATE = 2.0; // Rs per km per kg
    private static final double MIN_DISTANCE_KM = 100.0;
    private static final double MAX_DISTANCE_KM = 500.0;

    @Override
    public double getRate() {
        return RATE;
    }

    @Override
    public TransportMode getTransportMode() {
        return TransportMode.TRUCK;
    }

    @Override
    public boolean isApplicable(double distanceKm) {
        return distanceKm >= MIN_DISTANCE_KM && distanceKm < MAX_DISTANCE_KM;
    }
}
