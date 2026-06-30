package com.ecommerce.service.impl;

import com.ecommerce.dto.CategoryDto;
import com.ecommerce.entity.Category;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl {

    private final CategoryRepository categoryRepository;

    public List<CategoryDto.Response> getAllCategories() {
        return categoryRepository.findByActiveTrue().stream().map(this::toResponse).toList();
    }

    public CategoryDto.Response getCategoryById(Long id) {
        return toResponse(categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id)));
    }

    @Transactional
    public CategoryDto.Response createCategory(CategoryDto.Request request) {
        if (categoryRepository.existsByName(request.getName()))
            throw new BadRequestException("Category already exists: " + request.getName());
        Category cat = Category.builder()
                .name(request.getName()).description(request.getDescription())
                .imageUrl(request.getImageUrl()).slug(request.getSlug()).build();
        return toResponse(categoryRepository.save(cat));
    }

    @Transactional
    public CategoryDto.Response updateCategory(Long id, CategoryDto.Request request) {
        Category cat = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
        cat.setName(request.getName()); cat.setDescription(request.getDescription());
        cat.setImageUrl(request.getImageUrl()); cat.setSlug(request.getSlug());
        return toResponse(categoryRepository.save(cat));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category cat = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
        cat.setActive(false);
        categoryRepository.save(cat);
    }

    private CategoryDto.Response toResponse(Category c) {
        CategoryDto.Response r = new CategoryDto.Response();
        r.setId(c.getId()); r.setName(c.getName()); r.setDescription(c.getDescription());
        r.setImageUrl(c.getImageUrl()); r.setSlug(c.getSlug());
        r.setActive(c.isActive()); r.setCreatedAt(c.getCreatedAt());
        r.setProductCount(c.getProducts() != null ? c.getProducts().size() : 0);
        return r;
    }
}
