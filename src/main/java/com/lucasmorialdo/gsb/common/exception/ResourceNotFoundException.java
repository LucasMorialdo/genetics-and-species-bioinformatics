package com.lucasmorialdo.gsb.common.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends CustomException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -693049333707483899L;
	
	public ResourceNotFoundException(String message) {
		super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", message);
	}

	public ResourceNotFoundException(HttpStatus status, String code, String message) {
		super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", message);
	}

	

}
