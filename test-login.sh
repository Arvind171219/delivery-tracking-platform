#!/bin/bash

echo "Testing login with admin credentials..."

curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "usernameOrEmail": "admin",
    "password": "admin123"
  }' \
  -s | python -m json.tool

echo -e "\n\nDone!"
