package edu.sst.independentmakersmarketplace.dto.seller;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;

import java.time.LocalDateTime;
import java.util.List;

public class SellerProfileResponseDTO {

    private Long id;
    private String shopName;
    private String contactEmail;
    private String shopDescription;
    private List<String> makerCategories;
    private int productCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SellerProfileResponseDTO() {
    }

    public static SellerProfileResponseDTO from(SellerProfile sellerProfile) {
        SellerProfileResponseDTO response = new SellerProfileResponseDTO();
        response.id = sellerProfile.getId();
        response.shopName = sellerProfile.getShopName();
        response.contactEmail = sellerProfile.getContactEmail();
        response.shopDescription = sellerProfile.getShopDescription();
        response.makerCategories = sellerProfile.getMakerCategories() != null
                ? sellerProfile.getMakerCategories().stream().sorted().toList()
                : List.of();
        response.productCount = sellerProfile.getProductCount();
        response.createdAt = sellerProfile.getCreatedAt();
        response.updatedAt = sellerProfile.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getShopDescription() {
        return shopDescription;
    }

    public void setShopDescription(String shopDescription) {
        this.shopDescription = shopDescription;
    }

    public List<String> getMakerCategories() {
        return makerCategories;
    }

    public void setMakerCategories(List<String> makerCategories) {
        this.makerCategories = makerCategories;
    }

    public int getProductCount() {
        return productCount;
    }

    public void setProductCount(int productCount) {
        this.productCount = productCount;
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
