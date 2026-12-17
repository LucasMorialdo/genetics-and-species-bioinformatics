package com.lucasmorialdo.gsb.genoma;

import java.math.BigDecimal;
import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.lucasmorialdo.gsb.genoma.dto.GenomaRequest;
import com.lucasmorialdo.gsb.genoma.dto.GenomaResponse;
import com.lucasmorialdo.gsb.genoma.dto.GenomaStatusRequest;
import com.lucasmorialdo.gsb.genoma.dto.ImportacaoCsvResponse;
import com.lucasmorialdo.gsb.genoma.dto.TagRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/genomas")
public class GenomaController {

	private final GenomaService service;
	
	public GenomaController(GenomaService service) {
		this.service = service;
	}
	
	@PostMapping
	public ResponseEntity<GenomaResponse> criar(@Valid @RequestBody GenomaRequest request) {
		
		GenomaResponse criado = service.criarGenoma(request);
		
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(criado.id())
				.toUri();
		
		return ResponseEntity.created(location).body(criado);
		
	}
	
	@GetMapping
	public ResponseEntity<Page<GenomaResponse>> listar(
			@RequestParam(required = false) Long especieId,
			@RequestParam(required = false) StatusGenoma status,
			@RequestParam(required = false) BigDecimal gcMin,
			@RequestParam(required = false) BigDecimal gcMax, 
			@RequestParam(required = false) String tag,
			@RequestParam(required = false) String q,
			@ParameterObject @PageableDefault(size = 20, sort = "codigoAcesso") Pageable pageable
			) {
		return ResponseEntity.ok(service.listar(especieId, status, gcMin, gcMax, tag, q, pageable));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<GenomaResponse> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(service.buscarPorId(id));
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<GenomaResponse> atualizar(
			@PathVariable Long id,
			@Valid @RequestBody GenomaRequest request
			) {
		
		return ResponseEntity.ok(service.atualizar(id, request));
	}
	
	@PatchMapping("/{id}/status")
	public ResponseEntity<GenomaResponse> atualizarStatus(
			@PathVariable Long id,
			@Valid @RequestBody GenomaStatusRequest request
			) {
		return ResponseEntity.ok(service.atualizarStatus(id, request));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		service.deletar(id);
		return ResponseEntity.noContent().build();
	}
	
	@PostMapping("/{genomaId}/tags")
	public ResponseEntity<GenomaResponse> adicionarTag(@PathVariable Long genomaId, @Valid @RequestBody TagRequest request) {
		return ResponseEntity.ok(service.adicionarTag(genomaId, request));
	}
	
	@DeleteMapping("/{genomaId}/tags/{tagId}")
	public ResponseEntity<GenomaResponse> removerTag(@PathVariable Long genomaId, @PathVariable Long tagId) {
		return ResponseEntity.ok(service.removerTag(genomaId, tagId));
	}
	
	@PostMapping(value = "/importar-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ImportacaoCsvResponse> importarCsv(@RequestParam("arquivo") MultipartFile arquivo) {
		return ResponseEntity.ok(service.importarCsv(arquivo));
	}
}
