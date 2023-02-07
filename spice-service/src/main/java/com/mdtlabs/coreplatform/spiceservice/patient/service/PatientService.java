package com.mdtlabs.coreplatform.spiceservice.patient.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LifestyleDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientDetailDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientGetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTrackerDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PregnancyRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Patient;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientPregnancyDetails;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * This is an interface to perform any actions in patient related entities.
 *
 * @author Niraimathi S created on Feb 06, 2023
 */
public interface PatientService extends GenericService<Patient> {
    /**
     * This method adds a new patient.
     *
     * @param patient - enrollment request dto
     * @return Patient Entity
     * @author Niraimathi S
     */
    public EnrollmentResponseDTO createPatient(EnrollmentRequestDTO patient);

    /**
     * Gets Patient details.
     *
     * @param requestData Request data containing fields like patientTrackId,
     *                    tenantId to get patient details.
     * @return Patient Entity
     * @author Niraimathi S
     */
    public PatientTrackerDTO getPatientDetails(PatientGetRequestDTO requestData);

    /**
     * Create pregnancy details to the patient.
     *
     * @param requestData Request data containing pregnancy details
     * @return PatientPregnancyDetails Entity.
     * @author Niraimathi S
     */
    public PatientPregnancyDetails createPregnancyDetails(PregnancyRequestDTO requestData);

    /**
     * Gets Pregnancy details of a patient.
     *
     * @param requestData Request data with patientTrackId and PatientPregnancy Id
     * @return PatientPregnancyDetails entity.
     * @author Niraimathi S
     */
    public PatientPregnancyDetails getPregnancyDetails(GetRequestDTO requestData);

    /**
     * Updates a patients pregnancy details.
     *
     * @param requestData Request data containing updated pregnancy details.
     * @return Updated Patient's pregnancy details.
     * @author Niraimathi S
     */
    public PatientPregnancyDetails updatePregnancyDetails(PregnancyRequestDTO requestData);

    /**
     * Gets Patient basic details
     *
     * @param request
     * @return Patient
     * @author Karthick Murugesan
     */
    public Patient getPatientBasicDetails(CommonRequestDTO request);

    /**
     * Gets lifestyle details
     *
     * @param request
     * @return List of LifestyleDTO
     * @author Karthick Murugesan
     */

    /**
     * Updates the patient details
     *
     * @param patient
     * @return updated patient
     * @author Karthick Murugesan
     */
    public Patient updatePatientDetails(PatientDetailDTO patient);

    /**
     * Gets the patient lifestyle details
     *
     * @param request
     * @return updated patient
     * @author Karthick Murugesan
     */
    public List<LifestyleDTO> getPatientLifeStyleDetails(CommonRequestDTO request);
}
