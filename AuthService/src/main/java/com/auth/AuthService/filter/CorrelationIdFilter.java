package com.auth.AuthService.filter;

import static net.logstash.logback.argument.StructuredArguments.value;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.filter.ServerHttpObservationFilter;

import io.micrometer.common.KeyValue;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
// Just after ServerHttpObservationFilter (+1), so the trace exists, and before Spring Security
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
@Slf4j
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
		long startTime = System.currentTimeMillis();

		try {
			filterChain.doFilter(request, response);
			log.info("{} {} completed with status {} in {} ms", value("method", request.getMethod()),
					value("path", request.getRequestURI()), value("status", response.getStatus()),
					value("durationMs", System.currentTimeMillis() - startTime));
		} catch (Exception ex) {
			log.error("{} {} failed after {} ms", value("method", request.getMethod()),
					value("path", request.getRequestURI()),
					value("durationMs", System.currentTimeMillis() - startTime), ex);
			throw ex;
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
