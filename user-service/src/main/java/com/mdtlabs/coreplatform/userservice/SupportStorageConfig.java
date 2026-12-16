package com.mdtlabs.coreplatform.userservice;

import com.amazonaws.auth.WebIdentityTokenCredentialsProvider;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.storage.GcsObjectStorage;
import com.mdtlabs.coreplatform.commonservice.common.storage.MultipartFileUploader;
import com.mdtlabs.coreplatform.commonservice.common.storage.ObjectStorage;
import com.mdtlabs.coreplatform.commonservice.common.storage.S3ObjectStorage;

/**
 * <p>
 * Object storage for support app-data uploads (UHIS-3757): the bucket in {@code BUCKET_NAME} on the
 * provider in {@code STORAGE_PROVIDER} ({@code s3} or {@code gcs}), the same ones spice-service
 * uses for in-app analytics.
 * </p>
 * <p>
 * The beans are lazy: the storage client and temp folder are created on the first upload, so
 * user-service still starts where no bucket is configured (local runs, integration tests). A
 * misconfigured bucket then fails that upload, not the service.
 * </p>
 */
@Configuration
public class SupportStorageConfig {

    private static final String TEMP_PREFIX = "support-data-";

    @Value("${application.storage.provider:s3}")
    private String provider;

    @Value("${application.bucket.name:}")
    private String bucketName;

    @Value("${cloud.aws.region.static:}")
    private String region;

    @Value("${cloud.aws.environment:}")
    private String awsEnvironment;

    @Value("${application.storage.support-data.temp-dir}")
    private String tempDir;

    /**
     * @return the bucket for support uploads, on the configured provider
     */
    @Bean
    @Lazy
    public ObjectStorage supportDataStorage() {
        Logger.logInfo("Support data storage provider=" + provider);
        if (Constants.STORAGE_PROVIDER_GCS.equalsIgnoreCase(provider)) {
            return new GcsObjectStorage(StorageOptions.getDefaultInstance().getService(), bucketName);
        }
        AmazonS3ClientBuilder builder = AmazonS3ClientBuilder.standard().withRegion(region);
        if ("eks".equalsIgnoreCase(awsEnvironment)) {
            builder.withCredentials(WebIdentityTokenCredentialsProvider.create());
        }
        return new S3ObjectStorage(builder.build(), bucketName);
    }

    /**
     * @param supportDataStorage the bucket from {@link #supportDataStorage()}
     * @return the shared uploader, writing temp files to the private support-data temp folder
     */
    @Bean
    @Lazy
    public MultipartFileUploader supportDataUploader(ObjectStorage supportDataStorage) {
        return new MultipartFileUploader(supportDataStorage, tempDir, TEMP_PREFIX);
    }
}
