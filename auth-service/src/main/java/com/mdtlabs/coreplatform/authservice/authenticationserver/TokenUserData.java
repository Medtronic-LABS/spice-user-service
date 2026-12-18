package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;

/**
 * <p>
 * UHIS-3956: builds the {@code USER_DATA} claim of the login token from the logged-in user.
 * </p>
 * <p>
 * On web the token is sent back as the {@code AuthCookie}, and browsers drop a cookie whose name plus
 * value is over 4096 bytes. After UHIS-3588 added four role flags, multi-role users (e.g. superuser)
 * went over that limit and could no longer stay logged in. So the token copy of the user leaves out
 * what no token reader needs:
 * </p>
 * <ul>
 *   <li>fields that are {@code null};</li>
 *   <li>{@code country.displayValues}: UI labels (about 400 bytes); no backend reads them from the
 *       user context, and the web app gets them from the login response body, which is unchanged;</li>
 *   <li>each role's {@code authority}: {@code Role#getAuthority()} always returns the role name.</li>
 * </ul>
 * <p>
 * Role flags and {@code geoScopeLevel} are kept, so tokens issued from now on never trigger
 * {@link RoleFlagBackfill}.
 * </p>
 */
final class TokenUserData {

    static final String COUNTRY = "country";
    static final String DISPLAY_VALUES = "displayValues";
    static final String ROLES = "roles";
    static final String AUTHORITY = "authority";

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .changeDefaultPropertyInclusion(value -> value.withValueInclusion(JsonInclude.Include.NON_NULL))
            .build();

    private TokenUserData() {
    }

    /**
     * Builds the {@code USER_DATA} claim for {@code user}.
     *
     * @param user the logged-in user
     * @return the user as a map, without the fields listed in the class comment
     */
    static Map<String, Object> of(UserContextDTO user) {
        Map<String, Object> userData = MAPPER.convertValue(user, new TypeReference<Map<String, Object>>() {
        });
        if (userData.get(COUNTRY) instanceof Map<?, ?> country) {
            country.remove(DISPLAY_VALUES);
        }
        if (userData.get(ROLES) instanceof List<?> roles) {
            roles.forEach(role -> {
                if (role instanceof Map<?, ?> roleData) {
                    roleData.remove(AUTHORITY);
                }
            });
        }
        return userData;
    }
}
