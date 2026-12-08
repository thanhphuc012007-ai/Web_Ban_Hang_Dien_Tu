package com.electronicstore.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Form Data Binding cho chuc nang Admin them moi san pham (Y4 - Create).
 */
public class ProductForm {

    @NotBlank(message = "{validation.product.name.blank}")
    @Size(max = 150, message = "{validation.product.name.size}")
    private String name;

    @NotBlank(message = "{validation.product.category.blank}")
    private String category;

    @NotBlank(message = "{validation.product.brand.blank}")
    private String brand;

    @NotNull(message = "{validation.product.price.blank}")
    @Min(value = 1, message = "{validation.product.price.min}")
    private Long price;

    @NotNull(message = "{validation.product.originalPrice.blank}")
    @Min(value = 0, message = "{validation.product.originalPrice.min}")
    private Long originalPrice;

    private String imageUrl;

    @NotBlank(message = "{validation.product.shortDescription.blank}")
    @Size(max = 255, message = "{validation.product.shortDescription.size}")
    private String shortDescription;

    @NotBlank(message = "{validation.product.description.blank}")
    private String description;

    private String specsText;

    private boolean featured;

    private boolean inStock = true;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public Long getPrice() {
        return price;
    }

    public void setPrice(Long price) {
        this.price = price;
    }

    public Long getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(Long originalPrice) {
        this.originalPrice = originalPrice;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSpecsText() {
        return specsText;
    }

    public void setSpecsText(String specsText) {
        this.specsText = specsText;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isInStock() {
        return inStock;
    }

    public void setInStock(boolean inStock) {
        this.inStock = inStock;
    }
}
