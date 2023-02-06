package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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

    public static final String GET_NUTRITION_LIFESTYLE_BY_IDS = "select nutritionLifestyle from NutritionLifestyle"
        + " as nutritionLifestyle where nutritionLifestyle.id in (:nutritionLifestyleIds)";
    

    /**
     * <p>
     * This method used to get the Nutrition Lifestyle using set of ids.
     * </p>
     *
     * @param nutritionLifestyleIds - set of nutrition life style entity
     * @return Set of NutritionLifestyle Entity
     */
    @Query(value = GET_NUTRITION_LIFESTYLE_BY_IDS)
    public Set<NutritionLifestyle> getNutritionLifestyleByIds(
        @Param("nutritionLifestyleIds") Set<Long> nutritionLifestyleIds);

}
