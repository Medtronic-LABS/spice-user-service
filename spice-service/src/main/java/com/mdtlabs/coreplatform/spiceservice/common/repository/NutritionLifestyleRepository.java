package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.Complaints;
import com.mdtlabs.coreplatform.common.model.entity.spice.NutritionLifestyle;

/**
 * <p>
 * This is the repository which acts as link between server side and database. 
 * This class is used to perform all the complaints module action in database.
 * In query annotation (nativeQuery = true), the below query perform like SQL. 
 * Otherwise it performs like HQL.
 *  </p>
 *
 * @since Jun 30, 2022
 * @author Karthick Murugesan
 */
@Repository
public interface NutritionLifestyleRepository extends JpaRepository<NutritionLifestyle, Long> {
    
    /**
	 * This method used to get the list of lifestyle.
	 *
	 * @return List of Complaints
	 */
	List<NutritionLifestyle> findByIsDeletedFalseAndIsActiveTrue();
}
