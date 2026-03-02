package com.jumbotail.shipping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Main entry point for the B2B E-Commerce Shipping Charge Estimator.
 * <p>
 * This application provides REST APIs to:
 * <ul>
 *   <li>Find the nearest warehouse for a seller</li>
 *   <li>Calculate shipping charges based on distance, weight, and delivery speed</li>
 *   <li>Combine warehouse lookup and charge calculation in a single request</li>
 * </ul>
 */
@SpringBootApplication
@EnableCaching
public class ShippingEstimatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShippingEstimatorApplication.class, args);
    }
}
