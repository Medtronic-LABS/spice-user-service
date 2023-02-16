package com.mdtlabs.coreplatform.spiceservice.symptom.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.model.entity.spice.Symptom;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.symptom.repository.SymptomRepository;
import com.mdtlabs.coreplatform.spiceservice.symptom.service.SymptomService;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * This service class contain all the business logic for symptom module and perform
 * all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class SymptomServiceImpl extends GenericServiceImpl<Symptom> implements SymptomService {

	@Autowired
	private SymptomRepository symptomRepository;
	
	/**
	 * {@inheritDoc}
	 */
	public List<Symptom> getSymptoms() {
		if (Constants.SYMPTOMS.isEmpty()) {
		    Constants.SYMPTOMS = symptomRepository.findByIsDeletedFalseAndIsActiveTrue();
		}
		return Constants.SYMPTOMS;
	}

	/**
	 * {@inheritDoc}
	 */
	public List<Symptom> getSymptoms(Long cultureId) {
		if (Constants.SYMPTOMS.isEmpty()) {
		    Constants.SYMPTOMS = symptomRepository.findByIsDeletedFalseAndIsActiveTrue();
		}
		return Constants.SYMPTOMS.stream().filter(obj -> cultureId.equals(obj.getCultureId())).toList();
	}
}
