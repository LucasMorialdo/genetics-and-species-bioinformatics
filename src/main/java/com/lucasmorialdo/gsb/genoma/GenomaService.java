package com.lucasmorialdo.gsb.genoma;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lucasmorialdo.gsb.common.exception.BusinessConflictException;
import com.lucasmorialdo.gsb.common.exception.ResourceNotFoundException;
import com.lucasmorialdo.gsb.especie.Especie;
import com.lucasmorialdo.gsb.especie.EspecieRepository;
import com.lucasmorialdo.gsb.genoma.dto.GenomaRequest;
import com.lucasmorialdo.gsb.genoma.dto.GenomaResponse;
import com.lucasmorialdo.gsb.genoma.dto.GenomaStatusRequest;
import com.lucasmorialdo.gsb.genoma.dto.TagRequest;

import jakarta.persistence.criteria.Join;


@Service
public class GenomaService {
	
	private final GenomaRepository genomaRepository;
	private final TagRepository tagRepository;
	private final EspecieRepository especieRepository;
	
	public GenomaService(GenomaRepository genomaRepository, TagRepository tagRepository, EspecieRepository especieRepository) {
		this.genomaRepository = genomaRepository;
		this.tagRepository = tagRepository;
		this.especieRepository = especieRepository;
	}
	
	@Transactional
	public GenomaResponse criarGenoma(GenomaRequest genoma) {
		
		String codigoAcesso = genoma.codigoAcesso().trim();
		
		if (genomaRepository.existsByCodigoAcessoIgnoreCase(codigoAcesso)) {
			throw new BusinessConflictException("Entidade já existente!");
		}
		
		Especie especieAssociada = especieRepository.findById(genoma.especieId()).orElseThrow(() -> new ResourceNotFoundException("Espécie não encontrada!"));
		
		Genoma nova = new Genoma(especieAssociada, codigoAcesso, genoma.tamanhoBp(), genoma.conteudoGcPercent(), genoma.n50bp(), genoma.quantidadeContigs(), genoma.anoPublicacao(), genoma.fonte());
		
		Genoma salvo = genomaRepository.saveAndFlush(nova);
		
		return GenomaResponse.from(salvo);
	}
	
	@Transactional(readOnly = true)
	public Page<GenomaResponse> listar(Long especieId, StatusGenoma status, BigDecimal gcMin, BigDecimal gcMax, String tag, String q, Pageable pageable) {
		
		Specification<Genoma> spec = Specification.unrestricted();
		
		if (especieId != null) {
			spec = spec.and((root, _, cb) -> cb.equal(root.get("especie").get("id"), especieId));
		}
		
		if (status != null) {
			spec = spec.and((root, _, cb) -> cb.equal(root.get("status"), status));
		}
		
		if (gcMin != null) {
			spec = spec.and((root, _, cb) -> cb.greaterThanOrEqualTo(root.get("conteudoGcPercent"), gcMin));
		}
		
		if (gcMax != null) {
			spec = spec.and((root, _, cb) -> cb.lessThanOrEqualTo(root.get("conteudoGcPercent"), gcMax));
		}
		
		if (tag != null && !tag.isBlank()) {
			spec = spec.and((root, query, cb) -> {
				if (query != null) {
					query.distinct(true);
				}
				
				Join<Genoma, Tag> tagsJoin = root.join("tags");
				return cb.equal(cb.lower(tagsJoin.get("nome")), tag.trim().toLowerCase(Locale.ROOT));
			});
		}
		
		if (q != null && !q.isBlank()) {
			String pattern = "%" + q.trim().toLowerCase() + "%";
			spec = spec.and((root, _, cb) -> cb.or(cb.like(cb.lower(root.get("codigoAcesso")), pattern), cb.like(cb.lower(root.get("fonte")), pattern)));
		}
		
		
		return genomaRepository.findAll(spec, pageable).map(GenomaResponse::from);
	}

	
	@Transactional(readOnly = true) 
	public GenomaResponse buscarPorId(Long id) {
		return genomaRepository.findById(id).map(GenomaResponse::from).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
	}
	
	@Transactional
	public GenomaResponse atualizar(Long id, GenomaRequest request) {
		
		Genoma atualiza = genomaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Genoma com ID [" + id + "] não encontrado!"));
		
		String codigoAcesso = request.codigoAcesso().trim();
		
		if (genomaRepository.existsByCodigoAcessoIgnoreCaseAndIdNot(codigoAcesso, atualiza.getId())) {		
			throw new BusinessConflictException("Já existe um genoma com esse código de acesso! " + codigoAcesso);
		}
		
		Especie especieAssociada = especieRepository.findById(request.especieId()).orElseThrow(() -> new ResourceNotFoundException("Espécie com ID [" + request.especieId() + "] não encontrada"));
		
		atualiza.setEspecie(especieAssociada);
		atualiza.setCodigoAcesso(codigoAcesso);
		atualiza.setTamanhoBp(request.tamanhoBp());
		atualiza.setConteudoGcPercent(request.conteudoGcPercent());
		atualiza.setN50bp(request.n50bp());
		atualiza.setQuantidadeContigs(request.quantidadeContigs());
		atualiza.setAnoPublicacao(request.anoPublicacao());
		atualiza.setFonte(request.fonte());
		
		Genoma atualizado = genomaRepository.saveAndFlush(atualiza);
		
		return GenomaResponse.from(atualizado);
		
	}
	
	@Transactional
	public GenomaResponse atualizarStatus(Long id, GenomaStatusRequest request) {
		
		Genoma atualiza = genomaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
		
		atualiza.setStatus(request.status());
		
		Genoma atualizado = genomaRepository.saveAndFlush(atualiza);
		
		return GenomaResponse.from(atualizado);
		
	}
	
	@Transactional
	public void deletar(Long id) {
		
		Genoma deletar = genomaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
		
		genomaRepository.delete(deletar);
		
	}
	
	@Transactional
	public GenomaResponse adicionarTag(Long genomaId, TagRequest request) {
		
		Genoma genoma = genomaRepository.findById(genomaId).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
		
		String nomeTag = request.nome().trim().toLowerCase(Locale.ROOT);
		
		Tag tag = tagRepository.findByNomeIgnoreCase(nomeTag).orElseGet(() -> tagRepository.save(new Tag(nomeTag, request.descricao())));
		
		genoma.getTags().add(tag);
		
		Genoma atualizado = genomaRepository.saveAndFlush(genoma);
		
		return GenomaResponse.from(atualizado);
		
	}
	
	@Transactional
	public GenomaResponse removerTag(Long genomaId, Long tagId) {
		
		Genoma genoma = genomaRepository.findById(genomaId).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
		
		boolean removida = genoma.getTags().removeIf(t -> Objects.equals(t.getId(), tagId));
		
		if (!removida) {
			throw new ResourceNotFoundException("Tag não encontrada nesse genoma! " + tagId);
		}
		
		Genoma atualizado = genomaRepository.saveAndFlush(genoma);
		
		return GenomaResponse.from(atualizado);
		
		
	}
	
}
