package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.ModelQuestions;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for ModelQuestions module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface ModelQuestionsService extends GenericService<ModelQuestions> {

    /**
     * Gets a all model questions
     * 
     * @return List of Model Questions
     */
    public List<ModelQuestions> getModelQuestions();
    
    /**
     * Gets a all model questions
     * 
     * @return List of Model Questions
     */
    public List<ModelQuestions> getModelQuestionsByIsDefault();

    /**
     * Gets a all model questions
     * 
     * @param cultureId
     * @param countryId
     * @return List of Model Questions
     */
    public List<ModelQuestions> getModelQuestions(Long cultureId, Long countryId);

    /**
     * Gets a all model questions by countryId
     * 
     * @param countryId
     * @return List of Model Questions
     */
    public List<ModelQuestions> getModelQuestions(Long countryId);
    
}
