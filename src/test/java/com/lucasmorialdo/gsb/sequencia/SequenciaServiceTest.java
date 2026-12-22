package com.lucasmorialdo.gsb.sequencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;

import com.lucasmorialdo.gsb.common.exception.BadRequestException;
import com.lucasmorialdo.gsb.common.exception.BusinessConflictException;
import com.lucasmorialdo.gsb.common.exception.ResourceNotFoundException;
import com.lucasmorialdo.gsb.especie.Especie;
import com.lucasmorialdo.gsb.especie.EstiloVida;
import com.lucasmorialdo.gsb.genoma.Genoma;
import com.lucasmorialdo.gsb.genoma.GenomaRepository;
import com.lucasmorialdo.gsb.sequencia.dto.BuscaMotivoResponse;
import com.lucasmorialdo.gsb.sequencia.dto.FitaComplementarResponse;
import com.lucasmorialdo.gsb.sequencia.dto.ImportacaoFastaResponse;
import com.lucasmorialdo.gsb.sequencia.dto.SequenciaRequest;
import com.lucasmorialdo.gsb.sequencia.dto.SequenciaResponse;

@ExtendWith(MockitoExtension.class)
public class SequenciaServiceTest {
	
	@Mock
	private SequenciaRepository sequenciaRepository;
	@Mock
	private GenomaRepository genomaRepository;
	
	@InjectMocks
	private SequenciaService service;
	
	private SequenciaRequest requestSequenciaValida() {
		return new SequenciaRequest("contig_01", "contig_01 teste", "ATGAATTCGG");
	}
	
	private SequenciaRequest requestSequenciaInvalida() {
		return new SequenciaRequest("contig_01", "contig_01 teste", "ATGXATTCGG");
	}
	
	private Especie especieExemplo() {
		OffsetDateTime agora = OffsetDateTime.now();
		return new Especie(1L, "Ascochyta koolunga", "Ascochyta", "Dothideomycetes", EstiloVida.PATOGENO, "Desc", agora, agora);
	}
	
	private Genoma genomaExemplo() {
		OffsetDateTime agora = OffsetDateTime.now();
		Especie especie = especieExemplo();
		 
		return new Genoma(1L, especie, "GCA_000149955.2", 38_500_000L, new BigDecimal("51.25"), 385_000L, 500, 2026, "NCBI", agora, agora);
	}
	
	private Sequencia sequenciaExemplo() {
		return new Sequencia(1L, genomaExemplo(), "contig_01", "contig_01 teste", "ATGAATTCGG", 10, new BigDecimal("40.00"), OffsetDateTime.now());
	}
	
	private MockMultipartFile arquivoFasta(String conteudo) {
		return new MockMultipartFile("arquivo", "sequencias.fasta", "text/plain", conteudo.getBytes(StandardCharsets.UTF_8));
	}
	
	@Test
	void criarSequencia_sucesso() {
		
		SequenciaRequest request = requestSequenciaValida();
		
		Genoma genoma = genomaExemplo();
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.of(genoma));
		when(sequenciaRepository.existsByGenomaIdAndIdentificadorIgnoreCase(genoma.getId(), request.identificador())).thenReturn(false);
		
		Sequencia exemplo = sequenciaExemplo();
		
		when(sequenciaRepository.saveAndFlush(any(Sequencia.class))).thenReturn(exemplo);
		
		SequenciaResponse response = service.criarSequencia(genoma.getId(), request);
		
		assertEquals(exemplo.getId(), response.id());
		assertEquals(exemplo.getGenoma().getId(), response.genomaId());
		assertEquals(exemplo.getIdentificador(), response.identificador());
		assertEquals(exemplo.getCabecalho(), response.cabecalho());
		assertEquals(exemplo.getSequenciaDna(), response.sequenciaDna());
		assertEquals(exemplo.getTamanhoBp(), response.tamanhoBp());
		assertEquals(exemplo.getConteudoGcPercent(), response.conteudoGcPercent());
		
		verify(sequenciaRepository).saveAndFlush(any(Sequencia.class));
		
	}
	
	@Test
	void criarSequencia_genomaInexistente() {

		SequenciaRequest request = requestSequenciaValida();
		
		Genoma genoma = genomaExemplo();
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.criarSequencia(genoma.getId(), request));
		
		verify(sequenciaRepository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void criarSequencia_identificadorDuplicado() {
		
		SequenciaRequest request = requestSequenciaValida();
		
		Genoma genoma = genomaExemplo();
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.of(genoma));
		when(sequenciaRepository.existsByGenomaIdAndIdentificadorIgnoreCase(genoma.getId(), request.identificador())).thenReturn(true);
		
		assertThrows(BusinessConflictException.class, () -> service.criarSequencia(genoma.getId(), request));
		
		verify(sequenciaRepository, never()).saveAndFlush(any());
	}
	
	@Test
	void criarSequencia_dnaInvalido() {
		
		SequenciaRequest request = requestSequenciaInvalida();
		
		Genoma genoma = genomaExemplo();
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.of(genoma));
		when(sequenciaRepository.existsByGenomaIdAndIdentificadorIgnoreCase(genoma.getId(), request.identificador())).thenReturn(false);
		
		assertThrows(BadRequestException.class, () -> service.criarSequencia(genoma.getId(), request));
		
		verify(sequenciaRepository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void listarPorGenoma_sucesso() {
		
		Pageable pageable = PageRequest.of(0, 20);
		Sequencia sequencia = sequenciaExemplo();
		
		Genoma genoma = genomaExemplo();
		
		Page<Sequencia> pagina = new PageImpl<>(List.of(sequencia), pageable, 1);
		
		when(genomaRepository.existsById(genoma.getId())).thenReturn(true);
		when(sequenciaRepository.findByGenomaId(genoma.getId(), pageable)).thenReturn(pagina);
		
		Page<SequenciaResponse> resultado = service.listarPorGenoma(genoma.getId(), pageable);
		
		assertEquals(1, resultado.getTotalElements());
		assertEquals(sequencia.getIdentificador(), resultado.getContent().getFirst().identificador());
		
		verify(sequenciaRepository).findByGenomaId(genoma.getId(), pageable);
		
	}
	
	@Test
	void listarPorGenoma_inexistente() {
		
		Pageable pageable = PageRequest.of(0, 20);
		when(genomaRepository.existsById(99L)).thenReturn(false);
		
		assertThrows(ResourceNotFoundException.class, () -> service.listarPorGenoma(99L, pageable));
		
		verify(sequenciaRepository, never()).findByGenomaId(any(), any());
		
	}
	
	@Test
	void buscarPorId_sucesso() {
		
		Sequencia sequencia = sequenciaExemplo();
		
		when(sequenciaRepository.findById(sequencia.getId())).thenReturn(Optional.of(sequencia));
		
		SequenciaResponse response = service.buscarPorId(sequencia.getId());
		
		assertEquals(sequencia.getId(), response.id());
		assertEquals(sequencia.getGenoma().getId(), response.genomaId());
		assertEquals(sequencia.getIdentificador(), response.identificador());
		assertEquals(sequencia.getCabecalho(), response.cabecalho());
		assertEquals(sequencia.getSequenciaDna(), response.sequenciaDna());
		assertEquals(sequencia.getTamanhoBp(), response.tamanhoBp());
		assertEquals(sequencia.getConteudoGcPercent(), response.conteudoGcPercent());
		
		verify(sequenciaRepository).findById(sequencia.getId());
		
	}
	
	@Test
	void buscarPorId_inexistente() {
		
		when(sequenciaRepository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
		
		verify(sequenciaRepository).findById(99L);
		
	}
	
	@Test
	void deletar_sucesso() {
		
		Sequencia sequencia = sequenciaExemplo();
		
		when(sequenciaRepository.findById(sequencia.getId())).thenReturn(Optional.of(sequencia));
		
		service.deletar(sequencia.getId());
		
		verify(sequenciaRepository).delete(sequencia);
		
	}
	
	@Test
	void deletar_inexistente() {
		
		Sequencia sequencia = sequenciaExemplo();
		
		when(sequenciaRepository.findById(sequencia.getId())).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.deletar(sequencia.getId()));
		
		verify(sequenciaRepository, never()).delete(any(Sequencia.class));
		
	}
	
	@Test
	void obterFitaComplementar_dna() {
		
		Sequencia sequencia = sequenciaExemplo();
		
		when(sequenciaRepository.findById(sequencia.getId())).thenReturn(Optional.of(sequencia));
		
		FitaComplementarResponse response = service.obterFitaComplementar(sequencia.getId(), false);
		
		assertEquals("CCGAATTCAT", response.fitaComplementar());
		assertFalse(response.paraRna());
		assertEquals(10, response.tamanhoBp());
		assertEquals(new BigDecimal("40.00"), response.conteudoGcPercent());
		
	}
	
	@Test
	void obterFitaComplementar_rna() {
		
		Sequencia sequencia = sequenciaExemplo();
		
		when(sequenciaRepository.findById(sequencia.getId())).thenReturn(Optional.of(sequencia));
		
		FitaComplementarResponse response = service.obterFitaComplementar(sequencia.getId(), true);
		
		assertEquals("CCGAAUUCAU", response.fitaComplementar());
		assertTrue(response.paraRna());
		assertEquals(10, response.tamanhoBp());
		assertEquals(new BigDecimal("40.00"), response.conteudoGcPercent());
		
	}
	
	@Test
	void obterFitaComplementar_sequenciaInexistente() {
		
		Sequencia sequencia = sequenciaExemplo();
		
		when(sequenciaRepository.findById(sequencia.getId())).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.obterFitaComplementar(sequencia.getId(), false));
		
	}
	
	@Test
	void buscarMotivo_sucesso() {
		
		Sequencia sequencia = sequenciaExemplo();
		
		when(sequenciaRepository.findById(sequencia.getId())).thenReturn(Optional.of(sequencia));
		
		BuscaMotivoResponse bmr = service.buscarMotivo(sequencia.getId(), "GAATTC");
		
		assertEquals(1, bmr.totalOcorrencias());
		assertEquals(3, bmr.lstOcorrencias().getFirst().inicio());
		assertEquals(8, bmr.lstOcorrencias().getFirst().fim());
		assertEquals("GAATTC", bmr.lstOcorrencias().getFirst().trecho());
		
	}
	
	@Test
	void buscarMotivo_sucessoSemOcorrencias() {
		
		Sequencia sequencia = sequenciaExemplo();
		
		when(sequenciaRepository.findById(sequencia.getId())).thenReturn(Optional.of(sequencia));
		
		BuscaMotivoResponse bmr = service.buscarMotivo(sequencia.getId(), "CCCCCCC");
		
		assertEquals(0, bmr.totalOcorrencias());
		assertTrue(bmr.lstOcorrencias().isEmpty());
		
	}
	
	@Test
	void buscarMotivo_motivoInvalido() {
		
		Sequencia sequencia = sequenciaExemplo();
		
		when(sequenciaRepository.findById(sequencia.getId())).thenReturn(Optional.of(sequencia));
		
		assertThrows(BadRequestException.class, () -> service.buscarMotivo(sequencia.getId(), "[ATG"));
		
	}
	
	@Test
	void buscarMotivo_sequenciaInexistente() {
		
		when(sequenciaRepository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.buscarMotivo(99L, "GAATTC"));
		
	}
	
	@Test
	void importarFasta_arquivoVazio() {

		Genoma genoma = genomaExemplo();

		assertThrows(BadRequestException.class, () -> service.importarFasta(genoma.getId(), null));
		assertThrows(BadRequestException.class, () -> service.importarFasta(genoma.getId(), arquivoFasta("")));
		
		verify(sequenciaRepository, never()).saveAllAndFlush(any());
		
		
	}
	
	@Test
	void importarFasta_genomaInexistente() {
		
		Genoma genoma = genomaExemplo();
		
		String fasta = """
		        >scaffold_1 Ascochyta koolunga chr1
		        ATGCGATCGA
		        TCGATCGATC

		        >scaffold_2 contig 2
		        GGCCGAATTC
		        CCGG
		        """;
		
		MockMultipartFile fileFasta = arquivoFasta(fasta);
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.importarFasta(genoma.getId(), fileFasta));
		
		verify(sequenciaRepository, never()).saveAllAndFlush(any());
		
	}
	
	@Test
	void importarFasta_multiFasta() {
		
		Genoma genoma = genomaExemplo();
		
		String fasta = """
		        >scaffold_1 Ascochyta koolunga chr1
		        ATGCGATCGA
		        TCGATCGATC

		        >scaffold_2 contig 2
		        GGCCGAATTC
		        CCGG
		        """;
		
		MockMultipartFile fileFasta = arquivoFasta(fasta);
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.of(genoma));
		when(sequenciaRepository.existsByGenomaIdAndIdentificadorIgnoreCase(eq(genoma.getId()), anyString())).thenReturn(false);
		
		ImportacaoFastaResponse ifr = service.importarFasta(genoma.getId(), fileFasta);
		
		assertEquals(2, ifr.totalSequencias());
		assertEquals(2, ifr.importados());
		assertEquals(0, ifr.totalErros());
		assertTrue(ifr.erros().isEmpty());
		
		verify(sequenciaRepository).saveAllAndFlush(any());
		
	}
	
	@Test
	void importarFasta_duplicataArquivo() {
		
		Genoma genoma = genomaExemplo();

		String fasta = """
				>scaffold_1 Ascochyta koolunga chr1
				ATGCGATCGA

				>SCAFFOLD_1 duplicado no arquivo
				GGGGCCCC
				""";
		
		MockMultipartFile fileFasta = arquivoFasta(fasta);
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.of(genoma));
		when(sequenciaRepository.existsByGenomaIdAndIdentificadorIgnoreCase(eq(genoma.getId()), anyString())).thenReturn(false);
		
		ImportacaoFastaResponse ifr = service.importarFasta(genoma.getId(), fileFasta);
		
		assertEquals(2, ifr.totalSequencias());
		assertEquals(1, ifr.importados());
		assertEquals(1, ifr.totalErros());
		assertFalse(ifr.erros().isEmpty());
		
		verify(sequenciaRepository).saveAllAndFlush(any());
	}
	
	@Test
	void importarFasta_duplicataBanco() {
		
		Genoma genoma = genomaExemplo();
		
		String fasta = """
		        >scaffold_1 Ascochyta koolunga chr1
		        ATGCGATCGA
		        """;
		
		MockMultipartFile fileFasta = arquivoFasta(fasta);
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.of(genoma));
		when(sequenciaRepository.existsByGenomaIdAndIdentificadorIgnoreCase(genoma.getId(), "scaffold_1")).thenReturn(true);
		
		ImportacaoFastaResponse ifr = service.importarFasta(genoma.getId(), fileFasta);
		
		assertEquals(1, ifr.totalSequencias());
		assertEquals(0, ifr.importados());
		assertEquals(1, ifr.totalErros());
		assertFalse(ifr.erros().isEmpty());
		
		verify(sequenciaRepository, never()).saveAllAndFlush(any());
		
	}

}
