package com.mdtlabs.coreplatform.spiceservice.metadata.repository;

import java.util.List;
import java.util.Set;

import com.mdtlabs.coreplatform.common.model.entity.spice.ModelQuestions;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * This interface is responsible for performing database operations between
 * server and ModelQuestions entity.
 *
 * @author Niraimathi S
 *
 */
public interface ModelQuestionsRepository extends GenericRepository<ModelQuestions> {
	
	/**
	 * <p>
	 * Gets list of ModelQuestions entities based on countryId and isDeleted fields.
	 * </p>
	 *
	 * @param countryId country Id
	 * @param isDeleted isDeleted value
	 * @return List of ModelQuestions entities
	 */
	public List<ModelQuestions> findByCountryIdAndIsDeleted(Long countryId, boolean isDeleted);

	/**
	 * <p>
	 * Gets list of ModelQuestions entities based on isDefault and isDeleted Fields.
	 * </p>
	 *
	 * @param isDefault isDefault value
	 * @param isDeleted isDeleted value
	 * @return List of ModelQuestions entities
	 */
	public List<ModelQuestions> findByIsDefaultAndIsDeleted(boolean isDefault, boolean isDeleted);
	
	/**
	 * <p>
	 * Gets list of active model questions.
	 * </p>
	 * 
	 * @return List of ModelQuestions entities
	 */
    public List<ModelQuestions> findByIsDeletedFalseAndIsActiveTrue();
    
    /**
     * <p>
     * Gets list of model questions by country id.
     * </p>
     * 
     * @param countryId
     * @param false1
     * @param true1
     * @return List of ModelQuestions entities.
     */
    public List<ModelQuestions> findByCountryIdAndIsDeletedAndIsActive(Long countryId, Boolean false1, Boolean true1);

}
