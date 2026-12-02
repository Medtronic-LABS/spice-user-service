package com.mdtlabs.coreplatform.userservice.util;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import feign.FeignException;

/**
 * <p>
 * Builds a PII-free cause for an error log line, so a failure keeps its diagnostics (e.g. a configuration error)
 * without the username, email, phone number, token or downstream response body it may carry. The throwable itself
 * must never be attached to the log line.
 * </p>
 */
public final class LogSanitizer {

    private static final String REDACTED = "[REDACTED]";

    /** Characters that can be part of a username (letters, digits, {@code . _ @ + -}). */
    private static final String IDENTIFIER_CHARS = "A-Za-z0-9._@+\\-";

    /** A sensitive value this long is never left embedded in a longer token; shorter values only match whole. */
    static final int MIN_EMBEDDED_LENGTH = 6;

    /** How many stack frames of the root cause {@link #safeCauseChain} appends; enough to find the throw site. */
    static final int MAX_FRAMES = 3;

    /**
     * Every repetition is bounded (RFC 5321 local part 64, DNS label 63) and labels exclude the dot, so matching
     * stays linear on any input (Sonar S5852).
     */
    private static final Pattern EMAIL = Pattern.compile(
            "[A-Za-z0-9._%+-]{1,64}@(?:[A-Za-z0-9-]{1,63}\\.){1,8}[A-Za-z]{2,24}");

    /** JWS (3 parts) and JWE (5 parts) compact serialisations. */
    private static final Pattern JWT = Pattern.compile("eyJ[A-Za-z0-9_-]*(?:\\.[A-Za-z0-9_-]*){1,4}");

    /** Phone-number-like runs: 7+ characters of digits and separators, optionally with a leading {@code +}. */
    private static final Pattern PHONE = Pattern.compile("\\+?\\d[\\d\\s()-]{5,}\\d");

    private LogSanitizer() {
    }

    /**
     * Returns {@code FeignException status=<code>} for a Feign error (its message carries the downstream response
     * body), otherwise the exception type plus its message with emails, phone-like numbers, JWTs and the given values
     * redacted. A given value is only redacted as a whole identifier, so a short value cannot corrupt unrelated text.
     * Falls back to the type alone when the message is empty, a value still matches after redaction, or a value of
     * {@value #MIN_EMBEDDED_LENGTH}+ characters is left embedded in a longer token.
     *
     * @param exception       the failure to describe
     * @param sensitiveValues usernames, emails, phone numbers etc. to remove; nulls and blanks are ignored
     * @return a cause that is safe to log
     */
    public static String safeCause(Exception exception, String... sensitiveValues) {
        if (exception instanceof FeignException feignException) {
            return "FeignException status=" + feignException.status();
        }
        String type = exception.getClass().getSimpleName();
        String message = exception.getMessage();
        if (null == message || message.isBlank()) {
            return type;
        }
        List<String> values = Arrays.stream(sensitiveValues).filter(Objects::nonNull).filter(value -> !value.isBlank())
                .sorted(Comparator.comparingInt(String::length).reversed()).toList();
        String redacted = JWT.matcher(message).replaceAll(REDACTED);
        for (String value : values) {
            redacted = wholeIdentifier(value).matcher(redacted).replaceAll(Matcher.quoteReplacement(REDACTED));
        }
        redacted = EMAIL.matcher(redacted).replaceAll(REDACTED);
        redacted = PHONE.matcher(redacted).replaceAll(REDACTED);
        String result = redacted;
        boolean unsafe = JWT.matcher(result).find() || EMAIL.matcher(result).find()
                || values.stream().anyMatch(value -> wholeIdentifier(value).matcher(result).find()
                        || (value.length() >= MIN_EMBEDDED_LENGTH && result.contains(value)));
        return unsafe ? type : type + ": " + result;
    }

    /** The value as a whole identifier: not directly preceded or followed by a letter, digit or {@code . _ @ + -}. */
    private static Pattern wholeIdentifier(String value) {
        return Pattern.compile("(?<![" + IDENTIFIER_CHARS + "])" + Pattern.quote(value) + "(?![" + IDENTIFIER_CHARS + "])");
    }

    /**
     * Like {@link #safeCause}, plus the exception type chain down to the root cause and the root cause's
     * top {@value #MAX_FRAMES} stack frames. A frame is only a class, method, file and line number - it never
     * carries an argument value - so it is safe to log even where the message above it had to be redacted or
     * dropped to the type alone, and it is what actually locates the failing line.
     *
     * @param exception       the failure to describe
     * @param sensitiveValues usernames, emails, phone numbers etc. to remove; nulls and blanks are ignored
     * @return a cause chain that is safe to log
     */
    public static String safeCauseChain(Exception exception, String... sensitiveValues) {
        StringBuilder result = new StringBuilder(safeCause(exception, sensitiveValues));
        Throwable rootCause = exception;
        Throwable cause = exception.getCause();
        while (null != cause && cause != rootCause) {
            result.append(" <- ").append(cause.getClass().getSimpleName());
            rootCause = cause;
            cause = cause.getCause();
        }
        StackTraceElement[] frames = rootCause.getStackTrace();
        for (int i = 0; i < Math.min(frames.length, MAX_FRAMES); i++) {
            result.append(" at ").append(frames[i]);
        }
        return result.toString();
    }
}
