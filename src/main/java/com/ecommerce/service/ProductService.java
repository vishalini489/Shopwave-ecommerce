package com.ecommerce.service;

import com.ecommerce.dto.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    Page<ProductDto.Response> getAllProducts(Pageable pageable);
    Page<ProductDto.Response> getProductsByCategory(Long categoryId, Pageable pageable);
    Page<ProductDto.Response> searchProducts(String query, Pageable pageable);
    ProductDto.Response getProductById(Long id);
    List<ProductDto.Response> getFeaturedProducts();
    List<ProductDto.Response> getNewArrivals();
    ProductDto.Response createProduct(ProductDto.Request request);
    ProductDto.Response updateProduct(Long id, ProductDto.Request request);
    void deleteProduct(Long id);
    Page<ProductDto.Response> filterProducts(Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
}
