package com.mdtlabs.coreplatform.userservice;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.cfr.CfrRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.SiteListDTO;

/**
 * <p>
 * This interface is used for cfr service feign.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@FeignClient(name = "cfr-service", url = "${app.cfrService}")
public interface CfrApiInterface {

    @GetMapping(value = "/user/clear-api")
    ResponseEntity<Boolean> clearApiPermissions(@RequestHeader(Constants.AUTHORIZATION) String authToken);

    @PostMapping(value = "/user/user-list")
    ResponseEntity<Map<String, Object>> getUserList(@RequestHeader(Constants.AUTHORIZATION) String authToken,
            @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId, @RequestBody CfrRequestDTO cfrRequestDTO);

    @PostMapping(value = "/user/site-list")
    ResponseEntity<List<SiteListDTO>> getSiteList(@RequestHeader(Constants.AUTHORIZATION) String authToken,
            @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId, @RequestBody CfrRequestDTO cfrRequestDTO);

    @PostMapping(value = "/user/assign-role")
    void assignRole(@RequestHeader(Constants.AUTHORIZATION) String authToken,
            @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId, @RequestBody CfrRequestDTO cfrRequestDTO);

    @PostMapping(value = "/quicksight/delete-user")
    ResponseEntity<String> deleteQuickSightUser(@RequestHeader(Constants.AUTHORIZATION) String authToken,
                    @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId, @RequestBody String username);
}
