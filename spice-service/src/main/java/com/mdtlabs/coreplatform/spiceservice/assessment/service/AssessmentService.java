package com.mdtlabs.coreplatform.spiceservice.assessment.service;

import com.mdtlabs.coreplatform.common.model.dto.spice.AssessmentDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AssessmentResponseDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;

/**
 * This is an interface to perform any actions in assessment related entities.
 *
 * @author Karthick Murugesan
 *
 */
public interface AssessmentService {

	/**
	 * Creats a new assessment based on AssessmentDTO.
	 *
	 * @param assessmentDto Object with patient assessment data.
	 * @return assessmentDTO - entity
	 */
	public AssessmentResponseDTO createAssessment(AssessmentDTO assessmentDto);

	/**
	 * Creates a new assessment BP Log.
	 *
	 * @param bpLog - entity
	 */
	public BpLog createAssessmentBpLog(BpLog bpLog);

	/**
	 * Create a new assessment Glucose Log.
	 *
	 * @param glucoseLog - entity
	 * @return glucoseLog - entity
	 */
	public GlucoseLog createAssessmentGlucoseLog(GlucoseLog glucoseLog);
	
	/**
	 * This method is used to clear the api role permission map.
	 */
	void clearApiPermissions();

}
