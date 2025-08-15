package com.gradlemedium205.productcatalog.repository;

import com.gradlemedium205.productcatalog.entity.Inventory;
import com.gradlemedium205.productcatalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Inventory entity with stock tracking and availability queries.
 * <p>
 * This interface provides methods for managing product inventory data, including
 * finding inventory by product, checking stock levels, updating quantities,
 * and querying inventory based on location or stock level criteria.
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    
    /**
     * Finds inventory by product ID
     *
     * @param productId the product ID to search for
     * @return an Optional containing the inventory if found
     */
    Optional<Inventory> findByProductId(Long productId);
    
    /**
     * Finds inventory by product
     *
     * @param product the product to search for
     * @return an Optional containing the inventory if found
     */
    Optional<Inventory> findByProduct(Product product);
    
    /**
     * Finds inventory with quantity less than or equal to specified value
     *
     * @param quantity the threshold quantity
     * @return a list of inventory items with quantity <= specified value
     */
    List<Inventory> findByQuantityLessThanEqual(int quantity);
    
    /**
     * Finds inventory below reorder level (where quantity <= reorderLevel)
     *
     * @return a list of inventory items below their respective reorder levels
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.reorderLevel")
    List<Inventory> findByQuantityLessThanReorderLevel();
    
    /**
     * Finds inventory by location
     *
     * @param location the storage location to search for
     * @return a list of inventory items at the specified location
     */
    List<Inventory> findByLocation(String location);
    
    /**
     * Updates inventory quantity for a specific product
     *
     * @param productId the product ID to update
     * @param quantity the new quantity value
     * @return number of rows affected
     */
    @Modifying
    @Transactional
    @Query("UPDATE Inventory i SET i.quantity = :quantity WHERE i.product.id = :productId")
    int updateQuantity(@Param("productId") Long productId, @Param("quantity") int quantity);
    
    /**
     * Updates reserved quantity for a specific product
     *
     * @param productId the product ID to update
     * @param reservedQuantity the new reserved quantity value
     * @return number of rows affected
     */
    @Modifying
    @Transactional
    @Query("UPDATE Inventory i SET i.reservedQuantity = :reservedQuantity WHERE i.product.id = :productId")
    int updateReservedQuantity(@Param("productId") Long productId, @Param("reservedQuantity") int reservedQuantity);
    
    /**
     * Finds inventory with zero or low available quantity
     * (where available quantity = quantity - reservedQuantity)
     *
     * @param threshold the threshold for low available quantity
     * @return a list of inventory items with low available quantity
     */
    @Query("SELECT i FROM Inventory i WHERE (i.quantity - i.reservedQuantity) <= :threshold")
    List<Inventory> findByLowAvailableQuantity(@Param("threshold") int threshold);
    
    /**
     * Finds inventory with available quantity above specified threshold
     *
     * @param threshold the threshold for available quantity
     * @return a list of inventory items with available quantity above threshold
     */
    @Query("SELECT i FROM Inventory i WHERE (i.quantity - i.reservedQuantity) > :threshold")
    List<Inventory> findByAvailableQuantityGreaterThan(@Param("threshold") int threshold);
    
    /**
     * Counts number of products with stock below their reorder levels
     *
     * @return count of inventory items below reorder level
     */
    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.quantity <= i.reorderLevel")
    long countItemsBelowReorderLevel();
    
    // TODO: Add methods for batch inventory updates
    
    // FIXME: Consider optimizing queries for large inventory systems
}