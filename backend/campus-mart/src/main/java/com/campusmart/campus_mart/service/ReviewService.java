package com.campusmart.campus_mart.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.Review;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.ReviewRepository;
import com.campusmart.campus_mart.repository.UserRepository;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ListingRepository listingRepository;

    public Review createReview(Long reviewerId, Long listingId, int rating, String comment) {
        @SuppressWarnings("null")
        Optional<User> reviewer = userRepository.findById(reviewerId);
        @SuppressWarnings("null")
        Optional<Listing> listing = listingRepository.findById(listingId);

        if (reviewer.isEmpty() || listing.isEmpty()) {
            return null;
        }

        Review review = new Review();
        review.setReviewer(reviewer.get());
        review.setListing(listing.get());
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    public List<Review> getListingReviews(Long listingId) {
        @SuppressWarnings("null")
        Optional<Listing> listing = listingRepository.findById(listingId);
        if (listing.isEmpty()) {
            return List.of();
        }
        return reviewRepository.findByListingOrderByCreatedAtDesc(listing.get());
    }

    public List<Review> getSellerReviews(Long sellerId) {
        @SuppressWarnings("null")
        Optional<User> seller = userRepository.findById(sellerId);
        if (seller.isEmpty()) {
            return List.of();
        }
        return reviewRepository.findByReviewedUserOrderByCreatedAtDesc(seller.get());
    }

    public List<Review> getReviewerReviews(Long reviewerId) {
        Optional<User> reviewer = userRepository.findById(reviewerId);
        if (reviewer.isEmpty()) {
            return List.of();
        }
        return reviewRepository.findByReviewerOrderByCreatedAtDesc(reviewer.get());
    }

    public Optional<Review> getReview(Long id) {
        return reviewRepository.findById(id);
    }

    public Review updateReview(Long id, int rating, String comment) {
        Optional<Review> review = reviewRepository.findById(id);
        if (review.isEmpty()) {
            return null;
        }

        Review rev = review.get();
        if (rating > 0) {
            rev.setRating(rating);
        }
        if (comment != null && !comment.isEmpty()) {
            rev.setComment(comment);
        }

        return reviewRepository.save(rev);
    }

    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }

    public double getSellerAverageRating(Long sellerId) {
        Optional<User> seller = userRepository.findById(sellerId);
        if (seller.isEmpty()) {
            return 0.0;
        }

        List<Review> reviews = reviewRepository.findByReviewedUserOrderByCreatedAtDesc(seller.get());
        if (reviews.isEmpty()) {
            return 0.0;
        }

        return reviews.stream()
            .mapToDouble(Review::getRating)
            .average()
            .orElse(0.0);
    }

    public int getSellerReviewCount(Long sellerId) {
        Optional<User> seller = userRepository.findById(sellerId);
        if (seller.isEmpty()) {
            return 0;
        }

        List<Review> reviews = reviewRepository.findByReviewedUserOrderByCreatedAtDesc(seller.get());
        return reviews.size();
    }

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }
}
