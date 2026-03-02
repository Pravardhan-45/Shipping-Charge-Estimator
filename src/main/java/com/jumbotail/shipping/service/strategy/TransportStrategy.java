package com.jumbotail.shipping.service.strategy;

import com.jumbotail.shipping.model.enums.TransportMode;

/**
 * Strategy interface for transport-mode-specific shipping rate calculation.
 * <p>
 * Each implementation encapsulates the logic for a specific transport mode
 * (Aeroplane, Truck, Mini Van), including its rate and distance applicability.
 * <p>
 * Follows the <b>Strategy Design Pattern</b> to make transport logic extensible:
 * new transport modes can be added by simply creating a new implementation.
 */
public interface TransportStrategy {

    /** Shipping rate in Rs per km per kg for this transport mode. */
    double getRate();

    /** The transport mode this strategy handles. */
    TransportMode getTransportMode();

    /**
     * Check whether this strategy applies for the given distance.
     *
     * @param distanceKm Distance in kilometres
     * @return true if this transport mode should be used
     */
    boolean isApplicable(double distanceKm);
}
