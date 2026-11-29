package com.slrms.repository;

import com.slrms.entity.OwnershipHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OwnershipHistoryRepository extends JpaRepository<OwnershipHistory, Long> {

    List<OwnershipHistory> findByLandRecordIdOrderByTransferDateDesc(Long landRecordId);

    Page<OwnershipHistory> findByLandRecordIdOrderByTransferDateDesc(Long landRecordId, Pageable pageable);

    long countByLandRecordId(Long landRecordId);
}
