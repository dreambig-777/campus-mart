package com.campusmart.campus_mart.controller;

import com.campusmart.campus_mart.dto.DashboardStatsResponse;
import com.campusmart.campus_mart.dto.UpdateProfileRequest;
import com.campusmart.campus_mart.dto.UserResponse;
import com.campusmart.campus_mart.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get user profile
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // Update profile
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateProfile(@PathVariable Long id, @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(id, request));
    }

    // Get dashboard stats
    @GetMapping("/{id}/dashboard")
    public ResponseEntity<DashboardStatsResponse> getDashboard(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getDashboardStats(id));
    }

    // Get all users (admin)
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // Set user role (admin only)
    @PostMapping("/{id}/set-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> setUserRole(
            @PathVariable Long id,
            @RequestParam String role) {
        
        // Validate role
        if (!isValidRole(role)) {
            return ResponseEntity.badRequest().build();
        }
        
        return ResponseEntity.ok(userService.setUserRole(id, role));
    }

    // Helper method to validate role
    private boolean isValidRole(String role) {
        return role != null && (role.equals("USER") || role.equals("SELLER") || role.equals("ADMIN"));
    }
}