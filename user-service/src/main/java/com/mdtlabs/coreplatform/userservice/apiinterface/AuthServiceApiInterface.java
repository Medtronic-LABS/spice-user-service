package com.mdtlabs.coreplatform.userservice.apiinterface;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;

import feign.FeignException;

/**
 * <p>
 * This interface is used for admin service feign.
 * </p>
 *
 * @author Karthick M.
 */
@FeignClient(name = "auth-service", url = "${app.auth-service}")
public interface AuthServiceApiInterface {
    
    @PostMapping("/authenticate")
    public ContextsDTO validateToken(@RequestHeader("Authorization") String token, @RequestHeader("client") String client) throws FeignException;

    @PostMapping("/remove-token/{username}/{userId}")
    public void deleteUserToken(@RequestHeader("Authorization") String token, @RequestHeader("client") String client, @PathVariable("username") String username, @PathVariable("userId") Long userId) throws FeignException;
}
