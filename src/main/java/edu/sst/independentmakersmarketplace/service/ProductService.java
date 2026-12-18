package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.product.CreateProductRequestDTO;
import edu.sst.independentmakersmarketplace.dto.product.ProductResponseDTO;
import edu.sst.independentmakersmarketplace.dto.product.UpdateProductRequestDTO;

import java.util.List;

public interface ProductService {

    ProductResponseDTO createProduct(CreateProductRequestDTO request);

    List<ProductResponseDTO> getAllProducts();

    ProductResponseDTO getProductById(Long id);

    List<ProductResponseDTO> getProductsByCategoryTag(String tag);

    List<ProductResponseDTO> getProductsBySellerId(Long sellerId);

    ProductResponseDTO updateProduct(Long id, UpdateProductRequestDTO request);

    void deleteProduct(Long id);
}
