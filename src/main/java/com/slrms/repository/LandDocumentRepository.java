package com.slrms.repository;

import com.slrms.entity.LandDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LandDocumentRepository extends JpaRepository<LandDocument, Long> {

    List<LandDocument> findByLandRecordId(Long landRecordId);

    List<LandDocument> findByTransferRequestId(Long transferRequestId);

    Optional<LandDocument> findByFileName(String fileName);

    long countByLandRecordId(Long landRecordId);

    boolean existsBySha256Hash(String sha256Hash);
}
