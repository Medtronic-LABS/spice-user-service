package com.mdtlabs.coreplatform.spiceservice;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserResponseDTO;
import com.mdtlabs.coreplatform.common.model.entity.Organization;

/**
 * This interface is used to access user service APIs.
 *
 * @author Niraimathi S
 *
 */
@FeignClient(name = "user-service")
public interface UserApiInterface {

    @GetMapping("/user/details/{id}")
    public UserListDTO getPrescriberDetails(@RequestHeader("Authorization") String authToken,
        @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId, @PathVariable long id);

    @PostMapping("/user/get-by-ids")
    public ResponseEntity<Map<Long, UserDTO>> getUsers(@RequestHeader("Authorization") String authToken,
        @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId, @RequestBody Set<Long> ids);

    @PostMapping("/user/get-by-rolename")
    public ResponseEntity<List<UserResponseDTO>> getUsersByRoleName(@RequestHeader("Authorization") String authToken,
        @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId, @RequestBody String roleName);

    @GetMapping(value = "/organization/details/{formDataId}/{formName}")
    public ResponseEntity<Organization> getOrganizationByFormDataIdAndName(@RequestHeader("Authorization") String token,
        @RequestHeader(Constants.HEADER_TENANT_ID) long tenantId,
        @PathVariable(Constants.FORM_DATA_ID) long organizationId, @PathVariable(Constants.FORM_NAME) String formName);

}
