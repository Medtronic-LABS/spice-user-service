package com.mdtlabs.coreplatform.spiceservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;

/**
 * <p>
 * AwsConfig has been done here for aws services.
 * </p>
 *
 * @author Vigneshkumar Created on 30 Jun 2022
 */
@Configuration
public class AwsConfig {

	@Value("${cloud.aws.credentials.access-key}")
	private String accessKey;

	@Value("${cloud.aws.credentials.secret-key}")
	private String secretKey;

	@Value("${cloud.aws.region.static}")
	private String region;

	/**
	 * This method is used to generate s3 client configuration.
	 *
	 * @return AmazonS3 - bean
	 */
	@Bean
	public AmazonS3 generateS3client() {
		// AWSCredentials credentials = new BasicAWSCredentials(accessKey, secretKey);
		// return AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(credentials))
		// 	.withRegion(region).build();
		return AmazonS3ClientBuilder.standard().withRegion(region).build();
	}

}
