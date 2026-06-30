package com.ecommerce.service.impl;

import com.ecommerce.dto.CategoryDto;
import com.ecommerce.dto.ProductDto;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public Page<ProductDto.Response> getAllProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable).map(this::toResponse);
    }

    @Override
    public Page<ProductDto.Response> getProductsByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryIdAndActiveTrue(categoryId, pageable).map(this::toResponse);
    }

    @Override
    public Page<ProductDto.Response> searchProducts(String query, Pageable pageable) {
        return productRepository.searchProducts(query, pageable).map(this::toResponse);
    }

    @Override
    public ProductDto.Response getProductById(Long id) {
        return toResponse(productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id)));
    }

    @Override
    public List<ProductDto.Response> getFeaturedProducts() {
        return productRepository.findByFeaturedTrueAndActiveTrue().stream().map(this::toResponse).toList();
    }

    @Override
    public List<ProductDto.Response> getNewArrivals() {
        return productRepository.findTop8ByActiveTrueOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ProductDto.Response createProduct(ProductDto.Request request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Product product = Product.builder()
                .name(request.getName()).description(request.getDescription())
                .price(request.getPrice()).originalPrice(request.getOriginalPrice())
                .stock(request.getStock()).imageUrl(request.getImageUrl())
                .brand(request.getBrand()).sku(request.getSku())
                .featured(request.isFeatured()).category(category).build();
        if (request.getImageUrls() != null) product.setImageUrls(request.getImageUrls());
        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductDto.Response updateProduct(Long id, ProductDto.Request request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setBrand(request.getBrand());
        product.setSku(request.getSku());
        product.setFeatured(request.isFeatured());
        product.setCategory(category);
        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        product.setActive(false);
        productRepository.save(product);
    }

    @Override
    public Page<ProductDto.Response> filterProducts(Long categoryId, BigDecimal minPrice,
                                                     BigDecimal maxPrice, Pageable pageable) {
        if (categoryId != null && minPrice != null && maxPrice != null) {
            return productRepository.findByCategoryAndPriceRange(categoryId, minPrice, maxPrice, pageable)
                    .map(this::toResponse);
        } else if (minPrice != null && maxPrice != null) {
            return productRepository.findByPriceRange(minPrice, maxPrice, pageable).map(this::toResponse);
        } else if (categoryId != null) {
            return getProductsByCategory(categoryId, pageable);
        }
        return getAllProducts(pageable);
    }

    private ProductDto.Response toResponse(Product p) {
        ProductDto.Response r = new ProductDto.Response();
        r.setId(p.getId()); r.setName(p.getName()); r.setDescription(p.getDescription());
        r.setPrice(p.getPrice()); r.setOriginalPrice(p.getOriginalPrice());
        r.setStock(p.getStock()); r.setImageUrl(p.getImageUrl());
        r.setImageUrls(p.getImageUrls()); r.setBrand(p.getBrand()); r.setSku(p.getSku());
        r.setRating(p.getRating()); r.setReviewCount(p.getReviewCount());
        r.setActive(p.isActive()); r.setFeatured(p.isFeatured());
        r.setCreatedAt(p.getCreatedAt());
        if (p.getCategory() != null) {
            CategoryDto.Response cat = new CategoryDto.Response();
            cat.setId(p.getCategory().getId());
            cat.setName(p.getCategory().getName());
            cat.setSlug(p.getCategory().getSlug());
            r.setCategory(cat);
        }
        return r;
    }
}
