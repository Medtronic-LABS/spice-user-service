package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

	public static final String GET_PHYSICAL_EXAMINATION_BY_IDS = "select physicalExamination from"
		+ " PhysicalExamination as physicalExamination where"
		+ " physicalExamination.id in (:physicalExaminationIds)";

	/**
	 * <p>
	 * This method used to get the Physical Examination using set of ids.
	 * </p>
	 *
	 * @param physicalExaminationIds - set of physical examination ids
	 * @return Set of PhysicalExamination Entity
	 */
	@Query(value = GET_PHYSICAL_EXAMINATION_BY_IDS)
	public Set<PhysicalExamination> getPhysicalExaminationByIds(
		@Param("physicalExaminationIds") Set<Long> physicalExaminationIds);

	/**
	 * This method is used to get list of Physical Examination entites.
	 *
	 * @return List of Physical Examination
	 */
	List<PhysicalExamination> findByIsDeletedFalseAndIsActiveTrue();
}
