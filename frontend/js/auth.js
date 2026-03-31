// Authentication State Management
const auth = {
  // Check if user is logged in
  isLoggedIn: () => {
    return !!localStorage.getItem("token");
  },

  // Get current user
  getCurrentUser: () => {
    try {
      const user = localStorage.getItem("user");
      if (!user || user === "undefined" || user === "null") return null;
      return JSON.parse(user);
    } catch (e) {
      console.error("Error parsing user:", e);
      return null;
    }
  },

  // Get token
  getToken: () => {
    return localStorage.getItem("token");
  },

  // Check if user has specific role
  hasRole: (role) => {
    const user = auth.getCurrentUser();
    return user && user.role === role;
  },

  // Check if user is admin
  isAdmin: () => {
    return auth.hasRole('ADMIN');
  },

  // Check if user is seller
  isSeller: () => {
    return auth.hasRole('SELLER');
  },

  // Check if user is student
  isStudent: () => {
    return auth.hasRole('STUDENT');
  },

  // Check authentication and redirect if needed
  ensureLoggedIn: () => {
    if (!auth.isLoggedIn()) {
      window.location.href = "login.html";
      return false;
    }
    return true;
  },

  // Check if user is NOT logged in
  ensureNotLoggedIn: () => {
    if (auth.isLoggedIn()) {
      const user = auth.getCurrentUser();
      if (user && user.role === 'ADMIN') {
        window.location.href = "admin-dashboard.html";
      } else if (user && user.role === 'SELLER') {
        window.location.href = "seller-dashboard.html";
      } else {
        window.location.href = "dashboard.html";
      }
      return false;
    }
    return true;
  },

  // Ensure user is admin
  ensureAdmin: () => {
    if (!auth.ensureLoggedIn()) return false;
    if (!auth.isAdmin()) {
      const user = auth.getCurrentUser();
      if (user.role === 'SELLER') {
        window.location.href = "seller-dashboard.html";
      } else {
        window.location.href = "dashboard.html";
      }
      return false;
    }
    return true;
  },

  // Ensure user is seller
  ensureSeller: () => {
    if (!auth.ensureLoggedIn()) return false;
    if (!auth.isSeller() && !auth.isAdmin()) {
      window.location.href = "dashboard.html";
      return false;
    }
    return true;
  },

  // Logout
  logout: () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    window.location.href = "index.html";
  },

  // Update UI based on auth state
  updateAuthUI: () => {
    const isLoggedIn = auth.isLoggedIn();
    const user = auth.getCurrentUser();

    const desktopAuthButtons = document.getElementById("desktop-auth-buttons");
    const desktopUserMenu = document.getElementById("desktop-user-menu");
    const sidebarAuth = document.getElementById("sidebar-auth");
    const sidebarUser = document.getElementById("sidebar-user");
    const desktopUserName = document.getElementById("desktop-user-name");

    if (isLoggedIn && user) {
      if (desktopAuthButtons) desktopAuthButtons.classList.add("hidden");
      if (desktopUserMenu) desktopUserMenu.classList.remove("hidden");
      if (sidebarAuth) sidebarAuth.classList.add("hidden");
      if (sidebarUser) sidebarUser.classList.remove("hidden");
      if (desktopUserName)
        desktopUserName.textContent = user.name?.split(" ")[0] || "User";
    } else {
      if (desktopAuthButtons) desktopAuthButtons.classList.remove("hidden");
      if (desktopUserMenu) desktopUserMenu.classList.add("hidden");
      if (sidebarAuth) sidebarAuth.classList.remove("hidden");
      if (sidebarUser) sidebarUser.classList.add("hidden");
    }
  },
};

// Initialize auth UI on page load
document.addEventListener("DOMContentLoaded", () => {
  auth.updateAuthUI();
});
