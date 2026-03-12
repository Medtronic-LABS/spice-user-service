package com.mdtlabs.coreplatform.userservice.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link UserDistrictUpdateRequestDTO} (Phase 3).
 */
class UserDistrictUpdateRequestDTOTest {

    @Test
    void noArgsConstructorAndSetters() {
        UserDistrictUpdateRequestDTO dto = new UserDistrictUpdateRequestDTO();
        assertNotNull(dto);
        assertNull(dto.getUserId());
        assertNull(dto.getDistrictIds());
    }

    @Test
    void settersAndGetters() {
        UserDistrictUpdateRequestDTO dto = new UserDistrictUpdateRequestDTO();
        Long userId = 1L;
        List<Long> districtIds = List.of(5L, 6L);

        dto.setUserId(userId);
        dto.setDistrictIds(districtIds);

        assertEquals(userId, dto.getUserId());
        assertEquals(districtIds, dto.getDistrictIds());
    }

    @Test
    void equalsAndHashCode() {
        List<Long> ids = List.of(5L, 6L);
        UserDistrictUpdateRequestDTO a = new UserDistrictUpdateRequestDTO();
        a.setUserId(1L);
        a.setDistrictIds(ids);

        UserDistrictUpdateRequestDTO b = new UserDistrictUpdateRequestDTO();
        b.setUserId(1L);
        b.setDistrictIds(ids);

        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, null);
        assertNotEquals(a, "not a DTO");

        UserDistrictUpdateRequestDTO otherUserId = new UserDistrictUpdateRequestDTO();
        otherUserId.setUserId(2L);
        otherUserId.setDistrictIds(ids);
        assertNotEquals(a, otherUserId);

        UserDistrictUpdateRequestDTO otherIds = new UserDistrictUpdateRequestDTO();
        otherIds.setUserId(1L);
        otherIds.setDistrictIds(List.of(7L));
        assertNotEquals(a, otherIds);
    }

    @Test
    void toStringContainsFields() {
        UserDistrictUpdateRequestDTO dto = new UserDistrictUpdateRequestDTO();
        dto.setUserId(1L);
        dto.setDistrictIds(List.of(5L));
        String s = dto.toString();
        assertNotNull(s);
        assertTrue(s.contains("userId"));
        assertTrue(s.contains("districtIds"));
    }
}
