package com.mdtlabs.coreplatform.spiceservice;

import com.mdtlabs.coreplatform.common.model.dto.SmsDTO;
import com.mdtlabs.coreplatform.common.model.entity.SMSTemplate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * This interface is used to access notification service APIs.
 *
 * @author Niraimathi S
 *
 */
@FeignClient(name = "notification-service")
public interface NotificationApiInterface {

    @PostMapping("/sms/save-outboundsms")
    public String saveOutBoundSms(@RequestHeader("Authorization") String token,
            @RequestHeader("TenantId") Long tenantId, @RequestBody List<SmsDTO> smsData);

    @GetMapping("/sms/get-sms-template-values/{templateType}")
    public ResponseEntity<SMSTemplate> getSmsTemplateValues(@RequestHeader("Authorization") String token,
            @RequestHeader("TenantId") Long tenantId, @PathVariable String templateType);

}
