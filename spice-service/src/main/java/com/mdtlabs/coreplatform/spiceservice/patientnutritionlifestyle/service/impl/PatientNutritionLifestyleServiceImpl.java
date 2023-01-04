package com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.model.dto.spice.NutritionLifestyleResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientNutritionLifestyleRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientNutritionLifestyle;
import com.mdtlabs.coreplatform.spiceservice.common.repository.NutritionLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.repository.PatientNutritionLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service.PatientNutritionLifestyleService;

/**
 * <p>
 * This service class contain all the business logic for patient nutrition life
 * style module and perform all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class PatientNutritionLifestyleServiceImpl implements PatientNutritionLifestyleService {

    @Autowired
    PatientNutritionLifestyleRepository patientNutritionLifestyleRepository;

    @Autowired
    NutritionLifestyleRepository nutritionLifestyleRepository;

    /**
     * {@inheritDoc}
     */
    public PatientNutritionLifestyle addPatientNutritionLifestyle(PatientNutritionLifestyleRequestDTO request) {
        if (Objects.isNull(request.getPatientTrackId())) {
            throw new DataNotAcceptableException(10010);
        }
        Long userId = UserContextHolder.getUserDto().getId();
        PatientNutritionLifestyle patientNutritionLifestyle = new PatientNutritionLifestyle();

        patientNutritionLifestyle.setPatientTrackId(request.getPatientTrackId());
        patientNutritionLifestyle.setPatientVisitId(request.getPatientVisitId());
        patientNutritionLifestyle.setTenantId(request.getTenantId());
        if (!Objects.isNull(request.getLifestyleIds())) {
            patientNutritionLifestyle
                    .setLifestyles(nutritionLifestyleRepository.getNutritionLifestyleByIds(request.getLifestyleIds()));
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

    /**
     * {@inheritDoc}
     */

    public List<PatientNutritionLifestyle> getPatientNutritionLifeStyleList(RequestDTO request) {
        if (Objects.isNull(request.getPatientTrackId())) {
            throw new DataNotAcceptableException(10010);
        }
//		List<NutritionLifestyleResponseDTO> nutritionLifestyleList = new ArrayList<>();
        List<PatientNutritionLifestyle> patientNutritionLifestyles = patientNutritionLifestyleRepository
                .findByPatientTrackIdAndTenantIdOrderByUpdatedByDesc(request.getPatientTrackId(),
                        request.getTenantId());
        List<Long> ids = new ArrayList<>();
        if (request.isNutritionHistoryRequired()) {
            patientNutritionLifestyles.stream().forEach(nutritionLifestyle -> Collections.addAll(ids,
                    nutritionLifestyle.getAssessedBy(), nutritionLifestyle.getReferredBy()));
        }
        if (!Objects.isNull(patientNutritionLifestyles)) {

            for (PatientNutritionLifestyle patientNutritionLifestyle : patientNutritionLifestyles) {

                NutritionLifestyleResponseDTO nutritionLifestyleResponse = new NutritionLifestyleResponseDTO();
                nutritionLifestyleResponse.setId(patientNutritionLifestyle.getId());
//        		nutritionLifestyleResponse.setLifestyle(
//        				patientNutritionLifestyle.getLifestyles().stream().map(
//        						lifestyle -> Map.of(FieldConstants.ID, lifestyle.getId(), FieldConstants.NAME, lifestyle.getName())
//        						).collect(Collectors.toList())
//        				);

            }
        }
        return patientNutritionLifestyles;
    }

    /**
     * {@inheritDoc}
     */
    public List<PatientNutritionLifestyle> updatePatientNutritionLifestyle(
            PatientNutritionLifestyleRequestDTO patientNutritionLifestyleRequestDTO) {
        List<PatientNutritionLifestyle> updatedPatientNutritionLifestyles = new ArrayList<>();
        if (Objects.isNull(patientNutritionLifestyleRequestDTO)) {
            throw new SpiceValidation(12006);
        } else {

            if (Objects.isNull(patientNutritionLifestyleRequestDTO.getPatientTrackId())
                    || Objects.isNull(patientNutritionLifestyleRequestDTO.getPatientVisitId())) {
                throw new DataNotAcceptableException(29007);
            }

            boolean isInvalidIds = patientNutritionLifestyleRequestDTO.getLifestyles().stream()
                    .anyMatch(lifestyle -> Objects.isNull(lifestyle.getId()));

            if (isInvalidIds) {
                throw new DataNotAcceptableException(28011);
            }

            boolean isInvalidLifestyleAssessment = patientNutritionLifestyleRequestDTO.getLifestyles().stream()
                    .anyMatch(lifestyle -> Objects.isNull(lifestyle.getLifestyleAssessment()));

            if (isInvalidLifestyleAssessment) {
                throw new DataNotAcceptableException(28013);
            }

            List<Long> ids = patientNutritionLifestyleRequestDTO.getLifestyles().stream()
                    .map(lifestyles -> lifestyles.getId()).collect(Collectors.toList());
            List<PatientNutritionLifestyle> patientNutritionLifestyles = patientNutritionLifestyleRepository
                    .getPatientNutritionLifestyleByIds(ids, patientNutritionLifestyleRequestDTO.getPatientTrackId());
            for (PatientNutritionLifestyle patientNutritionLifestyle : patientNutritionLifestyles) {
                PatientNutritionLifestyle singlePatientNutritionLifestyleFromRequest = patientNutritionLifestyleRequestDTO
                        .getLifestyles().stream()
                        .filter(lifestyles -> lifestyles.getId() == patientNutritionLifestyle.getId())
                        .collect(Collectors.toList()).stream().findFirst()
                        .orElseThrow(() -> new DataNotFoundException(28011));
                patientNutritionLifestyle.setPatientVisitId(patientNutritionLifestyleRequestDTO.getPatientVisitId());
                patientNutritionLifestyle.setAssessedBy(UserContextHolder.getUserDto().getId());
                patientNutritionLifestyle.setAssessedDate(new Date());
                patientNutritionLifestyle
                        .setLifestyleAssessment(singlePatientNutritionLifestyleFromRequest.getLifestyleAssessment());
                patientNutritionLifestyle.setOtherNote(singlePatientNutritionLifestyleFromRequest.getOtherNote());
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
    public boolean updatePatientNutritionLifestyleView(Long patientTrackId) {
        if (Objects.isNull(patientTrackId)) {
            throw new DataNotAcceptableException(12006);
        }
        List<PatientNutritionLifestyle> patientNutritionLifestyleList = patientNutritionLifestyleRepository
                .findByPatientTrackId(patientTrackId);

        List<PatientNutritionLifestyle> lifestyleToUpdate = new ArrayList<>();

        for (PatientNutritionLifestyle patientNutritionLifestyle : patientNutritionLifestyleList) {
            if (!Objects.isNull(patientNutritionLifestyle.getAssessedDate())) {
                patientNutritionLifestyle.setViewed(Constants.BOOLEAN_TRUE);
                patientNutritionLifestyle.setTenantId(UserSelectedTenantContextHolder.get());
                lifestyleToUpdate.add(patientNutritionLifestyle);
            }
        }

        patientNutritionLifestyleRepository.saveAll(lifestyleToUpdate);

//		patientNutritionLifestyleRepository.updateByPatientTrackIdAndPatientVisitId(
//				patientNutritionLifestyle.getPatientTrackId(), patientNutritionLifestyle.getPatientVisitId());
        return true;
    }

    /**
     * {@inheritDoc}
     */
    public boolean removePatientNutritionLifestyle(PatientNutritionLifestyle patientNutritionLifestyle) {
        if (Objects.isNull(patientNutritionLifestyle.getId())) {
            throw new DataNotFoundException(12006);
        }
        if (Objects.isNull(patientNutritionLifestyle.getPatientTrackId())
                || Objects.isNull(patientNutritionLifestyle.getPatientVisitId())) {
            throw new DataNotAcceptableException(29007);
        }
        PatientNutritionLifestyle existingPatientNutritionLifestyle = patientNutritionLifestyleRepository
                .findByIdAndPatientTrackId(patientNutritionLifestyle.getId(),
                        patientNutritionLifestyle.getPatientTrackId());
        existingPatientNutritionLifestyle.setDeleted(Constants.BOOLEAN_TRUE);
        existingPatientNutritionLifestyle.setPatientVisitId(patientNutritionLifestyle.getPatientVisitId());
        patientNutritionLifestyleRepository.save(existingPatientNutritionLifestyle);
        return true;
    }
}
