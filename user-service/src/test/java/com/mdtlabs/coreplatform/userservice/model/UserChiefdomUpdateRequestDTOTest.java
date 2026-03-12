package com.mdtlabs.coreplatform.userservice.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link UserChiefdomUpdateRequestDTO} (Phase 3).
 */
class UserChiefdomUpdateRequestDTOTest {

    @Test
    void noArgsConstructorAndSetters() {
        UserChiefdomUpdateRequestDTO dto = new UserChiefdomUpdateRequestDTO();
        assertNotNull(dto);
        assertNull(dto.getUserId());
        assertNull(dto.getChiefdomIds());
    }

    @Test
    void settersAndGetters() {
        UserChiefdomUpdateRequestDTO dto = new UserChiefdomUpdateRequestDTO();
        Long userId = 1L;
        List<Long> chiefdomIds = List.of(100L, 200L);

        dto.setUserId(userId);
        dto.setChiefdomIds(chiefdomIds);

        assertEquals(userId, dto.getUserId());
        assertEquals(chiefdomIds, dto.getChiefdomIds());
    }

    @Test
    void equalsAndHashCode() {
        List<Long> ids = List.of(100L, 200L);
        UserChiefdomUpdateRequestDTO a = new UserChiefdomUpdateRequestDTO();
        a.setUserId(1L);
        a.setChiefdomIds(ids);

        UserChiefdomUpdateRequestDTO b = new UserChiefdomUpdateRequestDTO();
        b.setUserId(1L);
        b.setChiefdomIds(ids);

        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, null);
        assertNotEquals(a, "not a DTO");

        UserChiefdomUpdateRequestDTO otherUserId = new UserChiefdomUpdateRequestDTO();
        otherUserId.setUserId(2L);
        otherUserId.setChiefdomIds(ids);
        assertNotEquals(a, otherUserId);

        UserChiefdomUpdateRequestDTO otherIds = new UserChiefdomUpdateRequestDTO();
        otherIds.setUserId(1L);
        otherIds.setChiefdomIds(List.of(300L));
        assertNotEquals(a, otherIds);
    }

    @Test
    void toStringContainsFields() {
        UserChiefdomUpdateRequestDTO dto = new UserChiefdomUpdateRequestDTO();
        dto.setUserId(1L);
        dto.setChiefdomIds(List.of(100L));
        String s = dto.toString();
        assertNotNull(s);
        assertTrue(s.contains("userId"));
        assertTrue(s.contains("chiefdomIds"));
    }
}
