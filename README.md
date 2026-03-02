# B2B E-Commerce Shipping Charge Estimator

A Spring Boot REST API application that calculates shipping charges for delivering products in a B2B e-commerce marketplace serving Kirana stores.

## Tech Stack

| Component       | Technology                        |
|-----------------|-----------------------------------|
| Framework       | Spring Boot 3.2.3                 |
| Language        | Java 17                           |
| Database        | H2 (in-memory)                    |
| ORM             | Spring Data JPA / Hibernate       |
| Caching         | Caffeine                          |
| Build Tool      | Maven                             |
| Testing         | JUnit 5 + Mockito + MockMvc       |

## Project Structure

```
src/main/java/com/jumbotail/shipping/
├── ShippingEstimatorApplication.java    # Entry point
├── config/
│   └── CacheConfig.java                # Caffeine cache configuration
├── model/
│   ├── Customer.java                    # Kirana store entity
│   ├── Seller.java                      # Product seller entity
│   ├── Product.java                     # Product entity with weight/dimensions
│   ├── Warehouse.java                   # Warehouse entity with location
│   └── enums/
│       ├── DeliverySpeed.java           # STANDARD, EXPRESS
│       └── TransportMode.java           # AEROPLANE, TRUCK, MINI_VAN
├── dto/
│   ├── NearestWarehouseResponse.java    # API 1 response
│   ├── ShippingChargeResponse.java      # API 2 response
│   ├── ShippingCalculateRequest.java    # API 3 request body
│   ├── ShippingCalculateResponse.java   # API 3 response
│   ├── WarehouseLocation.java           # Nested location DTO
│   └── ErrorResponse.java              # Standard error format
├── repository/
│   ├── CustomerRepository.java
│   ├── SellerRepository.java
│   ├── ProductRepository.java
│   └── WarehouseRepository.java
├── service/
│   ├── DistanceCalculatorService.java   # Haversine formula
│   ├── WarehouseService.java            # Nearest warehouse logic
│   ├── ShippingService.java             # Shipping charge calculation
│   └── strategy/                        # Strategy Design Pattern
│       ├── TransportStrategy.java       # Interface
│       ├── AeroplaneTransportStrategy.java
│       ├── TruckTransportStrategy.java
│       ├── MiniVanTransportStrategy.java
│       └── TransportStrategyFactory.java
├── controller/
│   ├── WarehouseController.java         # API 1
│   └── ShippingController.java          # APIs 2 & 3
└── exception/
    ├── GlobalExceptionHandler.java      # @RestControllerAdvice
    ├── ResourceNotFoundException.java   # 404
    └── InvalidParameterException.java   # 400
```

## API Endpoints

### 1. Get Nearest Warehouse
```
GET /api/v1/warehouse/nearest?sellerId=1&productId=1
```
**Response:**
```json
{
  "warehouseId": 1,
  "warehouseName": "BLR_Warehouse",
  "warehouseLocation": { "lat": 12.99999, "long": 37.923273 }
}
```

### 2. Get Shipping Charge
```
GET /api/v1/shipping-charge?warehouseId=1&customerId=1&productId=1&deliverySpeed=standard
```
**Response:**
```json
{
  "shippingCharge": 150.00,
  "transportMode": "AEROPLANE",
  "distanceKm": 1628.45,
  "deliverySpeed": "standard",
  "weightKg": 0.5
}
```

### 3. Calculate Full Shipping
```
POST /api/v1/shipping-charge/calculate
Content-Type: application/json

{
  "sellerId": 1,
  "customerId": 1,
  "productId": 1,
  "deliverySpeed": "express"
}
```
**Response:**
```json
{
  "shippingCharge": 180.00,
  "nearestWarehouse": {
    "warehouseId": 1,
    "warehouseName": "BLR_Warehouse",
    "warehouseLocation": { "lat": 12.99999, "long": 37.923273 }
  },
  "transportMode": "AEROPLANE",
  "distanceKm": 1628.45,
  "deliverySpeed": "express"
}
```

## Shipping Charge Formula

```
Transport Rate:
  0–100 km   → Mini Van:   3 Rs/km/kg
  100–500 km → Truck:      2 Rs/km/kg
  500+ km    → Aeroplane:  1 Rs/km/kg

Base Charge  = transportRate × distanceKm × weightKg
Standard     = Rs 10 (courier) + Base Charge
Express      = Rs 10 (courier) + Rs 1.2/kg (express surcharge) + Base Charge
```

## How to Run

### Prerequisites
- Java 17+
- Maven 3.8+ (or use the included Maven Wrapper)

### Build & Run
```bash
# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```
The server starts at **http://localhost:8080**

### Run Tests
```bash
./mvnw test
```

### H2 Database Console
Access at **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:shippingdb`
- Username: `sa`
- Password: *(empty)*

## Design Patterns Used

- **Strategy Pattern** — Transport mode selection is implemented using the Strategy pattern. Each transport type (`AeroplaneTransportStrategy`, `TruckTransportStrategy`, `MiniVanTransportStrategy`) implements the `TransportStrategy` interface. New transport modes can be added by creating a new class — no changes to existing code needed.

- **Factory Pattern** — `TransportStrategyFactory` selects the appropriate strategy based on distance, using Spring's dependency injection to auto-discover all strategy beans.

- **Repository Pattern** — Spring Data JPA repositories abstract database operations.

- **DTO Pattern** — Java Records are used as immutable Data Transfer Objects to decouple API responses from entity models.

## Caching

Caffeine-backed caching is applied to:
- `nearestWarehouse` — caches warehouse lookup results
- `shippingCharge` — caches charge calculations

Cache entries expire after **5 minutes** to balance freshness and performance.
