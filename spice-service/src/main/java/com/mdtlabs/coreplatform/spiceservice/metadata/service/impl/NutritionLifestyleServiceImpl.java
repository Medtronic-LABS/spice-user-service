package com.mdtlabs.coreplatform.spiceservice.metadata.service.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.validation.constraints.Null;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.spice.NutritionLifestyle;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.common.repository.NutritionLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.NutritionLifestyleService;
/**
 * <p>
 * This class has the service implementation for retreiving nutrition Lifestyle details.
 * </p>
 *
 * @since Feb 03, 2023
 * @author Shajini Varghese
 */
@Service
public class NutritionLifestyleServiceImpl extends GenericServiceImpl<NutritionLifestyle> implements NutritionLifestyleService {
	
	@Autowired
	private NutritionLifestyleRepository nutritionLifestyleRepository;

	/**
     * {@inheritDoc}
     */
	public List<NutritionLifestyle> findByIsDeletedFalseAndIsActiveTrue() {
		if (Constants.NUTRITION_LIFESTYLES.isEmpty()) {
			Constants.NUTRITION_LIFESTYLES = nutritionLifestyleRepository
				.findByIsDeletedFalseAndIsActiveTrue();
		}
		return Constants.NUTRITION_LIFESTYLES;
	}
	
	/**
     * {@inheritDoc}
     */
	public Set<NutritionLifestyle> getNutritionLifestyleByIds(Set<Long> ids) {	
	    return nutritionLifestyleRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(ids);
	}

	/**
     * {@inheritDoc}
     */
	public List<NutritionLifestyle> getNutritionLifestyles(Long cultureId) {
		if (Constants.NUTRITION_LIFESTYLES.isEmpty()) {
			Constants.NUTRITION_LIFESTYLES = nutritionLifestyleRepository
				.findByIsDeletedFalseAndIsActiveTrue();
		}
        return Constants.NUTRITION_LIFESTYLES.stream().filter(obj -> cultureId.equals(obj.getCultureId())).toList();
	}

}