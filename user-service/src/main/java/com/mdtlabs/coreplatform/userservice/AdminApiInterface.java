package com.mdtlabs.coreplatform.userservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;
import com.mdtlabs.coreplatform.common.model.entity.Site;

/**
 * <p>
 * This interface is used for admin service feign.
 * </p>
 *
 * @author Prabu created on Feb 10, 2023
 */
@FeignClient(name = "admin-service", url = "${app.adminService}")
public interface AdminApiInterface {

    @GetMapping("/account/clear")
    public ResponseEntity<Boolean> clearApiPermissions(@RequestHeader("Authorization") String token);

    @PostMapping("/data/country/create")
    public ResponseEntity<Country> createCountry(@RequestHeader("Authorization") String token,
            @RequestHeader("TenantId") Long tenantId, @RequestBody CountryDTO countryDto);

    @PostMapping("/account/create")
    public Account createAccount(@RequestHeader("Authorization") String token, @RequestHeader("TenantId") Long tenantId,
            @RequestBody AccountWorkflowDTO account);

    @PostMapping("/operating-unit/create")
    public Operatingunit createOperatingUnit(@RequestHeader("Authorization") String token,
            @RequestHeader("TenantId") Long tenantId, @RequestBody OperatingUnitDTO operatingunitDto);

    @PostMapping("/site/create")
    public Site createSite(@RequestHeader("Authorization") String token, @RequestHeader("TenantId") Long tenantId,
            @RequestBody SiteDTO siteDto);
}
