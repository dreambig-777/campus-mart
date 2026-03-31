package com.campusmart.campus_mart.controller;

import com.campusmart.campus_mart.dto.ListingRequest;
import com.campusmart.campus_mart.dto.ListingResponse;
import com.campusmart.campus_mart.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/listings")
@CrossOrigin(origins = "*")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    // Create new listing
    @PostMapping("/{userId}")
    public ResponseEntity<ListingResponse> createListing(@PathVariable Long userId, @Valid @RequestBody ListingRequest request) {
        ListingResponse listing = listingService.createListing(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(listing);
    }

    // Get all active listings
    @GetMapping
    public ResponseEntity<List<ListingResponse>> getAllListings() {
        return ResponseEntity.ok(listingService.getAllActiveListings());
    }

    // Get listing by ID
    @GetMapping("/{id}")
    public ResponseEntity<ListingResponse> getListingById(@PathVariable Long id) {
        return ResponseEntity.ok(listingService.getListingById(id));
    }

    // Get listings by user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ListingResponse>> getListingsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(listingService.getListingsByUser(userId));
    }

    // Search listings
    @GetMapping("/search")
    public ResponseEntity<List<ListingResponse>> searchListings(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {
        return ResponseEntity.ok(listingService.searchListings(keyword, category, minPrice, maxPrice));
    }

    // Get listings by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ListingResponse>> getListingsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(listingService.getListingsByCategory(category));
    }

    // Update listing
    @PutMapping("/{listingId}/{userId}")
    public ResponseEntity<ListingResponse> updateListing(
            @PathVariable Long listingId,
            @PathVariable Long userId,
            @Valid @RequestBody ListingRequest request) {
        return ResponseEntity.ok(listingService.updateListing(listingId, userId, request));
    }

    // Delete listing
    @DeleteMapping("/{listingId}/{userId}")
    public ResponseEntity<Void> deleteListing(@PathVariable Long listingId, @PathVariable Long userId) {
        listingService.deleteListing(listingId, userId);
        return ResponseEntity.noContent().build();
    }

    // Mark as sold
    @PostMapping("/{listingId}/sold/{userId}")
    public ResponseEntity<Void> markAsSold(@PathVariable Long listingId, @PathVariable Long userId) {
        listingService.markAsSold(listingId, userId);
        return ResponseEntity.ok().build();
    }

    // Get popular listings
    @GetMapping("/popular")
    public ResponseEntity<List<ListingResponse>> getPopularByViews() {
        return ResponseEntity.ok(listingService.getPopularListings());
    }
}