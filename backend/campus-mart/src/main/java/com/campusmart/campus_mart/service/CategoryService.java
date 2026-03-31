package com.campusmart.campus_mart.service;

import com.campusmart.campus_mart.exception.ResourceNotFoundException;
import com.campusmart.campus_mart.model.Category;
import com.campusmart.campus_mart.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Get all categories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Get category by name
    public Category getCategoryByName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Category name cannot be null");
        }
        return categoryRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with name: " + name));
    }
}