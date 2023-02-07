package com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.FieldConstants;

import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.NutritionLifestyleResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientNutritionLifestyleRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ReviewerDetailsDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientNutritionLifestyle;
import com.mdtlabs.coreplatform.spiceservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceservice.common.repository.NutritionLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.repository.PatientNutritionLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service.PatientNutritionLifestyleService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * This class implements the PatientNutritionLifestyleService interface and
 * contains actual business logic to perform operations on
 * PatientNutritionLifestyle entity.
 *
 * @author Karthick Murugesan
 */
@Service
public class PatientNutritionLifestyleServiceImpl implements PatientNutritionLifestyleService {

    @Autowired
    private PatientNutritionLifestyleRepository patientNutritionLifestyleRepository;

    @Autowired
    private NutritionLifestyleRepository nutritionLifestyleRepository;

    @Autowired
    private UserApiInterface userApiInterface;

    /**
     * {@inheritDoc}
     */
    public PatientNutritionLifestyle addPatientNutritionLifestyle(PatientNutritionLifestyleRequestDTO request) {
        if (Objects.isNull(request.getPatientTrackId())) {
            throw new DataNotAcceptableException(1256);
        } else {
            Long userId = UserContextHolder.getUserDto().getId();
            PatientNutritionLifestyle patientNutritionLifestyle = new PatientNutritionLifestyle();

            patientNutritionLifestyle.setPatientTrackId(request.getPatientTrackId());
            patientNutritionLifestyle.setPatientVisitId(request.getPatientVisitId());
            patientNutritionLifestyle.setTenantId(request.getTenantId());
            if (!Objects.isNull(request.getLifestyle())) {
                patientNutritionLifestyle
                        .setLifestyles(nutritionLifestyleRepository.getNutritionLifestyleByIds(request.getLifestyle()));
            }
            patientNutritionLifestyle.setClinicianNote(request.getClinicianNote());
            patientNutritionLifestyle.setReferredBy(userId);
            patientNutritionLifestyle.setReferredDate(request.getReferredDate());
            if (request.isNutritionist()) {
                patientNutritionLifestyle.setAssessedBy(userId);
                patientNutritionLifestyle.setAssessedDate(new Date());
                patientNutritionLifestyle.setLifestyleAssessment(request.getLifestyleAssessment());
                patientNutritionLifestyle.setOtherNote(request.getOtherNote());
            }
            PatientNutritionLifestyle patientNutritionLifestyleResponse = patientNutritionLifestyleRepository
                    .save(patientNutritionLifestyle);
            return patientNutritionLifestyleResponse;
        }
    }

    /**
     * {@inheritDoc}
     */

    public List<NutritionLifestyleResponseDTO> getPatientNutritionLifeStyleList(RequestDTO request) {
        if (Objects.isNull(request.getPatientTrackId())) {
            throw new DataNotAcceptableException(1256);
        }
        List<NutritionLifestyleResponseDTO> nutritionLifestyleList = new ArrayList<>();
        Set<Long> userIds = new HashSet<>();
        Boolean isNutritionHistoryRequired = null;
        Boolean isNutritionist = null;
        if (request.isNutritionHistoryRequired()) {
            isNutritionHistoryRequired = true;
        } else if (request.isNutritionist()) {
            isNutritionist = true;
        }
        List<PatientNutritionLifestyle> patientNutritionLifestyles = patientNutritionLifestyleRepository
                .getPatientNutritionLifestyles(request.getPatientTrackId(), request.getTenantId(),
                        isNutritionHistoryRequired, isNutritionist, null);

        patientNutritionLifestyles.stream().forEach(nutritionLifestyle -> Collections.addAll(userIds,
                nutritionLifestyle.getAssessedBy(), nutritionLifestyle.getReferredBy()));
        if (userIds.contains(null)) {
            userIds.remove(null);
        }
        List<UserDTO> users = userApiInterface
                .getUsers(Constants.BEARER + UserContextHolder.getUserDto().getAuthorization(),
                        UserSelectedTenantContextHolder.get(), userIds)
                .getBody();
        Map<Long, UserDTO> userMap = new HashMap<>();
        users.stream().forEach(user -> userMap.put(user.getId(), user));

        if (!Objects.isNull(patientNutritionLifestyles)) {
            for (PatientNutritionLifestyle patientNutritionLifestyle : patientNutritionLifestyles) {
                NutritionLifestyleResponseDTO nutritionLifestyleResponse = new NutritionLifestyleResponseDTO();
                nutritionLifestyleResponse.setId(patientNutritionLifestyle.getId());
                nutritionLifestyleResponse.setLifestyle(patientNutritionLifestyle.getLifestyles().stream()
                        .map(lifestyle -> lifestyle.getName()).collect(Collectors.toList()));
                nutritionLifestyleResponse.setReferredDate(patientNutritionLifestyle.getReferredDate());
                nutritionLifestyleResponse.setAssessedDate(patientNutritionLifestyle.getAssessedDate());
                nutritionLifestyleResponse.setClinicianNote(patientNutritionLifestyle.getClinicianNote());
                nutritionLifestyleResponse.setLifestyleAssessment(patientNutritionLifestyle.getLifestyleAssessment());
                nutritionLifestyleResponse.setOtherNote(patientNutritionLifestyle.getOtherNote());
                UserDTO referredBy = userMap.get(patientNutritionLifestyle.getReferredBy());
                if (!Objects.isNull(patientNutritionLifestyle.getAssessedBy())) {
                    UserDTO assessedBy = userMap.get(patientNutritionLifestyle.getAssessedBy());
                    nutritionLifestyleResponse
                            .setAssessedBy(new ReviewerDetailsDTO(assessedBy.getFirstName(), assessedBy.getLastName()));
                }
                nutritionLifestyleResponse
                        .setReferredBy(new ReviewerDetailsDTO(referredBy.getFirstName(), referredBy.getLastName()));
                nutritionLifestyleList.add(nutritionLifestyleResponse);
            }
        }
        return nutritionLifestyleList;
    }

    /**
     * {@inheritDoc}
     */
    public List<PatientNutritionLifestyle> updatePatientNutritionLifestyle(
            PatientNutritionLifestyleRequestDTO patientNutritionLifestyleRequestDTO) {
        List<PatientNutritionLifestyle> updatedPatientNutritionLifestyles = new ArrayList<>();
        if (Objects.isNull(patientNutritionLifestyleRequestDTO)) {
            throw new SpiceValidation(1454);
        } else {

            if (Objects.isNull(patientNutritionLifestyleRequestDTO.getPatientTrackId())
                    || Objects.isNull(patientNutritionLifestyleRequestDTO.getPatientVisitId())) {
                throw new DataNotAcceptableException(1502);
            }

            boolean isInvalidIds = patientNutritionLifestyleRequestDTO.getLifestyles().stream()
                    .anyMatch(lifestyle -> Objects.isNull(lifestyle.getId()));

            if (isInvalidIds) {
                throw new DataNotAcceptableException(1453);
            }

            boolean isInvalidLifestyleAssessment = patientNutritionLifestyleRequestDTO.getLifestyles().stream()
                    .anyMatch(lifestyle -> Objects.isNull(lifestyle.getLifestyleAssessment()));

            if (isInvalidLifestyleAssessment) {
                throw new DataNotAcceptableException(1451);
            }

            List<Long> ids = patientNutritionLifestyleRequestDTO.getLifestyles().stream()
                    .map(lifestyles -> lifestyles.getId()).collect(Collectors.toList());
            Map<Long, PatientNutritionLifestyle> updatedRequest = new HashMap<>();
            for (PatientNutritionLifestyle lifestyle : patientNutritionLifestyleRequestDTO.getLifestyles()) {
                updatedRequest.put(lifestyle.getId(), lifestyle);
            }

            List<PatientNutritionLifestyle> patientNutritionLifestyles = patientNutritionLifestyleRepository
                    .getPatientNutritionLifestyleByIds(ids, patientNutritionLifestyleRequestDTO.getPatientTrackId());
            for (PatientNutritionLifestyle patientNutritionLifestyle : patientNutritionLifestyles) {
                PatientNutritionLifestyle lifestyle = updatedRequest.get(patientNutritionLifestyle.getId());
                patientNutritionLifestyle.setPatientVisitId(patientNutritionLifestyleRequestDTO.getPatientVisitId());
                patientNutritionLifestyle.setAssessedBy(UserContextHolder.getUserDto().getId());
                patientNutritionLifestyle.setAssessedDate(new Date());
                patientNutritionLifestyle.setLifestyleAssessment(lifestyle.getLifestyleAssessment());
                patientNutritionLifestyle.setOtherNote(lifestyle.getOtherNote());
                updatedPatientNutritionLifestyles.add(patientNutritionLifestyle);
            }
            List<PatientNutritionLifestyle> patientNutritionLifestylesResponse = patientNutritionLifestyleRepository
                    .saveAll(updatedPatientNutritionLifestyles);
            return patientNutritionLifestylesResponse;
        }
    }

    /**
     * {@inheritDoc}
     */
    public boolean updatePatientNutritionLifestyleView(CommonRequestDTO request) {
        if (Objects.isNull(request.getPatientTrackId())) {
            throw new DataNotAcceptableException(1256);
        }
        List<PatientNutritionLifestyle> patientNutritionLifestyleList = patientNutritionLifestyleRepository
                .getPatientNutritionLifestyles(request.getPatientTrackId(), request.getTenantId(),
                        Constants.BOOLEAN_TRUE, null, Constants.BOOLEAN_FALSE);

        List<PatientNutritionLifestyle> lifestyleToUpdate = new ArrayList<>();

        for (PatientNutritionLifestyle patientNutritionLifestyle : patientNutritionLifestyleList) {
            if (!Objects.isNull(patientNutritionLifestyle.getAssessedDate())) {
                System.out.println("in update view");
                patientNutritionLifestyle.setViewed(Constants.BOOLEAN_TRUE);
                patientNutritionLifestyle.setTenantId(UserSelectedTenantContextHolder.get());
                lifestyleToUpdate.add(patientNutritionLifestyle);
            }
        }
        patientNutritionLifestyleRepository.saveAll(lifestyleToUpdate);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    public boolean removePatientNutritionLifestyle(PatientNutritionLifestyle patientNutritionLifestyle) {
        if (Objects.isNull(patientNutritionLifestyle.getId())) {
            throw new DataNotFoundException(1455);
        }
        if (Objects.isNull(patientNutritionLifestyle.getPatientTrackId())
                || Objects.isNull(patientNutritionLifestyle.getPatientVisitId())) {
            throw new DataNotAcceptableException(1502);
        }
        PatientNutritionLifestyle existingPatientNutritionLifestyle = patientNutritionLifestyleRepository
                .findByIdAndPatientTrackId(patientNutritionLifestyle.getId(),
                        patientNutritionLifestyle.getPatientTrackId());
        existingPatientNutritionLifestyle.setDeleted(Constants.BOOLEAN_TRUE);
        existingPatientNutritionLifestyle.setPatientVisitId(patientNutritionLifestyle.getPatientVisitId());
        patientNutritionLifestyleRepository.save(existingPatientNutritionLifestyle);
        return true;
    }

    @Override
    public int getNutritionLifestyleReviewedCount(Long patientTrackId) {
        return patientNutritionLifestyleRepository.getNutritionLifestyleReviewedCount(patientTrackId);
    }
}
