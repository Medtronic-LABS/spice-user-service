package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.NutritionLifestyle;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the complaints module action in
 * database. In query annotation (nativeQuery = true) the below query perform
 * like SQL. Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author Karthick Murugesan
 */
@Repository
public interface NutritionLifestyleRepository extends JpaRepository<NutritionLifestyle, Long> {

    public static final String GET_NUTRITION_LIFESTYLE_BY_IDS = "select nutritionLifestyle from NutritionLifestyle"
            + " as nutritionLifestyle where nutritionLifestyle.id in (:nutritionLifestyleIds)";
    public static final String GET_ALL_VALUES = " select lifestyles from NutritionLifestyle lifestyles";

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

    /**
     * This method is used to get all nutrition life style.
     *
     * @return List of NutritionLifestyle entity
     */
    @Query(value = GET_ALL_VALUES)
    public List<NutritionLifestyle> getAllNutritionLifestyles();
}
