package com.mdtlabs.coreplatform.userservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.common.Constants;

/**
 * <p>
 * This interface is used for cfr service feign.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@FeignClient(name = "cfr-service")
public interface CfrApiInterface {

    @PostMapping(value = "/quicksight/register-user")
    ResponseEntity<String> registerQuicksightUserByUsername(@RequestHeader(Constants.AUTHORIZATION) String authToken,
                                                            @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId,
                                                            @RequestBody String username);

    @PostMapping(value = "/quicksight/delete-user")
    ResponseEntity<String> deleteQuicksightUserByUsername(@RequestHeader(Constants.AUTHORIZATION) String authToken,
                                                          @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId,
                                                          @RequestBody String username);

    @GetMapping(value = "/user/clear-api")
    ResponseEntity<Boolean> clearApiPermissions(@RequestHeader("Authorization") String token);
}
