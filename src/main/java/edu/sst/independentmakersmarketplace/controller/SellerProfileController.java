package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.dto.seller.CreateSellerProfileRequestDTO;
import edu.sst.independentmakersmarketplace.dto.seller.PatchSellerProfileRequestDTO;
import edu.sst.independentmakersmarketplace.dto.seller.SellerProfileResponseDTO;
import edu.sst.independentmakersmarketplace.dto.seller.UpdateSellerProfileRequestDTO;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class SellerProfileController {

    private final SellerProfileService sellerProfileService;

    public SellerProfileController(SellerProfileService sellerProfileService) {
        this.sellerProfileService = sellerProfileService;
    }

    @PostMapping
    public ResponseEntity<SellerProfileResponseDTO> create(
            @Valid @RequestBody CreateSellerProfileRequestDTO request
    ) {
        SellerProfileResponseDTO response = sellerProfileService.createSellerProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SellerProfileResponseDTO>> findAll() {
        return ResponseEntity.ok(sellerProfileService.getAllSellerProfiles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SellerProfileResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(sellerProfileService.getSellerProfileById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SellerProfileResponseDTO> replace(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSellerProfileRequestDTO request
    ) {
        return ResponseEntity.ok(sellerProfileService.updateSellerProfile(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SellerProfileResponseDTO> patch(
            @PathVariable Long id,
            @Valid @RequestBody PatchSellerProfileRequestDTO request
    ) {
        return ResponseEntity.ok(sellerProfileService.patchSellerProfile(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<SellerProfileResponseDTO>> searchByTag(
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String category
    ) {
        String searchValue = tag != null ? tag : category;
        if (searchValue == null || searchValue.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Query parameter 'tag' or 'category' is required"
            );
        }
        return ResponseEntity.ok(sellerProfileService.getSellerProfilesByCategory(searchValue));
    }
}
