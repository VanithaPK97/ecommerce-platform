package com.vanitha.ecommerce.service;

import com.vanitha.ecommerce.dto.PageResponse;
import com.vanitha.ecommerce.dto.ProductRequest;
import com.vanitha.ecommerce.dto.ProductResponse;
import com.vanitha.ecommerce.dto.PurchaseResponse;
import com.vanitha.ecommerce.entity.Product;
import com.vanitha.ecommerce.exception.InsufficientStockException;
import com.vanitha.ecommerce.exception.ProductNotFoundException;
import com.vanitha.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product createProduct() {
        return Product.builder()
                .id(1L)
                .name("MacBook Pro")
                .description("Apple laptop")
                .price(new BigDecimal("150000.00"))
                .stock(10)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createProduct_shouldReturnCreatedProduct(){
        ProductRequest productRequest = ProductRequest.builder().name("Macbook Pro").description("Apple laptop").price(new BigDecimal("150000")).stock(10).build();
        Product savedProduct = Product.builder()
                .id(1L)
                .name("MacBook Pro")
                .description("Apple laptop")
                .price(new BigDecimal("150000"))
                .stock(10)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        when(productRepository.save(any(Product.class))).thenReturn(savedProduct); // I don't care exactly which Product object is passed. If a Product is passed, return savedProduct.

        ProductResponse productResponse = productService.createProduct(productRequest);
        assertEquals(1L, productResponse.getId());
        assertEquals("MacBook Pro", productResponse.getName());
        assertEquals("Apple laptop", productResponse.getDescription());
        assertEquals(new BigDecimal("150000"), productResponse.getPrice());
        assertEquals(10, productResponse.getStock());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void getProductById_shouldThrowExceptionWhenProductDoesNotExist(){
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(999L));
        verify(productRepository).findById(999L);
        //when(productRepository.findById(999L)).thenThrow(new RuntimeException("Database error"));
        //verifyNoInteractions(productRepository);
    }

    @Test
    void getProductById_shouldReturnProduct(){
        Product product = Product.builder()
                .id(1L)
                .name("Macbook Pro")
                .description("Apple laptop")
                .price(new BigDecimal("150000"))
                .stock(10)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product)); //When findById(1L) is called, then return this product.
        ProductResponse productResponse = productService.getProductById(1L);
        assertEquals(1L, productResponse.getId());
        assertEquals("Macbook Pro", productResponse.getName());

        verify(productRepository).findById(1L); // Verify that findById(1L) was called.
    }

    @Test
    void getProductById_shouldThrowProductNotFoundException(){
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(99L));
        verify(productRepository).findById(99L);
    }

    @Test
    void getAllProducts_shouldReturnAllProducts(){
        Product product1 = Product.builder()
                .id(1L)
                .name("MacBook Pro")
                .price(new BigDecimal("150000"))
                .stock(10)
                .build();
        Product product2 = Product.builder()
                .id(2L)
                .name("iPhone")
                .price(new BigDecimal("80000"))
                .stock(20)
                .build();
        when(productRepository.findAll()).thenReturn(List.of(product1, product2));

        List<ProductResponse> response = productService.getAllProducts();

        assertEquals(2, response.size());
        assertEquals("MacBook Pro", response.get(0).getName());
        assertEquals(2L, response.get(1).getId());

        verify(productRepository).findAll();
    }

    @Test
    void getProducts_shouldReturnPaginatedProducts() {
        Product product1 = createProduct();
        Product product2 = createProduct();

        Pageable pageable = PageRequest.of(0, 2);

        Page<Product> productPage = new PageImpl<>(
                List.of(product1, product2),
                pageable,
                3
        );

        when(productRepository.findAll(pageable))
                .thenReturn(productPage);

        PageResponse<ProductResponse> result =
                productService.getProducts(pageable);

        assertEquals(2, result.content().size());
        assertEquals(3, result.totalElements());
        assertEquals(2, result.totalPages());

        verify(productRepository).findAll(pageable);
    }

    @Test
    void updateProduct_shouldReturnUpdatedProduct(){
        Product existingProduct = Product.builder()
                .id(1L)
                .name("Old Product")
                .description("Old description")
                .price(new BigDecimal("100000"))
                .stock(10)
                .build();
        ProductRequest productRequest = ProductRequest.builder().name("Macbook Pro").description("Apple laptop").price(new BigDecimal("150000")).stock(30).build();
        Product updatedProduct = Product.builder().id(1L).name("Macbook Pro").description("Apple laptop").price(new BigDecimal("150000")).stock(30).build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);
        ProductResponse productResponse = productService.updateProduct(1L, productRequest);
        assertEquals("Macbook Pro", productResponse.getName());
        assertEquals("Apple laptop", productResponse.getDescription());
        assertEquals(new BigDecimal("150000"), productResponse.getPrice());
        assertEquals(30, productResponse.getStock());
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void deleteProduct_shouldDeleteProduct(){
        Long productId = 1L;
        Product product = new Product();
        product.setId(1L);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        productService.deleteProduct(productId);
        verify(productRepository).delete(product);
    }

    @Test
    void shouldPurchaseProductSuccessfully() {

        Product product = createProduct();
        product.setStock(10);

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        PurchaseResponse response =
                productService.purchaseProduct(1L, 2);

        assertEquals(8, product.getStock());
        assertEquals(2, response.purchasedQuantity());
        assertEquals(8, response.remainingStock());

        verify(productRepository).findByIdForUpdate(1L);
    }

    @Test
    void shouldThrowExceptionWhenStockIsInsufficient() {

        Product product = createProduct();
        product.setStock(2);

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        InsufficientStockException ex = assertThrows(
                InsufficientStockException.class,
                () -> productService.purchaseProduct(1L, 5)
        );
        assertEquals(5, ex.getRequested());
        assertEquals(2, ex.getAvailable());

        assertEquals(2, product.getStock());
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.purchaseProduct(1L, 2)
        );
    }
}
