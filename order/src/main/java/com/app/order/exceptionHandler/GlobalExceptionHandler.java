package com.app.order.exceptionHandler;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.app.order.dto.ErrorResponseDto;
import com.app.order.exception.InsufficientStockException;
import com.app.order.exception.OrderNotFoundException;

import feign.FeignException;
import feign.RetryableException;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
	
	@ExceptionHandler(InsufficientStockException.class)
	public ResponseEntity<ErrorResponseDto> handleInsufficienStockExceptio(InsufficientStockException ex) {
		log.warn("Order rejected: {}", ex.getMessage());
		ErrorResponseDto body = new ErrorResponseDto(LocalDateTime.now()
				,HttpStatus.BAD_REQUEST.value()
				,"insufficinet Stock"
				,ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
	}
	
	@ExceptionHandler(OrderNotFoundException.class)
	public ResponseEntity<ErrorResponseDto> handleOrderNotFound(OrderNotFoundException ex) {
		log.warn("Order lookup failed: {}", ex.getMessage());
		ErrorResponseDto body = new ErrorResponseDto(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(),
				"Order not found", ex.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
	}

	/** product-service is the only Feign client, so a 404 from it means the ordered product does not exist. */
	@ExceptionHandler(FeignException.NotFound.class)
	public ResponseEntity<ErrorResponseDto> handleProductNotFound(FeignException.NotFound ex) {
		log.warn("Order rejected, product not found: {}", ex.getMessage());
		ErrorResponseDto body = new ErrorResponseDto(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(),
				"Product not found", "The requested product does not exist");
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
	}

	@ExceptionHandler(RetryableException.class)
	public ResponseEntity<?> handleRetryableException(RetryableException ex){
		log.info("Exception Occured : " + ex.getMessage());
		ErrorResponseDto body = new ErrorResponseDto(LocalDateTime.now(),
				HttpStatus.SERVICE_UNAVAILABLE.value(), "Service not available", 
				ex.getMessage());
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
	}

}
