package com.scaler.backendcapstoneproject.controllers;

import com.scaler.backendcapstoneproject.dtos.ProductDto;
import com.scaler.backendcapstoneproject.exceptions.ProductNotFoundException;
import com.scaler.backendcapstoneproject.mappers.ProductMapper;
import com.scaler.backendcapstoneproject.models.Product;
import com.scaler.backendcapstoneproject.services.ProductService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductDto> getAllProducts() {
        return productService.getAllProducts().stream()
                .map(ProductMapper::toDto)
                .toList();
    }

    // Cache-aside: first call hits MySQL and stores the DTO in Redis ("products::<id>"),
    // later calls are served from Redis. Exceptions (404/400) are never cached.
    @Cacheable(cacheNames = "products", key = "#id")
    @GetMapping("/{id}")
    public ProductDto getProductById(@PathVariable Long id) {
        validateId(id);
        Product product = productService.getProductById(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        return ProductMapper.toDto(product);
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto request) {
        Product created = productService.createProduct(ProductMapper.toModel(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductMapper.toDto(created));
    }

    // Write-through: store the updated DTO so the cache never serves the old version
    @CachePut(cacheNames = "products", key = "#id")
    @PutMapping("/{id}")
    public ProductDto replaceProduct(@PathVariable Long id, @RequestBody ProductDto request) {
        validateId(id);
        Product updated = productService.replaceProduct(id, ProductMapper.toModel(request));
        if (updated == null) {
            throw new ProductNotFoundException(id);
        }
        return ProductMapper.toDto(updated);
    }

    // Evict so a soft-deleted product is not served from the cache
    @CacheEvict(cacheNames = "products", key = "#id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        validateId(id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();   // 204
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Product id must be a positive number");
        }
    }
}