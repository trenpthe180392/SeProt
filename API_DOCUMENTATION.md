# Inventory & POS System - API Documentation

## Base URL
```
http://localhost:8080/api
```

## Overview
This system provides REST APIs for managing inventory with batch-level tracking. All APIs return JSON responses.

---

## 1. Unit Management

### Create Unit
**POST** `/units`

**Request Body:**
```json
{
  "name": "liter"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "name": "liter"
}
```

### Get All Units
**GET** `/units`

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "liter"
  },
  {
    "id": 2,
    "name": "carton"
  }
]
```

---

## 2. Product Management

### Create Product
**POST** `/products`

**Request Body:**
```json
{
  "name": "Fresh Milk",
  "baseUnitId": 1,
  "importPricePerBase": 2.50,
  "exportPricePerBase": 3.00
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "name": "Fresh Milk",
  "baseUnitId": 1,
  "baseUnitName": "liter",
  "importPricePerBase": 2.50,
  "exportPricePerBase": 3.00
}
```

### Get All Products
**GET** `/products`

---

## 3. Product Unit Mapping

### Create Product Unit
**POST** `/product-units`

**Request Body:**
```json
{
  "productId": 1,
  "unitId": 2,
  "ratioToBase": 12
}
```
*Meaning: 1 carton = 12 liters*

**Response (201 Created):**
```json
{
  "id": 1,
  "productId": 1,
  "productName": "Fresh Milk",
  "unitId": 2,
  "unitName": "carton",
  "ratioToBase": 12
}
```

---

## 4. Barcode Registration

### Register Packaging Barcode
**POST** `/barcodes/register?barcode=1234567890123&productUnitId=1`

**Response (201 Created):**
```json
{
  "id": 1,
  "barcode": "1234567890123",
  "productUnitId": 1,
  "productId": 1,
  "productName": "Fresh Milk",
  "unitId": 2,
  "unitName": "carton",
  "ratioToBase": 12
}
```

---

## 5. Import Goods (CRITICAL: Creates Batch + Generates QR Code)

### Import Goods
**POST** `/imports`

**Request Body:**
```json
{
  "barcode": "1234567890123",
  "quantity": 10,
  "importPricePerBase": 2.50,
  "expiryDate": "2024-12-31"
}
```

**Response (201 Created):**
```json
{
  "batchId": 1,
  "productId": 1,
  "productName": "Fresh Milk",
  "quantityBase": 120,
  "importPricePerBase": 2.50,
  "importDate": "2024-01-15T10:30:00",
  "expiryDate": "2024-12-31",
  "batchQrCode": "BATCH-1-A1B2C3D4E5F6G7H8"
}
```

**IMPORTANT:** The `batchQrCode` must be printed and attached to the physical goods. This QR code is used when selling.

---

## 6. Sell Goods (CRITICAL: Scan Batch QR Code)

### Sell Goods
**POST** `/sales/sell`

**Request Body:**
```json
{
  "batchQrCode": "BATCH-1-A1B2C3D4E5F6G7H8",
  "quantity": 5,
  "unitId": null
}
```
*If `unitId` is null, quantity is in base units. If provided, quantity will be converted to base units.*

**Alternative (selling in cartons):**
```json
{
  "batchQrCode": "BATCH-1-A1B2C3D4E5F6G7H8",
  "quantity": 2,
  "unitId": 2
}
```
*This sells 2 cartons = 24 liters (base units)*

**Response (201 Created):**
```json
{
  "saleId": 1,
  "saleDate": "2024-01-16T14:20:00",
  "totalAmount": 15.00,
  "details": [
    {
      "saleDetailId": 1,
      "productId": 1,
      "productName": "Fresh Milk",
      "batchId": 1,
      "quantityBase": 5,
      "pricePerBase": 3.00,
      "subtotal": 15.00
    }
  ]
}
```

---

## 7. Inventory Reports

### Get Inventory by Product
**GET** `/inventory/by-product`

**Response (200 OK):**
```json
[
  {
    "productId": 1,
    "productName": "Fresh Milk",
    "baseUnitName": "liter",
    "totalQuantityBase": 115,
    "averageImportPrice": 2.50,
    "activeBatchCount": 1
  }
]
```

### Get Inventory by Batch
**GET** `/inventory/by-batch`

**Response (200 OK):**
```json
[
  {
    "batchId": 1,
    "batchQrCode": "BATCH-1-A1B2C3D4E5F6G7H8",
    "productId": 1,
    "productName": "Fresh Milk",
    "quantityBase": 115,
    "importPricePerBase": 2.50,
    "importDate": "2024-01-15T10:30:00",
    "expiryDate": "2024-12-31",
    "status": "ACTIVE"
  }
]
```

### Get Near Expiry Batches
**GET** `/inventory/near-expiry?days=30`

**Response (200 OK):**
```json
[
  {
    "batchId": 1,
    "batchQrCode": "BATCH-1-A1B2C3D4E5F6G7H8",
    "productId": 1,
    "productName": "Fresh Milk",
    "quantityBase": 115,
    "importPricePerBase": 2.50,
    "importDate": "2024-01-15T10:30:00",
    "expiryDate": "2024-12-31",
    "status": "ACTIVE"
  }
]
```

---

## 8. Revenue Reports

### Get Revenue Report
**GET** `/reports/revenue?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59`

**Response (200 OK):**
```json
{
  "startDate": "2024-01-01T00:00:00",
  "endDate": "2024-01-31T23:59:59",
  "totalRevenue": 150.00,
  "totalImportValue": 300.00,
  "totalSalesCount": 5,
  "totalItemsSold": 12
}
```

---

## Error Responses

### Resource Not Found (404)
```json
{
  "error": "Resource Not Found",
  "message": "Product not found with id: 999"
}
```

### Business Rule Violation (400)
```json
{
  "error": "Business Rule Violation",
  "message": "Batch is not active. Status: EMPTY"
}
```

### Validation Error (400)
```json
{
  "error": "Validation Failed",
  "fieldErrors": {
    "quantity": "Quantity must be positive",
    "importPricePerBase": "Import price must be positive"
  }
}
```

---

## Complete Workflow Example

### Step 1: Create Units
```bash
POST /api/units
{"name": "liter"}

POST /api/units
{"name": "carton"}
```

### Step 2: Create Product
```bash
POST /api/products
{
  "name": "Fresh Milk",
  "baseUnitId": 1,
  "importPricePerBase": 2.50,
  "exportPricePerBase": 3.00
}
```

### Step 3: Create Product Unit Mapping
```bash
POST /api/product-units
{
  "productId": 1,
  "unitId": 2,
  "ratioToBase": 12
}
```

### Step 4: Register Barcode
```bash
POST /api/barcodes/register?barcode=1234567890123&productUnitId=1
```

### Step 5: Import Goods
```bash
POST /api/imports
{
  "barcode": "1234567890123",
  "quantity": 10,
  "importPricePerBase": 2.50,
  "expiryDate": "2024-12-31"
}
```
*Response includes batchQrCode: "BATCH-1-A1B2C3D4E5F6G7H8"*

### Step 6: Sell Goods (Scan Batch QR Code)
```bash
POST /api/sales/sell
{
  "batchQrCode": "BATCH-1-A1B2C3D4E5F6G7H8",
  "quantity": 5
}
```

### Step 7: Check Inventory
```bash
GET /api/inventory/by-product
GET /api/inventory/by-batch
```
