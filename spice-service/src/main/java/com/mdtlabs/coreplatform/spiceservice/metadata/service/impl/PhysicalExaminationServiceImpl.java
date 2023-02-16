package com.mdtlabs.coreplatform.spiceservice.metadata.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.spice.PhysicalExamination;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PhysicalExaminationRepository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.PhysicalExaminationService;

/**
 * <p>
 * This service class contain all the business logic for physical examination
 * module and perform all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class PhysicalExaminationServiceImpl implements PhysicalExaminationService {

	@Autowired
	private PhysicalExaminationRepository physicalExaminationRepository;

	/**
     * {@inheritDoc}
     */
	public List<PhysicalExamination> findByIsDeletedFalseAndIsActiveTrue() {
		if (Constants.PHYSICALEXAMINATIONS.isEmpty()) {
			Constants.PHYSICALEXAMINATIONS = physicalExaminationRepository
				.findByIsDeletedFalseAndIsActiveTrue();
		}
		return Constants.PHYSICALEXAMINATIONS;
	}
	
	/**
     * {@inheritDoc}
     */
	public Set<PhysicalExamination> getPhysicalExaminationByIds(Set<Long> ids) {
	    return physicalExaminationRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(ids);
	}

    /**
     * {@inheritDoc}
     */
    public List<PhysicalExamination> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId) {
        if (Constants.PHYSICALEXAMINATIONS.isEmpty()) {
			Constants.PHYSICALEXAMINATIONS = physicalExaminationRepository.findByIsDeletedFalseAndIsActiveTrue();
		}
        return Constants.PHYSICALEXAMINATIONS.stream().filter(phyExam -> cultureId.equals(phyExam.getCultureId())).toList();
    }
}
