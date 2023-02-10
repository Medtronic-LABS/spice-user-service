package com.mdtlabs.coreplatform.spiceservice.metadata.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.model.entity.spice.Complication;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.metadata.repository.ComplicationRepository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.ComplicationService;

/**
 * <p>
 * This service class contain all the business logic for complication module and perform
 * all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class ComplicationServiceImpl extends GenericServiceImpl<Complication> implements ComplicationService {
	@Autowired
	ComplicationRepository complicationRepository;

	public List<Complication> findByIsDeletedFalseAndIsActiveTrue() {
		return complicationRepository.findByIsDeletedFalseAndIsActiveTrue();
	}

    /**
     * {@inheritDoc}
     */
	public List<Complication> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId) {
		return complicationRepository.findByCultureIdAndIsDeletedFalseAndIsActiveTrue(cultureId);
	}

}
