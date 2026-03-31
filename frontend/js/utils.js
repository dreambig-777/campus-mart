// Utility Functions
const utils = {
  // Format currency
  formatCurrency: (amount) => {
    return new Intl.NumberFormat("en-US", {
      style: "currency",
      currency: "USD",
    }).format(amount);
  },

  // Format date
  formatDate: (dateString) => {
    const date = new Date(dateString);
    return new Intl.DateTimeFormat("en-US", {
      year: "numeric",
      month: "short",
      day: "numeric",
    }).format(date);
  },

  // Validate email
  validateEmail: (email) => {
    const regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return regex.test(email);
  },

  // Validate password strength
  validatePassword: (password) => {
    return password.length >= 8;
  },

  // Show toast notification
  showToast: (message, type = "info", duration = 3000) => {
    const toast = document.createElement("div");
    toast.className = `fixed bottom-4 right-4 px-6 py-3 rounded-lg text-white text-sm font-medium z-50 animate-pulse`;

    // Set background color based on type
    switch (type) {
      case "success":
        toast.style.backgroundColor = "#10b981";
        break;
      case "error":
        toast.style.backgroundColor = "#ef4444";
        break;
      case "warning":
        toast.style.backgroundColor = "#f59e0b";
        break;
      default:
        toast.style.backgroundColor = "#3b82f6";
    }

    toast.textContent = message;
    document.body.appendChild(toast);

    setTimeout(() => {
      toast.remove();
    }, duration);
  },

  // Show loading spinner
  showLoader: (message = "Loading...") => {
    const loader = document.createElement("div");
    loader.id = "app-loader";
    loader.className =
      "fixed inset-0 bg-black/50 flex items-center justify-center z-50";
    loader.innerHTML = `
            <div class="bg-white rounded-lg p-8 text-center">
                <div class="w-12 h-12 border-4 border-purple-200 border-t-purple-600 rounded-full animate-spin mx-auto mb-4"></div>
                <p class="text-gray-600 font-medium">${message}</p>
            </div>
        `;
    document.body.appendChild(loader);
  },

  // Hide loading spinner
  hideLoader: () => {
    const loader = document.getElementById("app-loader");
    if (loader) loader.remove();
  },

  // Debounce function
  debounce: (func, delay) => {
    let timeoutId;
    return function (...args) {
      clearTimeout(timeoutId);
      timeoutId = setTimeout(() => func(...args), delay);
    };
  },

  // Truncate text
  truncate: (text, maxLength = 50) => {
    return text.length > maxLength
      ? text.substring(0, maxLength) + "..."
      : text;
  },

  // Generate UUID (for client-side IDs)
  generateId: () => {
    return "xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx".replace(
      /[xy]/g,
      function (c) {
        const r = (Math.random() * 16) | 0;
        const v = c === "x" ? r : (r & 0x3) | 0x8;
        return v.toString(16);
      },
    );
  },
};
