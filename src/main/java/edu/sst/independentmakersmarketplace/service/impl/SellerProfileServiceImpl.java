package edu.sst.independentmakersmarketplace.service.impl;

import edu.sst.independentmakersmarketplace.dto.product.ProductResponseDTO;
import edu.sst.independentmakersmarketplace.dto.seller.CreateSellerProfileRequestDTO;
import edu.sst.independentmakersmarketplace.dto.seller.PatchSellerProfileRequestDTO;
import edu.sst.independentmakersmarketplace.dto.seller.SellerProfileResponseDTO;
import edu.sst.independentmakersmarketplace.dto.seller.UpdateSellerProfileRequestDTO;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class SellerProfileServiceImpl implements SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileServiceImpl(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Override
    @Transactional
    public SellerProfileResponseDTO createSellerProfile(CreateSellerProfileRequestDTO request) {
        String email = request.getContactEmail().trim();
        ensureEmailAvailable(email, null);

        SellerProfile sellerProfile = new SellerProfile();
        applyProfileDetails(
                sellerProfile,
                request.getShopName(),
                email,
                request.getShopDescription(),
                request.getMakerCategories()
        );

        SellerProfile saved = sellerProfileRepository.save(sellerProfile);
        return SellerProfileResponseDTO.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SellerProfileResponseDTO> getAllSellerProfiles() {
        return sellerProfileRepository.findAll()
                .stream()
                .map(SellerProfileResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SellerProfileResponseDTO getSellerProfileById(Long id) {
        SellerProfile sellerProfile = findSellerOrThrow(id);
        return SellerProfileResponseDTO.from(sellerProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SellerProfileResponseDTO> getSellerProfilesByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category tag must not be blank");
        }

        return sellerProfileRepository.findByMakerCategory(category.trim())
                .stream()
                .map(SellerProfileResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsBySellerId(Long sellerId) {
        SellerProfile sellerProfile = findSellerOrThrow(sellerId);
        return sellerProfile.getProducts()
                .stream()
                .map(ProductResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public SellerProfileResponseDTO updateSellerProfile(Long id, UpdateSellerProfileRequestDTO request) {
        SellerProfile existing = findSellerOrThrow(id);
        String email = request.getContactEmail().trim();
        ensureEmailAvailable(email, existing.getContactEmail());

        applyProfileDetails(
                existing,
                request.getShopName(),
                email,
                request.getShopDescription(),
                request.getMakerCategories()
        );

        SellerProfile updated = sellerProfileRepository.save(existing);
        return SellerProfileResponseDTO.from(updated);
    }

    @Override
    @Transactional
    public SellerProfileResponseDTO patchSellerProfile(Long id, PatchSellerProfileRequestDTO request) {
        SellerProfile existing = findSellerOrThrow(id);

        if (request.getShopName() != null) {
            String shopName = request.getShopName().trim();
            if (shopName.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shop name must not be blank");
            }
            existing.setShopName(shopName);
        }

        if (request.getContactEmail() != null) {
            String email = request.getContactEmail().trim();
            if (email.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contact email must not be blank");
            }
            ensureEmailAvailable(email, existing.getContactEmail());
            existing.setContactEmail(email);
        }

        if (request.getShopDescription() != null) {
            String shopDescription = request.getShopDescription().trim();
            if (shopDescription.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shop description must not be blank");
            }
            existing.setShopDescription(shopDescription);
        }

        if (request.getMakerCategories() != null) {
            List<String> normalized = normalizeCategories(request.getMakerCategories());
            if (normalized.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one maker category is required");
            }
            existing.setMakerCategories(normalized);
        }

        SellerProfile updated = sellerProfileRepository.save(existing);
        return SellerProfileResponseDTO.from(updated);
    }

    @Override
    @Transactional
    public void deleteSellerProfile(Long id) {
        SellerProfile existing = findSellerOrThrow(id);
        sellerProfileRepository.delete(existing);
    }

    private void ensureEmailAvailable(String candidateEmail, String currentEmail) {
        if (currentEmail != null && currentEmail.equalsIgnoreCase(candidateEmail)) {
            return;
        }
        if (sellerProfileRepository.existsByContactEmailIgnoreCase(candidateEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seller profile already exists with email: " + candidateEmail
            );
        }
    }

    private SellerProfile findSellerOrThrow(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seller profile not found with id: " + id
                ));
    }

    private void applyProfileDetails(
            SellerProfile sellerProfile,
            String shopName,
            String contactEmail,
            String shopDescription,
            List<String> makerCategories
    ) {
        sellerProfile.setShopName(shopName.trim());
        sellerProfile.setContactEmail(contactEmail);
        sellerProfile.setShopDescription(shopDescription.trim());
        sellerProfile.setMakerCategories(normalizeCategories(makerCategories));
    }

    private List<String> normalizeCategories(List<String> makerCategories) {
        return new ArrayList<>(
                makerCategories.stream()
                        .map(String::trim)
                        .filter(category -> !category.isEmpty())
                        .distinct()
                        .toList()
        );
    }
}
