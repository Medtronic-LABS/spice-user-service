package com.mdtlabs.coreplatform.spiceservice.frequency.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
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
	
	/**
     * {@inheritDoc}
     */
	public Frequency addFrequency(Frequency frequency) {
		if (Objects.isNull(frequency)) {
			throw new BadRequestException(1651);
		}
		return frequencyRepository.save(frequency);
	}

	/**
     * {@inheritDoc}
     */
	public Frequency getFrequencyById(long id) {
		if (Constants.FREQUENCY_LIST.isEmpty()) {
			Constants.FREQUENCY_LIST = findByIsDeletedFalseAndIsActiveTrue();
		}
        return Constants.FREQUENCY_LIST.stream().filter(frequency -> frequency.getId().equals(id)).findFirst()
                .orElseThrow(() -> new DataNotFoundException(1652));
	}

	/**
     * {@inheritDoc}
     */
	public Frequency getFrequencyByFrequencyNameAndType(String name, String type) {
		if (Constants.FREQUENCY_LIST.isEmpty()) {
			Constants.FREQUENCY_LIST = findByIsDeletedFalseAndIsActiveTrue();
		}
        return Constants.FREQUENCY_LIST.stream().filter(
                frequency -> frequency.getName().equals(name) && frequency.getType().equals(type)).findFirst().orElseThrow(() -> new DataNotFoundException(1653));
	}

	/**
     * {@inheritDoc}
     */
	public List<Frequency> getFrequencyListByRiskLevel(String riskLevel) {
		if (Constants.FREQUENCY_LIST.isEmpty()) {
			Constants.FREQUENCY_LIST =  findByIsDeletedFalseAndIsActiveTrue();
		}
		return Constants.FREQUENCY_LIST.stream().filter(frequency -> (!Objects.isNull(frequency)
                && !Objects.isNull(frequency.getRiskLevel()) && frequency.getRiskLevel().equals(riskLevel))).toList();
	}

	/**
     * {@inheritDoc}
     */
	public List<Frequency> findByIsDeletedFalseAndIsActiveTrue() {
		if (Constants.FREQUENCY_LIST.isEmpty()) {
			Constants.FREQUENCY_LIST =  frequencyRepository.findByIsDeletedFalseAndIsActiveTrue();
		}
		return Constants.FREQUENCY_LIST;
	}

    /**
     * {@inheritDoc}
	*/
	public List<Frequency> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId) {
		if (Constants.FREQUENCY_LIST.isEmpty()) {
			Constants.FREQUENCY_LIST = findByIsDeletedFalseAndIsActiveTrue();
		} 
		return Constants.FREQUENCY_LIST.stream().filter(fre -> cultureId.equals(fre.getCultureId())).toList();
	}

}
