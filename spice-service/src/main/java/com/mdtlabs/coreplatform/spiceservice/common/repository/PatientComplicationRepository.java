package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientComorbidity;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientComplication;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the PatientComplication module
 * action in database. In query annotation (nativeQuery = true) the below query
 * perform like SQL. Otherwise its perform like HQL default value for
 * nativeQuery FALSE
 * </p>
 *
 * @author Karthick Murugesan created on Feb 06, 2023
 */
@Repository
public interface PatientComplicationRepository extends JpaRepository<PatientComplication, Long> {

    /**
     * <p>
     * Get list of PatientComplication by patientTracker and isDeleted.
     * </p>
     * 
     * @param patientTrackId - patient track id
     * @return PatientComplication entity
     */
    public List<PatientComplication> findByPatientTrackIdAndIsDeleted(Long patientTrackId,
            Boolean isDeleted);
        
    /**
     * <p>
     * Get list of PatientComplication by patientTracker.
     * </p>
     * 
     * @param patientTrackId - patient track id
     * @return PatientComplication entity
     */
    public List<PatientComplication> findBypatientTrackId(long patientTrackId);
}
