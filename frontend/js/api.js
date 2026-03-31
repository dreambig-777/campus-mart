// API Configuration
const API_BASE_URL = "http://localhost:8080/api";

// Helper function to get current user ID from localStorage
const getCurrentUserId = () => {
  try {
    const user = localStorage.getItem("user");
    if (!user || user === "undefined" || user === "null") return null;
    return JSON.parse(user).id;
  } catch (e) {
    return null;
  }
};

// Helper function to get auth headers
const getAuthHeaders = () => {
  const token = localStorage.getItem("token");
  return {
    "Content-Type": "application/json",
    ...(token && { Authorization: `Bearer ${token}` }),
  };
};

// API Helper Functions
const api = {
  // ==================== AUTHENTICATION ENDPOINTS ====================
  login: async (email, password) => {
    try {
      const response = await fetch(`${API_BASE_URL}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password }),
      });

      let data;
      try {
        data = await response.json();
      } catch {
        data = { message: "No JSON body", status: response.status };
      }

      if (!response.ok) {
        throw new Error(data.message || `Login failed (${response.status})`);
      }

      localStorage.setItem("token", data.token);
      localStorage.setItem("user", JSON.stringify(data.user));
      return data;
    } catch (error) {
      console.error("Login error:", error);
      throw error;
    }
  },

  register: async (name, email, password, role) => {
    try {
      const response = await fetch(`${API_BASE_URL}/auth/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, email, password, role }),
      });

      let data;
      try {
        data = await response.json();
      } catch {
        data = { message: "No JSON body", status: response.status };
      }

      if (!response.ok) {
        throw new Error(data.message || `Registration failed (${response.status})`);
      }

      localStorage.setItem("token", data.token);
      localStorage.setItem("user", JSON.stringify(data.user));
      return data;
    } catch (error) {
      console.error("Register error:", error);
      throw error;
    }
  },

  logout: () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
  },

  // ==================== LISTING ENDPOINTS ====================
  getListings: async (filters = {}) => {
    try {
      let url = `${API_BASE_URL}/listings`;
      if (Object.keys(filters).length > 0) {
        const params = new URLSearchParams(filters);
        url += `?${params}`;
      }
      const response = await fetch(url);
      if (!response.ok) throw new Error("Failed to fetch listings");
      return await response.json();
    } catch (error) {
      console.error("Error fetching listings:", error);
      throw error;
    }
  },

  getListing: async (id) => {
    try {
      const response = await fetch(`${API_BASE_URL}/listings/${id}`);
      if (!response.ok) throw new Error("Failed to fetch listing");
      return await response.json();
    } catch (error) {
      console.error("Error fetching listing:", error);
      throw error;
    }
  },

  createListing: async (listingData) => {
    try {
      const userId = getCurrentUserId();
      console.log("Creating listing for user:", userId);
      console.log("Listing data:", listingData);
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/listings/${userId}`, {
        method: "POST",
        headers: getAuthHeaders(),
        body: JSON.stringify(listingData),
      });

      console.log("Response status:", response.status);
      if (!response.ok) {
        const errorData = await response.json().catch(() => ({}));
        console.error("Error creating listing:", errorData);
        throw new Error(errorData.message || "Failed to create listing");
      }
      return await response.json();
    } catch (error) {
      console.error("Error creating listing:", error);
      throw error;
    }
  },

  updateListing: async (listingId, listingData) => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/listings/${listingId}/${userId}`, {
        method: "PUT",
        headers: getAuthHeaders(),
        body: JSON.stringify(listingData),
      });

      if (!response.ok) throw new Error("Failed to update listing");
      return await response.json();
    } catch (error) {
      console.error("Error updating listing:", error);
      throw error;
    }
  },

  deleteListing: async (listingId) => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/listings/${listingId}/${userId}`, {
        method: "DELETE",
        headers: getAuthHeaders(),
      });

      if (!response.ok) throw new Error("Failed to delete listing");
      return response.ok;
    } catch (error) {
      console.error("Error deleting listing:", error);
      throw error;
    }
  },

  getListingsByUser: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/listings/user/${userId}`);
      if (!response.ok) throw new Error("Failed to fetch user listings");
      return await response.json();
    } catch (error) {
      console.error("Error fetching user listings:", error);
      throw error;
    }
  },

  getListingsByCategory: async (category) => {
    try {
      const response = await fetch(`${API_BASE_URL}/listings/category/${category}`);
      if (!response.ok) throw new Error("Failed to fetch listings by category");
      return await response.json();
    } catch (error) {
      console.error("Error fetching listings by category:", error);
      throw error;
    }
  },

  searchListings: async (keyword, category, minPrice, maxPrice) => {
    try {
      const params = new URLSearchParams();
      if (keyword) params.append("keyword", keyword);
      if (category) params.append("category", category);
      if (minPrice) params.append("minPrice", minPrice);
      if (maxPrice) params.append("maxPrice", maxPrice);

      const response = await fetch(`${API_BASE_URL}/listings/search?${params}`);
      if (!response.ok) throw new Error("Failed to search listings");
      return await response.json();
    } catch (error) {
      console.error("Error searching listings:", error);
      throw error;
    }
  },

  markAsSold: async (listingId) => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/listings/${listingId}/sold/${userId}`, {
        method: "POST",
        headers: getAuthHeaders(),
      });

      if (!response.ok) throw new Error("Failed to mark listing as sold");
      return response.ok;
    } catch (error) {
      console.error("Error marking listing as sold:", error);
      throw error;
    }
  },

  // ==================== USER ENDPOINTS ====================
  getProfile: async (userId) => {
    try {
      const id = userId || getCurrentUserId();
      if (!id) throw new Error("User ID not found");

      const response = await fetch(`${API_BASE_URL}/users/${id}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch profile");
      return await response.json();
    } catch (error) {
      console.error("Error fetching profile:", error);
      throw error;
    }
  },

  updateProfile: async (profileData) => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/users/${userId}`, {
        method: "PUT",
        headers: getAuthHeaders(),
        body: JSON.stringify(profileData),
      });

      if (!response.ok) throw new Error("Failed to update profile");
      const updated = await response.json();
      localStorage.setItem("user", JSON.stringify(updated));
      return updated;
    } catch (error) {
      console.error("Error updating profile:", error);
      throw error;
    }
  },

  getDashboard: async () => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const [stats, wishlist, buyerTx] = await Promise.all([
        fetch(`${API_BASE_URL}/sellers/${userId}/stats`, { headers: getAuthHeaders() }).then(r => r.json()).catch(() => ({})),
        api.getWishlist().catch(() => []),
        api.getBuyerTransactions(userId).catch(() => [])
      ]);

      return {
        activeListings: stats.activeListings || 0,
        totalEarned: stats.totalEarnings || 0,
        wishlistCount: wishlist.length || 0,
        purchases: buyerTx.length || 0,
        recentPurchases: buyerTx.slice(0, 5)
      };
    } catch (error) {
      console.error("Error fetching dashboard:", error);
      return {};
    }
  },

  getUserById: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/users/${userId}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch user");
      return await response.json();
    } catch (error) {
      console.error("Error fetching user:", error);
      throw error;
    }
  },

  // ==================== MESSAGE ENDPOINTS ====================
  getMessages: async () => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/messages/user/${userId}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch messages");
      return await response.json();
    } catch (error) {
      console.error("Error fetching messages:", error);
      throw error;
    }
  },

  getUnreadMessages: async () => {
    try {
      const userId = getCurrentUserId();
      if (!userId) return [];
      const response = await fetch(`${API_BASE_URL}/messages/user/${userId}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) return [];
      const messages = await response.json();
      return messages.filter(m => !m.isRead);
    } catch (error) {
      console.error("Error fetching unread messages:", error);
      return [];
    }
  },

  sendMessage: async (receiverId, messageText, listingId = null) => {
    try {
      const senderId = getCurrentUserId();
      if (!senderId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/messages/${senderId}`, {
        method: "POST",
        headers: getAuthHeaders(),
        body: JSON.stringify({
          receiverId,
          message: messageText,
          listingId,
        }),
      });

      if (!response.ok) throw new Error("Failed to send message");
      return await response.json();
    } catch (error) {
      console.error("Error sending message:", error);
      throw error;
    }
  },

  getConversation: async (otherUserId) => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/messages/conversation/${userId}/${otherUserId}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch conversation");
      return await response.json();
    } catch (error) {
      console.error("Error fetching conversation:", error);
      throw error;
    }
  },

  markMessageAsRead: async (userId, senderId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/messages/read/${userId}/${senderId}`, {
        method: "POST",
        headers: getAuthHeaders(),
      });
      return response.ok;
    } catch (error) {
      console.error("Error marking message as read:", error);
      return false;
    }
  },

  // ==================== CATEGORY ENDPOINTS ====================
  getCategories: async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/categories`);
      if (!response.ok) throw new Error("Failed to fetch categories");
      return await response.json();
    } catch (error) {
      console.error("Error fetching categories:", error);
      throw error;
    }
  },

  getCategory: async (name) => {
    try {
      const response = await fetch(`${API_BASE_URL}/categories/${name}`);
      if (!response.ok) throw new Error("Failed to fetch category");
      return await response.json();
    } catch (error) {
      console.error("Error fetching category:", error);
      throw error;
    }
  },

  // ==================== SELLER ENDPOINTS ====================
  getSellerStats: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/sellers/${userId}/stats`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch seller stats");
      return await response.json();
    } catch (error) {
      console.error("Error fetching seller stats:", error);
      throw error;
    }
  },

  getSellerListings: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/sellers/${userId}/listings`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch seller listings");
      return await response.json();
    } catch (error) {
      console.error("Error fetching seller listings:", error);
      throw error;
    }
  },

  getSellerTransactions: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/transactions/seller/${userId}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch seller transactions");
      return await response.json();
    } catch (error) {
      console.error("Error fetching seller transactions:", error);
      throw error;
    }
  },

  // ==================== BUYER ENDPOINTS ====================
  getBuyerTransactions: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/transactions/buyer/${userId}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch buyer transactions");
      return await response.json();
    } catch (error) {
      console.error("Error fetching buyer transactions:", error);
      throw error;
    }
  },

  cancelTransaction: async (transactionId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/transactions/${transactionId}/cancel`, {
        method: "POST",
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to cancel transaction");
      return await response.json();
    } catch (error) {
      console.error("Error canceling transaction:", error);
      throw error;
    }
  },

  // ==================== REVIEW ENDPOINTS ====================
  submitReview: async (listing, transactionId, rating, comment) => {
    try {
      const response = await fetch(`${API_BASE_URL}/reviews`, {
        method: "POST",
        headers: getAuthHeaders(),
        body: JSON.stringify({ listing, transactionId, rating, comment }),
      });
      if (!response.ok) throw new Error("Failed to submit review");
      return await response.json();
    } catch (error) {
      console.error("Error submitting review:", error);
      throw error;
    }
  },

  getReviews: async (listing) => {
    try {
      const response = await fetch(`${API_BASE_URL}/reviews/listing/${listing}`);
      if (!response.ok) throw new Error("Failed to fetch reviews");
      return await response.json();
    } catch (error) {
      console.error("Error fetching reviews:", error);
      throw error;
    }
  },

  // ==================== WISHLIST ENDPOINTS ====================
  getWishlist: async () => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/wishlists/${userId}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch wishlist");
      return await response.json();
    } catch (error) {
      console.error("Error fetching wishlist:", error);
      throw error;
    }
  },

  addToWishlist: async (listingId) => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/wishlists/${userId}`, {
        method: "POST",
        headers: getAuthHeaders(),
        body: JSON.stringify({ listingId }),
      });
      if (!response.ok) throw new Error("Failed to add to wishlist");
      return await response.json();
    } catch (error) {
      console.error("Error adding to wishlist:", error);
      throw error;
    }
  },

  removeFromWishlist: async (wishlistId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/wishlists/${wishlistId}`, {
        method: "DELETE",
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to remove from wishlist");
      return response.ok;
    } catch (error) {
      console.error("Error removing from wishlist:", error);
      throw error;
    }
  },

  // ==================== NOTIFICATION ENDPOINTS ====================
  getNotifications: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/notifications/user/${userId}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch notifications");
      return await response.json();
    } catch (error) {
      console.error("Error fetching notifications:", error);
      throw error;
    }
  },

  markNotificationAsRead: async (notificationId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/notifications/${notificationId}/mark-read`, {
        method: "POST",
        headers: getAuthHeaders(),
      });
      return response.ok;
    } catch (error) {
      console.error("Error marking notification as read:", error);
      return false;
    }
  },

  // ==================== ADMIN ENDPOINTS ====================
  getPlatformStats: async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/admin/stats`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch platform stats");
      return await response.json();
    } catch (error) {
      console.error("Error fetching platform stats:", error);
      throw error;
    }
  },

  getAllUsers: async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/admin/users`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch users");
      return await response.json();
    } catch (error) {
      console.error("Error fetching users:", error);
      throw error;
    }
  },

  toggleUserStatus: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/admin/users/${userId}/toggle`, {
        method: "POST",
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to toggle user status");
      return await response.json();
    } catch (error) {
      console.error("Error toggling user status:", error);
      throw error;
    }
  },

  setUserRole: async (userId, role) => {
    try {
      const response = await fetch(`${API_BASE_URL}/admin/users/${userId}/set-role?role=${role}`, {
        method: "POST",
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to set user role");
      return await response.json();
    } catch (error) {
      console.error("Error setting user role:", error);
      throw error;
    }
  },

  getFlaggedListings: async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/admin/flagged-listings`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch flagged listings");
      return await response.json();
    } catch (error) {
      console.error("Error fetching flagged listings:", error);
      throw error;
    }
  },

  getPendingSellers: async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/admin/sellers/pending`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch pending sellers");
      return await response.json();
    } catch (error) {
      console.error("Error fetching pending sellers:", error);
      throw error;
    }
  },

  approveSeller: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/admin/sellers/${userId}/approve`, {
        method: "POST",
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to approve seller");
      return await response.json();
    } catch (error) {
      console.error("Error approving seller:", error);
      throw error;
    }
  },

  rejectSeller: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/admin/sellers/${userId}/reject`, {
        method: "POST",
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to reject seller");
      return await response.json();
    } catch (error) {
      console.error("Error rejecting seller:", error);
      throw error;
    }
  },

  // ==================== CART ENDPOINTS ====================
  getCart: async () => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/cart/${userId}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch cart");
      return await response.json();
    } catch (error) {
      console.error("Error fetching cart:", error);
      throw error;
    }
  },

  addToCart: async (listingId) => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/cart/${userId}`, {
        method: "POST",
        headers: getAuthHeaders(),
        body: JSON.stringify({ listingId }),
      });
      if (!response.ok) throw new Error("Failed to add to cart");
      return await response.json();
    } catch (error) {
      console.error("Error adding to cart:", error);
      throw error;
    }
  },

  updateCartItem: async (listingId, quantity) => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/cart/${userId}`, {
        method: "PUT",
        headers: getAuthHeaders(),
        body: JSON.stringify({ listingId, quantity }),
      });
      if (!response.ok) throw new Error("Failed to update cart");
      return await response.json();
    } catch (error) {
      console.error("Error updating cart:", error);
      throw error;
    }
  },

  removeFromCart: async (listingId) => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/cart/${userId}/${listingId}`, {
        method: "DELETE",
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to remove from cart");
      return await response.json();
    } catch (error) {
      console.error("Error removing from cart:", error);
      throw error;
    }
  },

  clearCart: async () => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/cart/${userId}`, {
        method: "DELETE",
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to clear cart");
      return await response.json();
    } catch (error) {
      console.error("Error clearing cart:", error);
      throw error;
    }
  },

  getCartCount: async () => {
    try {
      const userId = getCurrentUserId();
      if (!userId) return 0;

      const response = await fetch(`${API_BASE_URL}/cart/${userId}/count`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) return { count: 0 };
      return await response.json();
    } catch (error) {
      console.error("Error fetching cart count:", error);
      return { count: 0 };
    }
  },

  // ==================== ORDER ENDPOINTS ====================
  placeOrder: async (cartItems, paymentMethod, meetingLocation, meetingTime) => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/orders/${userId}`, {
        method: "POST",
        headers: getAuthHeaders(),
        body: JSON.stringify({
          items: cartItems,
          paymentMethod,
          meetingLocation,
          meetingTime
        }),
      });
      if (!response.ok) throw new Error("Failed to place order");
      return await response.json();
    } catch (error) {
      console.error("Error placing order:", error);
      throw error;
    }
  },

  getOrders: async () => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/orders/${userId}`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch orders");
      return await response.json();
    } catch (error) {
      console.error("Error fetching orders:", error);
      throw error;
    }
  },

  getSellerOrders: async () => {
    try {
      const userId = getCurrentUserId();
      if (!userId) throw new Error("User not authenticated");

      const response = await fetch(`${API_BASE_URL}/orders/${userId}/seller`, {
        headers: getAuthHeaders(),
      });
      if (!response.ok) throw new Error("Failed to fetch seller orders");
      return await response.json();
    } catch (error) {
      console.error("Error fetching seller orders:", error);
      throw error;
    }
  },
};
