package com.mdtlabs.coreplatform.userservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * <p>
 * This interface is used for spice service feign.
 * </p>
 *
 * @author Prabu created on Feb 10, 2023
 */
@FeignClient(name = "spice-service", url = "${app.spiceService}")
public interface SpiceApiInterface {

	@GetMapping("/assessment/clear")
	public ResponseEntity<Boolean> clearApiPermissions(@RequestHeader("Authorization") String token);
}
