package com.company.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * End-to-end test against a real PostgreSQL started by Testcontainers (requires Docker).
 * Flyway runs the real migrations and Hibernate validates them against the entities.
 */
@SpringBootTest(properties = "db_password=unused-the-testcontainers-datasource-overrides-it")
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class InventoryApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mvc;

    @Test
    void productLifecycleWithStockLedger() throws Exception {
        String sku = uniqueSku();
        long id = createProduct(sku);

        // A product can exist without any stock.
        mvc.perform(get("/api/v1/products/{id}/stock", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantityOnHand").value(0));

        // Stock can be added later, and more than once.
        movement(id, "RECEIPT", 50).andExpect(status().isCreated()).andExpect(jsonPath("$.quantity").value(50));
        movement(id, "ISSUE", 20).andExpect(status().isCreated()).andExpect(jsonPath("$.quantity").value(20));
        movement(id, "RECEIPT", 5).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/products/{id}/stock", id)).andExpect(jsonPath("$.quantityOnHand").value(35));

        // Business rule: stock can never go negative.
        movement(id, "ISSUE", 36)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"));

        // History is newest first and complete.
        mvc.perform(get("/api/v1/products/{id}/stock-movements", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void duplicateSkuIsAConflict() throws Exception {
        String sku = uniqueSku();
        createProduct(sku);

        mvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(sku)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DATA_CONFLICT"));
    }

    @Test
    void patchChangesOnlyTheFieldsSent() throws Exception {
        long id = createProduct(uniqueSku());

        mvc.perform(patch("/api/v1/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unitPrice\": 99.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitPrice").value(99.00))
                .andExpect(jsonPath("$.name").value("Keyboard"));
    }

    @Test
    void deactivatedProductKeepsHistoryButRejectsMovements() throws Exception {
        long id = createProduct(uniqueSku());
        movement(id, "RECEIPT", 10).andExpect(status().isCreated());

        mvc.perform(delete("/api/v1/products/{id}", id)).andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/products/{id}", id)).andExpect(jsonPath("$.active").value(false));
        movement(id, "RECEIPT", 1)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("PRODUCT_INACTIVE"));
        mvc.perform(get("/api/v1/products/{id}/stock", id)).andExpect(jsonPath("$.quantityOnHand").value(10));
    }

    @Test
    void unknownProductReturns404() throws Exception {
        mvc.perform(get("/api/v1/products/{id}", 987654321L)).andExpect(status().isNotFound());
    }

    @Test
    void invalidSortPropertyReturns400() throws Exception {
        mvc.perform(get("/api/v1/products").param("sort", "doesNotExist,asc")).andExpect(status().isBadRequest());
    }

    @Test
    void concurrentIssuesNeverOversell() throws Exception {
        long id = createProduct(uniqueSku());
        movement(id, "RECEIPT", 10).andExpect(status().isCreated());

        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Integer>> attempts = new ArrayList<>();
            for (int i = 0; i < 25; i++) {
                attempts.add(() -> movement(id, "ISSUE", 1).andReturn().getResponse().getStatus());
            }
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> result : pool.invokeAll(attempts)) {
                statuses.add(result.get());
            }

            assertThat(statuses.stream().filter(code -> code == 201).count()).isEqualTo(10);
            assertThat(statuses.stream().filter(code -> code == 422).count()).isEqualTo(15);
        } finally {
            pool.shutdownNow();
        }
        mvc.perform(get("/api/v1/products/{id}/stock", id)).andExpect(jsonPath("$.quantityOnHand").value(0));
    }

    // ---- helpers ----------------------------------------------------------------------

    private long createProduct(String sku) throws Exception {
        String body = mvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(sku)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private org.springframework.test.web.servlet.ResultActions movement(long productId, String type, int quantity)
            throws Exception {
        return mvc.perform(post("/api/v1/products/{id}/stock-movements", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"%s\",\"quantity\":%d}".formatted(type, quantity)));
    }

    private static String productJson(String sku) {
        return "{\"sku\":\"%s\",\"name\":\"Keyboard\",\"unitPrice\":149.90}".formatted(sku);
    }

    private static String uniqueSku() {
        return "SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
