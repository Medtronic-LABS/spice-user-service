package com.mdtlabs.coreplatform.spiceservice.patient.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LifestyleDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientDetailDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientGetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTrackerDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PregnancyDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Patient;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientPregnancyDetails;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * This is an interface to perform any actions in patient related entities.
 *
 * @author Niraimathi S created on Feb 7, 2023
 */
public interface PatientService extends GenericService<Patient> {
   
    /**
     * This method adds a new patient.
     *
     * @param patient - enrollment request DTO
     * @return Patient Entity
     */
    public EnrollmentResponseDTO createPatient(EnrollmentRequestDTO patient);

    /**
     * Gets Patient details.
     *
     * @param requestData Request data containing fields like patientTrackId,
     *                    tenantId to get patient details.
     * @return Patient Entity
     */
    public PatientTrackerDTO getPatientDetails(PatientGetRequestDTO requestData);

    /**
     * Create pregnancy details to the patient.
     *
     * @param requestData Request data containing pregnancy details
     * @return PatientPregnancyDetails Entity.
     */
    public PregnancyDetailsDTO createPregnancyDetails(PregnancyDetailsDTO requestData);

    /**
     * Gets Pregnancy details of a patient.
     *
     * @param requestData Request data with patientTrackId and PatientPregnancy Id
     * @return PregnancyDetailsDTO -pregnancy details.
     */
    public PregnancyDetailsDTO getPregnancyDetails(GetRequestDTO requestData);

    /**
     * Updates a patients pregnancy details.
     *
     * @param requestData Request data containing updated pregnancy details.
     * @return Updated Patient's pregnancy details.
     */
    public PatientPregnancyDetails updatePregnancyDetails(PregnancyDetailsDTO requestData);

    /**
     * Gets Patient basic details.
     *
     * @param request - request data
     * @return Patient
     */
    public PatientDetailDTO getPatientBasicDetails(CommonRequestDTO request);

    /**
     * Updates the patient details.
     *
     * @param patient - patient data
     * @return PatientDetailDTO - updated patient
     */
    public PatientDetailDTO updatePatientDetails(PatientDetailDTO patient);

    /**
     * Gets the patient lifestyle details.
     *
     * @param request - request data
     * @return updated patient
     */
    public List<LifestyleDTO> getPatientLifeStyleDetails(CommonRequestDTO request);
    
    /**
     * This method is used to list the patient details.
     *
     * @param patientRequestDto - entity
     * @return Map - patient list map
     */
    public ResponseListDTO listMyPatients(PatientRequestDTO patientRequestDto);
    
    /**
     * This method is used to search the patient with fields like national id,
     * program id etc.
     *
     * @param patientRequestDto entity
     * @return Map - patient map
     */
    public ResponseListDTO searchPatients(PatientRequestDTO patientRequestDto);
    
    /**
     * This method is used to get the patients list with advance search.
     *
     * @param patientRequestDto - entity
     * @return Map - patient map
     */
    public ResponseListDTO patientAdvanceSearch(PatientRequestDTO patientRequestDto);
	
	/**
     * <p>
	 * Removes the patient details
     * </p>
	 * 
	 * @param patient
	 * @return updated patient
	 */
	public Patient removePatientDetails(PatientRequestDTO patient);
}
