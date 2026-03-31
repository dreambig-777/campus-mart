package com.campusmart.campus_mart.service;

import com.campusmart.campus_mart.dto.*;
import com.campusmart.campus_mart.exception.ResourceNotFoundException;
import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    public ListingService(ListingRepository listingRepository, UserRepository userRepository) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    // Create new listing
    @Transactional
    public ListingResponse createListing(Long userId, ListingRequest request) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Listing listing = new Listing();
        listing.setUser(user);
        listing.setTitle(request.title());
        listing.setDescription(request.description());
        listing.setCategory(request.category());
        listing.setPrice(request.price());
        listing.setNegotiable(java.util.Objects.requireNonNullElse(request.negotiable(), true));
        listing.setConditionStatus(request.conditionStatus() != null ? request.conditionStatus() : "Good");
        listing.setLocation(request.location());
        listing.setLatitude(request.latitude());
        listing.setLongitude(request.longitude());
        listing.setStatus("active");
        listing.setViews(0);
        listing.setCreatedAt(LocalDateTime.now());
        listing.setUpdatedAt(LocalDateTime.now());
        
        // Handle images
        if (request.images() != null && !request.images().isEmpty()) {
            try {
                String imagesJson = new ObjectMapper().writeValueAsString(request.images());
                listing.setImagesJson(imagesJson);
            } catch (Exception e) {
                listing.setImagesJson("[]");
            }
        }

        Listing savedListing = listingRepository.save(listing);
        return mapToListingResponse(savedListing);
    }

    // Get all active listings
    public List<ListingResponse> getAllActiveListings() {
        return listingRepository.findByStatus("active").stream()
                .map(this::mapToListingResponse)
                .collect(Collectors.toList());
    }

    // Get listing by ID
    @Transactional
    public ListingResponse getListingById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Listing ID cannot be null");
        }
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));

        // Increment view count
        Integer views = listing.getViews();
        listing.setViews(views != null ? views + 1 : 1);
        listingRepository.save(listing);

        return mapToListingResponse(listing);
    }

    // Get listings by user
    public List<ListingResponse> getListingsByUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        return listingRepository.findByUser(user).stream()
                .map(this::mapToListingResponse)
                .collect(Collectors.toList());
    }

    // Search listings
    public List<ListingResponse> searchListings(String keyword, String category, Double minPrice, Double maxPrice) {
        return listingRepository.searchListings(keyword, category, minPrice, maxPrice).stream()
                .map(this::mapToListingResponse)
                .collect(Collectors.toList());
    }

    // Get listings by category
    public List<ListingResponse> getListingsByCategory(String category) {
        return listingRepository.findByCategoryAndStatus(category, "active").stream()
                .map(this::mapToListingResponse)
                .collect(Collectors.toList());
    }

    // Update listing
    @Transactional
    public ListingResponse updateListing(Long listingId, Long userId, ListingRequest request) {
        if (listingId == null || userId == null) {
            throw new IllegalArgumentException("IDs cannot be null");
        }
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + listingId));

        // Check if user owns the listing
        User owner = listing.getUser();
        if (owner == null || !owner.getId().equals(userId)) {
            throw new RuntimeException("You can only update your own listings");
        }

        if (request.title() != null) listing.setTitle(request.title());
        if (request.description() != null) listing.setDescription(request.description());
        if (request.category() != null) listing.setCategory(request.category());
        if (java.util.Objects.nonNull(request.price())) listing.setPrice(request.price());
        if (request.negotiable() != null) listing.setNegotiable(request.negotiable());
        if (request.conditionStatus() != null) listing.setConditionStatus(request.conditionStatus());
        if (request.location() != null) listing.setLocation(request.location());

        listing.setUpdatedAt(LocalDateTime.now());

        Listing updatedListing = listingRepository.save(listing);
        return mapToListingResponse(updatedListing);
    }

    // Delete listing (soft delete - mark as inactive)
    @Transactional
    public void deleteListing(Long listingId, Long userId) {
        if (listingId == null || userId == null) {
            throw new IllegalArgumentException("IDs cannot be null");
        }
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + listingId));

        // Check if user owns the listing
        User owner = listing.getUser();
        if (owner == null || !owner.getId().equals(userId)) {
            throw new RuntimeException("You can only delete your own listings");
        }

        listing.setStatus("deleted");
        listingRepository.save(listing);
    }

    // Mark listing as sold
    @Transactional
    public void markAsSold(Long listingId, Long userId) {
        if (listingId == null || userId == null) {
            throw new IllegalArgumentException("IDs cannot be null");
        }
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + listingId));

        User owner = listing.getUser();
        if (owner == null || !owner.getId().equals(userId)) {
            throw new RuntimeException("You can only mark your own listings as sold");
        }

        listing.setStatus("sold");
        listingRepository.save(listing);
    }

    // Get popular listings (most viewed)
    public List<ListingResponse> getPopularListings() {
        return listingRepository.findTop10ByOrderByViewsDesc().stream()
                .map(this::mapToListingResponse)
                .collect(Collectors.toList());
    }

    // Helper method to convert Listing to ListingResponse
    private ListingResponse mapToListingResponse(Listing listing) {
        if (listing == null) return null;
        
        User user = listing.getUser();
        Long ownerId = null;
        String sellerName = null;
        Double sellerRating = null;
        
        if (user != null) {
            ownerId = user.getId();
            sellerName = user.getName();
            sellerRating = user.getRating();
        }
        
        // Parse images from imagesJson
        List<String> images = new ArrayList<>();
        if (listing.getImagesJson() != null && !listing.getImagesJson().isEmpty()) {
            try {
                images = new ObjectMapper().readValue(listing.getImagesJson(), new TypeReference<List<String>>() {});
            } catch (Exception e) {
                images = new ArrayList<>();
            }
        }
        
        return new ListingResponse(
            listing.getId(),
            ownerId,
            sellerName,
            sellerRating,
            listing.getTitle(),
            listing.getDescription(),
            listing.getCategory(),
            listing.getPrice(),
            listing.getNegotiable(),
            listing.getConditionStatus(),
            images,
            listing.getLocation(),
            listing.getStatus(),
            listing.getViews(),
            listing.getCreatedAt()
        );
    }
}