package com.mdtlabs.coreplatform.userservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.OutBoundEmailDTO;
import com.mdtlabs.coreplatform.common.model.entity.EmailTemplate;

/**
 * <p>
 * This interface is used for notification service feign.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 14, 2023
 */
@FeignClient(name = "notification-service")
public interface NotificationApiInterface {

    @GetMapping("/email/email-type/{type}")
    public ResponseEntity<EmailTemplate> getEmailTemplate(@RequestHeader("Authorization") String token,
        @RequestHeader("TenantId") Long tenantId, @PathVariable(Constants.TYPE) String type);

    @PostMapping("/email/create")
    public ResponseEntity<Boolean> createOutBoundEmail(@RequestHeader("Authorization") String token,
            @RequestHeader("TenantId") long tenantId, @RequestBody OutBoundEmailDTO emailDto);
    
}
