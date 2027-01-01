package com.orderflow.inventory_service;

import com.orderflow.inventory_service.dto.request.CreateProductRequest;
import com.orderflow.inventory_service.dto.request.UpdateProductRequest;
import com.orderflow.inventory_service.dto.response.ProductResponse;
import com.orderflow.inventory_service.entities.Product;
import com.orderflow.inventory_service.entities.Stock;
import com.orderflow.inventory_service.exception.DuplicateResourceException;
import com.orderflow.inventory_service.exception.ResourceNotFoundException;
import com.orderflow.inventory_service.repositories.ProductRepository;
import com.orderflow.inventory_service.repositories.StockRepository;
import com.orderflow.inventory_service.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockRepository stockRepository;

    @InjectMocks
    private ProductService productService;

    private final UUID productId = UUID.randomUUID();

    @Test
    void createProduct_shouldCreateProductSuccessfully() {  //Product creation
        when(productRepository.existsBySku("KB_BLK_LGTC"))
                .thenReturn(false);
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CreateProductRequest createProductRequest = new CreateProductRequest(
                "KB_BLK_LGTC"
                , "Keyboard"
                , "Keyboard Black Logitech"
                , new BigDecimal("499.00")
                , 2
        );

        ProductResponse response = productService.saveProduct(createProductRequest);

        assertEquals("KB_BLK_LGTC", response.sku());
        assertEquals("Keyboard", response.name());
        assertEquals("Keyboard Black Logitech", response.description());
        assertEquals(new BigDecimal("499.00"), response.price());
        assertEquals(2, response.stockQuantity());

        verify(productRepository).existsBySku("KB_BLK_LGTC");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_shouldThrowExceptionWhenSkuAlreadyExists() { //Duplicate SKU
        CreateProductRequest request = new CreateProductRequest(
                "SKU-101",
                "Keyboard",
                "Mechanical keyboard",
                new BigDecimal("1499.00"),
                10
        );

        when(productRepository.existsBySku("SKU-101"))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class
                , () -> productService.saveProduct(request));

        verify(productRepository, never()).save(any());
    }

    @Test
    void getProductById_shouldReturnProductWhenExists() { //Product found

        Product product = new Product();
        product.setSku("SKU-101");
        product.setName("Keyboard");
        product.setDescription("Keyboard Black Logitech");
        product.setPrice(new BigDecimal("1499.00"));

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        ProductResponse response = productService.getProductById(productId);

        assertEquals("SKU-101", response.sku());
        assertEquals("Keyboard", response.name());

        verify(productRepository).findById(productId);
    }

    @Test
    void getProductById_shouldThrowExceptionWhenNotFound() { //Product not found
        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class
                , () -> productService.getProductById(productId));
        verify(productRepository).findById(productId);
    }

    @Test
    void getAllProducts_shouldReturnPaginatedProducts() { //Product pagination

        Product product = new Product();
        product.setSku("SKU-101");
        product.setName("Keyboard");
        product.setDescription("Keyboard Black Logitech");
        product.setPrice(new BigDecimal("1499.00"));

        Page<Product> page = new PageImpl<>(List.of(product)
                , PageRequest.of(0, 10)
                , 1);

        when(productRepository.findAll(any(PageRequest.class)))
                .thenReturn(page);

        Page<ProductResponse> responses = productService.getProductByPage(0, 10);

        assertEquals(1, responses.getTotalElements());
        assertEquals(1, responses.getContent().size());
        assertEquals("Keyboard", responses.getContent().get(0).name());

        verify(productRepository).findAll(any(PageRequest.class));

    }

    @Test
    void updateStock_shouldUpdateQuantitySuccessfully() {//	Stock update

        Product product = new Product();
        product.setSku("SKU-101");
        product.setName("Keyboard");
        product.setDescription("Keyboard Black Logitech");
        product.setPrice(new BigDecimal("1499.00"));

        UpdateProductRequest request = new UpdateProductRequest(20);

        Stock stock = new Stock();
        stock.setQuantity(10);

        product.setStock(stock);

        when(productRepository.existsById(productId)).thenReturn(true);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        ProductResponse response =
                productService.updateStockByProductId(productId, request);

        assertEquals(20, response.stockQuantity());
        assertEquals(20, product.getStock().getQuantity());

        verify(productRepository).existsById(productId);
        verify(productRepository).findById(productId);
    }

    @Test
    void updateStock_shouldThrowExceptionWhenProductNotFound() {

        UpdateProductRequest request = new UpdateProductRequest(20);

        when(productRepository.existsById(productId)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.updateStockByProductId(productId, request)
        );

        verify(productRepository).existsById(productId);

        verify(productRepository, never()).findById(any());
        verifyNoInteractions(stockRepository);
    }
}
