package com.campusmart.campus_mart.repository;

import com.campusmart.campus_mart.model.Wishlist;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.model.Listing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    
    // Find all wishlist items for a user
    List<Wishlist> findByUser(User user);
    
    long countByUser(User user);
    
    // Find specific wishlist item by user and listing
    Optional<Wishlist> findByUserAndListing(User user, Listing listing);
    
    // Check if listing is in user's wishlist
    boolean existsByUserAndListing(User user, Listing listing);
    
    // Delete wishlist item by user and listing
    void deleteByUserAndListing(User user, Listing listing);
    
    // Count how many users have wishlisted a listing
    long countByListing(Listing listing);
    
    // Find all wishlist items for a user with listing details
    @Query("SELECT w FROM Wishlist w JOIN FETCH w.listing WHERE w.user = :user ORDER BY w.createdAt DESC")
    List<Wishlist> findWishlistWithListings(User user);
}