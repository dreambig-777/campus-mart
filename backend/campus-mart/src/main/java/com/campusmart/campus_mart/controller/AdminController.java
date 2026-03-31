package com.campusmart.campus_mart.controller;

import com.campusmart.campus_mart.dto.UserResponse;
import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.MessageRepository;
import com.campusmart.campus_mart.repository.TransactionRepository;
import com.campusmart.campus_mart.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final UserRepository userRepository;
    private final ListingRepository listingRepository;
    private final TransactionRepository transactionRepository;
    private final MessageRepository messageRepository;

    public AdminController(UserRepository userRepository,
                          ListingRepository listingRepository,
                          TransactionRepository transactionRepository,
                          MessageRepository messageRepository) {
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
        this.transactionRepository = transactionRepository;
        this.messageRepository = messageRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getPlatformStats() {
        long totalUsers = userRepository.count();
        long totalListings = listingRepository.count();
        long totalTransactions = transactionRepository.count();
        long totalMessages = messageRepository.count();
        
        long activeListings = listingRepository.findAll().stream()
            .filter(l -> "active".equalsIgnoreCase(l.getStatus()))
            .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("totalListings", totalListings);
        stats.put("activeListings", activeListings);
        stats.put("totalTransactions", totalTransactions);
        stats.put("totalMessages", totalMessages);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll().stream()
            .map(this::mapToUserResponse)
            .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @PostMapping("/users/{userId}/toggle")
    public ResponseEntity<UserResponse> toggleUserStatus(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        user.setIsActive(!user.getIsActive());
        User updated = userRepository.save(user);
        return ResponseEntity.ok(mapToUserResponse(updated));
    }

    @PostMapping("/users/{userId}/set-role")
    public ResponseEntity<UserResponse> setUserRole(
            @PathVariable Long userId,
            @RequestParam String role) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        if (!isValidRole(role)) {
            return ResponseEntity.badRequest().build();
        }

        user.setRole(role);
        User updated = userRepository.save(user);
        return ResponseEntity.ok(mapToUserResponse(updated));
    }

    @GetMapping("/flagged-listings")
    public ResponseEntity<?> getFlaggedListings() {
        List<Listing> flaggedListings = listingRepository.findAll().stream()
            .filter(l -> l.getStatus() != null && l.getStatus().equalsIgnoreCase("flagged"))
            .collect(Collectors.toList());
        return ResponseEntity.ok(flaggedListings);
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/listings/{listingId}")
    public ResponseEntity<Void> deleteListing(@PathVariable Long listingId) {
        if (!listingRepository.existsById(listingId)) {
            return ResponseEntity.notFound().build();
        }
        listingRepository.deleteById(listingId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/sellers/pending")
    public ResponseEntity<List<UserResponse>> getPendingSellers() {
        List<UserResponse> pendingSellers = userRepository.findByRoleAndIsApprovedFalse("SELLER").stream()
            .map(this::mapToUserResponse)
            .collect(Collectors.toList());
        return ResponseEntity.ok(pendingSellers);
    }

    @PostMapping("/sellers/{userId}/approve")
    public ResponseEntity<UserResponse> approveSeller(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        if (!"SELLER".equals(user.getRole())) {
            return ResponseEntity.badRequest().build();
        }

        user.setIsApproved(true);
        User updated = userRepository.save(user);
        return ResponseEntity.ok(mapToUserResponse(updated));
    }

    @PostMapping("/sellers/{userId}/reject")
    public ResponseEntity<?> rejectSeller(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        if (!"SELLER".equals(user.getRole())) {
            return ResponseEntity.badRequest().build();
        }

        user.setIsActive(false);
        User updated = userRepository.save(user);
        return ResponseEntity.ok(mapToUserResponse(updated));
    }

    private boolean isValidRole(String role) {
        return role != null && 
            (role.equals("USER") || role.equals("SELLER") || role.equals("ADMIN"));
    }

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            user.getProfilePic(),
            user.getRole(),
            user.getRating(),
            user.getTotalSales(),
            user.getEmailVerified(),
            user.getCreatedAt()
        );
    }
}
