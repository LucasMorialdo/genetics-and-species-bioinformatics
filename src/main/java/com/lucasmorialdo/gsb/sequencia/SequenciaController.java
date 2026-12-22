package com.lucasmorialdo.gsb.sequencia;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.lucasmorialdo.gsb.sequencia.dto.BuscaMotivoResponse;
import com.lucasmorialdo.gsb.sequencia.dto.FitaComplementarResponse;
import com.lucasmorialdo.gsb.sequencia.dto.ImportacaoFastaResponse;
import com.lucasmorialdo.gsb.sequencia.dto.SequenciaRequest;
import com.lucasmorialdo.gsb.sequencia.dto.SequenciaResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class SequenciaController {
	
	private final SequenciaService service;
	
	public SequenciaController(SequenciaService service) {
		this.service = service;
	}

	@PostMapping("/genomas/{genomaId}/sequencias")
	public ResponseEntity<SequenciaResponse> criar(@PathVariable Long genomaId, @Valid @RequestBody SequenciaRequest request) {
		
		SequenciaResponse criada = service.criarSequencia(genomaId, request);
		
		URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/api/v1/sequencias/{id}")
				.buildAndExpand(criada.id())
				.toUri();
		
		return ResponseEntity.created(location).body(criada);
	}
	
	@PostMapping(value = "/genomas/{genomaId}/sequencias/importar-fasta", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ImportacaoFastaResponse> importarFasta(@PathVariable Long genomaId, @RequestParam("arquivo") MultipartFile arquivo) {
		
		return ResponseEntity.ok(service.importarFasta(genomaId, arquivo));
		
	}
	
	@GetMapping("/genomas/{genomaId}/sequencias")
	public ResponseEntity<Page<SequenciaResponse>> listarPorGenoma(@PathVariable Long genomaId, @ParameterObject @PageableDefault(size = 20, sort = "identificador") Pageable pageable) {
		return ResponseEntity.ok(service.listarPorGenoma(genomaId, pageable));
	}
	
	@GetMapping("/sequencias/{id}")
	public ResponseEntity<SequenciaResponse> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(service.buscarPorId(id));
	}
	
	@DeleteMapping("/sequencias/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		service.deletar(id);
		return ResponseEntity.noContent().build();
	}
	
	@GetMapping("/sequencias/{id}/fita-complementar")
	public ResponseEntity<FitaComplementarResponse> obterFitaComplementar(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean paraRna) {
		return ResponseEntity.ok(service.obterFitaComplementar(id, paraRna));
	}
	
	@GetMapping("/sequencias/{id}/buscar-motivo")
	public ResponseEntity<BuscaMotivoResponse> buscarMotivo(@PathVariable Long id, @RequestParam String motivo) {
		return ResponseEntity.ok(service.buscarMotivo(id, motivo));
	}
	
	
}
