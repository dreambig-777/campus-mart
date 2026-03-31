package com.campusmart.campus_mart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.campusmart.campus_mart.model.OrderItem;
import com.campusmart.campus_mart.model.User;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    List<OrderItem> findBySeller(User seller);
}
