package com.mdtlabs.coreplatform.userservice.apiinterface;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.SupersetDeleteRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SupersetUserRequestDto;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SupersetLoginRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

@FeignClient(name = "superset-url-service", url = "${app.superset-url}")
public interface SupersetUserURIInterface {

    @PostMapping("/security/login")
    public ResponseEntity<Map<String, Object>> supersetLogin(@RequestBody SupersetLoginRequestDTO supersetLoginRequestDTO);

    @PostMapping("/userrlscrud/create_or_edit")
    public ResponseEntity<Map<String, Object>> supersetCreateOrEdit(@RequestHeader("Authorization") String token, @RequestBody SupersetUserRequestDto requestDto);

    @DeleteMapping("/userrlscrud/delete")
    public ResponseEntity<Map<String, Object>> supersetDelete(@RequestHeader("Authorization") String token, @RequestBody SupersetDeleteRequestDTO requestBody);

}
