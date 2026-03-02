package com.jumbotail.shipping.controller;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.dto.WarehouseLocation;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.service.WarehouseService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for WarehouseController using MockMvc.
 */
@WebMvcTest(WarehouseController.class)
class WarehouseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WarehouseService warehouseService;

    @Test
    @DisplayName("GET /api/v1/warehouse/nearest — success")
    void getNearestWarehouse_success() throws Exception {
        NearestWarehouseResponse response = new NearestWarehouseResponse(
                1L, "BLR_Warehouse", new WarehouseLocation(12.99999, 37.923273));

        when(warehouseService.findNearestWarehouse(1L, 1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/warehouse/nearest")
                .param("sellerId", "1")
                .param("productId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.warehouseId").value(1))
                .andExpect(jsonPath("$.warehouseName").value("BLR_Warehouse"))
                .andExpect(jsonPath("$.warehouseLocation.lat").value(12.99999));
    }

    @Test
    @DisplayName("GET /api/v1/warehouse/nearest — missing sellerId returns 400")
    void getNearestWarehouse_missingSellerId() throws Exception {
        mockMvc.perform(get("/api/v1/warehouse/nearest")
                .param("productId", "1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/warehouse/nearest — seller not found returns 404")
    void getNearestWarehouse_sellerNotFound() throws Exception {
        when(warehouseService.findNearestWarehouse(999L, 1L))
                .thenThrow(new ResourceNotFoundException("Seller", 999L));

        mockMvc.perform(get("/api/v1/warehouse/nearest")
                .param("sellerId", "999")
                .param("productId", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Seller not found with id: 999"));
    }

    @Test
    @DisplayName("GET /api/v1/warehouse/nearest — invalid param type returns 400")
    void getNearestWarehouse_invalidParamType() throws Exception {
        mockMvc.perform(get("/api/v1/warehouse/nearest")
                .param("sellerId", "abc")
                .param("productId", "1"))
                .andExpect(status().isBadRequest());
    }
}
