package com.mdtlabs.coreplatform.spiceservice.frequency.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.model.entity.spice.Frequency;
import com.mdtlabs.coreplatform.spiceservice.frequency.repository.FrequencyRepository;
import com.mdtlabs.coreplatform.spiceservice.frequency.service.FrequencyService;

/**
 * This class implements the Frequency interface and contains actual business
 * logic to perform operations on frequency entities.
 *
 * @since Jun 20, 2022
 * @author Niraimathi
 */
@Service
public class FrequencyServiceImpl implements FrequencyService {

	@Autowired
	FrequencyRepository frequencyRepository;

	/**
	 * Adds a new frequency.
	 *
	 * @param frequency entity
	 * @return Frequency Entity.
	 */
	public Frequency addFrequency(Frequency frequency) {
		if (Objects.isNull(frequency)) {
			throw new BadRequestException(1651);
		}
		return frequencyRepository.save(frequency);
	}

	/**
	 * Retrieves frequency using frequency Id.
	 *
	 * @param id - frequency id
	 * @return Frequency Entity.
	 */
	public Frequency getFrequencyById(long id) {
		return frequencyRepository.findByIdAndIsDeleted(id, false);
	}

	/**
	 * Retrieves frequency using frequency name and type.
	 *
	 * @param name - name
	 * @param type - type
	 * @return Frequency Entity.
	 */
	public Frequency getFrequencyByFrequencyNameAndType(String name, String type) {
		return frequencyRepository.findByNameIgnoreCaseAndTypeIgnoreCase(name, type);
	}

	/**
	 * Retrieves list of frequency using risk level.
	 *
	 * @param riskLevel - risk level
	 * @return Frequency- Entity.
	 */
	public List<Frequency> getFrequencyListByRiskLevel(String riskLevel) {
		return frequencyRepository.findAllByRiskLevel(riskLevel);
	}

	/**
	 * Finds by is deleted False and is active true.
	 *
	 * @return List of Frequency - List of Entity.
	 */
	public List<Frequency> findByIsDeletedFalseAndIsActiveTrue() {
		return frequencyRepository.findByIsDeletedFalseAndIsActiveTrue();
	}

}
