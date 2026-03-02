package com.jumbotail.shipping.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for API 3: Calculate Shipping Charges for Seller → Customer.
 *
 * @param sellerId      ID of the seller
 * @param customerId    ID of the customer (Kirana store)
 * @param productId     ID of the product being shipped
 * @param deliverySpeed Delivery speed: "standard" or "express"
 */
public record ShippingCalculateRequest(
        @NotNull(message = "sellerId is required") Long sellerId,

        @NotNull(message = "customerId is required") Long customerId,

        @NotNull(message = "productId is required") Long productId,

        @NotBlank(message = "deliverySpeed is required (standard or express)") String deliverySpeed) {
}
