package com.mdtlabs.coreplatform.spiceservice.common;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.RedRiskDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientComorbidity;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientDiagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.RedRiskNotification;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientComorbidityRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientDiagnosisRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.RedRiskNotificationRepository;

/**
 * <p>
 * This an interface class for redrisk module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class RedRiskService {

	private static PatientDiagnosisRepository patientDiagnosisRepository;

	private static PatientComorbidityRepository patientComorbidityRepository;

	private static RedRiskNotificationRepository redRiskNotificationRepository;
	
	@Autowired
	private RiskAlgorithm riskAlgorithm;

	@Autowired
	private RedRiskService(PatientDiagnosisRepository patientDiagnosisRepository,
		PatientComorbidityRepository patientComorbidityRepository,
		RedRiskNotificationRepository redRiskNotificationRepository) {
		RedRiskService.patientDiagnosisRepository = patientDiagnosisRepository;
		RedRiskService.patientComorbidityRepository = patientComorbidityRepository;
		RedRiskService.redRiskNotificationRepository = redRiskNotificationRepository;
	}

	/**
	 * Get patient risk level only if patient enrolled and completed the initial
	 * medical review.
	 *
	 * @param patientTracker - entity
	 * @param redRiskDto - dto
	 * @return redRisk - dto
	 * @author Niraimathi S
	 */
	public String getPatientRiskLevel(PatientTracker patientTracker, PatientDiagnosis patientDiagnosis,
		RedRiskDTO redRiskDto) {

		if (!Objects.isNull(redRiskDto.getDiabetesPatientType())
			&& !redRiskDto.getDiabetesPatientType().equals(Constants.KNOWN_DIABETES_PATIENT)) {
			if (!Objects.isNull(patientDiagnosis)) {
				patientDiagnosis = patientDiagnosisRepository
					.findByPatientTrackIdAndIsActiveAndIsDeleted(
					patientTracker.getId(), true, false);
			}
			
			List<PatientComorbidity> patientComorbidities = patientComorbidityRepository
				.getBytrackerId(patientTracker.getId(), Constants.BOOLEAN_TRUE,
				Constants.BOOLEAN_FALSE);
			redRiskDto.setDiabetesDiagControlledType(!Objects.isNull(patientDiagnosis)
				&& !Objects.isNull(patientDiagnosis.getDiabetesDiagControlledType())
				? patientDiagnosis.getDiabetesDiagControlledType() : "");
			redRiskDto.setComorbiditiesCount(patientComorbidities.size());

		}
		return riskAlgorithm.getRiskLevelForNewPatient(patientTracker, redRiskDto);
	}
}
