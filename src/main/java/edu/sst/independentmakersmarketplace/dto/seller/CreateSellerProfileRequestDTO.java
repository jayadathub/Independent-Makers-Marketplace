package edu.sst.independentmakersmarketplace.dto.seller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class CreateSellerProfileRequestDTO {

    @NotBlank(message = "Shop name is required and must not be blank")
    @Size(min = 2, max = 100, message = "Shop name must be between 2 and 100 characters")
    private String shopName;

    @NotBlank(message = "Contact email is required and must not be blank")
    @Email(message = "Contact email must be a valid email address")
    @Size(max = 255, message = "Contact email must not exceed 255 characters")
    private String contactEmail;

    @NotBlank(message = "Shop description is required and must not be blank")
    @Size(max = 2000, message = "Shop description must not exceed 2000 characters")
    private String shopDescription;

    @NotEmpty(message = "At least one maker category is required")
    private List<
            @NotBlank(message = "Maker category must not be blank")
            @Size(max = 100, message = "Maker category must not exceed 100 characters")
            String> makerCategories;

    public CreateSellerProfileRequestDTO() {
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
}
