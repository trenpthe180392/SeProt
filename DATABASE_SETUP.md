# Hướng Dẫn Cấu Hình Database

## ✅ Cấu Hình Tự Động Tạo Database

Hệ thống đã được cấu hình để **tự động tạo database và tables** khi khởi động.

### Các Cấu Hình Quan Trọng

#### 1. Tự Động Tạo Database
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/inventory_pos?createDatabaseIfNotExist=true
```
- `createDatabaseIfNotExist=true` → Tự động tạo database `inventory_pos` nếu chưa tồn tại

#### 2. Tự Động Tạo/Update Tables (JPA DDL Auto)

Có 4 chế độ:

| Chế Độ | Mô Tả | Khi Nào Dùng |
|--------|-------|--------------|
| **`update`** ✅ | Tự động tạo/update tables dựa trên entities | **Development** (khuyên dùng) |
| `create` | Tạo mới tables mỗi lần chạy (xóa dữ liệu cũ) | Testing, reset database |
| `validate` | Chỉ kiểm tra schema, không thay đổi | **Production** |
| `none` | Không làm gì | Khi đã có schema riêng |

**Hiện tại đang dùng: `update`** - Phù hợp cho development

### Cấu Hình Hiện Tại

```properties
# Tự động tạo database
spring.datasource.url=...?createDatabaseIfNotExist=true

# Tự động tạo/update tables
spring.jpa.hibernate.ddl-auto=update
spring.jpa.generate-ddl=true

# Hiển thị SQL queries (để debug)
spring.jpa.show-sql=true
```

## 🚀 Cách Sử Dụng

### Bước 1: Đảm Bảo MySQL Đang Chạy
```bash
# Kiểm tra MySQL service
# Windows: Services → MySQL
# Linux/Mac: sudo systemctl status mysql
```

### Bước 2: Cập Nhật Thông Tin Đăng Nhập

Sửa trong `application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### Bước 3: Chạy Ứng Dụng
```bash
mvn spring-boot:run
```

### Bước 4: Kiểm Tra

Khi ứng dụng khởi động, bạn sẽ thấy:
```
Hibernate: create table units ...
Hibernate: create table products ...
Hibernate: create table batches ...
...
```

## 📋 Các Bảng Sẽ Được Tạo Tự Động

1. `units` - Đơn vị đo lường
2. `products` - Sản phẩm
3. `product_units` - Mapping sản phẩm-đơn vị
4. `product_barcodes` - Mã vạch sản phẩm
5. `batches` - Lô hàng
6. `batch_codes` - QR code của lô hàng
7. `sales` - Giao dịch bán hàng
8. `sale_details` - Chi tiết bán hàng

## 🔧 Troubleshooting

### Lỗi: "Access denied for user"
- Kiểm tra username/password trong `application.properties`
- Đảm bảo MySQL user có quyền tạo database

### Lỗi: "Unknown database"
- Kiểm tra MySQL đang chạy: `mysql -u root -p`
- Thử tạo database thủ công:
```sql
CREATE DATABASE IF NOT EXISTS inventory_pos;
```

### Lỗi: "Table already exists"
- Nếu muốn reset: Đổi `ddl-auto=create` (⚠️ sẽ xóa dữ liệu)
- Hoặc xóa database và để hệ thống tạo lại:
```sql
DROP DATABASE inventory_pos;
```

### Lỗi: "Connection refused"
- Kiểm tra MySQL service đang chạy
- Kiểm tra port 3306 không bị chặn
- Kiểm tra MySQL đang listen trên localhost

## 🎯 Chế Độ DDL Auto - Khi Nào Dùng Gì?

### Development (Hiện Tại)
```properties
spring.jpa.hibernate.ddl-auto=update
```
- ✅ Tự động tạo/update tables
- ✅ Giữ nguyên dữ liệu khi restart
- ✅ Phù hợp cho phát triển

### Testing
```properties
spring.jpa.hibernate.ddl-auto=create
```
- ⚠️ Xóa và tạo lại tables mỗi lần chạy
- ✅ Database luôn sạch
- ⚠️ Mất dữ liệu khi restart

### Production
```properties
spring.jpa.hibernate.ddl-auto=validate
```
- ✅ Chỉ kiểm tra schema
- ✅ Không thay đổi database
- ✅ An toàn cho production

## 📝 Lưu Ý

1. **Development**: Dùng `update` - Tự động sync với entities
2. **Production**: Dùng `validate` hoặc `none` - Không tự động thay đổi
3. **Backup**: Luôn backup database trước khi thay đổi schema
4. **Migration**: Với production, nên dùng Flyway hoặc Liquibase thay vì `ddl-auto`

## 🔄 Chuyển Đổi Giữa Các Chế Độ

Để chuyển sang chế độ khác, sửa trong `application.properties`:
```properties
# Development
spring.jpa.hibernate.ddl-auto=update

# Testing (reset database)
spring.jpa.hibernate.ddl-auto=create

# Production
spring.jpa.hibernate.ddl-auto=validate
```

Sau đó restart ứng dụng.
