package com.jumbotail.shipping.controller;

import com.jumbotail.shipping.dto.ShippingCalculateRequest;
import com.jumbotail.shipping.dto.ShippingCalculateResponse;
import com.jumbotail.shipping.dto.ShippingChargeResponse;
import com.jumbotail.shipping.service.ShippingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for shipping charge calculation.
 * <p>
 * API 2: Calculate shipping charge from warehouse to customer.
 * API 3: Combined nearest-warehouse lookup + shipping charge calculation.
 */
@RestController
@RequestMapping("/api/v1/shipping-charge")
public class ShippingController {

    private final ShippingService shippingService;

    public ShippingController(ShippingService shippingService) {
        this.shippingService = shippingService;
    }

    /**
     * GET
     * /api/v1/shipping-charge?warehouseId=789&customerId=456&productId=1&deliverySpeed=standard
     * <p>
     * Calculates the shipping charge from a warehouse to a customer
     * based on distance, product weight, and delivery speed.
     *
     * @param warehouseId   Source warehouse ID
     * @param customerId    Destination customer ID
     * @param productId     Product being shipped (determines weight)
     * @param deliverySpeed Delivery speed: "standard" or "express"
     * @return Shipping charge breakdown
     */
    @GetMapping
    public ResponseEntity<ShippingChargeResponse> getShippingCharge(
            @RequestParam Long warehouseId,
            @RequestParam Long customerId,
            @RequestParam Long productId,
            @RequestParam String deliverySpeed) {

        ShippingChargeResponse response = shippingService.calculateShippingCharge(
                warehouseId, customerId, productId, deliverySpeed);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/v1/shipping-charge/calculate
     * <p>
     * Combines nearest-warehouse lookup and shipping charge calculation
     * into a single request.
     *
     * @param request JSON body with sellerId, customerId, productId, deliverySpeed
     * @return Combined response with warehouse info and shipping charge
     */
    @PostMapping("/calculate")
    public ResponseEntity<ShippingCalculateResponse> calculateShipping(
            @Valid @RequestBody ShippingCalculateRequest request) {

        ShippingCalculateResponse response = shippingService.calculateFullShipping(request);
        return ResponseEntity.ok(response);
    }
}
