package com.slrms.repository;

import com.slrms.entity.LandOwner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LandOwnerRepository extends JpaRepository<LandOwner, Long> {
    
    @Query("SELECT o FROM LandOwner o WHERE " +
           "(:keyword IS NULL OR LOWER(o.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "o.contactNumber LIKE CONCAT('%', :keyword, '%') OR " +
           "LOWER(o.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<LandOwner> searchOwners(@Param("keyword") String keyword, Pageable pageable);

    List<LandOwner> findByFullNameContainingIgnoreCase(String fullName);
}
