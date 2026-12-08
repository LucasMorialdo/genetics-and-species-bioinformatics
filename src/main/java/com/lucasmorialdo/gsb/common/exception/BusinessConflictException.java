package com.lucasmorialdo.gsb.common.exception;

import org.springframework.http.HttpStatus;

public class BusinessConflictException extends CustomException {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1046067132581115964L;
	
	public BusinessConflictException(String message) {
		super(HttpStatus.CONFLICT, "BUSINESS_CONFLICT", message);
	}

	public BusinessConflictException(HttpStatus status, String code, String message) {
		super(HttpStatus.CONFLICT, "BUSINESS_CONFLICT", message);
	}
	
	

}
