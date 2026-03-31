package com.campusmart.campus_mart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.Review;
import com.campusmart.campus_mart.model.User;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    // Find all reviews for a user (as reviewedUser)
    List<Review> findByReviewedUser(User reviewedUser);
    
    // Find reviews for a user ordered by created date
    List<Review> findByReviewedUserOrderByCreatedAtDesc(User reviewedUser);
    
    // Find reviews by reviewer
    List<Review> findByReviewer(User reviewer);
    
    // Find reviews by reviewer ordered by created date
    List<Review> findByReviewerOrderByCreatedAtDesc(User reviewer);
    
    // Find review by listing
    List<Review> findByListing(Listing listing);
    
    // Find reviews by listing ordered by created date
    List<Review> findByListingOrderByCreatedAtDesc(Listing listing);
    
    // Find reviews by seller (listing's user) ordered by created date  
    List<Review> findByListing_UserOrderByCreatedAtDesc(User user);
    
    // Calculate average rating for a user
    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r WHERE r.reviewedUser = :user")
    Double calculateAverageRating(@Param("user") User user);
    
    // Count total reviews for a user
    @Query("SELECT COUNT(r) FROM Review r WHERE r.reviewedUser = :user")
    Long countReviewsForUser(@Param("user") User user);
    
    // Find reviews with specific rating
    List<Review> findByReviewedUserAndRating(User reviewedUser, Integer rating);
    
    // Get rating distribution for a user
    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.reviewedUser = :user GROUP BY r.rating")
    List<Object[]> getRatingDistribution(@Param("user") User user);
}