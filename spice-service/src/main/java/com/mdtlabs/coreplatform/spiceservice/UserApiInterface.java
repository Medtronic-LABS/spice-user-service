package com.mdtlabs.coreplatform.spiceservice;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OtherMedicationDTO;
import com.mdtlabs.coreplatform.common.model.entity.User;

/**
 * This interface is used to access user service APIs.
 *
 * @author Niraimathi S
 *
 */
@FeignClient(name = "user-service")
public interface UserApiInterface {

	@GetMapping("")
	public UserDTO getLoggedInUser();

	@GetMapping("/organization/get-user-tenants/{id}")
	public List<Long> getUserTenants(@PathVariable long id);

	@GetMapping("/user/{id}")
	public ResponseEntity<UserDTO> getPrescriberDetails(@RequestHeader("Authorization") String authToken,
			@RequestHeader("TenantId") Long tenantId, @PathVariable long id);

	@PostMapping("/user/get-by-tenants")
	public List<User> getUsersBasedOnOrgId(@RequestHeader("Authorization") String authToken,
		@RequestHeader("TenantId") Long tenantId, @RequestBody List<Long> orgIds);


}
