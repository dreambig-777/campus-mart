package com.campusmart.campus_mart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.campusmart.campus_mart.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    // Find category by name
    Optional<Category> findByName(String name);
    
    // Find all active categories
    List<Category> findByIsActiveTrueOrderByDisplayOrderAsc();
    
    // Check if category exists
    boolean existsByName(String name);
    
    // Find categories with active listings count
    @Query(value = "SELECT c.name, COUNT(l.id) FROM category c LEFT JOIN listing l ON l.category = c.name WHERE l.status = 'active' OR l.id IS NULL GROUP BY c.id, c.name", nativeQuery = true)
    List<Object[]> getCategoryListingCounts();
}