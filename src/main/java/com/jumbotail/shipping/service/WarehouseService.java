package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.dto.WarehouseLocation;
import com.jumbotail.shipping.exception.InvalidParameterException;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.model.Product;
import com.jumbotail.shipping.model.Seller;
import com.jumbotail.shipping.model.Warehouse;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.repository.SellerRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Service for warehouse-related operations.
 * <p>
 * Finds the nearest active warehouse to a seller's location.
 * Results are cached for improved performance on repeated queries.
 */
@Service
public class WarehouseService {

    private static final Logger log = LoggerFactory.getLogger(WarehouseService.class);

    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final DistanceCalculatorService distanceCalculator;

    public WarehouseService(SellerRepository sellerRepository,
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository,
            DistanceCalculatorService distanceCalculator) {
        this.sellerRepository = sellerRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.distanceCalculator = distanceCalculator;
    }

    /**
     * Find the nearest active warehouse for a given seller and product.
     * <p>
     * Validates that the seller and product exist, and that the product
     * belongs to the specified seller.
     *
     * @param sellerId  ID of the seller
     * @param productId ID of the product
     * @return Nearest warehouse details
     * @throws ResourceNotFoundException if seller, product, or warehouses not found
     * @throws InvalidParameterException if product does not belong to seller
     */
    @Cacheable(value = "nearestWarehouse", key = "#sellerId + '-' + #productId")
    public NearestWarehouseResponse findNearestWarehouse(Long sellerId, Long productId) {
        // 1. Validate seller exists
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller", sellerId));

        // 2. Validate product exists
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));

        // 3. Ensure the product belongs to this seller
        if (!product.getSeller().getId().equals(sellerId)) {
            throw new InvalidParameterException(
                    "Product with id " + productId + " does not belong to Seller with id " + sellerId);
        }

        // 4. Retrieve all active warehouses
        List<Warehouse> activeWarehouses = warehouseRepository.findByIsActiveTrue();
        if (activeWarehouses.isEmpty()) {
            throw new ResourceNotFoundException("No active warehouses found in the system");
        }

        // 5. Find the warehouse closest to the seller's location
        Warehouse nearest = activeWarehouses.stream()
                .min(Comparator.comparingDouble(warehouse -> distanceCalculator.calculateDistanceKm(
                        seller.getLatitude(), seller.getLongitude(),
                        warehouse.getLatitude(), warehouse.getLongitude())))
                .orElseThrow(() -> new ResourceNotFoundException("Unable to determine nearest warehouse"));

        log.info("Nearest warehouse for seller {} is {} (id={})",
                seller.getName(), nearest.getName(), nearest.getId());

        return new NearestWarehouseResponse(
                nearest.getId(),
                nearest.getName(),
                new WarehouseLocation(nearest.getLatitude(), nearest.getLongitude()));
    }
}
