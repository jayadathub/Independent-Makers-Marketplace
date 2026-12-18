package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.product.ProductResponseDTO;
import edu.sst.independentmakersmarketplace.dto.seller.CreateSellerProfileRequestDTO;
import edu.sst.independentmakersmarketplace.dto.seller.PatchSellerProfileRequestDTO;
import edu.sst.independentmakersmarketplace.dto.seller.SellerProfileResponseDTO;
import edu.sst.independentmakersmarketplace.dto.seller.UpdateSellerProfileRequestDTO;

import java.util.List;

public interface SellerProfileService {

    SellerProfileResponseDTO createSellerProfile(CreateSellerProfileRequestDTO request);

    List<SellerProfileResponseDTO> getAllSellerProfiles();

    SellerProfileResponseDTO getSellerProfileById(Long id);

    List<SellerProfileResponseDTO> getSellerProfilesByCategory(String category);

    List<ProductResponseDTO> getProductsBySellerId(Long sellerId);

    SellerProfileResponseDTO updateSellerProfile(Long id, UpdateSellerProfileRequestDTO request);

    SellerProfileResponseDTO patchSellerProfile(Long id, PatchSellerProfileRequestDTO request);

    void deleteSellerProfile(Long id);
}
