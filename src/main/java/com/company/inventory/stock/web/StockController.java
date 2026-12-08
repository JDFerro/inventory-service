package com.company.inventory.stock.web;

import com.company.inventory.common.web.PageResponse;
import com.company.inventory.stock.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** HTTP adapter for the stock ledger. */
@RestController
@RequestMapping("/api/v1/products/{productId}")
@Tag(name = "Stock", description = "Stock on hand and the movements that change it")
public class StockController {

    private final StockService stock;
    private final StockWebMapper mapper;

    public StockController(StockService stock, StockWebMapper mapper) {
        this.stock = stock;
        this.mapper = mapper;
    }

    @GetMapping("/stock")
    @Operation(summary = "Current stock on hand (0 for a product that never received stock)")
    public StockLevelResponse level(@PathVariable Long productId) {
        return mapper.toResponse(stock.levelOf(productId));
    }

    @PostMapping("/stock-movements")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a stock movement (receipt, issue or adjustment)")
    public StockMovementResponse register(
            @PathVariable Long productId, @Valid @RequestBody RegisterMovementRequest request) {
        return mapper.toResponse(stock.register(mapper.toCommand(productId, request)));
    }

    @GetMapping("/stock-movements")
    @Operation(summary = "Movement history of a product, newest first")
    public PageResponse<StockMovementResponse> history(
            @PathVariable Long productId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(stock.history(productId, pageable), mapper::toResponse);
    }
}
