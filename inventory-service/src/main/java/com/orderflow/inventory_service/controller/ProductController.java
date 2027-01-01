package com.orderflow.inventory_service.controller;

import com.orderflow.inventory_service.dto.request.CreateProductRequest;
import com.orderflow.inventory_service.dto.request.UpdateProductRequest;
import com.orderflow.inventory_service.dto.response.ProductResponse;
import com.orderflow.inventory_service.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Validated
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody CreateProductRequest createProductRequest) {
        ProductResponse productResponse = productService.saveProduct(createProductRequest);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(productResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(productResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(
            @PathVariable UUID id) {
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        Page<ProductResponse> products = productService.getProductByPage(page, size);
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable UUID id
            , @Valid @RequestBody UpdateProductRequest updateProductRequest) {
        ProductResponse productResponse = productService.updateStockByProductId(id, updateProductRequest);
        return ResponseEntity.ok(productResponse);
    }

}
