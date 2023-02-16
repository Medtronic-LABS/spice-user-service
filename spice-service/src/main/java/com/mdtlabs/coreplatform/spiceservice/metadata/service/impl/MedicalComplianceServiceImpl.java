package com.mdtlabs.coreplatform.spiceservice.metadata.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.spice.MedicalCompliance;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.metadata.repository.MedicalComplianceRepository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.MedicalComplianceService;

/**
 * <p>
 * This service class contain all the business logic for MedicalCompliance module and perform
 * all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class MedicalComplianceServiceImpl extends GenericServiceImpl<MedicalCompliance> implements MedicalComplianceService {

    @Autowired
    private MedicalComplianceRepository medicalComplianceRepository;
    
    /**
     * {@inheritDoc}
     */
    public List<MedicalCompliance> getMedicalCompliances() {
        if (Constants.MEDICAL_COMPLIANCES.isEmpty()) {
            Constants.MEDICAL_COMPLIANCES = medicalComplianceRepository.findByIsDeletedFalseAndIsActiveTrue();
        }
        return Constants.MEDICAL_COMPLIANCES;
    }

    /**
     * {@inheritDoc}
     */
    public List<MedicalCompliance> getMedicalCompliances(Long cultureId) {
        if (Constants.MEDICAL_COMPLIANCES.isEmpty()) {
            Constants.MEDICAL_COMPLIANCES = medicalComplianceRepository.findByIsDeletedFalseAndIsActiveTrue();
        }
        return Constants.MEDICAL_COMPLIANCES.stream().filter(obj -> cultureId.equals(obj.getCultureId())).toList();
    }
    
}
