package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.exception.InvalidParameterException;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.model.Product;
import com.jumbotail.shipping.model.Seller;
import com.jumbotail.shipping.model.Warehouse;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.repository.SellerRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WarehouseService.
 */
@ExtendWith(MockitoExtension.class)
class WarehouseServiceTest {

    @Mock
    private SellerRepository sellerRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private WarehouseRepository warehouseRepository;
    @Spy
    private DistanceCalculatorService distanceCalculator;
    @InjectMocks
    private WarehouseService warehouseService;

    private Seller seller;
    private Product product;
    private Warehouse blrWarehouse;
    private Warehouse mumbWarehouse;

    @BeforeEach
    void setUp() {
        seller = new Seller();
        seller.setId(1L);
        seller.setName("Test Seller");
        seller.setLatitude(13.5);
        seller.setLongitude(35.0);

        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setWeightKg(5.0);
        product.setSeller(seller);

        blrWarehouse = new Warehouse();
        blrWarehouse.setId(1L);
        blrWarehouse.setName("BLR_Warehouse");
        blrWarehouse.setLatitude(12.99999);
        blrWarehouse.setLongitude(37.923273);
        blrWarehouse.setIsActive(true);

        mumbWarehouse = new Warehouse();
        mumbWarehouse.setId(2L);
        mumbWarehouse.setName("MUMB_Warehouse");
        mumbWarehouse.setLatitude(11.99999);
        mumbWarehouse.setLongitude(27.923273);
        mumbWarehouse.setIsActive(true);
    }

    @Test
    @DisplayName("Should return nearest warehouse based on seller location")
    void findNearestWarehouse_returnsClosest() {
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(warehouseRepository.findByIsActiveTrue()).thenReturn(List.of(blrWarehouse, mumbWarehouse));

        NearestWarehouseResponse response = warehouseService.findNearestWarehouse(1L, 1L);

        assertNotNull(response);
        assertEquals(1L, response.warehouseId()); // BLR is closer to seller at (13.5, 35.0)
        assertEquals("BLR_Warehouse", response.warehouseName());
    }

    @Test
    @DisplayName("Should throw when seller not found")
    void findNearestWarehouse_sellerNotFound() {
        when(sellerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> warehouseService.findNearestWarehouse(999L, 1L));
    }

    @Test
    @DisplayName("Should throw when product not found")
    void findNearestWarehouse_productNotFound() {
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> warehouseService.findNearestWarehouse(1L, 999L));
    }

    @Test
    @DisplayName("Should throw when product does not belong to seller")
    void findNearestWarehouse_productSellerMismatch() {
        Seller otherSeller = new Seller();
        otherSeller.setId(99L);
        product.setSeller(otherSeller);

        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(InvalidParameterException.class,
                () -> warehouseService.findNearestWarehouse(1L, 1L));
    }

    @Test
    @DisplayName("Should throw when no active warehouses exist")
    void findNearestWarehouse_noActiveWarehouses() {
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(warehouseRepository.findByIsActiveTrue()).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class,
                () -> warehouseService.findNearestWarehouse(1L, 1L));
    }
}
