package com.mdtlabs.coreplatform.userservice.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link UserBranchUpdateRequestDTO} (Phase 3).
 */
class UserBranchUpdateRequestDTOTest {

    @Test
    void noArgsConstructorAndSetters() {
        UserBranchUpdateRequestDTO dto = new UserBranchUpdateRequestDTO();
        assertNotNull(dto);
        assertNull(dto.getUserId());
        assertNull(dto.getBranchIds());
    }

    @Test
    void settersAndGetters() {
        UserBranchUpdateRequestDTO dto = new UserBranchUpdateRequestDTO();
        Long userId = 1L;
        List<Long> branchIds = List.of(10L, 20L);

        dto.setUserId(userId);
        dto.setBranchIds(branchIds);

        assertEquals(userId, dto.getUserId());
        assertEquals(branchIds, dto.getBranchIds());
    }

    @Test
    void equalsAndHashCode() {
        List<Long> ids = List.of(10L, 20L);
        UserBranchUpdateRequestDTO a = new UserBranchUpdateRequestDTO();
        a.setUserId(1L);
        a.setBranchIds(ids);

        UserBranchUpdateRequestDTO b = new UserBranchUpdateRequestDTO();
        b.setUserId(1L);
        b.setBranchIds(ids);

        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, null);
        assertNotEquals(a, "not a DTO");

        UserBranchUpdateRequestDTO otherUserId = new UserBranchUpdateRequestDTO();
        otherUserId.setUserId(2L);
        otherUserId.setBranchIds(ids);
        assertNotEquals(a, otherUserId);

        UserBranchUpdateRequestDTO otherIds = new UserBranchUpdateRequestDTO();
        otherIds.setUserId(1L);
        otherIds.setBranchIds(List.of(30L));
        assertNotEquals(a, otherIds);
    }

    @Test
    void toStringContainsFields() {
        UserBranchUpdateRequestDTO dto = new UserBranchUpdateRequestDTO();
        dto.setUserId(1L);
        dto.setBranchIds(List.of(10L));
        String s = dto.toString();
        assertNotNull(s);
        assertTrue(s.contains("userId"));
        assertTrue(s.contains("branchIds"));
    }
}
