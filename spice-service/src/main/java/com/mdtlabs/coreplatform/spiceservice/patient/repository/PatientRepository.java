package com.mdtlabs.coreplatform.spiceservice.patient.repository;

import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.Patient;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the user module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author VigneshKumar created on Jun 20, 2022
 */
@Repository
public interface PatientRepository extends GenericRepository<Patient> {

    /**
     * Gets a patient details by find by Id and isDeleted.
     *
     * @param id        - patient Id
     * @param isDeleted - isDeleted value
     * @return Patient Entity
     */
    public Patient findByIdAndIsDeleted(Long id, boolean isDeleted);

    /**
     * Gets a patient bassed in Id, tenantId and IsDeleted values.
     *
     * @param id        - patient Id
     * @param isDeleted - isDeleted value
     * @param tenantId  - tenantId
     * @return Patient Entity
     */
    public Patient findByIdAndIsDeletedAndTenantId(Long id, boolean isDeleted, Long tenantId);

}
