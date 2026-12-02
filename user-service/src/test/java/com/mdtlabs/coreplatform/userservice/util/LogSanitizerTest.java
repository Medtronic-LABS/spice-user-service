package com.mdtlabs.coreplatform.userservice.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;

import feign.FeignException;
import feign.Request;
import feign.Response;

class LogSanitizerTest {

    @Test
    void safeMessageIsKept() {
        assertEquals("IllegalStateException: SMTP host not configured",
                LogSanitizer.safeCause(new IllegalStateException("SMTP host not configured"), "kormi.user"));
    }

    @Test
    void shortSensitiveValueDoesNotCorruptUnrelatedText() {
        assertEquals("RuntimeException: Connection refused: pool exhausted",
                LogSanitizer.safeCause(new RuntimeException("Connection refused: pool exhausted"), "use"));
    }

    @Test
    void usernameInsideInfrastructureNameIsLeftIntact() {
        assertEquals("RuntimeException: admin-service unavailable",
                LogSanitizer.safeCause(new RuntimeException("admin-service unavailable"), "admin"));
    }

    @Test
    void usernameEmailPhoneAndJwtAreRedacted() {
        String jwt = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.c2lnbmF0dXJl";
        String result = LogSanitizer.safeCause(new RuntimeException("send to ncd_user / mail ncd.user@example.invalid / sms +880 1711-000000 token "
                + jwt), "ncd_user", "ncd.user@example.invalid", "+880 1711-000000");

        assertEquals("RuntimeException: send to [REDACTED] / mail [REDACTED] / sms [REDACTED] token [REDACTED]", result);
    }

    @Test
    void unsuppliedEmailAndPhoneAreStillRedacted() {
        assertEquals("RuntimeException: rejected [REDACTED] [REDACTED]",
                LogSanitizer.safeCause(new RuntimeException("rejected someone@example.invalid 01711000000")));
    }

    @Test
    void feignErrorNeverIncludesTheResponseBody() {
        Request request = Request.create(Request.HttpMethod.POST, "http://notification-service/email", Map.of(), null,
                StandardCharsets.UTF_8, null);
        Response response = Response.builder().status(502).reason("Bad Gateway").request(request).headers(Map.of())
                .body("{\"to\":\"ncd.user@example.invalid\",\"body\":\"SECRET-BODY\"}", StandardCharsets.UTF_8).build();
        FeignException exception = FeignException.errorStatus("NotificationApiInterface#sendEmail", response);
        assertTrue(exception.getMessage().contains("SECRET-BODY"), "precondition: the Feign message carries the body");

        String result = LogSanitizer.safeCause(exception, "ncd.user@example.invalid");

        assertEquals("FeignException status=502", result);
        assertFalse(result.contains("SECRET-BODY"));
    }

    @Test
    void longValueEmbeddedInLargerTokenFallsBackToTypeOnly() {
        assertEquals("RuntimeException",
                LogSanitizer.safeCause(new RuntimeException("connection to john.doe-replica failed"), "john.doe"));
    }

    @Test
    void nullOrBlankMessageGivesTypeOnly() {
        assertEquals("NullPointerException", LogSanitizer.safeCause(new NullPointerException(), "kormi.user"));
        assertEquals("RuntimeException", LogSanitizer.safeCause(new RuntimeException("  "), "kormi.user"));
    }

    @Test
    void emailRedactionStaysFastOnAdversarialInput() {
        // Long dotted domain with no valid ending: the previous pattern backtracked polynomially here (Sonar S5852)
        String hostile = "a@" + "a.".repeat(20_000) + "1";
        String result = org.junit.jupiter.api.Assertions.assertTimeoutPreemptively(java.time.Duration.ofSeconds(1),
                () -> LogSanitizer.safeCause(new RuntimeException(hostile)));
        assertTrue(result.startsWith("RuntimeException"));
        assertEquals("RuntimeException: mail to [REDACTED] failed",
                LogSanitizer.safeCause(new RuntimeException("mail to ncd.user@example.invalid failed")));
    }

    @Test
    void nullSensitiveValuesAreIgnored() {
        assertEquals("RuntimeException: timeout",
                LogSanitizer.safeCause(new RuntimeException("timeout"), null, "", null));
    }

    @Test
    void safeCauseChainAppendsRootCauseTypeAndItsOwnFrames() {
        RuntimeException rootCause = new IllegalStateException("SMTP host not configured");
        RuntimeException wrapper = new RuntimeException("send failed", rootCause);

        String result = LogSanitizer.safeCauseChain(wrapper, "kormi.user");

        assertTrue(result.startsWith("RuntimeException: send failed <- IllegalStateException"), result);
        assertTrue(result.contains(" at " + rootCause.getStackTrace()[0]), result);
    }

    @Test
    void safeCauseChainCapsFramesAtMax() {
        RuntimeException exception = new RuntimeException("boom");

        String result = LogSanitizer.safeCauseChain(exception);

        long frameCount = result.split(" at ").length - 1;
        assertEquals(LogSanitizer.MAX_FRAMES, frameCount);
    }

    @Test
    void safeCauseChainWithNoCauseStillAppendsItsOwnFrames() {
        RuntimeException exception = new RuntimeException("boom");

        String result = LogSanitizer.safeCauseChain(exception);

        assertFalse(result.contains("<-"), result);
        assertTrue(result.contains(" at " + exception.getStackTrace()[0]), result);
    }

    @Test
    void safeCauseChainNeverExposesSensitiveValuesEvenViaFrames() {
        FeignException feignException = FeignException.errorStatus("NotificationApiInterface#sendEmail",
                Response.builder().status(502).reason("Bad Gateway")
                        .request(Request.create(Request.HttpMethod.POST, "http://notification-service/email",
                                Map.of(), null, StandardCharsets.UTF_8, null))
                        .headers(Map.of())
                        .body("{\"to\":\"ncd.user@example.invalid\"}", StandardCharsets.UTF_8).build());
        RuntimeException wrapper = new RuntimeException("notification failed", feignException);

        String result = LogSanitizer.safeCauseChain(wrapper, "ncd.user@example.invalid");

        assertFalse(result.contains("ncd.user@example.invalid"));
    }
}
