package com.gradlemedium205.productcatalog.service;

import com.gradlemedium205.productcatalog.dto.InventoryDto;
import com.gradlemedium205.productcatalog.entity.Inventory;
import com.gradlemedium205.productcatalog.entity.Product;
import com.gradlemedium205.productcatalog.exception.InsufficientStockException;
import com.gradlemedium205.productcatalog.exception.ProductNotFoundException;
import com.gradlemedium205.productcatalog.mapper.InventoryMapper;
import com.gradlemedium205.productcatalog.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Inventory service handling stock management, availability checks, and inventory updates.
 * This service provides methods for managing product inventory, including stock creation,
 * updates, reservations, and availability checks.
 */
@Service
public class InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    private static final int LOW_STOCK_THRESHOLD = 5; // Default threshold for low stock alerts

    private final InventoryRepository inventoryRepository;
    private final ProductService productService;
    private final InventoryMapper inventoryMapper;

    /**
     * Constructor for InventoryService
     *
     * @param inventoryRepository Repository for inventory data access
     * @param productService Service for product management
     * @param inventoryMapper Mapper for converting between entity and DTO
     */
    @Autowired
    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductService productService,
            InventoryMapper inventoryMapper) {
        this.inventoryRepository = inventoryRepository;
        this.productService = productService;
        this.inventoryMapper = inventoryMapper;
    }

    /**
     * Creates new inventory record for a product
     *
     * @param inventoryDto The inventory data to create
     * @return The created inventory DTO with assigned ID
     * @throws ProductNotFoundException if the referenced product doesn't exist
     * @throws IllegalArgumentException if the inventory data is invalid
     */
    @Transactional
    public InventoryDto createInventory(InventoryDto inventoryDto) {
        logger.debug("Creating new inventory for product ID: {}", inventoryDto.getProductId());

        // Validate inventory data
        validateInventoryData(inventoryDto);

        // Verify product exists and get product entity
        Product product = getProductEntityById(inventoryDto.getProductId());

        // Check if inventory already exists for this product
        Optional<Inventory> existingInventory = inventoryRepository.findByProduct(product);
        if (existingInventory.isPresent()) {
            logger.warn("Inventory already exists for product ID: {}", product.getId());
            throw new IllegalArgumentException("Inventory already exists for product ID: " + product.getId());
        }

        // Create new inventory entity
        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setQuantity(inventoryDto.getQuantity());
        inventory.setReservedQuantity(inventoryDto.getReservedQuantity());
        inventory.setReorderLevel(inventoryDto.getReorderLevel());
        inventory.setLocation(inventoryDto.getLocation());
        inventory.setLastUpdated(LocalDateTime.now());

        // Save to database
        Inventory savedInventory = inventoryRepository.save(inventory);
        logger.info("Created new inventory with ID: {} for product ID: {}", 
                savedInventory.getId(), product.getId());

        // Return the DTO with the assigned ID
        return InventoryMapper.toDto(savedInventory);
    }

    /**
     * Updates an existing inventory record
     *
     * @param id The ID of the inventory to update
     * @param inventoryDto The updated inventory data
     * @return The updated inventory DTO
     * @throws IllegalArgumentException if the inventory data is invalid
     */
    @Transactional
    public InventoryDto updateInventory(Long id, InventoryDto inventoryDto) {
        logger.debug("Updating inventory with ID: {}", id);

        // Validate inventory data
        validateInventoryData(inventoryDto);

        // Find the existing inventory
        Inventory existingInventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found with ID: " + id));

        // If product ID is changing, verify new product exists
        if (inventoryDto.getProductId() != null && 
            !inventoryDto.getProductId().equals(existingInventory.getProduct().getId())) {
            Product newProduct = getProductEntityById(inventoryDto.getProductId());
            existingInventory.setProduct(newProduct);
        }

        // Update inventory properties
        existingInventory.setQuantity(inventoryDto.getQuantity());
        existingInventory.setReservedQuantity(inventoryDto.getReservedQuantity());
        existingInventory.setReorderLevel(inventoryDto.getReorderLevel());
        existingInventory.setLocation(inventoryDto.getLocation());
        existingInventory.setLastUpdated(LocalDateTime.now());

        // Save updated inventory
        Inventory updatedInventory = inventoryRepository.save(existingInventory);
        logger.info("Updated inventory with ID: {}", updatedInventory.getId());

        return InventoryMapper.toDto(updatedInventory);
    }

    /**
     * Gets inventory by product ID
     *
     * @param productId The product ID
     * @return The inventory DTO for the product
     * @throws ProductNotFoundException if the product doesn't exist
     * @throws IllegalArgumentException if the product has no inventory record
     */
    public InventoryDto getInventoryByProductId(Long productId) {
        logger.debug("Fetching inventory for product ID: {}", productId);

        // Verify product exists
        getProductEntityById(productId);

        // Find inventory for the product
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("No inventory found for product ID: " + productId));

        return InventoryMapper.toDto(inventory);
    }

    /**
     * Updates stock quantity for a product
     *
     * @param productId The product ID
     * @param quantity The quantity change (positive for increase, negative for decrease)
     * @throws ProductNotFoundException if the product doesn't exist
     * @throws IllegalArgumentException if the update would result in negative quantity
     */
    @Transactional
    public void updateStock(Long productId, int quantity) {
        logger.debug("Updating stock for product ID: {} by quantity: {}", productId, quantity);

        // Find inventory for the product
        Inventory inventory = findInventoryByProductId(productId);
        
        try {
            // Update the stock
            inventory.updateStock(quantity);
            
            // Save the updated inventory
            inventoryRepository.save(inventory);
            logger.info("Updated stock for product ID: {}. New quantity: {}", 
                    productId, inventory.getQuantity());
            
            // Check if inventory is now at a low level
            if (inventory.isLowStock()) {
                logger.warn("Low stock alert for product ID: {}. Current quantity: {}, Reorder level: {}", 
                        productId, inventory.getQuantity(), inventory.getReorderLevel());
                // TODO: Trigger notification for low stock levels
            }
        } catch (IllegalArgumentException e) {
            logger.error("Failed to update stock for product ID: {}: {}", productId, e.getMessage());
            throw e;
        }
    }

    /**
     * Reserves stock for an order
     *
     * @param productId The product ID
     * @param quantity The quantity to reserve
     * @return true if reservation was successful
     * @throws ProductNotFoundException if the product doesn't exist
     * @throws InsufficientStockException if there is not enough available stock
     * @throws IllegalArgumentException if the quantity is invalid
     */
    @Transactional
    public boolean reserveStock(Long productId, int quantity) {
        logger.debug("Reserving {} units for product ID: {}", quantity, productId);

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reserve must be positive");
        }

        // Find inventory for the product
        Inventory inventory = findInventoryByProductId(productId);
        
        try {
            // Try to reserve the stock
            boolean reserved = inventory.reserveStock(quantity);
            
            // Save the updated inventory
            inventoryRepository.save(inventory);
            logger.info("Reserved {} units for product ID: {}. New reserved quantity: {}", 
                    quantity, productId, inventory.getReservedQuantity());
            
            return reserved;
        } catch (InsufficientStockException e) {
            logger.warn("Insufficient stock for product ID: {}. Requested: {}, Available: {}", 
                    productId, quantity, inventory.getAvailableQuantity());
            throw e;
        }
    }

    /**
     * Releases reserved stock
     *
     * @param productId The product ID
     * @param quantity The quantity to release from reservation
     * @throws ProductNotFoundException if the product doesn't exist
     * @throws IllegalArgumentException if the quantity is invalid or exceeds reserved quantity
     */
    @Transactional
    public void releaseStock(Long productId, int quantity) {
        logger.debug("Releasing {} units for product ID: {}", quantity, productId);

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to release must be positive");
        }

        // Find inventory for the product
        Inventory inventory = findInventoryByProductId(productId);
        
        try {
            // Release the reserved stock
            inventory.releaseReservedStock(quantity);
            
            // Save the updated inventory
            inventoryRepository.save(inventory);
            logger.info("Released {} units for product ID: {}. New reserved quantity: {}", 
                    quantity, productId, inventory.getReservedQuantity());
        } catch (IllegalArgumentException e) {
            logger.error("Failed to release stock for product ID: {}: {}", productId, e.getMessage());
            throw e;
        }
    }

    /**
     * Checks if sufficient stock is available
     *
     * @param productId The product ID
     * @param quantity The quantity to check
     * @return true if sufficient stock is available, false otherwise
     * @throws ProductNotFoundException if the product doesn't exist
     */
    public boolean checkAvailability(Long productId, int quantity) {
        logger.debug("Checking availability of {} units for product ID: {}", quantity, productId);

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        // Find inventory for the product
        Inventory inventory = findInventoryByProductId(productId);
        
        // Check if sufficient stock is available
        boolean isAvailable = inventory.getAvailableQuantity() >= quantity;
        
        logger.debug("Availability check for product ID: {}: {} (requested: {}, available: {})", 
                productId, isAvailable, quantity, inventory.getAvailableQuantity());
                
        return isAvailable;
    }

    /**
     * Gets products with low stock (where quantity is below reorder level)
     *
     * @return List of inventory DTOs for products with low stock
     */
    public List<InventoryDto> getLowStockProducts() {
        logger.debug("Fetching low stock products");
        
        List<Inventory> lowStockInventory = inventoryRepository.findByQuantityLessThanReorderLevel();
        
        logger.info("Found {} products with low stock", lowStockInventory.size());
        
        return InventoryMapper.toDtoList(lowStockInventory);
    }

    /**
     * Gets inventory records by location
     *
     * @param location The storage location
     * @return List of inventory DTOs for the specified location
     */
    public List<InventoryDto> getInventoryByLocation(String location) {
        logger.debug("Fetching inventory for location: {}", location);
        
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be null or empty");
        }
        
        List<Inventory> inventoryList = inventoryRepository.findByLocation(location);
        
        logger.info("Found {} inventory records at location: {}", inventoryList.size(), location);
        
        return InventoryMapper.toDtoList(inventoryList);
    }

    /**
     * Helper method to find inventory by product ID
     *
     * @param productId The product ID
     * @return The inventory entity
     * @throws ProductNotFoundException if the product doesn't exist
     * @throws IllegalArgumentException if the product has no inventory record
     */
    private Inventory findInventoryByProductId(Long productId) {
        // Verify product exists
        getProductEntityById(productId);

        // Find inventory for the product
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("No inventory found for product ID: " + productId));
    }

    /**
     * Helper method to get product entity by ID
     *
     * @param productId The product ID
     * @return The product entity
     * @throws ProductNotFoundException if the product doesn't exist
     */
    private Product getProductEntityById(Long productId) {
        // This will throw ProductNotFoundException if the product doesn't exist
        productService.getProductById(productId);

        // Use a direct repository call to get the Product entity
        return productService.getProductEntityById(productId);
    }

    /**
     * Validates inventory data
     *
     * @param inventoryDto The inventory data to validate
     * @throws IllegalArgumentException if the inventory data is invalid
     */
    private void validateInventoryData(InventoryDto inventoryDto) {
        if (inventoryDto == null) {
            throw new IllegalArgumentException("Inventory data cannot be null");
        }

        if (inventoryDto.getProductId() == null) {
            throw new IllegalArgumentException("Product ID is required");
        }

        if (inventoryDto.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        if (inventoryDto.getReservedQuantity() < 0) {
            throw new IllegalArgumentException("Reserved quantity cannot be negative");
        }

        if (inventoryDto.getReservedQuantity() > inventoryDto.getQuantity()) {
            throw new IllegalArgumentException("Reserved quantity cannot exceed total quantity");
        }

        if (inventoryDto.getReorderLevel() < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative");
        }
    }
    
    /**
     * Gets all inventory records in the system
     *
     * @return List of all inventory DTOs
     */
    public List<InventoryDto> getAllInventory() {
        logger.debug("Fetching all inventory records");
        
        List<Inventory> inventoryList = inventoryRepository.findAll();
        
        return InventoryMapper.toDtoList(inventoryList);
    }
    
    /**
     * Gets products that need reordering (stock below or at reorder level)
     *
     * @return List of inventory DTOs for products that need reordering
     */
    public List<InventoryDto> getProductsNeedingReorder() {
        logger.debug("Fetching products that need reordering");
        
        return getLowStockProducts();
    }
    
    /**
     * Gets products with zero inventory
     *
     * @return List of inventory DTOs for products with zero stock
     */
    public List<InventoryDto> getOutOfStockProducts() {
        logger.debug("Fetching out of stock products");
        
        List<Inventory> outOfStock = inventoryRepository.findByQuantityLessThanEqual(0);
        
        logger.info("Found {} out of stock products", outOfStock.size());
        
        return InventoryMapper.toDtoList(outOfStock);
    }

    /**
     * Gets products with low available quantity (quantity - reserved quantity)
     *
     * @return List of inventory DTOs with low available stock
     */
    public List<InventoryDto> getLowAvailabilityProducts() {
        logger.debug("Fetching products with low available stock");
        
        List<Inventory> lowAvailability = inventoryRepository.findByLowAvailableQuantity(LOW_STOCK_THRESHOLD);
        
        logger.info("Found {} products with low available stock", lowAvailability.size());
        
        return InventoryMapper.toDtoList(lowAvailability);
    }
    
    // TODO: Add batch update methods for more efficient inventory operations
    
    // TODO: Implement inventory history tracking for audit purposes
    
    // FIXME: Add proper exception handling for concurrent inventory modifications
    
    // FIXME: Need to handle integration with order processing system for automatic reservations
}