# DEZSYS_GK862_DATAWAREHOUSE_ORM - Protocol

**Date:** March 10, 2026

---

## Questions about ORM

### 1. What is ORM and how is JPA used?
ORM (Object-Relational Mapping) maps Java objects to database tables. JPA is the Java standard for this. You use annotations like `@Entity` and `@Id` to define tables and primary keys. JPA provides `CrudRepository` for database operations without SQL.

### 2. What is application.properties used for and where is it stored?
Configures database connection (URL, username, password) and JPA settings. Location: `src/main/resources/application.properties`

### 3. Which annotations are used for entities?
- `@Entity` - marks class as table
- `@Id` - primary key
- `@OneToMany` / `@ManyToOne` - relationships
- `@JoinColumn` - foreign key
- `@JsonIgnore` - prevents circular reference in JSON

### 4. What methods are needed for CRUD?
`CrudRepository` provides: `save()`, `findById()`, `findAll()`, `deleteById()`, `count()`

---

## GK
## Implementation

### Setup
- Spring Boot 3.2.0
- MySQL via Docker
- Gradle

Started MySQL:
```bash
docker run --name mysql-local -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=example -e MYSQL_USER=root -e MYSQL_PASSWORD=root -p 3306:3306 -v mysql-data:/var/lib/mysql -d mysql:8.0    
```

### Entities

**Warehouse.java:**
```java
@Entity
public class Warehouse {
    @Id
    private String warehouseID;
    private String warehouseName;
    // other fields

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL)
    private List<Product> products;
}
```

**Product.java:**
```java
@Entity
public class Product {
    @Id
    private String productID;
    private String productName;
    private Integer productQuantity;

    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    @JsonIgnore
    private Warehouse warehouse;
}
```

### Repositories
```java
public interface WarehouseRepository extends CrudRepository<Warehouse, String> {}
public interface ProductRepository extends CrudRepository<Product, String> {}
```

### Controller
Created `WarehouseController` with endpoints: `/warehouse/add`, `/warehouse/addProduct`, `/warehouse/all`

---

## Testing

### Added 2 Warehouses
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/warehouse/add" -Method POST -Body @{
    warehouseID="001"; warehouseName="Linz Bahnhof";
    warehouseAddress="Bahnhofsstrasse 27/9"; warehousePostalCode="4020";
    warehouseCity="Linz"; warehouseCountry="Austria"
}
# Result: Warehouse Saved

Invoke-WebRequest -Uri "http://localhost:8080/warehouse/add" -Method POST -Body @{
    warehouseID="002"; warehouseName="Wien Zentrum";
    warehouseAddress="Hauptstrasse 15"; warehousePostalCode="1010";
    warehouseCity="Wien"; warehouseCountry="Austria"
}
# Result: Warehouse Saved
```

### Added 2 Products
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/warehouse/addProduct" -Method POST -Body @{
    productID="00-443175"; productName="Bio Orangensaft Sonne";
    productCategory="Getraenk"; productQuantity="2500";
    productUnit="Packung 1L"; warehouseID="001"
}
# Result: Product Saved

Invoke-WebRequest -Uri "http://localhost:8080/warehouse/addProduct" -Method POST -Body @{
    productID="00-871895"; productName="Bio Apfelsaft Gold";
    productCategory="Getraenk"; productQuantity="3420";
    productUnit="Packung 1L"; warehouseID="001"
}
# Result: Product Saved
```

### Retrieved Data
```powershell
(Invoke-WebRequest -Uri "http://localhost:8080/warehouse/all").Content
```
Shows both warehouses. Warehouse 001 has 2 products, warehouse 002 is empty.

---

**Problem 2:** Circular reference error in JSON output.
**Solution:** Added `@JsonIgnore` to warehouse field in Product.

---

## Changes from Tutorial

Changed User entity to Warehouse + Product with `@OneToMany`/`@ManyToOne` relationship. Created two repositories and adapted controller endpoints.

---

## Summary

Application saves warehouse and product data in MySQL using JPA. Relationship between entities works correctly.

