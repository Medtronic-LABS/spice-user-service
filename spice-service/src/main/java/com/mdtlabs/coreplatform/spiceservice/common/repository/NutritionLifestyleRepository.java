package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.NutritionLifestyle;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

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
public interface NutritionLifestyleRepository extends GenericRepository<NutritionLifestyle> {
    
	public static final String GET_NUTRITION_LIFESTYLE_BY_CULTURE = " select nutritionLifestyle from NutritionLifestyle nutritionLifestyle where nutritionLifestyle.cultureId = :cultureId Order "
            + "by nutritionLifestyle.displayOrder ASC";

    /**
	 * <p>
	 * This method used to get the list of lifestyle.
	 * </p>
	 *
	 * @return List of NutritionLifestyle
	 */
	public List<NutritionLifestyle> findByIsDeletedFalseAndIsActiveTrue();

	/**
	 * <p>
	 * This method used to get the list of NutritionLifestyle based on cluture id.
	 * </p>
	 *
	 * @param cultureId
	 * @return List of NutritionLifestyle
	 */
	@Query(value = GET_NUTRITION_LIFESTYLE_BY_CULTURE)
    public List<NutritionLifestyle> getNutritionLifestyleByCulture(Long cultureId);

	/**
	 * <p>
	 * This method used to get the list of lifestyle.
	 * </p>
	 *
	 * @Param ids
	 * @return Set of NutritionLifestyle
	 */
	public Set<NutritionLifestyle> findByIdInAndIsDeletedFalseAndIsActiveTrue(Set<Long> ids);

}
