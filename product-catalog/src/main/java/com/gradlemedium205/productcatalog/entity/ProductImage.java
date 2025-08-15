package com.gradlemedium205.productcatalog.entity;

import com.gradlemedium205.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * Product image entity storing image URLs and metadata for product visual representation.
 * This class manages product image information including URLs, types, and display attributes.
 */
@Entity
@Table(name = "product_images")
public class ProductImage extends BaseEntity {

    /**
     * The reference to the associated product
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * URL pointing to the image resource
     */
    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    /**
     * Type of image (PRIMARY, SECONDARY, THUMBNAIL)
     */
    @Column(name = "image_type", nullable = false)
    private String imageType;

    /**
     * Alternative text for accessibility and SEO
     */
    @Column(name = "alt_text")
    private String altText;

    /**
     * Display order for sorting multiple images
     */
    @Column(name = "display_order")
    private int displayOrder;

    /**
     * Size of the image in bytes
     */
    @Column(name = "image_size")
    private long imageSize;

    /**
     * Image dimensions in format "width x height"
     */
    @Column(name = "dimensions")
    private String dimensions;

    /**
     * Default constructor
     */
    public ProductImage() {
        // Required by JPA
    }

    /**
     * Constructor with basic parameters
     *
     * @param product    the associated product
     * @param imageUrl   URL of the image
     * @param imageType  type of image (PRIMARY, SECONDARY, THUMBNAIL)
     */
    public ProductImage(Product product, String imageUrl, String imageType) {
        this.product = product;
        this.imageUrl = imageUrl;
        this.imageType = imageType;
    }

    /**
     * Constructor with all parameters
     *
     * @param product      the associated product
     * @param imageUrl     URL of the image
     * @param imageType    type of image (PRIMARY, SECONDARY, THUMBNAIL)
     * @param altText      alternative text for accessibility
     * @param displayOrder display order for sorting
     * @param imageSize    size of image in bytes
     * @param dimensions   image dimensions
     */
    public ProductImage(Product product, String imageUrl, String imageType, 
                      String altText, int displayOrder, long imageSize, String dimensions) {
        this.product = product;
        this.imageUrl = imageUrl;
        this.imageType = imageType;
        this.altText = altText;
        this.displayOrder = displayOrder;
        this.imageSize = imageSize;
        this.dimensions = dimensions;
    }

    /**
     * Gets the product associated with this image
     *
     * @return the product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Sets the product associated with this image
     *
     * @param product the product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Gets the image URL
     *
     * @return the image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Sets the image URL
     *
     * @param imageUrl the image URL to set
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * Gets the image type
     *
     * @return the image type
     */
    public String getImageType() {
        return imageType;
    }

    /**
     * Sets the image type
     *
     * @param imageType the image type to set
     */
    public void setImageType(String imageType) {
        this.imageType = imageType;
    }

    /**
     * Gets alternative text for accessibility
     *
     * @return the alternative text
     */
    public String getAltText() {
        return altText;
    }

    /**
     * Sets alternative text for accessibility
     *
     * @param altText the alternative text to set
     */
    public void setAltText(String altText) {
        this.altText = altText;
    }

    /**
     * Gets the display order for sorting
     *
     * @return the display order
     */
    public int getDisplayOrder() {
        return displayOrder;
    }

    /**
     * Sets the display order for sorting
     *
     * @param displayOrder the display order to set
     */
    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    /**
     * Gets the image size in bytes
     *
     * @return the image size
     */
    public long getImageSize() {
        return imageSize;
    }

    /**
     * Sets the image size in bytes
     *
     * @param imageSize the image size to set
     */
    public void setImageSize(long imageSize) {
        this.imageSize = imageSize;
    }

    /**
     * Gets the image dimensions
     *
     * @return the image dimensions
     */
    public String getDimensions() {
        return dimensions;
    }

    /**
     * Sets the image dimensions
     *
     * @param dimensions the image dimensions to set
     */
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    /**
     * Checks if this image is the primary product image
     *
     * @return true if this is the primary image, false otherwise
     */
    public boolean isPrimary() {
        return "PRIMARY".equalsIgnoreCase(imageType);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ProductImage that = (ProductImage) o;
        return displayOrder == that.displayOrder &&
               imageSize == that.imageSize &&
               Objects.equals(imageUrl, that.imageUrl) &&
               Objects.equals(imageType, that.imageType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), imageUrl, imageType, displayOrder, imageSize);
    }

    @Override
    public String toString() {
        return "ProductImage{" +
                "id=" + getId() +
                ", imageUrl='" + imageUrl + '\'' +
                ", imageType='" + imageType + '\'' +
                ", displayOrder=" + displayOrder +
                ", dimensions='" + dimensions + '\'' +
                '}';
    }

    /**
     * Creates a builder for ProductImage
     * 
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder pattern implementation for ProductImage
     */
    public static class Builder {
        private Product product;
        private String imageUrl;
        private String imageType;
        private String altText;
        private int displayOrder;
        private long imageSize;
        private String dimensions;

        public Builder product(Product product) {
            this.product = product;
            return this;
        }

        public Builder imageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }

        public Builder imageType(String imageType) {
            this.imageType = imageType;
            return this;
        }

        public Builder altText(String altText) {
            this.altText = altText;
            return this;
        }

        public Builder displayOrder(int displayOrder) {
            this.displayOrder = displayOrder;
            return this;
        }

        public Builder imageSize(long imageSize) {
            this.imageSize = imageSize;
            return this;
        }

        public Builder dimensions(String dimensions) {
            this.dimensions = dimensions;
            return this;
        }

        public ProductImage build() {
            // TODO: Add validation to ensure required fields are set
            return new ProductImage(product, imageUrl, imageType, altText, displayOrder, imageSize, dimensions);
        }
    }
}