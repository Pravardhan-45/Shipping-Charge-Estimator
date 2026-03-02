package com.jumbotail.shipping.service.strategy;

import com.jumbotail.shipping.model.enums.TransportMode;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Transport strategy for mini-van delivery.
 * Applicable for distances between 0 km and 100 km (exclusive)
 * at a rate of 3 Rs/km/kg.
 */
@Component
@Order(3)
public class MiniVanTransportStrategy implements TransportStrategy {

    private static final double RATE = 3.0; // Rs per km per kg
    private static final double MAX_DISTANCE_KM = 100.0;

    @Override
    public double getRate() {
        return RATE;
    }

    @Override
    public TransportMode getTransportMode() {
        return TransportMode.MINI_VAN;
    }

    @Override
    public boolean isApplicable(double distanceKm) {
        return distanceKm >= 0 && distanceKm < MAX_DISTANCE_KM;
    }
}
