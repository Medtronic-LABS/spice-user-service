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
	 * <p>
	 * To get static data.
	 * </p>
	 * 
	 * @return StaticDataDTO - entity
	 */
	StaticDataDTO getStaticData(Long cultureId);

	/**
	 * <p>
	 * To get medical review related static data.
	 * </p>
	 * 
	 * @return MedicalReviewStaticDataDTO - entity
	 */
	MedicalReviewStaticDataDTO getMedicalReviewStaticData(Long cultureId);
	
	/**
	 * <p>
	 * Fetch meta form data based on form name.
	 * </p>
	 * 
	 * @param form - form name
	 * @return Meta form Static data
	 */
	MetaFormDTO getMetaFormData(String form);
}
