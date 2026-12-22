package com.lucasmorialdo.gsb.genoma;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.lucasmorialdo.gsb.common.exception.BadRequestException;
import com.lucasmorialdo.gsb.common.exception.BusinessConflictException;
import com.lucasmorialdo.gsb.common.exception.ResourceNotFoundException;
import com.lucasmorialdo.gsb.especie.Especie;
import com.lucasmorialdo.gsb.especie.EspecieRepository;
import com.lucasmorialdo.gsb.genoma.dto.GenomaRequest;
import com.lucasmorialdo.gsb.genoma.dto.GenomaResponse;
import com.lucasmorialdo.gsb.genoma.dto.GenomaStatusRequest;
import com.lucasmorialdo.gsb.genoma.dto.ImportacaoCsvResponse;
import com.lucasmorialdo.gsb.genoma.dto.ImportacaoErroLinha;
import com.lucasmorialdo.gsb.genoma.dto.TagRequest;

import jakarta.persistence.criteria.Join;


@Service
public class GenomaService {
	
	private final GenomaRepository genomaRepository;
	private final TagRepository tagRepository;
	private final EspecieRepository especieRepository;
	
	private final String cabecalhoEsperado = "nome_cientifico,codigo_acesso,tamanho_bp,conteudo_gc_percent,n50_bp,quantidade_contigs,ano_publicacao,fonte";
	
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
		return genomaRepository.findById(id).map(GenomaResponse::from).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado!"));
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
	
	@Transactional
	public ImportacaoCsvResponse importarCsv(MultipartFile arquivo) {
		
		if (arquivo == null || arquivo.isEmpty()) {
			throw new BadRequestException("Arquivo inválido!");
		}
		
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(arquivo.getInputStream(), StandardCharsets.UTF_8))) {
			
			String cabecalho = reader.readLine();
			
			if (cabecalho == null || cabecalho.isBlank()) {
				throw new BadRequestException("Cabeçalho inválido!");
			}
			
			if (cabecalho.startsWith("\uFEFF")) {
				cabecalho = cabecalho.substring(1);
			}
			
			cabecalho = cabecalho.trim().toLowerCase(Locale.ROOT);
			
			if (!Objects.equals(cabecalho, cabecalhoEsperado)) {
				throw new BadRequestException("Cabeçalho inválido!");
			}
			
			int totalLinhas = 0;
			List<Genoma> genomasValidos = new ArrayList<>();
			List<ImportacaoErroLinha> erros = new ArrayList<>();
			Set<String> codigosNoArquivo = new HashSet<>();
			
			String linha;
			int numeroLinha = 1;
			
			while((linha = reader.readLine()) != null) {
				numeroLinha++;
				if (linha.isBlank()) {
					continue;
				}
				
				totalLinhas++;
				
				String[] colunas = linha.split(",", -1);
				
				if (colunas.length != 8) {

					erros.add(new ImportacaoErroLinha(numeroLinha, "", "8 colunas esperadas, mas foram encontradas [" + colunas.length + "] colunas"));
					
					continue;
				}
				
				String nomeCientifico = colunas[0].trim();
				String codigoAcesso = colunas[1].trim();
				String tamanhoBpStr = colunas[2].trim();
				String gcStr = colunas[3].trim();
				String n50Str = colunas[4].trim();
				String contigStr = colunas[5].trim();
				String anoStr = colunas[6].trim();
				String fonte = colunas[7].trim();
				
				if (nomeCientifico.isEmpty() || codigoAcesso.isEmpty() || codigoAcesso.length() > 60) {
					erros.add(new ImportacaoErroLinha(numeroLinha, "", "Nome científico/Código de acesso inválido(s)!"));
					
					continue;
				}
				
				String codigoNormalizado = codigoAcesso.toLowerCase(Locale.ROOT);
				
				if (codigosNoArquivo.contains(codigoNormalizado)) {
					erros.add(new ImportacaoErroLinha(numeroLinha, codigoNormalizado, "Código de acesso duplicado no arquivo!"));
					
					continue;
				}
				
				if (genomaRepository.existsByCodigoAcessoIgnoreCase(codigoAcesso)) {
					erros.add(new ImportacaoErroLinha(numeroLinha, codigoAcesso, "Código de acesso já cadastrado!"));
					
					continue;
				}
				
				Optional<Especie> especieOpt = especieRepository.findByNomeCientificoIgnoreCase(nomeCientifico);
				
				if (especieOpt.isEmpty()) {
					erros.add(new ImportacaoErroLinha(numeroLinha, codigoAcesso, "Espécie não encontrada! [" + nomeCientifico + "]"));
					
					continue;
				}
				
				try {
					
					Long tamanhoBp = Long.parseLong(tamanhoBpStr);
					BigDecimal gc = new BigDecimal(gcStr);
					Long n50Bp = n50Str.isEmpty() ? null : Long.parseLong(n50Str);
					Integer contigs = contigStr.isEmpty() ? null : Integer.parseInt(contigStr);
					Integer ano = anoStr.isEmpty() ? null : Integer.parseInt(anoStr);
					String fonteFinal = fonte.isEmpty() ? null : fonte;
					
					if (tamanhoBp <= 0) {
						erros.add(new ImportacaoErroLinha(numeroLinha, codigoAcesso, "Tamanho BP inválido!"));
						
						continue;
					}
					
					if (gc.compareTo(BigDecimal.ZERO) < 0 || gc.compareTo(new BigDecimal("100")) > 0) {
						erros.add(new ImportacaoErroLinha(numeroLinha, codigoAcesso, "Quantidade GC inválida!"));
						
						continue;
					}
					
					if (n50Bp != null && n50Bp <= 0) {
						erros.add(new ImportacaoErroLinha(numeroLinha, codigoAcesso, "Tamanho N50BP inválido!"));
						
						continue;
					}
					
					if (contigs != null && contigs <= 0) {
						erros.add(new ImportacaoErroLinha(numeroLinha, codigoAcesso, "Quantidade de contigs inválida!"));
						
						continue;
					}
					
					if (ano != null && (ano < 1990 || ano > 2100)) {
						erros.add(new ImportacaoErroLinha(numeroLinha, codigoAcesso, "Ano de publicação inválido!"));
						
						continue;
					}
					
					if (fonteFinal != null && fonteFinal.length() > 100) {
						erros.add(new ImportacaoErroLinha(numeroLinha, codigoAcesso, "Fonte inválida!"));
						
						continue;
					}
					
					genomasValidos.add(new Genoma(especieOpt.get(), codigoAcesso, tamanhoBp, gc, n50Bp, contigs, ano, fonteFinal));
					codigosNoArquivo.add(codigoNormalizado);
					
				} catch (NumberFormatException nfex) {
					erros.add(new ImportacaoErroLinha(numeroLinha, codigoAcesso, "Valor numérico inválido!"));
					
					continue;
				}
				
			}
			
			if (!genomasValidos.isEmpty()) {
				genomaRepository.saveAllAndFlush(genomasValidos);
			}
			
			return new ImportacaoCsvResponse(totalLinhas, genomasValidos.size(), erros.size(), erros);
			
		} catch (IOException e) {
			throw new BadRequestException("Erro ao ler arquivo CSV.");
		}
		
	}
	
}
