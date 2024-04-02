package com.mdtlabs.coreplatform.authservice.authenticationserver;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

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

	/**
	 * This method is used to configure cors.
	 *
	 * @return CorsConfigurationSource - cors configuration
	 */
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		final CorsConfiguration config = new CorsConfiguration();
		config.setAllowCredentials(Boolean.TRUE);
		config.addAllowedOriginPattern("*");
		config.addAllowedHeader("*");
		config.addAllowedMethod(HttpMethod.HEAD);
		config.addAllowedMethod(HttpMethod.GET);
		config.addAllowedMethod(HttpMethod.PUT);
		config.addAllowedMethod(HttpMethod.POST);
		config.addAllowedMethod(HttpMethod.DELETE);
		config.addAllowedMethod(HttpMethod.PATCH);
		config.addAllowedMethod(HttpMethod.OPTIONS);
		source.registerCorsConfiguration("*"
			+ "/" + "*", config);
		return source;
	}

	
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity request) throws Exception {

        request.cors(Customizer.withDefaults()).authorizeHttpRequests((requests) -> 
                requests.requestMatchers("/authenticate").permitAll().requestMatchers("/remove-token").permitAll()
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
