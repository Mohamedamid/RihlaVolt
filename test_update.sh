#!/bin/sh
echo "=== Testing PUT /api/auth/users/{userId} ==="
wget -qO- \
  --method=PUT \
  --header="Content-Type: application/json" \
  --body-data='{"firstName":"PassengerUpdated","lastName":"OneUpdated"}' \
  "http://gateway:8080/api/auth/users/a1c9ed5e-167d-4ce5-8fe3-f46e4776c5e85"
echo ""
echo "=== Done ==="
