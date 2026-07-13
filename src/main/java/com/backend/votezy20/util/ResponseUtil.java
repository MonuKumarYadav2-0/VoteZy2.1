package com.backend.votezy20.util;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.backend.votezy20.responseDTO.ApiResponse;

public class ResponseUtil {

	private ResponseUtil() {
	}

	/**
	 * 200 OK with data
	 */
	public static <T> ResponseEntity<ApiResponse<T>> success(String message, T data) {

		return ResponseEntity.ok(ApiResponse.<T>builder()
				.success(true)
				.message(message)
				.data(data)
				.timestamp(LocalDateTime.now())
				.build());
	}

	/**
	 * 200 OK without data
	 */
	public static ResponseEntity<ApiResponse<Void>> success(String message) {

		return ResponseEntity.ok(ApiResponse.<Void>builder()
				.success(true)
				.message(message)
				.timestamp(LocalDateTime.now())
				.build());
	}

	/**
	 * Custom Status with data
	 */
	public static <T> ResponseEntity<ApiResponse<T>> success(HttpStatus status,
			String message,
			T data) {

		return ResponseEntity.status(status)
				.body(ApiResponse.<T>builder()
						.success(true)
						.message(message)
						.data(data)
						.timestamp(LocalDateTime.now())
						.build());
	}

	/**
	 * Custom Status without data
	 */
	public static ResponseEntity<ApiResponse<Void>> success(HttpStatus status,
			String message) {

		return ResponseEntity.status(status)
				.body(ApiResponse.<Void>builder()
						.success(true)
						.message(message)
						.timestamp(LocalDateTime.now())
						.build());
	}

	/**
	 * Error Response
	 */
	public static <T> ResponseEntity<ApiResponse<T>> error(HttpStatus status,
			String message) {

		return ResponseEntity.status(status)
				.body(ApiResponse.<T>builder()
						.success(false)
						.message(message)
						.timestamp(LocalDateTime.now())
						.build());
	}

}