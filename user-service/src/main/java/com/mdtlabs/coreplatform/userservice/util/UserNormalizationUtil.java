package com.mdtlabs.coreplatform.userservice.util;

/**
 * Centralized case normalization for user identifiers (username, email) so that
 * lookup and storage are consistent and case-insensitive.
 */
public final class UserNormalizationUtil {

    private UserNormalizationUtil() {
    }

    /**
     * Normalizes a string to lowercase for storage/lookup when it is non-null and non-blank.
     * Returns the same reference if null or blank (no new string allocated).
     *
     * @param value username or email (or any identifier to normalize)
     * @return lowercase value, or the original value if null/blank
     */
    public static String normalizeToLowerCase(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        return value.toLowerCase();
    }
}
