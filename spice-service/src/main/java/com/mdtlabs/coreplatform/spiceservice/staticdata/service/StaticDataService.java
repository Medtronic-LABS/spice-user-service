package com.mdtlabs.coreplatform.spiceservice.staticdata.service;

import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewStaticDataDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MetaFormDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.StaticDataDTO;

/**
 * <p>
 * This an interface class for static data module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface StaticDataService {

	/**
	 * TO get static data.
	 *
	 * @return StaticDataDTO - entity
	 */
	StaticDataDTO getStaticData();

	/**
	 * To get medical review related static data.
	 *
	 * @return MedicalReviewStaticDataDTO - entity
	 */
	MedicalReviewStaticDataDTO getMedicalReviewStaticData();
	
	MetaFormDTO getMetaFormData(String form);

}
