// Authentication utilities

// Check if user is logged in
function isLoggedIn() {
    return localStorage.getItem('accessToken') !== null;
}

// Get current user info
function getCurrentUser() {
    return {
        username: localStorage.getItem('username'),
        role: localStorage.getItem('userRole'),
        token: localStorage.getItem('accessToken')
    };
}

// Logout function
function logout() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('userRole');
    localStorage.removeItem('username');
    window.location.href = '/login.html';
}

// Redirect to login if not authenticated
function requireAuth() {
    if (!isLoggedIn()) {
        window.location.href = '/login.html';
        return false;
    }
    return true;
}

// Check if user has specific role
function hasRole(role) {
    const userRole = localStorage.getItem('userRole');
    return userRole === role;
}

// Update navigation based on auth state
function updateNavigation() {
    const loginBtn = document.getElementById('loginBtn');
    const logoutBtn = document.getElementById('logoutBtn');
    const dashboardLink = document.getElementById('dashboardLink');

    if (isLoggedIn()) {
        if (loginBtn) loginBtn.style.display = 'none';
        if (logoutBtn) {
            logoutBtn.style.display = 'block';
            logoutBtn.onclick = logout;
        }
        if (dashboardLink) {
            dashboardLink.style.display = 'block';
            const user = getCurrentUser();
            if (user.role === 'DRIVER') {
                dashboardLink.href = '/driver-dashboard.html';
            } else {
                dashboardLink.href = '/dashboard.html';
            }
        }
    } else {
        if (loginBtn) {
            loginBtn.style.display = 'block';
            loginBtn.href = '/login.html';
        }
        if (logoutBtn) logoutBtn.style.display = 'none';
        if (dashboardLink) dashboardLink.style.display = 'none';
    }
}

// Initialize auth state on page load
document.addEventListener('DOMContentLoaded', () => {
    updateNavigation();
});

// Handle token expiration
window.addEventListener('storage', (e) => {
    if (e.key === 'accessToken' && !e.newValue) {
        // Token was removed, redirect to login
        window.location.href = '/login.html';
    }
});
