package com.mdtlabs.coreplatform.spiceservice.staticdata.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewStaticDataDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MetaFormDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.StaticDataDTO;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.staticdata.service.StaticDataService;

/**
 * <p>
 * StaticData Controller used to perform any action in the static data module like read and
 * write.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@RestController
@RequestMapping(value = "/static-data")
public class StaticDataController {

	@Autowired
	private StaticDataService staticDataService;

	/**
	 * <p>
	 * Fetch all the static data for spice service.
	 * </p>
	 *
	 * @return StaticDataDTO containing required data.
	 */
	@GetMapping("/details")
	public SuccessResponse<StaticDataDTO> getStaticData(@RequestParam("cultureId") Long cultureId) {
		return new SuccessResponse<>(SuccessCode.GET_STATIC_DATA, staticDataService.getStaticData(cultureId),
			HttpStatus.OK);
	}

	/**
	 * <p>
	 * Fetch all the medical review related data for spice service.
	 * </p>
	 * 
	 * @return Medical Review Static data
	 */
	@GetMapping("/medical-review")
	public SuccessResponse<MedicalReviewStaticDataDTO> getMedicalReviewStaticData(@RequestParam("cultureId") Long cultureId) {
		return new SuccessResponse<>(SuccessCode.GET_MEDICAL_REVIEW_STATIC_DATA,
				staticDataService.getMedicalReviewStaticData(cultureId), HttpStatus.OK);
	}
	
	/**    
	 * <p>
	 * Fetch meta form data based on form name.
	 * </p>
	 * 
	 * @param form - form name
	 * @return Meta form Static data
	 */
	@GetMapping("/get-meta-form")
	public SuccessResponse<MetaFormDTO> getMetaFormData(@RequestParam(Constants.FORM) String form) {
		return new SuccessResponse<>(SuccessCode.GET_META_DATA,
				staticDataService.getMetaFormData(form), HttpStatus.OK);
	}

}
