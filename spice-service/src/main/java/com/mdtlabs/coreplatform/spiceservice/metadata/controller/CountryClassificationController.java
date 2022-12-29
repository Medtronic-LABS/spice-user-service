package com.mdtlabs.coreplatform.spiceservice.metadata.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.controller.GenericTenantController;
import com.mdtlabs.coreplatform.common.model.entity.spice.CountryClassification;

/**
 * <p>
 * Country classification Controller used to perform any action in the country classification module like read and
 * write.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@RestController
@RequestMapping(value = "/country-classification")
public class CountryClassificationController extends GenericTenantController<CountryClassification> {

}
