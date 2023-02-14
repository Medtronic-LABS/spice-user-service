package com.mdtlabs.coreplatform.spiceservice.frequency.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.model.entity.spice.Frequency;
import com.mdtlabs.coreplatform.spiceservice.frequency.repository.FrequencyRepository;
import com.mdtlabs.coreplatform.spiceservice.frequency.service.FrequencyService;

/**
 * <p>
 * This class implements the Frequency interface and contains actual business
 * logic to perform operations on frequency entities.
 * </p>
 *
 * @since Jun 20, 2022
 * @author Niraimathi
 */
@Service
public class FrequencyServiceImpl implements FrequencyService {

	@Autowired
	private FrequencyRepository frequencyRepository;
	
	private List<Frequency> frequencies = new ArrayList<>();

	/**
     * {@inheritDoc}
     */
	public Frequency addFrequency(Frequency frequency) {
		if (Objects.isNull(frequency)) {
			throw new BadRequestException(1651);
		}
		frequencies.clear();
		return frequencyRepository.save(frequency);
	}

	/**
     * {@inheritDoc}
     */
	public Frequency getFrequencyById(long id) {
		if (frequencies.isEmpty()) {
			frequencies = findByIsDeletedFalseAndIsActiveTrue();
		}
		return frequencies.stream().filter(frequency -> frequency.getId().equals(id)).findFirst().get();
	}

	/**
     * {@inheritDoc}
     */
	public Frequency getFrequencyByFrequencyNameAndType(String name, String type) {
		if (frequencies.isEmpty()) {
			frequencies = findByIsDeletedFalseAndIsActiveTrue();
		}
		return frequencies.stream().filter(frequency -> 
			frequency.getName().equals(name) && frequency.getType().equals(type)).findFirst().get();
	}

	/**
     * {@inheritDoc}
     */
	public List<Frequency> getFrequencyListByRiskLevel(String riskLevel) {
		if (frequencies.isEmpty()) {
			frequencies =  findByIsDeletedFalseAndIsActiveTrue();
		}
		return frequencies.stream().filter(frequency -> (!Objects.isNull(frequency)
                && !Objects.isNull(frequency.getRiskLevel()) && frequency.getRiskLevel().equals(riskLevel))).toList();
	}

	/**
     * {@inheritDoc}
     */
	public List<Frequency> findByIsDeletedFalseAndIsActiveTrue() {
		if (frequencies.isEmpty()) {
			frequencies =  frequencyRepository.findByIsDeletedFalseAndIsActiveTrue();
		}
		return frequencies;
	}

    /**
     * {@inheritDoc}
     */
	public List<Frequency> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId) {
		return frequencyRepository.findByCultureIdAndIsDeletedFalseAndIsActiveTrue(cultureId);
	}

}
