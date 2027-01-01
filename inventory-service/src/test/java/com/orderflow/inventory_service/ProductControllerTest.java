
package com.orderflow.inventory_service;

import com.orderflow.inventory_service.controller.ProductController;
import com.orderflow.inventory_service.dto.response.ProductResponse;
import com.orderflow.inventory_service.exception.DuplicateResourceException;
import com.orderflow.inventory_service.exception.ResourceNotFoundException;
import com.orderflow.inventory_service.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private final UUID productId = UUID.randomUUID();

    private ProductResponse sampleProduct() {
        return new ProductResponse(
                productId,
                "SKU-101",
                "Keyboard",
                "Mechanical keyboard",
                new BigDecimal("1499.00"),
                10,
                Instant.now(),
                Instant.now()
        );
    }

    @Test
    void createProduct_shouldReturn201WhenProductCreated()
            throws Exception {

        when(productService.saveProduct(any()))
                .thenReturn(sampleProduct());

        String request = """
                {
                    "sku": "SKU-101",
                    "name": "Keyboard",
                    "description": "Mechanical keyboard",
                    "price": 1499.00,
                    "quantity": 10
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(productId.toString()))
                .andExpect(jsonPath("$.sku").value("SKU-101"))
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andExpect(jsonPath("$.stockQuantity").value(10));

        verify(productService).saveProduct(any());
    }

    @Test
    void createProduct_shouldReturn400WhenRequestIsInvalid()
            throws Exception {

        String request = """
                {
                    "sku": "",
                    "name": "",
                    "description": "Keyboard",
                    "price": -10,
                    "quantity": -5
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))

                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void createProduct_shouldReturn409WhenSkuAlreadyExists()
            throws Exception {

        when(productService.saveProduct(any()))
                .thenThrow(
                        new DuplicateResourceException("SKU already exists")
                );

        String request = """
                {
                    "sku": "SKU-101",
                    "name": "Keyboard",
                    "description": "Mechanical keyboard",
                    "price": 1499.00,
                    "quantity": 10
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))

                .andExpect(status().isConflict());

        verify(productService).saveProduct(any());
    }

    @Test
    void getProductById_shouldReturn200WhenProductExists()
            throws Exception {

        when(productService.getProductById(productId))
                .thenReturn(sampleProduct());

        mockMvc.perform(get("/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("SKU-101"))
                .andExpect(jsonPath("$.name").value("Keyboard"));

        verify(productService).getProductById(productId);
    }

    @Test
    void getProductById_shouldReturn404WhenProductNotFound()
            throws Exception {

        when(productService.getProductById(productId))
                .thenThrow(
                        new ResourceNotFoundException("Product not found")
                );

        mockMvc.perform(get("/products/{id}", productId))
                .andExpect(status().isNotFound());

        verify(productService).getProductById(productId);
    }

    @Test
    void getAllProducts_shouldReturn200WithPaginatedProducts()
            throws Exception {

        Page<ProductResponse> page = new PageImpl<>(
                List.of(sampleProduct())
        );

        when(productService.getProductByPage(0, 10))
                .thenReturn(page);

        mockMvc.perform(get("/products")
                        .param("page", "0")
                        .param("size", "10"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].sku").value("SKU-101"));

        verify(productService).getProductByPage(0, 10);
    }

    @Test
    void updateStock_shouldReturn200WhenStockUpdated()
            throws Exception {

        ProductResponse updated = new ProductResponse(
                productId,
                "SKU-101",
                "Keyboard",
                "Mechanical keyboard",
                new BigDecimal("1499.00"),
                25,
                Instant.now(),
                Instant.now()
        );

        when(productService.updateStockByProductId(eq(productId), any()))
                .thenReturn(updated);

        String request = """
                {
                    "quantity": 25
                }
                """;

        mockMvc.perform(put("/products/{id}/stock", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(25));

        verify(productService).updateStockByProductId(eq(productId), any());
    }

    @Test
    void updateStock_shouldReturn400WhenQuantityIsInvalid()
            throws Exception {

        String request = """
                {
                    "quantity": -5
                }
                """;

        mockMvc.perform(put("/products/{id}/stock", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))

                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void updateStock_shouldReturn404WhenProductNotFound()
            throws Exception {

        when(productService.updateStockByProductId(eq(productId), any()))
                .thenThrow(
                        new ResourceNotFoundException("Product not found")
                );

        String request = """
                {
                    "quantity": 25
                }
                """;

        mockMvc.perform(put("/products/{id}/stock", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))

                .andExpect(status().isNotFound());

        verify(productService).updateStockByProductId(eq(productId), any());
    }

    @Test
    void updateStock_shouldReturn400WhenQuantityIsNegative() throws Exception {
        mockMvc.perform(put("/products/{id}/stock", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "quantity": -5
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
