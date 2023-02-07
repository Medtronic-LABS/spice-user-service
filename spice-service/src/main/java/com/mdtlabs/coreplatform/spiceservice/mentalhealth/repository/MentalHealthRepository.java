package com.mdtlabs.coreplatform.spiceservice.mentalhealth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;

/**
 * This repository class is responsible for communication between database and
 * server side.
 *
 * @author Karthick Murugesan created on Feb 07, 2023
 */
@Repository
public interface MentalHealthRepository extends JpaRepository<MentalHealth, Long> {

    /**
     * This method is used to get mental health by patient track id.
     *
     * @param patientTrackId - patient track id
     * @param isDeleted      - true or false
     * @param isLatest       - true or false
     * @return Mental health - entity
     */
    public MentalHealth findByPatientTrackIdAndIsDeletedAndIsLatest(Long patientTrackId, Boolean isDeleted,
            Boolean isLatest);

    /**
     * This method is used to get mental health by id.
     *
     * @param id        - mental health id
     * @param isDeleted - true or false
     * @return MentalHealth - entity
     */
    public MentalHealth findByIdAndIsDeleted(Long id, Boolean isDeleted);

}
