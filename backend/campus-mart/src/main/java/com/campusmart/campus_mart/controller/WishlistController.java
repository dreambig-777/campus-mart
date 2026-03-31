package com.campusmart.campus_mart.controller;

import com.campusmart.campus_mart.dto.WishlistResponse;
import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.model.Wishlist;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.UserRepository;
import com.campusmart.campus_mart.repository.WishlistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/wishlists")
@CrossOrigin(origins = "*")
public class WishlistController {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ListingRepository listingRepository;

    public WishlistController(WishlistRepository wishlistRepository,
                             UserRepository userRepository,
                             ListingRepository listingRepository) {
        this.wishlistRepository = wishlistRepository;
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<WishlistResponse>> getUserWishlist(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        List<WishlistResponse> wishlist = wishlistRepository.findWishlistWithListings(user).stream()
            .map(w -> new WishlistResponse(
                w.getId(),
                w.getListing().getId(),
                w.getListing().getTitle(),
                w.getListing().getPrice(),
                w.getCreatedAt()
            ))
            .collect(Collectors.toList());

        return ResponseEntity.ok(wishlist);
    }

    @PostMapping("/{userId}")
    public ResponseEntity<WishlistResponse> addToWishlist(
            @PathVariable Long userId,
            @RequestBody WishlistRequest request) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Listing listing = listingRepository.findById(request.listingId()).orElse(null);
        if (listing == null) {
            return ResponseEntity.notFound().build();
        }

        if (wishlistRepository.existsByUserAndListing(user, listing)) {
            return ResponseEntity.badRequest().build();
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setUser(user);
        wishlist.setListing(listing);
        wishlist.setCreatedAt(java.time.LocalDateTime.now());

        Wishlist saved = wishlistRepository.save(wishlist);

        WishlistResponse response = new WishlistResponse(
            saved.getId(),
            saved.getListing().getId(),
            saved.getListing().getTitle(),
            saved.getListing().getPrice(),
            saved.getCreatedAt()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{wishlistId}")
    public ResponseEntity<Void> removeFromWishlist(@PathVariable Long wishlistId) {
        if (!wishlistRepository.existsById(wishlistId)) {
            return ResponseEntity.notFound().build();
        }
        wishlistRepository.deleteById(wishlistId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{userId}/check/{listingId}")
    public ResponseEntity<Boolean> isInWishlist(@PathVariable Long userId, @PathVariable Long listingId) {
        User user = userRepository.findById(userId).orElse(null);
        Listing listing = listingRepository.findById(listingId).orElse(null);

        if (user == null || listing == null) {
            return ResponseEntity.notFound().build();
        }

        boolean exists = wishlistRepository.existsByUserAndListing(user, listing);
        return ResponseEntity.ok(exists);
    }

    public record WishlistRequest(Long listingId) {}
}
