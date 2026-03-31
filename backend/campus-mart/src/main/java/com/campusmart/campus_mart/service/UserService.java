package com.campusmart.campus_mart.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campusmart.campus_mart.dto.AuthResponse;
import com.campusmart.campus_mart.dto.DashboardStatsResponse;
import com.campusmart.campus_mart.dto.LoginRequest;
import com.campusmart.campus_mart.dto.RegisterRequest;
import com.campusmart.campus_mart.dto.UpdateProfileRequest;
import com.campusmart.campus_mart.dto.UserResponse;
import com.campusmart.campus_mart.exception.ResourceNotFoundException;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.MessageRepository;
import com.campusmart.campus_mart.repository.UserRepository;
import com.campusmart.campus_mart.repository.WishlistRepository;
import com.campusmart.campus_mart.utils.PasswordUtil;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final ListingRepository listingRepository;
    private final MessageRepository messageRepository;
    private final WishlistRepository wishlistRepository;
    private final PasswordUtil passwordUtil;

    public UserService(UserRepository userRepository, 
                       ListingRepository listingRepository,
                       MessageRepository messageRepository,
                       WishlistRepository wishlistRepository,
                       PasswordUtil passwordUtil) {
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
        this.messageRepository = messageRepository;
        this.wishlistRepository = wishlistRepository;
        this.passwordUtil = passwordUtil;
    }

    // Register new user
    @Transactional
    public UserResponse registerUser(RegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        
        // Check if email already exists
        String email = request.email();
        if (email != null && userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered");
        }

        // Create new user
        User user = new User();
        user.setName(request.name());
        user.setEmail(email);
        user.setPhone(request.phone());
        
        String password = request.password();
        if (password != null) {
            user.setPasswordHash(passwordUtil.hashPassword(password));
        }
        
        // Set role: STUDENT or SELLER
        String role = request.role();
        if ("SELLER".equalsIgnoreCase(role)) {
            user.setRole("SELLER");
            user.setIsApproved(false); // Sellers need admin approval
        } else {
            user.setRole("STUDENT");
            user.setIsApproved(true); // Students are auto-approved
        }
        
        user.setCreatedAt(LocalDateTime.now());
        user.setRating(0.0);
        user.setTotalSales(0);
        user.setEmailVerified(false);
        user.setIsActive(true);

        // Save to database
        User savedUser = userRepository.save(user);
        return mapToUserResponse(savedUser);
    }

    // Login user
    @Transactional
    public AuthResponse loginUser(LoginRequest request) {
        log.info("UserService.loginUser called with email: {}", request.email());
        
        if (request == null) {
            log.error("Login request is null");
            throw new IllegalArgumentException("Request cannot be null");
        }
        
        String email = request.email();
        if (email == null) {
            log.error("Email is null");
            throw new IllegalArgumentException("Email cannot be null");
        }

        // Find user by email
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            log.warn("No user found with email: {}", email);
            throw new RuntimeException("Invalid email or password");
        }

        User user = userOpt.get();
        log.info("User found: id={}, email={}, role={}, approved={}", user.getId(), user.getEmail(), user.getRole(), user.getIsApproved());

        // Check if seller is approved
        if ("SELLER".equals(user.getRole()) && !Boolean.TRUE.equals(user.getIsApproved())) {
            log.warn("Unapproved seller login attempt: {}", email);
            throw new RuntimeException("Your seller account is pending approval by admin. Please wait for confirmation.");
        }

        // Verify password
        String password = request.password();
        log.debug("Verifying password for user: {}", email);
        boolean passwordMatch = passwordUtil.verifyPassword(password, user.getPasswordHash());
        log.debug("Password verification result: {}", passwordMatch);
        
        if (password == null || !passwordMatch) {
            log.warn("Password verification failed for user: {}", email);
            throw new RuntimeException("Invalid email or password");
        }

        // Update last login time
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Generate simple token (in production, use JWT)
        String token = generateSimpleToken(user);
        log.info("Login successful for user: {}", email);

        return new AuthResponse(token, mapToUserResponse(user));
    }

    // Get user by ID
    public UserResponse getUserById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToUserResponse(user);
    }

    // Get all users (admin only)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    // Update user profile
    @Transactional
    @SuppressWarnings("null")
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (request.name() != null) {
            user.setName(request.name());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        if (request.profilePic() != null) {
            user.setProfilePic(request.profilePic());
        }

        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    // Get user stats for dashboard
    public DashboardStatsResponse getDashboardStats(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        long totalListings = listingRepository.countByUser(user);
        long activeListings = listingRepository.countByUserAndStatus(user, "active");
        long totalMessages = messageRepository.countByReceiver(user) + messageRepository.countBySender(user);
        long unreadMessages = messageRepository.countUnreadMessages(user);
        long wishlistCount = wishlistRepository.countByUser(user);
        
        // Additional stats could be fetched from TransactionRepository when implemented
        long totalSales = 0L;
        double totalEarnings = 0.0;
        
        return new DashboardStatsResponse(
            totalListings,
            activeListings,
            totalMessages,
            unreadMessages,
            totalSales,
            totalEarnings,
            wishlistCount
        );
    }

    // Helper method to convert User to UserResponse Record
    private UserResponse mapToUserResponse(User user) {
        if (user == null) return null;
        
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

    // Simple token generation (replace with JWT in production)
    private String generateSimpleToken(User user) {
        if (user == null || user.getId() == null) {
            return "anonymous:" + System.currentTimeMillis();
        }
        return user.getId() + ":" + System.currentTimeMillis();
    }

    // Set user role (admin only)
    @Transactional
    public UserResponse setUserRole(Long userId, String role) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (role == null || role.isEmpty()) {
            throw new IllegalArgumentException("Role cannot be null or empty");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setRole(role);
        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    // Approve seller (admin only)
    @Transactional
    public UserResponse approveSeller(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (!"SELLER".equals(user.getRole())) {
            throw new IllegalArgumentException("User is not a seller");
        }

        user.setIsApproved(true);
        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    // Reject seller (admin only)
    @Transactional
    public UserResponse rejectSeller(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (!"SELLER".equals(user.getRole())) {
            throw new IllegalArgumentException("User is not a seller");
        }

        user.setIsActive(false);
        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    // Get pending seller approvals
    public List<UserResponse> getPendingSellers() {
        return userRepository.findByRoleAndIsApprovedFalse("SELLER").stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }
}