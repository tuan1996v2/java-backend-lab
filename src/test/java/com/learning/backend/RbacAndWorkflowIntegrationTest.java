package com.learning.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.backend.menu.entity.MenuItem;
import com.learning.backend.menu.entity.MenuItemStatus;
import com.learning.backend.menu.repository.MenuItemRepository;
import com.learning.backend.table.entity.DiningTable;
import com.learning.backend.table.entity.TableStatus;
import com.learning.backend.table.repository.TableRepository;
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
}
