package com.lucasmorialdo.gsb.especie;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.lucasmorialdo.gsb.especie.dto.EspecieRequest;
import com.lucasmorialdo.gsb.especie.dto.EspecieResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/especies")
public class EspecieController {
	
	private final EspecieService service;
	
	public EspecieController(EspecieService service) {
		this.service = service;
	}
	
	@PostMapping
	public ResponseEntity<EspecieResponse> criar(@Valid @RequestBody EspecieRequest request) {
		EspecieResponse criada = service.criarEspecie(request);
		
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(criada.id())
				.toUri();
		
		return ResponseEntity.created(location).body(criada);
	}
	
	@GetMapping
	public ResponseEntity<Page<EspecieResponse>> listar(
			@RequestParam(required = false) String classeTaxonomica,
			@RequestParam(required = false) EstiloVida estiloVida,
			@RequestParam(required = false) String q,
			@ParameterObject @PageableDefault(size = 20, sort = "nomeCientifico") Pageable pageable) {
		
		return ResponseEntity.ok(service.listar(classeTaxonomica, estiloVida, q, pageable));
		
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<EspecieResponse> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(service.buscarPorId(id));
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<EspecieResponse> atualizar(
			@PathVariable Long id,
			@Valid @RequestBody EspecieRequest request
			) {
		return ResponseEntity.ok(service.atualizar(id, request));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		service.deletar(id);
		return ResponseEntity.noContent().build();
	}

}
