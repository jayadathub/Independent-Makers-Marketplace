package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SellerProfileRepository extends JpaRepository<SellerProfile, Long> {

    Optional<SellerProfile> findByContactEmailIgnoreCase(String contactEmail);

    boolean existsByContactEmailIgnoreCase(String contactEmail);

    @Query("SELECT DISTINCT s FROM SellerProfile s JOIN s.makerCategories c WHERE LOWER(c) = LOWER(:category)")
    List<SellerProfile> findByMakerCategory(@Param("category") String category);
}
