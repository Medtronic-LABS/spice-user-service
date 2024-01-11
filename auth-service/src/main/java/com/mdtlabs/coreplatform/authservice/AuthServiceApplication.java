package com.mdtlabs.coreplatform.authservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

/**
 * <p>
 * This service takes care of security Authentications.
 * </p>
 *
 * @since Jun 30, 2022
 * @author Vigneshkumar
 */
@EnableJpaRepositories(value = "com.mdtlabs.coreplatform")
@SpringBootApplication
@ComponentScan(value =  "com.mdtlabs.coreplatform")
public class AuthServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);
	}

}
