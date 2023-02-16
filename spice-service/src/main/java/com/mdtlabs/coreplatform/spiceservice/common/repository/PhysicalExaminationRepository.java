package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.PhysicalExamination;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * <p>
 * This is the repository which acts as link between server side and database. 
 * This class is used to perform all the complaints module action in database.
 * In query annotation (nativeQuery = true), the below query perform like SQL. 
 * Otherwise it performs like HQL.
 * </p>
 *
 * @since Jun 30, 2022
 * @author Karthick Murugesan
 */
@Repository
public interface PhysicalExaminationRepository extends GenericRepository<PhysicalExamination> {

	/**
	 * This method is used to get list of Physical Examination entites.
	 *
	 * @return List of Physical Examination
	 */
	List<PhysicalExamination> findByIsDeletedFalseAndIsActiveTrue();

	/**
	 * <p>
	 * This method is used to get list of Physical Examination entites based on culture id.
	 * </p>
	 * 
	 * @return List of Physical Examination
	 */
	public List<PhysicalExamination> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId);

	/**
	 * <p>
	 * This method is used to get list of Physical Examination entites based on ids.
	 * </p>
	 *
	 * @parem ids 
	 * @return Set of Physical Examination
	 */
	public Set<PhysicalExamination> findByIdInAndIsDeletedFalseAndIsActiveTrue(Set<Long> ids);
}
