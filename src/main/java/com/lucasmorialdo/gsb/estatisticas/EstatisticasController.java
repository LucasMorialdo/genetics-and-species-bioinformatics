package com.lucasmorialdo.gsb.estatisticas;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lucasmorialdo.gsb.estatisticas.dto.ResumoEstatisticasResponse;

@RestController
@RequestMapping("/api/v1/estatisticas")
public class EstatisticasController {
	
	private final EstatisticasService service;
	
	public EstatisticasController(EstatisticasService service) {
		this.service = service;
	}
	
	@GetMapping("/resumo")
	public ResponseEntity<ResumoEstatisticasResponse> obterResumo() {
		return ResponseEntity.ok(service.obterResumo());
	}
	
}
