package com.jumbotail.shipping.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jumbotail.shipping.dto.*;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.service.ShippingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ShippingController using MockMvc.
 */
@WebMvcTest(ShippingController.class)
class ShippingControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockBean
        private ShippingService shippingService;

        // ── API 2: GET /api/v1/shipping-charge ──────────────────────────────────

        @Test
        @DisplayName("GET /api/v1/shipping-charge — success")
        void getShippingCharge_success() throws Exception {
                ShippingChargeResponse response = new ShippingChargeResponse(
                                150.0, "TRUCK", 250.5, "standard", 10.0);

                when(shippingService.calculateShippingCharge(1L, 1L, 1L, "standard"))
                                .thenReturn(response);

                mockMvc.perform(get("/api/v1/shipping-charge")
                                .param("warehouseId", "1")
                                .param("customerId", "1")
                                .param("productId", "1")
                                .param("deliverySpeed", "standard"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.shippingCharge").value(150.0))
                                .andExpect(jsonPath("$.transportMode").value("TRUCK"))
                                .andExpect(jsonPath("$.deliverySpeed").value("standard"));
        }

        @Test
        @DisplayName("GET /api/v1/shipping-charge — missing param returns 400")
        void getShippingCharge_missingParam() throws Exception {
                mockMvc.perform(get("/api/v1/shipping-charge")
                                .param("warehouseId", "1")
                                .param("customerId", "1"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("GET /api/v1/shipping-charge — warehouse not found returns 404")
        void getShippingCharge_warehouseNotFound() throws Exception {
                when(shippingService.calculateShippingCharge(eq(999L), anyLong(), anyLong(), anyString()))
                                .thenThrow(new ResourceNotFoundException("Warehouse", 999L));

                mockMvc.perform(get("/api/v1/shipping-charge")
                                .param("warehouseId", "999")
                                .param("customerId", "1")
                                .param("productId", "1")
                                .param("deliverySpeed", "standard"))
                                .andExpect(status().isNotFound());
        }

        // ── API 3: POST /api/v1/shipping-charge/calculate ───────────────────────

        @Test
        @DisplayName("POST /api/v1/shipping-charge/calculate — success")
        void calculateShipping_success() throws Exception {
                NearestWarehouseResponse warehouseResp = new NearestWarehouseResponse(
                                1L, "BLR_Warehouse", new WarehouseLocation(12.99999, 37.923273));
                ShippingCalculateResponse response = new ShippingCalculateResponse(
                                180.0, warehouseResp, "AEROPLANE", 600.0, "express");

                when(shippingService.calculateFullShipping(any(ShippingCalculateRequest.class)))
                                .thenReturn(response);

                ShippingCalculateRequest request = new ShippingCalculateRequest(1L, 1L, 1L, "express");

                mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.shippingCharge").value(180.0))
                                .andExpect(jsonPath("$.nearestWarehouse.warehouseId").value(1))
                                .andExpect(jsonPath("$.transportMode").value("AEROPLANE"))
                                .andExpect(jsonPath("$.deliverySpeed").value("express"));
        }

        @Test
        @DisplayName("POST /api/v1/shipping-charge/calculate — missing fields returns 400")
        void calculateShipping_missingFields() throws Exception {
                String invalidJson = "{ \"sellerId\": 1 }"; // missing customerId, productId, deliverySpeed

                mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/shipping-charge/calculate — empty body returns 400")
        void calculateShipping_emptyBody() throws Exception {
                mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                                .andExpect(status().isBadRequest());
        }
}
