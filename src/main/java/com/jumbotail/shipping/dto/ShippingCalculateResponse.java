package com.jumbotail.shipping.dto;

/**
 * Response DTO for API 3: Combined nearest-warehouse + shipping-charge.
 *
 * @param shippingCharge   Total shipping charge in Rupees
 * @param nearestWarehouse Details of the nearest warehouse used for this
 *                         shipment
 * @param transportMode    Transport mode selected based on distance
 * @param distanceKm       Distance from warehouse to customer in km
 * @param deliverySpeed    Selected delivery speed
 */
public record ShippingCalculateResponse(
        double shippingCharge,
        NearestWarehouseResponse nearestWarehouse,
        String transportMode,
        double distanceKm,
        String deliverySpeed) {
}
