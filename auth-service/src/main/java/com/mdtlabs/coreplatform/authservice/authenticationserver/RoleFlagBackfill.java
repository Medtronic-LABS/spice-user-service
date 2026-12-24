package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.authservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;

/**
 * <p>
 * UHIS-3588: fills the role behaviour flags ({@code chiefdomScoped}, {@code nonCommunity},
 * {@code telecounselor}, {@code hierarchyVisibilityScoped}, {@code teleSupport}) into the {@code USER_DATA} of a login
 * token that was issued before those flags existed.
 * </p>
 * <p>
 * The flags travel inside the token, and a session is extended on every request, so a token issued
 * before the UHIS-3588 deploy would otherwise read every flag as {@code false} for as long as the
 * user stays logged in. Only a role whose token entry has no flag key at all is filled in, from the
 * {@code role} table; a token issued after the deploy already carries the flags and is left as is.
 * </p>
 */
@Component
public class RoleFlagBackfill {

    static final String ROLES = "roles";
    static final String ID = "id";
    static final List<String> FLAG_FIELDS = List.of("chiefdomScoped", "nonCommunity", "telecounselor",
            "hierarchyVisibilityScoped", "teleSupport");
    static final long CACHE_TTL_MILLIS = 10 * 60 * 1000L;

    private final RoleRepository roleRepository;

    /** The cached active roles and when they were loaded, swapped as one immutable snapshot. */
    record RoleCache(Map<Long, Role> rolesById, long loadedAt) {
    }

    private final AtomicReference<RoleCache> roleCache = new AtomicReference<>();

    public RoleFlagBackfill(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    /**
     * Fills the missing role flags in {@code userData} (the token's {@code USER_DATA} as a JSON
     * tree) in place.
     *
     * @param userData the token's {@code USER_DATA} claim as a JSON tree
     */
    public void fillMissingFlags(JsonNode userData) {
        if (Objects.isNull(userData) || !userData.path(ROLES).isArray()) {
            return;
        }
        Map<Long, Role> roles = null;
        for (JsonNode roleNode : userData.path(ROLES)) {
            if (!(roleNode instanceof ObjectNode role) || !isMissingAnyFlag(role)) {
                continue;
            }
            if (Objects.isNull(roles)) {
                roles = activeRolesById();
            }
            Role source = role.path(ID).canConvertToLong() ? roles.get(role.path(ID).asLong()) : null;
            fillFlags(role, source);
        }
    }

    private static boolean isMissingAnyFlag(ObjectNode role) {
        return FLAG_FIELDS.stream().anyMatch(flag -> !role.has(flag));
    }

    private static void fillFlags(ObjectNode role, Role source) {
        if (Objects.isNull(source)) {
            Logger.logWarn("[UHIS-3588] No active role for id " + role.path(ID)
                    + " in a pre-flag token; its role flags stay false");
        }
        putIfMissing(role, FLAG_FIELDS.get(0), null != source && source.isChiefdomScoped());
        putIfMissing(role, FLAG_FIELDS.get(1), null != source && source.isNonCommunity());
        putIfMissing(role, FLAG_FIELDS.get(2), null != source && source.isTelecounselor());
        putIfMissing(role, FLAG_FIELDS.get(3), null != source && source.isHierarchyVisibilityScoped());
        putIfMissing(role, FLAG_FIELDS.get(4), null != source && source.isTeleSupport());
    }

    private static void putIfMissing(ObjectNode role, String flag, boolean value) {
        if (!role.has(flag)) {
            role.put(flag, value);
        }
    }

    /**
     * The active roles, reloaded from the database at most every {@link #CACHE_TTL_MILLIS} so a
     * pre-flag token doesn't cost a query on every request.
     */
    private Map<Long, Role> activeRolesById() {
        long now = System.currentTimeMillis();
        RoleCache cached = roleCache.get();
        if (Objects.isNull(cached) || now - cached.loadedAt() > CACHE_TTL_MILLIS) {
            Map<Long, Role> roles = roleRepository.getActiveRoles().stream()
                    .collect(Collectors.toUnmodifiableMap(Role::getId, Function.identity(), (first, second) -> first));
            cached = new RoleCache(roles, now);
            roleCache.set(cached);
        }
        return cached.rolesById();
    }
}
