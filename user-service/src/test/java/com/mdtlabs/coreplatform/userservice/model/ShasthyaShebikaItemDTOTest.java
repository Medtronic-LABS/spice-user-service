package com.mdtlabs.coreplatform.userservice.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * JUnit tests for {@link ShasthyaShebikaItemDTO}.
 */
class ShasthyaShebikaItemDTOTest {

    @Nested
    @DisplayName("getters and setters")
    class GettersAndSetters {

        @Test
        @DisplayName("all fields can be set and retrieved")
        void allFieldsCanBeSetAndRetrieved() {
            ShasthyaShebikaItemDTO dto = new ShasthyaShebikaItemDTO();
            dto.setId(1L);
            dto.setName("Shebika One");
            dto.setSsId("SS001");
            dto.setPhoneNumber("+1234567890");
            dto.setSubVillageIds(List.of(10L, 20L));

            assertEquals(1L, dto.getId());
            assertEquals("Shebika One", dto.getName());
            assertEquals("SS001", dto.getSsId());
            assertEquals("+1234567890", dto.getPhoneNumber());
            assertEquals(List.of(10L, 20L), dto.getSubVillageIds());
        }

        @Test
        @DisplayName("optional fields can be null")
        void optionalFieldsCanBeNull() {
            ShasthyaShebikaItemDTO dto = new ShasthyaShebikaItemDTO();
            dto.setId(null);
            dto.setName("Name");
            dto.setSsId("SS1");
            dto.setPhoneNumber(null);
            dto.setSubVillageIds(null);

            assertNull(dto.getId());
            assertEquals("Name", dto.getName());
            assertEquals("SS1", dto.getSsId());
            assertNull(dto.getPhoneNumber());
            assertNull(dto.getSubVillageIds());
        }
    }

    @Nested
    @DisplayName("equals and hashCode")
    class EqualsAndHashCode {

        @Test
        @DisplayName("equals and hashCode from Lombok Data work correctly for equal instances")
        void equalsAndHashCodeWorkCorrectlyForEqualInstances() {
            ShasthyaShebikaItemDTO dto1 = new ShasthyaShebikaItemDTO();
            dto1.setId(1L);
            dto1.setName("A");
            dto1.setSsId("SS1");

            ShasthyaShebikaItemDTO dto2 = new ShasthyaShebikaItemDTO();
            dto2.setId(1L);
            dto2.setName("A");
            dto2.setSsId("SS1");

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());
        }

        @Test
        @DisplayName("equals returns false for different field values")
        void equalsReturnsFalseForDifferentValues() {
            ShasthyaShebikaItemDTO dto1 = new ShasthyaShebikaItemDTO();
            dto1.setId(1L);
            dto1.setName("A");
            dto1.setSsId("SS1");

            ShasthyaShebikaItemDTO dto2 = new ShasthyaShebikaItemDTO();
            dto2.setId(2L);
            dto2.setName("B");
            dto2.setSsId("SS2");

            assertNotEquals(dto1, dto2);
            assertNotEquals(dto1.hashCode(), dto2.hashCode());
        }
    }
}
