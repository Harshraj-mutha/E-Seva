package com.app.order.config;

import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.app.order.filter.CorrelationIdFilter;

import feign.RequestInterceptor;

@Configuration
public class FeignSecurityConfig {
	
	@Bean
	RequestInterceptor requestInterceptor() {
		return requestTemplate -> {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			System.out.println("auth value "+ auth);
			if(auth!=null && auth.getCredentials()!=null) {
				String token = auth.getCredentials().toString();
				requestTemplate.header(HttpHeaders.AUTHORIZATION , "Bearer "+token);
				System.out.println(token);
			}
		};
	}

	/**
	 * Forwards the correlation id to downstream services. The trace context itself
	 * (traceparent header) is propagated automatically by feign-micrometer.
	 */
	@Bean
	RequestInterceptor correlationIdInterceptor() {
		return requestTemplate -> {
			String correlationId = MDC.get(CorrelationIdFilter.CORRELATION_ID);
			if (correlationId != null && !correlationId.isBlank()) {
				requestTemplate.header(CorrelationIdFilter.CORRELATION_ID, correlationId);
			}
		};
	}

}
