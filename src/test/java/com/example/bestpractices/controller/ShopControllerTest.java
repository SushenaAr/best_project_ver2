package com.example.bestpractices.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.bestpractices.dto.OrderRequest;
import com.example.bestpractices.dto.OrderResponse;
import com.example.bestpractices.dto.ProductResponse;
import com.example.bestpractices.service.ShopService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShopController.class)
class ShopControllerTest{

    @Autowired
    private MockMvc mockMvc;

    ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private ShopService shopService;

    @Test
    void shouldGetAllProducts() throws Exception {
        // given
        ProductResponse mockResponse = ProductResponse.builder()
                .data(List.of())
                .count(0)
                .timestamp(Instant.now())
                .build();

        when(shopService.getAllProducts()).thenReturn(mockResponse);

        // when & then
        mockMvc.perform(get("/api/v1/shop/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0));
    }

    @Test
    void shouldCreateOrder() throws Exception {
        //given
        OrderRequest request = OrderRequest.builder()
                .productIds(List.of(1L, 2L))
                .userEmail("test@example.com")
                .build();

        OrderResponse mockResponse = OrderResponse.builder()
                .orderId("ORD-1")
                .status("SUCCESS")
                .message("Order created")
                .timestamp(Instant.now())
                .build();

        when(shopService.createOrder(any(OrderRequest.class))).thenReturn(mockResponse);

        //when & then
        mockMvc.perform(post("/api/v1/shop/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value("ORD-1"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }
}