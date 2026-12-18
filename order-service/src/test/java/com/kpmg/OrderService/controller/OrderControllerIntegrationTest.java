package com.kpmg.OrderService.controller;

import com.kpmg.OrderService.dto.AuthDtos.LoginRequest;
import com.kpmg.OrderService.dto.OrderDtos.CreateOrderRequest;
import com.kpmg.OrderService.dto.OrderDtos.UpdateOrderRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(username, password))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void fullCrudAndSecurityFlow_shouldEnforceRolesAndOptimisticLocking() throws Exception {
        // 1. Unauthenticated -> 401
        mockMvc.perform(get("/orders"))
                .andExpect(status().isUnauthorized());

        String aliceToken = loginAndGetToken("alice", "password123");
        String bobToken = loginAndGetToken("bob", "password123");
        String adminToken = loginAndGetToken("admin", "password123");

        // 2. ADMIN cannot POST /orders -> 403
        CreateOrderRequest createReq = new CreateOrderRequest("Mechanical Switch", 10, new BigDecimal("1500.00"));
        mockMvc.perform(post("/orders")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isForbidden());

        // 3. CUSTOMER (Alice) creates order -> 201
        MvcResult createRes = mockMvc.perform(post("/orders")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PAYMENT_PENDING"))
                .andReturn();

        long orderId = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        // 4. Bob cannot read Alice's order -> 403
        mockMvc.perform(get("/orders/" + orderId)
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());

        // 5. Alice updates with valid version 0 -> 200 (version becomes 1)
        UpdateOrderRequest validUpdate = new UpdateOrderRequest("Tactile Switch", 12, new BigDecimal("1800.00"), 0L);
        mockMvc.perform(put("/orders/" + orderId)
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));

        // 6. Stale update with version 0 -> 409 Conflict
        mockMvc.perform(put("/orders/" + orderId)
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validUpdate)))
                .andExpect(status().isConflict());

        // 7. Pagination works -> 200
        mockMvc.perform(get("/orders?page=0&size=5")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        // 8. ADMIN deletes order -> 204
        mockMvc.perform(delete("/orders/" + orderId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }
}

