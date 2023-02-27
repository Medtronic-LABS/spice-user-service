package com.mdtlabs.coreplatform.spiceadminservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ssm.SsmClient;

/**
 * <p>
 * AwsConfig has been done here for aws services.
 * </p>
 *
 * @author Nandhakumar Created on 23 Feb 2023
 */
@Configuration
public class AwsConfig {

	@Value("${cloud.aws.region.static}")
	private String regionCloud;

	/**
	 * This method is used to generate SsmClient client configuration.
	 *
	 * @return AmazonS3 - bean
	 */
	@Bean
	public SsmClient generateSsmClient() {
		Region region = Region.of(regionCloud);
		return SsmClient.builder().region(region).build();
	}
}
