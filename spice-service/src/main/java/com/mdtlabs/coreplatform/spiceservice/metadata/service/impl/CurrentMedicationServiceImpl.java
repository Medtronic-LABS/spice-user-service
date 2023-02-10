package com.mdtlabs.coreplatform.spiceservice.metadata.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.model.entity.spice.CurrentMedication;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.metadata.repository.CurrentMedicationRespository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.CurrentMedicationService;

/**
 * <p>
 * This service class contain all the business logic for current medication module and perform
 * all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class CurrentMedicationServiceImpl extends GenericServiceImpl<CurrentMedication>
	implements CurrentMedicationService {

	@Autowired
	private CurrentMedicationRespository currentMedicationRespository;

	/**
     * {@inheritDoc}
     */
	public List<CurrentMedication> findByIsDeletedFalseAndIsActiveTrue() {
		return currentMedicationRespository.findByIsDeletedFalseAndIsActiveTrue();
	}

    /**
     * {@inheritDoc}
     */
	public List<CurrentMedication> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId) {
		return currentMedicationRespository.findByCultureIdAndIsDeletedFalseAndIsActiveTrue(cultureId);
	}

}
