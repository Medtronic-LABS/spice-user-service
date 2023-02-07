package com.mdtlabs.coreplatform.spiceservice.patient.repository;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    public static final String REMOVE_PATIENT = "UPDATE Patient SET isDeleted = :isDeleted WHERE id = :id";

    /**
     * This method is used to remove patient.
     *
     * @param isDeleted - true or false
     * @param id        - patient id
     */
    @Modifying
    @Transactional
    @Query(value = REMOVE_PATIENT)
    public void removePatient(@Param("isDeleted") boolean isDeleted, @Param("id") long id);

    public Patient findByIdAndIsDeleted(Long id, boolean isDeleted);

    public Patient findByIdAndIsDeletedAndTenantId(Long id, boolean isDeleted, Long tenantId);

}
