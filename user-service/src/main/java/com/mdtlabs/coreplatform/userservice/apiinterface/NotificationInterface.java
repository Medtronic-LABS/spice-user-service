package com.mdtlabs.coreplatform.userservice.apiinterface;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.OutBoundEmailDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SmsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.EmailTemplate;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.SMSTemplate;
import com.mdtlabs.coreplatform.commonservice.common.Constants;

/**
 * <p>
 * This interface is used for notification service feign.
 * </p>
 *
 * @author Karthick M.
 */
@FeignClient(name = "notification-service",  url = "${app.notification-service}")
// @Component
public interface NotificationInterface {
    
    @GetMapping("/email/email-type/{type}/{appType}")
    public ResponseEntity<EmailTemplate> getEmailTemplate(@PathVariable(Constants.TYPE) String type,
            @PathVariable(Constants.APP_TYPE) String appType);

    @PostMapping("/email/create")
    public ResponseEntity<Boolean> createOutBoundEmail(@RequestBody OutBoundEmailDTO emailDto);
    
    @GetMapping("/sms/get-sms-template-values/{templateType}")
    public ResponseEntity<SMSTemplate> getSmsTemplateValues( @PathVariable String templateType);

    @PostMapping("/sms/save-outboundsms")
    public List<SmsDTO> saveOutBoundSMS(@RequestBody List<SmsDTO> outBoundSMSList);
}
