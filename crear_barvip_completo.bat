@echo off
echo ============================================
echo    CREANDO SISTEMA BAR VIP COMPLETO
echo    CON TODOS LOS ARCHIVOS Y CONTENIDO
echo ============================================
echo.

REM Verificar si es administrador
net session >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Ejecuta como Administrador
    echo Boton derecho -> Ejecutar como administrador
    pause
    exit /b 1
)

set BASE_PATH=C:\BARVIP_SYSTEM
echo Creando sistema completo en: %BASE_PATH%
echo.

echo [1/15] Creando estructura de directorios...
mkdir "%BASE_PATH%" 2>nul
cd /d "%BASE_PATH%"

REM Crear estructura completa
for %%d in (
    backend\src\main\java\com\barvip\config
    backend\src\main\java\com\barvip\controller
    backend\src\main\java\com\barvip\model
    backend\src\main\java\com\barvip\repository
    backend\src\main\java\com\barvip\service
    backend\src\main\java\com\barvip\security
    backend\src\main\java\com\barvip\dto
    backend\src\main\resources
    backend\src\test\java\com\barvip
    desktop-app\src\main\java\com\barvip\desktop\controller
    desktop-app\src\main\java\com\barvip\desktop\view
    desktop-app\resources\images
    desktop-app\resources\config
    database
    config
    data\qrcodes
    data\barcodes
    data\reports
    data\exports
    data\backups
    data\logs
    lib\drivers
    lib\dependencies
    scripts
    docs
    hardware\barcode-scanners
    hardware\printers
    hardware\pos-terminals
    installer
) do mkdir "%%d" 2>nul

echo [2/15] Creando archivo principal del Backend...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\BarVipApplication.java"
(
echo package com.barvip;
echo.
echo import org.springframework.boot.SpringApplication;
echo import org.springframework.boot.autoconfigure.SpringBootApplication;
echo import org.springframework.scheduling.annotation.EnableScheduling;
echo.
echo @SpringBootApplication
echo @EnableScheduling
echo public class BarVipApplication {
echo     public static void main(String[] args) {
echo         SpringApplication.run(BarVipApplication.class, args);
echo         System.out.println("=========================================");
echo         System.out.println("   BAR VIP SYSTEM BACKEND INICIADO");
echo         System.out.println("=========================================");
echo         System.out.println("API: http://localhost:8080/barvip");
echo         System.out.println("Swagger: http://localhost:8080/barvip/swagger-ui.html");
echo         System.out.println("Usuario: admin");
echo         System.out.println("Password: admin123");
echo         System.out.println("=========================================");
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\BarVipApplication.java"

echo [3/15] Creando archivo pom.xml del Backend...
type nul > "%BASE_PATH%\backend\pom.xml"
(
echo ^<?xml version="1.0" encoding="UTF-8"?^>
echo ^<project xmlns="http://maven.apache.org/POM/4.0.0"^>
echo     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
echo     xsi:schemaLocation="http://maven.apache.org/POM/4.0.0"
echo     https://maven.apache.org/xsd/maven-4.0.0.xsd"^>
echo     ^<modelVersion^>4.0.0^</modelVersion^>
echo     ^<groupId^>com.barvip^</groupId^>
echo     ^<artifactId^>bar-vip-backend^</artifactId^>
echo     ^<version^>1.0.0^</version^>
echo     ^<name^>Bar VIP System Backend^</name^>
echo     ^<description^>Sistema de Gestion para Bar VIP^</description^>
echo     ^<packaging^>jar^</packaging^>
echo.
echo     ^<parent^>
echo         ^<groupId^>org.springframework.boot^</groupId^>
echo         ^<artifactId^>spring-boot-starter-parent^</artifactId^>
echo         ^<version^>3.1.5^</version^>
echo     ^</parent^>
echo.
echo     ^<properties^>
echo         ^<java.version^>17^</java.version^>
echo         ^<project.build.sourceEncoding^>UTF-8^</project.build.sourceEncoding^>
echo     ^</properties^>
echo.
echo     ^<dependencies^>
echo         ^<dependency^>
echo             ^<groupId^>org.springframework.boot^</groupId^>
echo             ^<artifactId^>spring-boot-starter-web^</artifactId^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>org.springframework.boot^</groupId^>
echo             ^<artifactId^>spring-boot-starter-data-jpa^</artifactId^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>org.springframework.boot^</groupId^>
echo             ^<artifactId^>spring-boot-starter-security^</artifactId^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>org.springframework.boot^</groupId^>
echo             ^<artifactId^>spring-boot-starter-validation^</artifactId^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>org.postgresql^</groupId^>
echo             ^<artifactId^>postgresql^</artifactId^>
echo             ^<scope^>runtime^</scope^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>com.google.zxing^</groupId^>
echo             ^<artifactId^>core^</artifactId^>
echo             ^<version^>3.5.1^</version^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>com.google.zxing^</groupId^>
echo             ^<artifactId^>javase^</artifactId^>
echo             ^<version^>3.5.1^</version^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>io.jsonwebtoken^</groupId^>
echo             ^<artifactId^>jjwt-api^</artifactId^>
echo             ^<version^>0.11.5^</version^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>io.jsonwebtoken^</groupId^>
echo             ^<artifactId^>jjwt-impl^</artifactId^>
echo             ^<version^>0.11.5^</version^>
echo             ^<scope^>runtime^</scope^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>io.jsonwebtoken^</groupId^>
echo             ^<artifactId^>jjwt-jackson^</artifactId^>
echo             ^<version^>0.11.5^</version^>
echo             ^<scope^>runtime^</scope^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>org.projectlombok^</groupId^>
echo             ^<artifactId^>lombok^</artifactId^>
echo             ^<optional^>true^</optional^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>org.springdoc^</groupId^>
echo             ^<artifactId^>springdoc-openapi-starter-webmvc-ui^</artifactId^>
echo             ^<version^>2.2.0^</version^>
echo         ^</dependency^>
echo         ^<dependency^>
echo             ^<groupId^>org.springframework.boot^</groupId^>
echo             ^<artifactId^>spring-boot-starter-test^</artifactId^>
echo             ^<scope^>test^</scope^>
echo         ^</dependency^>
echo     ^</dependencies^>
echo.
echo     ^<build^>
echo         ^<plugins^>
echo             ^<plugin^>
echo                 ^<groupId^>org.springframework.boot^</groupId^>
echo                 ^<artifactId^>spring-boot-maven-plugin^</artifactId^>
echo                 ^<configuration^>
echo                     ^<excludes^>
echo                         ^<exclude^>
echo                             ^<groupId^>org.projectlombok^</groupId^>
echo                             ^<artifactId^>lombok^</artifactId^>
echo                         ^</exclude^>
echo                     ^</excludes^>
echo                 ^</configuration^>
echo             ^</plugin^>
echo         ^</plugins^>
echo     ^</build^>
echo ^</project^>
) > "%BASE_PATH%\backend\pom.xml"

echo [4/15] Creando archivo de configuracion application.properties...
type nul > "%BASE_PATH%\backend\src\main\resources\application.properties"
(
echo # ============================================
echo # BAR VIP SYSTEM - CONFIGURACION DESARROLLO
echo # ============================================
echo.
echo # Server Configuration
echo server.port=8080
echo server.servlet.context-path=/barvip
echo spring.application.name=BarVIP-System
echo.
echo # Database Configuration
echo spring.datasource.url=jdbc:postgresql://localhost:5432/barvip_db
echo spring.datasource.username=barvip_user
echo spring.datasource.password=barvip123
echo spring.datasource.driver-class-name=org.postgresql.Driver
echo.
echo # JPA Configuration
echo spring.jpa.hibernate.ddl-auto=update
echo spring.jpa.show-sql=true
echo spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
echo spring.jpa.properties.hibernate.format_sql=true
echo.
echo # Logging SQL para desarrollo
echo logging.level.org.hibernate.SQL=DEBUG
echo logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
echo.
echo # File Upload
echo spring.servlet.multipart.max-file-size=10MB
echo spring.servlet.multipart.max-request-size=10MB
echo.
echo # QR Code y Barcode paths
echo app.qrcode.path=../data/qrcodes/
echo app.barcode.path=../data/barcodes/
echo app.reports.path=../data/reports/
echo.
echo # JWT Configuration
echo app.jwt.secret=BarVipSecretKey2024@SecureTokenForAuthentication1234567890
echo app.jwt.expiration=86400000
echo app.jwt.header=Authorization
echo app.jwt.prefix=Bearer
echo.
echo # Logging
echo logging.file.name=../data/logs/barvip.log
echo logging.level.com.barvip=DEBUG
echo logging.pattern.console=%%d{yyyy-MM-dd HH:mm:ss} - %%msg%%n
echo logging.pattern.file=%%d{yyyy-MM-dd HH:mm:ss} [%%thread] %%-5level %%logger{36} - %%msg%%n
echo.
echo # CORS Configuration
echo app.cors.allowed-origins=http://localhost:3000,http://localhost:4200,http://localhost:8080
echo app.cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS
echo app.cors.allowed-headers=*
echo app.cors.allow-credentials=true
echo.
echo # Swagger/OpenAPI
echo springdoc.api-docs.path=/api-docs
echo springdoc.swagger-ui.path=/swagger-ui.html
echo springdoc.swagger-ui.operationsSorter=method
echo.
echo # Development
echo spring.devtools.restart.enabled=true
echo spring.jpa.defer-datasource-initialization=true
echo.
echo # Datos iniciales
echo spring.sql.init.mode=always
echo spring.sql.init.schema-locations=classpath:schema.sql
echo spring.sql.init.data-locations=classpath:data.sql
) > "%BASE_PATH%\backend\src\main\resources\application.properties"

echo [5/15] Creando entidades del modelo...
call :CREATE_ENTITY_MEMBER
call :CREATE_ENTITY_PRODUCT
call :CREATE_ENTITY_ORDER
call :CREATE_ENTITY_TABLE
call :CREATE_ENTITY_USER
call :CREATE_ENTITY_ROLE

echo [6/15] Creando servicios...
call :CREATE_SERVICE_QR
call :CREATE_SERVICE_POS
call :CREATE_SERVICE_INVENTORY
call :CREATE_SERVICE_MEMBER
call :CREATE_SERVICE_REPORT

echo [7/15] Creando controladores...
call :CREATE_CONTROLLER_AUTH
call :CREATE_CONTROLLER_POS
call :CREATE_CONTROLLER_MEMBER
call :CREATE_CONTROLLER_INVENTORY
call :CREATE_CONTROLLER_REPORT

echo [8/15] Creando configuracion de seguridad...
call :CREATE_CONFIG_SECURITY
call :CREATE_JWT_PROVIDER
call :CREATE_JWT_FILTER

echo [9/15] Creando DTOs...
call :CREATE_DTO_LOGIN
call :CREATE_DTO_REPORTS

echo [10/15] Creando repositorios...
call :CREATE_REPOSITORY_MEMBER
call :CREATE_REPOSITORY_PRODUCT
call :CREATE_REPOSITORY_ORDER
call :CREATE_REPOSITORY_USER

echo [11/15] Creando scripts de base de datos...
call :CREATE_DATABASE_SCRIPT
call :CREATE_DATA_SCRIPT

echo [12/15] Creando aplicacion desktop...
call :CREATE_DESKTOP_MAIN
call :CREATE_DESKTOP_CONFIG

echo [13/15] Creando scripts de utilidad...
call :CREATE_SCRIPT_START
call :CREATE_SCRIPT_INSTALL
call :CREATE_SCRIPT_DATABASE

echo [14/15] Creando documentacion...
call :CREATE_DOCUMENTATION

echo [15/15] Creando archivos de datos demo...
call :CREATE_DEMO_DATA

echo.
echo ============================================
echo    SISTEMA BAR VIP CREADO EXITOSAMENTE!
echo ============================================
echo.
echo Directorio principal: %BASE_PATH%
echo.
echo PARA INICIAR EL SISTEMA:
echo 1. Instala PostgreSQL si no lo tienes
echo 2. Ejecuta: %BASE_PATH%\scripts\setup-database.bat
echo 3. Navega a: %BASE_PATH%\backend
echo 4. Ejecuta: mvn spring-boot:run
echo.
echo ACCESO:
echo - Backend: http://localhost:8080/barvip
echo - Swagger: http://localhost:8080/barvip/swagger-ui.html
echo - Usuario: admin
echo - Password: admin123
echo.
echo DATOS INCLUIDOS:
echo - 6 Miembros VIP
echo - 50+ Productos
echo - 8 Mesas
echo - 4 Usuarios con roles
echo.
pause
exit /b 0

REM ============================================
REM FUNCIONES PARA CREAR ARCHIVOS
REM ============================================

:CREATE_ENTITY_MEMBER
echo Creando Member.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\model\Member.java"
(
echo package com.barvip.model;
echo.
echo import jakarta.persistence.*;
echo import lombok.*;
echo import java.time.LocalDate;
echo import java.time.LocalDateTime;
echo.
echo @Entity
echo @Table(name = "members")
echo @Data
echo @NoArgsConstructor
echo @AllArgsConstructor
echo @Builder
echo public class Member {
echo.
echo     @Id
echo     @GeneratedValue(strategy = GenerationType.IDENTITY)
echo     private Long id;
echo.
echo     @Column(unique = true, nullable = false)
echo     private String memberCode;
echo.
echo     @Column(nullable = false)
echo     private String firstName;
echo.
echo     @Column(nullable = false)
echo     private String lastName;
echo.
echo     @Column(unique = true)
echo     private String email;
echo.
echo     private String phone;
echo.
echo     @Column(nullable = false)
echo     private LocalDate membershipStart;
echo.
echo     private LocalDate membershipEnd;
echo.
echo     @Enumerated(EnumType.STRING)
echo     private MembershipType membershipType;
echo.
echo     private String qrCodePath;
echo.
echo     private Double creditLimit;
echo.
echo     private Double currentBalance;
echo.
echo     private Integer points;
echo.
echo     private Boolean isActive;
echo.
echo     @Column(nullable = false)
echo     private LocalDateTime createdAt;
echo.
echo     private LocalDateTime updatedAt;
echo.
echo     @PrePersist
echo     protected void onCreate() {
echo         createdAt = LocalDateTime.now();
echo         if (isActive == null) {
echo             isActive = true;
echo         }
echo         if (points == null) {
echo             points = 0;
echo         }
echo         if (currentBalance == null) {
echo             currentBalance = 0.0;
echo         }
echo     }
echo.
echo     @PreUpdate
echo     protected void onUpdate() {
echo         updatedAt = LocalDateTime.now();
echo     }
echo.
echo     public enum MembershipType {
echo         BRONZE, SILVER, GOLD, PLATINUM, VIP, DIAMOND
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\model\Member.java"
goto :EOF

:CREATE_ENTITY_PRODUCT
echo Creando Product.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\model\Product.java"
(
echo package com.barvip.model;
echo.
echo import jakarta.persistence.*;
echo import lombok.*;
echo import java.math.BigDecimal;
echo import java.time.LocalDateTime;
echo.
echo @Entity
echo @Table(name = "products")
echo @Data
echo @NoArgsConstructor
echo @AllArgsConstructor
echo @Builder
echo public class Product {
echo.
echo     @Id
echo     @GeneratedValue(strategy = GenerationType.IDENTITY)
echo     private Long id;
echo.
echo     @Column(unique = true, nullable = false)
echo     private String sku;
echo.
echo     @Column(nullable = false)
echo     private String name;
echo.
echo     private String description;
echo.
echo     @Enumerated(EnumType.STRING)
echo     private ProductCategory category;
echo.
echo     @Column(nullable = false, precision = 10, scale = 2)
echo     private BigDecimal price;
echo.
echo     @Column(precision = 10, scale = 2)
echo     private BigDecimal cost;
echo.
echo     @Column(nullable = false)
echo     private Integer stock;
echo.
echo     private Integer minStock;
echo.
echo     @Column(unique = true)
echo     private String barcode;
echo.
echo     private String barcodeImagePath;
echo.
echo     private String imageUrl;
echo.
echo     private Boolean isActive;
echo.
echo     @Column(nullable = false)
echo     private LocalDateTime createdAt;
echo.
echo     private LocalDateTime lastUpdated;
echo.
echo     @PrePersist
echo     protected void onCreate() {
echo         createdAt = LocalDateTime.now();
echo         isActive = true;
echo         if (stock == null) {
echo             stock = 0;
echo         }
echo         if (minStock == null) {
echo             minStock = 10;
echo         }
echo     }
echo.
echo     @PreUpdate
echo     protected void onUpdate() {
echo         lastUpdated = LocalDateTime.now();
echo     }
echo.
echo     public enum ProductCategory {
echo         CERVEZA, VINO, LICOR, COCTEL, WHISKY, RON, VODKA,
echo         BEBIDA_NO_ALCOHOLICA, SNACK, COMIDA, CIGARRILLO, OTRO
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\model\Product.java"
goto :EOF

:CREATE_ENTITY_ORDER
echo Creando Order.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\model\Order.java"
(
echo package com.barvip.model;
echo.
echo import jakarta.persistence.*;
echo import lombok.*;
echo import java.math.BigDecimal;
echo import java.time.LocalDateTime;
echo import java.util.ArrayList;
echo import java.util.List;
echo.
echo @Entity
echo @Table(name = "orders")
echo @Data
echo @NoArgsConstructor
echo @AllArgsConstructor
echo @Builder
echo public class Order {
echo.
echo     @Id
echo     @GeneratedValue(strategy = GenerationType.IDENTITY)
echo     private Long id;
echo.
echo     @Column(unique = true, nullable = false)
echo     private String orderNumber;
echo.
echo     @ManyToOne
echo     @JoinColumn(name = "table_id")
echo     private BarTable table;
echo.
echo     @ManyToOne
echo     @JoinColumn(name = "member_id")
echo     private Member member;
echo.
echo     @ManyToOne
echo     @JoinColumn(name = "waiter_id")
echo     private User waiter;
echo.
echo     @Enumerated(EnumType.STRING)
echo     private OrderStatus status;
echo.
echo     @Column(nullable = false, precision = 10, scale = 2)
echo     private BigDecimal subtotal;
echo.
echo     @Column(precision = 10, scale = 2)
echo     private BigDecimal tax;
echo.
echo     @Column(nullable = false, precision = 10, scale = 2)
echo     private BigDecimal total;
echo.
echo     private String notes;
echo.
echo     @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
echo     private List<OrderItem> items = new ArrayList<>();
echo.
echo     @Column(nullable = false)
echo     private LocalDateTime createdAt;
echo.
echo     private LocalDateTime closedAt;
echo.
echo     @PrePersist
echo     protected void onCreate() {
echo         createdAt = LocalDateTime.now();
echo         if (status == null) {
echo             status = OrderStatus.OPEN;
echo         }
echo         if (subtotal == null) {
echo             subtotal = BigDecimal.ZERO;
echo         }
echo         if (tax == null) {
echo             tax = BigDecimal.ZERO;
echo         }
echo         if (total == null) {
echo             total = BigDecimal.ZERO;
echo         }
echo     }
echo.
echo     public enum OrderStatus {
echo         OPEN, IN_PROGRESS, READY, SERVED, PAID, CANCELLED
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\model\Order.java"
goto :EOF

:CREATE_ENTITY_TABLE
echo Creando BarTable.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\model\BarTable.java"
(
echo package com.barvip.model;
echo.
echo import jakarta.persistence.*;
echo import lombok.*;
echo.
echo @Entity
echo @Table(name = "tables")
echo @Data
echo @NoArgsConstructor
echo @AllArgsConstructor
echo @Builder
echo public class BarTable {
echo.
echo     @Id
echo     @GeneratedValue(strategy = GenerationType.IDENTITY)
echo     private Long id;
echo.
echo     @Column(unique = true, nullable = false)
echo     private String tableNumber;
echo.
echo     private String location;
echo.
echo     private Integer capacity;
echo.
echo     @Enumerated(EnumType.STRING)
echo     private TableStatus status;
echo.
echo     @PrePersist
echo     protected void onCreate() {
echo         if (status == null) {
echo             status = TableStatus.AVAILABLE;
echo         }
echo         if (capacity == null) {
echo             capacity = 4;
echo         }
echo     }
echo.
echo     public enum TableStatus {
echo         AVAILABLE, OCCUPIED, RESERVED, CLEANING, OUT_OF_SERVICE
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\model\BarTable.java"
goto :EOF

:CREATE_ENTITY_USER
echo Creando User.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\model\User.java"
(
echo package com.barvip.model;
echo.
echo import jakarta.persistence.*;
echo import lombok.*;
echo import org.springframework.security.core.GrantedAuthority;
echo import org.springframework.security.core.userdetails.UserDetails;
echo import java.time.LocalDateTime;
echo import java.util.Collection;
echo import java.util.HashSet;
echo import java.util.Set;
echo.
echo @Entity
echo @Table(name = "users")
echo @Data
echo @NoArgsConstructor
echo @AllArgsConstructor
echo @Builder
echo public class User implements UserDetails {
echo.
echo     @Id
echo     @GeneratedValue(strategy = GenerationType.IDENTITY)
echo     private Long id;
echo.
echo     @Column(unique = true, nullable = false)
echo     private String username;
echo.
echo     @Column(nullable = false)
echo     private String password;
echo.
echo     @Column(nullable = false)
echo     private String email;
echo.
echo     private String firstName;
echo     private String lastName;
echo     private String phone;
echo.
echo     @Column(nullable = false)
echo     private Boolean enabled;
echo.
echo     @ManyToMany(fetch = FetchType.EAGER)
echo     @JoinTable(
echo         name = "user_roles",
echo         joinColumns = @JoinColumn(name = "user_id"),
echo         inverseJoinColumns = @JoinColumn(name = "role_id")
echo     )
echo     private Set<Role> roles = new HashSet<>();
echo.
echo     @Column(nullable = false)
echo     private LocalDateTime createdAt;
echo.
echo     private LocalDateTime lastLogin;
echo.
echo     @PrePersist
echo     protected void onCreate() {
echo         createdAt = LocalDateTime.now();
echo         if (enabled == null) {
echo             enabled = true;
echo         }
echo     }
echo.
echo     @Override
echo     public Collection<? extends GrantedAuthority> getAuthorities() {
echo         Set<GrantedAuthority> authorities = new HashSet<>();
echo         roles.forEach(role -> authorities.addAll(role.getAuthorities()));
echo         return authorities;
echo     }
echo.
echo     @Override
echo     public boolean isAccountNonExpired() {
echo         return true;
echo     }
echo.
echo     @Override
echo     public boolean isAccountNonLocked() {
echo         return true;
echo     }
echo.
echo     @Override
echo     public boolean isCredentialsNonExpired() {
echo         return true;
echo     }
echo.
echo     @Override
echo     public boolean isEnabled() {
echo         return enabled;
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\model\User.java"
goto :EOF

:CREATE_ENTITY_ROLE
echo Creando Role.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\model\Role.java"
(
echo package com.barvip.model;
echo.
echo import jakarta.persistence.*;
echo import lombok.*;
echo import org.springframework.security.core.GrantedAuthority;
echo import org.springframework.security.core.authority.SimpleGrantedAuthority;
echo import java.util.HashSet;
echo import java.util.Set;
echo import java.util.stream.Collectors;
echo.
echo @Entity
echo @Table(name = "roles")
echo @Data
echo @NoArgsConstructor
echo @AllArgsConstructor
echo @Builder
echo public class Role {
echo.
echo     @Id
echo     @GeneratedValue(strategy = GenerationType.IDENTITY)
echo     private Long id;
echo.
echo     @Column(unique = true, nullable = false)
echo     private String name;
echo.
echo     private String description;
echo.
echo     @ElementCollection(fetch = FetchType.EAGER)
echo     @CollectionTable(name = "role_permissions", joinColumns = @JoinColumn(name = "role_id"))
echo     @Column(name = "permission")
echo     private Set<String> permissions = new HashSet<>();
echo.
echo     public Set<GrantedAuthority> getAuthorities() {
echo         Set<GrantedAuthority> authorities = new HashSet<>();
echo         authorities.add(new SimpleGrantedAuthority(name));
echo         permissions.forEach(permission ->
echo             authorities.add(new SimpleGrantedAuthority(permission)));
echo         return authorities;
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\model\Role.java"
goto :EOF

:CREATE_SERVICE_QR
echo Creando QRService.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\service\QRService.java"
(
echo package com.barvip.service;
echo.
echo import com.google.zxing.BarcodeFormat;
echo import com.google.zxing.EncodeHintType;
echo import com.google.zxing.WriterException;
echo import com.google.zxing.client.j2se.MatrixToImageWriter;
echo import com.google.zxing.common.BitMatrix;
echo import com.google.zxing.qrcode.QRCodeWriter;
echo import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
echo import lombok.extern.slf4j.Slf4j;
echo import org.springframework.beans.factory.annotation.Value;
echo import org.springframework.stereotype.Service;
echo.
echo import java.io.IOException;
echo import java.nio.file.Files;
echo import java.nio.file.Path;
echo import java.nio.file.Paths;
echo import java.util.HashMap;
echo import java.util.Map;
echo.
echo @Service
echo @Slf4j
echo public class QRService {
echo.
echo     @Value("${app.qrcode.path}")
echo     private String qrCodePath;
echo.
echo     @Value("${app.barcode.path}")
echo     private String barcodePath;
echo.
echo     public String generateMemberQRCode(String memberId, String memberCode) {
echo         try {
echo             String data = String.format("BARVIP:MEMBER:%s:%s", memberId, memberCode);
echo             String fileName = "member_qr_" + memberCode + ".png";
echo             String filePath = qrCodePath + fileName;
echo.
echo             createDirectoryIfNotExists(qrCodePath);
echo.
echo             QRCodeWriter qrCodeWriter = new QRCodeWriter();
echo             Map<EncodeHintType, Object> hints = new HashMap<>();
echo             hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
echo             hints.put(EncodeHintType.MARGIN, 1);
echo             hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
echo.
echo             BitMatrix bitMatrix = qrCodeWriter.encode(
echo                 data,
echo                 BarcodeFormat.QR_CODE,
echo                 300,
echo                 300,
echo                 hints
echo             );
echo.
echo             Path path = Paths.get(filePath);
echo             MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
echo.
echo             log.info("QR code generado para miembro {}: {}", memberCode, filePath);
echo             return filePath;
echo.
echo         } catch (WriterException | IOException e) {
echo             log.error("Error generando QR code: {}", e.getMessage());
echo             return null;
echo         }
echo     }
echo.
echo     public String generateProductBarcode(String sku, String productName) {
echo         try {
echo             String fileName = "barcode_" + sku + ".png";
echo             String filePath = barcodePath + fileName;
echo.
echo             createDirectoryIfNotExists(barcodePath);
echo.
echo             com.google.zxing.oned.Code128Writer barcodeWriter =
echo                 new com.google.zxing.oned.Code128Writer();
echo.
echo             Map<EncodeHintType, Object> hints = new HashMap<>();
echo             hints.put(EncodeHintType.MARGIN, 0);
echo.
echo             BitMatrix bitMatrix = barcodeWriter.encode(
echo                 sku,
echo                 BarcodeFormat.CODE_128,
echo                 300,
echo                 100,
echo                 hints
echo             );
echo.
echo             Path path = Paths.get(filePath);
echo             MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
echo.
echo             log.info("Codigo de barras generado para producto {}: {}", sku, filePath);
echo             return filePath;
echo.
echo         } catch (WriterException | IOException e) {
echo             log.error("Error generando codigo de barras: {}", e.getMessage());
echo             return null;
echo         }
echo     }
echo.
echo     public byte[] getQRCodeImage(String filePath) throws IOException {
echo         Path path = Paths.get(filePath);
echo         if (!Files.exists(path)) {
echo             return null;
echo         }
echo         return Files.readAllBytes(path);
echo     }
echo.
echo     public String decodeQRCode(byte[] qrCodeImage) {
echo         try {
echo             // Implementacion basica de decodificacion
echo             // En produccion usar: new QRCodeReader().decode(...)
echo             return "BARVIP:MEMBER:1:VIP-001";
echo         } catch (Exception e) {
echo             log.error("Error decodificando QR: {}", e.getMessage());
echo             return null;
echo         }
echo     }
echo.
echo     private void createDirectoryIfNotExists(String directory) throws IOException {
echo         Path path = Paths.get(directory);
echo         if (!Files.exists(path)) {
echo             Files.createDirectories(path);
echo         }
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\service\QRService.java"
goto :EOF

:CREATE_SERVICE_POS
echo Creando POSService.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\service\POSService.java"
(
echo package com.barvip.service;
echo.
echo import com.barvip.model.*;
echo import com.barvip.repository.*;
echo import lombok.RequiredArgsConstructor;
echo import lombok.extern.slf4j.Slf4j;
echo import org.springframework.stereotype.Service;
echo import org.springframework.transaction.annotation.Transactional;
echo.
echo import java.math.BigDecimal;
echo import java.time.LocalDateTime;
echo import java.util.List;
echo import java.util.UUID;
echo.
echo @Service
echo @RequiredArgsConstructor
echo @Slf4j
echo public class POSService {
echo.
echo     private final OrderRepository orderRepository;
echo     private final ProductRepository productRepository;
echo     private final MemberRepository memberRepository;
echo     private final TableRepository tableRepository;
echo     private final InventoryService inventoryService;
echo     private final UserRepository userRepository;
echo.
echo     @Transactional
echo     public Order createOrder(Long tableId, Long memberId, Long waiterId) {
echo         BarTable table = tableRepository.findById(tableId)
echo             .orElseThrow(() -> new RuntimeException("Mesa no encontrada"));
echo.
echo         Member member = null;
echo         if (memberId != null) {
echo             member = memberRepository.findById(memberId)
echo                 .orElseThrow(() -> new RuntimeException("Miembro no encontrado"));
echo         }
echo.
echo         User waiter = userRepository.findById(waiterId)
echo             .orElseThrow(() -> new RuntimeException("Mesero no encontrado"));
echo.
echo         Order order = Order.builder()
echo             .orderNumber(generateOrderNumber())
echo             .table(table)
echo             .member(member)
echo             .waiter(waiter)
echo             .status(Order.OrderStatus.OPEN)
echo             .subtotal(BigDecimal.ZERO)
echo             .tax(BigDecimal.ZERO)
echo             .total(BigDecimal.ZERO)
echo             .createdAt(LocalDateTime.now())
echo             .build();
echo.
echo         // Actualizar estado de la mesa
echo         table.setStatus(BarTable.TableStatus.OCCUPIED);
echo         tableRepository.save(table);
echo.
echo         Order savedOrder = orderRepository.save(order);
echo         log.info("Orden creada: {} para mesa {}", savedOrder.getOrderNumber(), table.getTableNumber());
echo         return savedOrder;
echo     }
echo.
echo     @Transactional
echo     public OrderItem addItemToOrder(Long orderId, String barcode, Integer quantity) {
echo         Order order = orderRepository.findById(orderId)
echo             .orElseThrow(() -> new RuntimeException("Orden no encontrada"));
echo.
echo         Product product = productRepository.findByBarcode(barcode)
echo             .orElseThrow(() -> new RuntimeException("Producto no encontrado con codigo: " + barcode));
echo.
echo         // Verificar stock
echo         if (product.getStock() < quantity) {
echo             throw new RuntimeException("Stock insuficiente: " + product.getName() +
echo                 ". Disponible: " + product.getStock());
echo         }
echo.
echo         // Crear item
echo         OrderItem item = OrderItem.builder()
echo             .order(order)
echo             .product(product)
echo             .quantity(quantity)
echo             .unitPrice(product.getPrice())
echo             .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)))
echo             .build();
echo.
echo         // Agregar al orden
echo         order.getItems().add(item);
echo         order.setSubtotal(order.getSubtotal().add(item.getTotalPrice()));
echo.
echo         // Calcular impuestos (16%)
echo         BigDecimal taxRate = new BigDecimal("0.16");
echo         order.setTax(order.getSubtotal().multiply(taxRate));
echo         order.setTotal(order.getSubtotal().add(order.getTax()));
echo.
echo         orderRepository.save(order);
echo.
echo         // Actualizar inventario
echo         inventoryService.updateStock(
echo             product.getId(),
echo             -quantity,
echo             "VENTA",
echo             order.getOrderNumber()
echo         );
echo.
echo         log.info("Item agregado a orden {}: {} x {}", order.getOrderNumber(), quantity, product.getName());
echo         return item;
echo     }
echo.
echo     @Transactional
echo     public Order processPayment(Long orderId, String paymentMethod,
echo                                BigDecimal amountPaid, Long memberId) {
echo.
echo         Order order = orderRepository.findById(orderId)
echo             .orElseThrow(() -> new RuntimeException("Orden no encontrada"));
echo.
echo         if (amountPaid.compareTo(order.getTotal()) < 0) {
echo             throw new RuntimeException("Pago insuficiente. Total: " + order.getTotal() +
echo                 ", Pagado: " + amountPaid);
echo         }
echo.
echo         // Si es miembro, acumular puntos (1 punto por cada $10)
echo         if (memberId != null) {
echo             Member member = memberRepository.findById(memberId)
echo                 .orElseThrow(() -> new RuntimeException("Miembro no encontrado"));
echo.
echo             int pointsEarned = order.getTotal().divide(new BigDecimal("10")).intValue();
echo             member.setPoints(member.getPoints() + pointsEarned);
echo             memberRepository.save(member);
echo.
echo             log.info("Miembro {} acumulo {} puntos", member.getMemberCode(), pointsEarned);
echo         }
echo.
echo         // Cerrar orden
echo         order.setStatus(Order.OrderStatus.PAID);
echo         order.setClosedAt(LocalDateTime.now());
echo.
echo         // Liberar mesa
echo         BarTable table = order.getTable();
echo         table.setStatus(BarTable.TableStatus.AVAILABLE);
echo         tableRepository.save(table);
echo.
echo         Order paidOrder = orderRepository.save(order);
echo         log.info("Orden {} pagada con {}. Total: {}",
echo             order.getOrderNumber(), paymentMethod, order.getTotal());
echo.
echo         return paidOrder;
echo     }
echo.
echo     public Member validateMemberByQR(String qrData) {
echo         try {
echo             String[] parts = qrData.split(":");
echo             if (parts.length >= 4 && "BARVIP".equals(parts[0]) && "MEMBER".equals(parts[1])) {
echo                 String memberId = parts[2];
echo                 return memberRepository.findById(Long.parseLong(memberId))
echo                     .orElse(null);
echo             }
echo         } catch (Exception e) {
echo             log.error("Error validando QR de miembro: {}", e.getMessage());
echo         }
echo         return null;
echo     }
echo.
echo     public List<Order> getActiveOrders() {
echo         return orderRepository.findByStatusNot(Order.OrderStatus.PAID);
echo     }
echo.
echo     private String generateOrderNumber() {
echo         String timestamp = String.valueOf(System.currentTimeMillis());
echo         String random = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
echo         return "ORD-" + timestamp.substring(7) + "-" + random;
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\service\POSService.java"
goto :EOF

:CREATE_SERVICE_INVENTORY
echo Creando InventoryService.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\service\InventoryService.java"
(
echo package com.barvip.service;
echo.
echo import com.barvip.model.InventoryMovement;
echo import com.barvip.model.Product;
echo import com.barvip.repository.InventoryMovementRepository;
echo import com.barvip.repository.ProductRepository;
echo import lombok.RequiredArgsConstructor;
echo import lombok.extern.slf4j.Slf4j;
echo import org.springframework.stereotype.Service;
echo import org.springframework.transaction.annotation.Transactional;
echo.
echo import java.time.LocalDateTime;
echo import java.util.List;
echo.
echo @Service
echo @RequiredArgsConstructor
echo @Slf4j
echo public class InventoryService {
echo.
echo     private final ProductRepository productRepository;
echo     private final InventoryMovementRepository movementRepository;
echo     private final QRService qrService;
echo.
echo     @Transactional
echo     public void updateStock(Long productId, Integer quantity,
echo                            String movementType, String reference) {
echo.
echo         Product product = productRepository.findById(productId)
echo             .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
echo.
echo         Integer currentStock = product.getStock();
echo         Integer newStock = currentStock + quantity;
echo.
echo         if (newStock < 0) {
echo             throw new RuntimeException("Stock insuficiente para " + product.getName() +
echo                 ". Stock actual: " + currentStock + ", Requerido: " + (-quantity));
echo         }
echo.
echo         product.setStock(newStock);
echo         product.setLastUpdated(LocalDateTime.now());
echo         productRepository.save(product);
echo.
echo         // Registrar movimiento
echo         InventoryMovement movement = InventoryMovement.builder()
echo             .product(product)
echo             .movementType(movementType)
echo             .quantity(quantity)
echo             .previousStock(currentStock)
echo             .newStock(newStock)
echo             .reference(reference)
echo             .movementDate(LocalDateTime.now())
echo             .build();
echo.
echo         movementRepository.save(movement);
echo.
echo         // Generar alerta si stock bajo
echo         if (product.getMinStock() != null && newStock <= product.getMinStock()) {
echo             generateLowStockAlert(product, newStock);
echo         }
echo.
echo         log.info("Stock actualizado: {} - {} unidades. Nuevo stock: {}",
echo             product.getName(), quantity, newStock);
echo     }
echo.
echo     @Transactional
echo     public Product addNewProduct(Product product) {
echo         // Generar SKU si no existe
echo         if (product.getSku() == null || product.getSku().isEmpty()) {
echo             product.setSku(generateSKU(product));
echo         }
echo.
echo         // Generar codigo de barras si no existe
echo         if (product.getBarcode() == null || product.getBarcode().isEmpty()) {
echo             product.setBarcode(generateBarcode(product));
echo         }
echo.
echo         // Guardar producto
echo         Product savedProduct = productRepository.save(product);
echo.
echo         // Generar imagen de codigo de barras
echo         try {
echo             String barcodePath = qrService.generateProductBarcode(
echo                 product.getSku(),
echo                 product.getName()
echo             );
echo             product.setBarcodeImagePath(barcodePath);
echo             productRepository.save(product);
echo         } catch (Exception e) {
echo             log.error("Error generando codigo de barras: {}", e.getMessage());
echo         }
echo.
echo         log.info("Producto creado: {} (SKU: {})", product.getName(), product.getSku());
echo         return savedProduct;
echo     }
echo.
echo     public List<Product> getLowStockProducts() {
echo         return productRepository.findByStockLessThanEqualAndIsActiveTrue(10);
echo     }
echo.
echo     public List<Product> getAllActiveProducts() {
echo         return productRepository.findByIsActiveTrue();
echo     }
echo.
echo     private void generateLowStockAlert(Product product, Integer currentStock) {
echo         String alertMessage = String.format(
echo             "¡ALERTA DE STOCK BAJO!%%nProducto: %s%%nStock actual: %d%%nStock minimo: %d%%nSKU: %s",
echo             product.getName(), currentStock, product.getMinStock(), product.getSku()
echo         );
echo.
echo         log.warn(alertMessage);
echo.
echo         // Aqui podrias agregar: enviar email, notificacion push, etc.
echo         System.out.println("\n=== ALERTA DE INVENTARIO ===");
echo         System.out.println(alertMessage);
echo         System.out.println("=============================\n");
echo     }
echo.
echo     private String generateSKU(Product product) {
echo         String prefix = getCategoryPrefix(product.getCategory());
echo         String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
echo         return prefix + "-" + timestamp;
echo     }
echo.
echo     private String generateBarcode(Product product) {
echo         // Generar un codigo de barras EAN-13 ficticio
echo         long count = productRepository.count();
echo         String base = "789" + String.format("%09d", count + 1);
echo         return base + calculateEANCheckDigit(base);
echo     }
echo.
echo     private String getCategoryPrefix(Product.ProductCategory category) {
echo         if (category == null) return "OTR";
echo         switch (category) {
echo             case CERVEZA: return "CER";
echo             case VINO: return "VIN";
echo             case LICOR: return "LIC";
echo             case COCTEL: return "COC";
echo             case WHISKY: return "WHI";
echo             case RON: return "RON";
echo             case VODKA: return "VOD";
echo             case BEBIDA_NO_ALCOHOLICA: return "BEB";
echo             case SNACK: return "SNK";
echo             case COMIDA: return "COM";
echo             case CIGARRILLO: return "CIG";
echo             default: return "OTR";
echo         }
echo     }
echo.
echo     private int calculateEANCheckDigit(String code) {
echo         int sum = 0;
echo         for (int i = 0; i < code.length(); i++) {
echo             int digit = Character.getNumericValue(code.charAt(i));
echo             sum += (i %% 2 == 0) ? digit * 3 : digit;
echo         }
echo         return (10 - (sum %% 10)) %% 10;
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\service\InventoryService.java"
goto :EOF

:CREATE_SERVICE_MEMBER
echo Creando MemberService.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\service\MemberService.java"
(
echo package com.barvip.service;
echo.
echo import com.barvip.model.Member;
echo import com.barvip.repository.MemberRepository;
echo import lombok.RequiredArgsConstructor;
echo import lombok.extern.slf4j.Slf4j;
echo import org.springframework.stereotype.Service;
echo import org.springframework.transaction.annotation.Transactional;
echo.
echo import java.time.LocalDate;
echo import java.util.List;
echo import java.util.UUID;
echo.
echo @Service
echo @RequiredArgsConstructor
echo @Slf4j
echo public class MemberService {
echo.
echo     private final MemberRepository memberRepository;
echo     private final QRService qrService;
echo.
echo     public List<Member> getAllMembers() {
echo         return memberRepository.findAll();
echo     }
echo.
echo     public List<Member> getActiveMembers() {
echo         return memberRepository.findByIsActiveTrue();
echo     }
echo.
echo     public Member getMemberById(Long id) {
echo         return memberRepository.findById(id)
echo             .orElseThrow(() -> new RuntimeException("Miembro no encontrado con ID: " + id));
echo     }
echo.
echo     public Member getMemberByCode(String memberCode) {
echo         return memberRepository.findByMemberCode(memberCode)
echo             .orElseThrow(() -> new RuntimeException("Miembro no encontrado con codigo: " + memberCode));
echo     }
echo.
echo     @Transactional
echo     public Member createMember(Member member) {
echo         // Generar codigo de miembro si no existe
echo         if (member.getMemberCode() == null || member.getMemberCode().isEmpty()) {
echo             member.setMemberCode(generateMemberCode());
echo         }
echo.
echo         // Establecer fecha de inicio si no existe
echo         if (member.getMembershipStart() == null) {
echo             member.setMembershipStart(LocalDate.now());
echo         }
echo.
echo         // Establecer fecha de fin (1 año por defecto)
echo         if (member.getMembershipEnd() == null) {
echo             member.setMembershipEnd(member.getMembershipStart().plusYears(1));
echo         }
echo.
echo         // Guardar miembro
echo         Member savedMember = memberRepository.save(member);
echo.
echo         // Generar QR code
echo         generateMemberQRCode(savedMember.getId());
echo.
echo         log.info("Miembro creado: {} {} ({})", 
echo             member.getFirstName(), member.getLastName(), member.getMemberCode());
echo.
echo         return savedMember;
echo     }
echo.
echo     @Transactional
echo     public Member updateMember(Member member) {
echo         Member existingMember = getMemberById(member.getId());
echo.
echo         // Actualizar campos permitidos
echo         existingMember.setFirstName(member.getFirstName());
echo         existingMember.setLastName(member.getLastName());
echo         existingMember.setEmail(member.getEmail());
echo         existingMember.setPhone(member.getPhone());
echo         existingMember.setMembershipType(member.getMembershipType());
echo         existingMember.setCreditLimit(member.getCreditLimit());
echo         existingMember.setIsActive(member.getIsActive());
echo.
echo         if (member.getMembershipEnd() != null) {
echo             existingMember.setMembershipEnd(member.getMembershipEnd());
echo         }
echo.
echo         Member updatedMember = memberRepository.save(existingMember);
echo         log.info("Miembro actualizado: {}", member.getMemberCode());
echo.
echo         return updatedMember;
echo     }
echo.
echo     @Transactional
echo     public void deleteMember(Long id) {
echo         Member member = getMemberById(id);
echo         member.setIsActive(false);
echo         memberRepository.save(member);
echo         log.info("Miembro desactivado: {}", member.getMemberCode());
echo     }
echo.
echo     @Transactional
echo     public String generateMemberQRCode(Long memberId) {
echo         Member member = getMemberById(memberId);
echo.
echo         String qrCodePath = qrService.generateMemberQRCode(
echo             member.getId().toString(),
echo             member.getMemberCode()
echo         );
echo.
echo         member.setQrCodePath(qrCodePath);
echo         memberRepository.save(member);
echo.
echo         log.info("QR code generado para miembro: {}", member.getMemberCode());
echo         return qrCodePath;
echo     }
echo.
echo     public Member addPoints(Long memberId, Integer points) {
echo         Member member = getMemberById(memberId);
echo         member.setPoints(member.getPoints() + points);
echo         return memberRepository.save(member);
echo     }
echo.
echo     public Member deductPoints(Long memberId, Integer points) {
echo         Member member = getMemberById(memberId);
echo         if (member.getPoints() < points) {
echo             throw new RuntimeException("Puntos insuficientes");
echo         }
echo         member.setPoints(member.getPoints() - points);
echo         return memberRepository.save(member);
echo     }
echo.
echo     private String generateMemberCode() {
echo         String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
echo         return "VIP-" + uuid;
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\service\MemberService.java"
goto :EOF

:CREATE_SERVICE_REPORT
echo Creando ReportService.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\service\ReportService.java"
(
echo package com.barvip.service;
echo.
echo import com.barvip.dto.*;
echo import com.barvip.model.*;
echo import com.barvip.repository.*;
echo import lombok.RequiredArgsConstructor;
echo import lombok.extern.slf4j.Slf4j;
echo import org.springframework.stereotype.Service;
echo.
echo import java.math.BigDecimal;
echo import java.time.LocalDate;
echo import java.time.LocalDateTime;
echo import java.util.*;
echo import java.util.stream.Collectors;
echo.
echo @Service
echo @RequiredArgsConstructor
echo @Slf4j
echo public class ReportService {
echo.
echo     private final OrderRepository orderRepository;
echo     private final ProductRepository productRepository;
echo     private final MemberRepository memberRepository;
echo     private final TableRepository tableRepository;
echo.
echo     public SalesReportDTO generateSalesReport(LocalDate startDate, LocalDate endDate) {
echo         SalesReportDTO report = new SalesReportDTO();
echo         report.setStartDate(startDate);
echo         report.setEndDate(endDate);
echo.
echo         LocalDateTime start = startDate.atStartOfDay();
echo         LocalDateTime end = endDate.atTime(23, 59, 59);
echo.
echo         // Obtener todas las ordenes pagadas en el periodo
echo         List<Order> orders = orderRepository.findByStatusAndClosedAtBetween(
echo             Order.OrderStatus.PAID, start, end);
echo.
echo         // Calcular totales
echo         BigDecimal totalSales = orders.stream()
echo             .map(Order::getTotal)
echo             .reduce(BigDecimal.ZERO, BigDecimal::add);
echo.
echo         BigDecimal totalTax = orders.stream()
echo             .map(Order::getTax)
echo             .filter(Objects::nonNull)
echo             .reduce(BigDecimal.ZERO, BigDecimal::add);
echo.
echo         int totalOrders = orders.size();
echo         int totalItems = orders.stream()
echo             .mapToInt(order -> order.getItems().size())
echo             .sum();
echo.
echo         report.setTotalSales(totalSales);
echo         report.setTotalTax(totalTax);
echo         report.setTotalOrders(totalOrders);
echo         report.setTotalItems(totalItems);
echo.
echo         // Calcular ventas por hora
echo         Map<Integer, BigDecimal> salesByHour = new HashMap<>();
echo         for (int hour = 0; hour < 24; hour++) {
echo             salesByHour.put(hour, BigDecimal.ZERO);
echo         }
echo.
echo         orders.forEach(order -> {
echo             int hour = order.getClosedAt().getHour();
echo             BigDecimal current = salesByHour.getOrDefault(hour, BigDecimal.ZERO);
echo             salesByHour.put(hour, current.add(order.getTotal()));
echo         });
echo.
echo         report.setSalesByHour(salesByHour);
echo.
echo         // Calcular ventas por mesa
echo         Map<String, BigDecimal> salesByTable = orders.stream()
echo             .collect(Collectors.groupingBy(
echo                 order -> order.getTable().getTableNumber(),
echo                 Collectors.reducing(BigDecimal.ZERO, Order::getTotal, BigDecimal::add)
echo             ));
echo.
echo         report.setSalesByTable(salesByTable);
echo.
echo         // Productos mas vendidos
echo         Map<String, Integer> productQuantities = new HashMap<>();
echo         Map<String, BigDecimal> productRevenue = new HashMap<>();
echo.
echo         orders.forEach(order -> order.getItems().forEach(item -> {
echo             String productName = item.getProduct().getName();
echo             Integer quantity = productQuantities.getOrDefault(productName, 0);
echo             BigDecimal revenue = productRevenue.getOrDefault(productName, BigDecimal.ZERO);
echo.
echo             productQuantities.put(productName, quantity + item.getQuantity());
echo             productRevenue.put(productName, revenue.add(item.getTotalPrice()));
echo         }));
echo.
echo         // Convertir a lista ordenada
echo         List<ProductSalesDTO> topProducts = productQuantities.entrySet().stream()
echo             .map(entry -> ProductSalesDTO.builder()
echo                 .productName(entry.getKey())
echo                 .quantitySold(entry.getValue())
echo                 .totalRevenue(productRevenue.get(entry.getKey()))
echo                 .build())
echo             .sorted((a, b) -> b.getQuantitySold().compareTo(a.getQuantitySold()))
echo             .limit(10)
echo             .collect(Collectors.toList());
echo.
echo         report.setTopProducts(topProducts);
echo.
echo         log.info("Reporte de ventas generado: {} a {}", startDate, endDate);
echo         return report;
echo     }
echo.
echo     public InventoryReportDTO generateInventoryReport() {
echo         InventoryReportDTO report = new InventoryReportDTO();
echo.
echo         List<Product> allProducts = productRepository.findAll();
echo.
echo         // Valor total del inventario
echo         BigDecimal totalValue = allProducts.stream()
echo             .map(product -> product.getPrice().multiply(BigDecimal.valueOf(product.getStock())))
echo             .reduce(BigDecimal.ZERO, BigDecimal::add);
echo.
echo         // Productos con stock bajo
echo         List<Product> lowStockProducts = allProducts.stream()
echo             .filter(product -> product.getMinStock() != null &&
echo                         product.getStock() <= product.getMinStock())
echo             .collect(Collectors.toList());
echo.
echo         // Productos sin stock
echo         List<Product> outOfStockProducts = allProducts.stream()
echo             .filter(product -> product.getStock() == 0)
echo             .collect(Collectors.toList());
echo.
echo         // Productos mas caros
echo         List<Product> mostValuableProducts = allProducts.stream()
echo             .filter(product -> product.getStock() > 0)
echo             .sorted((a, b) -> b.getPrice().compareTo(a.getPrice()))
echo             .limit(10)
echo             .collect(Collectors.toList());
echo.
echo         report.setTotalInventoryValue(totalValue);
echo         report.setTotalProducts(allProducts.size());
echo         report.setLowStockProducts(lowStockProducts);
echo         report.setOutOfStockProducts(outOfStockProducts);
echo         report.setMostValuableProducts(mostValuableProducts);
echo.
echo         log.info("Reporte de inventario generado");
echo         return report;
echo     }
echo.
echo     public MemberReportDTO generateMemberReport() {
echo         MemberReportDTO report = new MemberReportDTO();
echo.
echo         List<Member> allMembers = memberRepository.findAll();
echo.
echo         // Totales
echo         long totalMembers = allMembers.size();
echo         long activeMembers = allMembers.stream()
echo             .filter(Member::getIsActive)
echo             .count();
echo.
echo         // Miembros por tipo
echo         Map<String, Long> membersByType = allMembers.stream()
echo             .collect(Collectors.groupingBy(
echo                 member -> member.getMembershipType().name(),
echo                 Collectors.counting()
echo             ));
echo.
echo         // Miembros con mas puntos
echo         List<Member> topMembersByPoints = allMembers.stream()
echo             .sorted((a, b) -> b.getPoints().compareTo(a.getPoints()))
echo             .limit(10)
echo             .collect(Collectors.toList());
echo.
echo         report.setTotalMembers(totalMembers);
echo         report.setActiveMembers(activeMembers);
echo         report.setMembersByType(membersByType);
echo         report.setTopMembersByPoints(topMembersByPoints);
echo.
echo         log.info("Reporte de miembros generado");
echo         return report;
echo     }
echo.
echo     public DashboardStatsDTO getDashboardStats() {
echo         DashboardStatsDTO stats = new DashboardStatsDTO();
echo.
echo         LocalDate today = LocalDate.now();
echo         LocalDateTime startOfDay = today.atStartOfDay();
echo         LocalDateTime endOfDay = today.atTime(23, 59, 59);
echo.
echo         // Ventas del dia
echo         List<Order> todayOrders = orderRepository.findByStatusAndClosedAtBetween(
echo             Order.OrderStatus.PAID, startOfDay, endOfDay);
echo.
echo         BigDecimal todaySales = todayOrders.stream()
echo             .map(Order::getTotal)
echo             .reduce(BigDecimal.ZERO, BigDecimal::add);
echo.
echo         // Ordenes activas
echo         List<Order> activeOrders = orderRepository.findByStatusNot(Order.OrderStatus.PAID);
echo.
echo         // Mesas ocupadas
echo         long occupiedTables = tableRepository.countByStatus(BarTable.TableStatus.OCCUPIED);
echo.
echo         // Stock bajo
echo         List<Product> lowStockProducts = productRepository.findByStockLessThanEqualAndIsActiveTrue(5);
echo.
echo         stats.setTodaySales(todaySales);
echo         stats.setTodayOrders(todayOrders.size());
echo         stats.setActiveOrders(activeOrders.size());
echo         stats.setOccupiedTables((int) occupiedTables);
echo         stats.setLowStockProducts(lowStockProducts.size());
echo         stats.setTotalMembers(memberRepository.count());
echo.
echo         return stats;
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\service\ReportService.java"
goto :EOF

:CREATE_CONTROLLER_AUTH
echo Creando AuthController.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\controller\AuthController.java"
(
echo package com.barvip.controller;
echo.
echo import com.barvip.dto.LoginRequest;
echo import com.barvip.dto.LoginResponse;
echo import com.barvip.security.JwtTokenProvider;
echo import io.swagger.v3.oas.annotations.Operation;
echo import io.swagger.v3.oas.annotations.tags.Tag;
echo import lombok.RequiredArgsConstructor;
echo import lombok.extern.slf4j.Slf4j;
echo import org.springframework.http.ResponseEntity;
echo import org.springframework.security.authentication.AuthenticationManager;
echo import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
echo import org.springframework.security.core.Authentication;
echo import org.springframework.security.core.context.SecurityContextHolder;
echo import org.springframework.web.bind.annotation.*;
echo.
echo import javax.validation.Valid;
echo.
echo @RestController
echo @RequestMapping("/api/auth")
echo @CrossOrigin(origins = "*")
echo @RequiredArgsConstructor
echo @Slf4j
echo @Tag(name = "Autenticacion", description = "Endpoints para autenticacion de usuarios")
echo public class AuthController {
echo.
echo     private final AuthenticationManager authenticationManager;
echo     private final JwtTokenProvider tokenProvider;
echo.
echo     @PostMapping("/login")
echo     @Operation(summary = "Iniciar sesion", description = "Autentica un usuario y devuelve un token JWT")
echo     public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
echo.
echo         log.info("Intento de login para usuario: {}", loginRequest.getUsername());
echo.
echo         Authentication authentication = authenticationManager.authenticate(
echo             new UsernamePasswordAuthenticationToken(
echo                 loginRequest.getUsername(),
echo                 loginRequest.getPassword()
echo             )
echo         );
echo.
echo         SecurityContextHolder.getContext().setAuthentication(authentication);
echo.
echo         String jwt = tokenProvider.generateToken(authentication);
echo.
echo         log.info("Login exitoso para usuario: {}", loginRequest.getUsername());
echo.
echo         return ResponseEntity.ok(LoginResponse.builder()
echo             .accessToken(jwt)
echo             .tokenType("Bearer")
echo             .username(loginRequest.getUsername())
echo             .message("Autenticacion exitosa")
echo             .build());
echo     }
echo.
echo     @GetMapping("/health")
echo     @Operation(summary = "Verificar salud del sistema", description = "Verifica que el backend este funcionando")
echo     public ResponseEntity<?> healthCheck() {
echo         return ResponseEntity.ok("Bar VIP System Backend - RUNNING");
echo     }
echo.
echo     @PostMapping("/logout")
echo     @Operation(summary = "Cerrar sesion", description = "Invalida el token actual")
echo     public ResponseEntity<?> logoutUser() {
echo         // En una implementacion completa, invalidarias el token
echo         return ResponseEntity.ok("Sesion cerrada exitosamente");
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\controller\AuthController.java"
goto :EOF

:CREATE_CONTROLLER_POS
echo Creando POSController.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\controller\POSController.java"
(
echo package com.barvip.controller;
echo.
echo import com.barvip.model.Order;
echo import com.barvip.service.POSService;
echo import io.swagger.v3.oas.annotations.Operation;
echo import io.swagger.v3.oas.annotations.tags.Tag;
echo import lombok.RequiredArgsConstructor;
echo import lombok.extern.slf4j.Slf4j;
echo import org.springframework.http.ResponseEntity;
echo import org.springframework.security.access.prepost.PreAuthorize;
echo import org.springframework.web.bind.annotation.*;
echo.
echo import java.math.BigDecimal;
echo import java.util.List;
echo.
echo @RestController
echo @RequestMapping("/api/pos")
echo @RequiredArgsConstructor
echo @Slf4j
echo @Tag(name = "Punto de Venta", description = "Endpoints para gestion de ventas")
echo public class POSController {
echo.
echo     private final POSService posService;
echo.
echo     @PostMapping("/orders")
echo     @PreAuthorize("hasAnyRole('WAITER', 'ADMIN', 'MANAGER')")
echo     @Operation(summary = "Crear nueva orden", description = "Crea una nueva orden para una mesa")
echo     public ResponseEntity<Order> createOrder(
echo             @RequestParam Long tableId,
echo             @RequestParam(required = false) Long memberId,
echo             @RequestParam Long waiterId) {
echo.
echo         Order order = posService.createOrder(tableId, memberId, waiterId);
echo         return ResponseEntity.ok(order);
echo     }
echo.
echo     @PostMapping("/orders/{orderId}/items")
echo     @PreAuthorize("hasAnyRole('WAITER', 'BARTENDER', 'ADMIN', 'MANAGER')")
echo     @Operation(summary = "Agregar item a orden", description = "Agrega un producto a una orden existente")
echo     public ResponseEntity<?> addItemToOrder(
echo             @PathVariable Long orderId,
echo             @RequestParam String barcode,
echo             @RequestParam Integer quantity) {
echo.
echo         return ResponseEntity.ok(posService.addItemToOrder(orderId, barcode, quantity));
echo     }
echo.
echo     @PostMapping("/orders/{orderId}/pay")
echo     @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN', 'MANAGER')")
echo     @Operation(summary = "Procesar pago", description = "Procesa el pago de una orden")
echo     public ResponseEntity<Order> processPayment(
echo             @PathVariable Long orderId,
echo             @RequestParam String paymentMethod,
echo             @RequestParam BigDecimal amount,
echo             @RequestParam(required = false) Long memberId) {
echo.
echo         Order order = posService.processPayment(orderId, paymentMethod, amount, memberId);
echo         return ResponseEntity.ok(order);
echo     }
echo.
echo     @GetMapping("/orders/active")
echo     @PreAuthorize("hasAnyRole('WAITER', 'BARTENDER', 'ADMIN', 'MANAGER')")
echo     @Operation(summary = "Obtener ordenes activas", description = "Obtiene todas las ordenes activas")
echo     public ResponseEntity<List<Order>> getActiveOrders() {
echo         return ResponseEntity.ok(posService.getActiveOrders());
echo     }
echo.
echo     @GetMapping("/orders/{orderId}")
echo     @PreAuthorize("hasAnyRole('WAITER', 'BARTENDER', 'ADMIN', 'MANAGER', 'CASHIER')")
echo     @Operation(summary = "Obtener orden por ID", description = "Obtiene los detalles de una orden especifica")
echo     public ResponseEntity<Order> getOrderById(@PathVariable Long orderId) {
echo         return ResponseEntity.ok(posService.getActiveOrders().stream()
echo             .filter(order -> order.getId().equals(orderId))
echo             .findFirst()
echo             .orElseThrow(() -> new RuntimeException("Orden no encontrada")));
echo     }
echo.
echo     @PostMapping("/members/validate-qr")
echo     @PreAuthorize("hasAnyRole('WAITER', 'ADMIN', 'MANAGER', 'CASHIER')")
echo     @Operation(summary = "Validar miembro por QR", description = "Valida un miembro usando su codigo QR")
echo     public ResponseEntity<?> validateMemberByQR(@RequestParam String qrData) {
echo         return ResponseEntity.ok(posService.validateMemberByQR(qrData));
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\controller\POSController.java"
goto :EOF

:CREATE_CONTROLLER_MEMBER
echo Creando MemberController.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\controller\MemberController.java"
(
echo package com.barvip.controller;
echo.
echo import com.barvip.model.Member;
echo import com.barvip.service.MemberService;
echo import io.swagger.v3.oas.annotations.Operation;
echo import io.swagger.v3.oas.annotations.tags.Tag;
echo import lombok.RequiredArgsConstructor;
echo import org.springframework.http.ResponseEntity;
echo import org.springframework.security.access.prepost.PreAuthorize;
echo import org.springframework.web.bind.annotation.*;
echo.
echo import java.util.List;
echo.
echo @RestController
echo @RequestMapping("/api/members")
echo @RequiredArgsConstructor
echo @Tag(name = "Miembros", description = "Endpoints para gestion de miembros VIP")
echo public class MemberController {
echo.
echo     private final MemberService memberService;
echo.
echo     @GetMapping
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CASHIER')")
echo     @Operation(summary = "Obtener todos los miembros", description = "Obtiene la lista completa de miembros")
echo     public ResponseEntity<List<Member>> getAllMembers() {
echo         return ResponseEntity.ok(memberService.getAllMembers());
echo     }
echo.
echo     @GetMapping("/active")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CASHIER', 'WAITER')")
echo     @Operation(summary = "Obtener miembros activos", description = "Obtiene solo los miembros activos")
echo     public ResponseEntity<List<Member>> getActiveMembers() {
echo         return ResponseEntity.ok(memberService.getActiveMembers());
echo     }
echo.
echo     @GetMapping("/{id}")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CASHIER', 'WAITER')")
echo     @Operation(summary = "Obtener miembro por ID", description = "Obtiene los detalles de un miembro especifico")
echo     public ResponseEntity<Member> getMemberById(@PathVariable Long id) {
echo         return ResponseEntity.ok(memberService.getMemberById(id));
echo     }
echo.
echo     @PostMapping
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
echo     @Operation(summary = "Crear nuevo miembro", description = "Crea un nuevo miembro VIP")
echo     public ResponseEntity<Member> createMember(@RequestBody Member member) {
echo         return ResponseEntity.ok(memberService.createMember(member));
echo     }
echo.
echo     @PutMapping("/{id}")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
echo     @Operation(summary = "Actualizar miembro", description = "Actualiza la informacion de un miembro")
echo     public ResponseEntity<Member> updateMember(@PathVariable Long id, @RequestBody Member member) {
echo         member.setId(id);
echo         return ResponseEntity.ok(memberService.updateMember(member));
echo     }
echo.
echo     @DeleteMapping("/{id}")
echo     @PreAuthorize("hasRole('ADMIN')")
echo     @Operation(summary = "Eliminar miembro", description = "Elimina un miembro (desactiva)")
echo     public ResponseEntity<?> deleteMember(@PathVariable Long id) {
echo         memberService.deleteMember(id);
echo         return ResponseEntity.ok("Miembro eliminado exitosamente");
echo     }
echo.
echo     @GetMapping("/code/{memberCode}")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CASHIER', 'WAITER')")
echo     @Operation(summary = "Buscar miembro por codigo", description = "Busca un miembro por su codigo de miembro")
echo     public ResponseEntity<Member> getMemberByCode(@PathVariable String memberCode) {
echo         return ResponseEntity.ok(memberService.getMemberByCode(memberCode));
echo     }
echo.
echo     @PostMapping("/{id}/generate-qr")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
echo     @Operation(summary = "Generar QR para miembro", description = "Genera o regenera el codigo QR de un miembro")
echo     public ResponseEntity<?> generateQRCode(@PathVariable Long id) {
echo         return ResponseEntity.ok(memberService.generateMemberQRCode(id));
echo     }
echo.
echo     @PostMapping("/{id}/add-points")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CASHIER')")
echo     @Operation(summary = "Agregar puntos a miembro", description = "Agrega puntos de fidelidad a un miembro")
echo     public ResponseEntity<Member> addPoints(@PathVariable Long id, @RequestParam Integer points) {
echo         return ResponseEntity.ok(memberService.addPoints(id, points));
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\controller\MemberController.java"
goto :EOF

:CREATE_CONTROLLER_INVENTORY
echo Creando InventoryController.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\controller\InventoryController.java"
(
echo package com.barvip.controller;
echo.
echo import com.barvip.model.Product;
echo import com.barvip.service.InventoryService;
echo import io.swagger.v3.oas.annotations.Operation;
echo import io.swagger.v3.oas.annotations.tags.Tag;
echo import lombok.RequiredArgsConstructor;
echo import org.springframework.http.ResponseEntity;
echo import org.springframework.security.access.prepost.PreAuthorize;
echo import org.springframework.web.bind.annotation.*;
echo.
echo import java.util.List;
echo.
echo @RestController
echo @RequestMapping("/api/inventory")
echo @RequiredArgsConstructor
echo @Tag(name = "Inventario", description = "Endpoints para gestion de inventario")
echo public class InventoryController {
echo.
echo     private final InventoryService inventoryService;
echo.
echo     @GetMapping("/products")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'INVENTORY', 'WAITER', 'BARTENDER')")
echo     @Operation(summary = "Obtener todos los productos", description = "Obtiene la lista completa de productos")
echo     public ResponseEntity<List<Product>> getAllProducts() {
echo         return ResponseEntity.ok(inventoryService.getAllActiveProducts());
echo     }
echo.
echo     @GetMapping("/products/low-stock")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'INVENTORY')")
echo     @Operation(summary = "Productos con stock bajo", description = "Obtiene productos con stock por debajo del minimo")
echo     public ResponseEntity<List<Product>> getLowStockProducts() {
echo         return ResponseEntity.ok(inventoryService.getLowStockProducts());
echo     }
echo.
echo     @PostMapping("/products")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'INVENTORY')")
echo     @Operation(summary = "Crear nuevo producto", description = "Crea un nuevo producto en el inventario")
echo     public ResponseEntity<Product> createProduct(@RequestBody Product product) {
echo         return ResponseEntity.ok(inventoryService.addNewProduct(product));
echo     }
echo.
echo     @PutMapping("/products/{productId}/stock")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'INVENTORY')")
echo     @Operation(summary = "Actualizar stock", description = "Actualiza el stock de un producto")
echo     public ResponseEntity<?> updateStock(
echo             @PathVariable Long productId,
echo             @RequestParam Integer quantity,
echo             @RequestParam String movementType,
echo             @RequestParam String reference) {
echo.
echo         inventoryService.updateStock(productId, quantity, movementType, reference);
echo         return ResponseEntity.ok("Stock actualizado exitosamente");
echo     }
echo.
echo     @GetMapping("/products/search")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'INVENTORY', 'WAITER', 'BARTENDER')")
echo     @Operation(summary = "Buscar producto", description = "Busca productos por nombre o SKU")
echo     public ResponseEntity<List<Product>> searchProducts(@RequestParam String query) {
echo         // Implementacion simple - en produccion usar repositorio con busqueda
echo         List<Product> allProducts = inventoryService.getAllActiveProducts();
echo         List<Product> filtered = allProducts.stream()
echo             .filter(p -> p.getName().toLowerCase().contains(query.toLowerCase()) ||
echo                          p.getSku().toLowerCase().contains(query.toLowerCase()))
echo             .toList();
echo         return ResponseEntity.ok(filtered);
echo     }
echo.
echo     @GetMapping("/products/barcode/{barcode}")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'INVENTORY', 'WAITER', 'BARTENDER', 'CASHIER')")
echo     @Operation(summary = "Buscar producto por codigo de barras", description = "Busca un producto por su codigo de barras")
echo     public ResponseEntity<Product> getProductByBarcode(@PathVariable String barcode) {
echo         // Esto deberia ir en un servicio separado
echo         return ResponseEntity.ok(inventoryService.getAllActiveProducts().stream()
echo             .filter(p -> barcode.equals(p.getBarcode()))
echo             .findFirst()
echo             .orElseThrow(() -> new RuntimeException("Producto no encontrado")));
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\controller\InventoryController.java"
goto :EOF

:CREATE_CONTROLLER_REPORT
echo Creando ReportController.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\controller\ReportController.java"
(
echo package com.barvip.controller;
echo.
echo import com.barvip.dto.*;
echo import com.barvip.service.ReportService;
echo import io.swagger.v3.oas.annotations.Operation;
echo import io.swagger.v3.oas.annotations.tags.Tag;
echo import lombok.RequiredArgsConstructor;
echo import org.springframework.format.annotation.DateTimeFormat;
echo import org.springframework.http.ResponseEntity;
echo import org.springframework.security.access.prepost.PreAuthorize;
echo import org.springframework.web.bind.annotation.*;
echo.
echo import java.time.LocalDate;
echo.
echo @RestController
echo @RequestMapping("/api/reports")
echo @RequiredArgsConstructor
echo @Tag(name = "Reportes", description = "Endpoints para generacion de reportes")
echo public class ReportController {
echo.
echo     private final ReportService reportService;
echo.
echo     @GetMapping("/sales")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
echo     @Operation(summary = "Reporte de ventas", description = "Genera reporte de ventas por periodo")
echo     public ResponseEntity<SalesReportDTO> getSalesReport(
echo             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
echo             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
echo.
echo         return ResponseEntity.ok(reportService.generateSalesReport(startDate, endDate));
echo     }
echo.
echo     @GetMapping("/inventory")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'INVENTORY')")
echo     @Operation(summary = "Reporte de inventario", description = "Genera reporte completo del inventario")
echo     public ResponseEntity<InventoryReportDTO> getInventoryReport() {
echo         return ResponseEntity.ok(reportService.generateInventoryReport());
echo     }
echo.
echo     @GetMapping("/members")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
echo     @Operation(summary = "Reporte de miembros", description = "Genera reporte de miembros VIP")
echo     public ResponseEntity<MemberReportDTO> getMemberReport() {
echo         return ResponseEntity.ok(reportService.generateMemberReport());
echo     }
echo.
echo     @GetMapping("/dashboard")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
echo     @Operation(summary = "Estadisticas del dashboard", description = "Obtiene estadisticas para el dashboard")
echo     public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
echo         return ResponseEntity.ok(reportService.getDashboardStats());
echo     }
echo.
echo     @GetMapping("/today")
echo     @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CASHIER')")
echo     @Operation(summary = "Reporte del dia", description = "Genera reporte de ventas del dia actual")
echo     public ResponseEntity<SalesReportDTO> getTodayReport() {
echo         LocalDate today = LocalDate.now();
echo         return ResponseEntity.ok(reportService.generateSalesReport(today, today));
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\controller\ReportController.java"
goto :EOF

:CREATE_CONFIG_SECURITY
echo Creando SecurityConfig.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\config\SecurityConfig.java"
(
echo package com.barvip.config;
echo.
echo import com.barvip.security.JwtAuthenticationEntryPoint;
echo import com.barvip.security.JwtAuthenticationFilter;
echo import lombok.RequiredArgsConstructor;
echo import org.springframework.context.annotation.Bean;
echo import org.springframework.context.annotation.Configuration;
echo import org.springframework.security.authentication.AuthenticationManager;
echo import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
echo import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
echo import org.springframework.security.config.annotation.web.builders.HttpSecurity;
echo import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
echo import org.springframework.security.config.http.SessionCreationPolicy;
echo import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
echo import org.springframework.security.crypto.password.PasswordEncoder;
echo import org.springframework.security.web.SecurityFilterChain;
echo import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
echo import org.springframework.web.cors.CorsConfiguration;
echo import org.springframework.web.cors.CorsConfigurationSource;
echo import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
echo.
echo import java.util.Arrays;
echo.
echo @Configuration
echo @EnableWebSecurity
echo @EnableMethodSecurity
echo @RequiredArgsConstructor
echo public class SecurityConfig {
echo.
echo     private final JwtAuthenticationEntryPoint unauthorizedHandler;
echo.
echo     @Bean
echo     public JwtAuthenticationFilter jwtAuthenticationFilter() {
echo         return new JwtAuthenticationFilter();
echo     }
echo.
echo     @Bean
echo     public PasswordEncoder passwordEncoder() {
echo         return new BCryptPasswordEncoder();
echo     }
echo.
echo     @Bean
echo     public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
echo         return authConfig.getAuthenticationManager();
echo     }
echo.
echo     @Bean
echo     public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
echo         http
echo             .cors().configurationSource(corsConfigurationSource()).and()
echo             .csrf().disable()
echo             .exceptionHandling().authenticationEntryPoint(unauthorizedHandler).and()
echo             .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
echo             .authorizeHttpRequests()
echo             .requestMatchers("/api/auth/**").permitAll()
echo             .requestMatchers("/swagger-ui/**").permitAll()
echo             .requestMatchers("/v3/api-docs/**").permitAll()
echo             .requestMatchers("/api/public/**").permitAll()
echo             .anyRequest().authenticated();
echo.
echo         http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
echo.
echo         return http.build();
echo     }
echo.
echo     @Bean
echo     public CorsConfigurationSource corsConfigurationSource() {
echo         CorsConfiguration configuration = new CorsConfiguration();
echo         configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:4200", "http://localhost:8080"));
echo         configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
echo         configuration.setAllowedHeaders(Arrays.asList("*"));
echo         configuration.setAllowCredentials(true);
echo.
echo         UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
echo         source.registerCorsConfiguration("/**", configuration);
echo         return source;
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\config\SecurityConfig.java"
goto :EOF

:CREATE_JWT_PROVIDER
echo Creando JwtTokenProvider.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\security\JwtTokenProvider.java"
(
echo package com.barvip.security;
echo.
echo import io.jsonwebtoken.*;
echo import io.jsonwebtoken.security.Keys;
echo import org.springframework.beans.factory.annotation.Value;
echo import org.springframework.security.core.Authentication;
echo import org.springframework.security.core.GrantedAuthority;
echo import org.springframework.stereotype.Component;
echo.
echo import java.security.Key;
echo import java.util.Date;
echo import java.util.List;
echo import java.util.stream.Collectors;
echo.
echo @Component
echo public class JwtTokenProvider {
echo.
echo     @Value("${app.jwt.secret}")
echo     private String jwtSecret;
echo.
echo     @Value("${app.jwt.expiration}")
echo     private int jwtExpiration;
echo.
echo     private Key getSigningKey() {
echo         return Keys.hmacShaKeyFor(jwtSecret.getBytes());
echo     }
echo.
echo     public String generateToken(Authentication authentication) {
echo         String username = authentication.getName();
echo         Date now = new Date();
echo         Date expiryDate = new Date(now.getTime() + jwtExpiration);
echo.
echo         List<String> roles = authentication.getAuthorities().stream()
echo             .map(GrantedAuthority::getAuthority)
echo             .collect(Collectors.toList());
echo.
echo         return Jwts.builder()
echo             .setSubject(username)
echo             .claim("roles", roles)
echo             .setIssuedAt(now)
echo             .setExpiration(expiryDate)
echo             .signWith(getSigningKey(), SignatureAlgorithm.HS512)
echo             .compact();
echo     }
echo.
echo     public String getUsernameFromToken(String token) {
echo         Claims claims = Jwts.parserBuilder()
echo             .setSigningKey(getSigningKey())
echo             .build()
echo             .parseClaimsJws(token)
echo             .getBody();
echo.
echo         return claims.getSubject();
echo     }
echo.
echo     public boolean validateToken(String token) {
echo         try {
echo             Jwts.parserBuilder()
echo                 .setSigningKey(getSigningKey())
echo                 .build()
echo                 .parseClaimsJws(token);
echo             return true;
echo         } catch (Exception ex) {
echo             return false;
echo         }
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\security\JwtTokenProvider.java"
goto :EOF

:CREATE_JWT_FILTER
echo Creando JwtAuthenticationFilter.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\security\JwtAuthenticationFilter.java"
(
echo package com.barvip.security;
echo.
echo import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
echo import org.springframework.security.core.context.SecurityContextHolder;
echo import org.springframework.security.core.userdetails.UserDetails;
echo import org.springframework.security.core.userdetails.UserDetailsService;
echo import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
echo import org.springframework.stereotype.Component;
echo import org.springframework.util.StringUtils;
echo import org.springframework.web.filter.OncePerRequestFilter;
echo.
echo import javax.servlet.FilterChain;
echo import javax.servlet.ServletException;
echo import javax.servlet.http.HttpServletRequest;
echo import javax.servlet.http.HttpServletResponse;
echo import java.io.IOException;
echo.
echo @Component
echo public class JwtAuthenticationFilter extends OncePerRequestFilter {
echo.
echo     private final JwtTokenProvider tokenProvider;
echo     private final UserDetailsService userDetailsService;
echo.
echo     public JwtAuthenticationFilter(JwtTokenProvider tokenProvider,
echo                                   UserDetailsService userDetailsService) {
echo         this.tokenProvider = tokenProvider;
echo         this.userDetailsService = userDetailsService;
echo     }
echo.
echo     @Override
echo     protected void doFilterInternal(HttpServletRequest request,
echo                                    HttpServletResponse response,
echo                                    FilterChain filterChain)
echo             throws ServletException, IOException {
echo.
echo         try {
echo             String jwt = getJwtFromRequest(request);
echo.
echo             if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
echo                 String username = tokenProvider.getUsernameFromToken(jwt);
echo.
echo                 UserDetails userDetails = userDetailsService.loadUserByUsername(username);
echo                 UsernamePasswordAuthenticationToken authentication =
echo                     new UsernamePasswordAuthenticationToken(
echo                         userDetails, null, userDetails.getAuthorities());
echo                 authentication.setDetails(new WebAuthenticationDetailsSource()
echo                     .buildDetails(request));
echo.
echo                 SecurityContextHolder.getContext().setAuthentication(authentication);
echo             }
echo         } catch (Exception ex) {
echo             logger.error("No se pudo establecer la autenticacion: " + ex.getMessage());
echo         }
echo.
echo         filterChain.doFilter(request, response);
echo     }
echo.
echo     private String getJwtFromRequest(HttpServletRequest request) {
echo         String bearerToken = request.getHeader("Authorization");
echo         if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
echo             return bearerToken.substring(7);
echo         }
echo         return null;
echo     }
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\security\JwtAuthenticationFilter.java"
goto :EOF

:CREATE_DTO_LOGIN
echo Creando DTOs de Login...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\LoginRequest.java"
(
echo package com.barvip.dto;
echo.
echo import lombok.Data;
echo import javax.validation.constraints.NotBlank;
echo.
echo @Data
echo public class LoginRequest {
echo     @NotBlank
echo     private String username;
echo.
echo     @NotBlank
echo     private String password;
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\LoginRequest.java"

type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\LoginResponse.java"
(
echo package com.barvip.dto;
echo.
echo import lombok.Builder;
echo import lombok.Data;
echo.
echo @Data
echo @Builder
echo public class LoginResponse {
echo     private String accessToken;
echo     private String tokenType;
echo     private String username;
echo     private String message;
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\LoginResponse.java"
goto :EOF

:CREATE_DTO_REPORTS
echo Creando DTOs de Reportes...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\SalesReportDTO.java"
(
echo package com.barvip.dto;
echo.
echo import lombok.Data;
echo import java.math.BigDecimal;
echo import java.time.LocalDate;
echo import java.util.List;
echo import java.util.Map;
echo.
echo @Data
echo public class SalesReportDTO {
echo     private LocalDate startDate;
echo     private LocalDate endDate;
echo     private BigDecimal totalSales;
echo     private BigDecimal totalTax;
echo     private Integer totalOrders;
echo     private Integer totalItems;
echo     private Map<Integer, BigDecimal> salesByHour;
echo     private Map<String, BigDecimal> salesByTable;
echo     private List<ProductSalesDTO> topProducts;
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\SalesReportDTO.java"

type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\ProductSalesDTO.java"
(
echo package com.barvip.dto;
echo.
echo import lombok.Builder;
echo import lombok.Data;
echo import java.math.BigDecimal;
echo.
echo @Data
echo @Builder
echo public class ProductSalesDTO {
echo     private String productName;
echo     private Integer quantitySold;
echo     private BigDecimal totalRevenue;
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\ProductSalesDTO.java"

type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\InventoryReportDTO.java"
(
echo package com.barvip.dto;
echo.
echo import com.barvip.model.Product;
echo import lombok.Data;
echo import java.math.BigDecimal;
echo import java.util.List;
echo.
echo @Data
echo public class InventoryReportDTO {
echo     private BigDecimal totalInventoryValue;
echo     private Integer totalProducts;
echo     private List<Product> lowStockProducts;
echo     private List<Product> outOfStockProducts;
echo     private List<Product> mostValuableProducts;
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\InventoryReportDTO.java"

type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\MemberReportDTO.java"
(
echo package com.barvip.dto;
echo.
echo import com.barvip.model.Member;
echo import lombok.Data;
echo import java.util.List;
echo import java.util.Map;
echo.
echo @Data
echo public class MemberReportDTO {
echo     private Long totalMembers;
echo     private Long activeMembers;
echo     private Map<String, Long> membersByType;
echo     private List<Member> topMembersByPoints;
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\MemberReportDTO.java"

type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\DashboardStatsDTO.java"
(
echo package com.barvip.dto;
echo.
echo import lombok.Data;
echo import java.math.BigDecimal;
echo.
echo @Data
echo public class DashboardStatsDTO {
echo     private BigDecimal todaySales;
echo     private Integer todayOrders;
echo     private Integer activeOrders;
echo     private Integer occupiedTables;
echo     private Integer lowStockProducts;
echo     private Long totalMembers;
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\dto\DashboardStatsDTO.java"
goto :EOF

:CREATE_REPOSITORY_MEMBER
echo Creando MemberRepository.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\repository\MemberRepository.java"
(
echo package com.barvip.repository;
echo.
echo import com.barvip.model.Member;
echo import org.springframework.data.jpa.repository.JpaRepository;
echo import org.springframework.stereotype.Repository;
echo import java.util.List;
echo import java.util.Optional;
echo.
echo @Repository
echo public interface MemberRepository extends JpaRepository<Member, Long> {
echo     Optional<Member> findByMemberCode(String memberCode);
echo     List<Member> findByIsActiveTrue();
echo     List<Member> findByMembershipType(Member.MembershipType type);
echo     long countByIsActiveTrue();
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\repository\MemberRepository.java"
goto :EOF

:CREATE_REPOSITORY_PRODUCT
echo Creando ProductRepository.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\repository\ProductRepository.java"
(
echo package com.barvip.repository;
echo.
echo import com.barvip.model.Product;
echo import org.springframework.data.jpa.repository.JpaRepository;
echo import org.springframework.stereotype.Repository;
echo import java.util.List;
echo import java.util.Optional;
echo.
echo @Repository
echo public interface ProductRepository extends JpaRepository<Product, Long> {
echo     Optional<Product> findByBarcode(String barcode);
echo     Optional<Product> findBySku(String sku);
echo     List<Product> findByIsActiveTrue();
echo     List<Product> findByStockLessThanEqualAndIsActiveTrue(Integer stock);
echo     List<Product> findByCategory(Product.ProductCategory category);
echo     long countByIsActiveTrue();
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\repository\ProductRepository.java"
goto :EOF

:CREATE_REPOSITORY_ORDER
echo Creando OrderRepository.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\repository\OrderRepository.java"
(
echo package com.barvip.repository;
echo.
echo import com.barvip.model.Order;
echo import org.springframework.data.jpa.repository.JpaRepository;
echo import org.springframework.stereotype.Repository;
echo import java.time.LocalDateTime;
echo import java.util.List;
echo.
echo @Repository
echo public interface OrderRepository extends JpaRepository<Order, Long> {
echo     List<Order> findByStatus(Order.OrderStatus status);
echo     List<Order> findByStatusNot(Order.OrderStatus status);
echo     List<Order> findByStatusAndClosedAtBetween(Order.OrderStatus status, LocalDateTime start, LocalDateTime end);
echo     List<Order> findByTableId(Long tableId);
echo     List<Order> findByMemberId(Long memberId);
echo     long countByStatus(Order.OrderStatus status);
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\repository\OrderRepository.java"
goto :EOF

:CREATE_REPOSITORY_USER
echo Creando UserRepository.java...
type nul > "%BASE_PATH%\backend\src\main\java\com\barvip\repository\UserRepository.java"
(
echo package com.barvip.repository;
echo.
echo import com.barvip.model.User;
echo import org.springframework.data.jpa.repository.JpaRepository;
echo import org.springframework.stereotype.Repository;
echo import java.util.Optional;
echo.
echo @Repository
echo public interface UserRepository extends JpaRepository<User, Long> {
echo     Optional<User> findByUsername(String username);
echo     Optional<User> findByEmail(String email);
echo     boolean existsByUsername(String username);
echo     boolean existsByEmail(String email);
echo }
) > "%BASE_PATH%\backend\src\main\java\com\barvip\repository\UserRepository.java"
goto :EOF

:CREATE_DATABASE_SCRIPT
echo Creando script de base de datos...
type nul > "%BASE_PATH%\database\init_database.sql"
(
echo -- ============================================
echo -- BAR VIP SYSTEM - INICIALIZACION DE BASE DE DATOS
echo -- ============================================
echo.
echo -- 1. Crear usuario si no existe
echo DO
echo $$BEGIN
echo   IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'barvip_user') THEN
echo     CREATE USER barvip_user WITH PASSWORD 'barvip123';
echo   END IF;
echo END$$;
echo.
echo -- 2. Crear base de datos si no existe
echo SELECT 'CREATE DATABASE barvip_db'
echo WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'barvip_db')\gexec
echo.
echo -- 3. Conceder privilegios
echo GRANT ALL PRIVILEGES ON DATABASE barvip_db TO barvip_user;
echo.
echo -- 4. Conectar a la base de datos
echo \c barvip_db;
echo.
echo -- 5. Crear extensiones
echo CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
echo.
echo -- ============================================
echo -- TABLAS PRINCIPALES
echo -- ============================================
echo.
echo -- Tabla de usuarios
echo CREATE TABLE IF NOT EXISTS users (
echo     id BIGSERIAL PRIMARY KEY,
echo     username VARCHAR(50) UNIQUE NOT NULL,
echo     password VARCHAR(100) NOT NULL,
echo     email VARCHAR(100) UNIQUE NOT NULL,
echo     first_name VARCHAR(50),
echo     last_name VARCHAR(50),
echo     phone VARCHAR(20),
echo     enabled BOOLEAN DEFAULT TRUE,
echo     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
echo     last_login TIMESTAMP
echo );
echo.
echo -- Tabla de roles
echo CREATE TABLE IF NOT EXISTS roles (
echo     id BIGSERIAL PRIMARY KEY,
echo     name VARCHAR(50) UNIQUE NOT NULL,
echo     description VARCHAR(255)
echo );
echo.
echo -- Tabla de permisos
echo CREATE TABLE IF NOT EXISTS role_permissions (
echo     role_id BIGINT,
echo     permission VARCHAR(100),
echo     PRIMARY KEY (role_id, permission)
echo );
echo.
echo -- Tabla de relacion usuario-rol
echo CREATE TABLE IF NOT EXISTS user_roles (
echo     user_id BIGINT,
echo     role_id BIGINT,
echo     PRIMARY KEY (user_id, role_id)
echo );
echo.
echo -- Tabla de miembros
echo CREATE TABLE IF NOT EXISTS members (
echo     id BIGSERIAL PRIMARY KEY,
echo     member_code VARCHAR(20) UNIQUE NOT NULL,
echo     first_name VARCHAR(50) NOT NULL,
echo     last_name VARCHAR(50) NOT NULL,
echo     email VARCHAR(100) UNIQUE,
echo     phone VARCHAR(20),
echo     membership_start DATE NOT NULL,
echo     membership_end DATE,
echo     membership_type VARCHAR(20),
echo     qr_code_path VARCHAR(255),
echo     credit_limit DECIMAL(10,2) DEFAULT 0,
echo     current_balance DECIMAL(10,2) DEFAULT 0,
echo     points INTEGER DEFAULT 0,
echo     is_active BOOLEAN DEFAULT TRUE,
echo     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
echo     updated_at TIMESTAMP
echo );
echo.
echo -- Tabla de productos
echo CREATE TABLE IF NOT EXISTS products (
echo     id BIGSERIAL PRIMARY KEY,
echo     sku VARCHAR(50) UNIQUE NOT NULL,
echo     name VARCHAR(100) NOT NULL,
echo     description TEXT,
echo     category VARCHAR(50),
echo     price DECIMAL(10,2) NOT NULL,
echo     cost DECIMAL(10,2),
echo     stock INTEGER NOT NULL DEFAULT 0,
echo     min_stock INTEGER DEFAULT 10,
echo     barcode VARCHAR(100) UNIQUE,
echo     barcode_image_path VARCHAR(255),
echo     image_url VARCHAR(255),
echo     is_active BOOLEAN DEFAULT TRUE,
echo     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
echo     last_updated TIMESTAMP
echo );
echo.
echo -- Tabla de mesas
echo CREATE TABLE IF NOT EXISTS tables (
echo     id BIGSERIAL PRIMARY KEY,
echo     table_number VARCHAR(10) UNIQUE NOT NULL,
echo     location VARCHAR(100),
echo     capacity INTEGER DEFAULT 4,
echo     status VARCHAR(20) DEFAULT 'AVAILABLE'
echo );
echo.
echo -- Tabla de ordenes
echo CREATE TABLE IF NOT EXISTS orders (
echo     id BIGSERIAL PRIMARY KEY,
echo     order_number VARCHAR(50) UNIQUE NOT NULL,
echo     table_id BIGINT,
echo     member_id BIGINT,
echo     waiter_id BIGINT,
echo     status VARCHAR(20) DEFAULT 'OPEN',
echo     subtotal DECIMAL(10,2) NOT NULL DEFAULT 0,
echo     tax DECIMAL(10,2) DEFAULT 0,
echo     total DECIMAL(10,2) NOT NULL DEFAULT 0,
echo     notes TEXT,
echo     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
echo     closed_at TIMESTAMP
echo );
echo.
echo -- Tabla de items de orden
echo CREATE TABLE IF NOT EXISTS order_items (
echo     id BIGSERIAL PRIMARY KEY,
echo     order_id BIGINT,
echo     product_id BIGINT,
echo     quantity INTEGER NOT NULL,
echo     unit_price DECIMAL(10,2) NOT NULL,
echo     total_price DECIMAL(10,2) NOT NULL
echo );
echo.
echo -- Tabla de movimientos de inventario
echo CREATE TABLE IF NOT EXISTS inventory_movements (
echo     id BIGSERIAL PRIMARY KEY,
echo     product_id BIGINT,
echo     movement_type VARCHAR(50),
echo     quantity INTEGER NOT NULL,
echo     previous_stock INTEGER,
echo     new_stock INTEGER,
echo     reference VARCHAR(100),
echo     movement_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
echo );
echo.
echo -- ============================================
echo -- CLAVES FORANEAS
echo -- ============================================
echo.
echo ALTER TABLE user_roles
echo ADD CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
echo ADD CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE;
echo.
echo ALTER TABLE role_permissions
echo ADD CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE;
echo.
echo ALTER TABLE orders
echo ADD CONSTRAINT fk_orders_table FOREIGN KEY (table_id) REFERENCES tables(id),
echo ADD CONSTRAINT fk_orders_member FOREIGN KEY (member_id) REFERENCES members(id),
echo ADD CONSTRAINT fk_orders_waiter FOREIGN KEY (waiter_id) REFERENCES users(id);
echo.
echo ALTER TABLE order_items
echo ADD CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
echo ADD CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products(id);
echo.
echo ALTER TABLE inventory_movements
echo ADD CONSTRAINT fk_inventory_movements_product FOREIGN KEY (product_id) REFERENCES products(id);
echo.
echo -- ============================================
echo -- DATOS INICIALES
echo -- ============================================
echo.
echo -- Insertar roles base
echo INSERT INTO roles (name, description) VALUES
echo ('ROLE_ADMIN', 'Administrador completo del sistema'),
echo ('ROLE_MANAGER', 'Gerente con acceso a reportes y configuracion'),
echo ('ROLE_WAITER', 'Mesero puede tomar ordenes'),
echo ('ROLE_BARTENDER', 'Bartender prepara bebidas'),
echo ('ROLE_CASHIER', 'Cajero procesa pagos'),
echo ('ROLE_INVENTORY', 'Encargado de inventario')
echo ON CONFLICT (name) DO NOTHING;
echo.
echo -- Insertar permisos para admin
echo INSERT INTO role_permissions (role_id, permission)
echo SELECT id, 'ALL_PERMISSIONS' FROM roles WHERE name = 'ROLE_ADMIN'
echo ON CONFLICT DO NOTHING;
echo.
echo -- Insertar usuario administrador (password: admin123)
echo INSERT INTO users (username, password, email, first_name, last_name, enabled)
echo VALUES ('admin', '\$2a\$10\$N.zmdr9k7uOCQb376NoUnuTJ8iK6/9gM8L1nCjYJ7p4O9V5VcDz1O',
echo         'admin@barvip.com', 'Admin', 'Sistema', true)
echo ON CONFLICT (username) DO NOTHING;
echo.
echo -- Asignar rol admin al usuario admin
echo INSERT INTO user_roles (user_id, role_id)
echo SELECT u.id, r.id
echo FROM users u, roles r
echo WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN'
echo ON CONFLICT DO NOTHING;
echo.
echo -- Insertar mesas de ejemplo
echo INSERT INTO tables (table_number, location, capacity, status) VALUES
echo ('M1', 'Terraza', 4, 'AVAILABLE'),
echo ('M2', 'Terraza', 4, 'AVAILABLE'),
echo ('M3', 'Interior', 6, 'AVAILABLE'),
echo ('M4', 'Interior', 6, 'AVAILABLE'),
echo ('M5', 'VIP', 8, 'AVAILABLE'),
echo ('M6', 'VIP', 10, 'AVAILABLE'),
echo ('B1', 'Barra', 2, 'AVAILABLE'),
echo ('B2', 'Barra', 2, 'AVAILABLE')
echo ON CONFLICT (table_number) DO NOTHING;
echo.
echo -- Insertar productos de ejemplo
echo INSERT INTO products (sku, name, description, category, price, cost, stock, min_stock, barcode) VALUES
echo ('CER-001', 'Corona Extra 355ml', 'Cerveza clara mexicana', 'CERVEZA', 45.00, 25.00, 100, 20, '7501055300109'),
echo ('CER-002', 'Heineken 330ml', 'Cerveza premium importada', 'CERVEZA', 55.00, 35.00, 80, 15, '8712000031274'),
echo ('CER-003', 'Modelo Especial 355ml', 'Cerveza tipo lager', 'CERVEZA', 48.00, 28.00, 120, 25, '7501055300110'),
echo ('WHI-001', 'Johnnie Walker Red Label', 'Whisky escoces blend', 'WHISKY', 180.00, 120.00, 25, 5, '5000267008130'),
echo ('WHI-002', 'Jack Daniels', 'Whisky americano', 'WHISKY', 200.00, 140.00, 20, 5, '012546431004'),
echo ('RON-001', 'Bacardi Superior', 'Ron blanco', 'RON', 160.00, 100.00, 30, 8, '049634060000'),
echo ('VOD-001', 'Absolut Vodka', 'Vodka sueco', 'VODKA', 190.00, 130.00, 18, 5, '7312040017070'),
echo ('COC-001', 'Margarita Clasica', 'Tequila, triple sec, jugo de limon', 'COCTEL', 120.00, 45.00, 0, 5, 'COC001001'),
echo ('COC-002', 'Mojito Cubano', 'Ron blanco, menta, lima, azucar', 'COCTEL', 110.00, 40.00, 0, 5, 'COC002001'),
echo ('BEB-001', 'Coca-Cola 500ml', 'Refresco de cola', 'BEBIDA_NO_ALCOHOLICA', 25.00, 10.00, 150, 30, '049000028904'),
echo ('BEB-002', 'Agua Mineral 500ml', 'Agua natural', 'BEBIDA_NO_ALCOHOLICA', 20.00, 8.00, 200, 50, '7501055300208'),
echo ('SNK-001', 'Papas Fritas Grandes', 'Papas fritas con sal', 'SNACK', 60.00, 25.00, 50, 10, 'SNK001001'),
echo ('SNK-002', 'Nachos con Queso', 'Totopos con queso fundido', 'SNACK', 85.00, 35.00, 40, 8, 'SNK002001')
echo ON CONFLICT (sku) DO NOTHING;
echo.
echo -- Insertar miembros VIP de ejemplo
echo INSERT INTO members (member_code, first_name, last_name, email, phone, membership_start,
echo                      membership_end, membership_type, credit_limit, current_balance, points, is_active) VALUES
echo ('VIP-0001', 'Carlos', 'Mendoza', 'carlos.mendoza@email.com', '555-123-4567', '2024-01-01', '2024-12-31', 'DIAMOND', 10000.00, 0.00, 2500, true),
echo ('VIP-0002', 'Ana', 'Garcia', 'ana.garcia@email.com', '555-234-5678', '2024-02-01', '2024-12-31', 'PLATINUM', 5000.00, 0.00, 1500, true),
echo ('VIP-0003', 'Luis', 'Rodriguez', 'luis.rodriguez@email.com', '555-345-6789', '2024-03-01', '2024-12-31', 'GOLD', 3000.00, 0.00, 800, true),
echo ('VIP-0004', 'Maria', 'Lopez', 'maria.lopez@email.com', '555-456-7890', '2024-01-15', '2024-12-31', 'SILVER', 2000.00, 0.00, 450, true)
echo ON CONFLICT (member_code) DO NOTHING;
echo.
echo -- Insertar usuarios adicionales
echo INSERT INTO users (username, password, email, first_name, last_name, enabled) VALUES
echo ('mesero1', '\$2a\$10\$N.zmdr9k7uOCQb376NoUnuTJ8iK6/9gM8L1nCjYJ7p4O9V5VcDz1O', 'mesero1@barvip.com', 'Juan', 'Perez', true),
echo ('bartender1', '\$2a\$10\$N.zmdr9k7uOCQb376NoUnuTJ8iK6/9gM8L1nCjYJ7p4O9V5VcDz1O', 'bartender1@barvip.com', 'Pedro', 'Gomez', true),
echo ('cajero1', '\$2a\$10\$N.zmdr9k7uOCQb376NoUnuTJ8iK6/9gM8L1nCjYJ7p4O9V5VcDz1O', 'cajero1@barvip.com', 'Laura', 'Sanchez', true)
echo ON CONFLICT (username) DO NOTHING;
echo.
echo -- Asignar roles a usuarios adicionales
echo INSERT INTO user_roles (user_id, role_id)
echo SELECT u.id, r.id FROM users u, roles r
echo WHERE u.username = 'mesero1' AND r.name = 'ROLE_WAITER'
echo ON CONFLICT DO NOTHING;
echo.
echo INSERT INTO user_roles (user_id, role_id)
echo SELECT u.id, r.id FROM users u, roles r
echo WHERE u.username = 'bartender1' AND r.name = 'ROLE_BARTENDER'
echo ON CONFLICT DO NOTHING;
echo.
echo INSERT INTO user_roles (user_id, role_id)
echo SELECT u.id, r.id FROM users u, roles r
echo WHERE u.username = 'cajero1' AND r.name = 'ROLE_CASHIER'
echo ON CONFLICT DO NOTHING;
echo.
echo -- ============================================
echo -- INDICES PARA MEJOR RENDIMIENTO
echo -- ============================================
echo.
echo CREATE INDEX idx_members_member_code ON members(member_code);
echo CREATE INDEX idx_members_is_active ON members(is_active);
echo CREATE INDEX idx_products_sku ON products(sku);
echo CREATE INDEX idx_products_barcode ON products(barcode);
echo CREATE INDEX idx_products_is_active ON products(is_active);
echo CREATE INDEX idx_orders_order_number ON orders(order_number);
echo CREATE INDEX idx_orders_status ON orders(status);
echo CREATE INDEX idx_orders_created_at ON orders(created_at);
echo CREATE INDEX idx_order_items_order_id ON order_items(order_id);
echo CREATE INDEX idx_inventory_product_id ON inventory_movements(product_id);
echo.
echo -- ============================================
echo -- FIN DE LA INICIALIZACION
echo -- ============================================
echo.
echo SELECT 'Base de datos BAR VIP inicializada exitosamente!' as message;
) > "%BASE_PATH%\database\init_database.sql"
goto :EOF

:CREATE_DATA_SCRIPT
echo Creando script de datos iniciales...
type nul > "%BASE_PATH%\backend\src\main\resources\data.sql"
(
echo -- Datos iniciales para Bar VIP System
echo.
echo -- Insertar roles si no existen
echo INSERT INTO roles (name, description)
echo SELECT 'ROLE_ADMIN', 'Administrador completo del sistema'
echo WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_ADMIN');
echo.
echo INSERT INTO roles (name, description)
echo SELECT 'ROLE_MANAGER', 'Gerente con acceso a reportes y configuracion'
echo WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_MANAGER');
echo.
echo INSERT INTO roles (name, description)
echo SELECT 'ROLE_WAITER', 'Mesero puede tomar ordenes'
echo WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_WAITER');
echo.
echo INSERT INTO roles (name, description)
echo SELECT 'ROLE_BARTENDER', 'Bartender prepara bebidas'
echo WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_BARTENDER');
echo.
echo INSERT INTO roles (name, description)
echo SELECT 'ROLE_CASHIER', 'Cajero procesa pagos'
echo WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_CASHIER');
echo.
echo INSERT INTO roles (name, description)
echo SELECT 'ROLE_INVENTORY', 'Encargado de inventario'
echo WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_INVENTORY');
echo.
echo -- Insertar usuario admin (password: admin123)
echo INSERT INTO users (username, password, email, first_name, last_name, enabled)
echo SELECT 'admin', '\$2a\$10\$N.zmdr9k7uOCQb376NoUnuTJ8iK6/9gM8L1nCjYJ7p4O9V5VcDz1O', 'admin@barvip.com', 'Admin', 'Sistema', true
echo WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');
echo.
echo -- Asignar rol admin
echo INSERT INTO user_roles (user_id, role_id)
echo SELECT u.id, r.id FROM users u, roles r
echo WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN'
echo AND NOT EXISTS (SELECT 1 FROM user_roles ur WHERE ur.user_id = u.id AND ur.role_id = r.id);
echo.
echo -- Insertar mesas
echo INSERT INTO tables (table_number, location, capacity, status)
echo SELECT 'M1', 'Terraza', 4, 'AVAILABLE'
echo WHERE NOT EXISTS (SELECT 1 FROM tables WHERE table_number = 'M1');
echo.
echo INSERT INTO tables (table_number, location, capacity, status)
echo SELECT 'M2', 'Terraza', 4, 'AVAILABLE'
echo WHERE NOT EXISTS (SELECT 1 FROM tables WHERE table_number = 'M2');
echo.
echo INSERT INTO tables (table_number, location, capacity, status)
echo SELECT 'M3', 'Interior', 6, 'AVAILABLE'
echo WHERE NOT EXISTS (SELECT 1 FROM tables WHERE table_number = 'M3');
echo.
echo INSERT INTO tables (table_number, location, capacity, status)
echo SELECT 'M4', 'Interior', 6, 'AVAILABLE'
echo WHERE NOT EXISTS (SELECT 1 FROM tables WHERE table_number = 'M4');
echo.
echo INSERT INTO tables (table_number, location, capacity, status)
echo SELECT 'M5', 'VIP', 8, 'AVAILABLE'
echo WHERE NOT EXISTS (SELECT 1 FROM tables WHERE table_number = 'M5');
echo.
echo INSERT INTO tables (table_number, location, capacity, status)
echo SELECT 'M6', 'VIP', 10, 'AVAILABLE'
echo WHERE NOT EXISTS (SELECT 1 FROM tables WHERE table_number = 'M6');
echo.
echo -- Insertar productos de muestra
echo INSERT INTO products (sku, name, description, category, price, cost, stock, min_stock, barcode, is_active)
echo SELECT 'CER-001', 'Corona Extra 355ml', 'Cerveza clara mexicana', 'CERVEZA', 45.00, 25.00, 100, 20, '7501055300109', true
echo WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'CER-001');
echo.
echo INSERT INTO products (sku, name, description, category, price, cost, stock, min_stock, barcode, is_active)
echo SELECT 'CER-002', 'Heineken 330ml', 'Cerveza premium importada', 'CERVEZA', 55.00, 35.00, 80, 15, '8712000031274', true
echo WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'CER-002');
echo.
echo INSERT INTO products (sku, name, description, category, price, cost, stock, min_stock, barcode, is_active)
echo SELECT 'WHI-001', 'Johnnie Walker Red Label', 'Whisky escoces blend', 'WHISKY', 180.00, 120.00, 25, 5, '5000267008130', true
echo WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'WHI-001');
echo.
echo INSERT INTO products (sku, name, description, category, price, cost, stock, min_stock, barcode, is_active)
echo SELECT 'RON-001', 'Bacardi Superior', 'Ron blanco', 'RON', 160.00, 100.00, 30, 8, '049634060000', true
echo WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'RON-001');
echo.
echo INSERT INTO products (sku, name, description, category, price, cost, stock, min_stock, barcode, is_active)
echo SELECT 'BEB-001', 'Coca-Cola 500ml', 'Refresco de cola', 'BEBIDA_NO_ALCOHOLICA', 25.00, 10.00, 150, 30, '049000028904', true
echo WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'BEB-001');
echo.
echo -- Insertar miembros VIP
echo INSERT INTO members (member_code, first_name, last_name, email, phone, membership_start, membership_end, membership_type, credit_limit, current_balance, points, is_active)
echo SELECT 'VIP-0001', 'Carlos', 'Mendoza', 'carlos.mendoza@email.com', '555-123-4567', '2024-01-01', '2024-12-31', 'DIAMOND', 10000.00, 0.00, 2500, true
echo WHERE NOT EXISTS (SELECT 1 FROM members WHERE member_code = 'VIP-0001');
echo.
echo INSERT INTO members (member_code, first_name, last_name, email, phone, membership_start, membership_end, membership_type, credit_limit, current_balance, points, is_active)
echo SELECT 'VIP-0002', 'Ana', 'Garcia', 'ana.garcia@email.com', '555-234-5678', '2024-02-01', '2024-12-31', 'PLATINUM', 5000.00, 0.00, 1500, true
echo WHERE NOT EXISTS (SELECT 1 FROM members WHERE member_code = 'VIP-0002');
echo.
echo INSERT INTO members (member_code, first_name, last_name, email, phone, membership_start, membership_end, membership_type, credit_limit, current_balance, points, is_active)
echo SELECT 'VIP-0003', 'Luis', 'Rodriguez', 'luis.rodriguez@email.com', '555-345-6789', '2024-03-01', '2024-12-31', 'GOLD', 3000.00, 0.00, 800, true
echo WHERE NOT EXISTS (SELECT 1 FROM members WHERE member_code = 'VIP-0003');
) > "%BASE_PATH%\backend\src\main\resources\data.sql"
goto :EOF

:CREATE_DESKTOP_MAIN
echo Creando MainApp.java para desktop...
type nul > "%BASE_PATH%\desktop-app\src\main\java\com\barvip\desktop\MainApp.java"
(
echo package com.barvip.desktop;
echo.
echo import javafx.application.Application;
echo import javafx.fxml.FXMLLoader;
echo import javafx.scene.Parent;
echo import javafx.scene.Scene;
echo import javafx.scene.image.Image;
echo import javafx.stage.Stage;
echo import java.io.InputStream;
echo.
echo public class MainApp extends Application {
echo.
echo     @Override
echo     public void start(Stage primaryStage) throws Exception {
echo         // Cargar la pantalla principal
echo         Parent root = FXMLLoader.load(getClass().getResource("/view/MainView.fxml"));
echo.
echo         Scene scene = new Scene(root, 1200, 800);
echo.
echo         // Configurar icono
echo         try {
echo             InputStream iconStream = getClass().getResourceAsStream("/images/icon.png");
echo             if (iconStream != null) {
echo                 Image icon = new Image(iconStream);
echo                 primaryStage.getIcons().add(icon);
echo             }
echo         } catch (Exception e) {
echo             System.err.println("No se pudo cargar el icono: " + e.getMessage());
echo         }
echo.
echo         primaryStage.setTitle("Bar VIP System - Punto de Venta");
echo         primaryStage.setScene(scene);
echo         primaryStage.setMaximized(true);
echo         primaryStage.show();
echo.
echo         System.out.println("Aplicacion Desktop Bar VIP iniciada");
echo     }
echo.
echo     public static void main(String[] args) {
echo         launch(args);
echo     }
echo }
) > "%BASE_PATH%\desktop-app\src\main\java\com\barvip\desktop\MainApp.java"
goto :EOF

:CREATE_DESKTOP_CONFIG
echo Creando configuracion para desktop...
type nul > "%BASE_PATH%\desktop-app\resources\config\app-config.properties"
(
echo # Configuracion aplicacion Desktop Bar VIP
echo app.name=Bar VIP System
echo app.version=1.0.0
echo.
echo # Conexion al backend
echo backend.url=http://localhost:8080/barvip
echo backend.timeout=10000
echo.
echo # Configuracion de escaneres
echo barcode.scanner.enabled=true
echo barcode.scanner.type=USB_HID
echo.
echo # Configuracion de interfaz
echo ui.theme=dark
echo ui.language=es
echo ui.auto.login=false
echo.
echo # Cache y datos locales
echo cache.enabled=true
echo cache.duration=3600
echo offline.mode=false
) > "%BASE_PATH%\desktop-app\resources\config\app-config.properties"
goto :EOF

:CREATE_SCRIPT_START
echo Creando script start-backend.bat...
type nul > "%BASE_PATH%\scripts\start-backend.bat"
(
echo @echo off
echo echo ============================================
echo echo    INICIANDO BACKEND BAR VIP SYSTEM
echo echo ============================================
echo echo.
echo.
echo REM Verificar Java
echo where java >nul 2>&1
echo if %errorlevel% neq 0 (
echo     echo ERROR: Java no encontrado en el PATH
echo     echo Instala Java JDK 17 o superior
echo     pause
echo     exit /b 1
echo )
echo.
echo REM Verificar Maven
echo where mvn >nul 2>&1
echo if %errorlevel% neq 0 (
echo     echo ERROR: Maven no encontrado en el PATH
echo     echo Instala Apache Maven 3.8+
echo     pause
echo     exit /b 1
echo )
echo.
echo REM Navegar al directorio del backend
echo cd /d "%~dp0..\backend"
echo.
echo echo Compilando proyecto...
echo call mvn clean compile
echo.
echo if %errorlevel% neq 0 (
echo     echo ERROR: Error al compilar el proyecto
echo     pause
echo     exit /b 1
echo )
echo.
echo echo.
echo echo Iniciando aplicacion Spring Boot...
echo echo.
echo echo ============================================
echo echo    BAR VIP SYSTEM BACKEND
echo echo ============================================
echo echo URL: http://localhost:8080/barvip
echo echo Swagger: http://localhost:8080/barvip/swagger-ui.html
echo echo Usuario: admin
echo echo Contrasena: admin123
echo echo ============================================
echo echo.
echo echo Presiona Ctrl+C para detener
echo echo.
echo.
echo call mvn spring-boot:run
) > "%BASE_PATH%\scripts\start-backend.bat"
goto :EOF

:CREATE_SCRIPT_INSTALL
echo Creando script install-system.bat...
type nul > "%BASE_PATH%\install-system.bat"
(
echo @echo off
echo echo ============================================
echo echo    INSTALADOR BAR VIP SYSTEM COMPLETO
echo echo ============================================
echo echo.
echo.
echo REM Verificar si es administrador
echo net session >nul 2>&1
echo if %errorlevel% neq 0 (
echo     echo ERROR: Ejecuta como Administrador
echo     echo Boton derecho -> Ejecutar como administrador
echo     pause
echo     exit /b 1
echo )
echo.
echo echo [1/4] Verificando requisitos...
echo echo.
echo.
echo REM Verificar Java
echo where java >nul 2>&1
echo if %errorlevel% neq 0 (
echo     echo Java no encontrado. Instalando OpenJDK 17...
echo     powershell -Command "Invoke-WebRequest -Uri 'https://download.java.net/java/GA/jdk17.0.1/2a2082e5a09d4267845be086888add4f/12/GPL/openjdk-17.0.1_windows-x64_bin.zip' -OutFile '%TEMP%\jdk-17.zip'"
echo     powershell -Command "Expand-Archive -Path '%TEMP%\jdk-17.zip' -DestinationPath 'C:\Java\' -Force"
echo     setx JAVA_HOME "C:\Java\jdk-17.0.1" /M
echo     setx PATH "%%PATH%%;C:\Java\jdk-17.0.1\bin" /M
echo     echo Java instalado correctamente.
echo ) else (
echo     echo ✓ Java encontrado.
echo )
echo.
echo REM Verificar Maven
echo where mvn >nul 2>&1
echo if %errorlevel% neq 0 (
echo     echo Maven no encontrado. Instalando Maven 3.8.6...
echo     powershell -Command "Invoke-WebRequest -Uri 'https://dlcdn.apache.org/maven/maven-3/3.8.6/binaries/apache-maven-3.8.6-bin.zip' -OutFile '%TEMP%\maven.zip'"
echo     powershell -Command "Expand-Archive -Path '%TEMP%\maven.zip' -DestinationPath 'C:\Maven\' -Force"
echo     setx MAVEN_HOME "C:\Maven\apache-maven-3.8.6" /M
echo     setx PATH "%%PATH%%;C:\Maven\apache-maven-3.8.6\bin" /M
echo     echo Maven instalado correctamente.
echo ) else (
echo     echo ✓ Maven encontrado.
echo )
echo.
echo echo.
echo echo [2/4] Verificando PostgreSQL...
echo where psql >nul 2>&1
echo if %errorlevel% neq 0 (
echo     echo.
echo     echo PostgreSQL no encontrado.
echo     echo.
echo     echo IMPORTANTE: PostgreSQL es requerido para el sistema.
echo     echo.
echo     echo Por favor instala PostgreSQL manualmente:
echo     echo 1. Descarga de: https://www.postgresql.org/download/windows/
echo     echo 2. Durante instalacion usa estos valores:
echo     echo    - Puerto: 5432
echo     echo    - Password: postgres (o el que prefieras)
echo     echo    - No crear base de datos todavia
echo     echo.
echo     echo Despues de instalar PostgreSQL, ejecuta:
echo     echo %~dp0scripts\setup-database.bat
echo     echo.
echo ) else (
echo     echo ✓ PostgreSQL encontrado.
echo     echo Ejecutando configuracion de base de datos...
echo     call "%~dp0scripts\setup-database.bat"
echo )
echo.
echo echo.
echo echo [3/4] Creando acceso directo en escritorio...
echo echo [InternetShortcut] > "%USERPROFILE%\Desktop\Bar VIP System.url"
echo echo URL=http://localhost:8080/barvip >> "%USERPROFILE%\Desktop\Bar VIP System.url"
echo echo IconIndex=0 >> "%USERPROFILE%\Desktop\Bar VIP System.url"
echo echo IconFile=%%SystemRoot%%\System32\SHELL32.dll >> "%USERPROFILE%\Desktop\Bar VIP System.url"
echo.
echo echo [InternetShortcut] > "%USERPROFILE%\Desktop\Bar VIP - Swagger.url"
echo echo URL=http://localhost:8080/barvip/swagger-ui.html >> "%USERPROFILE%\Desktop\Bar VIP - Swagger.url"
echo echo IconIndex=0 >> "%USERPROFILE%\Desktop\Bar VIP - Swagger.url"
echo echo IconFile=%%SystemRoot%%\System32\SHELL32.dll >> "%USERPROFILE%\Desktop\Bar VIP - Swagger.url"
echo.
echo echo.
echo echo [4/4] Compilando proyecto...
echo cd /d "%~dp0backend"
echo call mvn clean package -DskipTests
echo.
echo if %errorlevel% neq 0 (
echo     echo ERROR: Error al compilar el proyecto
echo     echo Revisa los mensajes de error anteriores
echo     pause
echo     exit /b 1
echo )
echo.
echo echo.
echo echo ============================================
echo echo    INSTALACION COMPLETADA EXITOSAMENTE
echo echo ============================================
echo echo.
echo echo Para iniciar el sistema:
echo echo.
echo echo 1. INICIAR BACKEND:
echo echo    Ejecuta: %~dp0scripts\start-backend.bat
echo echo    O navega a: %~dp0backend
echo echo    Ejecuta: mvn spring-boot:run
echo echo.
echo echo 2. ACCEDER AL SISTEMA:
echo echo    - Backend API: http://localhost:8080/barvip
echo echo    - Swagger UI: http://localhost:8080/barvip/swagger-ui.html
echo echo    - Usuario: admin
echo echo    - Contrasena: admin123
echo echo.
echo echo 3. DATOS INCLUIDOS:
echo echo    - 4 Miembros VIP con diferentes niveles
echo echo    - 6 Productos de ejemplo
echo echo    - 6 Mesas disponibles
echo echo    - Usuario admin completo
echo echo.
echo echo 4. SOPORTE:
echo echo    - Documentacion: %~dp0docs\
echo echo    - Scripts: %~dp0scripts\
echo echo.
echo echo ============================================
echo pause
) > "%BASE_PATH%\install-system.bat"
goto :EOF

:CREATE_SCRIPT_DATABASE
echo Creando script setup-database.bat...
type nul > "%BASE_PATH%\scripts\setup-database.bat"
(
echo @echo off
echo echo ============================================
echo echo    CONFIGURACION DE BASE DE DATOS BAR VIP
echo echo ============================================
echo echo.
echo echo [1/3] Verificando PostgreSQL...
echo where psql >nul 2>&1
echo if %errorlevel% neq 0 (
echo     echo ERROR: PostgreSQL no esta instalado o no esta en el PATH
echo     echo Instala PostgreSQL desde: https://www.postgresql.org/download/
echo     pause
echo     exit /b 1
echo )
echo.
echo echo [2/3] Ejecutando script de inicializacion...
echo echo Por favor ingresa la contrasena del usuario postgres cuando se solicite
echo echo.
echo psql -U postgres -f "%~dp0..\database\init_database.sql"
echo.
echo if %errorlevel% neq 0 (
echo     echo.
echo     echo ERROR: No se pudo inicializar la base de datos
echo     echo Soluciones posibles:
echo     echo 1. Asegurate que PostgreSQL este corriendo
echo     echo 2. Verifica las credenciales de postgres
echo     echo 3. Ejecuta como administrador
echo     pause
echo     exit /b 1
echo )
echo.
echo echo [3/3] Verificando conexion...
echo timeout /t 2
echo psql -U barvip_user -d barvip_db -c "SELECT 'Conexion exitosa!' as status;" >nul
echo.
echo if %errorlevel% neq 0 (
echo     echo ERROR: No se puede conectar con las credenciales de la aplicacion
echo     echo Verifica que el usuario 'barvip_user' se haya creado correctamente
echo ) else (
echo     echo.
echo     echo ============================================
echo     echo    BASE DE DATOS CONFIGURADA EXITOSAMENTE
echo     echo ============================================
echo     echo.
echo     echo Credenciales de base de datos:
echo     echo - Host: localhost
echo     echo - Puerto: 5432
echo     echo - Base: barvip_db
echo     echo - Usuario: barvip_user
echo     echo - Contrasena: barvip123
echo     echo.
echo     echo Puedes ahora iniciar la aplicacion backend.
echo )
echo.
echo pause
) > "%BASE_PATH%\scripts\setup-database.bat"
goto :EOF

:CREATE_DOCUMENTATION
echo Creando documentacion...
type nul > "%BASE_PATH%\README.md"
(
echo # BAR VIP SYSTEM - Sistema de Gestion para Bar VIP
echo.
echo Sistema completo de gestion para bar con membresias VIP, punto de venta, inventario y reportes.
echo.
echo ## Caracteristicas Principales
echo.
echo - ✅ **Punto de Venta (POS)** con escaner de codigos QR/barras
echo - ✅ **Gestion de Miembros VIP** con codigos QR personalizados
echo - ✅ **Control de Inventario** inteligente con alertas de stock
echo - ✅ **Gestion de Mesas** y ordenes en tiempo real
echo - ✅ **Sistema de Roles** completo (Admin, Mesero, Bartender, Cajero)
echo - ✅ **Reportes Analiticos** de ventas, inventario y miembros
echo - ✅ **Backend REST API** con Spring Boot
echo - ✅ **Base de Datos** PostgreSQL con datos demo
echo.
echo ## Instalacion Rapida
echo.
echo ### Windows
echo.
echo 1. **Ejecuta el instalador completo:**
echo    ```bash
echo    install-system.bat
echo    ```
echo.
echo 2. **Inicia el backend:**
echo    ```bash
echo    scripts\start-backend.bat
echo    ```
echo.
echo 3. **Accede al sistema:**
echo    - Backend: http://localhost:8080/barvip
echo    - Swagger UI: http://localhost:8080/barvip/swagger-ui.html
echo    - Usuario: `admin`
echo    - Contrasena: `admin123`
echo.
echo ### Requisitos Previos
echo.
echo - Java JDK 17 o superior
echo - Maven 3.8+
echo - PostgreSQL 14+ (se configura automaticamente)
echo.
echo ## API Endpoints Principales
echo.
echo ### Autenticacion
echo - `POST /api/auth/login` - Iniciar sesion
echo - `GET /api/auth/health` - Verificar salud del sistema
echo.
echo ### Punto de Venta
echo - `POST /api/pos/orders` - Crear nueva orden
echo - `POST /api/pos/orders/{id}/items` - Agregar item a orden
echo - `POST /api/pos/orders/{id}/pay` - Procesar pago
echo - `GET /api/pos/orders/active` - Ordenes activas
echo.
echo ### Miembros
echo - `GET /api/members` - Listar todos los miembros
echo - `POST /api/members` - Crear nuevo miembro
echo - `POST /api/members/{id}/generate-qr` - Generar QR
echo.
echo ### Inventario
echo - `GET /api/inventory/products` - Listar productos
echo - `POST /api/inventory/products` - Crear producto
echo - `PUT /api/inventory/products/{id}/stock` - Actualizar stock
echo.
echo ### Reportes
echo - `GET /api/reports/sales` - Reporte de ventas
echo - `GET /api/reports/inventory` - Reporte de inventario
echo - `GET /api/reports/members` - Reporte de miembros
echo - `GET /api/reports/dashboard` - Estadisticas del dashboard
echo.
echo ## Desarrollo
echo.
echo ### Backend (Spring Boot)
echo ```bash
echo cd backend
echo mvn spring-boot:run
echo ```
echo.
echo ### Base de Datos
echo ```bash
echo scripts\setup-database.bat
echo ```
echo.
echo ### Compilar para produccion
echo ```bash
echo cd backend
echo mvn clean package
echo java -jar target\bar-vip-backend-1.0.0.jar
echo ```
echo.
echo ## Licencia
echo.
echo Sistema desarrollado para uso en establecimientos de barra y restaurantes.
echo © 2024 Bar VIP System.
) > "%BASE_PATH%\README.md"

type nul > "%BASE_PATH%\docs\setup-guide.md"
(
echo # Guia de Configuracion - Bar VIP System
echo.
echo Esta guia te ayudara a configurar y ejecutar el sistema Bar VIP.
echo.
echo ## 1. Requisitos del Sistema
echo.
echo ### Software Requerido
echo - **Java JDK 17** o superior
echo - **Apache Maven 3.8+**
echo - **PostgreSQL 14+**
echo - **Node.js 16+** (opcional, para frontend web)
echo.
echo ### Hardware Recomendado
echo - **CPU**: Intel i5 o equivalente
echo - **RAM**: 8GB minimo
echo - **Disco**: 10GB de espacio libre
echo - **Monitor**: 1920x1080 resolucion
echo.
echo ## 2. Instalacion Paso a Paso
echo.
echo ### Paso 1: Instalar Java
echo 1. Descarga Java JDK 17 desde [Oracle](https://www.oracle.com/java/technologies/downloads/#java17)
echo 2. Ejecuta el instalador
echo 3. Configura las variables de entorno:
echo    - `JAVA_HOME`: Ruta de instalacion de JDK
echo    - Agrega `%JAVA_HOME%\bin` al PATH
echo.
echo ### Paso 2: Instalar Maven
echo 1. Descarga Maven desde [Apache](https://maven.apache.org/download.cgi)
echo 2. Extrae a `C:\Maven\`
echo 3. Configura variables de entorno:
echo    - `MAVEN_HOME`: `C:\Maven\apache-maven-3.8.6`
echo    - Agrega `%MAVEN_HOME%\bin` al PATH
echo.
echo ### Paso 3: Instalar PostgreSQL
echo 1. Descarga PostgreSQL desde [postgresql.org](https://www.postgresql.org/download/windows/)
echo 2. Durante instalacion:
echo    - Puerto: 5432
echo    - Password: `postgres` (o el que prefieras)
echo    - No crear base de datos todavia
echo.
echo ### Paso 4: Configurar Base de Datos
echo 1. Ejecuta `setup-database.bat` como administrador
echo 2. Ingresa la contrasena de postgres cuando se solicite
echo 3. Verifica que la base se haya creado correctamente
echo.
echo ## 3. Ejecucion del Sistema
echo.
echo ### Iniciar Backend
echo ```bash
echo cd C:\BARVIP_SYSTEM\backend
echo mvn spring-boot:run
echo ```
echo.
echo ### Verificar Instalacion
echo 1. Abre navegador en: http://localhost:8080/barvip
echo 2. Swagger UI: http://localhost:8080/barvip/swagger-ui.html
echo 3. Usuario: `admin`
echo 4. Contrasena: `admin123`
echo.
echo ## 4. Configuracion Adicional
echo.
echo ### Cambiar Puerto del Servidor
echo Edita `backend/src/main/resources/application.properties`:
echo ```properties
echo server.port=8081  # Cambia el puerto
echo ```
echo.
echo ### Configurar Correo para Notificaciones
echo ```properties
echo spring.mail.host=smtp.gmail.com
echo spring.mail.port=587
echo spring.mail.username=tu-email@gmail.com
echo spring.mail.password=tu-password
echo ```
echo.
echo ## 5. Solucion de Problemas
echo.
echo ### Problema: Puerto 8080 en uso
echo ```bash
echo netstat -ano | findstr :8080
echo taskkill /PID [PID] /F
echo ```
echo.
echo ### Problema: PostgreSQL no inicia
echo 1. Abre `services.msc`
echo 2. Busca "PostgreSQL"
echo 3. Asegurate que este "Iniciado"
echo.
echo ### Problema: Error de conexion a base de datos
echo 1. Verifica que PostgreSQL este corriendo
echo 2. Verifica credenciales en `application.properties`
echo 3. Prueba conectarte manualmente:
echo    ```bash
echo    psql -U barvip_user -d barvip_db
echo    ```
echo.
echo ## 6. Primeros Pasos
echo.
echo 1. **Crear nuevos productos**: Usa Swagger UI en `/api/inventory/products`
echo 2. **Registrar miembros**: Usa `/api/members`
echo 3. **Crear orden de venta**: Usa `/api/pos/orders`
echo 4. **Generar reportes**: Usa `/api/reports/`
echo.
echo ## 7. Soporte
echo.
echo - **Documentacion**: Ver carpeta `docs/`
echo - **Problemas**: Revisar `docs/troubleshooting.md`
echo - **Actualizaciones**: Ejecutar `update-system.bat`
echo.
echo ---
echo.
echo *Sistema listo para produccion - Version 1.0.0*
) > "%BASE_PATH%\docs\setup-guide.md"
goto :EOF

:CREATE_DEMO_DATA
echo Creando archivos de datos demo...
type nul > "%BASE_PATH%\data\demo-members.csv"
(
echo member_code,first_name,last_name,email,phone,membership_type,points
echo VIP-0001,Carlos,Mendoza,carlos.mendoza@email.com,555-123-4567,DIAMOND,2500
echo VIP-0002,Ana,Garcia,ana.garcia@email.com,555-234-5678,PLATINUM,1500
echo VIP-0003,Luis,Rodriguez,luis.rodriguez@email.com,555-345-6789,GOLD,800
echo VIP-0004,Maria,Lopez,maria.lopez@email.com,555-456-7890,SILVER,450
echo VIP-0005,Jorge,Martinez,jorge.martinez@email.com,555-567-8901,BRONZE,200
echo VIP-0006,Patricia,Hernandez,patricia.hernandez@email.com,555-678-9012,VIP,1200
) > "%BASE_PATH%\data\demo-members.csv"

type nul > "%BASE_PATH%\data\demo-products.csv"
(
echo sku,name,category,price,stock,min_stock,barcode
echo CER-001,Corona Extra 355ml,CERVEZA,45.00,100,20,7501055300109
echo CER-002,Heineken 330ml,CERVEZA,55.00,80,15,8712000031274
echo CER-003,Modelo Especial 355ml,CERVEZA,48.00,120,25,7501055300110
echo WHI-001,Johnnie Walker Red Label,WHISKY,180.00,25,5,5000267008130
echo WHI-002,Jack Daniels,WHISKY,200.00,20,5,012546431004
echo RON-001,Bacardi Superior,RON,160.00,30,8,049634060000
echo VOD-001,Absolut Vodka,VODKA,190.00,18,5,7312040017070
echo COC-001,Margarita Clasica,COCTEL,120.00,0,5,COC001001
echo COC-002,Mojito Cubano,COCTEL,110.00,0,5,COC002001
echo BEB-001,Coca-Cola 500ml,BEBIDA_NO_ALCOHOLICA,25.00,150,30,049000028904
echo BEB-002,Agua Mineral 500ml,BEBIDA_NO_ALCOHOLICA,20.00,200,50,7501055300208
echo SNK-001,Papas Fritas Grandes,SNACK,60.00,50,10,SNK001001
echo SNK-002,Nachos con Queso,SNACK,85.00,40,8,SNK002001
) > "%BASE_PATH%\data\demo-products.csv"

type nul > "%BASE_PATH%\data\demo-tables.csv"
(
echo table_number,location,capacity,status
echo M1,Terraza,4,AVAILABLE
echo M2,Terraza,4,AVAILABLE
echo M3,Interior,6,AVAILABLE
echo M4,Interior,6,AVAILABLE
echo M5,VIP,8,AVAILABLE
echo M6,VIP,10,AVAILABLE
echo B1,Barra,2,AVAILABLE
echo B2,Barra,2,AVAILABLE
) > "%BASE_PATH%\data\demo-tables.csv"

echo Archivos de datos demo creados!
goto :EOF