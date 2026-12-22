package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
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
        return SellerProfileResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> findAll() {
        return sellerProfileRepository.findAll()
                .stream()
                .map(SellerProfileResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return SellerProfileResponse.from(findSellerOrThrow(id));
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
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
        return SellerProfileResponse.from(updated);
    }

    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile existing = findSellerOrThrow(id);

        if (request.getShopName() != null) {
            existing.setShopName(ServiceSupport.requireNonBlank(request.getShopName(), "Shop name"));
        }

        if (request.getContactEmail() != null) {
            String email = ServiceSupport.requireNonBlank(request.getContactEmail(), "Contact email");
            ensureEmailAvailable(email, existing.getContactEmail());
            existing.setContactEmail(email);
        }

        if (request.getShopDescription() != null) {
            existing.setShopDescription(
                    ServiceSupport.requireNonBlank(request.getShopDescription(), "Shop description")
            );
        }

        if (request.getMakerCategories() != null) {
            existing.setMakerCategories(
                    ServiceSupport.normalizeNonEmptyList(request.getMakerCategories(), "maker category")
            );
        }

        SellerProfile updated = sellerProfileRepository.save(existing);
        return SellerProfileResponse.from(updated);
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> searchByTag(String tag) {
        String searchTag = ServiceSupport.requireNonBlank(tag, "Tag");
        return sellerProfileRepository.findByMakerCategory(searchTag)
                .stream()
                .map(SellerProfileResponse::from)
                .toList();
    }

    private SellerProfile findSellerOrThrow(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seller profile not found with id: " + id
                ));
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
        sellerProfile.setMakerCategories(
                ServiceSupport.normalizeNonEmptyList(makerCategories, "maker category")
        );
    }
}
