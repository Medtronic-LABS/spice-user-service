package com.mdtlabs.coreplatform.userservice.apiinterface;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;

@FeignClient(name = "auth-service", url = "${auth-service}")
public interface AuthServiceApiInterface {
    
    @PostMapping("/authenticate")
    public ContextsDTO validateToken(@RequestBody String token) throws Exception;
}
