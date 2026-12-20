package com.apigateway.ApiGateway.utils;

import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class CorrelationIdUtils {

	public static final String CORRELATION_ID = "E-Correlation-Id";

	/** Span tag under which the correlation id is recorded (searchable in Zipkin). */
	public static final String CORRELATION_ID_TAG = "correlation.id";

	/** Response header that returns the OpenTelemetry trace id to the caller. */
	public static final String TRACE_ID_HEADER = "X-Trace-Id";

	public String generateId() {
		return UUID.randomUUID().toString();
	}
}
