package com.mdtlabs.coreplatform.spiceservice.patientvisit.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.model.dto.TimezoneDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientVisit;
import com.mdtlabs.coreplatform.common.util.DateUtil;
import com.mdtlabs.coreplatform.spiceservice.patientvisit.repository.PatientVisitRepository;
import com.mdtlabs.coreplatform.spiceservice.patientvisit.service.PatientVisitService;

/**
 * <p>
 * This class implements the patient visit service interface and contains actual
 * business logic to perform operations on patient visit entity.
 * </p>
 *
 * @author Karthick Murugesan created on Feb 09, 2023
 */
@Service
public class PatientVisitServiceImpl implements PatientVisitService {

    @Autowired
    private PatientVisitRepository patientVisitRepository;

    /**
     * {@inheritDoc}
     */
    public Map<String, Long> addPatientVisit(CommonRequestDTO patientVisitDto) {
        TimezoneDTO timeZone = UserContextHolder.getUserDto().getTimezone();
        String startDate = DateUtil.getStartOfDay(timeZone.getOffset());
        String endDate = DateUtil.getEndOfDay(timeZone.getOffset());
        System.out.println("startDate----------------------------" + startDate);
        System.out.println("endDate------------------------------" + endDate);
        PatientVisit existingPatientVisit = patientVisitRepository
            .getPatientVisitByTrackId(patientVisitDto.getPatientTrackId(), startDate, endDate);
        PatientVisit patientVisit = existingPatientVisit;
        if (Objects.isNull(existingPatientVisit)) {
            patientVisit = new PatientVisit();
            patientVisit.setTenantId(patientVisitDto.getTenantId());
            patientVisit.setPatientTrackId(patientVisitDto.getPatientTrackId());
            patientVisit.setVisitDate(new Date());
            patientVisit = patientVisitRepository.save(patientVisit);
        } 
        return Map.of(Constants.ID, patientVisit.getId());
    }

    /**
     * {@inheritDoc}
     */
    public PatientVisit updatePatientVisit(PatientVisit patientVisit) {
        if (Objects.isNull(patientVisit)) {
            throw new BadRequestException(1000);
        }
        return patientVisitRepository.save(patientVisit);
    }

    /**
     * {@inheritDoc}
     */
    public PatientVisit getPatientVisit(Long id, Long tenantId) {
        return patientVisitRepository.findByIdAndTenantId(id, tenantId);
    }

    /**
     * {@inheritDoc}
     */
    public List<PatientVisit> getPatientVisitDates(Long patientTrackId, Boolean isInvestigation,
        Boolean isMedicalReview, Boolean isPrescription) {
        List<PatientVisit> visitDates = patientVisitRepository
            .getPatientVisitDates(patientTrackId, isInvestigation, isMedicalReview, isPrescription);
        return Objects.isNull(visitDates) ? new ArrayList<>() : visitDates;
    }

    /**
     * {@inheritDoc}
     */
    public PatientVisit getPatientVisitById(Long id) {
        return patientVisitRepository.findByIdAndIsDeleted(id, Constants.BOOLEAN_FALSE);

    }

    /**
     * {@inheritDoc}
     */
    public List<PatientVisit> getPatientVisitDates(Long patientTrackId) {
        List<PatientVisit> visitDates = patientVisitRepository.getPatientVisitDates(patientTrackId);
        return Objects.isNull(visitDates) ? new ArrayList<>() : visitDates;
    }

}
