-- Inventory & POS System Database Schema
-- Professional-grade system with batch-level tracking

-- Units table: Measurement units (piece, kg, liter, box, carton, etc.)
CREATE TABLE IF NOT EXISTS units (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- Products table: Products in the inventory
-- Each product has exactly ONE base unit
CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    base_unit_id BIGINT NOT NULL,
    import_price_per_base DECIMAL(19, 2) NOT NULL,
    export_price_per_base DECIMAL(19, 2) NOT NULL,
    FOREIGN KEY (base_unit_id) REFERENCES units(id)
);

-- Product Units table: Maps products to units with conversion ratios
-- Example: 1 carton = 12 liters (ratio_to_base = 12)
CREATE TABLE IF NOT EXISTS product_units (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    unit_id BIGINT NOT NULL,
    ratio_to_base INT NOT NULL CHECK (ratio_to_base > 0),
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (unit_id) REFERENCES units(id),
    UNIQUE KEY unique_product_unit (product_id, unit_id)
);

-- Product Barcodes table: Packaging barcodes (manufacturer barcodes)
-- Identifies Product + Unit, but NOT a specific batch
CREATE TABLE IF NOT EXISTS product_barcodes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    barcode VARCHAR(255) NOT NULL UNIQUE,
    product_unit_id BIGINT NOT NULL,
    FOREIGN KEY (product_unit_id) REFERENCES product_units(id)
);

-- Batches table: Specific batches of imported goods
-- CRITICAL: Each import creates exactly ONE batch
-- All quantities stored in BASE units
CREATE TABLE IF NOT EXISTS batches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    quantity_base INT NOT NULL CHECK (quantity_base >= 0),
    import_price_per_base DECIMAL(19, 2) NOT NULL,
    import_date DATETIME NOT NULL,
    expiry_date DATE NULL,
    status ENUM('ACTIVE', 'EXPIRED', 'EMPTY') NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Batch Codes table: System-generated QR codes for batches
-- CRITICAL: This QR code MUST be scanned when selling
-- Generated at import time, printed and attached to physical goods
CREATE TABLE IF NOT EXISTS batch_codes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(255) NOT NULL UNIQUE,
    batch_id BIGINT NOT NULL UNIQUE,
    FOREIGN KEY (batch_id) REFERENCES batches(id)
);

-- Sales table: Sales transactions
CREATE TABLE IF NOT EXISTS sales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_date DATETIME NOT NULL,
    total_amount DECIMAL(19, 2) NOT NULL
);

-- Sale Details table: Line items in sales
-- CRITICAL: Records exact batch from which goods were sold
-- Full traceability: sale → batch → import
CREATE TABLE IF NOT EXISTS sale_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    batch_id BIGINT NOT NULL,
    quantity_base INT NOT NULL CHECK (quantity_base > 0),
    price_per_base DECIMAL(19, 2) NOT NULL,
    subtotal DECIMAL(19, 2) NOT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(id),
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (batch_id) REFERENCES batches(id)
);

-- Indexes for performance
CREATE INDEX idx_batches_product ON batches(product_id);
CREATE INDEX idx_batches_status ON batches(status);
CREATE INDEX idx_batches_expiry ON batches(expiry_date);
CREATE INDEX idx_batch_codes_code ON batch_codes(code);
CREATE INDEX idx_product_barcodes_barcode ON product_barcodes(barcode);
CREATE INDEX idx_sale_details_sale ON sale_details(sale_id);
CREATE INDEX idx_sale_details_batch ON sale_details(batch_id);
CREATE INDEX idx_sales_date ON sales(sale_date);
