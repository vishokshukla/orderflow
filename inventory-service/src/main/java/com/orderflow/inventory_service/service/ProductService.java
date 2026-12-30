package com.orderflow.inventory_service.service;

import com.orderflow.inventory_service.dto.request.CreateProductRequest;
import com.orderflow.inventory_service.dto.request.UpdateProductRequest;
import com.orderflow.inventory_service.dto.response.ProductResponse;
import com.orderflow.inventory_service.entities.Product;
import com.orderflow.inventory_service.entities.Stock;
import com.orderflow.inventory_service.exception.DuplicateResourceException;
import com.orderflow.inventory_service.exception.ResourceNotFoundException;
import com.orderflow.inventory_service.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public ProductResponse saveProduct(CreateProductRequest createProductRequest) {
        if (productRepository.existsBySku(createProductRequest.sku())) {
            throw new DuplicateResourceException(
                    "Product with this SKU already exists"
            );
        }

        Product product = new Product();
        product.setSku(createProductRequest.sku());
        product.setName(createProductRequest.name());
        product.setDescription(createProductRequest.description());
        product.setPrice(createProductRequest.price());

        Stock stock = new Stock();
        stock.setQuantity(createProductRequest.quantity());

        product.setStock(stock);

        product = productRepository.save(product);

        return mapToResponse(product);

    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found"
                ));
        return mapToResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductByPage(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findAll(pageable);
        if (products.isEmpty()) {
            return null;
        }
        return products
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public ProductResponse updateStockByProductId(UUID id, UpdateProductRequest updateProductRequest) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product or Stock Not Found");
        }
        Product product = productRepository.findById(id).orElse(null);
        Stock stock = product.getStock();
        stock.setQuantity(updateProductRequest.quantity());
        product.setStock(stock);

        return mapToResponse(product);

    }

    private ProductResponse mapToResponse(Product product) {
        return new ProductResponse(
                product.getId()
                , product.getSku()
                , product.getName()
                , product.getDescription()
                , product.getPrice()
                , product.getStock() != null ? product.getStock().getQuantity() : null
                , product.getCreatedAt()
                , product.getUpdatedAt()
        );
    }

}
