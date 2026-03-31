package com.campusmart.campus_mart.repository;

import com.campusmart.campus_mart.model.Transaction;
import com.campusmart.campus_mart.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    // Find transactions by buyer
    List<Transaction> findByBuyer(User buyer);
    
    // Find transactions by seller
    List<Transaction> findBySeller(User seller);
    
    // Count transactions by seller
    long countBySeller(User seller);
    
    // Find transactions by status
    List<Transaction> findByStatus(String status);
    
    // Find transactions by buyer and status
    List<Transaction> findByBuyerAndStatus(User buyer, String status);
    
    // Find transactions by seller and status
    List<Transaction> findBySellerAndStatus(User seller, String status);
    
    // Find transaction by listing
    Optional<Transaction> findByListingId(Long listingId);
    
    // Calculate total earnings for a seller
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.seller = :seller AND t.status = 'completed'")
    Double calculateTotalEarnings(@Param("seller") User seller);
    
    // Calculate total spent by a buyer
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.buyer = :buyer AND t.status = 'completed'")
    Double calculateTotalSpent(@Param("buyer") User buyer);
    
    // Get transaction statistics by status
    @Query("SELECT t.status, COUNT(t) FROM Transaction t GROUP BY t.status")
    List<Object[]> getTransactionStats();
    
    // Find recent transactions
    List<Transaction> findTop10ByOrderByCreatedAtDesc();
}