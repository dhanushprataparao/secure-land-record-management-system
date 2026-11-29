package com.slrms.repository;

import com.slrms.entity.LandRecord;
import com.slrms.entity.LandType;
import com.slrms.entity.RecordStatus;
import com.slrms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LandRecordRepository extends JpaRepository<LandRecord, Long> {

    Optional<LandRecord> findByLandId(String landId);

    boolean existsByLandId(String landId);

    boolean existsBySurveyNumberAndSubdivisionNumberAndVillageAndMandalAndDistrict(
            String surveyNumber, String subdivisionNumber, String village, String mandal, String district);

    @Query("SELECT lr FROM LandRecord lr " +
           "LEFT JOIN lr.currentOwner o " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "       LOWER(lr.landId) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(lr.surveyNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(o.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(lr.village) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(lr.mandal) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(lr.district) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:district IS NULL OR :district = '' OR LOWER(lr.district) = LOWER(:district)) " +
           "AND (:village IS NULL OR :village = '' OR LOWER(lr.village) = LOWER(:village)) " +
           "AND (:landType IS NULL OR lr.landType = :landType) " +
           "AND (:status IS NULL OR lr.status = :status)")
    Page<LandRecord> searchAndFilter(
            @Param("keyword") String keyword,
            @Param("district") String district,
            @Param("village") String village,
            @Param("landType") LandType landType,
            @Param("status") RecordStatus status,
            Pageable pageable);

    @Query("SELECT lr FROM LandRecord lr " +
           "WHERE lr.isPublic = true AND lr.status = 'ACTIVE' " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "     LOWER(lr.landId) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(lr.surveyNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(lr.village) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(lr.mandal) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(lr.district) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:district IS NULL OR :district = '' OR LOWER(lr.district) = LOWER(:district))")
    Page<LandRecord> publicSearch(
            @Param("keyword") String keyword,
            @Param("district") String district,
            Pageable pageable);

    long countByStatus(RecordStatus status);

    @Query("SELECT lr.district AS district, COUNT(lr) AS count FROM LandRecord lr GROUP BY lr.district ORDER BY count DESC")
    List<Object[]> countRecordsByDistrict();

    @Query("SELECT lr.landType AS landType, COUNT(lr) AS count FROM LandRecord lr GROUP BY lr.landType")
    List<Object[]> countRecordsByLandType();

    @Query("SELECT lr.village AS village, COUNT(lr) AS count FROM LandRecord lr WHERE lr.district = :district GROUP BY lr.village ORDER BY count DESC")
    List<Object[]> countRecordsByVillage(@Param("district") String district);

    @Query("SELECT COUNT(lr) FROM LandRecord lr WHERE lr.registrationDate >= :startDate AND lr.registrationDate <= :endDate")
    long countRegisteredBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    List<LandRecord> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT DISTINCT lr.district FROM LandRecord lr ORDER BY lr.district ASC")
    List<String> findDistinctDistricts();

    @Query("SELECT DISTINCT lr.village FROM LandRecord lr WHERE lr.district = :district ORDER BY lr.village ASC")
    List<String> findDistinctVillagesByDistrict(@Param("district") String district);

    long countByRegisteredBy(User registeredBy);

    List<LandRecord> findTop5ByRegisteredByOrderByCreatedAtDesc(User registeredBy);

    @Query("SELECT lr FROM LandRecord lr " +
           "LEFT JOIN FETCH lr.currentOwner " +
           "WHERE (:startDate IS NULL OR lr.registrationDate >= :startDate) " +
           "AND (:endDate IS NULL OR lr.registrationDate <= :endDate) " +
           "AND (:district IS NULL OR :district = '' OR LOWER(lr.district) = LOWER(:district)) " +
           "AND (:landType IS NULL OR lr.landType = :landType) " +
           "AND (:status IS NULL OR lr.status = :status) " +
           "ORDER BY lr.registrationDate DESC")
    List<LandRecord> findRecordsForReport(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("district") String district,
            @Param("landType") LandType landType,
            @Param("status") RecordStatus status);
}
