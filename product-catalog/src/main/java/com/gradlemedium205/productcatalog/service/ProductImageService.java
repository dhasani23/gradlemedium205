package com.gradlemedium205.productcatalog.service;

import com.gradlemedium205.productcatalog.entity.Product;
import com.gradlemedium205.productcatalog.entity.ProductImage;
import com.gradlemedium205.productcatalog.exception.ProductNotFoundException;
import com.gradlemedium205.productcatalog.repository.ProductImageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Product image service handling image upload, storage, and retrieval operations.
 * This service provides methods for managing product images including uploading,
 * retrieving, deleting, and ordering product images.
 */
@Service
public class ProductImageService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductImageService.class);
    
    private static final String PRIMARY_IMAGE_TYPE = "PRIMARY";
    private static final String SECONDARY_IMAGE_TYPE = "SECONDARY";
    private static final long MAX_IMAGE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB
    private static final String[] ALLOWED_IMAGE_TYPES = {"image/jpeg", "image/png", "image/gif", "image/webp"};
    
    private final ProductImageRepository productImageRepository;
    private final ProductService productService;
    
    /**
     * Constructor for ProductImageService.
     * 
     * @param productImageRepository Repository for product image entity
     * @param productService Service for product operations
     */
    @Autowired
    public ProductImageService(ProductImageRepository productImageRepository, ProductService productService) {
        this.productImageRepository = productImageRepository;
        this.productService = productService;
    }
    
    /**
     * Uploads a product image and associates it with a product.
     * 
     * @param productId ID of the product
     * @param imageData Raw image data bytes
     * @param imageType Content type of the image (e.g., "image/jpeg")
     * @return URL of the stored image
     * @throws ProductNotFoundException if the product doesn't exist
     * @throws IllegalArgumentException if the image data is invalid
     * @throws IOException if image processing fails
     */
    @Transactional
    public String uploadImage(Long productId, byte[] imageData, String imageType) {
        logger.debug("Uploading image for product ID: {}", productId);
        
        // Validate inputs
        if (productId == null || imageData == null || imageData.length == 0) {
            throw new IllegalArgumentException("Product ID and image data are required");
        }
        
        if (!validateImage(imageData)) {
            throw new IllegalArgumentException("Invalid image data");
        }
        
        // Check if image type is supported
        if (!isValidImageType(imageType)) {
            throw new IllegalArgumentException("Unsupported image type: " + imageType);
        }
        
        try {
            // Get the product entity
            Product product = getProductEntityById(productId);
            
            // Generate unique image file name
            String fileName = generateImageFileName(productId, imageType);
            
            // TODO: Store image in a file system or cloud storage service
            String imageUrl = "https://storage.example.com/products/" + fileName;
            
            // Check if this is the first image for the product
            boolean isFirstImage = productImageRepository.countByProductId(productId) == 0;
            String imageTypeCategory = isFirstImage ? PRIMARY_IMAGE_TYPE : SECONDARY_IMAGE_TYPE;
            
            // Create image entity
            ProductImage productImage = new ProductImage();
            productImage.setProduct(product);
            productImage.setImageUrl(imageUrl);
            productImage.setImageType(imageTypeCategory);
            productImage.setImageSize(imageData.length);
            
            // Set default alt text based on product name
            productImage.setAltText(product.getName() + " image");
            
            // Set display order (primary image is 0, others are ordered by ID)
            int displayOrder = isFirstImage ? 0 : (int) productImageRepository.countByProductId(productId);
            productImage.setDisplayOrder(displayOrder);
            
            // TODO: Extract image dimensions and set them
            productImage.setDimensions("1024x768"); // Default dimensions as placeholder
            
            // Set audit timestamps
            productImage.setCreatedAt(LocalDateTime.now());
            productImage.setUpdatedAt(LocalDateTime.now());
            
            // Save image metadata to database
            ProductImage savedImage = productImageRepository.save(productImage);
            logger.info("Uploaded image for product ID: {}, image ID: {}", productId, savedImage.getId());
            
            return imageUrl;
        } catch (Exception e) {
            logger.error("Failed to upload image for product ID: {}", productId, e);
            throw new RuntimeException("Failed to upload image", e);
        }
    }
    
    /**
     * Gets all images for a product.
     * 
     * @param productId ID of the product
     * @return List of product images ordered by display order
     * @throws ProductNotFoundException if the product doesn't exist
     */
    public List<ProductImage> getProductImages(Long productId) {
        logger.debug("Getting images for product ID: {}", productId);
        
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        // Verify product exists
        if (!productExists(productId)) {
            throw new ProductNotFoundException(productId.toString());
        }
        
        // Get images ordered by display order
        List<ProductImage> images = productImageRepository.findByProductIdOrderByDisplayOrder(productId);
        
        logger.debug("Found {} images for product ID: {}", images.size(), productId);
        return images;
    }
    
    /**
     * Gets the primary image for a product.
     * 
     * @param productId ID of the product
     * @return Primary product image or null if none exists
     * @throws ProductNotFoundException if the product doesn't exist
     */
    public ProductImage getPrimaryImage(Long productId) {
        logger.debug("Getting primary image for product ID: {}", productId);
        
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        // Verify product exists
        if (!productExists(productId)) {
            throw new ProductNotFoundException(productId.toString());
        }
        
        // Try to find primary image
        Optional<ProductImage> primaryImage = productImageRepository.findFirstByProductIdAndImageType(
                productId, PRIMARY_IMAGE_TYPE);
        
        if (!primaryImage.isPresent()) {
            logger.warn("No primary image found for product ID: {}", productId);
            return null;
        }
        
        return primaryImage.get();
    }
    
    /**
     * Deletes a product image.
     * 
     * @param imageId ID of the image to delete
     * @throws IllegalArgumentException if image ID is null
     */
    @Transactional
    public void deleteImage(Long imageId) {
        logger.debug("Deleting image with ID: {}", imageId);
        
        if (imageId == null) {
            throw new IllegalArgumentException("Image ID cannot be null");
        }
        
        // Find the image
        Optional<ProductImage> imageOptional = productImageRepository.findById(imageId);
        
        if (!imageOptional.isPresent()) {
            logger.warn("Image not found with ID: {}", imageId);
            return; // Nothing to delete
        }
        
        ProductImage image = imageOptional.get();
        Long productId = image.getProduct().getId();
        boolean isPrimary = PRIMARY_IMAGE_TYPE.equalsIgnoreCase(image.getImageType());
        
        // Delete the image from storage
        // TODO: Implement deletion from file system or cloud storage
        
        // Delete from database
        productImageRepository.deleteById(imageId);
        
        // If this was a primary image, set another image as primary if available
        if (isPrimary) {
            updatePrimaryImageAfterDeletion(productId);
        }
        
        // Reorder remaining images
        reorderImagesAfterDeletion(productId);
        
        logger.info("Deleted image with ID: {}", imageId);
    }
    
    /**
     * Updates the display order of product images.
     * 
     * @param productId ID of the product
     * @param imageOrders Map of image IDs to their new display orders
     * @throws ProductNotFoundException if the product doesn't exist
     */
    @Transactional
    public void updateImageOrder(Long productId, Map<Long, Integer> imageOrders) {
        logger.debug("Updating image order for product ID: {}", productId);
        
        if (productId == null || imageOrders == null || imageOrders.isEmpty()) {
            throw new IllegalArgumentException("Product ID and image orders are required");
        }
        
        // Verify product exists
        if (!productExists(productId)) {
            throw new ProductNotFoundException(productId.toString());
        }
        
        // Get all images for the product
        List<ProductImage> images = productImageRepository.findByProductId(productId);
        
        // Map of image ID to image object
        Map<Long, ProductImage> imageMap = images.stream()
                .collect(Collectors.toMap(ProductImage::getId, image -> image));
        
        // Update display order for each image in the map
        for (Map.Entry<Long, Integer> entry : imageOrders.entrySet()) {
            Long imageId = entry.getKey();
            Integer order = entry.getValue();
            
            if (imageMap.containsKey(imageId)) {
                ProductImage image = imageMap.get(imageId);
                image.setDisplayOrder(order);
                image.setUpdatedAt(LocalDateTime.now());
                productImageRepository.save(image);
            } else {
                logger.warn("Image ID {} does not belong to product ID {}", imageId, productId);
            }
        }
        
        logger.info("Updated image order for product ID: {}", productId);
    }
    
    /**
     * Sets an image as the primary image for a product.
     * 
     * @param imageId ID of the image to set as primary
     * @throws IllegalArgumentException if image ID is null
     */
    @Transactional
    public void setAsPrimary(Long imageId) {
        logger.debug("Setting image with ID {} as primary", imageId);
        
        if (imageId == null) {
            throw new IllegalArgumentException("Image ID cannot be null");
        }
        
        // Find the image
        Optional<ProductImage> imageOptional = productImageRepository.findById(imageId);
        
        if (!imageOptional.isPresent()) {
            throw new IllegalArgumentException("Image not found with ID: " + imageId);
        }
        
        ProductImage newPrimaryImage = imageOptional.get();
        Long productId = newPrimaryImage.getProduct().getId();
        
        // Find current primary image, if any
        Optional<ProductImage> currentPrimaryOptional = productImageRepository.findFirstByProductIdAndImageType(
                productId, PRIMARY_IMAGE_TYPE);
        
        // Update current primary image to secondary
        if (currentPrimaryOptional.isPresent()) {
            ProductImage currentPrimary = currentPrimaryOptional.get();
            
            // Skip if this is already the primary image
            if (currentPrimary.getId().equals(imageId)) {
                logger.debug("Image {} is already the primary image", imageId);
                return;
            }
            
            currentPrimary.setImageType(SECONDARY_IMAGE_TYPE);
            currentPrimary.setUpdatedAt(LocalDateTime.now());
            productImageRepository.save(currentPrimary);
        }
        
        // Set new image as primary
        newPrimaryImage.setImageType(PRIMARY_IMAGE_TYPE);
        newPrimaryImage.setDisplayOrder(0); // Primary image gets display order 0
        newPrimaryImage.setUpdatedAt(LocalDateTime.now());
        productImageRepository.save(newPrimaryImage);
        
        // Reorder other images
        reorderImagesAfterSettingPrimary(productId, imageId);
        
        logger.info("Set image with ID {} as primary for product ID {}", imageId, productId);
    }
    
    /**
     * Validates image data.
     * 
     * @param imageData Raw image data bytes
     * @return true if the image data is valid, false otherwise
     */
    public boolean validateImage(byte[] imageData) {
        if (imageData == null || imageData.length == 0) {
            logger.warn("Image validation failed: empty image data");
            return false;
        }
        
        // Check file size
        if (imageData.length > MAX_IMAGE_SIZE_BYTES) {
            logger.warn("Image validation failed: file too large ({} bytes)", imageData.length);
            return false;
        }
        
        // TODO: Implement more sophisticated image validation
        // Check image format, dimensions, etc.
        
        return true;
    }
    
    /**
     * Checks if the image type is valid.
     * 
     * @param imageType Content type of the image
     * @return true if the image type is valid, false otherwise
     */
    private boolean isValidImageType(String imageType) {
        if (StringUtils.isEmpty(imageType)) {
            return false;
        }
        
        for (String allowedType : ALLOWED_IMAGE_TYPES) {
            if (allowedType.equalsIgnoreCase(imageType)) {
                return true;
            }
        }
        
        logger.warn("Unsupported image type: {}", imageType);
        return false;
    }
    
    /**
     * Generates a unique file name for an image.
     * 
     * @param productId ID of the product
     * @param imageType Content type of the image
     * @return Generated file name
     */
    private String generateImageFileName(Long productId, String imageType) {
        String extension = getFileExtensionFromType(imageType);
        String timestamp = Long.toString(System.currentTimeMillis());
        String randomPart = UUID.randomUUID().toString().substring(0, 8);
        
        return String.format("product-%d-%s-%s.%s", productId, timestamp, randomPart, extension);
    }
    
    /**
     * Gets the file extension from content type.
     * 
     * @param imageType Content type of the image
     * @return File extension
     */
    private String getFileExtensionFromType(String imageType) {
        if (imageType == null) {
            return "jpg"; // Default extension
        }
        
        switch (imageType.toLowerCase()) {
            case "image/jpeg":
            case "image/jpg":
                return "jpg";
            case "image/png":
                return "png";
            case "image/gif":
                return "gif";
            case "image/webp":
                return "webp";
            default:
                return "jpg"; // Default extension
        }
    }
    
    /**
     * Gets a product entity by ID.
     * 
     * @param productId ID of the product
     * @return Product entity
     * @throws ProductNotFoundException if the product doesn't exist
     */
    private Product getProductEntityById(Long productId) {
        try {
            return productService.getProductById(productId)
                    .toEntity(); // TODO: Implement this method in ProductDto or use ProductMapper
        } catch (Exception e) {
            logger.error("Failed to get product entity with ID: {}", productId, e);
            throw new ProductNotFoundException(productId.toString());
        }
    }
    
    /**
     * Checks if a product exists.
     * 
     * @param productId ID of the product
     * @return true if the product exists, false otherwise
     */
    private boolean productExists(Long productId) {
        try {
            productService.getProductById(productId);
            return true;
        } catch (ProductNotFoundException e) {
            return false;
        }
    }
    
    /**
     * Updates the primary image after deletion.
     * If a primary image was deleted, this sets another image as primary.
     * 
     * @param productId ID of the product
     */
    private void updatePrimaryImageAfterDeletion(Long productId) {
        List<ProductImage> remainingImages = productImageRepository.findByProductId(productId);
        
        if (!remainingImages.isEmpty()) {
            // Set the first remaining image as primary
            ProductImage newPrimary = remainingImages.get(0);
            newPrimary.setImageType(PRIMARY_IMAGE_TYPE);
            newPrimary.setDisplayOrder(0);
            newPrimary.setUpdatedAt(LocalDateTime.now());
            productImageRepository.save(newPrimary);
            
            logger.info("Set image ID {} as new primary for product ID {} after deletion", 
                    newPrimary.getId(), productId);
        }
    }
    
    /**
     * Reorders images after deletion to ensure sequential order.
     * 
     * @param productId ID of the product
     */
    private void reorderImagesAfterDeletion(Long productId) {
        List<ProductImage> images = productImageRepository.findByProductIdOrderByDisplayOrder(productId);
        
        // Reorder images sequentially
        for (int i = 0; i < images.size(); i++) {
            ProductImage image = images.get(i);
            if (image.getDisplayOrder() != i) {
                image.setDisplayOrder(i);
                image.setUpdatedAt(LocalDateTime.now());
                productImageRepository.save(image);
            }
        }
    }
    
    /**
     * Reorders images after setting a new primary image.
     * 
     * @param productId ID of the product
     * @param primaryImageId ID of the new primary image
     */
    private void reorderImagesAfterSettingPrimary(Long productId, Long primaryImageId) {
        List<ProductImage> images = productImageRepository.findByProductId(productId);
        
        // Sort non-primary images by their current display order
        List<ProductImage> nonPrimaryImages = images.stream()
                .filter(img -> !img.getId().equals(primaryImageId))
                .sorted(Comparator.comparingInt(ProductImage::getDisplayOrder))
                .collect(Collectors.toList());
        
        // Assign display orders 1, 2, 3, etc. to non-primary images
        int order = 1;
        for (ProductImage image : nonPrimaryImages) {
            image.setDisplayOrder(order++);
            image.setUpdatedAt(LocalDateTime.now());
            productImageRepository.save(image);
        }
    }
    
    // TODO: Implement batch upload method for multiple images
    
    // TODO: Implement image resizing and thumbnail generation
    
    // FIXME: Improve error handling for image processing operations
}