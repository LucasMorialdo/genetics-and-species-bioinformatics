package com.lucasmorialdo.gsb.analise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.lucasmorialdo.gsb.analise.dto.AnaliseRequest;
import com.lucasmorialdo.gsb.analise.dto.AnaliseResponse;
import com.lucasmorialdo.gsb.analise.dto.ComparativoAnaliseResponse;
import com.lucasmorialdo.gsb.common.exception.BadRequestException;
import com.lucasmorialdo.gsb.common.exception.ResourceNotFoundException;
import com.lucasmorialdo.gsb.especie.Especie;
import com.lucasmorialdo.gsb.especie.EstiloVida;
import com.lucasmorialdo.gsb.genoma.Genoma;
import com.lucasmorialdo.gsb.genoma.GenomaRepository;

@ExtendWith(MockitoExtension.class)
public class AnaliseServiceTest {
	
	@Mock
	private AnaliseRepository analiseRepository;
	@Mock
	private GenomaRepository genomaRepository;
	
	@InjectMocks
	private AnaliseService service;
	
	private AnaliseRequest requestAnaliseValida() {
		return new AnaliseRequest("RIPper", "1.0", "RIP", null, 1000, 125, null, Map.of("windowSize", 1000));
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
	
	private Analise analiseExemplo() {
		return new Analise(1L, genomaExemplo(), "RIPper", "1.0", "RIP", StatusAnalise.CONCLUIDA, 1000, 125, new BigDecimal("12.500"), Map.of("windowSize", 1000), OffsetDateTime.now());
	}
	
	@Test
	void criarAnalise_sucesso() {
		
		AnaliseRequest request = requestAnaliseValida();
		
		Genoma genoma = genomaExemplo();
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.of(genoma));
		when(analiseRepository.saveAndFlush(any(Analise.class))).thenAnswer(inv -> inv.getArgument(0));
		
		AnaliseResponse response = service.criarAnalise(genoma.getId(), request);
		
		assertEquals(new BigDecimal("12.500"), response.proporcaoAfetadaPercent());
		assertEquals(StatusAnalise.CONCLUIDA, response.status());
		assertEquals("RIPper", response.ferramenta());
		assertEquals(Map.of("windowSize", 1000), response.parametros());
		
		verify(analiseRepository).saveAndFlush(any(Analise.class));
		
	}
	
	@Test
	void criarAnalise_janelasZero() {
		
		AnaliseRequest request = new AnaliseRequest("RIPper", "1.0", "RIP", null, 0, 0, null, null);
		
		Genoma genoma = genomaExemplo();
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.of(genoma));
		when(analiseRepository.saveAndFlush(any(Analise.class))).thenAnswer(inv -> inv.getArgument(0));
		
		AnaliseResponse response = service.criarAnalise(genoma.getId(), request);
		
		assertEquals(new BigDecimal("0.000"), response.proporcaoAfetadaPercent());
		assertEquals(StatusAnalise.CONCLUIDA, response.status());
		assertTrue(response.parametros().isEmpty());
		
		verify(analiseRepository).saveAndFlush(any(Analise.class));
		
	}
	
	@Test 
	void criarAnalise_erroJanelas() {
		AnaliseRequest request = new AnaliseRequest("RIPper", "1.0", "RIP", null, 100, 150, null, null);
		
		Genoma genoma = genomaExemplo();
		
		when(genomaRepository.findById(genoma.getId())).thenReturn(Optional.of(genoma));

		assertThrows(BadRequestException.class, () -> service.criarAnalise(genoma.getId(), request));
		
		verify(analiseRepository, never()).saveAndFlush(any());
	}
	
	
	@Test
	void criarAnalise_genomaInexistente() {
		
		when(genomaRepository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.criarAnalise(99L, requestAnaliseValida()));
		
		verify(analiseRepository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void listar_sucesso() {
		
		Pageable pageable = PageRequest.of(0, 20);
		Analise analise = analiseExemplo();
		
		Page<Analise> pagina = new PageImpl<>(List.of(analise), pageable, 1);
		
		when(analiseRepository.findAll(ArgumentMatchers.<Specification<Analise>> any(), eq(pageable))).thenReturn(pagina);
		
		Page<AnaliseResponse> resultado = service.listar(1L, "RIPper", "RIP", StatusAnalise.CONCLUIDA, pageable);
		
		assertEquals(1, resultado.getTotalElements());
		assertEquals(analise.getId(), resultado.getContent().getFirst().id());
		assertEquals("RIPper", resultado.getContent().getFirst().ferramenta());
		
		verify(analiseRepository).findAll(ArgumentMatchers.<Specification<Analise>>any(), eq(pageable));
		
	}
	
	@Test
	void listar_vazio() {
		
		Pageable pageable = PageRequest.of(0, 20);
		
		when(analiseRepository.findAll(ArgumentMatchers.<Specification<Analise>> any(), eq(pageable))).thenReturn(Page.empty(pageable));
		
		Page<AnaliseResponse> resultado = service.listar(null, null, null, null, pageable);
		
		assertTrue(resultado.isEmpty());
		assertEquals(0, resultado.getTotalElements());
		
	}
	
	@Test
	void buscarPorId_existente() {
		
		Analise analise = analiseExemplo();
		
		when(analiseRepository.findById(analise.getId())).thenReturn(Optional.of(analise));
		
		AnaliseResponse response = service.buscarPorId(analise.getId());
		
		assertEquals(analise.getId(), response.id());
		assertEquals(analise.getGenoma().getId(), response.genomaId());
		assertEquals(analise.getGenoma().getCodigoAcesso(), response.genomaCodigoAcesso());
		assertEquals(analise.getFerramenta(), response.ferramenta());
		assertEquals(analise.getTipoAnalise(), response.tipoAnalise());
		assertEquals(analise.getVersaoFerramenta(), response.versaoFerramenta());
		assertEquals(analise.getStatusAnalise(), response.status());
		assertEquals(analise.getJanelasInvestigadas(), response.janelasInvestigadas());
		assertEquals(analise.getJanelasAfetadas(), response.janelasAfetadas());
		assertEquals(analise.getProporcaoAfetadaPercent(), response.proporcaoAfetadaPercent());
		assertEquals(analise.getParametros(), response.parametros());
		
		verify(analiseRepository).findById(analise.getId());
		
	}
	
	@Test
	void buscarPorId_inexistente() {
		
		when(analiseRepository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
		
		verify(analiseRepository).findById(99L);
		
	}
	
	@Test
	void deletar_existente() {
		
		Analise analise = analiseExemplo();
		
		when(analiseRepository.findById(analise.getId())).thenReturn(Optional.of(analise));
		
		service.deletar(analise.getId());
		
		verify(analiseRepository).delete(analise);
		
	}
	
	@Test
	void deletar_inexistente() {
		
		Analise analise = analiseExemplo();
		
		when(analiseRepository.findById(analise.getId())).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.deletar(analise.getId()));
		
		verify(analiseRepository, never()).delete(any(Analise.class));
		
	}
	
	@Test
	void buscarComparativo() {
		
		ComparativoAnaliseResponse item = new ComparativoAnaliseResponse("RIPper", "RIP", EstiloVida.PATOGENO, 2L, 20.0, new BigDecimal("12.500"), new BigDecimal("27.500"));
		
		when(analiseRepository.buscarComparativo(null, "RIPper")).thenReturn(List.of(item));
		
		List<ComparativoAnaliseResponse> resultado = service.buscarComparativo("   ", "RIPper ");
		
		assertEquals(1, resultado.size());
		assertEquals("RIPper", resultado.getFirst().ferramenta());
		assertEquals(20.0, resultado.getFirst().mediaProporcaoAfetada());
		
		verify(analiseRepository).buscarComparativo(null, "RIPper");
		
	}
}
