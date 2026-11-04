package com.mdtlabs.coreplatform.userservice.apiinterface;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.userservice.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * This interface is for feign that communicates with a offline service.
 * </p>
 *
 * @author Denisha J created on Jan 24, 2025
 */
@FeignClient(name = "offline-service", url = "${app.offline-service}", configuration = FeignConfig.class)
public interface OfflineServiceApiInterface {

    /**
     * <p>
     * fetch user offline sync log details
     * </p>
     *
     * @param authorization The authorization token of the user.
     * @param cookie        The authorization cookie of the user.
     * @param client        The client from which the request is made.
     * @param request       The SearchRequestDTO containing the details of the user id.
     */
    @PostMapping("/offline-sync/user-log")
    Map<String, Date> fetchUserOfflineSyncDetails(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                                  @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
                                                  @RequestHeader(Constants.CLIENT) String client,
                                                  @RequestBody SearchRequestDTO request);

    /**
     * <p>
     * Drops the pre-generated first-sync slices of the given users, so their next full fetch is
     * assembled live (UHIS-3301 remote resync).
     * </p>
     *
     * @param authorization The authorization token of the user.
     * @param cookie        The authorization cookie of the user.
     * @param client        The client from which the request is made.
     * @param usernames     The users whose slices to drop.
     * @return number of slice rows invalidated
     */
    @PostMapping("/offline-sync/pre-sync/invalidate")
    Integer invalidatePreSyncFiles(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                   @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
                                   @RequestHeader(Constants.CLIENT) String client,
                                   @RequestBody List<String> usernames);
}
