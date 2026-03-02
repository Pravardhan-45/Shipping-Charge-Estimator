package com.jumbotail.shipping.dto;

/**
 * Response DTO for API 2: Get Shipping Charge.
 *
 * @param shippingCharge Total shipping charge in Rupees
 * @param transportMode  Transport mode used (AEROPLANE / TRUCK / MINI_VAN)
 * @param distanceKm     Distance from warehouse to customer in km
 * @param deliverySpeed  Delivery speed selected (standard / express)
 * @param weightKg       Product weight in kg
 */
public record ShippingChargeResponse(
        double shippingCharge,
        String transportMode,
        double distanceKm,
        String deliverySpeed,
        double weightKg) {
}
