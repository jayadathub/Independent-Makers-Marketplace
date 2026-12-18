package edu.sst.independentmakersmarketplace.dto.product;

import edu.sst.independentmakersmarketplace.entity.Product;

import java.time.LocalDateTime;
import java.util.List;

public class ProductResponseDTO {

    private Long id;
    private String productName;
    private String description;
    private List<String> categoryTags;
    private Long sellerId;
    private String sellerShopName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProductResponseDTO() {
    }

    public static ProductResponseDTO from(Product product) {
        ProductResponseDTO response = new ProductResponseDTO();
        response.id = product.getId();
        response.productName = product.getProductName();
        response.description = product.getDescription();
        response.categoryTags = product.getCategoryTags() != null
                ? product.getCategoryTags().stream().sorted().toList()
                : List.of();
        if (product.getSeller() != null) {
            response.sellerId = product.getSeller().getId();
            response.sellerShopName = product.getSeller().getShopName();
        }
        response.createdAt = product.getCreatedAt();
        response.updatedAt = product.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getCategoryTags() {
        return categoryTags;
    }

    public void setCategoryTags(List<String> categoryTags) {
        this.categoryTags = categoryTags;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public String getSellerShopName() {
        return sellerShopName;
    }

    public void setSellerShopName(String sellerShopName) {
        this.sellerShopName = sellerShopName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
