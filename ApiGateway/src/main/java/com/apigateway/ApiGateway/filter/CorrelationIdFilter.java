package com.apigateway.ApiGateway.filter;

import static net.logstash.logback.argument.StructuredArguments.kv;
import static net.logstash.logback.argument.StructuredArguments.value;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.observation.ServerRequestObservationContext;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.apigateway.ApiGateway.utils.CorrelationIdUtils;

import io.micrometer.common.KeyValue;
import io.micrometer.tracing.handler.TracingObservationHandler;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class CorrelationIdFilter implements GlobalFilter, Ordered {

	private final CorrelationIdUtils correlationIdUtils;

	public CorrelationIdFilter(CorrelationIdUtils correlationIdUtils) {
		this.correlationIdUtils = correlationIdUtils;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		long startTime = System.currentTimeMillis();
		String correlationId = exchange.getRequest().getHeaders().getFirst(CorrelationIdUtils.CORRELATION_ID);
		if (correlationId == null || correlationId.isBlank()) {
			correlationId = correlationIdUtils.generateId();
		}
		String requestId = correlationId;
		String method = exchange.getRequest().getMethod().name();
		String path = exchange.getRequest().getURI().getPath();
		ServerWebExchange modifiedExchange = exchange.mutate()
				.request(exchange.getRequest().mutate().header(CorrelationIdUtils.CORRELATION_ID, correlationId).build())
				.build();

		modifiedExchange.getResponse().getHeaders().set(CorrelationIdUtils.CORRELATION_ID, correlationId);
		linkCorrelationIdToTrace(exchange, correlationId);

		return chain.filter(modifiedExchange).doOnSuccess( fun -> {
			long endTime = System.currentTimeMillis()-startTime;
			log.info("{} {} completed with status {} in {} ms {}", value("method", method), value("path", path),
					value("status", statusOf(modifiedExchange)), value("durationMs", endTime),
					kv("correlationId", requestId));
		}).doOnError( error -> {
			long endTime = System.currentTimeMillis()-startTime;
			log.error("{} {} failed after {} ms {}", value("method", method), value("path", path),
					value("durationMs", endTime), kv("correlationId", requestId), error);
		});

	}

	/**
	 * Tags the gateway's HTTP server span with the correlation id, so a request can be
	 * found in Zipkin with the tag query {@code correlation.id=<id>}, and returns the
	 * trace id to the caller in the {@code X-Trace-Id} response header.
	 */
	private void linkCorrelationIdToTrace(ServerWebExchange exchange, String correlationId) {
		ServerRequestObservationContext.findCurrent(exchange.getAttributes()).ifPresent(context -> {
			context.addHighCardinalityKeyValue(KeyValue.of(CorrelationIdUtils.CORRELATION_ID_TAG, correlationId));

			TracingObservationHandler.TracingContext tracingContext = context
					.get(TracingObservationHandler.TracingContext.class);
			if (tracingContext != null && tracingContext.getSpan() != null) {
				String traceId = tracingContext.getSpan().context().traceId();
				exchange.getResponse().getHeaders().set(CorrelationIdUtils.TRACE_ID_HEADER, traceId);
				log.info("correlation-id={} mapped to trace-id={}", correlationId, traceId);
			}
		});
	}

	private static Integer statusOf(ServerWebExchange exchange) {
		HttpStatusCode status = exchange.getResponse().getStatusCode();
		return status == null ? null : status.value();
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}

}
