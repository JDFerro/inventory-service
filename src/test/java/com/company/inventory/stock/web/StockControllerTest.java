package com.company.inventory.stock.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.company.inventory.common.web.GlobalExceptionHandler;
import com.company.inventory.stock.RegisterMovementCommand;
import com.company.inventory.stock.StockLevel;
import com.company.inventory.stock.StockMovement;
import com.company.inventory.stock.StockService;
import com.company.inventory.stock.domain.InsufficientStockException;
import com.company.inventory.stock.domain.MovementType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StockController.class)
@Import({StockWebMapper.class, GlobalExceptionHandler.class})
class StockControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private StockService stock;

    @Test
    void levelReturnsTheQuantityOnHand() throws Exception {
        when(stock.levelOf(1L)).thenReturn(new StockLevel(1L, "KB-1", 30));

        mvc.perform(get("/api/v1/products/1/stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantityOnHand").value(30))
                .andExpect(jsonPath("$.sku").value("KB-1"));
    }

    @Test
    void registerReturns201() throws Exception {
        when(stock.register(any(RegisterMovementCommand.class)))
                .thenReturn(new StockMovement(1L, MovementType.RECEIPT, 50, "PO received", "PO-1"));

        mvc.perform(post("/api/v1/products/1/stock-movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"RECEIPT\",\"quantity\":50,\"reason\":\"PO received\",\"reference\":\"PO-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("RECEIPT"))
                .andExpect(jsonPath("$.quantity").value(50));
    }

    @Test
    void insufficientStockReturns422WithStableCode() throws Exception {
        when(stock.register(any(RegisterMovementCommand.class)))
                .thenThrow(new InsufficientStockException(1L, 10, 11));

        mvc.perform(post("/api/v1/products/1/stock-movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"ISSUE\",\"quantity\":11}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"));
    }

    @Test
    void nonPositiveQuantityReturns400() throws Exception {
        mvc.perform(post("/api/v1/products/1/stock-movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"RECEIPT\",\"quantity\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void unknownMovementTypeReturns400() throws Exception {
        mvc.perform(post("/api/v1/products/1/stock-movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"TELEPORT\",\"quantity\":5}"))
                .andExpect(status().isBadRequest());
    }
}
