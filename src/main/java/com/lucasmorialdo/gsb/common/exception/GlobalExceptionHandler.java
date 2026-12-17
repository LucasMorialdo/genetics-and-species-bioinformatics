package com.lucasmorialdo.gsb.common.exception;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(CustomException.class)
	public ProblemDetail handleException(CustomException ex) {
		
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
		problem.setProperty("code", ex.getCode());
		
		return problem;
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
		
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Erro de validação nos dados enviados");
		
		Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream().collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage, (msg1, msg2) -> msg1 + "; " + msg2));
		
		problem.setProperty("errors", errors);
		problem.setProperty("code", "VALIDATION_ERROR");
		
		return problem;
		
	}
	
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
		
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "A operação violou uma restrição de integridade de dados (registro duplicado ou vinculado a outros recursos).");
		problem.setProperty("code", "DATA_INTEGRITY_VIOLATION");
		
		return problem;
		
	}
	
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ProblemDetail handeHttpMessageNotReadable(HttpMessageNotReadableException ex) {
		
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido ou valor de campo/enum não reconhecido");
		problem.setProperty("code", "INVALID_PAYLOAD");
		
		return problem;
	}
	
	
}
