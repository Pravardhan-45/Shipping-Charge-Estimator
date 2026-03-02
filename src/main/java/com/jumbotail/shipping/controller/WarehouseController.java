package com.jumbotail.shipping.controller;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.service.WarehouseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for warehouse-related operations.
 * <p>
 * API 1: Find the nearest warehouse for a seller to drop off products.
 */
@RestController
@RequestMapping("/api/v1/warehouse")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    /**
     * GET /api/v1/warehouse/nearest?sellerId=123&productId=456
     * <p>
     * Returns the nearest active warehouse to the seller's location.
     *
     * @param sellerId  Seller ID (required)
     * @param productId Product ID (required) — used to validate seller ownership
     * @return Nearest warehouse details with location
     */
    @GetMapping("/nearest")
    public ResponseEntity<NearestWarehouseResponse> getNearestWarehouse(
            @RequestParam Long sellerId,
            @RequestParam Long productId) {

        NearestWarehouseResponse response = warehouseService.findNearestWarehouse(sellerId, productId);
        return ResponseEntity.ok(response);
    }
}
