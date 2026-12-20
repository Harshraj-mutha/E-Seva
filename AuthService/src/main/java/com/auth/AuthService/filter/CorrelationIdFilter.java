package com.auth.AuthService.filter;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.filter.ServerHttpObservationFilter;

import io.micrometer.common.KeyValue;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {
	public static final String CORRELATION_ID = "E-Correlation-Id";
	public static final String CORRELATION_ID_TAG = "correlation.id";

	@Override
	protected void doFilterInternal(HttpServletRequest request,
			HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String header = request.getHeader(CORRELATION_ID);
		if(header==null || header.isEmpty()) {
			header = UUID.randomUUID().toString();
		}
		
		MDC.put(CORRELATION_ID, header);
		tagCurrentSpan(request, header);

		try {
		    filterChain.doFilter(request, response);
		} finally {
		    MDC.remove(CORRELATION_ID);
		}

	}

	/** Tags the HTTP server span so the trace can be searched in Zipkin by correlation id. */
	private void tagCurrentSpan(HttpServletRequest request, String correlationId) {
		ServerHttpObservationFilter.findObservationContext(request).ifPresent(
				context -> context.addHighCardinalityKeyValue(KeyValue.of(CORRELATION_ID_TAG, correlationId)));
	}

}
