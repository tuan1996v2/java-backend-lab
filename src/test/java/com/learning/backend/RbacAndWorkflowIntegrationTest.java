package com.learning.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.backend.menu.entity.MenuItem;
import com.learning.backend.menu.entity.MenuItemStatus;
import com.learning.backend.menu.repository.MenuItemRepository;
import com.learning.backend.table.entity.DiningTable;
import com.learning.backend.table.entity.TableStatus;
import com.learning.backend.table.repository.TableRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RbacAndWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    private String loginAs(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }

    @Test
    void guestCannotBrowseAllTablesButCanViewBoundTableOrderAndRequestPayment() throws Exception {
        // Guest cannot browse full floor map
        mockMvc.perform(get("/api/tables/search"))
                .andExpect(status().isForbidden());

        DiningTable availableTable = tableRepository.findAll().stream()
                .filter(t -> t.getStatus() == TableStatus.AVAILABLE)
                .findFirst()
                .orElseThrow();
        MenuItem availableMenu = menuItemRepository.findAll().stream()
                .filter(m -> m.getStatus() == MenuItemStatus.AVAILABLE)
                .findFirst()
                .orElseThrow();

        // Guest can check their bound table directly
        mockMvc.perform(get("/api/tables/{id}", availableTable.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(availableTable.getId()));

        // Guest places order at bound table
        String orderBody = """
                {
                  "tableId": %d,
                  "items": [
                    { "menuItemId": %d, "quantity": 2, "note": "Ít cay" }
                  ]
                }
                """.formatted(availableTable.getId(), availableMenu.getId());

        MvcResult orderResult = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.items[0].kitchenStatus").value("PENDING"))
                .andExpect(jsonPath("$.data.paymentRequested").value(false))
                .andReturn();

        long orderId = objectMapper.readTree(orderResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();
        long orderItemId = objectMapper.readTree(orderResult.getResponse().getContentAsString())
                .path("data").path("items").get(0).path("id").asLong();

        // Guest requests payment
        mockMvc.perform(post("/api/orders/{id}/request-payment", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentRequested").value(true));

        // Bound table reflects active order + paymentRequested
        mockMvc.perform(get("/api/tables/{id}", availableTable.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("OCCUPIED"))
                .andExpect(jsonPath("$.data.activeOrderId").value(orderId))
                .andExpect(jsonPath("$.data.paymentRequested").value(true));

        // Kitchen progression RBAC: CHEF cooks & marks READY, WAITER marks SERVED
        String chefToken = loginAs("chef_hung", "123456");
        String waiterToken = loginAs("waiter_tuan", "123456");
        String cashierToken = loginAs("cashier_lan", "123456");
        String managerToken = loginAs("manager_hoa", "123456");

        mockMvc.perform(patch("/api/kitchen/items/{id}/status", orderItemId)
                        .param("status", "COOKING")
                        .header("Authorization", "Bearer " + waiterToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/kitchen/items/{id}/status", orderItemId)
                        .param("status", "COOKING")
                        .header("Authorization", "Bearer " + chefToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.kitchenStatus").value("COOKING"));

        mockMvc.perform(patch("/api/kitchen/items/{id}/status", orderItemId)
                        .param("status", "READY")
                        .header("Authorization", "Bearer " + chefToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.kitchenStatus").value("READY"));

        mockMvc.perform(patch("/api/kitchen/items/{id}/status", orderItemId)
                        .param("status", "SERVED")
                        .header("Authorization", "Bearer " + chefToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/kitchen/items/{id}/status", orderItemId)
                        .param("status", "SERVED")
                        .header("Authorization", "Bearer " + waiterToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.kitchenStatus").value("SERVED"));

        // Cashier checks out & releases table
        String checkoutBody = """
                {
                  "orderId": %d,
                  "method": "CASH",
                  "vatPercent": 8,
                  "discountAmount": 0
                }
                """.formatted(orderId);
        mockMvc.perform(post("/api/payments/checkout")
                        .header("Authorization", "Bearer " + cashierToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody))
                .andExpect(status().isCreated());

        // Waiter cannot lock table, only Manager/Admin can lock table
        mockMvc.perform(patch("/api/tables/{id}/status", availableTable.getId())
                        .header("Authorization", "Bearer " + waiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"LOCKED\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/tables/{id}/status", availableTable.getId())
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"LOCKED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("LOCKED"));

        // Guest cannot order on locked table
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody))
                .andExpect(status().isConflict());

        // Manager unlocks table back to AVAILABLE
        mockMvc.perform(patch("/api/tables/{id}/status", availableTable.getId())
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"AVAILABLE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("AVAILABLE"));
    }

    @Test
    void kitchenQueueAndBatchAggregationWorkAcrossMultipleTables() throws Exception {
        List<DiningTable> freeTables = tableRepository.findAll().stream()
                .filter(t -> t.getStatus() == TableStatus.AVAILABLE)
                .limit(3)
                .toList();
        List<MenuItem> dishes = menuItemRepository.findAll().stream()
                .filter(m -> m.getStatus() == MenuItemStatus.AVAILABLE)
                .limit(3)
                .toList();
        if (freeTables.size() < 3 || dishes.size() < 3) {
            throw new IllegalStateException("Expected at least 3 available tables and 3 menu items in seed data");
        }

        DiningTable t1 = freeTables.get(0);
        DiningTable t2 = freeTables.get(1);
        DiningTable t3 = freeTables.get(2);
        MenuItem d1 = dishes.get(0);
        MenuItem d2 = dishes.get(1);
        MenuItem d3 = dishes.get(2);

        String chefToken = loginAs("chef_hung", "123456");

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "tableId": %d, "items": [{ "menuItemId": %d, "quantity": 1 }] }
                                """.formatted(t1.getId(), d1.getId())))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "tableId": %d, "items": [
                                  { "menuItemId": %d, "quantity": 1, "note": "Ít cay" },
                                  { "menuItemId": %d, "quantity": 1 }
                                ] }
                                """.formatted(t2.getId(), d1.getId(), d2.getId())))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "tableId": %d, "items": [
                                  { "menuItemId": %d, "quantity": 1 },
                                  { "menuItemId": %d, "quantity": 1 }
                                ] }
                                """.formatted(t3.getId(), d2.getId(), d3.getId())))
                .andExpect(status().isCreated());

        // Check chronological FIFO queue
        mockMvc.perform(get("/api/kitchen/queue")
                        .param("status", "PENDING")
                        .header("Authorization", "Bearer " + chefToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(5)));

        // Check grouped dish batches
        MvcResult batchResult = mockMvc.perform(get("/api/kitchen/batches")
                        .param("status", "PENDING")
                        .header("Authorization", "Bearer " + chefToken))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode batches = objectMapper.readTree(batchResult.getResponse().getContentAsString()).path("data");
        JsonNode d1Batch = null;
        JsonNode d2Batch = null;
        JsonNode d3Batch = null;
        for (JsonNode b : batches) {
            long menuId = b.path("menuItemId").asLong();
            if (menuId == d1.getId()) d1Batch = b;
            if (menuId == d2.getId()) d2Batch = b;
            if (menuId == d3.getId()) d3Batch = b;
        }

        org.junit.jupiter.api.Assertions.assertNotNull(d1Batch);
        org.junit.jupiter.api.Assertions.assertNotNull(d2Batch);
        org.junit.jupiter.api.Assertions.assertNotNull(d3Batch);
        org.junit.jupiter.api.Assertions.assertEquals(2, d1Batch.path("totalQuantity").asInt());
        org.junit.jupiter.api.Assertions.assertEquals(2, d2Batch.path("totalQuantity").asInt());
        org.junit.jupiter.api.Assertions.assertEquals(1, d3Batch.path("totalQuantity").asInt());

        // Batch update d1 items PENDING -> COOKING
        long item1 = d1Batch.path("items").get(0).path("id").asLong();
        long item2 = d1Batch.path("items").get(1).path("id").asLong();
        mockMvc.perform(patch("/api/kitchen/items/batch-status")
                        .header("Authorization", "Bearer " + chefToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "orderItemIds": [%d, %d], "status": "COOKING" }
                                """.formatted(item1, item2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].kitchenStatus").value("COOKING"))
                .andExpect(jsonPath("$.data[1].kitchenStatus").value("COOKING"));
    }
}
