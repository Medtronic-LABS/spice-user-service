package com.mdtlabs.coreplatform.spiceadminservice.labtest.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResult;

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
public interface LabTestResultRepository extends JpaRepository<LabTestResult, Long> {

	/**
	 * <p>
	 * Gets lab test result by id and is deleted
	 * </p>
	 *
	 * @param id - id
	 * @param isDeleted - true or false
	 * @return LabTestResult - entity
	 */
	public LabTestResult findByIdAndIsDeletedAndTenantId(long id, boolean isDeleted, Long tenantId);

}
