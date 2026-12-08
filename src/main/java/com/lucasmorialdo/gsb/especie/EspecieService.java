package com.lucasmorialdo.gsb.especie;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lucasmorialdo.gsb.common.exception.BusinessConflictException;
import com.lucasmorialdo.gsb.common.exception.ResourceNotFoundException;
import com.lucasmorialdo.gsb.especie.dto.EspecieRequest;
import com.lucasmorialdo.gsb.especie.dto.EspecieResponse;

@Service
public class EspecieService {

	private final EspecieRepository repository;

	public EspecieService(EspecieRepository especieRepository) {
		this.repository = especieRepository;
	}

	@Transactional
	public EspecieResponse criarEspecie(EspecieRequest especie) {

		if (repository.existsByNomeCientificoIgnoreCase(especie.nomeCientifico())) {
			
			throw new BusinessConflictException("Entidade já existente");
		}
		
		Especie nova = new Especie(especie.nomeCientifico(), especie.genero(), especie.classeTaxonomica(), especie.estiloVida(), especie.descricao());
		
		Especie salva = repository.saveAndFlush(nova);
		
		return EspecieResponse.from(salva);
		
	}

	@Transactional(readOnly = true)
	public Page<EspecieResponse> listar(String classeTaxonomica, EstiloVida estiloVida, String q, Pageable pageable) {
		
		Specification<Especie> spec = Specification.unrestricted();
		
		if (classeTaxonomica != null && !classeTaxonomica.isBlank()) {
			spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("classeTaxonomica")), classeTaxonomica.trim().toLowerCase()));
		}
		
		if (estiloVida != null) {
			spec = spec.and((root, query, cb) -> cb.equal(root.get("estiloVida"), estiloVida));
		}
		
		if (q != null && !q.isBlank()) {
			String pattern = "%" + q.trim().toLowerCase() + "%";
			spec = spec.and((root, query, cb) -> cb.or(cb.like(cb.lower(root.get("nomeCientifico")), pattern), cb.like(cb.lower(root.get("genero")), pattern)));
		}
		
		return repository.findAll(spec, pageable).map(EspecieResponse::from);

	}
	
	@Transactional(readOnly = true)
	public EspecieResponse buscarPorId(Long id) {
		return repository.findById(id).map(EspecieResponse::from).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
	}
	
	@Transactional
	public EspecieResponse atualizar(Long id, EspecieRequest request) {
		
		Especie atualiza = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Espécie não encontrada: " + id));
		
		if (repository.existsByNomeCientificoIgnoreCaseAndIdNot(request.nomeCientifico(), id)) {
			throw new BusinessConflictException("Já existe outra espécie com o nome científico informado");
		}
		
		atualiza.setNomeCientifico(request.nomeCientifico());
		atualiza.setGenero(request.genero());
		atualiza.setClasseTaxonomica(request.classeTaxonomica());
		atualiza.setEstiloVida(request.estiloVida());
		atualiza.setDescricao(request.descricao());
		
		Especie atualizada = repository.saveAndFlush(atualiza);
		
		return EspecieResponse.from(atualizada);
		
	}
	
	@Transactional
	public void deletar(Long id) {
		Especie especie = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Espécie não encontrada: " + id));
		
		repository.delete(especie);
	}

}
