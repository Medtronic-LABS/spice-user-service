package com.mdtlabs.coreplatform.userservice.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.GZIPOutputStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.exception.UnauthorizedException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.storage.MultipartFileUploader;
import com.mdtlabs.coreplatform.commonservice.common.storage.ObjectStorage;
import com.mdtlabs.coreplatform.userservice.model.SupportDataRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.SupportRequest;
import com.mdtlabs.coreplatform.userservice.model.SupportTicketDTO;
import com.mdtlabs.coreplatform.userservice.repository.SupportRequestRepository;

/**
 * UHIS-3757: support requests, with and without app data. Uses the real shared uploader over a mocked bucket, so the
 * stored bytes and object keys are the ones production writes.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SupportRequestServiceTest {

    private static final long USER_ID = 42L;
    private static final long FACILITY_ID = 7L;
    private static final long TENANT_ID = 700L;
    private static final UUID REQUEST_ID = UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950e");
    private static final String KEY = "support-data/ram_kumar_" + REQUEST_ID + ".zip";

    @Mock
    private SupportRequestRepository repository;

    @Mock
    private ObjectStorage storage;

    private Path tempDir;

    private SupportRequestService service;

    @BeforeEach
    void setUp() throws IOException {
        tempDir = Files.createTempDirectory("support-data-test-");
        service = new SupportRequestService(repository,
                new MultipartFileUploader(storage, tempDir.toString(), "support-data-"));
        ReflectionTestUtils.setField(service, "folder", "support-data/");
        ReflectionTestUtils.setField(service, "maxFileSize", DataSize.ofMegabytes(150));
        when(storage.provider()).thenReturn("gcs");
        when(storage.bucketName()).thenReturn("bucket");
        when(repository.findUserHealthFacilityTenant(USER_ID, FACILITY_ID)).thenReturn(List.of(TENANT_ID));
        when(repository.saveAndFlush(any(SupportRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));
        signIn(USER_ID, "ram kumar");
    }

    @AfterEach
    void tearDown() throws IOException {
        UserContextHolder.clear();
        try (var files = Files.list(tempDir)) {
            Assertions.assertEquals(0, files.count(), "temp files must always be deleted");
        }
        Files.deleteIfExists(tempDir);
    }

    @Test
    void storesFileUnderSupportFolderAndSavesOneRow() {
        SupportTicketDTO ticket = service.uploadAppData(request(), zip("db"), "  ABC-Device-1 ");

        verify(storage).put(any(File.class), eq(KEY));
        ArgumentCaptor<SupportRequest> row = ArgumentCaptor.forClass(SupportRequest.class);
        verify(repository).saveAndFlush(row.capture());
        SupportRequest saved = row.getValue();
        Assertions.assertEquals(ticket.getTicketRef(), saved.getTicketRef());
        Assertions.assertTrue(saved.getTicketRef().matches("SR-[23456789ABCDEFGHJKMNPQRSTVWXYZ]{6}"));
        Assertions.assertEquals(REQUEST_ID, saved.getRequestId());
        Assertions.assertEquals(USER_ID, saved.getUserId());
        Assertions.assertEquals(FACILITY_ID, saved.getHealthFacilityId());
        Assertions.assertEquals(TENANT_ID, saved.getTenantId());
        Assertions.assertEquals("abc-device-1", saved.getDeviceId());
        Assertions.assertEquals("App crashes on sync", saved.getSummary());
        Assertions.assertEquals(KEY, saved.getObjectKey());
        Assertions.assertEquals(2L, saved.getSizeBytes());
    }

    @Test
    void withoutFileSavesRowAndUploadsNothing() {
        SupportTicketDTO ticket = service.uploadAppData(request(), null, "device");

        verify(storage, never()).put(any(), anyString());
        ArgumentCaptor<SupportRequest> row = ArgumentCaptor.forClass(SupportRequest.class);
        verify(repository).saveAndFlush(row.capture());
        SupportRequest saved = row.getValue();
        Assertions.assertEquals(ticket.getTicketRef(), saved.getTicketRef());
        Assertions.assertEquals("App crashes on sync", saved.getSummary());
        Assertions.assertEquals(TENANT_ID, saved.getTenantId());
        Assertions.assertNull(saved.getObjectKey());
        Assertions.assertNull(saved.getSizeBytes());
    }

    @Test
    void withoutFileFacilityMustStillBeTheirs() {
        when(repository.findUserHealthFacilityTenant(USER_ID, FACILITY_ID)).thenReturn(List.of());

        assertCode(1021, request(), null, "device");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void storesGzipUploadByteForByte() throws IOException {
        byte[] gzip = gzip("{\"rows\":1}");
        AtomicReference<byte[]> stored = new AtomicReference<>();
        doAnswer(invocation -> {
            stored.set(Files.readAllBytes(invocation.<File>getArgument(0).toPath()));
            return null;
        }).when(storage).put(any(File.class), anyString());

        service.uploadAppData(request(), new MockMultipartFile("file", "db.json.gz", "application/gzip", gzip),
                "device");

        verify(storage).put(any(File.class), eq(KEY));
        Assertions.assertArrayEquals(gzip, stored.get());
    }

    @Test
    void retryWithSameRequestIdReturnsFirstTicketWithoutUploading() {
        when(repository.findByRequestId(REQUEST_ID)).thenReturn(saved("SR-AAAAAA", USER_ID));

        SupportTicketDTO ticket = service.uploadAppData(request(), zip("db"), "device");

        Assertions.assertEquals("SR-AAAAAA", ticket.getTicketRef());
        verify(storage, never()).put(any(), anyString());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void requestIdOfAnotherUserIsRejected() {
        when(repository.findByRequestId(REQUEST_ID)).thenReturn(saved("SR-AAAAAA", 99L));

        SupportDataRequestDTO request = request();
        MockMultipartFile file = zip("db");
        SpiceValidation exception = Assertions.assertThrows(SpiceValidation.class,
                () -> service.uploadAppData(request, file, "device"));

        Assertions.assertEquals(3026, exception.getCode());
        verify(storage, never()).put(any(), anyString());
    }

    @Test
    void racingRetryKeepsOneRowAndReturnsTheWinner() {
        when(repository.findByRequestId(REQUEST_ID)).thenReturn(null, saved("SR-WINNER", USER_ID));
        when(repository.saveAndFlush(any(SupportRequest.class)))
                .thenThrow(new DataIntegrityViolationException("uq_support_request_request_id"));

        SupportTicketDTO ticket = service.uploadAppData(request(), zip("db"), "device");

        Assertions.assertEquals("SR-WINNER", ticket.getTicketRef());
        verify(repository, times(1)).saveAndFlush(any());
    }

    @Test
    void ticketRefClashTriesAnotherRef() {
        when(repository.saveAndFlush(any(SupportRequest.class)))
                .thenThrow(new DataIntegrityViolationException("uq_support_request_ticket_ref"))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SupportTicketDTO ticket = service.uploadAppData(request(), zip("db"), "device");

        Assertions.assertNotNull(ticket.getTicketRef());
        verify(repository, times(2)).saveAndFlush(any());
    }

    @Test
    void userComesFromTokenAndFacilityMustBeTheirs() {
        signIn(99L, "someone-else");
        when(repository.findUserHealthFacilityTenant(99L, FACILITY_ID)).thenReturn(List.of());

        SupportDataRequestDTO request = request();
        MockMultipartFile file = zip("db");
        SpiceValidation exception = Assertions.assertThrows(SpiceValidation.class,
                () -> service.uploadAppData(request, file, "device"));

        Assertions.assertEquals(1021, exception.getCode());
        verify(repository).findUserHealthFacilityTenant(99L, FACILITY_ID);
        verify(storage, never()).put(any(), anyString());
    }

    @Test
    void storageFailureLeavesNoRow() {
        doThrow(new RuntimeException("access denied")).when(storage).put(any(File.class), anyString());

        SupportDataRequestDTO request = request();
        MockMultipartFile file = zip("db");
        SpiceValidation exception = Assertions.assertThrows(SpiceValidation.class,
                () -> service.uploadAppData(request, file, "device"));

        Assertions.assertEquals(1514, exception.getCode());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void oversizedFileIsRejectedBeforeUpload() {
        ReflectionTestUtils.setField(service, "maxFileSize", DataSize.ofBytes(3));

        SupportDataRequestDTO request = request();
        MockMultipartFile file = zip("1234");
        Assertions.assertThrows(MaxUploadSizeExceededException.class,
                () -> service.uploadAppData(request, file, "device"));
        verify(storage, never()).put(any(), anyString());
    }

    @Test
    void badFieldsAreRejected() {
        SupportDataRequestDTO noFacility = request();
        noFacility.setHealthFacilityId(null);
        assertCode(3022, noFacility, zip("db"), "device");

        SupportDataRequestDTO noRequestId = request();
        noRequestId.setRequestId(null);
        assertCode(3022, noRequestId, zip("db"), "device");

        SupportDataRequestDTO blankSummary = request();
        blankSummary.setSummary("  ");
        assertCode(3023, blankSummary, zip("db"), "device");

        SupportDataRequestDTO longSummary = request();
        longSummary.setSummary("x".repeat(1001));
        assertCode(3023, longSummary, zip("db"), "device");

        assertCode(3024, request(), zip(""), "device");
        assertCode(3025, request(), zip("db"), " ");
        assertCode(3025, request(), zip("db"), null);
        verify(storage, never()).put(any(), anyString());
    }

    @Test
    void summaryOfExactlyMaxLengthIsAccepted() {
        SupportDataRequestDTO request = request();
        request.setSummary("x".repeat(1000));

        Assertions.assertNotNull(service.uploadAppData(request, zip("db"), "device").getTicketRef());
    }

    @Test
    void missingUserContextIsUnauthorized() {
        UserContextHolder.clear();

        SupportDataRequestDTO request = request();
        MockMultipartFile file = zip("db");
        Assertions.assertThrows(UnauthorizedException.class,
                () -> service.uploadAppData(request, file, "device"));
        verify(repository, never()).findUserHealthFacilityTenant(anyLong(), anyLong());
    }

    @Test
    void requireUserHealthFacilityTenantRejectsMissingFacilityId() {
        SpiceValidation exception = Assertions.assertThrows(SpiceValidation.class,
                () -> service.requireUserHealthFacilityTenant(USER_ID, null));

        Assertions.assertEquals(1021, exception.getCode());
    }

    private void assertCode(int code, SupportDataRequestDTO request, MockMultipartFile file, String deviceId) {
        SpiceValidation exception = Assertions.assertThrows(SpiceValidation.class,
                () -> service.uploadAppData(request, file, deviceId));
        Assertions.assertEquals(code, exception.getCode());
    }

    private static void signIn(Long id, String username) {
        UserContextDTO user = new UserContextDTO();
        user.setId(id);
        user.setUsername(username);
        UserContextHolder.setUserDto(user);
    }

    private static SupportDataRequestDTO request() {
        SupportDataRequestDTO request = new SupportDataRequestDTO();
        request.setHealthFacilityId(FACILITY_ID);
        request.setSummary("  App crashes on sync ");
        request.setRequestId(REQUEST_ID);
        return request;
    }

    private static SupportRequest saved(String ticketRef, Long userId) {
        SupportRequest row = new SupportRequest();
        row.setTicketRef(ticketRef);
        row.setUserId(userId);
        row.setRequestId(REQUEST_ID);
        return row;
    }

    private static MockMultipartFile zip(String content) {
        return new MockMultipartFile("file", "client-chosen-name.zip", "application/zip",
                content.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] gzip(String content) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOut = new GZIPOutputStream(out)) {
            gzipOut.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return out.toByteArray();
    }
}
