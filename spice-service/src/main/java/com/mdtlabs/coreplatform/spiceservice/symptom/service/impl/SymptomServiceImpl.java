package com.mdtlabs.coreplatform.spiceservice.symptom.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.model.entity.spice.Symptom;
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
public class SymptomServiceImpl implements SymptomService {

	@Autowired
	private SymptomRepository symptomRepository;
	
	private List<Symptom> symptoms = new ArrayList<>();

	/**
	 * {@inheritDoc}
	 */
	public List<Symptom> getAllSymptoms() {
		if (symptoms.isEmpty()) {
			symptoms = symptomRepository.findAll();
		}
		return symptoms;
	}

	/**
	 * {@inheritDoc}
	 */
	public Symptom addSymptom(Symptom symptom) {
		if (null == symptom) {
			throw new BadRequestException(1000);
		}
		symptoms.clear();
		return symptomRepository.save(symptom);
	}
}
