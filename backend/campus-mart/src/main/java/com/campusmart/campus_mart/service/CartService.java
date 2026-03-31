package com.campusmart.campus_mart.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campusmart.campus_mart.dto.CartItemResponse;
import com.campusmart.campus_mart.exception.ResourceNotFoundException;
import com.campusmart.campus_mart.model.CartItem;
import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.CartItemRepository;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.UserRepository;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ListingRepository listingRepository;

    public CartService(CartItemRepository cartItemRepository, 
                      UserRepository userRepository,
                      ListingRepository listingRepository) {
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
    }

    public List<CartItemResponse> getCartItems(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return cartItemRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::mapToCartItemResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CartItemResponse addToCart(Long userId, Long listingId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));
        
        // Check if item already in cart
        var existingItem = cartItemRepository.findByUserAndListing(user, listing);
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + 1);
            return mapToCartItemResponse(cartItemRepository.save(item));
        }
        
        // Add new item
        CartItem cartItem = new CartItem();
        cartItem.setUser(user);
        cartItem.setListing(listing);
        cartItem.setQuantity(1);
        
        return mapToCartItemResponse(cartItemRepository.save(cartItem));
    }

    @Transactional
    public CartItemResponse updateCartItemQuantity(Long userId, Long listingId, int quantity) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));
        
        CartItem cartItem = cartItemRepository.findByUserAndListing(user, listing)
                .orElseThrow(() -> new ResourceNotFoundException("Item not in cart"));
        
        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
            return null;
        }
        
        cartItem.setQuantity(quantity);
        return mapToCartItemResponse(cartItemRepository.save(cartItem));
    }

    @Transactional
    public boolean removeFromCart(Long userId, Long listingId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));
        
        cartItemRepository.deleteByUserAndListing(user, listing);
        return true;
    }

    @Transactional
    public void clearCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        cartItemRepository.deleteByUser(user);
    }

    public long getCartItemCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return cartItemRepository.countByUser(user);
    }

    private CartItemResponse mapToCartItemResponse(CartItem item) {
        Listing listing = item.getListing();
        return new CartItemResponse(
            item.getId(),
            listing.getId(),
            listing.getTitle(),
            listing.getPrice(),
            item.getQuantity(),
            listing.getImagesJson(),
            listing.getUser() != null ? listing.getUser().getName() : "Unknown",
            listing.getStatus()
        );
    }
}
