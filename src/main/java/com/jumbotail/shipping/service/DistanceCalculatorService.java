package com.jumbotail.shipping.service;

import org.springframework.stereotype.Service;

/**
 * Calculates the great-circle distance between two geographic coordinates
 * using the Haversine formula.
 * <p>
 * This is used to determine:
 * <ul>
 * <li>Distance from a seller to each warehouse (nearest warehouse
 * selection)</li>
 * <li>Distance from a warehouse to a customer (shipping charge
 * calculation)</li>
 * </ul>
 */
@Service
public class DistanceCalculatorService {

    /** Earth's mean radius in kilometres */
    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * Calculate the distance between two lat/lng points in kilometres.
     *
     * @param lat1 Latitude of point A (in degrees)
     * @param lon1 Longitude of point A (in degrees)
     * @param lat2 Latitude of point B (in degrees)
     * @param lon2 Longitude of point B (in degrees)
     * @return Distance in kilometres
     */
    public double calculateDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}
