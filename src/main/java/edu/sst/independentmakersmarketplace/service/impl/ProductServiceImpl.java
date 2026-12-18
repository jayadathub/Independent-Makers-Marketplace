package edu.sst.independentmakersmarketplace.service.impl;

import edu.sst.independentmakersmarketplace.dto.product.CreateProductRequestDTO;
import edu.sst.independentmakersmarketplace.dto.product.ProductResponseDTO;
import edu.sst.independentmakersmarketplace.dto.product.UpdateProductRequestDTO;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import edu.sst.independentmakersmarketplace.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductServiceImpl(
            ProductRepository productRepository,
            SellerProfileRepository sellerProfileRepository
    ) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Override
    @Transactional
    public ProductResponseDTO createProduct(CreateProductRequestDTO request) {
        SellerProfile seller = findSellerOrThrow(request.getSellerId());

        Product product = new Product();
        applyProductDetails(
                product,
                request.getProductName(),
                request.getDescription(),
                request.getCategoryTags(),
                seller
        );

        seller.addProduct(product);
        Product saved = productRepository.save(product);
        return ProductResponseDTO.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(ProductResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        Product product = findProductOrThrow(id);
        return ProductResponseDTO.from(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsByCategoryTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category tag must not be blank");
        }

        return productRepository.findByCategoryTag(tag.trim())
                .stream()
                .map(ProductResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsBySellerId(Long sellerId) {
        findSellerOrThrow(sellerId);
        return productRepository.findBySellerId(sellerId)
                .stream()
                .map(ProductResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProductResponseDTO updateProduct(Long id, UpdateProductRequestDTO request) {
        Product existing = findProductOrThrow(id);

        SellerProfile seller = existing.getSeller();
        if (request.getSellerId() != null && !request.getSellerId().equals(seller.getId())) {
            SellerProfile newSeller = findSellerOrThrow(request.getSellerId());
            seller.getProducts().remove(existing);
            newSeller.addProduct(existing);
            seller = newSeller;
        }

        applyProductDetails(
                existing,
                request.getProductName(),
                request.getDescription(),
                request.getCategoryTags(),
                seller
        );

        Product updated = productRepository.save(existing);
        return ProductResponseDTO.from(updated);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product existing = findProductOrThrow(id);
        if (existing.getSeller() != null) {
            existing.getSeller().getProducts().remove(existing);
        }
        productRepository.delete(existing);
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with id: " + id
                ));
    }

    private SellerProfile findSellerOrThrow(Long sellerId) {
        return sellerProfileRepository.findById(sellerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seller profile not found with id: " + sellerId
                ));
    }

    private void applyProductDetails(
            Product product,
            String productName,
            String description,
            List<String> categoryTags,
            SellerProfile seller
    ) {
        product.setProductName(productName.trim());
        product.setDescription(description.trim());
        product.setCategoryTags(new ArrayList<>(
                categoryTags.stream()
                        .map(String::trim)
                        .filter(tag -> !tag.isEmpty())
                        .distinct()
                        .toList()
        ));
        product.setSeller(seller);
    }
}
