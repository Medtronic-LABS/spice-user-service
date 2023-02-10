package com.mdtlabs.coreplatform.spiceservice.metadata.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.model.entity.spice.Lifestyle;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.metadata.repository.LifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.LifestyleService;

/**
 * <p>
 * This service class contain all the business logic for lifestyle module and perform
 * all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class LifestyleServiceImpl extends GenericServiceImpl<Lifestyle> implements LifestyleService {

	@Autowired
	private LifestyleRepository lifestyleRepository;
	
	private List<Lifestyle> lifestyles = new ArrayList<>();

	/**
     * {@inheritDoc}
     */
	public List<Lifestyle> findByIsDeletedFalseAndIsActiveTrue() {
		if(lifestyles.isEmpty())
			lifestyles = lifestyleRepository.findByIsDeletedFalseAndIsActiveTrue();
		return lifestyles;
	}
	
	/**
     * {@inheritDoc}
     */
	public List<Lifestyle> getLifestylesByIds(List<Long> ids) {
		if (lifestyles.isEmpty()) {
			lifestyles = findByIsDeletedFalseAndIsActiveTrue();
		}
		return lifestyles.stream().filter(lifestyle -> ids.contains(lifestyle.getId())).toList();
	}

    /**
     * {@inheritDoc}
     */	
	public List<Lifestyle> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId) {
		return lifestyleRepository.findByCultureIdAndIsDeletedFalseAndIsActiveTrue(cultureId);
	}
}
