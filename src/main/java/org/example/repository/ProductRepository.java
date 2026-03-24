package org.example.repository;

import org.example.model.Product;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends CrudRepository<Product, String> {
    // Find all products that belong to a warehouse (by warehouseID)
    List<Product> findByWarehouse_WarehouseID(String warehouseID);

    // Find a single product within a specific warehouse
    Optional<Product> findByProductIDAndWarehouse_WarehouseID(String productID, String warehouseID);
}
