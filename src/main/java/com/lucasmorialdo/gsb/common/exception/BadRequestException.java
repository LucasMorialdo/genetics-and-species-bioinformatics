package com.lucasmorialdo.gsb.common.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends CustomException {

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 2156026001033727935L;

	public BadRequestException(String message) {
		super(HttpStatus.BAD_REQUEST, "BAD_REQUEST", message);
	}
	
	public BadRequestException(HttpStatus status, String code, String message) {
		super(status, code, message);
	}
	
}
