package com.jumbotail.shipping.service.strategy;

import com.jumbotail.shipping.model.enums.TransportMode;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Transport strategy for air freight.
 * Applicable for distances ≥ 500 km at a rate of 1 Rs/km/kg.
 */
@Component
@Order(1) // Highest priority — checked first
public class AeroplaneTransportStrategy implements TransportStrategy {

    private static final double RATE = 1.0; // Rs per km per kg
    private static final double MIN_DISTANCE_KM = 500.0;

    @Override
    public double getRate() {
        return RATE;
    }

    @Override
    public TransportMode getTransportMode() {
        return TransportMode.AEROPLANE;
    }

    @Override
    public boolean isApplicable(double distanceKm) {
        return distanceKm >= MIN_DISTANCE_KM;
    }
}
