package com.campusmart.campus_mart.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campusmart.campus_mart.dto.OrderResponse;
import com.campusmart.campus_mart.exception.ResourceNotFoundException;
import com.campusmart.campus_mart.model.CartItem;
import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.Order;
import com.campusmart.campus_mart.model.OrderItem;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.CartItemRepository;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.OrderItemRepository;
import com.campusmart.campus_mart.repository.OrderRepository;
import com.campusmart.campus_mart.repository.UserRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ListingRepository listingRepository;

    public OrderService(OrderRepository orderRepository,
                       OrderItemRepository orderItemRepository,
                       CartItemRepository cartItemRepository,
                       UserRepository userRepository,
                       ListingRepository listingRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
    }

    public List<OrderResponse> getBuyerOrders(Long userId) {
        User buyer = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return orderRepository.findByBuyerOrderByCreatedAtDesc(buyer).stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> getSellerOrders(Long userId) {
        User seller = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return orderItemRepository.findBySeller(seller).stream()
                .map(item -> mapToOrderItemResponse(item))
                .collect(Collectors.toList());
    }

    // @Transactional ensures all DB operations succeed together (ACID property) or none are applied
    @Transactional
    public OrderResponse placeOrder(Long buyerId, Map<String, Object> orderData) {
        // Find buyer by ID - orElseThrow returns result or throws exception (Exception Handling)
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Get all cart items for this buyer (Collections Framework: ArrayList returned)
        List<CartItem> cartItems = cartItemRepository.findByUser(buyer);
        
        // Validate cart has items before proceeding (Input Validation)
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        // Create new Order object (OOP: Object instantiation)
        Order order = new Order();
        // Associate this order with the buyer (OOP: Object relationship)
        order.setBuyer(buyer);
        // Extract and set payment method from Map (Map<String, Object> key-value access)
        order.setPaymentMethod((String) orderData.get("paymentMethod"));
        // Extract and set meeting location from Map
        order.setMeetingLocation((String) orderData.get("meetingLocation"));
        
        // Get meeting time string from Map
        String meetingTimeStr = (String) orderData.get("meetingTime");
        // Check if meeting time was provided (Null check to avoid NullPointerException)
        if (meetingTimeStr != null && !meetingTimeStr.isEmpty()) {
            // Convert String to LocalDateTime object (Type conversion)
            order.setMeetingTime(LocalDateTime.parse(meetingTimeStr));
        }
        
        // Initialize total amount to 0 (Primitive data type)
        double totalAmount = 0;
        // Create empty ArrayList to store order items (Collections Framework: ArrayList)
        List<OrderItem> orderItems = new ArrayList<>();
        
        // Loop through each cart item (Enhanced for-loop / for-each)
        for (CartItem cartItem : cartItems) {
            // Get the listing/product from cart item (OOP: Object navigation)
            Listing listing = cartItem.getListing();
            // Get the seller who posted this listing
            User seller = listing.getUser();
            
            // Create new OrderItem object (OOP: Object creation)
            OrderItem item = new OrderItem();
            // Link order item to parent order (One-to-Many relationship)
            item.setOrder(order);
            // Link to specific product/listing
            item.setListing(listing);
            // Record who will receive payment
            item.setSeller(seller);
            // Record who is buying
            item.setBuyer(buyer);
            // Copy current price (price may change later)
            item.setPrice(listing.getPrice());
            // Copy quantity from cart
            item.setQuantity(cartItem.getQuantity());
            // Set initial status
            item.setStatus("pending");
            
            // Add item to ArrayList (ArrayList.add())
            orderItems.add(item);
            // Accumulate total: price × quantity (Arithmetic operation)
            totalAmount += listing.getPrice() * cartItem.getQuantity();
            
            // Mark listing as sold so other buyers cannot purchase
            listing.setStatus("sold");
            // Save updated listing to database (JPA Repository save method)
            listingRepository.save(listing);
        }
        
        // Associate all order items with the order (OOP: One-to-Many relationship)
        order.setItems(orderItems);
        // Set calculated total amount
        order.setTotalAmount(totalAmount);
        
        // Save complete order with all items to database (JPA save returns entity with ID)
        Order savedOrder = orderRepository.save(order);
        
        // Delete all cart items for this buyer after successful order (Cleanup)
        cartItemRepository.deleteByUser(buyer);
        
        // Convert Order entity to OrderResponse DTO and return
        return mapToOrderResponse(savedOrder);
    }

    // Maps Order entity to OrderResponse DTO (Data Transfer Object pattern)
    private OrderResponse mapToOrderResponse(Order order) {
        // Use Streams API to transform list (Streams: map + collect)
        List<OrderResponse.OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderResponse.OrderItemResponse(
                        item.getId(),
                        item.getListing().getId(),
                        item.getListing().getTitle(),
                        item.getPrice(),
                        item.getQuantity(),
                        item.getSeller().getName(),
                        item.getStatus()
                ))
                .collect(Collectors.toList());
        
        // Return new OrderResponse with all order details
        return new OrderResponse(
                order.getId(),
                order.getBuyer().getId(),
                order.getBuyer().getName(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getPaymentMethod(),
                order.getMeetingLocation(),
                order.getMeetingTime(),
                order.getCreatedAt(),
                items
        );
    }

    // Maps OrderItem entity to OrderResponse DTO (for seller view)
    private OrderResponse mapToOrderItemResponse(OrderItem item) {
        // Create ArrayList to hold single item
        List<OrderResponse.OrderItemResponse> items = new java.util.ArrayList<>();
        // Ternary operator: if buyer exists use name, else "Unknown" (Null safety)
        items.add(new OrderResponse.OrderItemResponse(
                item.getId(),
                item.getListing().getId(),
                item.getListing().getTitle(),
                item.getPrice(),
                item.getQuantity(),
                item.getBuyer() != null ? item.getBuyer().getName() : "Unknown",
                item.getStatus()
        ));
        
        return new OrderResponse(
                item.getOrder().getId(),
                item.getOrder().getBuyer().getId(),
                item.getOrder().getBuyer().getName(),
                item.getPrice() * item.getQuantity(),
                item.getOrder().getStatus(),
                item.getOrder().getPaymentMethod(),
                item.getOrder().getMeetingLocation(),
                item.getOrder().getMeetingTime(),
                item.getOrder().getCreatedAt(),
                items
        );
    }
}
