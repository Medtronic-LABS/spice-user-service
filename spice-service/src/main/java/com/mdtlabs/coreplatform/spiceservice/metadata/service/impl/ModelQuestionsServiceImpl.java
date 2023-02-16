package com.mdtlabs.coreplatform.spiceservice.metadata.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.spice.ModelQuestions;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.metadata.repository.ModelQuestionsRepository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.ModelQuestionsService;

/**
 * <p>
 * This service class contain all the business logic for ModelQuestions module and perform
 * all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class ModelQuestionsServiceImpl extends GenericServiceImpl<ModelQuestions> implements ModelQuestionsService {

    @Autowired
    private ModelQuestionsRepository modelQuestionsRepository;

    /**
     * {@inheritDoc}
     */
    public List<ModelQuestions> getModelQuestions() {
        if(Constants.MODEL_QUESTIONS.isEmpty()) {
            Constants.MODEL_QUESTIONS = modelQuestionsRepository.findByIsDeletedFalseAndIsActiveTrue();
        }
        return Constants.MODEL_QUESTIONS;
    }

    /**
     * {@inheritDoc}
     */
    public List<ModelQuestions> getModelQuestionsByIsDefault() {
        if(Constants.MODEL_QUESTIONS.isEmpty()) {
            Constants.MODEL_QUESTIONS = modelQuestionsRepository.findByIsDeletedFalseAndIsActiveTrue();
        }

        return Constants.MODEL_QUESTIONS.stream().filter(obj -> obj.isDefault()).toList();
    }
   
    /**
     * {@inheritDoc}
     */
    public List<ModelQuestions> getModelQuestions(Long cultureId, Long countryId) {
        if(Constants.MODEL_QUESTIONS.isEmpty()) {
            Constants.MODEL_QUESTIONS = modelQuestionsRepository.findByIsDeletedFalseAndIsActiveTrue();
        }

        return Constants.MODEL_QUESTIONS.stream().filter(obj -> cultureId.equals(obj.getCultureId()) && countryId.equals(obj.getCountryId())).toList();
    }

    /**
     * {@inheritDoc}
     */
    public List<ModelQuestions> getModelQuestions(Long countryId) {
        if(Constants.MODEL_QUESTIONS.isEmpty()) {
            Constants.MODEL_QUESTIONS = modelQuestionsRepository.findByIsDeletedFalseAndIsActiveTrue();
        }

        return Constants.MODEL_QUESTIONS.stream().filter(obj -> countryId.equals(obj.getCountryId())).toList();
    }
}
