package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;

/**
 * <p>
 * In this class is the entry point for user authentication and authorization.
 * </p>
 *
 * @since 30 Jun 2022
 * @author Vigneshkumar 
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationSuccess authenticationSuccess() {
		return new AuthenticationSuccess();
	}

	@Bean
	public AuthenticationFailure authenticationFailure() {
		return new AuthenticationFailure();
	}

	@Bean
	public AuthenticationProvider authenticationProvider() {
		return new AuthenticationProvider();
	}

	@Bean
	public LogoutSuccess logoutSuccess() {
		return new LogoutSuccess();
	}
	
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity request) throws Exception {

        request.cors(cors -> cors.configurationSource(r -> {
			CorsConfiguration configuration = new CorsConfiguration();
			configuration.setAllowedOrigins(Arrays.asList("*"));
			configuration.setAllowedMethods(Arrays.asList("*"));
			configuration.setAllowedHeaders(Arrays.asList("*"));
			return configuration;
		})).authorizeHttpRequests((requests) -> 
                requests.requestMatchers("/authenticate").permitAll().requestMatchers("/remove-token").permitAll().requestMatchers("/users-remove-token").permitAll()
				.requestMatchers(HttpMethod.GET, "/health-check").permitAll().anyRequest().authenticated()
        ).formLogin((form) -> form
                .loginProcessingUrl("/session").usernameParameter("username").passwordParameter("password")
                .successHandler(authenticationSuccess()).failureHandler(authenticationFailure())
        ).exceptionHandling((exception) -> exception
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
        ).logout((logout) -> logout
                .logoutUrl("/logout").deleteCookies("JSESSIONID").invalidateHttpSession(true)
                .logoutSuccessHandler(logoutSuccess())
        ).csrf((csrf) -> csrf.disable());

        return request.build();

    }
    
}
