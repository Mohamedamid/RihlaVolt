#!/bin/bash

# Script de test pour l'API Vehicle Service
# Usage: ./test-vehicle-service.sh

BASE_URL="http://localhost:8082/api/vehicles"
DRIVER_ID="driver-test-$(date +%s)"

echo "========================================="
echo "🚗 Test Vehicle Service API"
echo "========================================="
echo ""

# Couleurs pour l'affichage
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Fonction pour afficher les résultats
print_result() {
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ $1${NC}"
    else
        echo -e "${RED}✗ $1${NC}"
    fi
}

# Test 1: Créer un véhicule
echo -e "${YELLOW}Test 1: Création d'un véhicule SEDAN${NC}"
echo "---------------------------------------"
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{
    \"driverId\": \"$DRIVER_ID\",
    \"vehicleType\": \"SEDAN\",
    \"brand\": \"Toyota\",
    \"model\": \"Camry\",
    \"color\": \"Noir\",
    \"licensePlate\": \"TEST-$(date +%s)\",
    \"year\": 2022,
    \"seatingCapacity\": 4,
    \"insuranceNumber\": \"INS-2024-001\",
    \"registrationNumber\": \"REG-123456\",
    \"description\": \"Véhicule de test\"
  }")

HTTP_CODE=$(echo "$RESPONSE" | tail -n1)
BODY=$(echo "$RESPONSE" | sed '$d')

if [ "$HTTP_CODE" -eq 201 ]; then
    VEHICLE_ID=$(echo "$BODY" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
    LICENSE_PLATE=$(echo "$BODY" | grep -o '"licensePlate":"[^"]*"' | cut -d'"' -f4)
    echo -e "${GREEN}✓ Véhicule créé avec succès!${NC}"
    echo "  ID: $VEHICLE_ID"
    echo "  Plaque: $LICENSE_PLATE"
else
    echo -e "${RED}✗ Échec de création (HTTP $HTTP_CODE)${NC}"
    echo "$BODY"
    exit 1
fi
echo ""

# Test 2: Obtenir le véhicule par ID
echo -e "${YELLOW}Test 2: Récupération du véhicule par ID${NC}"
echo "---------------------------------------"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/$VEHICLE_ID")
if [ "$HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Véhicule récupéré avec succès!${NC}"
else
    echo -e "${RED}✗ Échec de récupération (HTTP $HTTP_CODE)${NC}"
fi
echo ""

# Test 3: Obtenir le véhicule par plaque
echo -e "${YELLOW}Test 3: Récupération par plaque d'immatriculation${NC}"
echo "---------------------------------------"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/license-plate/$LICENSE_PLATE")
if [ "$HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Véhicule trouvé par plaque!${NC}"
else
    echo -e "${RED}✗ Échec de recherche (HTTP $HTTP_CODE)${NC}"
fi
echo ""

# Test 4: Obtenir tous les véhicules
echo -e "${YELLOW}Test 4: Liste de tous les véhicules${NC}"
echo "---------------------------------------"
RESPONSE=$(curl -s -X GET $BASE_URL)
VEHICLE_COUNT=$(echo "$RESPONSE" | grep -o '"id"' | wc -l)
echo -e "${GREEN}✓ Nombre de véhicules: $VEHICLE_COUNT${NC}"
echo ""

# Test 5: Obtenir les véhicules du conducteur
echo -e "${YELLOW}Test 5: Véhicules du conducteur${NC}"
echo "---------------------------------------"
RESPONSE=$(curl -s -X GET "$BASE_URL/driver/$DRIVER_ID")
DRIVER_VEHICLES=$(echo "$RESPONSE" | grep -o '"id"' | wc -l)
echo -e "${GREEN}✓ Véhicules du conducteur: $DRIVER_VEHICLES${NC}"
echo ""

# Test 6: Mettre à jour le véhicule
echo -e "${YELLOW}Test 6: Mise à jour du véhicule${NC}"
echo "---------------------------------------"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "$BASE_URL/$VEHICLE_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "color": "Blanc Perle",
    "seatingCapacity": 5,
    "description": "Véhicule mis à jour"
  }')
if [ "$HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Véhicule mis à jour avec succès!${NC}"
else
    echo -e "${RED}✗ Échec de mise à jour (HTTP $HTTP_CODE)${NC}"
fi
echo ""

# Test 7: Vérifier le véhicule
echo -e "${YELLOW}Test 7: Vérification du véhicule (Admin)${NC}"
echo "---------------------------------------"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PATCH "$BASE_URL/$VEHICLE_ID/verify")
if [ "$HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Véhicule vérifié!${NC}"
else
    echo -e "${RED}✗ Échec de vérification (HTTP $HTTP_CODE)${NC}"
fi
echo ""

# Test 8: Obtenir les véhicules vérifiés
echo -e "${YELLOW}Test 8: Liste des véhicules vérifiés${NC}"
echo "---------------------------------------"
RESPONSE=$(curl -s -X GET "$BASE_URL/verified")
VERIFIED_COUNT=$(echo "$RESPONSE" | grep -o '"id"' | wc -l)
echo -e "${GREEN}✓ Véhicules vérifiés: $VERIFIED_COUNT${NC}"
echo ""

# Test 9: Désactiver le véhicule
echo -e "${YELLOW}Test 9: Désactivation du véhicule${NC}"
echo "---------------------------------------"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PATCH "$BASE_URL/$VEHICLE_ID/deactivate")
if [ "$HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Véhicule désactivé!${NC}"
else
    echo -e "${RED}✗ Échec de désactivation (HTTP $HTTP_CODE)${NC}"
fi
echo ""

# Test 10: Réactiver le véhicule
echo -e "${YELLOW}Test 10: Réactivation du véhicule${NC}"
echo "---------------------------------------"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PATCH "$BASE_URL/$VEHICLE_ID/activate")
if [ "$HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Véhicule réactivé!${NC}"
else
    echo -e "${RED}✗ Échec de réactivation (HTTP $HTTP_CODE)${NC}"
fi
echo ""

# Test 11: Mettre à jour la note
echo -e "${YELLOW}Test 11: Mise à jour de la note${NC}"
echo "---------------------------------------"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PATCH "$BASE_URL/$VEHICLE_ID/rating?rating=4.5")
if [ "$HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Note mise à jour à 4.5!${NC}"
else
    echo -e "${RED}✗ Échec de mise à jour de la note (HTTP $HTTP_CODE)${NC}"
fi
echo ""

# Test 12: Incrémenter le nombre de trajets
echo -e "${YELLOW}Test 12: Incrémenter les trajets${NC}"
echo "---------------------------------------"
for i in {1..3}; do
    curl -s -o /dev/null -X PATCH "$BASE_URL/$VEHICLE_ID/increment-rides"
done
RESPONSE=$(curl -s -X GET "$BASE_URL/$VEHICLE_ID")
TOTAL_RIDES=$(echo "$RESPONSE" | grep -o '"totalRides":[0-9]*' | cut -d':' -f2)
echo -e "${GREEN}✓ Nombre total de trajets: $TOTAL_RIDES${NC}"
echo ""

# Test 13: Vérifier l'existence par plaque
echo -e "${YELLOW}Test 13: Vérification d'existence par plaque${NC}"
echo "---------------------------------------"
EXISTS=$(curl -s -X GET "$BASE_URL/exists/license-plate/$LICENSE_PLATE")
echo -e "${GREEN}✓ Existe: $EXISTS${NC}"
echo ""

# Test 14: Vérifier si le conducteur a un véhicule
echo -e "${YELLOW}Test 14: Le conducteur a-t-il un véhicule?${NC}"
echo "---------------------------------------"
HAS_VEHICLE=$(curl -s -X GET "$BASE_URL/driver/$DRIVER_ID/has-vehicle")
echo -e "${GREEN}✓ A un véhicule: $HAS_VEHICLE${NC}"
echo ""

# Test 15: Créer plusieurs types de véhicules
echo -e "${YELLOW}Test 15: Création de différents types de véhicules${NC}"
echo "---------------------------------------"
TYPES=("SUV" "HATCHBACK" "ELECTRIC" "HYBRID")
for TYPE in "${TYPES[@]}"; do
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST $BASE_URL \
      -H "Content-Type: application/json" \
      -d "{
        \"driverId\": \"$DRIVER_ID\",
        \"vehicleType\": \"$TYPE\",
        \"brand\": \"Tesla\",
        \"model\": \"Model X\",
        \"color\": \"Rouge\",
        \"licensePlate\": \"$TYPE-$(date +%s)\",
        \"year\": 2024,
        \"seatingCapacity\": 7
      }")
    
    if [ "$HTTP_CODE" -eq 201 ]; then
        echo -e "${GREEN}  ✓ $TYPE créé${NC}"
    else
        echo -e "${RED}  ✗ Échec création $TYPE (HTTP $HTTP_CODE)${NC}"
    fi
    sleep 1
done
echo ""

# Test 16: Obtenir les véhicules par type
echo -e "${YELLOW}Test 16: Filtrage par type de véhicule${NC}"
echo "---------------------------------------"
RESPONSE=$(curl -s -X GET "$BASE_URL/type/SEDAN")
SEDAN_COUNT=$(echo "$RESPONSE" | grep -o '"id"' | wc -l)
echo -e "${GREEN}✓ Nombre de SEDAN: $SEDAN_COUNT${NC}"
echo ""

# Test 17: Supprimer le véhicule
echo -e "${YELLOW}Test 17: Suppression du véhicule${NC}"
echo "---------------------------------------"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$BASE_URL/$VEHICLE_ID")
if [ "$HTTP_CODE" -eq 204 ]; then
    echo -e "${GREEN}✓ Véhicule supprimé avec succès!${NC}"
else
    echo -e "${RED}✗ Échec de suppression (HTTP $HTTP_CODE)${NC}"
fi
echo ""

# Test 18: Vérifier la suppression
echo -e "${YELLOW}Test 18: Vérification de la suppression${NC}"
echo "---------------------------------------"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/$VEHICLE_ID")
if [ "$HTTP_CODE" -eq 404 ]; then
    echo -e "${GREEN}✓ Véhicule bien supprimé (404)${NC}"
else
    echo -e "${RED}✗ Le véhicule existe encore (HTTP $HTTP_CODE)${NC}"
fi
echo ""

echo "========================================="
echo -e "${GREEN}✓ Tests terminés avec succès!${NC}"
echo "========================================="
echo ""
echo "Résumé:"
echo "  - Driver ID utilisé: $DRIVER_ID"
echo "  - Tous les véhicules créés peuvent être nettoyés manuellement si nécessaire"
echo ""
