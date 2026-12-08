package com.company.inventory.product.web;

import com.company.inventory.common.web.PageResponse;
import com.company.inventory.product.Product;
import com.company.inventory.product.ProductSearchCriteria;
import com.company.inventory.product.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** HTTP adapter for the product catalog. It contains no business logic and no conditionals. */
@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Product catalog (CRUD). Stock is managed under /stock-movements.")
public class ProductController {

    private final ProductService products;
    private final ProductWebMapper mapper;

    public ProductController(ProductService products, ProductWebMapper mapper) {
        this.products = products;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Create a product (no stock is required; it starts at zero)")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        Product created = products.create(mapper.toCommand(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(created));
    }

    @GetMapping
    @Operation(summary = "List products (paginated). Filters: q (name or SKU), active")
    public PageResponse<ProductResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return PageResponse.from(products.search(new ProductSearchCriteria(q, active), pageable), mapper::toResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a product by id")
    public ProductResponse get(@PathVariable Long id) {
        return mapper.toResponse(products.getById(id));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a product (only the fields sent are changed)")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        return mapper.toResponse(products.update(id, mapper.toCommand(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deactivate a product (soft delete; its stock history is kept)")
    public void deactivate(@PathVariable Long id) {
        products.deactivate(id);
    }
}
