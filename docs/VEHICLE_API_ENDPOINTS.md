# Vehicle API Endpoints - Guide de Test

## Base URL
```
http://localhost:8082/api/vehicles
```

## 1. Créer un véhicule
```bash
curl -X POST http://localhost:8082/api/vehicles \
  -H "Content-Type: application/json" \
  -d '{
    "driverId": "driver-uuid-123",
    "vehicleType": "SEDAN",
    "brand": "Toyota",
    "model": "Camry",
    "color": "Noir",
    "licensePlate": "ABC-1234",
    "year": 2022,
    "seatingCapacity": 4,
    "insuranceNumber": "INS-2024-001",
    "insuranceExpiryDate": "2025-12-31T23:59:59",
    "registrationNumber": "REG-123456",
    "imageUrl": "https://example.com/vehicle.jpg",
    "description": "Véhicule confortable et spacieux"
  }'
```

## 2. Obtenir un véhicule par ID
```bash
curl -X GET http://localhost:8082/api/vehicles/{vehicle-id}
```

## 3. Obtenir un véhicule par plaque d'immatriculation
```bash
curl -X GET http://localhost:8082/api/vehicles/license-plate/ABC-1234
```

## 4. Obtenir tous les véhicules
```bash
curl -X GET http://localhost:8082/api/vehicles
```

## 5. Obtenir les véhicules d'un conducteur
```bash
curl -X GET http://localhost:8082/api/vehicles/driver/{driver-id}
```

## 6. Obtenir les véhicules par type
```bash
# Types disponibles: SEDAN, SUV, HATCHBACK, COUPE, CONVERTIBLE, MINIVAN, PICKUP_TRUCK, VAN, MOTORCYCLE, ELECTRIC, HYBRID
curl -X GET http://localhost:8082/api/vehicles/type/SEDAN
```

## 7. Obtenir tous les véhicules actifs
```bash
curl -X GET http://localhost:8082/api/vehicles/active
```

## 8. Obtenir tous les véhicules vérifiés
```bash
curl -X GET http://localhost:8082/api/vehicles/verified
```

## 9. Mettre à jour un véhicule
```bash
curl -X PUT http://localhost:8082/api/vehicles/{vehicle-id} \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleType": "SUV",
    "brand": "Toyota",
    "model": "RAV4",
    "color": "Blanc",
    "year": 2023,
    "seatingCapacity": 5,
    "description": "Véhicule spacieux pour familles"
  }'
```

## 10. Supprimer un véhicule
```bash
curl -X DELETE http://localhost:8082/api/vehicles/{vehicle-id}
```

## 11. Activer un véhicule
```bash
curl -X PATCH http://localhost:8082/api/vehicles/{vehicle-id}/activate
```

## 12. Désactiver un véhicule
```bash
curl -X PATCH http://localhost:8082/api/vehicles/{vehicle-id}/deactivate
```

## 13. Vérifier un véhicule (Admin)
```bash
curl -X PATCH http://localhost:8082/api/vehicles/{vehicle-id}/verify
```

## 14. Retirer la vérification d'un véhicule (Admin)
```bash
curl -X PATCH http://localhost:8082/api/vehicles/{vehicle-id}/unverify
```

## 15. Mettre à jour la note d'un véhicule
```bash
curl -X PATCH "http://localhost:8082/api/vehicles/{vehicle-id}/rating?rating=4.5"
```

## 16. Incrémenter le nombre de trajets
```bash
curl -X PATCH http://localhost:8082/api/vehicles/{vehicle-id}/increment-rides
```

## 17. Vérifier si une plaque d'immatriculation existe
```bash
curl -X GET http://localhost:8082/api/vehicles/exists/license-plate/ABC-1234
```

## 18. Vérifier si un conducteur a un véhicule
```bash
curl -X GET http://localhost:8082/api/vehicles/driver/{driver-id}/has-vehicle
```

---

## Scénarios de Test Complets

### Scénario 1: Créer et gérer un véhicule
```bash
# 1. Créer un véhicule
VEHICLE_ID=$(curl -X POST http://localhost:8082/api/vehicles \
  -H "Content-Type: application/json" \
  -d '{
    "driverId": "driver-123",
    "vehicleType": "SEDAN",
    "brand": "Mercedes",
    "model": "C-Class",
    "color": "Gris",
    "licensePlate": "XYZ-5678",
    "year": 2023,
    "seatingCapacity": 4
  }' | jq -r '.id')

echo "Véhicule créé avec ID: $VEHICLE_ID"

# 2. Obtenir le véhicule
curl -X GET http://localhost:8082/api/vehicles/$VEHICLE_ID

# 3. Mettre à jour le véhicule
curl -X PUT http://localhost:8082/api/vehicles/$VEHICLE_ID \
  -H "Content-Type: application/json" \
  -d '{
    "color": "Noir métallique",
    "seatingCapacity": 5
  }'

# 4. Vérifier le véhicule
curl -X PATCH http://localhost:8082/api/vehicles/$VEHICLE_ID/verify

# 5. Obtenir le véhicule mis à jour
curl -X GET http://localhost:8082/api/vehicles/$VEHICLE_ID
```

### Scénario 2: Tester avec différents types de véhicules
```bash
# Créer plusieurs véhicules de types différents
for type in SEDAN SUV HATCHBACK ELECTRIC; do
  curl -X POST http://localhost:8082/api/vehicles \
    -H "Content-Type: application/json" \
    -d "{
      \"driverId\": \"driver-456\",
      \"vehicleType\": \"$type\",
      \"brand\": \"Tesla\",
      \"model\": \"Model 3\",
      \"color\": \"Rouge\",
      \"licensePlate\": \"$type-001\",
      \"year\": 2024,
      \"seatingCapacity\": 5
    }"
  echo ""
done

# Lister tous les véhicules SEDAN
curl -X GET http://localhost:8082/api/vehicles/type/SEDAN
```

### Scénario 3: Gestion d'un conducteur avec plusieurs véhicules
```bash
DRIVER_ID="driver-789"

# Créer 3 véhicules pour le même conducteur
curl -X POST http://localhost:8082/api/vehicles \
  -H "Content-Type: application/json" \
  -d "{
    \"driverId\": \"$DRIVER_ID\",
    \"vehicleType\": \"SEDAN\",
    \"brand\": \"BMW\",
    \"model\": \"320i\",
    \"color\": \"Bleu\",
    \"licensePlate\": \"BMW-001\",
    \"year\": 2022,
    \"seatingCapacity\": 4
  }"

curl -X POST http://localhost:8082/api/vehicles \
  -H "Content-Type: application/json" \
  -d "{
    \"driverId\": \"$DRIVER_ID\",
    \"vehicleType\": \"SUV\",
    \"brand\": \"BMW\",
    \"model\": \"X5\",
    \"color\": \"Noir\",
    \"licensePlate\": \"BMW-002\",
    \"year\": 2023,
    \"seatingCapacity\": 7
  }"

# Obtenir tous les véhicules du conducteur
curl -X GET http://localhost:8082/api/vehicles/driver/$DRIVER_ID

# Vérifier si le conducteur a des véhicules
curl -X GET http://localhost:8082/api/vehicles/driver/$DRIVER_ID/has-vehicle
```

---

## Tests avec Postman

### Collection JSON pour importer dans Postman
Créez un fichier `Vehicle-API-Tests.postman_collection.json` :

```json
{
  "info": {
    "name": "Vehicle Service API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "variable": [
    {
      "key": "baseUrl",
      "value": "http://localhost:8082/api/vehicles"
    },
    {
      "key": "vehicleId",
      "value": ""
    }
  ],
  "item": [
    {
      "name": "Create Vehicle",
      "event": [
        {
          "listen": "test",
          "script": {
            "exec": [
              "pm.test(\"Status code is 201\", function () {",
              "    pm.response.to.have.status(201);",
              "});",
              "pm.collectionVariables.set(\"vehicleId\", pm.response.json().id);"
            ]
          }
        }
      ],
      "request": {
        "method": "POST",
        "header": [],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"driverId\": \"driver-123\",\n  \"vehicleType\": \"SEDAN\",\n  \"brand\": \"Toyota\",\n  \"model\": \"Camry\",\n  \"color\": \"Noir\",\n  \"licensePlate\": \"ABC-1234\",\n  \"year\": 2022,\n  \"seatingCapacity\": 4\n}",
          "options": {
            "raw": {
              "language": "json"
            }
          }
        },
        "url": "{{baseUrl}}"
      }
    },
    {
      "name": "Get Vehicle by ID",
      "request": {
        "method": "GET",
        "url": "{{baseUrl}}/{{vehicleId}}"
      }
    },
    {
      "name": "Get All Vehicles",
      "request": {
        "method": "GET",
        "url": "{{baseUrl}}"
      }
    },
    {
      "name": "Update Vehicle",
      "request": {
        "method": "PUT",
        "header": [],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"color\": \"Blanc\",\n  \"seatingCapacity\": 5\n}",
          "options": {
            "raw": {
              "language": "json"
            }
          }
        },
        "url": "{{baseUrl}}/{{vehicleId}}"
      }
    },
    {
      "name": "Verify Vehicle",
      "request": {
        "method": "PATCH",
        "url": "{{baseUrl}}/{{vehicleId}}/verify"
      }
    },
    {
      "name": "Activate Vehicle",
      "request": {
        "method": "PATCH",
        "url": "{{baseUrl}}/{{vehicleId}}/activate"
      }
    },
    {
      "name": "Delete Vehicle",
      "request": {
        "method": "DELETE",
        "url": "{{baseUrl}}/{{vehicleId}}"
      }
    }
  ]
}
```

---

## Réponses Attendues

### Succès - Création d'un véhicule (201)
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "driverId": "driver-123",
  "vehicleType": "SEDAN",
  "brand": "Toyota",
  "model": "Camry",
  "color": "Noir",
  "licensePlate": "ABC-1234",
  "year": 2022,
  "seatingCapacity": 4,
  "insuranceNumber": "INS-2024-001",
  "insuranceExpiryDate": "2025-12-31T23:59:59",
  "registrationNumber": "REG-123456",
  "verified": false,
  "active": true,
  "imageUrl": "https://example.com/vehicle.jpg",
  "description": "Véhicule confortable et spacieux",
  "rating": 0.0,
  "totalRides": 0,
  "createdAt": "2026-03-07T10:30:00",
  "updatedAt": "2026-03-07T10:30:00"
}
```

### Erreur - Véhicule non trouvé (404)
```json
{
  "timestamp": "2026-03-07T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Vehicle not found with ID: xxx",
  "path": "/api/vehicles/xxx"
}
```

### Erreur - Plaque d'immatriculation déjà existante (409)
```json
{
  "timestamp": "2026-03-07T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Vehicle with license plate ABC-1234 already exists",
  "path": "/api/vehicles"
}
```

---

## Notes Importantes

1. **Port du service**: Assurez-vous que le user-service tourne sur le port 8082
2. **Types de véhicules valides**: SEDAN, SUV, HATCHBACK, COUPE, CONVERTIBLE, MINIVAN, PICKUP_TRUCK, VAN, MOTORCYCLE, ELECTRIC, HYBRID
3. **Validation**: 
   - Les champs obligatoires doivent être remplis
   - L'année doit être entre 1900 et 2100
   - La capacité doit être entre 1 et 50
   - La plaque d'immatriculation doit être unique
4. **Sécurité**: Dans un environnement de production, ajoutez l'authentification JWT dans les headers
