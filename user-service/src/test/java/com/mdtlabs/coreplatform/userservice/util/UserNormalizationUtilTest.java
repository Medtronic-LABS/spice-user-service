package com.mdtlabs.coreplatform.userservice.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link UserNormalizationUtil}, including edge cases for Unicode and special characters.
 */
class UserNormalizationUtilTest {

    @Nested
    @DisplayName("normalizeToLowerCase")
    class NormalizeToLowerCase {

        @Test
        void returnsNullForNull() {
            assertNull(UserNormalizationUtil.normalizeToLowerCase(null));
        }

        @Test
        void returnsSameReferenceForBlank() {
            String blank = "   ";
            assertSame(blank, UserNormalizationUtil.normalizeToLowerCase(blank));
        }

        @Test
        void returnsSameReferenceForEmptyString() {
            String empty = "";
            assertSame(empty, UserNormalizationUtil.normalizeToLowerCase(empty));
        }

        @Test
        void lowercasesAsciiUppercase() {
            assertEquals("user@example.com", UserNormalizationUtil.normalizeToLowerCase("User@Example.COM"));
        }

        @Test
        void lowercasesUnicodeLetters() {
            // Umlauts and other Unicode uppercase
            assertEquals("grüße", UserNormalizationUtil.normalizeToLowerCase("GRÜẞE"));
            assertEquals("äöü", UserNormalizationUtil.normalizeToLowerCase("ÄÖÜ"));
        }

        @Test
        void preservesNumbersAndCommonSpecialChars() {
            String withSpecial = "user+tag_123@sub.example.co.uk";
            assertEquals("user+tag_123@sub.example.co.uk", UserNormalizationUtil.normalizeToLowerCase(withSpecial));
        }

        @Test
        void handlesMixedUnicodeAndAscii() {
            // Mixed ASCII and Unicode (locale-independent lowercase)
            assertEquals("user_ëmail@test.com", UserNormalizationUtil.normalizeToLowerCase("USER_ËMAIL@TEST.COM"));
        }

        @Test
        void leavesAlreadyLowercaseUnchanged() {
            String lower = "already_lower_123";
            assertEquals(lower, UserNormalizationUtil.normalizeToLowerCase(lower));
        }
    }
}
