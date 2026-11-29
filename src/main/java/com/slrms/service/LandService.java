package com.slrms.service;

import com.slrms.dto.LandRegistrationDTO;
import com.slrms.entity.LandRecord;
import com.slrms.entity.LandType;
import com.slrms.entity.RecordStatus;
import com.slrms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface LandService {

    LandRecord registerLand(LandRegistrationDTO dto, User registeringOfficer) throws IOException;

    boolean isSurveyNumberDuplicate(String surveyNumber, String subdivisionNumber,
                                   String village, String mandal, String district);

    String generateUniqueLandId();

    Optional<LandRecord> findByLandId(String landId);

    Optional<LandRecord> findById(Long id);

    Page<LandRecord> searchRecords(String keyword, String district, String village,
                                  LandType landType, RecordStatus status, Pageable pageable);

    Page<LandRecord> publicSearch(String keyword, String district, Pageable pageable);

    LandRecord updatePermittedInfo(Long id, String description, boolean isPublic, User officer);

    void deactivateLand(Long id, String reason, User officer);

    List<String> getDistinctDistricts();

    List<String> getDistinctVillages(String district);
}
