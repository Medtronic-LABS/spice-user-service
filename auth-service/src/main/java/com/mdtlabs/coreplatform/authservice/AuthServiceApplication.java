package com.mdtlabs.coreplatform.authservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

/**
 * <p>
 * This service takes care of security Authentications.
 * </p>
 *
 * @since Jun 30, 2022
 * @author Vigneshkumar
 */
@SpringBootApplication
@EnableFeignClients
@ComponentScan(value =  Constants.PACKAGE_CORE_PLATFORM)
@EnableJpaRepositories(value = Constants.PACKAGE_CORE_PLATFORM)
public class AuthServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);
	}

}
