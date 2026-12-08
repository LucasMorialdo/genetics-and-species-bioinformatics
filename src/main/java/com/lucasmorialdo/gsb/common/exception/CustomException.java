package com.lucasmorialdo.gsb.common.exception;

import org.springframework.http.HttpStatus;

public abstract class CustomException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8892954489793025199L;
	private final HttpStatus status;
	private final String code;

	public CustomException(HttpStatus status, String code, String message) {
		super(message);
		this.status = status;
		this.code = code;
	}

	public HttpStatus getStatus() {
		return status;
	}

	public String getCode() {
		return code;
	}

}
