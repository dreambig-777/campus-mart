package com.campusmart.campus_mart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.campusmart.campus_mart.model.Order;
import com.campusmart.campus_mart.model.User;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByBuyerOrderByCreatedAtDesc(User buyer);
    
    @Query("SELECT o FROM Order o WHERE o.buyer = :buyer ORDER BY o.createdAt DESC")
    List<Order> findByBuyer(User buyer);
    
    long countByBuyer(User buyer);
}
