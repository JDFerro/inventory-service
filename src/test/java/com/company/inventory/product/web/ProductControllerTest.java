package com.company.inventory.product.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.company.inventory.common.exception.ResourceNotFoundException;
import com.company.inventory.common.web.GlobalExceptionHandler;
import com.company.inventory.product.Product;
import com.company.inventory.product.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

/** Web-layer test: HTTP contract, validation and error mapping, with the service mocked. */
@WebMvcTest(ProductController.class)
@Import({ProductWebMapper.class, GlobalExceptionHandler.class})
class ProductControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProductService products;

    @Test
    void createWithoutStockReturns201AndLocation() throws Exception {
        when(products.create(any())).thenReturn(product(7L));

        mvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"KB-1","name":"Keyboard","unitPrice":149.90}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/v1/products/7")))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.sku").value("KB-1"));
    }

    @Test
    void createWithInvalidBodyReturns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"","name":"Keyboard","unitPrice":-5}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));
    }

    @Test
    void getUnknownProductReturns404() throws Exception {
        when(products.getById(99L)).thenThrow(new ResourceNotFoundException("Product", 99L));

        mvc.perform(get("/api/v1/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void listReturnsAPageResponse() throws Exception {
        when(products.search(any(), any()))
                .thenReturn(new PageImpl<>(List.of(product(1L)), PageRequest.of(0, 20), 1));

        mvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.page").value(0));
    }

    @Test
    void patchWithEmptyBodyReturns400() throws Exception {
        mvc.perform(patch("/api/v1/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void patchWithOneFieldReturns200() throws Exception {
        when(products.update(eq(1L), any())).thenReturn(product(1L));

        mvc.perform(patch("/api/v1/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unitPrice\": 99.00}"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete("/api/v1/products/1")).andExpect(status().isNoContent());

        verify(products).deactivate(1L);
    }

    @Test
    void nonNumericIdReturns400() throws Exception {
        mvc.perform(get("/api/v1/products/abc")).andExpect(status().isBadRequest());
    }

    private static Product product(Long id) {
        Product product = new Product("kb-1", "Keyboard", null, new BigDecimal("149.90"));
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }
}
