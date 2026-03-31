package com.campusmart.campus_mart.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.campusmart.campus_mart.dto.ReviewRequest;
import com.campusmart.campus_mart.dto.ReviewResponse;
import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.Review;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.ReviewRepository;
import com.campusmart.campus_mart.repository.UserRepository;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    @SuppressWarnings("null")
    public ResponseEntity<ReviewResponse> submitReview(
            @RequestParam Long reviewerId,
            @RequestBody ReviewRequest request) {
        try {
            Listing listing = listingRepository.findById(request.listingId()).orElse(null);
            User reviewer = userRepository.findById(reviewerId).orElse(null);

            if (listing == null || reviewer == null) {
                return ResponseEntity.badRequest().build();
            }

            User reviewedUser = listing.getUser();
            if (reviewedUser == null) {
                return ResponseEntity.badRequest().build();
            }

            Review review = new Review();
            review.setListing(listing);
            review.setReviewer(reviewer);
            review.setReviewedUser(reviewedUser);
            review.setRating(request.rating());
            review.setComment(request.comment());
            review.setCreatedAt(LocalDateTime.now());

            Review savedReview = reviewRepository.save(review);

            return ResponseEntity.ok(new ReviewResponse(
                savedReview.getId(),
                savedReview.getReviewer().getId(),
                savedReview.getReviewer().getName(),
                savedReview.getListing().getId(),
                savedReview.getListing().getTitle(),
                savedReview.getRating(),
                savedReview.getComment(),
                savedReview.getCreatedAt()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/listing/{listingId}")
    @SuppressWarnings("null")
    public ResponseEntity<List<ReviewResponse>> getListingReviews(@PathVariable Long listingId) {
        try {
            Listing listing = listingRepository.findById(listingId).orElse(null);
            if (listing == null) return ResponseEntity.notFound().build();
            
            List<Review> reviews = reviewRepository.findByListingOrderByCreatedAtDesc(listing);
            List<ReviewResponse> responses = reviews.stream()
                .map(r -> new ReviewResponse(
                    r.getId(),
                    r.getReviewer().getId(),
                    r.getReviewer().getName(),
                    r.getListing().getId(),
                    r.getListing().getTitle(),
                    r.getRating(),
                    r.getComment(),
                    r.getCreatedAt()
                ))
                .toList();
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/seller/{sellerId}")
    @SuppressWarnings("null")
    public ResponseEntity<List<ReviewResponse>> getSellerReviews(@PathVariable Long sellerId) {
        try {
            User seller = userRepository.findById(sellerId).orElse(null);
            if (seller == null) return ResponseEntity.notFound().build();

            List<Review> reviews = reviewRepository.findByReviewedUserOrderByCreatedAtDesc(seller);
            List<ReviewResponse> responses = reviews.stream()
                .map(r -> new ReviewResponse(
                    r.getId(),
                    r.getReviewer().getId(),
                    r.getReviewer().getName(),
                    r.getListing().getId(),
                    r.getListing().getTitle(),
                    r.getRating(),
                    r.getComment(),
                    r.getCreatedAt()
                ))
                .toList();
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @DeleteMapping("/{id}")
    @SuppressWarnings("null")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        try {
            reviewRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}
