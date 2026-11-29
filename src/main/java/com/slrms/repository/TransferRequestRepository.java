package com.slrms.repository;

import com.slrms.entity.TransferRequest;
import com.slrms.entity.TransferStatus;
import com.slrms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransferRequestRepository extends JpaRepository<TransferRequest, Long> {

    Optional<TransferRequest> findByRequestNumber(String requestNumber);

    boolean existsByRequestNumber(String requestNumber);

    /**
     * Check if a pending transfer already exists for a land record.
     * Rule: Prevent multiple conflicting pending transfers for the same land record.
     */
    boolean existsByLandRecordIdAndStatusIn(Long landRecordId, List<TransferStatus> statuses);

    List<TransferRequest> findByLandRecordIdOrderByRequestDateDesc(Long landRecordId);

    long countByStatus(TransferStatus status);

    @Query("SELECT tr FROM TransferRequest tr " +
           "LEFT JOIN tr.landRecord lr " +
           "LEFT JOIN tr.currentOwner co " +
           "LEFT JOIN tr.newOwner no " +
           "WHERE (:status IS NULL OR tr.status = :status) " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "     LOWER(tr.requestNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(lr.landId) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(co.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(no.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<TransferRequest> searchAndFilter(
            @Param("status") TransferStatus status,
            @Param("keyword") String keyword,
            Pageable pageable);

    List<TransferRequest> findTop5ByOrderByRequestDateDesc();

    @Query("SELECT COUNT(tr) FROM TransferRequest tr WHERE tr.status = 'PENDING'")
    long countPendingRequests();

    @Query("SELECT COUNT(tr) FROM TransferRequest tr WHERE tr.status = 'APPROVED'")
    long countApprovedRequests();

    @Query("SELECT COUNT(tr) FROM TransferRequest tr WHERE tr.status = 'REJECTED'")
    long countRejectedRequests();

    long countByRequestedBy(User requestedBy);

    List<TransferRequest> findTop5ByRequestedByOrderByRequestDateDesc(User requestedBy);

    List<TransferRequest> findByStatusOrderByRequestDateAsc(TransferStatus status);

    Page<TransferRequest> findByStatusOrderByRequestDateDesc(TransferStatus status, Pageable pageable);

    @Query("SELECT tr FROM TransferRequest tr " +
           "LEFT JOIN FETCH tr.landRecord " +
           "LEFT JOIN FETCH tr.currentOwner " +
           "LEFT JOIN FETCH tr.newOwner " +
           "WHERE (:startDate IS NULL OR tr.requestDate >= :startDate) " +
           "AND (:endDate IS NULL OR tr.requestDate <= :endDate) " +
           "AND (:status IS NULL OR tr.status = :status) " +
           "ORDER BY tr.requestDate DESC")
    List<TransferRequest> findTransfersForReport(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") TransferStatus status);
}
