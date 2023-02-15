package com.mdtlabs.coreplatform.spiceservice.mentalhealth.service;

import com.mdtlabs.coreplatform.common.model.dto.spice.MentalHealthDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;

/**
 * This is an interface to perform any actions in mentalHealth related entities.
 *
 * @author Karthick Murugesan created on Feb 07, 2023
 *
 */
public interface MentalHealthService {

    /**
     * Create or update a mental health details for patient.
     *
     * @param mentalHealth - entity
     * @return MentalHealth - entity
     */
    public MentalHealth createOrUpdateMentalHealth(MentalHealth mentalHealth);

    /**
     * Get a mental health details for a patient based on type.
     *
     * @param requestData a MentalHealthRequestDTO object
     * @return MentalHealthDTO - entity
     */
    public MentalHealthDTO getMentalHealthDetails(RequestDTO requestData);

    /**
     * Creates mental health.
     *
     * @param mentalHealth - entity
     * @return MentalHealth - entity
     */
    public MentalHealth createMentalHealth(MentalHealth mentalHealth, PatientTracker patientTracker,
            boolean updateLatestStatus);

    /**
     * This method is used to set phq4 score.
     *
     * @param mentalHealth entity
     */
    public void setPhq4Score(MentalHealth mentalHealth);

}
