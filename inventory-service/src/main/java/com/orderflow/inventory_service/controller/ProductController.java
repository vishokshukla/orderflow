package com.orderflow.inventory_service.controller;

import com.orderflow.inventory_service.dto.request.CreateProductRequest;
import com.orderflow.inventory_service.dto.request.UpdateProductRequest;
import com.orderflow.inventory_service.dto.response.ProductResponse;
import com.orderflow.inventory_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Validated
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@RequestBody CreateProductRequest createProductRequest) {
        try {
            ProductResponse productResponse = productService.saveProduct(createProductRequest);
            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/id")
                    .buildAndExpand(productResponse.id())
                    .toUri();
            return ResponseEntity.created(location).body(productResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable UUID id) {
        try {
            ProductResponse product = productService.getProductById(id);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        try {
            List<ProductResponse> products = productService.getProductByPage(page, size);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable UUID id, @RequestBody UpdateProductRequest updateProductRequest) {
        try {
            ProductResponse productResponse = productService.updateStockByProductId(id, updateProductRequest);
            return ResponseEntity.ok(productResponse);
        } catch (Exception e) {
            if (e instanceof ResponseStatusException ex && ex.getStatusCode() == HttpStatus.NOT_FOUND)
                return ResponseEntity.notFound().build();
            return ResponseEntity.badRequest().build();
        }
    }

}
