package com.campusmart.campus_mart.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.User;

@Repository
public interface ListingRepository extends JpaRepository<Listing, Long> {
    
    // Find all listings by user (seller)
    List<Listing> findByUser(User user);
    
    long countByUser(User user);
    
    long countByUserAndStatus(User user, String status);
    
    // Find active listings only
    List<Listing> findByStatus(String status);
    
    // Find listings by category
    List<Listing> findByCategory(String category);
    
    // Find listings by category and status
    List<Listing> findByCategoryAndStatus(String category, String status);
    
    // Find listings by price range
    List<Listing> findByPriceBetween(Double minPrice, Double maxPrice);
    
    // Find listings by condition
    List<Listing> findByConditionStatus(String conditionStatus);
    
    // Search listings by title containing keyword
    List<Listing> findByTitleContainingIgnoreCase(String keyword);
    
    // Advanced search with multiple criteria
    @Query("SELECT l FROM Listing l WHERE " +
           "(:keyword IS NULL OR LOWER(l.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(l.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:category IS NULL OR l.category = :category) AND " +
           "(:minPrice IS NULL OR l.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR l.price <= :maxPrice) AND " +
           "l.status = 'active'")
    List<Listing> searchListings(@Param("keyword") String keyword,
                                  @Param("category") String category,
                                  @Param("minPrice") Double minPrice,
                                  @Param("maxPrice") Double maxPrice);
    
    // Find listings by user with pagination
    Page<Listing> findByUser(User user, Pageable pageable);
    
    // Find active listings sorted by newest first
    List<Listing> findByStatusOrderByCreatedAtDesc(String status);
    
    // Find listings by location
    List<Listing> findByLocationContainingIgnoreCase(String location);
    
    // Get total count of listings by category
    @Query("SELECT l.category, COUNT(l) FROM Listing l GROUP BY l.category")
    List<Object[]> countListingsByCategory();
    
    // Find popular listings (most views)
    List<Listing> findTop10ByOrderByViewsDesc();
    
    // Find listings created in last 24 hours
    @Query(value = "SELECT * FROM listing WHERE created_at >= CURRENT_DATE - INTERVAL 1 DAY", nativeQuery = true)
    List<Listing> findRecentListings();
}