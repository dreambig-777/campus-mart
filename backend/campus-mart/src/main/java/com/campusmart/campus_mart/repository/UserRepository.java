package com.campusmart.campus_mart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.campusmart.campus_mart.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Find user by email (for login)
    Optional<User> findByEmail(String email);
    
    // Check if email already exists (for registration)
    boolean existsByEmail(String email);
    
    // Find user by phone number
    Optional<User> findByPhone(String phone);
    
    // Find all active users
    List<User> findByIsActiveTrue();
    
    // Find users by role (USER, ADMIN)
    List<User> findByRole(String role);
    
    // Search users by name (contains, case insensitive)
    List<User> findByNameContainingIgnoreCase(String name);
    
    // Find top sellers by total sales
    @Query("SELECT u FROM User u ORDER BY u.totalSales DESC")
    List<User> findTopSellers();
    
    // Count users registered in last 7 days
    @Query(value = "SELECT COUNT(*) FROM user WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)", nativeQuery = true)
    Long countNewUsersLastWeek();
    
    // Find users with rating above given value
    List<User> findByRatingGreaterThanEqual(Double rating);
    
    // Find sellers pending approval
    List<User> findByRoleAndIsApprovedFalse(String role);
}