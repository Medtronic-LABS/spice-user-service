package com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.impl;

import java.util.Objects;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.MentalHealthDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealthDetails;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.repository.MentalHealthRepository;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.MentalHealthService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;

/**
 * This class implements the MentalHealthService class and contains business
 * logic for the operations of MentalHealth Entity.
 *
 * @author Karthick Murugesan
 */
@Service
public class MentalHealthServiceImpl implements MentalHealthService {

	@Autowired
	MentalHealthRepository mentalHealthRepository;

	@Autowired
	PatientTrackerService patientTrackerService;

	private ModelMapper mapper = new ModelMapper();

	/**
	 * {@inheritDoc}
	 */
	public MentalHealth createOrUpdateMentalHealth(MentalHealth mentalHealth) {
		MentalHealth newMentalHealth;
		if (Objects.isNull(mentalHealth.getPatientTrackId())) {
			throw new BadRequestException(10010);
		}
		PatientTracker patientTracker = patientTrackerService
			.getPatientTrackerById(mentalHealth.getPatientTrackId());
		setPhq4Score(mentalHealth);
		mapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
		if (Objects.isNull(mentalHealth.getId())) {
			MentalHealth oldMentalHealth = mentalHealthRepository.findByPatientTrackIdAndIsDeletedAndIsLatest(
					mentalHealth.getPatientTrackId(), Constants.BOOLEAN_FALSE, Constants.BOOLEAN_TRUE);
			if (!Objects.isNull(oldMentalHealth)) {
				oldMentalHealth.setCreatedBy(null);
				mapper.map(mentalHealth, oldMentalHealth);
				oldMentalHealth.setLatest(Constants.BOOLEAN_TRUE);
				newMentalHealth = mentalHealthRepository.save(oldMentalHealth);
			} else {
				newMentalHealth = createMentalHealth(mentalHealth, patientTracker);
			}
		} else {
			MentalHealth existingMentalHealth = mentalHealthRepository.findByIdAndIsDeleted(mentalHealth.getId(),
					Constants.BOOLEAN_FALSE);
			if (Objects.isNull(existingMentalHealth)) {
				throw new DataNotFoundException(2001);
			}
			// delete data.created_at;
			boolean latestStatus = existingMentalHealth.isLatest();
			existingMentalHealth.setCreatedBy(null);
			mapper.map(mentalHealth, existingMentalHealth);
			existingMentalHealth.setLatest(latestStatus);
			newMentalHealth = mentalHealthRepository.save(existingMentalHealth);
		}
		updatePatientTracker(patientTracker, mentalHealth);
		return newMentalHealth;
	}

	/**
	 * Update the mental health details in patientTracker.
	 *
	 * @param patientTracker - entity
	 * @param mentalHealth - entity
	 * @author Karthick Murugesan
	 */
	private void updatePatientTracker(PatientTracker patientTracker, MentalHealth mentalHealth) {
		patientTracker.setTenantId(mentalHealth.getTenantId());
		if (!Objects.isNull(mentalHealth.getPhq4MentalHealth()) 
			&& !mentalHealth.getPhq4MentalHealth().isEmpty()) {
			patientTracker.setPhq4FirstScore(mentalHealth.getPhq4FirstScore());
			patientTracker.setPhq4SecondScore(mentalHealth.getPhq4SecondScore());
			patientTracker.setPhq4Score(mentalHealth.getPhq4Score());
			patientTracker.setPhq4RiskLevel(mentalHealth.getPhq4RiskLevel());
			patientTracker.setPhq9Score(null);
			patientTracker.setPhq9RiskLevel(null);
			patientTracker.setGad7Score(null);
			patientTracker.setGad7RiskLevel(null);
		}
		if (!Objects.isNull(mentalHealth.getPhq9MentalHealth()) 
			&& !mentalHealth.getPhq9MentalHealth().isEmpty()) {
			patientTracker.setPhq9Score(mentalHealth.getPhq9Score());
			patientTracker.setPhq9RiskLevel(mentalHealth.getPhq9RiskLevel());
		}
		if (!Objects.isNull(mentalHealth.getGad7MentalHealth()) 
			&& !mentalHealth.getGad7MentalHealth().isEmpty()) {
			patientTracker.setGad7Score(mentalHealth.getGad7Score());
			patientTracker.setGad7RiskLevel(mentalHealth.getGad7RiskLevel());
		}
		patientTrackerService.addOrUpdatePatientTracker(patientTracker);
	}

	/**
	 * Sets the phq4 first and second scores.
	 *
	 * @param mentalHealth - entity
	 * @author Karthick Murugesan
	 */
	public void setPhq4Score(MentalHealth mentalHealth) {
		mentalHealth.setPhq4FirstScore(Constants.ZERO);
		mentalHealth.setPhq4SecondScore(Constants.ZERO);
		if (!Objects.isNull(mentalHealth) && !Objects.isNull(mentalHealth.getPhq4MentalHealth())) {
			for (MentalHealthDetails mentalHealthDetails : mentalHealth.getPhq4MentalHealth()) {
				if (mentalHealthDetails.getDisplayOrder() == Constants.ONE
					|| mentalHealthDetails.getDisplayOrder() == Constants.TWO) {
					mentalHealth.setPhq4FirstScore(mentalHealth.getPhq4FirstScore() 
						+ mentalHealthDetails.getScore());
				} else if (mentalHealthDetails.getDisplayOrder() == Constants.THREE
					|| mentalHealthDetails.getDisplayOrder() == Constants.FOUR) {
					mentalHealth.setPhq4SecondScore(mentalHealth.getPhq4SecondScore() 
						+ mentalHealthDetails.getScore());
				}
			}
		}
	}

	/**
	 * {@inheritDoc}
	 */
	public MentalHealthDTO getMentalHealthDetails(RequestDTO requestData) {
		if (Objects.isNull(requestData.getPatientTrackId())) {
			throw new DataNotAcceptableException(10010);
		}
		MentalHealth mentalHealth = mentalHealthRepository
			.findByPatientTrackIdAndIsDeletedAndIsLatest(requestData.getPatientTrackId(),
			false, true);
		MentalHealthDTO mentalHealthDto = new MentalHealthDTO();
		if (!Objects.isNull(mentalHealth)) {
			mentalHealthDto.setId(mentalHealth.getId());
			if (requestData.getType().equals(Constants.PHQ4)) {
				mentalHealthDto.setPhq4MentalHealth(mentalHealth.getPhq4MentalHealth());
				mentalHealthDto.setPhq4RiskLevel(mentalHealth.getPhq4RiskLevel());
				mentalHealthDto.setPhq4Score(mentalHealth.getPhq4Score());
			}
			if (requestData.getType().equals(Constants.PHQ9)) {
				mentalHealthDto.setPhq9MentalHealth(mentalHealth.getPhq9MentalHealth());
				mentalHealthDto.setPhq9RiskLevel(mentalHealth.getPhq9RiskLevel());
				mentalHealthDto.setPhq9Score(mentalHealth.getPhq9Score());
			}
			if (requestData.getType().equals(Constants.GAD7)) {
				mentalHealthDto.setGad7MentalHealth(mentalHealth.getGad7MentalHealth());
				mentalHealthDto.setGad7RiskLevel(mentalHealth.getGad7RiskLevel());
				mentalHealthDto.setGad7Score(mentalHealth.getGad7Score());
			}
		}

		return mentalHealthDto;
	}

	/**
	 * {@inheritDoc}
	 */
	public MentalHealth createMentalHealth(MentalHealth mentalHealth, PatientTracker patientTracker) {
		mentalHealthRepository.updateLatestStatus(mentalHealth.getPatientTrackId());
		mentalHealth.setLatest(Constants.BOOLEAN_TRUE);
		mentalHealth.setAssessmentTenantId(UserSelectedTenantContextHolder.get());
		patientTracker.setPhq9Score(null);
		patientTracker.setPhq9RiskLevel(null);
		patientTracker.setGad7Score(null);
		patientTracker.setGad7RiskLevel(null);
		return mentalHealthRepository.save(mentalHealth);
	}

}
