package com.gradlemedium205.productcatalog.controller;

import com.gradlemedium205.productcatalog.dto.InventoryDto;
import com.gradlemedium205.productcatalog.exception.InsufficientStockException;
import com.gradlemedium205.productcatalog.exception.ProductNotFoundException;
import com.gradlemedium205.productcatalog.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for inventory management and stock level operations.
 * Provides APIs for managing product inventory, stock levels, reservations, and availability checks.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private static final Logger logger = LoggerFactory.getLogger(InventoryController.class);

    private final InventoryService inventoryService;

    /**
     * Constructor for InventoryController.
     * 
     * @param inventoryService Service for inventory operations
     */
    @Autowired
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Gets inventory by product ID.
     * 
     * @param productId The ID of the product
     * @return ResponseEntity containing the inventory information and HTTP status
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<InventoryDto> getInventory(@PathVariable Long productId) {
        logger.info("REST request to get inventory for product ID: {}", productId);
        
        try {
            InventoryDto inventoryDto = inventoryService.getInventoryByProductId(productId);
            logger.debug("Retrieved inventory for product ID: {}", productId);
            return ResponseEntity.ok(inventoryDto);
        } catch (ProductNotFoundException e) {
            logger.error("Product not found: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            logger.error("Invalid product ID or no inventory exists: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error retrieving inventory: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates stock quantity for a product.
     * 
     * @param productId The ID of the product
     * @param quantity The quantity change (positive for increase, negative for decrease)
     * @return ResponseEntity with HTTP status
     */
    @PutMapping("/product/{productId}/stock/{quantity}")
    public ResponseEntity<Void> updateStock(@PathVariable Long productId, @PathVariable int quantity) {
        logger.info("REST request to update stock for product ID: {} by quantity: {}", productId, quantity);
        
        try {
            inventoryService.updateStock(productId, quantity);
            logger.debug("Stock updated successfully for product ID: {}", productId);
            return ResponseEntity.noContent().build();
        } catch (ProductNotFoundException e) {
            logger.error("Product not found for stock update: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            logger.error("Invalid stock update request: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error updating stock: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Reserves stock for a product.
     * 
     * @param productId The ID of the product
     * @param quantity The quantity to reserve
     * @return ResponseEntity containing reservation success status and HTTP status
     */
    @PostMapping("/product/{productId}/reserve/{quantity}")
    public ResponseEntity<Boolean> reserveStock(@PathVariable Long productId, @PathVariable int quantity) {
        logger.info("REST request to reserve {} units for product ID: {}", quantity, productId);
        
        try {
            boolean reserved = inventoryService.reserveStock(productId, quantity);
            logger.debug("Stock reservation result for product ID: {}: {}", productId, reserved);
            return ResponseEntity.ok(reserved);
        } catch (ProductNotFoundException e) {
            logger.error("Product not found for stock reservation: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (InsufficientStockException e) {
            logger.warn("Insufficient stock for reservation: {}", e.getMessage());
            return ResponseEntity.ok(false);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid stock reservation request: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error reserving stock: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Releases previously reserved stock.
     * 
     * @param productId The ID of the product
     * @param quantity The quantity to release
     * @return ResponseEntity with HTTP status
     */
    @PostMapping("/product/{productId}/release/{quantity}")
    public ResponseEntity<Void> releaseStock(@PathVariable Long productId, @PathVariable int quantity) {
        logger.info("REST request to release {} units for product ID: {}", quantity, productId);
        
        try {
            inventoryService.releaseStock(productId, quantity);
            logger.debug("Stock released successfully for product ID: {}", productId);
            return ResponseEntity.noContent().build();
        } catch (ProductNotFoundException e) {
            logger.error("Product not found for stock release: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            logger.error("Invalid stock release request: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error releasing stock: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Checks if sufficient stock is available.
     * 
     * @param productId The ID of the product
     * @param quantity The quantity to check
     * @return ResponseEntity containing availability status and HTTP status
     */
    @GetMapping("/product/{productId}/available/{quantity}")
    public ResponseEntity<Boolean> checkAvailability(@PathVariable Long productId, @PathVariable int quantity) {
        logger.info("REST request to check availability of {} units for product ID: {}", quantity, productId);
        
        try {
            boolean available = inventoryService.checkAvailability(productId, quantity);
            logger.debug("Availability check for product ID: {}: {}", productId, available);
            return ResponseEntity.ok(available);
        } catch (ProductNotFoundException e) {
            logger.error("Product not found for availability check: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            logger.error("Invalid availability check request: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error checking availability: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets all products with low stock levels (below reorder level).
     * 
     * @return ResponseEntity containing list of low stock products and HTTP status
     */
    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryDto>> getLowStockProducts() {
        logger.info("REST request to get products with low stock");
        
        try {
            List<InventoryDto> lowStockProducts = inventoryService.getLowStockProducts();
            logger.debug("Retrieved {} products with low stock", lowStockProducts.size());
            return ResponseEntity.ok(lowStockProducts);
        } catch (Exception e) {
            logger.error("Error retrieving low stock products: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Gets all inventory records in the system.
     * 
     * @return ResponseEntity containing list of all inventory records and HTTP status
     */
    @GetMapping
    public ResponseEntity<List<InventoryDto>> getAllInventory() {
        logger.info("REST request to get all inventory records");
        
        try {
            List<InventoryDto> allInventory = inventoryService.getAllInventory();
            logger.debug("Retrieved {} inventory records", allInventory.size());
            return ResponseEntity.ok(allInventory);
        } catch (Exception e) {
            logger.error("Error retrieving all inventory records: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Gets inventory records by storage location.
     * 
     * @param location The storage location
     * @return ResponseEntity containing list of inventory records and HTTP status
     */
    @GetMapping("/location/{location}")
    public ResponseEntity<List<InventoryDto>> getInventoryByLocation(@PathVariable String location) {
        logger.info("REST request to get inventory for location: {}", location);
        
        try {
            List<InventoryDto> inventoryList = inventoryService.getInventoryByLocation(location);
            logger.debug("Retrieved {} inventory records for location: {}", inventoryList.size(), location);
            return ResponseEntity.ok(inventoryList);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid location parameter: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error retrieving inventory by location: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Gets products that are out of stock.
     * 
     * @return ResponseEntity containing list of out of stock products and HTTP status
     */
    @GetMapping("/out-of-stock")
    public ResponseEntity<List<InventoryDto>> getOutOfStockProducts() {
        logger.info("REST request to get out of stock products");
        
        try {
            List<InventoryDto> outOfStock = inventoryService.getOutOfStockProducts();
            logger.debug("Retrieved {} out of stock products", outOfStock.size());
            return ResponseEntity.ok(outOfStock);
        } catch (Exception e) {
            logger.error("Error retrieving out of stock products: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add endpoint for bulk inventory updates to improve performance for batch operations
    
    // TODO: Implement inventory adjustment endpoint for corrections and reconciliations
    
    // TODO: Add inventory transfer endpoints between different storage locations
    
    // FIXME: Need to implement proper validation for quantity parameters
    
    // FIXME: Enhance error handling for concurrent modification scenarios
}