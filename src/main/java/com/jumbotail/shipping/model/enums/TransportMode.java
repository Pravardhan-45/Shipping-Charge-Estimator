package com.jumbotail.shipping.model.enums;

/**
 * Transport modes determined by distance from warehouse to customer.
 * <p>
 * MINI_VAN: 0–100 km → 3 Rs per km per kg
 * TRUCK: 100–500 km → 2 Rs per km per kg
 * AEROPLANE: 500+ km → 1 Rs per km per kg
 */
public enum TransportMode {
    MINI_VAN(3.0, 0, 100),
    TRUCK(2.0, 100, 500),
    AEROPLANE(1.0, 500, Double.MAX_VALUE);

    private final double ratePerKmPerKg;
    private final double minDistanceKm;
    private final double maxDistanceKm;

    TransportMode(double ratePerKmPerKg, double minDistanceKm, double maxDistanceKm) {
        this.ratePerKmPerKg = ratePerKmPerKg;
        this.minDistanceKm = minDistanceKm;
        this.maxDistanceKm = maxDistanceKm;
    }

    public double getRatePerKmPerKg() {
        return ratePerKmPerKg;
    }

    public double getMinDistanceKm() {
        return minDistanceKm;
    }

    public double getMaxDistanceKm() {
        return maxDistanceKm;
    }
}
