package com.mdtlabs.coreplatform.userservice.service;

import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.exception.UnauthorizedException;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.storage.MultipartFileUploader;
import com.mdtlabs.coreplatform.commonservice.common.storage.StorageFileNames;
import com.mdtlabs.coreplatform.commonservice.common.storage.StoredObject;
import com.mdtlabs.coreplatform.commonservice.common.storage.UploadOptions;
import com.mdtlabs.coreplatform.userservice.model.SupportDataRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.SupportRequest;
import com.mdtlabs.coreplatform.userservice.model.SupportTicketDTO;
import com.mdtlabs.coreplatform.userservice.repository.SupportRequestRepository;

/**
 * <p>
 * Records a health worker's request to the support team (UHIS-3757), with their app data when they
 * chose to include it: the zipped, device-encrypted DB export is written as uploaded to {@code <SUPPORT_DATA_BUCKET_FOLDER>/<username>_<requestId>.zip}
 * in the existing bucket, and one {@code support_request} row records it. No email is sent.
 * </p>
 * <p>
 * The user always comes from the auth token. A retry with the same {@code requestId} returns the
 * first ticket without uploading again; two retries racing each other both upload to the same
 * object name and the unique {@code request_id} keeps one row.
 * </p>
 */
@Service
public class SupportRequestService {

    static final int ERROR_INVALID_HEALTH_FACILITY = 1021;
    public static final int ERROR_REQUEST_FIELDS = 3022;
    static final int ERROR_SUMMARY = 3023;
    static final int ERROR_FILE_EMPTY = 3024;
    static final int ERROR_DEVICE_ID = 3025;
    static final int ERROR_REQUEST_ID_TAKEN = 3026;
    static final int ERROR_UNAUTHORIZED = 401;

    static final int SUMMARY_MAX_LENGTH = 1000;
    static final int DEVICE_ID_MAX_LENGTH = 255;
    static final String TICKET_PREFIX = "SR-";
    static final int TICKET_CODE_LENGTH = 6;
    /** No 0/O, 1/I/L or U, so a ticket read out over the phone is not misheard. */
    static final String TICKET_ALPHABET = "23456789ABCDEFGHJKMNPQRSTVWXYZ";
    static final int MAX_SAVE_ATTEMPTS = 5;
    static final String LOG_EVENT = "support_data_upload";

    private final SupportRequestRepository supportRequestRepository;

    private final MultipartFileUploader supportDataUploader;

    private final SecureRandom random = new SecureRandom();

    @Value("${application.bucket.support-data-folder:support-data/}")
    private String folder;

    @Value("${spring.servlet.multipart.max-file-size:150MB}")
    private DataSize maxFileSize;

    public SupportRequestService(SupportRequestRepository supportRequestRepository,
                                 @Lazy MultipartFileUploader supportDataUploader) {
        this.supportRequestRepository = supportRequestRepository;
        this.supportDataUploader = supportDataUploader;
    }

    /**
     * Stores the app data, if any, and records the request, or returns the ticket of an earlier
     * request with the same {@code requestId}.
     *
     * @param request     facility, summary and request id from the {@code request} part
     * @param file        the zipped app data, stored as uploaded; null when the health worker left it out.
     *                    A file that is present but empty is a failed export and is rejected
     * @param rawDeviceId the {@code X-Device-Id} header, or the legacy {@code deviceId} header
     * @return the ticket reference the health worker can quote
     */
    public SupportTicketDTO uploadAppData(SupportDataRequestDTO request, MultipartFile file, String rawDeviceId) {
        UserContextDTO user = currentUser();
        String deviceId = normalizeDeviceId(rawDeviceId);
        validateRequest(request);

        SupportRequest earlier = supportRequestRepository.findByRequestId(request.getRequestId());
        if (Objects.nonNull(earlier)) {
            return replay(earlier, user.getId());
        }
        Long tenantId = requireUserHealthFacilityTenant(user.getId(), request.getHealthFacilityId());
        StoredObject stored = Objects.isNull(file) ? null : store(request, file, user);

        SupportRequest saved = save(request, user.getId(), tenantId, deviceId, stored);
        Logger.logInfo(Constants.UPLOAD_LOG_EVENT_PREFIX + LOG_EVENT + " status=recorded ticket=" + saved.getTicketRef()
                + " userId=" + saved.getUserId() + " deviceId=" + saved.getDeviceId()
                + " healthFacilityId=" + saved.getHealthFacilityId() + " appData=" + Objects.nonNull(saved.getObjectKey())
                + " sizeBytes=" + saved.getSizeBytes());
        return new SupportTicketDTO(saved.getTicketRef());
    }

    /**
     * The tenant of the facility when it belongs to the user (through {@code user_organization} or
     * the user's own tenant).
     *
     * @param userId           the signed-in user id
     * @param healthFacilityId the facility named in the request
     * @return the facility's tenant id
     * @throws SpiceValidation 1021 when the facility is missing, inactive or not the user's
     */
    Long requireUserHealthFacilityTenant(Long userId, Long healthFacilityId) {
        List<Long> tenants = Objects.isNull(healthFacilityId) ? List.of()
                : supportRequestRepository.findUserHealthFacilityTenant(userId, healthFacilityId);
        if (tenants.isEmpty()) {
            throw new SpiceValidation(ERROR_INVALID_HEALTH_FACILITY);
        }
        return tenants.getFirst();
    }

    /**
     * @return the signed-in user from the auth token
     * @throws UnauthorizedException when the request carries no user
     */
    private UserContextDTO currentUser() {
        UserContextDTO user = UserContextHolder.getUserDto();
        if (Objects.isNull(user) || Objects.isNull(user.getId())) {
            throw new UnauthorizedException(ERROR_UNAUTHORIZED);
        }
        return user;
    }

    private StoredObject store(SupportDataRequestDTO request, MultipartFile file, UserContextDTO user) {
        validateFile(file);
        String objectName = StorageFileNames.clean(user.getUsername()) + "_" + request.getRequestId()
                + Constants.ZIP_EXTENSION;
        return supportDataUploader.upload(file, new UploadOptions(folder, false, false, null,
                (originalFilename, gzipped) -> objectName, LOG_EVENT));
    }

    private SupportTicketDTO replay(SupportRequest earlier, Long userId) {
        if (!Objects.equals(earlier.getUserId(), userId)) {
            throw new SpiceValidation(ERROR_REQUEST_ID_TAKEN);
        }
        Logger.logInfo(Constants.UPLOAD_LOG_EVENT_PREFIX + LOG_EVENT + " status=replayed ticket=" + earlier.getTicketRef()
                + " userId=" + userId);
        return new SupportTicketDTO(earlier.getTicketRef());
    }

    /**
     * Inserts the row with a fresh ticket ref. A unique violation is either a racing retry with
     * the same request id (return its row) or a ticket ref collision (try another ref).
     */
    private SupportRequest save(SupportDataRequestDTO request, Long userId, Long tenantId, String deviceId,
                                StoredObject stored) {
        for (int attempt = 1; attempt <= MAX_SAVE_ATTEMPTS; attempt++) {
            SupportRequest row = new SupportRequest();
            row.setTicketRef(newTicketRef());
            row.setRequestId(request.getRequestId());
            row.setUserId(userId);
            row.setHealthFacilityId(request.getHealthFacilityId());
            row.setTenantId(tenantId);
            row.setDeviceId(deviceId);
            row.setSummary(request.getSummary().trim());
            if (Objects.nonNull(stored)) {
                row.setObjectKey(stored.objectKey());
                row.setSizeBytes(stored.sizeBytes());
            }
            try {
                return supportRequestRepository.saveAndFlush(row);
            } catch (DataIntegrityViolationException _) {
                SupportRequest winner = supportRequestRepository.findByRequestId(request.getRequestId());
                if (Objects.nonNull(winner)) {
                    if (!Objects.equals(winner.getUserId(), userId)) {
                        throw new SpiceValidation(ERROR_REQUEST_ID_TAKEN);
                    }
                    return winner;
                }
                Logger.logWarn(Constants.UPLOAD_LOG_EVENT_PREFIX + LOG_EVENT + " ticket ref clash, attempt=" + attempt);
            }
        }
        throw new IllegalStateException("Could not allocate a unique support ticket ref");
    }

    String newTicketRef() {
        StringBuilder ref = new StringBuilder(TICKET_PREFIX);
        for (int i = 0; i < TICKET_CODE_LENGTH; i++) {
            ref.append(TICKET_ALPHABET.charAt(random.nextInt(TICKET_ALPHABET.length())));
        }
        return ref.toString();
    }

    private static String normalizeDeviceId(String rawDeviceId) {
        String deviceId = Objects.isNull(rawDeviceId) ? "" : rawDeviceId.trim().toLowerCase(Locale.ROOT);
        if (deviceId.isEmpty() || deviceId.length() > DEVICE_ID_MAX_LENGTH) {
            throw new SpiceValidation(ERROR_DEVICE_ID);
        }
        return deviceId;
    }

    private static void validateRequest(SupportDataRequestDTO request) {
        if (Objects.isNull(request) || Objects.isNull(request.getHealthFacilityId())
                || Objects.isNull(request.getRequestId())) {
            throw new SpiceValidation(ERROR_REQUEST_FIELDS);
        }
        String summary = request.getSummary();
        if (Objects.isNull(summary) || summary.isBlank() || summary.trim().length() > SUMMARY_MAX_LENGTH) {
            throw new SpiceValidation(ERROR_SUMMARY);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new SpiceValidation(ERROR_FILE_EMPTY);
        }
        if (file.getSize() > maxFileSize.toBytes()) {
            throw new MaxUploadSizeExceededException(maxFileSize.toBytes());
        }
    }
}
