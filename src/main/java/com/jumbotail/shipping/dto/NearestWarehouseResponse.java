package com.jumbotail.shipping.dto;

/**
 * Response DTO for API 1: Get Nearest Warehouse for a Seller.
 *
 * @param warehouseId       Unique ID of the nearest warehouse
 * @param warehouseName     Display name of the warehouse
 * @param warehouseLocation Geographic coordinates of the warehouse
 */
public record NearestWarehouseResponse(
        Long warehouseId,
        String warehouseName,
        WarehouseLocation warehouseLocation) {
}
