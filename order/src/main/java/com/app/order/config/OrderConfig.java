package com.app.order.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.app.order.filter.JwtAuthenticationFilter;

import jakarta.servlet.DispatcherType;
import lombok.AllArgsConstructor;

@Configuration
@AllArgsConstructor
public class OrderConfig {
	
	private JwtAuthenticationFilter jwtAuthFilter;
	
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
		.csrf(csrf -> csrf.disable())
		.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
		// Let the internal /error dispatch through, otherwise every unhandled exception is reported as 403
		.authorizeHttpRequests( auth -> auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
			.anyRequest().authenticated())
		.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
		.build();
	}

}
