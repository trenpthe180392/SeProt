# Project Structure

```
SeProt/
├── pom.xml                                    # Maven configuration
├── README.md                                  # Main documentation
├── API_DOCUMENTATION.md                       # API reference with examples
├── PROJECT_STRUCTURE.md                      # This file
│
├── database/
│   └── schema.sql                            # Database schema SQL script
│
└── src/
    └── main/
        ├── java/com/inventory/pos/
        │   ├── InventoryPosApplication.java   # Spring Boot main class
        │   │
        │   ├── entity/                        # JPA Entity classes
        │   │   ├── Unit.java
        │   │   ├── Product.java
        │   │   ├── ProductUnit.java
        │   │   ├── ProductBarcode.java
        │   │   ├── Batch.java
        │   │   ├── BatchCode.java
        │   │   ├── Sale.java
        │   │   └── SaleDetail.java
        │   │
        │   ├── repository/                    # Spring Data JPA Repositories
        │   │   ├── UnitRepository.java
        │   │   ├── ProductRepository.java
        │   │   ├── ProductUnitRepository.java
        │   │   ├── ProductBarcodeRepository.java
        │   │   ├── BatchRepository.java
        │   │   ├── BatchCodeRepository.java
        │   │   ├── SaleRepository.java
        │   │   └── SaleDetailRepository.java
        │   │
        │   ├── dto/                           # Data Transfer Objects
        │   │   ├── UnitDTO.java
        │   │   ├── ProductDTO.java
        │   │   ├── ProductUnitDTO.java
        │   │   ├── ProductBarcodeDTO.java
        │   │   ├── ImportGoodsRequest.java
        │   │   ├── ImportGoodsResponse.java
        │   │   ├── SellGoodsRequest.java
        │   │   ├── SaleResponse.java
        │   │   ├── SaleDetailResponse.java
        │   │   ├── InventoryByProductDTO.java
        │   │   ├── InventoryByBatchDTO.java
        │   │   └── ReportDTO.java
        │   │
        │   ├── service/                       # Business Logic Layer
        │   │   ├── UnitService.java
        │   │   ├── ProductService.java
        │   │   ├── ProductUnitService.java
        │   │   ├── BarcodeService.java
        │   │   ├── ImportService.java          # CRITICAL: Batch creation + QR generation
        │   │   ├── SaleService.java            # CRITICAL: Batch QR scanning + deduction
        │   │   ├── InventoryService.java
        │   │   └── ReportService.java
        │   │
        │   ├── controller/                     # REST API Controllers
        │   │   ├── UnitController.java
        │   │   ├── ProductController.java
        │   │   ├── ProductUnitController.java
        │   │   ├── BarcodeController.java
        │   │   ├── ImportController.java
        │   │   ├── SaleController.java
        │   │   ├── InventoryController.java
        │   │   ├── ReportController.java
        │   │   └── GlobalExceptionHandler.java
        │   │
        │   └── exception/                      # Custom Exceptions
        │       ├── ResourceNotFoundException.java
        │       └── BusinessException.java
        │
        └── resources/
            └── application.properties          # Application configuration
```

## Key Components Explained

### Entity Layer
- **Unit**: Measurement units (liter, carton, piece, etc.)
- **Product**: Products with base unit and pricing
- **ProductUnit**: Maps products to units with conversion ratios
- **ProductBarcode**: Packaging barcodes (manufacturer barcodes)
- **Batch**: Specific batch of imported goods (CRITICAL for tracking)
- **BatchCode**: System-generated QR codes for batches (CRITICAL for selling)
- **Sale**: Sales transactions
- **SaleDetail**: Line items with batch reference (full traceability)

### Service Layer
- **ImportService**: Handles import flow - creates batch and generates QR code
- **SaleService**: Handles selling flow - scans batch QR code and deducts from exact batch
- **InventoryService**: Provides inventory reports
- **ReportService**: Provides revenue and import value reports

### Controller Layer
- RESTful APIs returning JSON
- Proper HTTP status codes
- Exception handling via GlobalExceptionHandler

## Critical Business Logic Locations

1. **Batch Creation & QR Generation**: `ImportService.importGoods()`
2. **Batch QR Scanning & Deduction**: `SaleService.sellGoods()`
3. **Base Unit Conversion**: Throughout services (quantity * ratio_to_base)
4. **Batch Status Management**: `SaleService.sellGoods()` and `Batch` entity
