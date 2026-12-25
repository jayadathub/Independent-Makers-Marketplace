package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductService(
            ProductRepository productRepository,
            SellerProfileRepository sellerProfileRepository
    ) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        SellerProfile owner = findOwnerOrThrow(request.getSellerId());

        Product product = new Product();
        product.setProductName(request.getProductName().trim());
        product.setDescription(request.getDescription().trim());
        product.setCategoryTags(
                ServiceSupport.normalizeNonEmptyList(request.getCategoryTags(), "category tag")
        );
        owner.addProduct(product);

        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(findProductOrThrow(id));
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product existing = findProductOrThrow(id);
        SellerProfile owner = resolveTargetOwner(existing, request.getSellerId());

        existing.setProductName(request.getProductName().trim());
        existing.setDescription(request.getDescription().trim());
        existing.setCategoryTags(
                ServiceSupport.normalizeNonEmptyList(request.getCategoryTags(), "category tag")
        );
        reassignOwnerIfChanged(existing, owner);

        Product updated = productRepository.save(existing);
        return ProductResponse.from(updated);
    }

    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product existing = findProductOrThrow(id);

        if (request.getProductName() != null) {
            existing.setProductName(
                    ServiceSupport.requireNonBlank(request.getProductName(), "Product name")
            );
        }

        if (request.getDescription() != null) {
            existing.setDescription(
                    ServiceSupport.requireNonBlank(request.getDescription(), "Description")
            );
        }

        if (request.getCategoryTags() != null) {
            existing.setCategoryTags(
                    ServiceSupport.normalizeNonEmptyList(request.getCategoryTags(), "category tag")
            );
        }

        if (request.getSellerId() != null) {
            SellerProfile owner = resolveTargetOwner(existing, request.getSellerId());
            reassignOwnerIfChanged(existing, owner);
        }

        Product updated = productRepository.save(existing);
        return ProductResponse.from(updated);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchByTag(String tag) {
        String searchTag = ServiceSupport.requireNonBlank(tag, "Tag");
        return productRepository.findDistinctByTag(searchTag)
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwnerId(Long ownerId) {
        findOwnerOrThrow(ownerId);
        return productRepository.findByOwner_Id(ownerId)
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with id: " + id
                ));
    }

    private SellerProfile findOwnerOrThrow(Long ownerId) {
        return sellerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seller profile not found with id: " + ownerId
                ));
    }

    private SellerProfile resolveTargetOwner(Product existing, Long requestedSellerId) {
        SellerProfile currentOwner = existing.getSeller();
        if (currentOwner != null && currentOwner.getId().equals(requestedSellerId)) {
            return currentOwner;
        }
        return findOwnerOrThrow(requestedSellerId);
    }

    private void reassignOwnerIfChanged(Product existing, SellerProfile targetOwner) {
        SellerProfile currentOwner = existing.getSeller();
        if (currentOwner == targetOwner) {
            return;
        }
        if (currentOwner != null) {
            currentOwner.getProducts().remove(existing);
        }
        targetOwner.addProduct(existing);
    }
}
