// API Client for Delivery Tracking Platform

const API_BASE_URL = '/api/v1';

class APIClient {
    constructor() {
        this.baseUrl = API_BASE_URL;
    }

    // Get auth token from localStorage
    getToken() {
        return localStorage.getItem('accessToken');
    }

    // Get default headers
    getHeaders(includeAuth = true) {
        const headers = {
            'Content-Type': 'application/json'
        };

        if (includeAuth) {
            const token = this.getToken();
            if (token) {
                headers['Authorization'] = `Bearer ${token}`;
            }
        }

        return headers;
    }

    // Generic fetch wrapper
    async request(endpoint, options = {}) {
        const url = `${this.baseUrl}${endpoint}`;
        const defaultOptions = {
            headers: this.getHeaders(options.auth !== false)
        };

        const config = { ...defaultOptions, ...options };
        delete config.auth; // Remove custom auth flag

        try {
            const response = await fetch(url, config);
            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || 'Request failed');
            }

            return data;
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    }

    // Authentication APIs
    async login(credentials) {
        return this.request('/auth/login', {
            method: 'POST',
            body: JSON.stringify(credentials),
            auth: false
        });
    }

    async register(userData) {
        return this.request('/auth/register', {
            method: 'POST',
            body: JSON.stringify(userData),
            auth: false
        });
    }

    // Delivery APIs
    async createDelivery(deliveryData) {
        return this.request('/deliveries', {
            method: 'POST',
            body: JSON.stringify(deliveryData)
        });
    }

    async getDelivery(id) {
        return this.request(`/deliveries/${id}`);
    }

    async getDeliveries(page = 0, size = 10, status = null) {
        let endpoint = `/deliveries?page=${page}&size=${size}`;
        if (status) {
            endpoint = `/deliveries/status/${status}?page=${page}&size=${size}`;
        }
        return this.request(endpoint);
    }

    async updateDelivery(id, updateData) {
        return this.request(`/deliveries/${id}`, {
            method: 'PUT',
            body: JSON.stringify(updateData)
        });
    }

    async updateDeliveryStatus(id, statusData) {
        return this.request(`/deliveries/${id}/status`, {
            method: 'PATCH',
            body: JSON.stringify(statusData)
        });
    }

    async assignDriver(deliveryId, driverId) {
        return this.request(`/deliveries/${deliveryId}/assign-driver`, {
            method: 'POST',
            body: JSON.stringify({ driverId })
        });
    }

    // Tracking APIs
    async trackDelivery(trackingNumber) {
        return this.request(`/tracking/${trackingNumber}/live`, {
            auth: false
        });
    }

    async getTrackingHistory(trackingNumber) {
        return this.request(`/tracking/${trackingNumber}/history`, {
            auth: false
        });
    }

    // Driver APIs
    async getDriver(id) {
        return this.request(`/drivers/${id}`);
    }

    async getAvailableDrivers() {
        return this.request('/drivers/available');
    }

    async findNearbyDrivers(latitude, longitude, radiusKm = null) {
        let endpoint = `/drivers/nearby?latitude=${latitude}&longitude=${longitude}`;
        if (radiusKm) {
            endpoint += `&radiusKm=${radiusKm}`;
        }
        return this.request(endpoint);
    }

    async updateDriverLocation(driverId, locationData) {
        return this.request(`/drivers/${driverId}/location`, {
            method: 'PUT',
            body: JSON.stringify(locationData)
        });
    }

    async updateDriverStatus(driverId, status) {
        return this.request(`/drivers/${driverId}/status?status=${status}`, {
            method: 'PATCH'
        });
    }
}

// Create global API client instance
const api = new APIClient();

// Helper function to format date/time
function formatDateTime(dateString) {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleString();
}

// Helper function to format distance
function formatDistance(km) {
    if (!km) return 'N/A';
    return `${parseFloat(km).toFixed(2)} km`;
}

// Helper function to get status color
function getStatusColor(status) {
    const statusColors = {
        'PENDING': '#ffc107',
        'ASSIGNED': '#17a2b8',
        'PICKED_UP': '#007bff',
        'IN_TRANSIT': '#28a745',
        'OUT_FOR_DELIVERY': '#28a745',
        'DELIVERED': '#28a745',
        'FAILED': '#dc3545',
        'CANCELLED': '#6c757d'
    };
    return statusColors[status] || '#6c757d';
}
