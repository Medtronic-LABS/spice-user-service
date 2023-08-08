package com.mdtlabs.coreplatform.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.message.SuccessCode;
import com.mdtlabs.coreplatform.message.SuccessResponse;


/**
 * <p>
 * Email Controller used to perform any action related to Email services track
 * like read and write.
 * </p>
 *
 * @author VigneshKumar created on 22 July 2022
 * 
 */
@RestController
@RequestMapping(value = "health-check")
public class HealthCheckController {
 
    @GetMapping
	public SuccessResponse<Boolean> healthCheck() {
		return new SuccessResponse(SuccessCode.HEALTH_CHECK, 
				Boolean.TRUE, HttpStatus.OK);
	}
}
