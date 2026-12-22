package com.lucasmorialdo.gsb.sequencia;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.lucasmorialdo.gsb.common.exception.BadRequestException;
import com.lucasmorialdo.gsb.common.exception.BusinessConflictException;
import com.lucasmorialdo.gsb.common.exception.ResourceNotFoundException;
import com.lucasmorialdo.gsb.genoma.Genoma;
import com.lucasmorialdo.gsb.genoma.GenomaRepository;
import com.lucasmorialdo.gsb.sequencia.dto.BuscaMotivoResponse;
import com.lucasmorialdo.gsb.sequencia.dto.FastaRegistro;
import com.lucasmorialdo.gsb.sequencia.dto.FitaComplementarResponse;
import com.lucasmorialdo.gsb.sequencia.dto.ImportacaoFastaErro;
import com.lucasmorialdo.gsb.sequencia.dto.ImportacaoFastaResponse;
import com.lucasmorialdo.gsb.sequencia.dto.MotivoOcorrencia;
import com.lucasmorialdo.gsb.sequencia.dto.SequenciaRequest;
import com.lucasmorialdo.gsb.sequencia.dto.SequenciaResponse;

@Service
public class SequenciaService {

	private final SequenciaRepository sequenciaRepository;
	private final GenomaRepository genomaRepository;
	
	public SequenciaService(SequenciaRepository sequenciaRepository, GenomaRepository genomaRepository) {
		this.sequenciaRepository = sequenciaRepository;
		this.genomaRepository = genomaRepository;
	}
	
	@Transactional
	public SequenciaResponse criarSequencia(Long genomaId, SequenciaRequest request) {
		
		Genoma genoma = genomaRepository.findById(genomaId).orElseThrow(() -> new ResourceNotFoundException("Genoma não encontrado!"));
		
		String identificador = request.identificador().trim();
		
		if (sequenciaRepository.existsByGenomaIdAndIdentificadorIgnoreCase(genomaId, identificador)) {
			throw new BusinessConflictException("Entidade já existente!");
		}
		
		String dna = DnaUtils.normalizarValidarDna(request.sequenciaDna());
		int tamanhoBp = dna.length();
		BigDecimal gcCount = DnaUtils.calcularConteudoGC(dna);
		String cabecalho = (request.cabecalho() == null || request.cabecalho().isBlank()) ? null : request.cabecalho().trim();
		
		Sequencia sequencia = new Sequencia(genoma, identificador, cabecalho, dna, tamanhoBp, gcCount);
		
		Sequencia salvo = sequenciaRepository.saveAndFlush(sequencia);
		
		return SequenciaResponse.from(salvo);
	}
	
	@Transactional(readOnly = true)
	public Page<SequenciaResponse> listarPorGenoma(Long genomaId, Pageable pageable) {
		
		if (!genomaRepository.existsById(genomaId)) {
			throw new ResourceNotFoundException("Genoma não encontrado!");
		}
		
		return sequenciaRepository.findByGenomaId(genomaId, pageable).map(SequenciaResponse::from);
	}
	
	@Transactional(readOnly = true)
	public SequenciaResponse buscarPorId(Long id) {
		return sequenciaRepository.findById(id).map(SequenciaResponse::from).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado!"));
	}
	
	@Transactional
	public void deletar(Long id) {
		Sequencia deletar = sequenciaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado!"));
		
		sequenciaRepository.delete(deletar);
	}
	
	@Transactional(readOnly = true)
	public FitaComplementarResponse obterFitaComplementar(Long id, boolean paraRna) {
		
		Sequencia sequencia = sequenciaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado!"));
		
		String fitaComplementar = DnaUtils.obterFitaComplementar(sequencia.getSequenciaDna(), paraRna);
		
		Integer tamanhoBp = fitaComplementar.length();
		BigDecimal gcCount = DnaUtils.calcularConteudoGC(fitaComplementar);
		
		FitaComplementarResponse fitaResponse = new FitaComplementarResponse(sequencia.getId(), sequencia.getIdentificador(), paraRna, sequencia.getSequenciaDna(), fitaComplementar, tamanhoBp, gcCount);
		
		return fitaResponse;
		
	}
	
	@Transactional(readOnly = true)
	public BuscaMotivoResponse buscarMotivo(Long id, String motivo) {
		
		Sequencia sequencia = sequenciaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado!"));
		
		List<MotivoOcorrencia> ocorrencias = DnaUtils.buscarMotivo(sequencia.getSequenciaDna(), motivo);
		
		BuscaMotivoResponse bmr = new BuscaMotivoResponse(sequencia.getId(), sequencia.getIdentificador(), motivo, ocorrencias.size(), ocorrencias);
		
		return bmr;
	}
	
	@Transactional
	public ImportacaoFastaResponse importarFasta(Long genomaId, MultipartFile arquivo) {
		
		if (arquivo == null || arquivo.isEmpty()) {
			throw new BadRequestException("Arquivo inválido!");
		}
		
		Genoma genoma = genomaRepository.findById(genomaId).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado!"));
		
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(arquivo.getInputStream(), StandardCharsets.UTF_8));) {
			
			List<FastaRegistro> registros = DnaUtils.parseFasta(reader);
			
			Set<String> idsNoArquivo = new HashSet<>();
			List<Sequencia> sequenciasValidas = new ArrayList<>();
			List<ImportacaoFastaErro> erros = new ArrayList<>();
			
			for (FastaRegistro registro : registros) {
				
				String identificador = registro.identificador();
				
				if (identificador.length() > 100) {
					erros.add(new ImportacaoFastaErro(identificador, "Identificador inválido!"));
					
					continue;
				}
				
				String identificadorNormalizado = identificador.trim().toLowerCase(Locale.ROOT);
				
				if (idsNoArquivo.contains(identificadorNormalizado)) {
					erros.add(new ImportacaoFastaErro(identificadorNormalizado, "Identificador já presente!"));
					
					continue;
				}
				
				if (sequenciaRepository.existsByGenomaIdAndIdentificadorIgnoreCase(genomaId, identificadorNormalizado)) {
					erros.add(new ImportacaoFastaErro(identificadorNormalizado, "Já existe genoma sequenciado com esse identificador!"));
					
					continue;
				}
				
				String cabecalho = registro.cabecalho();
				cabecalho = cabecalho.length() > 255 ? cabecalho.substring(0, 255) : cabecalho;
				
				String sequenciaDna = registro.sequenciaDna();
				
				int tamanhoBp = sequenciaDna.length();
				BigDecimal gcCount = DnaUtils.calcularConteudoGC(sequenciaDna);
				
				Sequencia sequencia = new Sequencia(genoma, identificador, cabecalho, sequenciaDna, tamanhoBp, gcCount);
				
				sequenciasValidas.add(sequencia);
				idsNoArquivo.add(identificadorNormalizado);
			}
			
			if (!sequenciasValidas.isEmpty()) {
				sequenciaRepository.saveAllAndFlush(sequenciasValidas);
			}
			
			return new ImportacaoFastaResponse(registros.size(), sequenciasValidas.size(), erros.size(), erros);
			
		} catch (IOException ex) {
			throw new BadRequestException("Erro ao importar FASTA!");
		}
		
	}
	
}
