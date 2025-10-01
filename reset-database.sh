#!/bin/bash

echo "🔄 Resetting Database..."
echo "=================================="

echo "1. Dropping and recreating database..."
docker exec delivery-postgres psql -U delivery_user -d postgres -c "DROP DATABASE IF EXISTS delivery_tracking;"
docker exec delivery-postgres psql -U delivery_user -d postgres -c "CREATE DATABASE delivery_tracking;"

echo ""
echo "✅ Database reset complete!"
echo ""
echo "Now restart your Spring Boot application in IntelliJ."
echo "It will automatically create all tables and demo users."
