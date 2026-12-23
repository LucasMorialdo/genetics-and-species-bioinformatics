package com.lucasmorialdo.gsb.analise;

import java.net.URI;
import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.lucasmorialdo.gsb.analise.dto.AnaliseRequest;
import com.lucasmorialdo.gsb.analise.dto.AnaliseResponse;
import com.lucasmorialdo.gsb.analise.dto.ComparativoAnaliseResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class AnaliseController {
	
	private final AnaliseService service;
	
	public AnaliseController(AnaliseService service) {
		this.service = service;
	}
	
	@PostMapping("/genomas/{genomaId}/analises")
	public ResponseEntity<AnaliseResponse> criar(@PathVariable Long genomaId, @Valid @RequestBody AnaliseRequest request) {
		
		AnaliseResponse criada = service.criarAnalise(genomaId, request);
		
		URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/api/v1/analises/{id}")
				.buildAndExpand(criada.id())
				.toUri();
		
		return ResponseEntity.created(location).body(criada);
		
	}
	
	@GetMapping("/analises")
	public ResponseEntity<Page<AnaliseResponse>> listarAnalises(@RequestParam(required = false) Long genomaId, @RequestParam(required = false) String ferramenta, @RequestParam(required = false) String tipoAnalise, @RequestParam(required = false) StatusAnalise status, @ParameterObject @PageableDefault(size = 20, sort = "executadoEm") Pageable pageable) {
		return ResponseEntity.ok(service.listar(genomaId, ferramenta, tipoAnalise, status, pageable));
	}
	
	@GetMapping("/analises/{id}")
	public ResponseEntity<AnaliseResponse> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(service.buscarPorId(id));
	}
	
	@DeleteMapping("/analises/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		service.deletar(id);
		return ResponseEntity.noContent().build();
	}
	
	@GetMapping("/analises/comparativo")
	public ResponseEntity<List<ComparativoAnaliseResponse>> buscarComparativo(@RequestParam(required = false) String tipoAnalise, @RequestParam(required = false) String ferramenta) {
		return ResponseEntity.ok(service.buscarComparativo(tipoAnalise, ferramenta));
	}
	
}
