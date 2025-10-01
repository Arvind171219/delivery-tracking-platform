-- V1__init_schema.sql
-- Initial database schema for Delivery Tracking Platform

-- Create ENUM types
CREATE TYPE user_role AS ENUM ('ADMIN', 'DRIVER', 'CUSTOMER');
CREATE TYPE delivery_status AS ENUM ('PENDING', 'ASSIGNED', 'PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY', 'DELIVERED', 'FAILED', 'CANCELLED');
CREATE TYPE delivery_priority AS ENUM ('LOW', 'NORMAL', 'HIGH', 'URGENT');
CREATE TYPE driver_status AS ENUM ('AVAILABLE', 'BUSY', 'OFFLINE', 'ON_BREAK');

-- Users table (for authentication and authorization)
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role user_role NOT NULL DEFAULT 'CUSTOMER',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Drivers table (extended profile for drivers)
CREATE TABLE drivers (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT UNIQUE NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    license_number VARCHAR(50) UNIQUE NOT NULL,
    vehicle_type VARCHAR(50) NOT NULL,
    vehicle_number VARCHAR(20) UNIQUE NOT NULL,
    status driver_status NOT NULL DEFAULT 'OFFLINE',
    current_latitude DECIMAL(10, 8),
    current_longitude DECIMAL(11, 8),
    last_location_update TIMESTAMP,
    rating DECIMAL(3, 2) DEFAULT 0.00,
    total_deliveries INT DEFAULT 0,
    successful_deliveries INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Deliveries table (core delivery information)
CREATE TABLE deliveries (
    id BIGSERIAL PRIMARY KEY,
    tracking_number VARCHAR(50) UNIQUE NOT NULL,
    customer_id BIGINT NOT NULL REFERENCES users(id),
    driver_id BIGINT REFERENCES drivers(id),

    -- Pickup details
    pickup_name VARCHAR(255) NOT NULL,
    pickup_phone VARCHAR(20) NOT NULL,
    pickup_address TEXT NOT NULL,
    pickup_latitude DECIMAL(10, 8) NOT NULL,
    pickup_longitude DECIMAL(11, 8) NOT NULL,

    -- Delivery details
    delivery_name VARCHAR(255) NOT NULL,
    delivery_phone VARCHAR(20) NOT NULL,
    delivery_address TEXT NOT NULL,
    delivery_latitude DECIMAL(10, 8) NOT NULL,
    delivery_longitude DECIMAL(11, 8) NOT NULL,

    -- Package information
    package_description TEXT,
    package_weight DECIMAL(10, 2),
    package_value DECIMAL(12, 2),

    -- Status and timing
    status delivery_status NOT NULL DEFAULT 'PENDING',
    priority delivery_priority NOT NULL DEFAULT 'NORMAL',

    scheduled_pickup_time TIMESTAMP,
    actual_pickup_time TIMESTAMP,
    estimated_delivery_time TIMESTAMP,
    actual_delivery_time TIMESTAMP,

    -- Distance and cost
    distance_km DECIMAL(10, 2),
    delivery_cost DECIMAL(10, 2),

    -- Additional info
    notes TEXT,
    cancellation_reason TEXT,
    failure_reason TEXT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT valid_coordinates CHECK (
        pickup_latitude BETWEEN -90 AND 90 AND
        pickup_longitude BETWEEN -180 AND 180 AND
        delivery_latitude BETWEEN -90 AND 90 AND
        delivery_longitude BETWEEN -180 AND 180
    )
);

-- Tracking history table (event sourcing for delivery tracking)
CREATE TABLE tracking_history (
    id BIGSERIAL PRIMARY KEY,
    delivery_id BIGINT NOT NULL REFERENCES deliveries(id) ON DELETE CASCADE,
    status delivery_status NOT NULL,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    description TEXT,
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT REFERENCES users(id)
);

-- Driver locations history (for analytics and route tracking)
CREATE TABLE driver_locations (
    id BIGSERIAL PRIMARY KEY,
    driver_id BIGINT NOT NULL REFERENCES drivers(id) ON DELETE CASCADE,
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    speed DECIMAL(5, 2),
    heading DECIMAL(5, 2),
    accuracy DECIMAL(7, 2),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT valid_location_coordinates CHECK (
        latitude BETWEEN -90 AND 90 AND
        longitude BETWEEN -180 AND 180
    )
);

-- Performance indices for optimized queries
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_role ON users(role);

CREATE INDEX idx_drivers_user_id ON drivers(user_id);
CREATE INDEX idx_drivers_status ON drivers(status);
CREATE INDEX idx_drivers_location ON drivers(current_latitude, current_longitude);

CREATE INDEX idx_deliveries_tracking_number ON deliveries(tracking_number);
CREATE INDEX idx_deliveries_customer_id ON deliveries(customer_id);
CREATE INDEX idx_deliveries_driver_id ON deliveries(driver_id);
CREATE INDEX idx_deliveries_status ON deliveries(status);
CREATE INDEX idx_deliveries_priority ON deliveries(priority);
CREATE INDEX idx_deliveries_created_at ON deliveries(created_at DESC);
CREATE INDEX idx_deliveries_status_priority ON deliveries(status, priority);
CREATE INDEX idx_deliveries_pickup_location ON deliveries(pickup_latitude, pickup_longitude);
CREATE INDEX idx_deliveries_delivery_location ON deliveries(delivery_latitude, delivery_longitude);

CREATE INDEX idx_tracking_history_delivery_id ON tracking_history(delivery_id);
CREATE INDEX idx_tracking_history_created_at ON tracking_history(created_at DESC);

CREATE INDEX idx_driver_locations_driver_id ON driver_locations(driver_id);
CREATE INDEX idx_driver_locations_timestamp ON driver_locations(timestamp DESC);
CREATE INDEX idx_driver_locations_driver_timestamp ON driver_locations(driver_id, timestamp DESC);

-- Triggers for automatic timestamp updates
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_drivers_updated_at BEFORE UPDATE ON drivers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_deliveries_updated_at BEFORE UPDATE ON deliveries
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Function to automatically update driver statistics
CREATE OR REPLACE FUNCTION update_driver_stats()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.status = 'DELIVERED' AND OLD.status != 'DELIVERED' THEN
        UPDATE drivers
        SET
            total_deliveries = total_deliveries + 1,
            successful_deliveries = successful_deliveries + 1
        WHERE id = NEW.driver_id;
    ELSIF NEW.status = 'FAILED' AND OLD.status != 'FAILED' THEN
        UPDATE drivers
        SET total_deliveries = total_deliveries + 1
        WHERE id = NEW.driver_id;
    END IF;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_driver_statistics AFTER UPDATE ON deliveries
    FOR EACH ROW EXECUTE FUNCTION update_driver_stats();

-- Demo users will be created by DataInitializer.java on application startup
-- This avoids issues with BCrypt password hashes in SQL migrations

-- Comments for documentation
COMMENT ON TABLE users IS 'Stores user authentication and basic profile information';
COMMENT ON TABLE drivers IS 'Extended profile information for delivery drivers';
COMMENT ON TABLE deliveries IS 'Core delivery tracking information with pickup and delivery details';
COMMENT ON TABLE tracking_history IS 'Event sourcing table for delivery status changes and location history';
COMMENT ON TABLE driver_locations IS 'Historical location data for drivers for analytics and route tracking';
