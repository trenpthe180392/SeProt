# Hướng Dẫn Chạy Ứng Dụng Spring Boot

## ⚠️ Lưu Ý Quan Trọng

**Spring Boot KHÔNG dùng npm!** 
- `npm` là công cụ của **Node.js** (JavaScript)
- Spring Boot dùng **Maven** hoặc **Gradle** (Java)

## Các Cách Chạy Ứng Dụng

### 1. Chạy Trực Tiếp với Maven (Khuyên Dùng)

```bash
mvn spring-boot:run
```

Ứng dụng sẽ chạy tại: `http://localhost:8080`

### 2. Build JAR và Chạy

**Bước 1:** Build JAR file
```bash
mvn clean package
```

**Bước 2:** Chạy JAR file
```bash
java -jar target/pos-system-1.0.0.jar
```

### 3. Chạy trong IDE (IntelliJ IDEA / Eclipse)

1. Mở project trong IDE
2. Tìm file `InventoryPosApplication.java`
3. Click chuột phải → **Run 'InventoryPosApplication'**

## Kiểm Tra Ứng Dụng Đã Chạy

Sau khi chạy, bạn sẽ thấy log như:
```
Started InventoryPosApplication in X.XXX seconds
```

Kiểm tra API:
- Mở browser: `http://localhost:8080/api/units`
- Hoặc dùng Postman/curl để test API

## Lệnh Maven Thường Dùng

```bash
# Compile code
mvn compile

# Chạy tests
mvn test

# Build JAR
mvn clean package

# Chạy ứng dụng
mvn spring-boot:run

# Xem dependencies
mvn dependency:tree
```

## Troubleshooting

### Lỗi: "Cannot find symbol"
- Chạy: `mvn clean install` để tải lại dependencies

### Lỗi: Port 8080 đã được sử dụng
- Đổi port trong `application.properties`: `server.port=8081`

### Lỗi: MySQL connection
- Kiểm tra MySQL đã chạy chưa
- Kiểm tra username/password trong `application.properties`
