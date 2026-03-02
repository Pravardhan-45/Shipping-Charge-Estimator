package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.*;
import com.jumbotail.shipping.exception.InvalidParameterException;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.model.Customer;
import com.jumbotail.shipping.model.Product;
import com.jumbotail.shipping.model.Warehouse;
import com.jumbotail.shipping.model.enums.DeliverySpeed;
import com.jumbotail.shipping.repository.CustomerRepository;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import com.jumbotail.shipping.service.strategy.TransportStrategy;
import com.jumbotail.shipping.service.strategy.TransportStrategyFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Core service for shipping charge calculation.
 * <p>
 * Shipping charge formula:
 * 
 * <pre>
 *   baseCharge   = transportRate × distanceKm × weightKg
 *   standardFee  = Rs 10 (flat courier charge)
 *   expressFee   = Rs 1.2 × weightKg (extra for express delivery)
 *
 *   STANDARD total = standardFee + baseCharge
 *   EXPRESS  total = standardFee + expressFee + baseCharge
 * </pre>
 */
@Service
public class ShippingService {

        private static final Logger log = LoggerFactory.getLogger(ShippingService.class);

        /** Fixed courier charge applied to all deliveries (Rs) */
        private static final double STANDARD_COURIER_CHARGE = 10.0;

        /** Extra charge per kg for express delivery (Rs) */
        private static final double EXPRESS_SURCHARGE_PER_KG = 1.2;

        private final WarehouseRepository warehouseRepository;
        private final CustomerRepository customerRepository;
        private final ProductRepository productRepository;
        private final DistanceCalculatorService distanceCalculator;
        private final TransportStrategyFactory transportStrategyFactory;
        private final WarehouseService warehouseService;

        public ShippingService(WarehouseRepository warehouseRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository,
                        DistanceCalculatorService distanceCalculator,
                        TransportStrategyFactory transportStrategyFactory,
                        WarehouseService warehouseService) {
                this.warehouseRepository = warehouseRepository;
                this.customerRepository = customerRepository;
                this.productRepository = productRepository;
                this.distanceCalculator = distanceCalculator;
                this.transportStrategyFactory = transportStrategyFactory;
                this.warehouseService = warehouseService;
        }

        /**
         * Calculate shipping charge from a specific warehouse to a customer for a
         * product.
         *
         * @param warehouseId   Source warehouse ID
         * @param customerId    Destination customer ID
         * @param productId     Product being shipped (determines weight)
         * @param deliverySpeed "standard" or "express"
         * @return Shipping charge details
         */
        @Cacheable(value = "shippingCharge", key = "#warehouseId + '-' + #customerId + '-' + #productId + '-' + #deliverySpeed")
        public ShippingChargeResponse calculateShippingCharge(
                        Long warehouseId, Long customerId, Long productId, String deliverySpeed) {

                // 1. Validate entities
                Warehouse warehouse = warehouseRepository.findById(warehouseId)
                                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", warehouseId));

                Customer customer = customerRepository.findById(customerId)
                                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));

                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));

                // 2. Parse and validate delivery speed
                DeliverySpeed speed = parseDeliverySpeed(deliverySpeed);

                // 3. Calculate distance (warehouse → customer)
                double distanceKm = distanceCalculator.calculateDistanceKm(
                                warehouse.getLatitude(), warehouse.getLongitude(),
                                customer.getLatitude(), customer.getLongitude());

                // 4. Select transport strategy based on distance
                TransportStrategy strategy = transportStrategyFactory.getStrategy(distanceKm);

                // 5. Calculate shipping charge
                double weightKg = product.getWeightKg();
                double baseCharge = strategy.getRate() * distanceKm * weightKg;
                double expressSurcharge = (speed == DeliverySpeed.EXPRESS)
                                ? EXPRESS_SURCHARGE_PER_KG * weightKg
                                : 0.0;
                double totalCharge = STANDARD_COURIER_CHARGE + baseCharge + expressSurcharge;

                // Round to 2 decimal places
                totalCharge = Math.round(totalCharge * 100.0) / 100.0;
                distanceKm = Math.round(distanceKm * 100.0) / 100.0;

                log.info("Shipping charge: Rs {} | {} | {} km | {} | {} kg",
                                totalCharge, strategy.getTransportMode(), distanceKm, speed, weightKg);

                return new ShippingChargeResponse(
                                totalCharge,
                                strategy.getTransportMode().name(),
                                distanceKm,
                                speed.name().toLowerCase(),
                                weightKg);
        }

        /**
         * Combined API: find nearest warehouse for seller, then calculate shipping to
         * customer.
         *
         * @param request Contains sellerId, customerId, productId, deliverySpeed
         * @return Combined response with warehouse info and shipping charge
         */
        public ShippingCalculateResponse calculateFullShipping(ShippingCalculateRequest request) {
                // 1. Find nearest warehouse for the seller
                NearestWarehouseResponse nearestWarehouse = warehouseService.findNearestWarehouse(
                                request.sellerId(), request.productId());

                // 2. Calculate shipping charge from that warehouse to the customer
                ShippingChargeResponse chargeResponse = calculateShippingCharge(
                                nearestWarehouse.warehouseId(),
                                request.customerId(),
                                request.productId(),
                                request.deliverySpeed());

                return new ShippingCalculateResponse(
                                chargeResponse.shippingCharge(),
                                nearestWarehouse,
                                chargeResponse.transportMode(),
                                chargeResponse.distanceKm(),
                                chargeResponse.deliverySpeed());
        }

        // ── Helpers ─────────────────────────────────────────────────────────────────

        /**
         * Parse the delivery speed string into an enum value.
         *
         * @param deliverySpeed Input string (case-insensitive)
         * @return Parsed DeliverySpeed
         * @throws InvalidParameterException if the value is invalid
         */
        private DeliverySpeed parseDeliverySpeed(String deliverySpeed) {
                if (deliverySpeed == null || deliverySpeed.isBlank()) {
                        throw new InvalidParameterException("deliverySpeed is required (standard or express)");
                }
                try {
                        return DeliverySpeed.valueOf(deliverySpeed.trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                        throw new InvalidParameterException(
                                        "Invalid deliverySpeed: '" + deliverySpeed
                                                        + "'. Must be 'standard' or 'express'");
                }
        }
}
