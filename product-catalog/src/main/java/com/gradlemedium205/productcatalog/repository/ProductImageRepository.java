package com.gradlemedium205.productcatalog.repository;

import com.gradlemedium205.productcatalog.entity.Product;
import com.gradlemedium205.productcatalog.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ProductImage entity managing product image data access.
 * Provides methods to find, delete, and count product images based on various criteria.
 */
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    /**
     * Finds all images associated with a specific product ID.
     *
     * @param productId the ID of the product
     * @return list of product images for the given product ID
     */
    List<ProductImage> findByProductId(Long productId);

    /**
     * Finds all images associated with a specific product entity.
     *
     * @param product the product entity
     * @return list of product images for the given product
     */
    List<ProductImage> findByProduct(Product product);

    /**
     * Finds images of a specific type for a given product ID.
     * Image types can be: PRIMARY, SECONDARY, THUMBNAIL, etc.
     *
     * @param productId the ID of the product
     * @param imageType the type of image to find
     * @return list of product images matching the criteria
     */
    List<ProductImage> findByProductIdAndImageType(Long productId, String imageType);

    /**
     * Finds images for a specific product ordered by their display order.
     * This is useful for retrieving images in the correct display sequence.
     *
     * @param productId the ID of the product
     * @return ordered list of product images
     */
    List<ProductImage> findByProductIdOrderByDisplayOrder(Long productId);

    /**
     * Finds the first image of a specific type for a given product ID.
     * Useful for getting a single representative image of a particular type.
     * 
     * @param productId the ID of the product
     * @param imageType the type of image to find
     * @return optional containing the first matching image or empty if none exists
     */
    Optional<ProductImage> findFirstByProductIdAndImageType(Long productId, String imageType);

    /**
     * Deletes all images associated with a specific product ID.
     * This is typically used when a product is deleted.
     *
     * @param productId the ID of the product
     */
    void deleteByProductId(Long productId);

    /**
     * Counts the total number of images associated with a specific product ID.
     *
     * @param productId the ID of the product
     * @return the count of images for the given product ID
     */
    long countByProductId(Long productId);
    
    // TODO: Add method to find images by multiple product IDs for batch processing
    
    // FIXME: Consider adding pagination support for products with large numbers of images
}