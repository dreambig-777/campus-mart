package com.campusmart.campus_mart.controller;

import com.campusmart.campus_mart.dto.ListingResponse;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.TransactionRepository;
import com.campusmart.campus_mart.repository.UserRepository;
import com.campusmart.campus_mart.service.ListingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sellers")
@CrossOrigin(origins = "*")
public class SellerController {

    private final UserRepository userRepository;
    private final ListingRepository listingRepository;
    private final ListingService listingService;
    private final TransactionRepository transactionRepository;

    public SellerController(UserRepository userRepository,
                          ListingRepository listingRepository,
                          ListingService listingService,
                          TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
        this.listingService = listingService;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/{userId}/stats")
    public ResponseEntity<Map<String, Object>> getSellerStats(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        long totalListings = listingRepository.countByUser(user);
        long activeListings = listingRepository.countByUserAndStatus(user, "active");
        long soldListings = listingRepository.countByUserAndStatus(user, "sold");
        long totalSales = transactionRepository.countBySeller(user);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalListings", totalListings);
        stats.put("activeListings", activeListings);
        stats.put("soldListings", soldListings);
        stats.put("totalSales", totalSales);
        stats.put("rating", user.getRating());
        stats.put("totalEarnings", user.getTotalSales() * 1.0);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/{userId}/listings")
    public ResponseEntity<List<ListingResponse>> getSellerListings(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        List<ListingResponse> listings = listingService.getListingsByUser(user.getId());
        return ResponseEntity.ok(listings);
    }

    @GetMapping("/{userId}/transactions")
    public ResponseEntity<?> getSellerTransactions(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        var transactions = transactionRepository.findBySeller(user);
        return ResponseEntity.ok(transactions);
    }
}
