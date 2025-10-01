#!/bin/bash

echo "=================================="
echo "DELIVERY TRACKING PLATFORM - SETUP CHECK"
echo "=================================="
echo ""

echo "1. Checking Docker Services..."
echo "-----------------------------------"
docker-compose ps
echo ""

echo "2. Checking Database Connection..."
echo "-----------------------------------"
docker exec delivery-postgres psql -U delivery_user -d delivery_tracking -c "SELECT 'Database Connected!' as status;" 2>&1 | grep -i "connected\|error"
echo ""

echo "3. Checking Users in Database..."
echo "-----------------------------------"
docker exec delivery-postgres psql -U delivery_user -d delivery_tracking -c "SELECT username, email, role FROM users;"
echo ""

echo "4. Checking if Application is Running..."
echo "-----------------------------------"
if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo "✓ Application is RUNNING on port 8080"
    curl -s http://localhost:8080/actuator/health | grep -o '"status":"[^"]*"'
else
    echo "✗ Application is NOT running on port 8080"
    echo "  Please start the application in IntelliJ IDEA"
fi
echo ""

echo "5. Testing Login API..."
echo "-----------------------------------"
if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo "Testing login with admin/admin123..."
    curl -X POST http://localhost:8080/api/v1/auth/login \
      -H "Content-Type: application/json" \
      -d '{"usernameOrEmail": "admin", "password": "admin123"}' \
      -s | grep -o '"success":[^,]*' || echo "Login test completed (check response above)"
else
    echo "Skipped - Application is not running"
fi
echo ""

echo "=================================="
echo "NEXT STEPS:"
echo "=================================="
echo "1. If Docker services are NOT running:"
echo "   → Run: docker-compose up -d"
echo ""
echo "2. If Application is NOT running:"
echo "   → Open IntelliJ IDEA"
echo "   → Right-click DeliveryTrackingApplication.java"
echo "   → Select 'Run'"
echo ""
echo "3. Once Application starts, access:"
echo "   → Homepage: http://localhost:8080/"
echo "   → Login: http://localhost:8080/login.html"
echo "=================================="
