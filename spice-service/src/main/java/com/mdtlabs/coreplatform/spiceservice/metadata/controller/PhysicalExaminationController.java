package com.mdtlabs.coreplatform.spiceservice.metadata.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.controller.GenericController;
import com.mdtlabs.coreplatform.common.model.entity.spice.PhysicalExamination;

/**
 * <p>
 * Physical examination Controller used to perform any action in the physical examination module like read and
 * write.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@RestController
@RequestMapping(value = "/physical-examination")
public class PhysicalExaminationController extends GenericController<PhysicalExamination> {

}
