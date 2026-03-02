package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.ShippingChargeResponse;
import com.jumbotail.shipping.exception.InvalidParameterException;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.model.Customer;
import com.jumbotail.shipping.model.Product;
import com.jumbotail.shipping.model.Seller;
import com.jumbotail.shipping.model.Warehouse;
import com.jumbotail.shipping.model.enums.TransportMode;
import com.jumbotail.shipping.repository.CustomerRepository;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import com.jumbotail.shipping.service.strategy.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ShippingService.
 */
@ExtendWith(MockitoExtension.class)
class ShippingServiceTest {

        @Mock
        private WarehouseRepository warehouseRepository;
        @Mock
        private CustomerRepository customerRepository;
        @Mock
        private ProductRepository productRepository;
        @Spy
        private DistanceCalculatorService distanceCalculator;
        @Mock
        private WarehouseService warehouseService;

        private ShippingService shippingService;

        private Warehouse warehouse;
        private Customer customer;
        private Product product;

        @BeforeEach
        void setUp() {
                // Create strategy factory with all strategies
                List<TransportStrategy> strategies = List.of(
                                new AeroplaneTransportStrategy(),
                                new TruckTransportStrategy(),
                                new MiniVanTransportStrategy());
                TransportStrategyFactory factory = new TransportStrategyFactory(strategies);

                shippingService = new ShippingService(
                                warehouseRepository, customerRepository, productRepository,
                                distanceCalculator, factory, warehouseService);

                warehouse = new Warehouse();
                warehouse.setId(1L);
                warehouse.setName("BLR_Warehouse");
                warehouse.setLatitude(12.99999);
                warehouse.setLongitude(37.923273);

                customer = new Customer();
                customer.setId(1L);
                customer.setName("Test Customer");
                customer.setLatitude(11.232);
                customer.setLongitude(23.445495);

                product = new Product();
                product.setId(1L);
                product.setName("Test Product");
                product.setWeightKg(10.0);

                Seller seller = new Seller();
                seller.setId(1L);
                product.setSeller(seller);
        }

        @Test
        @DisplayName("Standard delivery should include base charge + Rs 10 courier")
        void calculateShippingCharge_standardDelivery() {
                when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
                when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
                when(productRepository.findById(1L)).thenReturn(Optional.of(product));

                ShippingChargeResponse response = shippingService.calculateShippingCharge(
                                1L, 1L, 1L, "standard");

                assertNotNull(response);
                assertTrue(response.shippingCharge() > 10.0, "Charge should be > Rs 10 courier fee");
                assertEquals("standard", response.deliverySpeed());
                assertEquals(10.0, response.weightKg());
        }

        @Test
        @DisplayName("Express delivery should be more expensive than standard")
        void calculateShippingCharge_expressMoreThanStandard() {
                when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
                when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
                when(productRepository.findById(1L)).thenReturn(Optional.of(product));

                ShippingChargeResponse standard = shippingService.calculateShippingCharge(
                                1L, 1L, 1L, "standard");
                ShippingChargeResponse express = shippingService.calculateShippingCharge(
                                1L, 1L, 1L, "express");

                assertTrue(express.shippingCharge() > standard.shippingCharge(),
                                "Express (" + express.shippingCharge() + ") should be > Standard ("
                                                + standard.shippingCharge() + ")");
                assertEquals("express", express.deliverySpeed());
        }

        @Test
        @DisplayName("Heavier product should cost more to ship")
        void calculateShippingCharge_heavierProductCostsMore() {
                Product lightProduct = new Product();
                lightProduct.setId(2L);
                lightProduct.setWeightKg(0.5);
                Seller s = new Seller();
                s.setId(1L);
                lightProduct.setSeller(s);

                when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
                when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
                when(productRepository.findById(1L)).thenReturn(Optional.of(product));
                when(productRepository.findById(2L)).thenReturn(Optional.of(lightProduct));

                ShippingChargeResponse heavy = shippingService.calculateShippingCharge(
                                1L, 1L, 1L, "standard");
                ShippingChargeResponse light = shippingService.calculateShippingCharge(
                                1L, 1L, 2L, "standard");

                assertTrue(heavy.shippingCharge() > light.shippingCharge(),
                                "10kg product should cost more than 0.5kg product");
        }

        @Test
        @DisplayName("Should throw for invalid delivery speed")
        void calculateShippingCharge_invalidDeliverySpeed() {
                when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
                when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
                when(productRepository.findById(1L)).thenReturn(Optional.of(product));

                assertThrows(InvalidParameterException.class,
                                () -> shippingService.calculateShippingCharge(1L, 1L, 1L, "superfast"));
        }

        @Test
        @DisplayName("Should throw for non-existent warehouse")
        void calculateShippingCharge_warehouseNotFound() {
                when(warehouseRepository.findById(999L)).thenReturn(Optional.empty());

                assertThrows(ResourceNotFoundException.class,
                                () -> shippingService.calculateShippingCharge(999L, 1L, 1L, "standard"));
        }

        @Test
        @DisplayName("Should throw for non-existent customer")
        void calculateShippingCharge_customerNotFound() {
                when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
                when(customerRepository.findById(999L)).thenReturn(Optional.empty());

                assertThrows(ResourceNotFoundException.class,
                                () -> shippingService.calculateShippingCharge(1L, 999L, 1L, "standard"));
        }

        @Test
        @DisplayName("Transport mode should match distance thresholds")
        void calculateShippingCharge_correctTransportMode() {
                // Set up warehouse and customer to be ~1600 km apart (should use AEROPLANE)
                warehouse.setLatitude(12.9716);
                warehouse.setLongitude(77.5946);
                customer.setLatitude(28.7041);
                customer.setLongitude(77.1025);

                when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
                when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
                when(productRepository.findById(1L)).thenReturn(Optional.of(product));

                ShippingChargeResponse response = shippingService.calculateShippingCharge(
                                1L, 1L, 1L, "standard");

                assertEquals(TransportMode.AEROPLANE.name(), response.transportMode());
        }
}
