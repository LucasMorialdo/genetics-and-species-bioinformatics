package com.lucasmorialdo.gsb.genoma;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.lucasmorialdo.gsb.common.exception.BadRequestException;
import com.lucasmorialdo.gsb.common.exception.BusinessConflictException;
import com.lucasmorialdo.gsb.common.exception.ResourceNotFoundException;
import com.lucasmorialdo.gsb.especie.Especie;
import com.lucasmorialdo.gsb.especie.EspecieRepository;
import com.lucasmorialdo.gsb.especie.EstiloVida;
import com.lucasmorialdo.gsb.genoma.dto.GenomaRequest;
import com.lucasmorialdo.gsb.genoma.dto.GenomaResponse;
import com.lucasmorialdo.gsb.genoma.dto.GenomaStatusRequest;
import com.lucasmorialdo.gsb.genoma.dto.ImportacaoCsvResponse;
import com.lucasmorialdo.gsb.genoma.dto.TagRequest;

@ExtendWith(MockitoExtension.class)
public class GenomaServiceTest {
	
	@Mock
	private GenomaRepository genomaRepository;
	@Mock
	private TagRepository tagRepository;
	@Mock
	private EspecieRepository especieRepository;
	
	@InjectMocks
	private GenomaService genomaService;
	
	private GenomaRequest requestGenomaValido() {
		return new GenomaRequest(1L, "GCA_000149955.2", 38_500_000L, new BigDecimal("51.25"), 385_000L, 500, 2026, "NCBI");
	}
	
	private GenomaStatusRequest requestStatusGenomaValido() {
		return new GenomaStatusRequest(StatusGenoma.ARQUIVADO);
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
	
	private Tag tagExemplo() {
		return new Tag(10L, "patogeno", "Fungo patogênico");
	}
	
	private TagRequest requestTagExemplo() {
		return new TagRequest("Patogeno", "Fungo patogênico");
	}
	
	private MockMultipartFile arquivoCsv(String conteudo) {
		return new MockMultipartFile("arquivo", "genomas.csv", "text/csv", conteudo.getBytes(StandardCharsets.UTF_8));
	}
	
	@Test
	void criarGenoma_codigoDuplicado() {
		
		GenomaRequest novo = requestGenomaValido();
		
		when(genomaRepository.existsByCodigoAcessoIgnoreCase(novo.codigoAcesso())).thenReturn(true);
		
		assertThrows(BusinessConflictException.class, () -> genomaService.criarGenoma(novo));
		
		verify(genomaRepository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void criarGenoma_especieNaoEncontrada() {
		
		GenomaRequest novo = requestGenomaValido();
		
		when(genomaRepository.existsByCodigoAcessoIgnoreCase(novo.codigoAcesso())).thenReturn(false);
		when(especieRepository.findById(novo.especieId())).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> genomaService.criarGenoma(novo));
		
		verify(genomaRepository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void criarGenoma_sucesso() {
		
		GenomaRequest novo = requestGenomaValido();
		
		Especie especie = especieExemplo();
		
		when(genomaRepository.existsByCodigoAcessoIgnoreCase(novo.codigoAcesso())).thenReturn(false);
		when(especieRepository.findById(novo.especieId())).thenReturn(Optional.of(especie));
		
		Genoma exemplo = genomaExemplo();
		
		when(genomaRepository.saveAndFlush(any(Genoma.class))).thenReturn(exemplo);
		
		GenomaResponse response = genomaService.criarGenoma(novo);
		
		assertEquals(exemplo.getId(), response.id());
		assertEquals(exemplo.getEspecie().getId(), response.especieId());
		assertEquals(StatusGenoma.BRUTO, response.status());
		assertEquals(exemplo.getCodigoAcesso(), response.codigoAcesso());
		assertEquals(exemplo.getTamanhoBp(), response.tamanhoBp());
		assertEquals(exemplo.getConteudoGcPercent(), response.conteudoGcPercent());
		assertEquals(exemplo.getN50bp(), response.n50bp());
		assertEquals(exemplo.getQuantidadeContigs(), response.quantidadeContigs());
		assertEquals(exemplo.getAnoPublicacao(), response.anoPublicacao());
		assertEquals(exemplo.getFonte(), response.fonte());
		
		verify(genomaRepository).saveAndFlush(any(Genoma.class));
	}
	
	@Test
	void buscarPorId_existente() {
		
		Genoma salvoNoBanco = genomaExemplo();
		
		when(genomaRepository.findById(1L)).thenReturn(Optional.of(salvoNoBanco));
		
		GenomaResponse response = genomaService.buscarPorId(1L);
		
		assertEquals(salvoNoBanco.getId(), response.id());
		assertEquals(salvoNoBanco.getEspecie().getId(), response.especieId());
		assertEquals(StatusGenoma.BRUTO, response.status());
		assertEquals(salvoNoBanco.getCodigoAcesso(), response.codigoAcesso());
		assertEquals(salvoNoBanco.getTamanhoBp(), response.tamanhoBp());
		assertEquals(salvoNoBanco.getConteudoGcPercent(), response.conteudoGcPercent());
		assertEquals(salvoNoBanco.getN50bp(), response.n50bp());
		assertEquals(salvoNoBanco.getQuantidadeContigs(), response.quantidadeContigs());
		assertEquals(salvoNoBanco.getAnoPublicacao(), response.anoPublicacao());
		assertEquals(salvoNoBanco.getFonte(), response.fonte());
		
		verify(genomaRepository).findById(1L);
		
	}
	
	@Test
	void buscarPorId_inexistente() {
		
		when(genomaRepository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> genomaService.buscarPorId(99L));
		verify(genomaRepository).findById(99L);
		
	}
	
	@Test
	void atualizar_sucesso() {
		
		Genoma existente = genomaExemplo();
		GenomaRequest request = requestGenomaValido();
		
		when(especieRepository.findById(request.especieId())).thenReturn(Optional.of(existente.getEspecie()));
		when(genomaRepository.findById(1L)).thenReturn(Optional.of(existente));
		when(genomaRepository.existsByCodigoAcessoIgnoreCaseAndIdNot(request.codigoAcesso(), existente.getId())).thenReturn(false);
		when(genomaRepository.saveAndFlush(existente)).thenReturn(existente);
		
		GenomaResponse response = genomaService.atualizar(existente.getId(), request);
		
		assertEquals(existente.getId(), response.id());
		assertEquals(existente.getEspecie().getId(), response.especieId());
		assertEquals(StatusGenoma.BRUTO, response.status());
		assertEquals(existente.getCodigoAcesso(), response.codigoAcesso());
		assertEquals(existente.getTamanhoBp(), response.tamanhoBp());
		assertEquals(existente.getConteudoGcPercent(), response.conteudoGcPercent());
		assertEquals(existente.getN50bp(), response.n50bp());
		assertEquals(existente.getQuantidadeContigs(), response.quantidadeContigs());
		assertEquals(existente.getAnoPublicacao(), response.anoPublicacao());
		assertEquals(existente.getFonte(), response.fonte());
		
		verify(genomaRepository).saveAndFlush(existente);
		
	}
	
	@Test
	void atualizar_genomaInexistente() {
		
		GenomaRequest request = requestGenomaValido();
		
		when(genomaRepository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> genomaService.atualizar(99L, request));
		
		verify(genomaRepository, never()).saveAndFlush(any());
	}
	
	@Test
	void atualizar_codigoDuplicadoOutroGenoma() {
		Genoma existente = genomaExemplo();
		GenomaRequest request = requestGenomaValido();
		
		when(genomaRepository.findById(1L)).thenReturn(Optional.of(existente));
		when(genomaRepository.existsByCodigoAcessoIgnoreCaseAndIdNot(request.codigoAcesso(), existente.getId())).thenReturn(true);
		
		assertThrows(BusinessConflictException.class, () -> genomaService.atualizar(existente.getId(), request));
		
		verify(genomaRepository, never()).saveAndFlush(any());
	}
	
	@Test
	void atualizar_especieInexistente() {
		
		Genoma existente = genomaExemplo();
		GenomaRequest request = requestGenomaValido();
		
		when(genomaRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
		when(genomaRepository.existsByCodigoAcessoIgnoreCaseAndIdNot(request.codigoAcesso(), existente.getId())).thenReturn(false);
		when(especieRepository.findById(request.especieId())).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> genomaService.atualizar(existente.getId(), request));
		
		verify(genomaRepository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void deletar_sucesso() {
		
		Genoma existente = genomaExemplo();
		
		when(genomaRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
		
		genomaService.deletar(existente.getId());
		
		verify(genomaRepository).delete(existente);
		
	}
	
	@Test
	void deletar_genomaInexistente() {
		
		Genoma exemplo = genomaExemplo();
		
		when(genomaRepository.findById(exemplo.getId())).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> genomaService.deletar(exemplo.getId()));
		
		verify(genomaRepository, never()).delete(any(Genoma.class));
		
	}
	
	@Test
	void atualizarStatus_sucesso() {
		
		Genoma existente = genomaExemplo();
		GenomaStatusRequest genomaStatusRequest = requestStatusGenomaValido();
		
		when(genomaRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
		when(genomaRepository.saveAndFlush(existente)).thenReturn(existente);
		
		GenomaResponse response = genomaService.atualizarStatus(existente.getId(), genomaStatusRequest);
		
		assertEquals(existente.getId(), response.id());
		assertEquals(existente.getEspecie().getId(), response.especieId());
		assertEquals(genomaStatusRequest.status(), response.status());
		assertEquals(existente.getCodigoAcesso(), response.codigoAcesso());
		assertEquals(existente.getTamanhoBp(), response.tamanhoBp());
		assertEquals(existente.getConteudoGcPercent(), response.conteudoGcPercent());
		assertEquals(existente.getN50bp(), response.n50bp());
		assertEquals(existente.getQuantidadeContigs(), response.quantidadeContigs());
		assertEquals(existente.getAnoPublicacao(), response.anoPublicacao());
		assertEquals(existente.getFonte(), response.fonte());
		
		verify(genomaRepository).saveAndFlush(existente);
		
	}
	
	@Test
	void atualizarStatus_genomaInexistente() {
		
		GenomaStatusRequest request = requestStatusGenomaValido();
		
		when(genomaRepository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> genomaService.atualizarStatus(99L, request));
		
		verify(genomaRepository, never()).saveAndFlush(any());
	}
	
	@Test
	void adicionarTag_tagNovaCriada() {
		
		Genoma existente = genomaExemplo();
		TagRequest tagRequest = requestTagExemplo();
		String nomeTagNormalizado = tagRequest.nome().trim().toLowerCase(Locale.ROOT);
		
		Tag tag = tagExemplo();
		
		when(genomaRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
		when(tagRepository.findByNomeIgnoreCase(nomeTagNormalizado)).thenReturn(Optional.empty());
		when(tagRepository.save(any(Tag.class))).thenReturn(tag);
		
		when(genomaRepository.saveAndFlush(existente)).thenReturn(existente);
		
		GenomaResponse response = genomaService.adicionarTag(existente.getId(), tagRequest);
		
		assertEquals(1, response.tags().size());
		assertEquals(nomeTagNormalizado, response.tags().getFirst().nome());
		verify(tagRepository).save(any(Tag.class));
		verify(genomaRepository).saveAndFlush(existente);
	}
	
	@Test
	void adicionarTag_tagExistenteReutilizada() {
		
		Genoma existente = genomaExemplo();
		TagRequest tagRequest = requestTagExemplo();
		String nomeTagNormalizado = tagRequest.nome().trim().toLowerCase(Locale.ROOT);
		Tag tagExistente = tagExemplo();
		
		when(genomaRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
		when(tagRepository.findByNomeIgnoreCase(nomeTagNormalizado)).thenReturn(Optional.of(tagExistente));
		
		when(genomaRepository.saveAndFlush(existente)).thenReturn(existente);
		
		GenomaResponse response = genomaService.adicionarTag(existente.getId(), tagRequest);
		
		assertEquals(1, response.tags().size());
		assertEquals(nomeTagNormalizado, response.tags().getFirst().nome());
		verify(tagRepository, never()).save(any());
		verify(genomaRepository).saveAndFlush(existente);
		
	}
	
	@Test
	void adicionarTag_genomaInexistente() {
		
		TagRequest request = requestTagExemplo();
		
		when(genomaRepository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> genomaService.adicionarTag(99L, request));
		
		verify(tagRepository, never()).save(any());
		verify(genomaRepository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void removerTag_sucesso() {
		
		Genoma existente = genomaExemplo();
		Tag tagExistente = tagExemplo();
		
		existente.getTags().add(tagExistente);
		
		when(genomaRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
		
		when(genomaRepository.saveAndFlush(existente)).thenReturn(existente);
		
		GenomaResponse response = genomaService.removerTag(existente.getId(), tagExistente.getId());
		
		assertTrue(response.tags().isEmpty());
		
		verify(genomaRepository).saveAndFlush(existente);
		
	}
	
	@Test
	void removerTag_tagNaoVinculada() {
		
		Genoma existente = genomaExemplo();
		Tag tagExistente = tagExemplo();
		
		when(genomaRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
		assertThrows(ResourceNotFoundException.class, () -> genomaService.removerTag(existente.getId(), tagExistente.getId()));
		
		verify(genomaRepository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void removerTag_genomaInexistente() {
		
		Tag tagExistente = tagExemplo();
		
		when(genomaRepository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> genomaService.removerTag(99L, tagExistente.getId()));
		
		verify(genomaRepository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void importarCsv_arquivoVazio() {
		
		MockMultipartFile arquivo = arquivoCsv("");
		
		assertThrows(BadRequestException.class, () -> genomaService.importarCsv(arquivo));
		
		verify(genomaRepository, never()).saveAllAndFlush(any());
		
	}
	
	@Test
	void importarCsv_cabecalhoInvalido() {
		
		MockMultipartFile arquivo = arquivoCsv("col1, col2\n1,2\n");
		
		assertThrows(BadRequestException.class, () -> genomaService.importarCsv(arquivo));
		
		verify(genomaRepository, never()).saveAllAndFlush(any());
		
	}
	
	@Test
	void importarCsv_sucesso() {
		
		MockMultipartFile arquivo = arquivoCsv("nome_cientifico,codigo_acesso,tamanho_bp,conteudo_gc_percent,n50_bp,quantidade_contigs,ano_publicacao,fonte\r\n"
				+ "Ascochyta koolunga,GCA_90000001.1,38500000,51.25,1200000,42,2023,NCBI\r\n"
				+ "Ascochyta koolunga,GCA_90000002.1,39100000,50.80,,,,JGI\r\n");
		
		Especie especieExemplo = especieExemplo();
		
		when(genomaRepository.existsByCodigoAcessoIgnoreCase(anyString())).thenReturn(false);
		when(especieRepository.findByNomeCientificoIgnoreCase(especieExemplo.getNomeCientifico())).thenReturn(Optional.of(especieExemplo));
		
		ImportacaoCsvResponse importacaoResponse = genomaService.importarCsv(arquivo);
		
		assertEquals(2, importacaoResponse.totalLinhas());
		assertEquals(2, importacaoResponse.importados());
		assertEquals(0, importacaoResponse.totalErros());
		assertTrue(importacaoResponse.erros().isEmpty());
		
		verify(genomaRepository).saveAllAndFlush(any());
		
	}
	
	@Test
	void importarCsv_duplicataInterna() {
		
		MockMultipartFile arquivo = arquivoCsv("nome_cientifico,codigo_acesso,tamanho_bp,conteudo_gc_percent,n50_bp,quantidade_contigs,ano_publicacao,fonte\r\n"
				+ "Ascochyta koolunga,GCA_90000001.1,38500000,51.25,1200000,42,2023,NCBI\r\n"
				+ "Ascochyta koolunga,gca_90000001.1,39100000,50.80,,,,JGI");
		
		Especie especieExemplo = especieExemplo();
		
		when(genomaRepository.existsByCodigoAcessoIgnoreCase(anyString())).thenReturn(false);
		when(especieRepository.findByNomeCientificoIgnoreCase(especieExemplo.getNomeCientifico())).thenReturn(Optional.of(especieExemplo));
		
		ImportacaoCsvResponse importacaoResponse = genomaService.importarCsv(arquivo);
		
		assertEquals(2, importacaoResponse.totalLinhas());
		assertEquals(1, importacaoResponse.importados());
		assertEquals(1, importacaoResponse.totalErros());
		assertEquals(3, importacaoResponse.erros().getFirst().linha());
		assertTrue(importacaoResponse.erros().getFirst().motivo().contains("duplicado"));
		
		verify(genomaRepository).saveAllAndFlush(any());
		
	}
	
	@Test
	void importarCsv_especieInexistente() {
		
		MockMultipartFile arquivo = arquivoCsv("nome_cientifico,codigo_acesso,tamanho_bp,conteudo_gc_percent,n50_bp,quantidade_contigs,ano_publicacao,fonte\r\n"
				+ "Especie inexistente,GCA_90000003.1,35000000,49.00,900000,30,2022,NCBI");
		
		when(especieRepository.findByNomeCientificoIgnoreCase("Especie inexistente")).thenReturn(Optional.empty());
		
		ImportacaoCsvResponse importacaoResponse = genomaService.importarCsv(arquivo);
		
		assertEquals(1, importacaoResponse.totalLinhas());
		assertEquals(0, importacaoResponse.importados());
		assertEquals(1, importacaoResponse.totalErros());
		assertEquals(2, importacaoResponse.erros().getFirst().linha());
		assertTrue(importacaoResponse.erros().getFirst().motivo().contains("Espécie não encontrada"));
		
		verify(genomaRepository, never()).saveAllAndFlush(any());
		
	}
	
	@Test
	void importarCsv_numeroInvalido() {
		MockMultipartFile arquivo = arquivoCsv("nome_cientifico,codigo_acesso,tamanho_bp,conteudo_gc_percent,n50_bp,quantidade_contigs,ano_publicacao,fonte\r\n"
				+ "Ascochyta koolunga,GCA_90000001.1,abc,150,1200000,42,2023,NCBI");
		
		Especie especieExemplo = especieExemplo();
		when(genomaRepository.existsByCodigoAcessoIgnoreCase(anyString())).thenReturn(false);
		when(especieRepository.findByNomeCientificoIgnoreCase(especieExemplo.getNomeCientifico())).thenReturn(Optional.of(especieExemplo));
		
		ImportacaoCsvResponse importacaoResponse = genomaService.importarCsv(arquivo);
		
		assertEquals(1, importacaoResponse.totalLinhas());
		assertEquals(0, importacaoResponse.importados());
		assertEquals(1, importacaoResponse.totalErros());
		assertEquals(2, importacaoResponse.erros().getFirst().linha());
		assertEquals("Valor numérico inválido!", importacaoResponse.erros().getFirst().motivo());
		
		verify(genomaRepository, never()).saveAllAndFlush(any());
	}
	
}
