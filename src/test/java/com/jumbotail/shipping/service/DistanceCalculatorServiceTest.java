package com.jumbotail.shipping.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Haversine distance calculator.
 */
class DistanceCalculatorServiceTest {

    private final DistanceCalculatorService calculator = new DistanceCalculatorService();

    @Test
    @DisplayName("Same point should return zero distance")
    void samePoint_returnsZero() {
        double distance = calculator.calculateDistanceKm(12.9716, 77.5946, 12.9716, 77.5946);
        assertEquals(0.0, distance, 0.001);
    }

    @Test
    @DisplayName("Bangalore to Mumbai ≈ 845 km")
    void bangaloreToMumbai_returnsApproxCorrect() {
        // Bangalore (12.9716, 77.5946) → Mumbai (19.0760, 72.8777)
        double distance = calculator.calculateDistanceKm(12.9716, 77.5946, 19.0760, 72.8777);
        // Expected ~845 km; allow 50 km tolerance
        assertTrue(distance > 800 && distance < 900,
                "Distance should be ~845 km, got: " + distance);
    }

    @Test
    @DisplayName("Delhi to Chennai ≈ 1750 km")
    void delhiToChennai_returnsApproxCorrect() {
        // Delhi (28.7041, 77.1025) → Chennai (13.0827, 80.2707)
        double distance = calculator.calculateDistanceKm(28.7041, 77.1025, 13.0827, 80.2707);
        // Expected ~1750 km
        assertTrue(distance > 1700 && distance < 1800,
                "Distance should be ~1750 km, got: " + distance);
    }

    @Test
    @DisplayName("Short distance test (within same city) should be < 100 km")
    void shortDistance_lessThan100Km() {
        // Two nearby points in Bangalore
        double distance = calculator.calculateDistanceKm(12.9716, 77.5946, 12.9800, 77.6000);
        assertTrue(distance < 100, "Short distance should be < 100 km, got: " + distance);
    }

    @Test
    @DisplayName("Symmetry: distance A→B equals B→A")
    void symmetry_distanceIsReversible() {
        double ab = calculator.calculateDistanceKm(12.9716, 77.5946, 19.0760, 72.8777);
        double ba = calculator.calculateDistanceKm(19.0760, 72.8777, 12.9716, 77.5946);
        assertEquals(ab, ba, 0.001);
    }
}
