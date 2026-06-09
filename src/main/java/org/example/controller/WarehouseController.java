package org.example.controller;

import org.example.model.Product;
import org.example.model.Warehouse;
import org.example.model.Purchase;
import org.example.repository.ProductRepository;
import org.example.repository.WarehouseRepository;
import org.example.repository.PurchaseRepository;
import org.example.service.PredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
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

    @Autowired
    private PredictionService predictionService;

    // Lager hinzufügen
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

    // Produkt hinzufügen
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
        product.setWarehouse(warehouse);

        productRepository.save(product);
        return "Product saved successfully!";
    }

    // --- Vertiefung: KI Prognose ---
    @GetMapping(path = "/warehouse/forecast")
    public @ResponseBody String getWarehouseForecast() {
        Iterable<Purchase> purchases = purchaseRepository.findAll();
        StringBuilder summary = new StringBuilder();
        for (Purchase p : purchases) {
            summary.append(p.getTimestamp().toLocalDate()).append(": ").append(p.getAmount()).append(" Einheiten; ");
            if (summary.length() > 2000) break;
        }
        if (summary.length() == 0) {
            return "Keine Verkaufsdaten vorhanden. Bitte zuerst /api/purchase/seed-large aufrufen.";
        }
        return predictionService.getForecast(summary.toString());
    }

    // Seed 300 Datensätze
    @PostMapping(path = "/purchase/seed-large")
    public @ResponseBody String seedLargePurchases() {
        List<Product> products = (List<Product>) productRepository.findAll();
        List<Warehouse> warehouses = (List<Warehouse>) warehouseRepository.findAll();
        if (products.isEmpty() || warehouses.isEmpty()) {
            return "Fehler: Es müssen zuerst Produkte und Lager existieren!";
        }
        Random rnd = new Random();
        for (int i = 0; i < 300; i++) {
            Product p = products.get(rnd.nextInt(products.size()));
            Warehouse w = warehouses.get(rnd.nextInt(warehouses.size()));
            int amount = rnd.nextInt(50) + 1;
            Purchase purchase = new Purchase(p, w, amount);
            LocalDateTime randomDate = LocalDateTime.now().minusDays(rnd.nextInt(90)).minusHours(rnd.nextInt(24));
            purchase.setTimestamp(randomDate);
            purchaseRepository.save(purchase);
        }
        return "Erfolgreich 300 Testdatensätze generiert.";
    }
}
