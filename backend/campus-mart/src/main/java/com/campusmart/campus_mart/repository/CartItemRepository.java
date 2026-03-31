package com.campusmart.campus_mart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.campusmart.campus_mart.model.CartItem;
import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.User;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    List<CartItem> findByUser(User user);
    
    List<CartItem> findByUserOrderByCreatedAtDesc(User user);
    
    Optional<CartItem> findByUserAndListing(User user, Listing listing);
    
    boolean existsByUserAndListing(User user, Listing listing);
    
    void deleteByUserAndListing(User user, Listing listing);
    
    void deleteByUser(User user);
    
    long countByUser(User user);
}
