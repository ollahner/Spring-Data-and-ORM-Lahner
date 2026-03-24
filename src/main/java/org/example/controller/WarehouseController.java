package org.example.controller;

import org.example.model.Product;
import org.example.model.Warehouse;
import org.example.model.Purchase;
import org.example.repository.ProductRepository;
import org.example.repository.WarehouseRepository;
import org.example.repository.PurchaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping(path = "/api")
public class WarehouseController {

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    // Add a new warehouse
    @PostMapping(path = "/warehouse/add")
    public @ResponseBody String addWarehouse(
            @RequestParam String warehouseID,
            @RequestParam String warehouseName,
            @RequestParam String warehouseAddress,
            @RequestParam String warehousePostalCode,
            @RequestParam String warehouseCity,
            @RequestParam String warehouseCountry) {

        Warehouse warehouse = new Warehouse();
        warehouse.setWarehouseID(warehouseID);
        warehouse.setWarehouseName(warehouseName);
        warehouse.setWarehouseAddress(warehouseAddress);
        warehouse.setWarehousePostalCode(warehousePostalCode);
        warehouse.setWarehouseCity(warehouseCity);
        warehouse.setWarehouseCountry(warehouseCountry);
        warehouseRepository.save(warehouse);
        return "Warehouse saved successfully!";
    }

    // Get all warehouses
    @GetMapping(path = "/warehouse/all")
    public @ResponseBody Iterable<Warehouse> getAllWarehouses() {
        return warehouseRepository.findAll();
    }

    // Get warehouse by ID
    @GetMapping(path = "/warehouse/{id}")
    public ResponseEntity<Warehouse> getWarehouseById(@PathVariable String id) {
        Optional<Warehouse> warehouse = warehouseRepository.findById(id);
        return warehouse.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Update warehouse by ID (partial update allowed)
    @PutMapping(path = "/warehouse/{id}/update")
    public ResponseEntity<Warehouse> updateWarehouseById(@PathVariable String id,
                                                         @RequestParam(required = false) String warehouseName,
                                                         @RequestParam(required = false) String warehouseAddress,
                                                         @RequestParam(required = false) String warehousePostalCode,
                                                         @RequestParam(required = false) String warehouseCity,
                                                         @RequestParam(required = false) String warehouseCountry) {
        Optional<Warehouse> warehouseOpt = warehouseRepository.findById(id);
        if (warehouseOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Warehouse warehouse = warehouseOpt.get();
        if (warehouseName != null) warehouse.setWarehouseName(warehouseName);
        if (warehouseAddress != null) warehouse.setWarehouseAddress(warehouseAddress);
        if (warehousePostalCode != null) warehouse.setWarehousePostalCode(warehousePostalCode);
        if (warehouseCity != null) warehouse.setWarehouseCity(warehouseCity);
        if (warehouseCountry != null) warehouse.setWarehouseCountry(warehouseCountry);
        warehouseRepository.save(warehouse);
        return ResponseEntity.ok(warehouse);
    }

    // Add a product to a warehouse
    @PostMapping(path = "/product/add")
    public @ResponseBody String addProduct(
            @RequestParam String productID,
            @RequestParam String productName,
            @RequestParam String productCategory,
            @RequestParam Integer productQuantity,
            @RequestParam String productUnit,
            @RequestParam String warehouseID) {

        Optional<Warehouse> warehouseOpt = warehouseRepository.findById(warehouseID);
        if (warehouseOpt.isEmpty()) {
            return "Error: Warehouse not found!";
        }

        Warehouse warehouse = warehouseOpt.get();

        Product product = new Product();
        product.setProductID(productID);
        product.setProductName(productName);
        product.setProductCategory(productCategory);
        product.setProductQuantity(productQuantity);
        product.setProductUnit(productUnit);
        product.setWarehouse(warehouse);   // Wichtig: Warehouse setzen

        productRepository.save(product);    // Direkt speichern

        return "Product saved successfully!";
    }

    // Get all products
    @GetMapping(path = "/product/all")
    public @ResponseBody Iterable<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    @GetMapping(path = "/product/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        Optional<Product> product = productRepository.findById(id);
        return product.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Get all products for a specific warehouse
    @GetMapping(path = "/warehouse/{warehouseId}/products")
    public ResponseEntity<List<Product>> getProductsByWarehouse(@PathVariable String warehouseId) {
        List<Product> products = productRepository.findByWarehouse_WarehouseID(warehouseId);
        return ResponseEntity.ok(products);
    }

    // Get a single product for a specific warehouse
    @GetMapping(path = "/warehouse/{warehouseId}/product/{productId}")
    public ResponseEntity<Product> getProductInWarehouse(@PathVariable String warehouseId, @PathVariable String productId) {
        Optional<Product> productOpt = productRepository.findByProductIDAndWarehouse_WarehouseID(productId, warehouseId);
        return productOpt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Add a purchase record
    @PostMapping(path = "/purchase/add")
    public @ResponseBody String addPurchase(
            @RequestParam String productID,
            @RequestParam String warehouseID,
            @RequestParam Integer amount) {

        Optional<Product> productOpt = productRepository.findById(productID);
        Optional<Warehouse> warehouseOpt = warehouseRepository.findById(warehouseID);
        if (productOpt.isEmpty() || warehouseOpt.isEmpty()) {
            return "Error: Product or Warehouse not found!";
        }
        Purchase purchase = new Purchase(productOpt.get(), warehouseOpt.get(), amount);
        purchaseRepository.save(purchase);
        return "Purchase saved successfully!";
    }

    // Seed 30 random purchases across existing products and warehouses
    @PostMapping(path = "/purchase/seed")
    public @ResponseBody String seedPurchases() {
        List<Product> products = (List<Product>) productRepository.findAll();
        List<Warehouse> warehouses = (List<Warehouse>) warehouseRepository.findAll();
        if (products.isEmpty() || warehouses.isEmpty()) {
            return "Error: Need at least one product and one warehouse to seed purchases.";
        }
        Random rnd = new Random();
        for (int i = 0; i < 30; i++) {
            Product p = products.get(rnd.nextInt(products.size()));
            Warehouse w = warehouses.get(rnd.nextInt(warehouses.size()));
            int amount = rnd.nextInt(20) + 1; // 1..20
            Purchase purchase = new Purchase(p, w, amount);
            purchaseRepository.save(purchase);
        }
        return "Seeded 30 purchases.";
    }

    // Get all purchases
    @GetMapping(path = "/purchase/all")
    public @ResponseBody Iterable<Purchase> getAllPurchases() {
        return purchaseRepository.findAll();
    }
}
