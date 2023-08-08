package com.mdtlabs.coreplatform.userservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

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
@FeignClient(name = "notification-service", url = "${app.notificationService}")
public interface NotificationApiInterface {

    @GetMapping("/email/email-type/{type}/{appType}")
    public ResponseEntity<EmailTemplate> getEmailTemplate(@PathVariable(Constants.TYPE) String type,
            @PathVariable(Constants.APP_TYPE) String appType);

    @PostMapping("/email/create")
    public ResponseEntity<Boolean> createOutBoundEmail(@RequestBody OutBoundEmailDTO emailDto);
    
}
